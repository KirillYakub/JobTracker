package com.kiras.tasks.presentation.daily_tasks

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.moko.MokoMood
import com.kiras.core.presentation.designsystem.components.tour.TourTarget
import com.kiras.core.presentation.designsystem.components.tour.tourTarget
import com.kiras.core.presentation.ui.ObserveAsEvents
import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.daily_tasks.components.CompleteTaskDialog
import com.kiras.tasks.presentation.daily_tasks.components.DateSwitcher
import com.kiras.tasks.presentation.daily_tasks.components.DayProgressCard
import com.kiras.tasks.presentation.daily_tasks.components.TaskCard
import com.kiras.tasks.presentation.daily_tasks.components.TaskDatePickerDialog
import com.kiras.tasks.presentation.daily_tasks.components.TaskEditorDialog
import com.kiras.tasks.presentation.daily_tasks.components.TasksMenu
import com.kiras.tasks.presentation.daily_tasks.model.TaskItemUi
import com.kiras.tasks.presentation.util.toDayTitle
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate

@Composable
fun DailyTasksScreenRoot(
    onOpenTimer: (String) -> Unit,
    onOpenResults: () -> Unit,
    avatar: @Composable () -> Unit = {},
    viewModel: DailyTasksViewModel = koinViewModel()
) {
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.onAction(DailyTasksAction.OnExportFilePick(uri.toString()))
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onAction(DailyTasksAction.OnImportFilePick(uri.toString()))
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(DailyTasksAction.OnScreenResume)
        onPauseOrDispose { viewModel.onAction(DailyTasksAction.OnScreenPause) }
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is DailyTasksEvent.OpenTimer -> onOpenTimer(event.taskId)
            is DailyTasksEvent.ShowMessage -> scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(event.message.asString(resources))
            }
        }
    }

    DailyTasksScreen(
        state = viewModel.state,
        snackbarHostState = snackbarHostState,
        avatar = avatar,
        onAction = { action ->
            when (action) {
                DailyTasksAction.OnResultsClick -> onOpenResults()
                DailyTasksAction.OnExportClick -> exportLauncher.launch("JobTracker_tasks_${LocalDate.now()}.json")
                DailyTasksAction.OnImportClick -> importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                else -> Unit
            }
            viewModel.onAction(action)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyTasksScreen(
    state: DailyTasksState,
    snackbarHostState: SnackbarHostState,
    avatar: @Composable () -> Unit,
    onAction: (DailyTasksAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.selectedDate.toDayTitle(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(text = stringResource(R.string.tasks))
                    }
                },
                navigationIcon = avatar,
                actions = {
                    if (state.isBackupInProgress) {
                        CircularProgressIndicator(modifier = Modifier.padding(12.dp).size(24.dp))
                    }
                    IconButton(
                        onClick = { onAction(DailyTasksAction.OnResultsClick) },
                        modifier = Modifier.tourTarget(TourTarget.TASK_RESULTS)
                    ) {
                        Icon(imageVector = Icons.Default.BarChart, contentDescription = stringResource(R.string.results))
                    }
                    TasksMenu(
                        isExpanded = state.isMenuExpanded,
                        onMenuClick = { onAction(DailyTasksAction.OnMenuClick) },
                        onDismiss = { onAction(DailyTasksAction.OnMenuDismiss) },
                        onExportClick = { onAction(DailyTasksAction.OnExportClick) },
                        onImportClick = { onAction(DailyTasksAction.OnImportClick) }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAction(DailyTasksAction.OnAddTaskClick) },
                shape = RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 30, bottomEndPercent = 30),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.tourTarget(TourTarget.ADD_TASK)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.add_task))
            }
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
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "dates") {
                    DateSwitcher(
                        selectedDate = state.selectedDate,
                        today = state.today,
                        onTodayClick = { onAction(DailyTasksAction.OnTodayClick) },
                        onTomorrowClick = { onAction(DailyTasksAction.OnTomorrowClick) },
                        onPickDateClick = { onAction(DailyTasksAction.OnPickDateClick) }
                    )
                }
                item(key = "day") {
                    DayProgressCard(
                        doneCount = state.doneCount,
                        totalCount = state.tasks.size,
                        mood = dayMood(state),
                        message = dayMessage(state),
                        modifier = Modifier
                            .fillMaxWidth()
                            .tourTarget(TourTarget.TASK_DAY_CARD)
                    )
                }
                items(items = state.tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onClick = { onAction(DailyTasksAction.OnTaskClick(task.id)) },
                        onToggleTimerClick = {
                            onAction(
                                if (task.isRunning) DailyTasksAction.OnStopTimerClick(task.id) else DailyTasksAction.OnStartTimerClick(task.id)
                            )
                        },
                        onCompleteToggle = { onAction(DailyTasksAction.OnCompleteToggle(task.id)) },
                        onEditClick = { onAction(DailyTasksAction.OnEditTaskClick(task.id)) },
                        onDeleteClick = { onAction(DailyTasksAction.OnDeleteTaskClick(task.id)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                    )
                }
            }
        }
    }

    state.editor?.let { editor ->
        TaskEditorDialog(
            editor = editor,
            onTitleChange = { onAction(DailyTasksAction.OnEditorTitleChange(it)) },
            onNoteChange = { onAction(DailyTasksAction.OnEditorNoteChange(it)) },
            onTimedToggle = { onAction(DailyTasksAction.OnEditorTimedToggle(it)) },
            onHoursChange = { onAction(DailyTasksAction.OnEditorHoursChange(it)) },
            onMinutesChange = { onAction(DailyTasksAction.OnEditorMinutesChange(it)) },
            onSave = { onAction(DailyTasksAction.OnEditorSave) },
            onDismiss = { onAction(DailyTasksAction.OnEditorDismiss) }
        )
    }
    state.completion?.let { completion ->
        CompleteTaskDialog(
            completion = completion,
            onNoteChange = { onAction(DailyTasksAction.OnCompletionNoteChange(it)) },
            onConfirm = { onAction(DailyTasksAction.OnCompletionConfirm) },
            onDismiss = { onAction(DailyTasksAction.OnCompletionDismiss) }
        )
    }
    state.taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { onAction(DailyTasksAction.OnDeleteDismiss) },
            title = { Text(text = stringResource(R.string.delete_task_title)) },
            text = { Text(text = stringResource(R.string.delete_task_text, task.title)) },
            confirmButton = {
                TextButton(onClick = { onAction(DailyTasksAction.OnDeleteConfirm) }) {
                    Text(text = stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(DailyTasksAction.OnDeleteDismiss) }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }
    if (state.isDatePickerVisible) {
        TaskDatePickerDialog(
            selectedDate = state.selectedDate,
            onDateSelect = { onAction(DailyTasksAction.OnDateSelect(it)) },
            onDismiss = { onAction(DailyTasksAction.OnDatePickerDismiss) }
        )
    }
}

