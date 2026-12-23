package com.kiras.tasks.domain.task

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

interface DailyTaskRepository {

    fun observeTasks(date: LocalDate): Flow<List<DailyTask>>

    fun observeTasks(from: LocalDate, to: LocalDate): Flow<List<DailyTask>>

    fun observeTask(id: TaskId): Flow<DailyTask?>

    suspend fun getTasks(from: LocalDate, to: LocalDate): List<DailyTask>

    suspend fun hasTasks(date: LocalDate): Boolean

    suspend fun upsertTask(task: DailyTask): EmptyResult<DataError.Local>

    suspend fun deleteTask(id: TaskId)

    suspend fun startTimer(id: TaskId, now: Instant): EmptyResult<DataError.Local>

    suspend fun stopTimer(id: TaskId, now: Instant): EmptyResult<DataError.Local>
}
