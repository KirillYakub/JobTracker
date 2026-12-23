package com.kiras.tasks.presentation.task_summary.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.LocalRatingColors
import com.kiras.tasks.domain.summary.SummaryPeriod
import com.kiras.tasks.presentation.task_summary.model.DayBarUi

@Composable
fun DaysChart(
    period: SummaryPeriod,
    days: List<DayBarUi>,
    modifier: Modifier = Modifier
) {
    when (period) {
        SummaryPeriod.WEEK -> WeekBars(days = days, modifier = modifier)
        SummaryPeriod.MONTH -> MonthDots(days = days, modifier = modifier)
    }
}

@Composable
private fun dayColor(day: DayBarUi): Color {
    val colors = LocalRatingColors.current
    return when {
        day.planned == 0 -> MaterialTheme.colorScheme.outlineVariant
        day.completionRatio >= 1f -> colors.excellent
        day.completionRatio >= 0.75f -> colors.good
        day.completionRatio >= 0.5f -> colors.normal
        else -> colors.bad
    }
}

@Composable
private fun WeekBars(
    days: List<DayBarUi>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEach { day ->
                val fraction = if (day.planned == 0) 0.1f else day.completionRatio.coerceAtLeast(0.1f)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(fraction)
                        .clip(MaterialTheme.shapes.small)
                        .then(
                            if (day.isFuture) {
                                Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
                            } else {
                                Modifier.background(dayColor(day))
                            }
                        )
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEach { day ->
                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MonthDots(
    days: List<DayBarUi>,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        maxItemsInEachRow = 7
    ) {
        days.forEach { day ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .then(
                        if (day.isFuture) {
                            Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        } else {
                            Modifier.background(dayColor(day))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        repeat((7 - days.size % 7) % 7) {
            Box(modifier = Modifier.weight(1f).size(0.dp))
        }
    }
}
