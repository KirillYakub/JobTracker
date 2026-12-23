package com.kiras.vacancy.presentation.vacancy_list

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.FilterChipOption
import com.kiras.core.presentation.designsystem.components.FilterChipRow
import com.kiras.core.presentation.designsystem.components.tour.TourTarget
import com.kiras.core.presentation.designsystem.components.tour.tourTarget
import com.kiras.core.presentation.ui.ObserveAsEvents
import com.kiras.core.presentation.ui.countryUi
import com.kiras.vacancy.presentation.R
import com.kiras.vacancy.presentation.util.needsLegacyStoragePermission
import com.kiras.vacancy.presentation.util.openCvFile
import com.kiras.vacancy.presentation.util.openLink
import com.kiras.vacancy.presentation.util.shareFile
import com.kiras.vacancy.presentation.vacancy_list.components.VacancyListEmptyState
import com.kiras.vacancy.presentation.vacancy_list.components.VacancyListMenu
import com.kiras.vacancy.presentation.vacancy_list.components.VacancyCardList
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyRowUi
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun VacancyListScreenRoot(
    onAddVacancyClick: () -> Unit,
    onVacancyClick: (String) -> Unit,
    avatar: @Composable () -> Unit = {},
    viewModel: VacancyListViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingExportAction by remember { mutableStateOf<VacancyListAction?>(null) }
    val storagePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        val action = pendingExportAction
        pendingExportAction = null
        if (isGranted) {
            action?.let(viewModel::onAction)
        } else {
            viewModel.onAction(VacancyListAction.OnMenuDismiss)
            scope.launch { snackbarHostState.showSnackbar(resources.getString(R.string.storage_permission_needed)) }
        }
    }
    val backupPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onAction(VacancyListAction.OnBackupFilePick(uri.toString()))
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is VacancyListEvent.OpenLink -> {
                if (!context.openLink(event.url)) showMessage(resources.getString(R.string.no_app_for_link))
            }
            is VacancyListEvent.OpenCv -> {
                if (!context.openCvFile(event.uri, event.mimeType)) showMessage(resources.getString(R.string.no_app_for_cv))
            }
            is VacancyListEvent.ShowError -> showMessage(event.message.asString(resources))
            is VacancyListEvent.ShowExportSaved -> scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = resources.getString(R.string.export_saved, event.fileName),
                    actionLabel = resources.getString(R.string.share),
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) {
                    val isShared = context.shareFile(event.uri, event.fileName, event.mimeType, resources.getString(R.string.share_export_title))
                    if (!isShared) showMessage(resources.getString(R.string.no_app_for_share))
                }
            }
            is VacancyListEvent.ShowImportFinished -> {
                val imported = resources.getQuantityString(R.plurals.backup_imported, event.importedVacancies, event.importedVacancies)
                val upToDate = resources.getQuantityString(R.plurals.backup_up_to_date, event.upToDateVacancies, event.upToDateVacancies)
                showMessage(if (event.upToDateVacancies > 0) "$imported $upToDate" else imported)
            }
            is VacancyListEvent.ShowUndoDelete -> scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = resources.getString(R.string.vacancy_deleted, event.companyName),
                    actionLabel = resources.getString(R.string.undo),
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.onAction(VacancyListAction.OnUndoDeleteClick)
                }
            }
        }
    }

    VacancyListScreen(
        state = viewModel.state,
        snackbarHostState = snackbarHostState,
        avatar = avatar,
        onAction = { action ->
            when (action) {
                VacancyListAction.OnAddVacancyClick -> onAddVacancyClick()
                is VacancyListAction.OnVacancyClick -> onVacancyClick(action.vacancyId)
                VacancyListAction.OnImportBackupClick -> backupPicker.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                else -> Unit
            }
            val isExport = action == VacancyListAction.OnExportClick || action == VacancyListAction.OnExportBackupClick
            if (isExport && context.needsLegacyStoragePermission()) {
                pendingExportAction = action
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                viewModel.onAction(action)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VacancyListScreen(
    state: VacancyListState,
    snackbarHostState: SnackbarHostState,
    avatar: @Composable () -> Unit,
    onAction: (VacancyListAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.vacancies)) },
                navigationIcon = avatar,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                actions = {
                    if (state.isExporting || state.isBackupInProgress) {
                        CircularProgressIndicator(modifier = Modifier.padding(12.dp).size(24.dp))
                    } else {
                        VacancyListMenu(
                            isExpanded = state.isMenuExpanded,
                            isExcelExportEnabled = state.countries.isNotEmpty(),
                            onMenuClick = { onAction(VacancyListAction.OnMenuClick) },
                            onDismiss = { onAction(VacancyListAction.OnMenuDismiss) },
                            onExportExcelClick = { onAction(VacancyListAction.OnExportClick) },
                            onExportBackupClick = { onAction(VacancyListAction.OnExportBackupClick) },
                            onImportBackupClick = { onAction(VacancyListAction.OnImportBackupClick) },
                            modifier = Modifier.tourTarget(TourTarget.VACANCY_MENU)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAction(VacancyListAction.OnAddVacancyClick) },
                icon = { Icon(imageVector = Icons.Default.Add, contentDescription = null) },
                text = { Text(text = stringResource(R.string.add_vacancy)) },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.tourTarget(TourTarget.ADD_VACANCY)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.countries.isNotEmpty()) {
                FilterChipRow(
                    allLabel = stringResource(R.string.all_countries),
                    options = state.countries.map { country ->
                        FilterChipOption(
                            key = country.code,
                            label = stringResource(R.string.country_chip, country.flag, country.name)
                        )
                    },
                    selectedKeys = state.selectedCountryCodes,
                    onAllClick = { onAction(VacancyListAction.OnAllCountriesClick) },
                    onOptionClick = { code -> onAction(VacancyListAction.OnCountryFilterToggle(code)) }
                )
            }
            when {
                state.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                state.vacancies.isEmpty() -> VacancyListEmptyState(
                    text = stringResource(
                        if (state.selectedCountryCodes.isEmpty()) R.string.no_vacancies else R.string.no_vacancies_for_filter
                    ),
                    modifier = Modifier.fillMaxSize()
                )
                else -> VacancyCardList(
                    vacancies = state.vacancies,
                    onAction = onAction,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VacancyListScreenPreview() {
    JobTrackerTheme {
        VacancyListScreen(
            state = VacancyListState(
                vacancies = listOf(
                    VacancyRowUi(
                        id = "1",
                        countryFlag = "🇩🇪",
                        countryName = "Germany",
                        companyName = "Acme GmbH",
                        positionTitle = "Senior Android Developer",
                        sourceSite = "LinkedIn",
                        link = "https://example.com",
                        isRecruiterContact = false,
                        appliedDate = "Dec 1, 2026",
                        salary = "80k EUR",
                        progress = StageProgress(isCvSent = true, isFirstStagePassed = true)
                    ),
                    VacancyRowUi(
                        id = "2",
                        countryFlag = "🇳🇱",
                        countryName = "Netherlands",
                        companyName = "Globex",
                        positionTitle = "Android Engineer",
                        sourceSite = "Indeed",
                        link = "",
                        isRecruiterContact = true,
                        appliedDate = "",
                        salary = "",
                        progress = StageProgress(isCvSent = true, isRejected = true)
                    )
                ),
                countries = listOf(countryUi("DE"), countryUi("NL")),
                isLoading = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            avatar = {},
            onAction = {}
        )
    }
}
