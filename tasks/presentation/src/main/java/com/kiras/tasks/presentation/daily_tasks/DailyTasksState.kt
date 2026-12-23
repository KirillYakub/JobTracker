package com.kiras.tasks.presentation.daily_tasks

import com.kiras.tasks.presentation.daily_tasks.model.TaskCompletionUi
import com.kiras.tasks.presentation.daily_tasks.model.TaskEditorUi
import com.kiras.tasks.presentation.daily_tasks.model.TaskItemUi
import java.time.LocalDate

data class DailyTasksState(
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val tasks: List<TaskItemUi> = emptyList(),
    val isLoading: Boolean = true,
    val editor: TaskEditorUi? = null,
    val completion: TaskCompletionUi? = null,
    val taskToDelete: TaskItemUi? = null,
    val isMenuExpanded: Boolean = false,
    val isDatePickerVisible: Boolean = false,
    val isBackupInProgress: Boolean = false
) {
    val doneCount: Int
        get() = tasks.count { it.isCompleted }
}
