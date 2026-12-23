package com.kiras.tasks.presentation.task_timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.activity.compose.BackHandler
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.moko.MokoAvatar
import com.kiras.core.presentation.designsystem.components.moko.MokoMood
import com.kiras.core.presentation.ui.ObserveAsEvents
import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.task_timer.components.RatingChips
import com.kiras.tasks.presentation.task_timer.components.TimerRing
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TaskTimerScreenRoot(
    onBackClick: () -> Unit,
    viewModel: TaskTimerViewModel = koinViewModel()
) {
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(TaskTimerAction.OnScreenResume)
        onPauseOrDispose { viewModel.onAction(TaskTimerAction.OnScreenPause) }
    }
    BackHandler { viewModel.onAction(TaskTimerAction.OnBackClick) }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            TaskTimerEvent.NavigateBack -> onBackClick()
            is TaskTimerEvent.ShowMessage -> scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(event.message.asString(resources))
            }
        }
    }

    TaskTimerScreen(
        state = viewModel.state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskTimerScreen(
    state: TaskTimerState,
    snackbarHostState: SnackbarHostState,
    onAction: (TaskTimerAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.timer_title),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(text = state.title)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { onAction(TaskTimerAction.OnBackClick) }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            TimerRing(
                percent = state.percent,
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MokoAvatar(
                        mood = timerMood(state),
                        modifier = Modifier.width(96.dp),
                        contentDescription = stringResource(R.string.moko_description)
                    )
                    Text(
                        text = state.elapsedText,
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = stringResource(R.string.timer_of_target, state.targetText, state.percent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            RatingChips(
                rating = state.rating,
                nextRating = state.nextRating,
                nextRatingInText = state.nextRatingInText,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.timer_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            OutlinedTextField(
                value = state.completionNote,
                onValueChange = { onAction(TaskTimerAction.OnNoteChange(it)) },
                label = { Text(text = stringResource(R.string.timer_note)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onAction(TaskTimerAction.OnMarkDoneClick) },
                    enabled = !state.isCompleted || state.isRunning,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(text = stringResource(if (state.isCompleted && !state.isRunning) R.string.timer_completed else R.string.timer_mark_done))
                }
                Button(
                    onClick = { onAction(if (state.isRunning) TaskTimerAction.OnStopClick else TaskTimerAction.OnStartClick) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(
                        text = stringResource(
                            when {
                                state.isRunning -> R.string.timer_stop
                                state.hasStarted -> R.string.timer_resume
                                else -> R.string.timer_start
                            }
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.size(8.dp))
        }
    }
}

private fun timerMood(state: TaskTimerState): MokoMood = when {
    state.isRunning -> MokoMood.STUDYING
    state.percent >= 100 -> MokoMood.PROUD
    state.isCompleted -> MokoMood.PROUD
    else -> MokoMood.HAPPY
}

@Preview(showBackground = true)
@Composable
private fun TaskTimerScreenPreview() {
    JobTrackerTheme {
        TaskTimerScreen(
            state = TaskTimerState(
                title = "Learn English",
                elapsedText = "2:14:08",
                targetText = "3h",
                percent = 74,
                rating = TaskRating.NORMAL,
                nextRating = TaskRating.GOOD,
                nextRatingInText = "1m",
                isRunning = true,
                hasStarted = true,
                isLoading = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
