package com.kiras.tasks.domain.testutil

import com.kiras.tasks.domain.task.DailyTask
import java.time.Instant
import java.time.LocalDate

fun dailyTask(
    id: String = "1",
    date: LocalDate = LocalDate.of(2026, 12, 23),
    title: String = "Learn English",
    isTimed: Boolean = true,
    targetMinutes: Int = 180,
    accumulatedMillis: Long = 0L,
    runningSince: Instant? = null,
    isManuallyCompleted: Boolean = false
): DailyTask {
    return DailyTask(
        id = id,
        date = date,
        title = title,
        note = "",
        isTimed = isTimed,
        targetMinutes = targetMinutes,
        accumulatedMillis = accumulatedMillis,
        runningSince = runningSince,
        isManuallyCompleted = isManuallyCompleted,
        completionNote = "",
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )
}
