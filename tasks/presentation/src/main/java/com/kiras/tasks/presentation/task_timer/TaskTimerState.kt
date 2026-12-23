package com.kiras.tasks.presentation.task_timer

import com.kiras.tasks.domain.task.TaskRating

data class TaskTimerState(
    val title: String = "",
    val isTimed: Boolean = true,
    val elapsedText: String = "0:00:00",
    val targetText: String = "",
    val percent: Int = 0,
    val rating: TaskRating? = null,
    val nextRating: TaskRating? = null,
    val nextRatingInText: String = "",
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    val hasStarted: Boolean = false,
    val completionNote: String = "",
    val isLoading: Boolean = true
)
