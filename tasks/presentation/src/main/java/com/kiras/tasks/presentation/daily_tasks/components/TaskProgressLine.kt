package com.kiras.tasks.presentation.daily_tasks.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.LocalRatingColors

@Composable
fun TaskProgressLine(
    percent: Int,
    modifier: Modifier = Modifier
) {
    val ratingColors = LocalRatingColors.current
    val fill = MaterialTheme.colorScheme.primary
    val marker = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val barHeight = 8.dp.toPx()
        val top = (size.height - barHeight) / 2
        val radius = CornerRadius(barHeight / 2, barHeight / 2)
        val zones = listOf(
            0f to ratingColors.badContainer,
            0.5f to ratingColors.normalContainer,
            0.75f to ratingColors.goodContainer
        )
        zones.forEachIndexed { index, (start, color) ->
            val end = zones.getOrNull(index + 1)?.first ?: 1f
            drawRect(
                color = color,
                topLeft = Offset(size.width * start, top),
                size = Size(size.width * (end - start), barHeight)
            )
        }
        val fraction = (percent / 100f).coerceIn(0f, 1f)
        if (fraction > 0f) {
            drawRoundRect(
                color = fill,
                topLeft = Offset(0f, top),
                size = Size(size.width * fraction, barHeight),
                cornerRadius = radius
            )
        }
        listOf(0.5f, 0.75f).forEach { position ->
            val x = size.width * position
            drawLine(
                color = marker,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}
