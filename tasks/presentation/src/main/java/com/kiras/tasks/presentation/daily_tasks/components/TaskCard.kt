package com.kiras.tasks.presentation.daily_tasks.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.daily_tasks.model.TaskItemUi
import com.kiras.tasks.presentation.util.labelRes
import com.kiras.tasks.presentation.util.onContainerColor

@Composable
fun TaskCard(
    task: TaskItemUi,
    onClick: () -> Unit,
    onToggleTimerClick: () -> Unit,
    onCompleteToggle: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            width = 1.dp,
            color = if (task.isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompletionButton(
                    task = task,
                    onClick = onCompleteToggle
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, end = 8.dp)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (task.isCompleted && !task.isTimed) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (task.isCompleted && !task.isTimed) TextDecoration.LineThrough else null,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle(task),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (task.isTimed) {
                    if (task.isRunning) {
                        FilledIconButton(onClick = onToggleTimerClick) {
                            Icon(imageVector = Icons.Default.Pause, contentDescription = stringResource(R.string.stop_timer, task.title))
                        }
                    } else {
                        FilledTonalIconButton(onClick = onToggleTimerClick) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = stringResource(R.string.start_timer, task.title))
                        }
                    }
                }
                Box {
                    IconButton(onClick = { isMenuExpanded = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
                    }
                    DropdownMenu(expanded = isMenuExpanded, onDismissRequest = { isMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.edit)) },
                            onClick = {
                                isMenuExpanded = false
                                onEditClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.delete)) },
                            onClick = {
                                isMenuExpanded = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
            if (task.isTimed) {
                Column(
                    modifier = Modifier.padding(start = 52.dp, end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TaskProgressLine(percent = task.percent)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val rating = task.rating
                        if (rating != null && task.hasStarted) {
                            Text(
                                text = stringResource(rating.labelRes()) + " · " + stringResource(R.string.task_percent, task.percent),
                                style = MaterialTheme.typography.labelMedium,
                                color = rating.onContainerColor()
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.task_percent, task.percent),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        task.nextRating?.let { next ->
                            Text(
                                text = stringResource(R.string.next_rating_at, stringResource(next.labelRes()), task.nextRatingText),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun subtitle(task: TaskItemUi): String {
    return when {
        !task.isTimed -> task.completionNote.ifBlank { task.note }.ifBlank {
            stringResource(if (task.isCompleted) R.string.task_done else R.string.task_open)
        }
        task.isRunning -> stringResource(R.string.task_running, task.elapsedText, task.targetText)
        !task.hasStarted -> stringResource(R.string.task_not_started, task.targetText)
        else -> stringResource(R.string.task_progress, task.elapsedText, task.targetText)
    }
}

@Composable
private fun CompletionButton(
    task: TaskItemUi,
    onClick: () -> Unit
) {
    val description = stringResource(
        if (task.isCompleted) R.string.uncomplete_task else R.string.complete_task,
        task.title
    )
    if (task.isCompleted) {
        FilledIconButton(
            onClick = onClick,
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary
            )
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = description)
        }
    } else {
        OutlinedIconButton(
            onClick = onClick,
            shape = CircleShape,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}
