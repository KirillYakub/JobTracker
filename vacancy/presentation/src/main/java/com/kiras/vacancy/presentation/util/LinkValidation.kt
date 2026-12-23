package com.kiras.vacancy.presentation.util

import java.net.URI
import java.net.URISyntaxException

fun String.toNormalizedLink(): String {
    val trimmed = trim()
    return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed else "https://$trimmed"
}

fun String.isValidVacancyLink(): Boolean {
    if (isBlank()) return false
    return try {
        val host = URI(toNormalizedLink()).host ?: return false
        host.contains('.') && !host.startsWith('.') && !host.endsWith('.')
    } catch (e: URISyntaxException) {
        false
    }
}
