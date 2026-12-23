package com.kiras.tasks.domain.task

data class TaskProgress(
    val elapsedMillis: Long,
    val percent: Int,
    val rating: TaskRating?,
    val isCompleted: Boolean,
    val isRunning: Boolean
)