private fun dayMood(state: DailyTasksState): MokoMood = when {
    state.tasks.any { it.isRunning } -> MokoMood.STUDYING
    state.tasks.isNotEmpty() && state.doneCount == state.tasks.size -> MokoMood.PROUD
    state.tasks.isEmpty() && state.selectedDate > state.today -> MokoMood.BORED
    else -> MokoMood.HAPPY
}

@Composable
private fun dayMessage(state: DailyTasksState): String = stringResource(
    when {
        state.tasks.any { it.isRunning } -> R.string.day_running
        state.tasks.isNotEmpty() && state.doneCount == state.tasks.size -> R.string.day_all_done
        state.tasks.isNotEmpty() -> R.string.day_keep_going
        state.selectedDate == state.today -> R.string.day_empty_today
        state.selectedDate > state.today -> R.string.day_empty_tomorrow
        else -> R.string.day_empty_other
    }
)

@Preview(showBackground = true)
@Composable
private fun DailyTasksScreenPreview() {
    JobTrackerTheme {
        DailyTasksScreen(
            state = DailyTasksState(
                tasks = listOf(
                    TaskItemUi(
                        id = "1",
                        title = "Learn English",
                        note = "",
                        completionNote = "",
                        isTimed = true,
                        isRunning = true,
                        isCompleted = false,
                        hasStarted = true,
                        elapsedText = "1h 52m",
                        targetText = "3h",
                        percent = 62,
                        rating = TaskRating.NORMAL,
                        nextRating = TaskRating.GOOD,
                        nextRatingText = "2h 15m"
                    ),
                    TaskItemUi(
                        id = "2",
                        title = "Send 3 applications",
                        note = "",
                        completionNote = "Two in Berlin, one remote",
                        isTimed = false,
                        isRunning = false,
                        isCompleted = true,
                        hasStarted = false,
                        elapsedText = "0m",
                        targetText = "0m",
                        percent = 0,
                        rating = null,
                        nextRating = null,
                        nextRatingText = ""
                    )
                ),
                isLoading = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            avatar = {},
            onAction = {}
        )
    }
}
