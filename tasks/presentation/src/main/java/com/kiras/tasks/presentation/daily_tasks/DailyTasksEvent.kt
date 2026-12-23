package com.kiras.tasks.presentation.daily_tasks

import com.kiras.core.presentation.ui.UiText

sealed interface DailyTasksEvent {
    data class OpenTimer(val taskId: String) : DailyTasksEvent
    data class ShowMessage(val message: UiText) : DailyTasksEvent
}
