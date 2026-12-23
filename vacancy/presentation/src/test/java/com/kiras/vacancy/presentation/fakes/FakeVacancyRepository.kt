package com.kiras.vacancy.presentation.fakes

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.domain.export.ExportedFile
import com.kiras.vacancy.domain.vacancy.Vacancy
import com.kiras.vacancy.domain.vacancy.VacancyId
import com.kiras.vacancy.domain.vacancy.VacancyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeVacancyRepository : VacancyRepository {

    val vacancies = MutableStateFlow<List<Vacancy>>(emptyList())
    var upsertError: DataError.Local? = null
    var exportResult: Result<ExportedFile, DataError.Local> = Result.Success(
        ExportedFile(uri = "content://downloads/1", fileName = "JobTracker.xlsx", mimeType = "application/xlsx")
    )
    var deleteUnusedCvFilesCalls = 0
        private set

    override fun observeVacancies(countryCodes: Set<String>): Flow<List<Vacancy>> {
        return vacancies.map { list ->
            list.filter { countryCodes.isEmpty() || it.countryCode in countryCodes }
                .sortedByDescending { it.createdAt }
        }
    }

    override fun observeCountryCodes(): Flow<List<String>> {
        return vacancies.map { list -> list.map { it.countryCode }.distinct().sorted() }
    }

    override suspend fun getVacancy(id: VacancyId): Vacancy? = vacancies.value.find { it.id == id }

    override suspend fun upsertVacancy(vacancy: Vacancy): EmptyResult<DataError.Local> {
        val error = upsertError
        if (error != null) return Result.Error(error)
        vacancies.update { list -> list.filterNot { it.id == vacancy.id } + vacancy }
        return Result.Success(Unit)
    }

    override suspend fun deleteVacancy(id: VacancyId) {
        vacancies.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun deleteUnusedCvFiles() {
        deleteUnusedCvFilesCalls++
    }

    override suspend fun exportVacancies(): Result<ExportedFile, DataError.Local> = exportResult
}
