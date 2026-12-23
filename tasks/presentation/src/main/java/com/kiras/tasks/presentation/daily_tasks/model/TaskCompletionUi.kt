package com.kiras.tasks.presentation.daily_tasks.model

data class TaskCompletionUi(
    val taskId: String,
    val title: String,
    val note: String = ""
)
