package com.kiras.tasks.data.backup

import android.content.Context
import android.database.sqlite.SQLiteFullException
import androidx.core.net.toUri
import com.kiras.core.database.dao.DailyTaskDao
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.tasks.data.mappers.toDailyTaskBackupDto
import com.kiras.tasks.data.mappers.toDailyTaskEntity
import com.kiras.tasks.domain.backup.TaskBackupRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream
import java.io.FileNotFoundException
import java.io.IOException

@OptIn(ExperimentalSerializationApi::class)
class TaskBackupRepositoryImpl(
    private val context: Context,
    private val dailyTaskDao: DailyTaskDao,
    private val applicationScope: CoroutineScope
) : TaskBackupRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun exportTasks(targetUri: String): EmptyResult<DataError.Local> {
        return applicationScope.async<EmptyResult<DataError.Local>>(Dispatchers.IO) {
            val backup = TaskBackupDto(
                version = BACKUP_VERSION,
                exportedAtMillis = System.currentTimeMillis(),
                tasks = dailyTaskDao.getTasks().map { it.toDailyTaskBackupDto() }
            )
            try {
                val output = context.contentResolver.openOutputStream(targetUri.toUri(), WRITE_TRUNCATE_MODE)
                    ?: return@async Result.Error(DataError.Local.FILE_ACCESS_FAILED)
                output.use { json.encodeToStream(TaskBackupDto.serializer(), backup, it) }
                Result.Success(Unit)
            } catch (e: FileNotFoundException) {
                Result.Error(DataError.Local.FILE_NOT_FOUND)
            } catch (e: SecurityException) {
                Result.Error(DataError.Local.FILE_ACCESS_FAILED)
            } catch (e: IOException) {
                Result.Error(DataError.Local.FILE_ACCESS_FAILED)
            }
        }.await()
    }

    override suspend fun importTasks(sourceUri: String): Result<Int, DataError.Local> {
        return applicationScope.async<Result<Int, DataError.Local>>(Dispatchers.IO) {
            val backup = when (val result = readBackup(sourceUri)) {
                is Result.Error -> return@async result
                is Result.Success -> result.data
            }
            val isValid = backup.version in 1..BACKUP_VERSION &&
                backup.tasks.map { it.id }.distinct().size == backup.tasks.size &&
                backup.tasks.all { it.title.isNotBlank() && it.targetMinutes >= 0 && it.accumulatedMillis >= 0 }
            if (!isValid) return@async Result.Error(DataError.Local.INVALID_BACKUP_FILE)
            val existing = dailyTaskDao.getTasks().associateBy { it.id }
            val newer = backup.tasks
                .filter { dto -> existing[dto.id]?.let { it.updatedAtMillis < dto.updatedAtMillis } ?: true }
                .map { it.toDailyTaskEntity() }
            try {
                dailyTaskDao.upsertTasks(newer)
            } catch (e: SQLiteFullException) {
                return@async Result.Error(DataError.Local.DISK_FULL)
            }
            Result.Success(newer.size)
        }.await()
    }

    private fun readBackup(sourceUri: String): Result<TaskBackupDto, DataError.Local> {
        return try {
            val input = context.contentResolver.openInputStream(sourceUri.toUri())
                ?: return Result.Error(DataError.Local.FILE_NOT_FOUND)
            Result.Success(input.use { json.decodeFromStream(TaskBackupDto.serializer(), it) })
        } catch (e: FileNotFoundException) {
            Result.Error(DataError.Local.FILE_NOT_FOUND)
        } catch (e: SecurityException) {
            Result.Error(DataError.Local.FILE_ACCESS_FAILED)
        } catch (e: SerializationException) {
            Result.Error(DataError.Local.INVALID_BACKUP_FILE)
        } catch (e: IllegalArgumentException) {
            Result.Error(DataError.Local.INVALID_BACKUP_FILE)
        } catch (e: IOException) {
            Result.Error(DataError.Local.FILE_ACCESS_FAILED)
        }
    }

    private companion object {
        const val BACKUP_VERSION = 1
        const val WRITE_TRUNCATE_MODE = "wt"
    }
}
