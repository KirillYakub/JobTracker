package com.kiras.tasks.presentation.task_summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.moko.MokoMood
import com.kiras.tasks.domain.summary.SummaryPeriod
import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.task_summary.components.DaysChart
import com.kiras.tasks.presentation.task_summary.components.RatingTiles
import com.kiras.tasks.presentation.task_summary.components.SkippedCard
import com.kiras.tasks.presentation.task_summary.components.SummaryHeroCard
import com.kiras.tasks.presentation.task_summary.model.DayBarUi
import com.kiras.tasks.presentation.task_summary.model.RatingCountUi
import com.kiras.tasks.presentation.task_summary.model.SkippedTaskUi
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TaskSummaryScreenRoot(
    onBackClick: () -> Unit,
    viewModel: TaskSummaryViewModel = koinViewModel()
) {
    TaskSummaryScreen(
        state = viewModel.state,
        onAction = { action ->
            if (action == TaskSummaryAction.OnBackClick) onBackClick()
            viewModel.onAction(action)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskSummaryScreen(
    state: TaskSummaryState,
    onAction: (TaskSummaryAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.results)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(TaskSummaryAction.OnBackClick) }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SummaryPeriod.entries.forEachIndexed { index, period ->
                    SegmentedButton(
                        selected = state.period == period,
                        onClick = { onAction(TaskSummaryAction.OnPeriodSelect(period)) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = SummaryPeriod.entries.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        label = {
                            Text(text = stringResource(if (period == SummaryPeriod.WEEK) R.string.summary_week else R.string.summary_month))
                        }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onAction(TaskSummaryAction.OnPreviousClick) }) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.summary_previous))
                }
                Text(
                    text = state.rangeText,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onAction(TaskSummaryAction.OnNextClick) }, enabled = state.canGoNext) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.summary_next))
                }
            }
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }
            SummaryHeroCard(
                headline = stringResource(headlineRes(state)),
                mood = summaryMood(state),
                completed = state.completed,
                planned = state.planned,
                trackedText = state.trackedText,
                averagePercent = state.averagePercent,
                modifier = Modifier.fillMaxWidth()
            )
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = stringResource(R.string.summary_days), style = MaterialTheme.typography.titleMedium)
                    DaysChart(period = state.period, days = state.days, modifier = Modifier.fillMaxWidth())
                    Text(
                        text = stringResource(R.string.summary_days_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            RatingTiles(counts = state.ratingCounts, modifier = Modifier.fillMaxWidth())
            SkippedCard(
                skipped = state.skipped,
                daysWithoutPlan = state.daysWithoutPlan,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun completionRatio(state: TaskSummaryState): Float =
    if (state.planned == 0) 0f else state.completed.toFloat() / state.planned

private fun headlineRes(state: TaskSummaryState): Int = when {
    state.planned == 0 -> R.string.summary_headline_empty
    completionRatio(state) >= 0.75f -> R.string.summary_headline_great
    completionRatio(state) >= 0.4f -> R.string.summary_headline_good
    else -> R.string.summary_headline_start
}

private fun summaryMood(state: TaskSummaryState): MokoMood = when {
    state.planned == 0 -> MokoMood.BORED
    completionRatio(state) >= 0.75f -> MokoMood.PROUD
    completionRatio(state) >= 0.4f -> MokoMood.HAPPY
    else -> MokoMood.CHEERING
}

@Preview(showBackground = true)
@Composable
private fun TaskSummaryScreenPreview() {
    JobTrackerTheme {
        TaskSummaryScreen(
            state = TaskSummaryState(
                rangeText = "14 Dec – 20 Dec",
                planned = 22,
                completed = 18,
                trackedText = "31h",
                averagePercent = 96,
                ratingCounts = TaskRating.entries.reversed().mapIndexed { index, rating -> RatingCountUi(rating, 7 - index * 2) },
                days = listOf("M", "T", "W", "T", "F", "S", "S").mapIndexed { index, label ->
                    DayBarUi(label = label, completionRatio = 1f - index * 0.12f, planned = if (index == 6) 0 else 3, isFuture = false)
                },
                skipped = listOf(SkippedTaskUi("Gym", "17 Dec")),
                daysWithoutPlan = 1,
                isLoading = false
            ),
            onAction = {}
        )
    }
}
