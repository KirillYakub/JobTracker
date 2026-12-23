package com.kiras.tasks.presentation.task_summary

import com.kiras.tasks.domain.summary.SummaryPeriod

sealed interface TaskSummaryAction {
    data class OnPeriodSelect(val period: SummaryPeriod) : TaskSummaryAction
    data object OnPreviousClick : TaskSummaryAction
    data object OnNextClick : TaskSummaryAction
    data object OnBackClick : TaskSummaryAction
}
