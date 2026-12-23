package com.kiras.tasks.presentation.daily_tasks

sealed interface DailyTasksAction {
    data object OnTodayClick : DailyTasksAction
    data object OnTomorrowClick : DailyTasksAction
    data object OnPickDateClick : DailyTasksAction
    data class OnDateSelect(val epochDay: Long?) : DailyTasksAction
    data object OnDatePickerDismiss : DailyTasksAction
    data object OnAddTaskClick : DailyTasksAction
    data class OnTaskClick(val taskId: String) : DailyTasksAction
    data class OnEditTaskClick(val taskId: String) : DailyTasksAction
    data class OnStartTimerClick(val taskId: String) : DailyTasksAction
    data class OnStopTimerClick(val taskId: String) : DailyTasksAction
    data class OnCompleteToggle(val taskId: String) : DailyTasksAction
    data class OnCompletionNoteChange(val value: String) : DailyTasksAction
    data object OnCompletionConfirm : DailyTasksAction
    data object OnCompletionDismiss : DailyTasksAction
    data class OnDeleteTaskClick(val taskId: String) : DailyTasksAction
    data object OnDeleteConfirm : DailyTasksAction
    data object OnDeleteDismiss : DailyTasksAction
    data class OnEditorTitleChange(val value: String) : DailyTasksAction
    data class OnEditorNoteChange(val value: String) : DailyTasksAction
    data class OnEditorTimedToggle(val isTimed: Boolean) : DailyTasksAction
    data class OnEditorHoursChange(val value: String) : DailyTasksAction
    data class OnEditorMinutesChange(val value: String) : DailyTasksAction
    data object OnEditorSave : DailyTasksAction
    data object OnEditorDismiss : DailyTasksAction
    data object OnResultsClick : DailyTasksAction
    data object OnMenuClick : DailyTasksAction
    data object OnMenuDismiss : DailyTasksAction
    data object OnExportClick : DailyTasksAction
    data object OnImportClick : DailyTasksAction
    data class OnExportFilePick(val uri: String) : DailyTasksAction
    data class OnImportFilePick(val uri: String) : DailyTasksAction
    data object OnScreenResume : DailyTasksAction
    data object OnScreenPause : DailyTasksAction
}
