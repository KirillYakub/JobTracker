package com.kiras.vacancy.presentation.vacancy_edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.domain.stage.StageProgression
import com.kiras.core.domain.util.onFailure
import com.kiras.core.domain.util.onSuccess
import com.kiras.core.presentation.ui.allCountryUis
import com.kiras.core.presentation.ui.asUiText
import com.kiras.core.presentation.ui.countryUi
import com.kiras.vacancy.domain.cv.CvFile
import com.kiras.vacancy.domain.cv.CvFileStorage
import com.kiras.vacancy.domain.vacancy.Vacancy
import com.kiras.vacancy.domain.vacancy.VacancyRepository
import com.kiras.vacancy.presentation.util.VacancyEditRoute
import com.kiras.vacancy.presentation.util.isValidVacancyLink
import com.kiras.vacancy.presentation.util.toNormalizedLink
import com.kiras.vacancy.presentation.util.toFileSizeText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class VacancyEditViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val vacancyRepository: VacancyRepository,
    private val cvFileStorage: CvFileStorage
) : ViewModel() {

    private val vacancyId: String? = savedStateHandle.get<String>(VacancyEditRoute::vacancyId.name)

    var state by mutableStateOf(
        VacancyEditState(
            isNewVacancy = vacancyId == null,
            allCountries = allCountryUis()
        )
    )
        private set

    private val eventChannel = Channel<VacancyEditEvent>()
    val events = eventChannel.receiveAsFlow()

    private var cv: CvFile? = null
    private var createdAt: Instant? = null

    init {
        when {
            savedStateHandle.get<Boolean>(KEY_FORM_SAVED) == true -> restoreForm()
            vacancyId != null -> loadVacancy(vacancyId)
        }
    }

    fun onAction(action: VacancyEditAction) {
        when (action) {
            VacancyEditAction.OnCountryFieldClick -> state = state.copy(isCountryPickerVisible = true)
            VacancyEditAction.OnCountryPickerDismiss -> state = state.copy(isCountryPickerVisible = false)
            is VacancyEditAction.OnCountrySelect -> updateForm {
                it.copy(country = countryUi(action.countryCode), isCountryPickerVisible = false)
            }
            is VacancyEditAction.OnCompanyNameChange -> updateForm { it.copy(companyName = action.value) }
            is VacancyEditAction.OnPositionTitleChange -> updateForm { it.copy(positionTitle = action.value) }
            is VacancyEditAction.OnSourceSiteChange -> updateForm { it.copy(sourceSite = action.value) }
            is VacancyEditAction.OnLinkChange -> updateForm {
                it.copy(link = action.value, isLinkErrorVisible = action.value.isNotBlank() && !action.value.isValidVacancyLink())
            }
            is VacancyEditAction.OnRecruiterContactToggle -> updateForm { it.copy(isRecruiterContact = action.isChecked) }
            is VacancyEditAction.OnCvPicked -> attachCv(action.uri)
            VacancyEditAction.OnOpenCvClick -> openCv()
            VacancyEditAction.OnAppliedDateClick -> state = state.copy(isDatePickerVisible = true)
            VacancyEditAction.OnAppliedDatePickerDismiss -> state = state.copy(isDatePickerVisible = false)
            is VacancyEditAction.OnAppliedDateSelect -> updateForm {
                it.copy(appliedDate = action.epochDay?.let(LocalDate::ofEpochDay), isDatePickerVisible = false)
            }
            is VacancyEditAction.OnSalaryChange -> updateForm { it.copy(salary = action.value) }
            is VacancyEditAction.OnNotesChange -> updateForm { it.copy(notes = action.value) }
            is VacancyEditAction.OnStageToggle -> updateForm {
                it.copy(progress = StageProgression.toggle(it.progress, action.stage, action.isChecked))
            }
            is VacancyEditAction.OnRejectedToggle -> updateForm {
                it.copy(progress = StageProgression.setRejected(it.progress, action.isRejected))
            }
            VacancyEditAction.OnSaveClick -> save()
            VacancyEditAction.OnDeleteClick -> state = state.copy(isDeleteDialogVisible = true)
            VacancyEditAction.OnDeleteDismiss -> state = state.copy(isDeleteDialogVisible = false)
            VacancyEditAction.OnDeleteConfirm -> delete()
            VacancyEditAction.OnBackClick,
            VacancyEditAction.OnAttachCvClick -> Unit
        }
    }

    private fun loadVacancy(id: String) {
        state = state.copy(isLoading = true)
        viewModelScope.launch {
            val vacancy = vacancyRepository.getVacancy(id)
            if (vacancy == null) {
                eventChannel.send(VacancyEditEvent.NavigateBack)
                return@launch
            }
            cv = vacancy.cv
            createdAt = vacancy.createdAt
            updateForm {
                it.copy(
                    isLoading = false,
                    country = countryUi(vacancy.countryCode),
                    companyName = vacancy.companyName,
                    positionTitle = vacancy.positionTitle,
                    sourceSite = vacancy.sourceSite,
                    link = vacancy.link,
                    isRecruiterContact = vacancy.isRecruiterContact,
                    cvName = vacancy.cv.displayName,
                    cvSize = vacancy.cv.sizeBytes.toFileSizeText(),
                    appliedDate = vacancy.appliedDate,
                    salary = vacancy.salary.orEmpty(),
                    notes = vacancy.notes.orEmpty(),
                    progress = vacancy.progress
                )
            }
        }
    }

    private fun attachCv(uri: String) {
        state = state.copy(isAttachingCv = true)
        viewModelScope.launch {
            cvFileStorage.saveCv(uri)
                .onSuccess { file ->
                    cv = file
                    updateForm {
                        it.copy(
                            isAttachingCv = false,
                            cvName = file.displayName,
                            cvSize = file.sizeBytes.toFileSizeText()
                        )
                    }
                }
                .onFailure { error ->
                    state = state.copy(isAttachingCv = false)
                    eventChannel.send(VacancyEditEvent.ShowError(error.asUiText()))
                }
        }
    }

    private fun openCv() {
        val file = cv ?: return
        viewModelScope.launch {
            cvFileStorage.getCvUri(file)
                .onSuccess { uri -> eventChannel.send(VacancyEditEvent.OpenCv(uri, file.mimeType)) }
                .onFailure { error -> eventChannel.send(VacancyEditEvent.ShowError(error.asUiText())) }
        }
    }

    private fun save() {
        if (!state.canSave) return
        val file = cv ?: return
        val countryCode = state.country?.code ?: return
        val now = Instant.now()
        val vacancy = Vacancy(
            id = vacancyId ?: UUID.randomUUID().toString(),
            countryCode = countryCode,
            companyName = state.companyName.trim(),
            positionTitle = state.positionTitle.trim(),
            sourceSite = state.sourceSite.trim(),
            link = if (state.link.isBlank()) "" else state.link.toNormalizedLink(),
            isRecruiterContact = state.isRecruiterContact,
            cv = file,
            appliedDate = state.appliedDate,
            salary = state.salary.trim().ifBlank { null },
            notes = state.notes.trim().ifBlank { null },
            progress = state.progress,
            createdAt = createdAt ?: now,
            updatedAt = now
        )
        state = state.copy(isSaving = true, canSave = false)
        viewModelScope.launch {
            vacancyRepository.upsertVacancy(vacancy)
                .onSuccess { eventChannel.send(VacancyEditEvent.NavigateBack) }
                .onFailure { error ->
                    state = state.copy(isSaving = false, canSave = true)
                    eventChannel.send(VacancyEditEvent.ShowError(error.asUiText()))
                }
        }
    }

    private fun delete() {
        val id = vacancyId ?: return
        state = state.copy(isDeleteDialogVisible = false)
        viewModelScope.launch {
            vacancyRepository.deleteVacancy(id)
            eventChannel.send(VacancyEditEvent.NavigateBack)
        }
    }

    private fun updateForm(transform: (VacancyEditState) -> VacancyEditState) {
        val updated = transform(state)
        state = updated.copy(canSave = canSave(updated))
        saveForm()
    }

    private fun isLinkAcceptable(form: VacancyEditState): Boolean {
        return if (form.link.isBlank()) form.isRecruiterContact else form.link.isValidVacancyLink()
    }

    private fun canSave(form: VacancyEditState): Boolean {
        return form.country != null &&
            form.companyName.isNotBlank() &&
            isLinkAcceptable(form) &&
            cv != null &&
            !form.isAttachingCv &&
            !form.isSaving &&
            !form.isLoading
    }

    private fun saveForm() {
        savedStateHandle[KEY_FORM_SAVED] = true
        savedStateHandle[KEY_COUNTRY] = state.country?.code
        savedStateHandle[KEY_COMPANY] = state.companyName
        savedStateHandle[KEY_POSITION] = state.positionTitle
        savedStateHandle[KEY_SITE] = state.sourceSite
        savedStateHandle[KEY_LINK] = state.link
        savedStateHandle[KEY_RECRUITER_CONTACT] = state.isRecruiterContact
        savedStateHandle[KEY_APPLIED_EPOCH_DAY] = state.appliedDate?.toEpochDay()
        savedStateHandle[KEY_SALARY] = state.salary
        savedStateHandle[KEY_NOTES] = state.notes
        savedStateHandle[KEY_STAGE] = state.progress.currentStage.ordinal
        savedStateHandle[KEY_REJECTED] = state.progress.isRejected
        savedStateHandle[KEY_CV_STORED_NAME] = cv?.storedFileName
        savedStateHandle[KEY_CV_DISPLAY_NAME] = cv?.displayName
        savedStateHandle[KEY_CV_MIME_TYPE] = cv?.mimeType
        savedStateHandle[KEY_CV_SIZE] = cv?.sizeBytes
        savedStateHandle[KEY_CREATED_AT] = createdAt?.toEpochMilli()
    }

    private fun restoreForm() {
        val storedName = savedStateHandle.get<String>(KEY_CV_STORED_NAME)
        cv = storedName?.let {
            CvFile(
                storedFileName = it,
                displayName = savedStateHandle.get<String>(KEY_CV_DISPLAY_NAME) ?: it,
                mimeType = savedStateHandle.get<String>(KEY_CV_MIME_TYPE).orEmpty(),
                sizeBytes = savedStateHandle.get<Long>(KEY_CV_SIZE) ?: 0L
            )
        }
        createdAt = savedStateHandle.get<Long>(KEY_CREATED_AT)?.let(Instant::ofEpochMilli)
        val stage = InterviewStage.entries[savedStateHandle.get<Int>(KEY_STAGE) ?: 0]
        val progress = StageProgression.setRejected(
            StageProgression.toggle(StageProgress(), stage, isChecked = true),
            savedStateHandle.get<Boolean>(KEY_REJECTED) == true
        )
        val link = savedStateHandle.get<String>(KEY_LINK).orEmpty()
        updateForm {
            it.copy(
                country = savedStateHandle.get<String>(KEY_COUNTRY)?.let(::countryUi),
                companyName = savedStateHandle.get<String>(KEY_COMPANY).orEmpty(),
                positionTitle = savedStateHandle.get<String>(KEY_POSITION).orEmpty(),
                sourceSite = savedStateHandle.get<String>(KEY_SITE).orEmpty(),
                link = link,
                isRecruiterContact = savedStateHandle.get<Boolean>(KEY_RECRUITER_CONTACT) == true,
                isLinkErrorVisible = link.isNotBlank() && !link.isValidVacancyLink(),
                cvName = cv?.displayName,
                cvSize = cv?.sizeBytes?.toFileSizeText(),
                appliedDate = savedStateHandle.get<Long>(KEY_APPLIED_EPOCH_DAY)?.let(LocalDate::ofEpochDay),
                salary = savedStateHandle.get<String>(KEY_SALARY).orEmpty(),
                notes = savedStateHandle.get<String>(KEY_NOTES).orEmpty(),
                progress = progress
            )
        }
    }

    private companion object {
        const val KEY_FORM_SAVED = "form_saved"
        const val KEY_COUNTRY = "country"
        const val KEY_COMPANY = "company"
        const val KEY_POSITION = "position"
        const val KEY_SITE = "site"
        const val KEY_LINK = "link"
        const val KEY_RECRUITER_CONTACT = "recruiter_contact"
        const val KEY_APPLIED_EPOCH_DAY = "applied_epoch_day"
        const val KEY_SALARY = "salary"
        const val KEY_NOTES = "notes"
        const val KEY_STAGE = "stage"
        const val KEY_REJECTED = "rejected"
        const val KEY_CV_STORED_NAME = "cv_stored_name"
        const val KEY_CV_DISPLAY_NAME = "cv_display_name"
        const val KEY_CV_MIME_TYPE = "cv_mime_type"
        const val KEY_CV_SIZE = "cv_size"
        const val KEY_CREATED_AT = "created_at"
    }
}
