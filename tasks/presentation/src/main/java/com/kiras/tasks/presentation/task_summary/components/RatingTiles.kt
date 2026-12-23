package com.kiras.tasks.presentation.task_summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.components.BorderedCard
import com.kiras.tasks.presentation.task_summary.model.RatingCountUi
import com.kiras.tasks.presentation.util.labelRes
import com.kiras.tasks.presentation.util.onContainerColor

@Composable
fun RatingTiles(
    counts: List<RatingCountUi>,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        counts.forEach { item ->
            BorderedCard(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.count.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = item.rating.onContainerColor()
                    )
                    Text(
                        text = stringResource(item.rating.labelRes()),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
