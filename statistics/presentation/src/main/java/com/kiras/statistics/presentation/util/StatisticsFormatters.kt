package com.kiras.statistics.presentation.util

import java.util.Locale

fun Float.toPercentText(): String = String.format(Locale.ENGLISH, "%.0f%%", this * 100)
