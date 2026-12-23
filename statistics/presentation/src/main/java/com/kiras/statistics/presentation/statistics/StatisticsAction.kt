package com.kiras.statistics.presentation.statistics

sealed interface StatisticsAction {
    data object OnAllCountriesClick : StatisticsAction
    data class OnCountryFilterToggle(val countryCode: String) : StatisticsAction
}
