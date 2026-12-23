package com.kiras.vacancy.presentation.vacancy_list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.domain.stage.StageProgression
import com.kiras.core.domain.util.onFailure
import com.kiras.core.domain.util.onSuccess
import com.kiras.core.presentation.ui.asUiText
import com.kiras.core.presentation.ui.countryUi
import com.kiras.vacancy.domain.backup.BackupRepository
import com.kiras.vacancy.domain.cv.CvFileStorage
import com.kiras.vacancy.domain.vacancy.Vacancy
import com.kiras.vacancy.domain.vacancy.VacancyRepository
import com.kiras.vacancy.presentation.vacancy_list.mappers.toVacancyRowUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class VacancyListViewModel(
    private val vacancyRepository: VacancyRepository,
    private val backupRepository: BackupRepository,
    private val cvFileStorage: CvFileStorage
) : ViewModel() {

    var state by mutableStateOf(VacancyListState())
        private set

    private val eventChannel = Channel<VacancyListEvent>()
    val events = eventChannel.receiveAsFlow()

    private val selectedCountryCodes = MutableStateFlow<Set<String>>(emptySet())
    private var vacancies: List<Vacancy> = emptyList()
    private var lastDeletedVacancy: Vacancy? = null

    init {
        selectedCountryCodes
            .flatMapLatest { codes -> vacancyRepository.observeVacancies(codes) }
            .onEach { list ->
                vacancies = list
                state = state.copy(
                    vacancies = list.map { it.toVacancyRowUi() },
                    isLoading = false
                )
            }
            .launchIn(viewModelScope)

        vacancyRepository.observeCountryCodes()
            .onEach { codes ->
                val remainingSelection = selectedCountryCodes.value.intersect(codes.toSet())
                selectedCountryCodes.value = remainingSelection
                state = state.copy(
                    countries = codes.map(::countryUi).sortedBy { it.name },
                    selectedCountryCodes = remainingSelection
                )
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            vacancyRepository.deleteUnusedCvFiles()
        }
    }

    fun onAction(action: VacancyListAction) {
        when (action) {
            VacancyListAction.OnAllCountriesClick -> updateCountrySelection(emptySet())
            is VacancyListAction.OnCountryFilterToggle -> {
                val codes = selectedCountryCodes.value
                updateCountrySelection(
                    if (action.countryCode in codes) codes - action.countryCode else codes + action.countryCode
                )
            }
            is VacancyListAction.OnStageToggle -> updateProgress(action.vacancyId) { progress ->
                StageProgression.toggle(progress, action.stage, action.isChecked)
            }
            is VacancyListAction.OnRejectedToggle -> updateProgress(action.vacancyId) { progress ->
                StageProgression.setRejected(progress, action.isRejected)
            }
            is VacancyListAction.OnLinkClick -> findVacancy(action.vacancyId)?.takeIf { it.link.isNotBlank() }?.let { vacancy ->
                sendEvent(VacancyListEvent.OpenLink(vacancy.link))
            }
            is VacancyListAction.OnCvClick -> openCv(action.vacancyId)
            is VacancyListAction.OnDeleteClick -> deleteVacancy(action.vacancyId)
            VacancyListAction.OnUndoDeleteClick -> undoDelete()
            VacancyListAction.OnMenuClick -> state = state.copy(isMenuExpanded = true)
            VacancyListAction.OnMenuDismiss,
            VacancyListAction.OnImportBackupClick -> state = state.copy(isMenuExpanded = false)
            VacancyListAction.OnExportClick -> exportVacancies()
            VacancyListAction.OnExportBackupClick -> exportBackup()
            is VacancyListAction.OnBackupFilePick -> importBackup(action.uri)
            VacancyListAction.OnAddVacancyClick,
            is VacancyListAction.OnVacancyClick -> Unit
        }
    }

    private fun updateCountrySelection(codes: Set<String>) {
        selectedCountryCodes.update { codes }
        state = state.copy(selectedCountryCodes = codes)
    }

    private fun updateProgress(vacancyId: String, transform: (StageProgress) -> StageProgress) {
        val vacancy = findVacancy(vacancyId) ?: return
        val progress = transform(vacancy.progress)
        if (progress == vacancy.progress) return
        viewModelScope.launch {
            vacancyRepository.upsertVacancy(vacancy.copy(progress = progress, updatedAt = Instant.now()))
                .onFailure { error -> eventChannel.send(VacancyListEvent.ShowError(error.asUiText())) }
        }
    }

    private fun openCv(vacancyId: String) {
        val vacancy = findVacancy(vacancyId) ?: return
        viewModelScope.launch {
            cvFileStorage.getCvUri(vacancy.cv)
                .onSuccess { uri -> eventChannel.send(VacancyListEvent.OpenCv(uri, vacancy.cv.mimeType)) }
                .onFailure { error -> eventChannel.send(VacancyListEvent.ShowError(error.asUiText())) }
        }
    }

    private fun deleteVacancy(vacancyId: String) {
        val vacancy = findVacancy(vacancyId) ?: return
        lastDeletedVacancy = vacancy
        viewModelScope.launch {
            vacancyRepository.deleteVacancy(vacancyId)
            eventChannel.send(VacancyListEvent.ShowUndoDelete(vacancy.companyName))
        }
    }

    private fun undoDelete() {
        val vacancy = lastDeletedVacancy ?: return
        lastDeletedVacancy = null
        viewModelScope.launch {
            vacancyRepository.upsertVacancy(vacancy)
                .onFailure { error -> eventChannel.send(VacancyListEvent.ShowError(error.asUiText())) }
        }
    }

    private fun exportVacancies() {
        state = state.copy(isMenuExpanded = false)
        if (state.isExporting) return
        state = state.copy(isExporting = true)
        viewModelScope.launch {
            vacancyRepository.exportVacancies()
                .onSuccess { file ->
                    eventChannel.send(VacancyListEvent.ShowExportSaved(file.uri, file.fileName, file.mimeType))
                }
                .onFailure { error -> eventChannel.send(VacancyListEvent.ShowError(error.asUiText())) }
            state = state.copy(isExporting = false)
        }
    }

    private fun exportBackup() {
        state = state.copy(isMenuExpanded = false)
        if (state.isBackupInProgress) return
        state = state.copy(isBackupInProgress = true)
        viewModelScope.launch {
            backupRepository.exportBackup()
                .onSuccess { file ->
                    eventChannel.send(VacancyListEvent.ShowExportSaved(file.uri, file.fileName, file.mimeType))
                }
                .onFailure { error -> eventChannel.send(VacancyListEvent.ShowError(error.asUiText())) }
            state = state.copy(isBackupInProgress = false)
        }
    }

    private fun importBackup(uri: String) {
        if (state.isBackupInProgress) return
        state = state.copy(isBackupInProgress = true)
        viewModelScope.launch {
            backupRepository.importBackup(uri)
                .onSuccess { result ->
                    eventChannel.send(VacancyListEvent.ShowImportFinished(result.importedVacancies, result.upToDateVacancies))
                }
                .onFailure { error -> eventChannel.send(VacancyListEvent.ShowError(error.asUiText())) }
            state = state.copy(isBackupInProgress = false)
        }
    }

    private fun findVacancy(vacancyId: String): Vacancy? = vacancies.find { it.id == vacancyId }

    private fun sendEvent(event: VacancyListEvent) {
        viewModelScope.launch { eventChannel.send(event) }
    }
}
