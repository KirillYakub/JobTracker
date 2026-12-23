package com.kiras.tasks.presentation.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.kiras.core.presentation.designsystem.LocalRatingColors
import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.presentation.R

@StringRes
fun TaskRating.labelRes(): Int = when (this) {
    TaskRating.BAD -> R.string.rating_bad
    TaskRating.NORMAL -> R.string.rating_normal
    TaskRating.GOOD -> R.string.rating_good
    TaskRating.EXCELLENT -> R.string.rating_excellent
}

@Composable
@ReadOnlyComposable
fun TaskRating.color(): Color {
    val colors = LocalRatingColors.current
    return when (this) {
        TaskRating.BAD -> colors.bad
        TaskRating.NORMAL -> colors.normal
        TaskRating.GOOD -> colors.good
        TaskRating.EXCELLENT -> colors.excellent
    }
}

@Composable
@ReadOnlyComposable
fun TaskRating.containerColor(): Color {
    val colors = LocalRatingColors.current
    return when (this) {
        TaskRating.BAD -> colors.badContainer
        TaskRating.NORMAL -> colors.normalContainer
        TaskRating.GOOD -> colors.goodContainer
        TaskRating.EXCELLENT -> colors.excellentContainer
    }
}

@Composable
@ReadOnlyComposable
fun TaskRating.onContainerColor(): Color {
    val colors = LocalRatingColors.current
    return when (this) {
        TaskRating.BAD -> colors.onBadContainer
        TaskRating.NORMAL -> colors.onNormalContainer
        TaskRating.GOOD -> colors.onGoodContainer
        TaskRating.EXCELLENT -> colors.onExcellentContainer
    }
}
