package com.kiras.core.presentation.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class RatingColors(
    val bad: Color,
    val badContainer: Color,
    val onBadContainer: Color,
    val normal: Color,
    val normalContainer: Color,
    val onNormalContainer: Color,
    val good: Color,
    val goodContainer: Color,
    val onGoodContainer: Color,
    val excellent: Color,
    val excellentContainer: Color,
    val onExcellentContainer: Color
)
