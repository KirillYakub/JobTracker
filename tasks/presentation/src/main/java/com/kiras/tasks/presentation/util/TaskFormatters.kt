package com.kiras.tasks.presentation.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Long.toElapsedText(): String {
    val totalMinutes = this / 60_000L
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        totalMinutes == 0L && this > 0L -> "${this / 1_000L}s"
        hours == 0L -> "${minutes}m"
        minutes == 0L -> "${hours}h"
        else -> "${hours}h ${minutes}m"
    }
}

fun Long.toClockText(): String {
    val totalSeconds = this / 1_000L
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
}

fun Int.toTargetText(): String = (this * 60_000L).toElapsedText()

fun LocalDate.toDayTitle(): String = format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

fun LocalDate.toShortDate(): String = format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))

fun LocalDate.toWeekdayLetter(): String = format(DateTimeFormatter.ofPattern("EEEEE", Locale.getDefault()))

fun dateRangeText(start: LocalDate, end: LocalDate): String = "${start.toShortDate()} – ${end.toShortDate()}"

fun LocalDate.toMonthTitle(): String = format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault()))
    .replaceFirstChar { it.titlecase(Locale.getDefault()) }
