package com.kiras.vacancy.presentation.vacancy_list

import com.kiras.core.domain.stage.InterviewStage

sealed interface VacancyListAction {
    data object OnAddVacancyClick : VacancyListAction
    data class OnVacancyClick(val vacancyId: String) : VacancyListAction
    data object OnAllCountriesClick : VacancyListAction
    data class OnCountryFilterToggle(val countryCode: String) : VacancyListAction
    data class OnStageToggle(val vacancyId: String, val stage: InterviewStage, val isChecked: Boolean) : VacancyListAction
    data class OnRejectedToggle(val vacancyId: String, val isRejected: Boolean) : VacancyListAction
    data class OnLinkClick(val vacancyId: String) : VacancyListAction
    data class OnCvClick(val vacancyId: String) : VacancyListAction
    data class OnDeleteClick(val vacancyId: String) : VacancyListAction
    data object OnUndoDeleteClick : VacancyListAction
    data object OnMenuClick : VacancyListAction
    data object OnMenuDismiss : VacancyListAction
    data object OnExportClick : VacancyListAction
    data object OnExportBackupClick : VacancyListAction
    data object OnImportBackupClick : VacancyListAction
    data class OnBackupFilePick(val uri: String) : VacancyListAction
}
