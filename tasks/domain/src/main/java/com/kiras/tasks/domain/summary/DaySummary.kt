package com.kiras.tasks.domain.summary

import java.time.LocalDate

data class DaySummary(
    val date: LocalDate,
    val planned: Int,
    val completed: Int,
    val completionRatio: Float,
    val isFuture: Boolean
)
