package com.kiras.companion.domain

data class MoodInputs(
    val hasRunningTimer: Boolean,
    val tasksToday: Int,
    val doneToday: Int,
    val hasTaskForTomorrow: Boolean,
    val hour: Int,
    val hasRecentRejection: Boolean
)
