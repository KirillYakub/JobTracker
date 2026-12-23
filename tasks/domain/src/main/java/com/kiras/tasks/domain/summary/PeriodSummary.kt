package com.kiras.tasks.domain.summary

import com.kiras.tasks.domain.task.TaskRating

data class PeriodSummary(
    val period: SummaryPeriod,
    val range: DateRange,
    val planned: Int,
    val completed: Int,
    val skipped: List<SkippedTask>,
    val trackedMillis: Long,
    val averagePercent: Int?,
    val ratingCounts: Map<TaskRating, Int>,
    val days: List<DaySummary>,
    val daysWithoutPlan: Int
)
