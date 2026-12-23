package com.kiras.statistics.presentation.statistics.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.LocalChartSeriesColors
import com.kiras.statistics.presentation.R
import com.kiras.statistics.presentation.statistics.model.PieSliceUi

@Composable
fun ResponsePieChart(
    slices: List<PieSliceUi>,
    total: Int,
    modifier: Modifier = Modifier,
    chartSize: Dp = 240.dp
) {
    val seriesColors = LocalChartSeriesColors.current
    val gapColor = MaterialTheme.colorScheme.surface
    val description = pluralStringResource(R.plurals.chart_description, total, total)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(chartSize)
            .semantics { contentDescription = description }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.minDimension * 0.18f
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val arcSize = Size(diameter, diameter)
            var startAngle = -90f
            slices.forEach { slice ->
                val sweep = slice.fraction * 360f
                drawArc(
                    color = seriesColors[slice.slice.ordinal],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
                startAngle += sweep
            }
            if (slices.size > 1) {
                val center = Offset(size.width / 2, size.height / 2)
                val innerRadius = (diameter - strokeWidth) / 2 - 1f
                val outerRadius = (diameter + strokeWidth) / 2 + 1f
                var boundaryAngle = -90f
                slices.forEach { slice ->
                    val radians = Math.toRadians(boundaryAngle.toDouble())
                    val cos = kotlin.math.cos(radians).toFloat()
                    val sin = kotlin.math.sin(radians).toFloat()
                    drawLine(
                        color = gapColor,
                        start = Offset(center.x + innerRadius * cos, center.y + innerRadius * sin),
                        end = Offset(center.x + outerRadius * cos, center.y + outerRadius * sin),
                        strokeWidth = 2.dp.toPx()
                    )
                    boundaryAngle += slice.fraction * 360f
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = total.toString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = pluralStringResource(R.plurals.vacancies_total, total),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
