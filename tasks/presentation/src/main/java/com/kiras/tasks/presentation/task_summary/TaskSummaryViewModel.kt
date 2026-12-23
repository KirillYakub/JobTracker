package com.kiras.tasks.presentation.task_summary

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.tasks.domain.summary.PeriodSummary
import com.kiras.tasks.domain.summary.PeriodSummaryCalculator
import com.kiras.tasks.domain.summary.SummaryPeriod
import com.kiras.tasks.domain.task.DailyTaskRepository
import com.kiras.tasks.presentation.task_summary.model.DayBarUi
import com.kiras.tasks.presentation.task_summary.model.RatingCountUi
import com.kiras.tasks.presentation.task_summary.model.SkippedTaskUi
import com.kiras.tasks.presentation.util.TaskSummaryRoute
import com.kiras.tasks.presentation.util.dateRangeText
import com.kiras.tasks.presentation.util.toElapsedText
import com.kiras.tasks.presentation.util.toMonthTitle
import com.kiras.tasks.presentation.util.toShortDate
import com.kiras.tasks.presentation.util.toWeekdayLetter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class TaskSummaryViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: DailyTaskRepository,
    private val clock: Clock
) : ViewModel() {

    private val initialPeriod = savedStateHandle.get<String>(TaskSummaryRoute::period.name)
        ?.let { name -> SummaryPeriod.entries.firstOrNull { it.name == name } }
        ?: SummaryPeriod.WEEK

    var state by mutableStateOf(TaskSummaryState(period = initialPeriod))
        private set

    private val period = MutableStateFlow(initialPeriod)
    private val anchor = MutableStateFlow(LocalDate.now(clock))

    init {
        combine(period, anchor) { period, anchor -> period to anchor }
            .flatMapLatest { (period, anchor) ->
                val range = PeriodSummaryCalculator.range(period, anchor)
                taskRepository.observeTasks(range.start, range.end).map { tasks ->
                    val today = LocalDate.now(clock)
                    PeriodSummaryCalculator.calculate(period, anchor, tasks, today, Instant.now(clock)) to today
                }
            }
            .onEach { (summary, today) -> state = summary.toState(today) }
            .launchIn(viewModelScope)
    }

    fun onAction(action: TaskSummaryAction) {
        when (action) {
            is TaskSummaryAction.OnPeriodSelect -> {
                period.value = action.period
                anchor.value = LocalDate.now(clock)
            }
            TaskSummaryAction.OnPreviousClick -> anchor.value = shift(-1)
            TaskSummaryAction.OnNextClick -> if (state.canGoNext) anchor.value = shift(1)
            TaskSummaryAction.OnBackClick -> Unit
        }
    }

    private fun shift(step: Long): LocalDate = when (period.value) {
        SummaryPeriod.WEEK -> anchor.value.plusWeeks(step)
        SummaryPeriod.MONTH -> anchor.value.plusMonths(step)
    }

    private fun PeriodSummary.toState(today: LocalDate): TaskSummaryState {
        return TaskSummaryState(
            period = period,
            rangeText = when (period) {
                SummaryPeriod.WEEK -> dateRangeText(range.start, range.end)
                SummaryPeriod.MONTH -> range.start.toMonthTitle()
            },
            planned = planned,
            completed = completed,
            trackedText = trackedMillis.toElapsedText(),
            averagePercent = averagePercent,
            ratingCounts = ratingCounts.entries.sortedByDescending { it.key.ordinal }.map { RatingCountUi(it.key, it.value) },
            days = days.map { day ->
                DayBarUi(
                    label = if (period == SummaryPeriod.WEEK) day.date.toWeekdayLetter() else day.date.dayOfMonth.toString(),
                    completionRatio = day.completionRatio,
                    planned = day.planned,
                    isFuture = day.isFuture
                )
            },
            skipped = skipped.map { SkippedTaskUi(title = it.title, dateText = it.date.toShortDate()) },
            daysWithoutPlan = daysWithoutPlan,
            canGoNext = range.end < today,
            isLoading = false
        )
    }
}
