package com.kiras.vacancy.presentation.vacancy_list

import com.kiras.core.presentation.ui.CountryUi
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyRowUi

data class VacancyListState(
    val vacancies: List<VacancyRowUi> = emptyList(),
    val countries: List<CountryUi> = emptyList(),
    val selectedCountryCodes: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val isExporting: Boolean = false,
    val isBackupInProgress: Boolean = false,
    val isMenuExpanded: Boolean = false
)
