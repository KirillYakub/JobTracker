package com.kiras.vacancy.presentation.vacancy_edit

import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.presentation.ui.CountryUi
import java.time.LocalDate

data class VacancyEditState(
    val isNewVacancy: Boolean = true,
    val isLoading: Boolean = false,
    val allCountries: List<CountryUi> = emptyList(),
    val country: CountryUi? = null,
    val companyName: String = "",
    val positionTitle: String = "",
    val sourceSite: String = "",
    val link: String = "",
    val isRecruiterContact: Boolean = false,
    val isLinkErrorVisible: Boolean = false,
    val cvName: String? = null,
    val cvSize: String? = null,
    val isAttachingCv: Boolean = false,
    val appliedDate: LocalDate? = null,
    val salary: String = "",
    val notes: String = "",
    val progress: StageProgress = StageProgress(),
    val isCountryPickerVisible: Boolean = false,
    val isDatePickerVisible: Boolean = false,
    val isDeleteDialogVisible: Boolean = false,
    val isSaving: Boolean = false,
    val canSave: Boolean = false
)
