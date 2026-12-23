package com.kiras.tasks.data.mappers

import com.kiras.core.database.entity.DailyTaskEntity
import com.kiras.tasks.domain.task.DailyTask
import java.time.Instant
import java.time.LocalDate

fun DailyTaskEntity.toDailyTask(): DailyTask {
    return DailyTask(
        id = id,
        date = LocalDate.ofEpochDay(dateEpochDay),
        title = title,
        note = note,
        isTimed = isTimed,
        targetMinutes = targetMinutes,
        accumulatedMillis = accumulatedMillis,
        runningSince = runningSinceMillis?.let(Instant::ofEpochMilli),
        isManuallyCompleted = isManuallyCompleted,
        completionNote = completionNote,
        createdAt = Instant.ofEpochMilli(createdAtMillis),
        updatedAt = Instant.ofEpochMilli(updatedAtMillis)
    )
}

fun DailyTask.toDailyTaskEntity(): DailyTaskEntity {
    return DailyTaskEntity(
        id = id,
        dateEpochDay = date.toEpochDay(),
        title = title,
        note = note,
        isTimed = isTimed,
        targetMinutes = targetMinutes,
        accumulatedMillis = accumulatedMillis,
        runningSinceMillis = runningSince?.toEpochMilli(),
        isManuallyCompleted = isManuallyCompleted,
        completionNote = completionNote,
        createdAtMillis = createdAt.toEpochMilli(),
        updatedAtMillis = updatedAt.toEpochMilli()
    )
}
