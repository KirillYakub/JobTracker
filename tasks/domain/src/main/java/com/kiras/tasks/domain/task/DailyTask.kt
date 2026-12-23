package com.kiras.tasks.domain.task

import java.time.Instant
import java.time.LocalDate

typealias TaskId = String

data class DailyTask(
    val id: TaskId,
    val date: LocalDate,
    val title: String,
    val note: String,
    val isTimed: Boolean,
    val targetMinutes: Int,
    val accumulatedMillis: Long,
    val runningSince: Instant?,
    val isManuallyCompleted: Boolean,
    val completionNote: String,
    val createdAt: Instant,
    val updatedAt: Instant
)
