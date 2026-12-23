package com.kiras.statistics.domain

import com.kiras.core.domain.stage.StageProgress
import kotlinx.coroutines.flow.Flow

interface StatisticsRepository {

    fun observeStageProgress(countryCodes: Set<String>): Flow<List<StageProgress>>

    fun observeCountryCodes(): Flow<List<String>>
}
