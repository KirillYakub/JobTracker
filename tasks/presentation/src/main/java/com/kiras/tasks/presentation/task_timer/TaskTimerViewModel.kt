package com.kiras.tasks.presentation.task_timer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.onFailure
import com.kiras.core.presentation.ui.UiText
import com.kiras.core.presentation.ui.asUiText
import com.kiras.tasks.domain.task.DailyTask
import com.kiras.tasks.domain.task.DailyTaskRepository
import com.kiras.tasks.domain.task.TaskProgressCalculator
import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.domain.task.TaskTimer
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.util.TaskTimerRoute
import com.kiras.tasks.presentation.util.toClockText
import com.kiras.tasks.presentation.util.toElapsedText
import com.kiras.tasks.presentation.util.toTargetText
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant

class TaskTimerViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: DailyTaskRepository,
    private val clock: Clock
) : ViewModel() {

    private val taskId: String = savedStateHandle.get<String>(TaskTimerRoute::taskId.name).orEmpty()

    var state by mutableStateOf(TaskTimerState())
        private set

    private val eventChannel = Channel<TaskTimerEvent>()
    val events = eventChannel.receiveAsFlow()

    private val now = MutableStateFlow(Instant.now(clock))
    private var task: DailyTask? = null
    private var isNoteEdited = false
    private var tickerJob: Job? = null

    init {
        taskRepository.observeTask(taskId)
            .combine(now) { task, now -> task to now }
            .onEach { (task, now) ->
                if (task == null) {
                    if (this.task != null || !state.isLoading) return@onEach
                    eventChannel.send(TaskTimerEvent.ShowMessage(UiText.StringResource(R.string.timer_task_missing)))
                    eventChannel.send(TaskTimerEvent.NavigateBack)
                    return@onEach
                }
                this.task = task
                updateState(task, now)
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: TaskTimerAction) {
        when (action) {
            TaskTimerAction.OnStartClick -> viewModelScope.launch {
                taskRepository.startTimer(taskId, Instant.now(clock)).onFailure(::showError)
                now.value = Instant.now(clock)
            }
            TaskTimerAction.OnStopClick -> stop(markDone = false)
            TaskTimerAction.OnMarkDoneClick -> stop(markDone = true)
            is TaskTimerAction.OnNoteChange -> {
                isNoteEdited = true
                state = state.copy(completionNote = action.value)
            }
            TaskTimerAction.OnBackClick -> viewModelScope.launch {
                saveNoteIfEdited()
                eventChannel.send(TaskTimerEvent.NavigateBack)
            }
            TaskTimerAction.OnScreenResume -> startTicker()
            TaskTimerAction.OnScreenPause -> {
                tickerJob?.cancel()
                tickerJob = null
            }
        }
    }

    private fun updateState(task: DailyTask, now: Instant) {
        val progress = TaskProgressCalculator.calculate(task, now)
        val nextRating = progress.rating?.let { TaskRating.entries.getOrNull(it.ordinal + 1) }
        val remaining = nextRating?.let { TaskProgressCalculator.thresholdMillis(task, it) - progress.elapsedMillis }
        state = state.copy(
            title = task.title,
            isTimed = task.isTimed,
            elapsedText = progress.elapsedMillis.toClockText(),
            targetText = task.targetMinutes.toTargetText(),
            percent = progress.percent,
            rating = progress.rating,
            nextRating = nextRating,
            nextRatingInText = remaining?.coerceAtLeast(MINUTE_MILLIS)?.toElapsedText().orEmpty(),
            isRunning = progress.isRunning,
            isCompleted = progress.isCompleted,
            hasStarted = progress.elapsedMillis > 0 || progress.isRunning,
            completionNote = if (isNoteEdited) state.completionNote else task.completionNote,
            isLoading = false
        )
    }

    private fun stop(markDone: Boolean) {
        val current = task ?: return
        val now = Instant.now(clock)
        val stopped = TaskTimer.stop(current, now)
        val updated = stopped.copy(
            isManuallyCompleted = stopped.isManuallyCompleted || markDone,
            completionNote = state.completionNote.trim(),
            updatedAt = now
        )
        isNoteEdited = false
        viewModelScope.launch {
            taskRepository.upsertTask(updated).onFailure(::showError)
            if (markDone) eventChannel.send(TaskTimerEvent.NavigateBack)
        }
    }

    private suspend fun saveNoteIfEdited() {
        val current = task ?: return
        if (!isNoteEdited || current.completionNote == state.completionNote.trim()) return
        isNoteEdited = false
        taskRepository.upsertTask(current.copy(completionNote = state.completionNote.trim(), updatedAt = Instant.now(clock)))
            .onFailure(::showError)
    }

    private fun showError(error: DataError) {
        viewModelScope.launch { eventChannel.send(TaskTimerEvent.ShowMessage(error.asUiText())) }
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                now.value = Instant.now(clock)
                delay(TICK_MILLIS)
            }
        }
    }

    private companion object {
        const val TICK_MILLIS = 1_000L
        const val MINUTE_MILLIS = 60_000L
    }
}
