package com.kiras.statistics.data

import com.kiras.core.database.dao.VacancyDao
import com.kiras.core.domain.stage.StageProgress
import com.kiras.statistics.data.mappers.toStageProgress
import com.kiras.statistics.domain.StatisticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StatisticsRepositoryImpl(
    private val vacancyDao: VacancyDao
) : StatisticsRepository {

    override fun observeStageProgress(countryCodes: Set<String>): Flow<List<StageProgress>> {
        val entities = if (countryCodes.isEmpty()) {
            vacancyDao.observeVacancies()
        } else {
            vacancyDao.observeVacanciesByCountries(countryCodes.toList())
        }
        return entities.map { list -> list.map { it.toStageProgress() } }
    }

    override fun observeCountryCodes(): Flow<List<String>> = vacancyDao.observeCountryCodes()
}
