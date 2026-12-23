package com.kiras.tasks.presentation.task_timer

import com.kiras.core.presentation.ui.UiText

sealed interface TaskTimerEvent {
    data object NavigateBack : TaskTimerEvent
    data class ShowMessage(val message: UiText) : TaskTimerEvent
}
