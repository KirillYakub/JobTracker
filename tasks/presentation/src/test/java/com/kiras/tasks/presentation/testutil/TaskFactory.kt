package com.kiras.tasks.presentation.testutil

import com.kiras.tasks.domain.task.DailyTask
import java.time.Instant
import java.time.LocalDate

fun testTask(
    id: String = "1",
    date: LocalDate = LocalDate.of(2026, 12, 23),
    title: String = "Learn English",
    isTimed: Boolean = true,
    targetMinutes: Int = 180,
    accumulatedMillis: Long = 0L
): DailyTask {
    return DailyTask(
        id = id,
        date = date,
        title = title,
        note = "",
        isTimed = isTimed,
        targetMinutes = targetMinutes,
        accumulatedMillis = accumulatedMillis,
        runningSince = null,
        isManuallyCompleted = false,
        completionNote = "",
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )
}
