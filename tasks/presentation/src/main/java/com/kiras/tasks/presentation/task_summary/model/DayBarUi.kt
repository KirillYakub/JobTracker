package com.kiras.tasks.presentation.task_summary.model

data class DayBarUi(
    val label: String,
    val completionRatio: Float,
    val planned: Int,
    val isFuture: Boolean
)
