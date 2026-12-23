package com.kiras.statistics.presentation.fakes

import com.kiras.core.domain.stage.StageProgress
import com.kiras.statistics.domain.StatisticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeStatisticsRepository : StatisticsRepository {

    val progressByCountry = MutableStateFlow<Map<String, List<StageProgress>>>(emptyMap())

    override fun observeStageProgress(countryCodes: Set<String>): Flow<List<StageProgress>> {
        return progressByCountry.map { byCountry ->
            byCountry.filterKeys { countryCodes.isEmpty() || it in countryCodes }.values.flatten()
        }
    }

    override fun observeCountryCodes(): Flow<List<String>> {
        return progressByCountry.map { byCountry -> byCountry.filterValues { it.isNotEmpty() }.keys.sorted() }
    }
}
