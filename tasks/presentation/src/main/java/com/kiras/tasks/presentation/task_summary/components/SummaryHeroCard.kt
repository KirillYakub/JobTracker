package com.kiras.tasks.presentation.task_summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.components.BorderedCard
import com.kiras.core.presentation.designsystem.components.moko.MokoAvatar
import com.kiras.core.presentation.designsystem.components.moko.MokoMood
import com.kiras.tasks.presentation.R

@Composable
fun SummaryHeroCard(
    headline: String,
    mood: MokoMood,
    completed: Int,
    planned: Int,
    trackedText: String,
    averagePercent: Int?,
    modifier: Modifier = Modifier
) {
    BorderedCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MokoAvatar(
                mood = mood,
                modifier = Modifier.width(128.dp),
                contentDescription = stringResource(R.string.moko_description)
            )
            Text(
                text = headline,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryStat(value = "$completed/$planned", label = stringResource(R.string.summary_tasks_done), modifier = Modifier.weight(1f))
                SummaryStat(value = trackedText, label = stringResource(R.string.summary_tracked), modifier = Modifier.weight(1f))
                SummaryStat(
                    value = averagePercent?.let { "$it%" } ?: stringResource(R.string.summary_no_average),
                    label = stringResource(R.string.summary_average),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
