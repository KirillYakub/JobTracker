package com.kiras.vacancy.presentation.vacancy_edit

import com.kiras.core.presentation.ui.UiText

sealed interface VacancyEditEvent {
    data object NavigateBack : VacancyEditEvent
    data class OpenCv(val uri: String, val mimeType: String) : VacancyEditEvent
    data class ShowError(val message: UiText) : VacancyEditEvent
}
