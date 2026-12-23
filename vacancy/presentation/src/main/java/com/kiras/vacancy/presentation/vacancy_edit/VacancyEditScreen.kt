package com.kiras.vacancy.presentation.vacancy_edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.kiras.core.presentation.designsystem.components.JobTrackerTopBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.ui.ObserveAsEvents
import com.kiras.core.presentation.ui.countryUi
import com.kiras.vacancy.domain.cv.CvMimeTypes
import com.kiras.vacancy.presentation.R
import com.kiras.vacancy.presentation.util.openCvFile
import com.kiras.vacancy.presentation.util.toDisplayDate
import com.kiras.vacancy.presentation.vacancy_edit.components.AppliedDatePickerDialog
import com.kiras.vacancy.presentation.vacancy_edit.components.CountryPickerDialog
import com.kiras.vacancy.presentation.vacancy_edit.components.CvAttachmentField
import com.kiras.vacancy.presentation.vacancy_edit.components.RecruiterContactCheckbox
import com.kiras.vacancy.presentation.vacancy_edit.components.SelectorField
import com.kiras.vacancy.presentation.vacancy_edit.components.StageProgressSection
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun VacancyEditScreenRoot(
    onBackClick: () -> Unit,
    viewModel: VacancyEditViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val cvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onAction(VacancyEditAction.OnCvPicked(uri.toString()))
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            VacancyEditEvent.NavigateBack -> onBackClick()
            is VacancyEditEvent.OpenCv -> {
                if (!context.openCvFile(event.uri, event.mimeType)) showMessage(resources.getString(R.string.no_app_for_cv))
            }
            is VacancyEditEvent.ShowError -> showMessage(event.message.asString(resources))
        }
    }

    VacancyEditScreen(
        state = viewModel.state,
        snackbarHostState = snackbarHostState,
        onAction = { action ->
            when (action) {
                VacancyEditAction.OnBackClick -> onBackClick()
                VacancyEditAction.OnAttachCvClick -> cvPicker.launch(CvMimeTypes.all.toTypedArray())
                else -> Unit
            }
            viewModel.onAction(action)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VacancyEditScreen(
    state: VacancyEditState,
    snackbarHostState: SnackbarHostState,
    onAction: (VacancyEditAction) -> Unit
) {
    Scaffold(
        topBar = {
            JobTrackerTopBar(
                title = stringResource(if (state.isNewVacancy) R.string.new_vacancy else R.string.edit_vacancy),
                subtitle = stringResource(R.string.job_search),
                navigationIcon = {
                    IconButton(onClick = { onAction(VacancyEditAction.OnBackClick) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (!state.isNewVacancy) {
                        IconButton(onClick = { onAction(VacancyEditAction.OnDeleteClick) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = { onAction(VacancyEditAction.OnSaveClick) },
                enabled = state.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp)
            ) {
                Text(text = stringResource(R.string.save))
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SelectorField(
                value = state.country?.let { stringResource(R.string.country_chip, it.flag, it.name) }.orEmpty(),
                label = stringResource(R.string.field_country),
                onClick = { onAction(VacancyEditAction.OnCountryFieldClick) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.companyName,
                onValueChange = { onAction(VacancyEditAction.OnCompanyNameChange(it)) },
                label = { Text(text = stringResource(R.string.field_company)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.positionTitle,
                onValueChange = { onAction(VacancyEditAction.OnPositionTitleChange(it)) },
                label = { Text(text = stringResource(R.string.field_position)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.sourceSite,
                onValueChange = { onAction(VacancyEditAction.OnSourceSiteChange(it)) },
                label = { Text(text = stringResource(R.string.field_site)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            RecruiterContactCheckbox(
                isChecked = state.isRecruiterContact,
                onCheckedChange = { onAction(VacancyEditAction.OnRecruiterContactToggle(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.link,
                onValueChange = { onAction(VacancyEditAction.OnLinkChange(it)) },
                label = { Text(text = stringResource(if (state.isRecruiterContact) R.string.field_link_optional else R.string.field_link)) },
                singleLine = true,
                isError = state.isLinkErrorVisible,
                supportingText = if (state.isLinkErrorVisible) {
                    { Text(text = stringResource(R.string.link_invalid)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            CvAttachmentField(
                cvName = state.cvName,
                cvSize = state.cvSize,
                isAttaching = state.isAttachingCv,
                onAttachClick = { onAction(VacancyEditAction.OnAttachCvClick) },
                onOpenClick = { onAction(VacancyEditAction.OnOpenCvClick) },
                modifier = Modifier.fillMaxWidth()
            )
            SelectorField(
                value = state.appliedDate?.toDisplayDate().orEmpty(),
                label = stringResource(R.string.field_applied_date),
                onClick = { onAction(VacancyEditAction.OnAppliedDateClick) },
                trailingIcon = { Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.salary,
                onValueChange = { onAction(VacancyEditAction.OnSalaryChange(it)) },
                label = { Text(text = stringResource(R.string.field_salary)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.notes,
                onValueChange = { onAction(VacancyEditAction.OnNotesChange(it)) },
                label = { Text(text = stringResource(R.string.field_notes)) },
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            StageProgressSection(
                progress = state.progress,
                onStageToggle = { stage, isChecked -> onAction(VacancyEditAction.OnStageToggle(stage, isChecked)) },
                onRejectedToggle = { onAction(VacancyEditAction.OnRejectedToggle(it)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (state.isCountryPickerVisible) {
        CountryPickerDialog(
            countries = state.allCountries,
            onCountrySelect = { onAction(VacancyEditAction.OnCountrySelect(it)) },
            onDismiss = { onAction(VacancyEditAction.OnCountryPickerDismiss) }
        )
    }
    if (state.isDatePickerVisible) {
        AppliedDatePickerDialog(
            initialDate = state.appliedDate,
            onDateSelect = { onAction(VacancyEditAction.OnAppliedDateSelect(it)) },
            onDismiss = { onAction(VacancyEditAction.OnAppliedDatePickerDismiss) }
        )
    }
    if (state.isDeleteDialogVisible) {
        AlertDialog(
            onDismissRequest = { onAction(VacancyEditAction.OnDeleteDismiss) },
            title = { Text(text = stringResource(R.string.delete_vacancy_title)) },
            text = { Text(text = stringResource(R.string.delete_vacancy_text, state.companyName)) },
            confirmButton = {
                TextButton(onClick = { onAction(VacancyEditAction.OnDeleteConfirm) }) {
                    Text(text = stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(VacancyEditAction.OnDeleteDismiss) }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VacancyEditScreenPreview() {
    JobTrackerTheme {
        VacancyEditScreen(
            state = VacancyEditState(
                isNewVacancy = false,
                country = countryUi("DE"),
                companyName = "Acme GmbH",
                positionTitle = "Senior Android Developer",
                sourceSite = "LinkedIn",
                link = "linkedin.com/jobs/view/123",
                cvName = "CV_Android_2026.pdf",
                cvSize = "245 KB",
                salary = "80-90k EUR",
                progress = StageProgress(isCvSent = true, isFirstStagePassed = true),
                canSave = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
