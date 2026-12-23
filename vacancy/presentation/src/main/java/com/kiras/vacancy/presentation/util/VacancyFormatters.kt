package com.kiras.vacancy.presentation.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

fun LocalDate.toDisplayDate(): String {
    return format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.ENGLISH))
}

fun Long.toFileSizeText(): String {
    val kilobytes = this / 1024.0
    return if (kilobytes < 1024) {
        String.format(Locale.ENGLISH, "%.0f KB", kilobytes.coerceAtLeast(1.0))
    } else {
        String.format(Locale.ENGLISH, "%.1f MB", kilobytes / 1024)
    }
}
