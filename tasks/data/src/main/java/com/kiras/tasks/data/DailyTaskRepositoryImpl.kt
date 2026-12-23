package com.kiras.tasks.data

import android.database.sqlite.SQLiteFullException
import androidx.room.withTransaction
import com.kiras.core.database.JobTrackerDatabase
import com.kiras.core.database.dao.DailyTaskDao
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.tasks.data.mappers.toDailyTask
import com.kiras.tasks.data.mappers.toDailyTaskEntity
import com.kiras.tasks.domain.task.DailyTask
import com.kiras.tasks.domain.task.DailyTaskRepository
import com.kiras.tasks.domain.task.TaskId
import com.kiras.tasks.domain.task.TaskTimer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate

class DailyTaskRepositoryImpl(
    private val database: JobTrackerDatabase,
    private val dailyTaskDao: DailyTaskDao,
    private val applicationScope: CoroutineScope
) : DailyTaskRepository {

    override fun observeTasks(date: LocalDate): Flow<List<DailyTask>> = observeTasks(date, date)

    override fun observeTasks(from: LocalDate, to: LocalDate): Flow<List<DailyTask>> {
        return dailyTaskDao.observeTasksBetween(from.toEpochDay(), to.toEpochDay())
            .map { list -> list.map { it.toDailyTask() } }
    }

    override fun observeTask(id: TaskId): Flow<DailyTask?> {
        return dailyTaskDao.observeTaskById(id).map { it?.toDailyTask() }
    }

    override suspend fun getTasks(from: LocalDate, to: LocalDate): List<DailyTask> {
        return withContext(Dispatchers.IO) {
            dailyTaskDao.getTasksBetween(from.toEpochDay(), to.toEpochDay()).map { it.toDailyTask() }
        }
    }

    override suspend fun hasTasks(date: LocalDate): Boolean {
        return withContext(Dispatchers.IO) { dailyTaskDao.countTasksForDay(date.toEpochDay()) > 0 }
    }

    override suspend fun upsertTask(task: DailyTask): EmptyResult<DataError.Local> {
        return applicationScope.async<EmptyResult<DataError.Local>>(Dispatchers.IO) {
            try {
                dailyTaskDao.upsertTask(task.toDailyTaskEntity())
                Result.Success(Unit)
            } catch (e: SQLiteFullException) {
                Result.Error(DataError.Local.DISK_FULL)
            }
        }.await()
    }

    override suspend fun deleteTask(id: TaskId) {
        applicationScope.launch(Dispatchers.IO) { dailyTaskDao.deleteTaskById(id) }.join()
    }

    override suspend fun startTimer(id: TaskId, now: Instant): EmptyResult<DataError.Local> {
        return applicationScope.async<EmptyResult<DataError.Local>>(Dispatchers.IO) {
            try {
                database.withTransaction {
                    val target = dailyTaskDao.getTaskById(id) ?: return@withTransaction
                    val stopped = dailyTaskDao.getRunningTasks()
                        .filter { it.id != id }
                        .map { TaskTimer.stop(it.toDailyTask(), now).toDailyTaskEntity() }
                    val started = TaskTimer.start(target.toDailyTask(), now).toDailyTaskEntity()
                    dailyTaskDao.upsertTasks(stopped + started)
                }
                Result.Success(Unit)
            } catch (e: SQLiteFullException) {
                Result.Error(DataError.Local.DISK_FULL)
            }
        }.await()
    }

    override suspend fun stopTimer(id: TaskId, now: Instant): EmptyResult<DataError.Local> {
        return applicationScope.async<EmptyResult<DataError.Local>>(Dispatchers.IO) {
            try {
                val task = dailyTaskDao.getTaskById(id)
                if (task != null) {
                    dailyTaskDao.upsertTask(TaskTimer.stop(task.toDailyTask(), now).toDailyTaskEntity())
                }
                Result.Success(Unit)
            } catch (e: SQLiteFullException) {
                Result.Error(DataError.Local.DISK_FULL)
            }
        }.await()
    }
}
