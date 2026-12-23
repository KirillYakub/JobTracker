package com.kiras.vacancy.domain.vacancy

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.domain.export.ExportedFile
import kotlinx.coroutines.flow.Flow

interface VacancyRepository {

    fun observeVacancies(countryCodes: Set<String>): Flow<List<Vacancy>>

    fun observeCountryCodes(): Flow<List<String>>

    suspend fun getVacancy(id: VacancyId): Vacancy?

    suspend fun upsertVacancy(vacancy: Vacancy): EmptyResult<DataError.Local>

    suspend fun deleteVacancy(id: VacancyId)

    suspend fun deleteUnusedCvFiles()

    suspend fun exportVacancies(): Result<ExportedFile, DataError.Local>
}
