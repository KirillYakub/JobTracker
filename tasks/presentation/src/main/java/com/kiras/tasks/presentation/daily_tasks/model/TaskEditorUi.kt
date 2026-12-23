package com.kiras.tasks.presentation.daily_tasks.model

data class TaskEditorUi(
    val taskId: String? = null,
    val title: String = "",
    val note: String = "",
    val isTimed: Boolean = true,
    val hours: String = "1",
    val minutes: String = "0"
) {
    val targetMinutes: Int
        get() = (hours.toIntOrNull() ?: 0) * 60 + (minutes.toIntOrNull() ?: 0)

    val canSave: Boolean
        get() = title.isNotBlank() && (!isTimed || targetMinutes > 0)
}
