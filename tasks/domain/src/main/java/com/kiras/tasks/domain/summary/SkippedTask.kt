package com.kiras.tasks.domain.summary

import java.time.LocalDate

data class SkippedTask(
    val title: String,
    val date: LocalDate
)
