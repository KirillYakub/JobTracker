package com.kiras.tasks.presentation.task_timer

sealed interface TaskTimerAction {
    data object OnStartClick : TaskTimerAction
    data object OnStopClick : TaskTimerAction
    data object OnMarkDoneClick : TaskTimerAction
    data class OnNoteChange(val value: String) : TaskTimerAction
    data object OnBackClick : TaskTimerAction
    data object OnScreenResume : TaskTimerAction
    data object OnScreenPause : TaskTimerAction
}
