package com.kiras.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kiras.core.database.entity.VacancyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VacancyDao {

    @Query("SELECT * FROM vacancies ORDER BY createdAtMillis DESC")
    fun observeVacancies(): Flow<List<VacancyEntity>>

    @Query("SELECT * FROM vacancies WHERE countryCode IN (:countryCodes) ORDER BY createdAtMillis DESC")
    fun observeVacanciesByCountries(countryCodes: List<String>): Flow<List<VacancyEntity>>

    @Query("SELECT DISTINCT countryCode FROM vacancies ORDER BY countryCode")
    fun observeCountryCodes(): Flow<List<String>>

    @Query("SELECT * FROM vacancies ORDER BY createdAtMillis DESC")
    suspend fun getVacancies(): List<VacancyEntity>

    @Query("SELECT * FROM vacancies WHERE id = :id")
    suspend fun getVacancyById(id: String): VacancyEntity?

    @Query("SELECT COUNT(*) FROM vacancies")
    fun observeVacancyCount(): Flow<Int>

    @Query("SELECT cvStoredFileName FROM vacancies")
    suspend fun getCvStoredFileNames(): List<String>

    @Upsert
    suspend fun upsertVacancy(vacancy: VacancyEntity)

    @Upsert
    suspend fun upsertVacancies(vacancies: List<VacancyEntity>)

    @Query("DELETE FROM vacancies WHERE id = :id")
    suspend fun deleteVacancyById(id: String)
}
