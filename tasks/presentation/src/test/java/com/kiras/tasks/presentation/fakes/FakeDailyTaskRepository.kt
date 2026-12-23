package com.kiras.tasks.presentation.fakes

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.tasks.domain.task.DailyTask
import com.kiras.tasks.domain.task.DailyTaskRepository
import com.kiras.tasks.domain.task.TaskId
import com.kiras.tasks.domain.task.TaskTimer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate

class FakeDailyTaskRepository : DailyTaskRepository {

    val tasks = MutableStateFlow<List<DailyTask>>(emptyList())

    override fun observeTasks(date: LocalDate): Flow<List<DailyTask>> = observeTasks(date, date)

    override fun observeTasks(from: LocalDate, to: LocalDate): Flow<List<DailyTask>> {
        return tasks.map { list -> list.filter { it.date >= from && it.date <= to } }
    }

    override fun observeTask(id: TaskId): Flow<DailyTask?> = tasks.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getTasks(from: LocalDate, to: LocalDate): List<DailyTask> {
        return tasks.value.filter { it.date >= from && it.date <= to }
    }

    override suspend fun hasTasks(date: LocalDate): Boolean = tasks.value.any { it.date == date }

    override suspend fun upsertTask(task: DailyTask): EmptyResult<DataError.Local> {
        tasks.value = tasks.value.filterNot { it.id == task.id } + task
        return Result.Success(Unit)
    }

    override suspend fun deleteTask(id: TaskId) {
        tasks.value = tasks.value.filterNot { it.id == id }
    }

    override suspend fun startTimer(id: TaskId, now: Instant): EmptyResult<DataError.Local> {
        tasks.value = tasks.value.map { task ->
            if (task.id == id) TaskTimer.start(task, now) else TaskTimer.stop(task, now)
        }
        return Result.Success(Unit)
    }

    override suspend fun stopTimer(id: TaskId, now: Instant): EmptyResult<DataError.Local> {
        tasks.value = tasks.value.map { task -> if (task.id == id) TaskTimer.stop(task, now) else task }
        return Result.Success(Unit)
    }
}
