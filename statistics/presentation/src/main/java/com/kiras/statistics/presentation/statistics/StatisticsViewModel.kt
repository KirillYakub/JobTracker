package com.kiras.statistics.presentation.statistics

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.core.presentation.ui.countryUi
import com.kiras.statistics.domain.ResponseSlice
import com.kiras.statistics.domain.ResponseStatisticsCalculator
import com.kiras.statistics.domain.StatisticsRepository
import com.kiras.statistics.presentation.statistics.model.PieSliceUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModel(
    private val statisticsRepository: StatisticsRepository
) : ViewModel() {

    var state by mutableStateOf(StatisticsState())
        private set

    private val selectedCountryCodes = MutableStateFlow<Set<String>>(emptySet())

    init {
        selectedCountryCodes
            .flatMapLatest { codes -> statisticsRepository.observeStageProgress(codes) }
            .map(ResponseStatisticsCalculator::calculate)
            .onEach { statistics ->
                val total = statistics.total
                state = state.copy(
                    total = total,
                    slices = ResponseSlice.entries.mapNotNull { slice ->
                        val count = statistics.counts[slice] ?: 0
                        if (count == 0) null else PieSliceUi(slice, count, count.toFloat() / total)
                    },
                    isLoading = false
                )
            }
            .launchIn(viewModelScope)

        statisticsRepository.observeCountryCodes()
            .onEach { codes ->
                val remainingSelection = selectedCountryCodes.value.intersect(codes.toSet())
                selectedCountryCodes.value = remainingSelection
                state = state.copy(
                    countries = codes.map(::countryUi).sortedBy { it.name },
                    selectedCountryCodes = remainingSelection
                )
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: StatisticsAction) {
        when (action) {
            StatisticsAction.OnAllCountriesClick -> updateCountrySelection(emptySet())
            is StatisticsAction.OnCountryFilterToggle -> {
                val codes = selectedCountryCodes.value
                updateCountrySelection(
                    if (action.countryCode in codes) codes - action.countryCode else codes + action.countryCode
                )
            }
        }
    }

    private fun updateCountrySelection(codes: Set<String>) {
        selectedCountryCodes.value = codes
        state = state.copy(selectedCountryCodes = codes)
    }
}
