package com.kiras.statistics.presentation.statistics

import com.kiras.core.presentation.ui.CountryUi
import com.kiras.statistics.presentation.statistics.model.PieSliceUi

data class StatisticsState(
    val slices: List<PieSliceUi> = emptyList(),
    val total: Int = 0,
    val countries: List<CountryUi> = emptyList(),
    val selectedCountryCodes: Set<String> = emptySet(),
    val isLoading: Boolean = true
)
