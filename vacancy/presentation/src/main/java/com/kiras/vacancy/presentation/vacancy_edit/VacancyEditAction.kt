package com.kiras.vacancy.presentation.vacancy_edit

import com.kiras.core.domain.stage.InterviewStage

sealed interface VacancyEditAction {
    data object OnBackClick : VacancyEditAction
    data object OnCountryFieldClick : VacancyEditAction
    data class OnCountrySelect(val countryCode: String) : VacancyEditAction
    data object OnCountryPickerDismiss : VacancyEditAction
    data class OnCompanyNameChange(val value: String) : VacancyEditAction
    data class OnPositionTitleChange(val value: String) : VacancyEditAction
    data class OnSourceSiteChange(val value: String) : VacancyEditAction
    data class OnLinkChange(val value: String) : VacancyEditAction
    data class OnRecruiterContactToggle(val isChecked: Boolean) : VacancyEditAction
    data object OnAttachCvClick : VacancyEditAction
    data class OnCvPicked(val uri: String) : VacancyEditAction
    data object OnOpenCvClick : VacancyEditAction
    data object OnAppliedDateClick : VacancyEditAction
    data class OnAppliedDateSelect(val epochDay: Long?) : VacancyEditAction
    data object OnAppliedDatePickerDismiss : VacancyEditAction
    data class OnSalaryChange(val value: String) : VacancyEditAction
    data class OnNotesChange(val value: String) : VacancyEditAction
    data class OnStageToggle(val stage: InterviewStage, val isChecked: Boolean) : VacancyEditAction
    data class OnRejectedToggle(val isRejected: Boolean) : VacancyEditAction
    data object OnSaveClick : VacancyEditAction
    data object OnDeleteClick : VacancyEditAction
    data object OnDeleteConfirm : VacancyEditAction
    data object OnDeleteDismiss : VacancyEditAction
}
