package com.kiras.tasks.presentation.task_timer.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.LocalRatingColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TimerRing(
    percent: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val track = MaterialTheme.colorScheme.primaryContainer
    val progress = MaterialTheme.colorScheme.primary
    val bonus = MaterialTheme.colorScheme.secondaryContainer
    val ratingColors = LocalRatingColors.current
    val markerBorder = MaterialTheme.colorScheme.surfaceContainerLowest
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = 10.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2 - 6.dp.toPx()
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2, radius * 2)
            drawCircle(color = track, radius = radius, center = center, style = Stroke(width = strokeWidth))
            val firstLap = (percent.coerceIn(0, 100)) / 100f
            if (firstLap > 0f) {
                drawArc(
                    color = progress,
                    startAngle = -90f,
                    sweepAngle = 360f * firstLap,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            if (percent > 100) {
                val extra = ((percent - 100) % 100).coerceAtLeast(1) / 100f
                drawArc(
                    color = bonus,
                    startAngle = -90f,
                    sweepAngle = 360f * extra,
                    useCenter = false,
                    topLeft = Offset(topLeft.x + strokeWidth * 1.4f, topLeft.y + strokeWidth * 1.4f),
                    size = Size(arcSize.width - strokeWidth * 2.8f, arcSize.height - strokeWidth * 2.8f),
                    style = Stroke(width = strokeWidth * 0.6f, cap = StrokeCap.Round)
                )
            }
            listOf(0.5f to ratingColors.normal, 0.75f to ratingColors.good, 1f to ratingColors.excellent).forEach { (fraction, color) ->
                val angle = Math.toRadians((-90.0 + 360.0 * fraction))
                val marker = Offset(
                    x = center.x + radius * cos(angle).toFloat(),
                    y = center.y + radius * sin(angle).toFloat()
                )
                drawCircle(color = markerBorder, radius = 9.dp.toPx(), center = marker)
                drawCircle(color = color, radius = 7.dp.toPx(), center = marker)
            }
        }
        content()
    }
}
