package com.kiras.vacancy.presentation.vacancy_list

import com.kiras.core.presentation.ui.UiText

sealed interface VacancyListEvent {
    data class OpenLink(val url: String) : VacancyListEvent
    data class OpenCv(val uri: String, val mimeType: String) : VacancyListEvent
    data class ShowUndoDelete(val companyName: String) : VacancyListEvent
    data class ShowExportSaved(val uri: String, val fileName: String, val mimeType: String) : VacancyListEvent
    data class ShowImportFinished(val importedVacancies: Int, val upToDateVacancies: Int) : VacancyListEvent
    data class ShowError(val message: UiText) : VacancyListEvent
}
