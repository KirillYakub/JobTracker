package com.kiras.vacancy.data

import android.database.sqlite.SQLiteFullException
import android.os.Environment
import com.kiras.core.database.dao.VacancyDao
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.data.export.DownloadsFileWriter
import com.kiras.vacancy.data.export.XlsxVacancyWriter
import com.kiras.vacancy.data.mappers.toVacancy
import com.kiras.vacancy.data.mappers.toVacancyEntity
import com.kiras.vacancy.domain.cv.CvFileStorage
import com.kiras.vacancy.domain.export.ExportedFile
import com.kiras.vacancy.domain.vacancy.Vacancy
import com.kiras.vacancy.domain.vacancy.VacancyId
import com.kiras.vacancy.domain.vacancy.VacancyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class VacancyRepositoryImpl(
    private val vacancyDao: VacancyDao,
    private val cvFileStorage: CvFileStorage,
    private val xlsxVacancyWriter: XlsxVacancyWriter,
    private val downloadsFileWriter: DownloadsFileWriter,
    private val applicationScope: CoroutineScope
) : VacancyRepository {

    override fun observeVacancies(countryCodes: Set<String>): Flow<List<Vacancy>> {
        val entities = if (countryCodes.isEmpty()) {
            vacancyDao.observeVacancies()
        } else {
            vacancyDao.observeVacanciesByCountries(countryCodes.toList())
        }
        return entities.map { list -> list.map { it.toVacancy() } }
    }

    override fun observeCountryCodes(): Flow<List<String>> = vacancyDao.observeCountryCodes()

    override suspend fun getVacancy(id: VacancyId): Vacancy? {
        return withContext(Dispatchers.IO) {
            vacancyDao.getVacancyById(id)?.toVacancy()
        }
    }

    override suspend fun upsertVacancy(vacancy: Vacancy): EmptyResult<DataError.Local> {
        return applicationScope.async<EmptyResult<DataError.Local>>(Dispatchers.IO) {
            val previousCvFileName = vacancyDao.getVacancyById(vacancy.id)?.cvStoredFileName
            try {
                vacancyDao.upsertVacancy(vacancy.toVacancyEntity())
            } catch (e: SQLiteFullException) {
                return@async Result.Error(DataError.Local.DISK_FULL)
            }
            if (previousCvFileName != null && previousCvFileName != vacancy.cv.storedFileName) {
                cvFileStorage.deleteCv(previousCvFileName)
            }
            Result.Success(Unit)
        }.await()
    }

    override suspend fun deleteVacancy(id: VacancyId) {
        applicationScope.launch(Dispatchers.IO) {
            vacancyDao.deleteVacancyById(id)
        }.join()
    }

    override suspend fun deleteUnusedCvFiles() {
        withContext(Dispatchers.IO) {
            cvFileStorage.deleteFilesExcept(vacancyDao.getCvStoredFileNames().toSet())
        }
    }

    override suspend fun exportVacancies(): Result<ExportedFile, DataError.Local> {
        return applicationScope.async<Result<ExportedFile, DataError.Local>>(Dispatchers.IO) {
            val vacancies = vacancyDao.getVacancies().map { it.toVacancy() }
            val fileName = EXPORT_FILE_PREFIX + LocalDateTime.now().format(DateTimeFormatter.ofPattern(EXPORT_DATE_PATTERN)) + EXPORT_FILE_EXTENSION
            try {
                val uri = downloadsFileWriter.write(fileName, XLSX_MIME_TYPE) { output ->
                    xlsxVacancyWriter.write(vacancies, output)
                }
                Result.Success(ExportedFile(uri = uri, fileName = fileName, mimeType = XLSX_MIME_TYPE))
            } catch (e: SecurityException) {
                Result.Error(DataError.Local.FILE_ACCESS_FAILED)
            } catch (e: IOException) {
                @Suppress("DEPRECATION")
                val freeSpace = Environment.getExternalStorageDirectory().usableSpace
                Result.Error(if (freeSpace == 0L) DataError.Local.DISK_FULL else DataError.Local.FILE_ACCESS_FAILED)
            }
        }.await()
    }

    private companion object {
        const val XLSX_MIME_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        const val EXPORT_FILE_PREFIX = "JobTracker_"
        const val EXPORT_FILE_EXTENSION = ".xlsx"
        const val EXPORT_DATE_PATTERN = "yyyy-MM-dd_HH-mm-ss"
    }
}
