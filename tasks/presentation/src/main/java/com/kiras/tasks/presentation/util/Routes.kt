package com.kiras.tasks.presentation.util

import kotlinx.serialization.Serializable

@Serializable
data object TasksGraphRoute

@Serializable
data class DailyTasksRoute(val showTomorrow: Boolean = false)

@Serializable
data class TaskTimerRoute(val taskId: String)

@Serializable
data class TaskSummaryRoute(val period: String = "WEEK")
