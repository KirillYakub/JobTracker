package com.kiras.tasks.presentation.daily_tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.onFailure
import com.kiras.core.domain.util.onSuccess
import com.kiras.core.presentation.ui.UiText
import com.kiras.core.presentation.ui.asUiText
import com.kiras.tasks.domain.backup.TaskBackupRepository
import com.kiras.tasks.domain.reminder.ReminderScheduler
import com.kiras.tasks.domain.task.DailyTask
import com.kiras.tasks.domain.task.DailyTaskRepository
import com.kiras.tasks.domain.task.TaskTimer
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.daily_tasks.mappers.toTaskItemUi
import com.kiras.tasks.presentation.daily_tasks.model.TaskCompletionUi
import com.kiras.tasks.presentation.daily_tasks.model.TaskEditorUi
import com.kiras.tasks.presentation.util.DailyTasksRoute
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class DailyTasksViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: DailyTaskRepository,
    private val backupRepository: TaskBackupRepository,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock
) : ViewModel() {

    private val initialToday = LocalDate.now(clock)
    private val showTomorrow = savedStateHandle.get<Boolean>(DailyTasksRoute::showTomorrow.name) == true

    var state by mutableStateOf(
        DailyTasksState(
            selectedDate = if (showTomorrow) initialToday.plusDays(1) else initialToday,
            today = initialToday
        )
    )
        private set

    private val eventChannel = Channel<DailyTasksEvent>()
    val events = eventChannel.receiveAsFlow()

    private val selectedDate = MutableStateFlow(state.selectedDate)
    private val now = MutableStateFlow(Instant.now(clock))
    private var tasks: List<DailyTask> = emptyList()
    private var tickerJob: Job? = null

    init {
        selectedDate
            .flatMapLatest { date -> taskRepository.observeTasks(date) }
            .combine(now) { tasks, now -> tasks to now }
            .onEach { (tasks, now) ->
                this.tasks = tasks
                state = state.copy(
                    today = LocalDate.now(clock),
                    tasks = tasks.map { it.toTaskItemUi(now) },
                    isLoading = false
                )
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: DailyTasksAction) {
        when (action) {
            DailyTasksAction.OnTodayClick -> selectDate(LocalDate.now(clock))
            DailyTasksAction.OnTomorrowClick -> selectDate(LocalDate.now(clock).plusDays(1))
            DailyTasksAction.OnPickDateClick -> state = state.copy(isDatePickerVisible = true)
            DailyTasksAction.OnDatePickerDismiss -> state = state.copy(isDatePickerVisible = false)
            is DailyTasksAction.OnDateSelect -> {
                state = state.copy(isDatePickerVisible = false)
                action.epochDay?.let { selectDate(LocalDate.ofEpochDay(it)) }
            }
            DailyTasksAction.OnAddTaskClick -> state = state.copy(editor = TaskEditorUi())
            is DailyTasksAction.OnEditTaskClick -> openEditor(action.taskId)
            is DailyTasksAction.OnTaskClick -> onTaskClick(action.taskId)
            is DailyTasksAction.OnStartTimerClick -> viewModelScope.launch {
                taskRepository.startTimer(action.taskId, Instant.now(clock)).onFailure(::showError)
                refreshNow()
            }
            is DailyTasksAction.OnStopTimerClick -> viewModelScope.launch {
                taskRepository.stopTimer(action.taskId, Instant.now(clock)).onFailure(::showError)
                refreshNow()
            }
            is DailyTasksAction.OnCompleteToggle -> onCompleteToggle(action.taskId)
            is DailyTasksAction.OnCompletionNoteChange -> state = state.copy(completion = state.completion?.copy(note = action.value))
            DailyTasksAction.OnCompletionConfirm -> confirmCompletion()
            DailyTasksAction.OnCompletionDismiss -> state = state.copy(completion = null)
            is DailyTasksAction.OnDeleteTaskClick -> state = state.copy(taskToDelete = state.tasks.firstOrNull { it.id == action.taskId })
            DailyTasksAction.OnDeleteConfirm -> deleteTask()
            DailyTasksAction.OnDeleteDismiss -> state = state.copy(taskToDelete = null)
            is DailyTasksAction.OnEditorTitleChange -> updateEditor { it.copy(title = action.value) }
            is DailyTasksAction.OnEditorNoteChange -> updateEditor { it.copy(note = action.value) }
            is DailyTasksAction.OnEditorTimedToggle -> updateEditor { it.copy(isTimed = action.isTimed) }
            is DailyTasksAction.OnEditorHoursChange -> updateEditor { it.copy(hours = action.value.filter(Char::isDigit).take(2)) }
            is DailyTasksAction.OnEditorMinutesChange -> updateEditor { it.copy(minutes = action.value.filter(Char::isDigit).take(2)) }
            DailyTasksAction.OnEditorSave -> saveEditor()
            DailyTasksAction.OnEditorDismiss -> state = state.copy(editor = null)
            DailyTasksAction.OnMenuClick -> state = state.copy(isMenuExpanded = true)
            DailyTasksAction.OnMenuDismiss -> state = state.copy(isMenuExpanded = false)
            DailyTasksAction.OnExportClick, DailyTasksAction.OnImportClick -> state = state.copy(isMenuExpanded = false)
            is DailyTasksAction.OnExportFilePick -> exportTasks(action.uri)
            is DailyTasksAction.OnImportFilePick -> importTasks(action.uri)
            DailyTasksAction.OnScreenResume -> startTicker()
            DailyTasksAction.OnScreenPause -> stopTicker()
            DailyTasksAction.OnResultsClick -> Unit
        }
    }

    private fun selectDate(date: LocalDate) {
        selectedDate.value = date
        state = state.copy(selectedDate = date)
    }

    private fun onTaskClick(taskId: String) {
        val task = tasks.firstOrNull { it.id == taskId } ?: return
        if (task.isTimed) {
            viewModelScope.launch { eventChannel.send(DailyTasksEvent.OpenTimer(taskId)) }
        } else {
            openEditor(taskId)
        }
    }

    private fun openEditor(taskId: String) {
        val task = tasks.firstOrNull { it.id == taskId } ?: return
        val target = task.targetMinutes.takeIf { it > 0 } ?: DEFAULT_TARGET_MINUTES
        state = state.copy(
            editor = TaskEditorUi(
                taskId = task.id,
                title = task.title,
                note = task.note,
                isTimed = task.isTimed,
                hours = (target / 60).toString(),
                minutes = (target % 60).toString()
            )
        )
    }

    private fun updateEditor(update: (TaskEditorUi) -> TaskEditorUi) {
        val editor = state.editor ?: return
        state = state.copy(editor = update(editor))
    }

    private fun saveEditor() {
        val editor = state.editor ?: return
        if (!editor.canSave) return
        val now = Instant.now(clock)
        val existing = editor.taskId?.let { id -> tasks.firstOrNull { it.id == id } }
        val task = existing?.copy(
            title = editor.title.trim(),
            note = editor.note.trim(),
            isTimed = editor.isTimed,
            targetMinutes = if (editor.isTimed) editor.targetMinutes else 0,
            updatedAt = now
        ) ?: DailyTask(
            id = UUID.randomUUID().toString(),
            date = state.selectedDate,
            title = editor.title.trim(),
            note = editor.note.trim(),
            isTimed = editor.isTimed,
            targetMinutes = if (editor.isTimed) editor.targetMinutes else 0,
            accumulatedMillis = 0L,
            runningSince = null,
            isManuallyCompleted = false,
            completionNote = "",
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            taskRepository.upsertTask(task)
                .onSuccess {
                    state = state.copy(editor = null)
                    reminderScheduler.scheduleReminders()
                }
                .onFailure(::showError)
        }
    }

    private fun onCompleteToggle(taskId: String) {
        val task = tasks.firstOrNull { it.id == taskId } ?: return
        val item = state.tasks.firstOrNull { it.id == taskId } ?: return
        if (item.isCompleted) {
            if (task.isManuallyCompleted) {
                viewModelScope.launch {
                    taskRepository.upsertTask(task.copy(isManuallyCompleted = false, updatedAt = Instant.now(clock)))
                        .onFailure(::showError)
                }
            }
        } else {
            state = state.copy(completion = TaskCompletionUi(taskId = task.id, title = task.title, note = task.completionNote))
        }
    }

    private fun confirmCompletion() {
        val completion = state.completion ?: return
        val task = tasks.firstOrNull { it.id == completion.taskId } ?: return
        val now = Instant.now(clock)
        val completed = TaskTimer.stop(task, now).copy(
            isManuallyCompleted = true,
            completionNote = completion.note.trim(),
            updatedAt = now
        )
        viewModelScope.launch {
            taskRepository.upsertTask(completed)
                .onSuccess { state = state.copy(completion = null) }
                .onFailure(::showError)
        }
    }

    private fun deleteTask() {
        val task = state.taskToDelete ?: return
        state = state.copy(taskToDelete = null)
        viewModelScope.launch {
            taskRepository.deleteTask(task.id)
            reminderScheduler.scheduleReminders()
        }
    }

    private fun exportTasks(uri: String) {
        state = state.copy(isBackupInProgress = true)
        viewModelScope.launch {
            backupRepository.exportTasks(uri)
                .onSuccess { eventChannel.send(DailyTasksEvent.ShowMessage(UiText.StringResource(R.string.tasks_exported))) }
                .onFailure(::showError)
            state = state.copy(isBackupInProgress = false)
        }
    }

    private fun importTasks(uri: String) {
        state = state.copy(isBackupInProgress = true)
        viewModelScope.launch {
            backupRepository.importTasks(uri)
                .onSuccess { count ->
                    reminderScheduler.scheduleReminders()
                    eventChannel.send(DailyTasksEvent.ShowMessage(UiText.PluralResource(R.plurals.tasks_imported, count, listOf(count))))
                }
                .onFailure(::showError)
            state = state.copy(isBackupInProgress = false)
        }
    }

    private fun showError(error: DataError) {
        viewModelScope.launch { eventChannel.send(DailyTasksEvent.ShowMessage(error.asUiText())) }
    }

    private fun refreshNow() {
        now.value = Instant.now(clock)
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                refreshNow()
                delay(TICK_MILLIS)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private companion object {
        const val TICK_MILLIS = 1_000L
        const val DEFAULT_TARGET_MINUTES = 60
    }
}
