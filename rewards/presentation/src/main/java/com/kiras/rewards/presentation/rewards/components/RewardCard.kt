package com.kiras.rewards.presentation.rewards.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kiras.rewards.domain.RewardMilestone
import com.kiras.rewards.domain.RewardProgress
import com.kiras.rewards.presentation.R

@Composable
fun RewardCard(
    progress: RewardProgress,
    onMilestoneClick: (Int) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val every = progress.rule.everyVacancies
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = progress.rule.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = pluralStringResource(R.plurals.reward_every, every, every),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete_reward)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (every - progress.vacanciesUntilNext).toFloat() / every },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = pluralStringResource(R.plurals.vacancies_until_next, progress.vacanciesUntilNext, progress.vacanciesUntilNext),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (progress.milestones.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                progress.milestones.forEach { milestone ->
                    MilestoneRow(
                        milestone = milestone,
                        onClick = { onMilestoneClick(milestone.vacancyCount) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneRow(
    milestone: RewardMilestone,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = milestone.isClaimed,
                enabled = !milestone.isClaimed,
                role = Role.Checkbox,
                onValueChange = { onClick() }
            )
            .padding(vertical = 4.dp)
    ) {
        Checkbox(checked = milestone.isClaimed, enabled = !milestone.isClaimed, onCheckedChange = null)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = pluralStringResource(R.plurals.milestone_label, milestone.vacancyCount, milestone.vacancyCount),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(if (milestone.isClaimed) R.string.milestone_received else R.string.milestone_waiting),
                style = MaterialTheme.typography.bodySmall,
                color = if (milestone.isClaimed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
        }
    }
}
