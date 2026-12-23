package com.kiras.vacancy.data.backup

import android.content.Context
import android.database.sqlite.SQLiteFullException
import android.os.Environment
import androidx.core.net.toUri
import com.kiras.core.database.dao.RewardDao
import com.kiras.core.database.dao.VacancyDao
import com.kiras.core.database.entity.VacancyEntity
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.data.export.DownloadsFileWriter
import com.kiras.vacancy.data.mappers.toRewardClaimBackupDto
import com.kiras.vacancy.data.mappers.toRewardClaimEntity
import com.kiras.vacancy.data.mappers.toRewardRuleBackupDto
import com.kiras.vacancy.data.mappers.toRewardRuleEntity
import com.kiras.vacancy.data.mappers.toVacancyBackupDto
import com.kiras.vacancy.data.mappers.toVacancyEntity
import com.kiras.vacancy.domain.backup.BackupImportResult
import com.kiras.vacancy.domain.backup.BackupRepository
import com.kiras.vacancy.domain.cv.CvFile
import com.kiras.vacancy.domain.cv.CvFileStorage
import com.kiras.vacancy.domain.export.ExportedFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream
import java.io.FileNotFoundException
import java.io.IOException
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64

@OptIn(ExperimentalSerializationApi::class)
class BackupRepositoryImpl(
    private val context: Context,
    private val vacancyDao: VacancyDao,
    private val rewardDao: RewardDao,
    private val cvFileStorage: CvFileStorage,
    private val downloadsFileWriter: DownloadsFileWriter,
    private val applicationScope: CoroutineScope
) : BackupRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun exportBackup(): Result<ExportedFile, DataError.Local> {
        return applicationScope.async<Result<ExportedFile, DataError.Local>>(Dispatchers.IO) {
            val backup = createBackup()
            val fileName = EXPORT_FILE_PREFIX + LocalDateTime.now().format(DateTimeFormatter.ofPattern(EXPORT_DATE_PATTERN)) + EXPORT_FILE_EXTENSION
            try {
                val uri = downloadsFileWriter.write(fileName, JSON_MIME_TYPE) { output ->
                    json.encodeToStream(BackupDto.serializer(), backup, output)
                }
                Result.Success(ExportedFile(uri = uri, fileName = fileName, mimeType = JSON_MIME_TYPE))
            } catch (e: SecurityException) {
                Result.Error(DataError.Local.FILE_ACCESS_FAILED)
            } catch (e: IOException) {
                @Suppress("DEPRECATION")
                val freeSpace = Environment.getExternalStorageDirectory().usableSpace
                Result.Error(if (freeSpace == 0L) DataError.Local.DISK_FULL else DataError.Local.FILE_ACCESS_FAILED)
            }
        }.await()
    }

    override suspend fun importBackup(sourceUri: String): Result<BackupImportResult, DataError.Local> {
        return applicationScope.async<Result<BackupImportResult, DataError.Local>>(Dispatchers.IO) {
            val backup = when (val result = readBackup(sourceUri)) {
                is Result.Error -> return@async result
                is Result.Success -> result.data
            }
            if (!isValid(backup)) {
                return@async Result.Error(DataError.Local.INVALID_BACKUP_FILE)
            }
            val existingVacancies = vacancyDao.getVacancies().associateBy { it.id }
            val newerVacancies = backup.vacancies.filter { dto ->
                val existing = existingVacancies[dto.id]
                existing == null || existing.updatedAtMillis < dto.updatedAtMillis
            }
            val cvContents = backup.cvFiles.associate { it.id to it.base64 }
            val writtenCvFiles = mutableListOf<String>()
            val entities = mutableListOf<VacancyEntity>()
            for (dto in newerVacancies) {
                val base64 = dto.cvContentId?.let(cvContents::get)
                val cv = when (val result = restoreCv(dto, base64, existingVacancies[dto.id])) {
                    is Result.Error -> {
                        writtenCvFiles.forEach { cvFileStorage.deleteCv(it) }
                        return@async result
                    }
                    is Result.Success -> result.data
                }
                if (base64 != null) writtenCvFiles += cv.storedFileName
                entities += dto.toVacancyEntity(cv)
            }
            val knownRuleIds = backup.rewardRules.map { it.id }.toSet() + rewardDao.getRules().map { it.id }
            try {
                rewardDao.insertRules(backup.rewardRules.map { it.toRewardRuleEntity() })
                rewardDao.insertClaims(backup.rewardClaims.filter { it.ruleId in knownRuleIds }.map { it.toRewardClaimEntity() })
                vacancyDao.upsertVacancies(entities)
            } catch (e: SQLiteFullException) {
                writtenCvFiles.forEach { cvFileStorage.deleteCv(it) }
                return@async Result.Error(DataError.Local.DISK_FULL)
            }
            entities.forEach { entity ->
                val previousCvFileName = existingVacancies[entity.id]?.cvStoredFileName
                if (previousCvFileName != null && previousCvFileName != entity.cvStoredFileName) {
                    cvFileStorage.deleteCv(previousCvFileName)
                }
            }
            Result.Success(
                BackupImportResult(
                    importedVacancies = entities.size,
                    upToDateVacancies = backup.vacancies.size - entities.size
                )
            )
        }.await()
    }

    private suspend fun createBackup(): BackupDto {
        val cvContents = linkedMapOf<String, String>()
        val vacancies = vacancyDao.getVacancies().map { entity ->
            val bytes = (cvFileStorage.readCvBytes(entity.cvStoredFileName) as? Result.Success)?.data
            val contentId = bytes?.let { content ->
                sha256(content).also { id ->
                    cvContents.getOrPut(id) { Base64.getEncoder().encodeToString(content) }
                }
            }
            entity.toVacancyBackupDto(contentId)
        }
        return BackupDto(
            version = BACKUP_VERSION,
            exportedAtMillis = System.currentTimeMillis(),
            vacancies = vacancies,
            cvFiles = cvContents.map { (id, base64) -> CvContentBackupDto(id = id, base64 = base64) },
            rewardRules = rewardDao.getRules().map { it.toRewardRuleBackupDto() },
            rewardClaims = rewardDao.getClaims().map { it.toRewardClaimBackupDto() }
        )
    }

    private fun readBackup(sourceUri: String): Result<BackupDto, DataError.Local> {
        return try {
            val input = context.contentResolver.openInputStream(sourceUri.toUri())
                ?: return Result.Error(DataError.Local.FILE_NOT_FOUND)
            Result.Success(input.use { json.decodeFromStream(BackupDto.serializer(), it) })
        } catch (e: FileNotFoundException) {
            Result.Error(DataError.Local.FILE_NOT_FOUND)
        } catch (e: SecurityException) {
            Result.Error(DataError.Local.FILE_ACCESS_FAILED)
        } catch (e: IOException) {
            Result.Error(DataError.Local.FILE_ACCESS_FAILED)
        } catch (e: IllegalArgumentException) {
            Result.Error(DataError.Local.INVALID_BACKUP_FILE)
        }
    }

    private fun isValid(backup: BackupDto): Boolean {
        return backup.version in 1..BACKUP_VERSION &&
            backup.rewardRules.all { it.everyVacancies > 0 } &&
            backup.rewardClaims.all { it.milestone > 0 } &&
            backup.vacancies.map { it.id }.distinct().size == backup.vacancies.size
    }

    private suspend fun restoreCv(
        dto: VacancyBackupDto,
        base64: String?,
        existing: VacancyEntity?
    ): Result<CvFile, DataError.Local> {
        if (base64 == null) {
            return Result.Success(
                CvFile(
                    storedFileName = existing?.cvStoredFileName ?: dto.cvStoredFileName,
                    displayName = existing?.cvDisplayName ?: dto.cvDisplayName,
                    mimeType = existing?.cvMimeType ?: dto.cvMimeType,
                    sizeBytes = existing?.cvSizeBytes ?: dto.cvSizeBytes
                )
            )
        }
        val bytes = try {
            Base64.getDecoder().decode(base64)
        } catch (e: IllegalArgumentException) {
            return Result.Error(DataError.Local.INVALID_BACKUP_FILE)
        }
        return cvFileStorage.saveCvBytes(bytes, dto.cvDisplayName, dto.cvMimeType)
    }

    private fun sha256(bytes: ByteArray): String {
        return MessageDigest.getInstance(HASH_ALGORITHM)
            .digest(bytes)
            .joinToString(separator = "") { "%02x".format(it) }
    }

    private companion object {
        const val BACKUP_VERSION = 1
        const val JSON_MIME_TYPE = "application/json"
        const val EXPORT_FILE_PREFIX = "JobTracker_backup_"
        const val EXPORT_FILE_EXTENSION = ".json"
        const val EXPORT_DATE_PATTERN = "yyyy-MM-dd_HH-mm-ss"
        const val HASH_ALGORITHM = "SHA-256"
    }
}
