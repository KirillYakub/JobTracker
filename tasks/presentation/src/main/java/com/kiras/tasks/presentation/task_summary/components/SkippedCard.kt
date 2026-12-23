package com.kiras.tasks.presentation.task_summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import com.kiras.core.presentation.designsystem.components.BorderedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.task_summary.model.SkippedTaskUi

@Composable
fun SkippedCard(
    skipped: List<SkippedTaskUi>,
    daysWithoutPlan: Int,
    modifier: Modifier = Modifier
) {
    BorderedCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = stringResource(R.string.summary_skipped), style = MaterialTheme.typography.titleMedium)
            if (skipped.isEmpty()) {
                Text(
                    text = stringResource(R.string.summary_nothing_skipped),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            skipped.forEach { task ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = task.title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(
                        text = task.dateText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (daysWithoutPlan > 0) {
                Text(
                    text = pluralStringResource(R.plurals.summary_days_without_plan, daysWithoutPlan, daysWithoutPlan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
