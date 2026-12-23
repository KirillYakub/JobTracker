package com.kiras.tasks.presentation.task_summary

import com.kiras.tasks.domain.summary.SummaryPeriod
import com.kiras.tasks.presentation.task_summary.model.DayBarUi
import com.kiras.tasks.presentation.task_summary.model.RatingCountUi
import com.kiras.tasks.presentation.task_summary.model.SkippedTaskUi

data class TaskSummaryState(
    val period: SummaryPeriod = SummaryPeriod.WEEK,
    val rangeText: String = "",
    val planned: Int = 0,
    val completed: Int = 0,
    val trackedText: String = "0m",
    val averagePercent: Int? = null,
    val ratingCounts: List<RatingCountUi> = emptyList(),
    val days: List<DayBarUi> = emptyList(),
    val skipped: List<SkippedTaskUi> = emptyList(),
    val daysWithoutPlan: Int = 0,
    val canGoNext: Boolean = false,
    val isLoading: Boolean = true
)
