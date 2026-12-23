package com.kiras.tasks.presentation.daily_tasks.model

import com.kiras.tasks.domain.task.TaskRating

data class TaskItemUi(
    val id: String,
    val title: String,
    val note: String,
    val completionNote: String,
    val isTimed: Boolean,
    val isRunning: Boolean,
    val isCompleted: Boolean,
    val hasStarted: Boolean,
    val elapsedText: String,
    val targetText: String,
    val percent: Int,
    val rating: TaskRating?,
    val nextRating: TaskRating?,
    val nextRatingText: String
)
