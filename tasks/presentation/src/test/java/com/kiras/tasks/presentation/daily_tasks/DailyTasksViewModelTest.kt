package com.kiras.tasks.presentation.daily_tasks

import androidx.lifecycle.SavedStateHandle
import com.kiras.tasks.presentation.fakes.FakeDailyTaskRepository
import com.kiras.tasks.presentation.fakes.FakeReminderScheduler
import com.kiras.tasks.presentation.fakes.FakeTaskBackupRepository
import com.kiras.tasks.presentation.testutil.MainDispatcherRule
import com.kiras.tasks.presentation.testutil.testTask
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class DailyTasksViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = LocalDate.of(2026, 12, 23)
    private val clock = Clock.fixed(Instant.parse("2026-12-23T10:00:00Z"), ZoneOffset.UTC)

    private lateinit var repository: FakeDailyTaskRepository
    private lateinit var scheduler: FakeReminderScheduler

    @Before
    fun setUp() {
        repository = FakeDailyTaskRepository()
        scheduler = FakeReminderScheduler()
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()): DailyTasksViewModel {
        return DailyTasksViewModel(savedStateHandle, repository, FakeTaskBackupRepository(), scheduler, clock)
    }

    private fun TestScope.collectEvents(viewModel: DailyTasksViewModel): List<DailyTasksEvent> {
        val events = mutableListOf<DailyTasksEvent>()
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.events.toList(events) }
        return events
    }

    @Test
    fun `saving the editor adds a task to the selected day and reschedules reminders`() {
        val viewModel = createViewModel()

        viewModel.onAction(DailyTasksAction.OnTomorrowClick)
        viewModel.onAction(DailyTasksAction.OnAddTaskClick)
        viewModel.onAction(DailyTasksAction.OnEditorTitleChange("  Learn English  "))
        viewModel.onAction(DailyTasksAction.OnEditorHoursChange("3"))
        viewModel.onAction(DailyTasksAction.OnEditorSave)

        val saved = repository.tasks.value.single()
        assertEquals("Learn English", saved.title)
        assertEquals(today.plusDays(1), saved.date)
        assertEquals(180, saved.targetMinutes)
        assertNull(viewModel.state.editor)
        assertEquals(1, scheduler.scheduleCount)
        assertEquals(1, viewModel.state.tasks.size)
    }

    @Test
    fun `timed task without a duration cannot be saved`() {
        val viewModel = createViewModel()

        viewModel.onAction(DailyTasksAction.OnAddTaskClick)
        viewModel.onAction(DailyTasksAction.OnEditorTitleChange("Gym"))
        viewModel.onAction(DailyTasksAction.OnEditorHoursChange("0"))
        viewModel.onAction(DailyTasksAction.OnEditorMinutesChange("0"))
        viewModel.onAction(DailyTasksAction.OnEditorSave)

        assertFalse(viewModel.state.editor!!.canSave)
        assertTrue(repository.tasks.value.isEmpty())
    }

    @Test
    fun `opening from the plan reminder shows tomorrow`() {
        val viewModel = createViewModel(SavedStateHandle(mapOf("showTomorrow" to true)))

        assertEquals(today.plusDays(1), viewModel.state.selectedDate)
    }

    @Test
    fun `clicking a timed task opens its timer`() = runTest {
        repository.tasks.value = listOf(testTask(id = "timed"))
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(DailyTasksAction.OnTaskClick("timed"))

        assertEquals(listOf(DailyTasksEvent.OpenTimer("timed")), events)
    }

    @Test
    fun `completing an untimed task stores the note`() {
        repository.tasks.value = listOf(testTask(id = "plain", isTimed = false, targetMinutes = 0))
        val viewModel = createViewModel()

        viewModel.onAction(DailyTasksAction.OnCompleteToggle("plain"))
        viewModel.onAction(DailyTasksAction.OnCompletionNoteChange("Two in Berlin"))
        viewModel.onAction(DailyTasksAction.OnCompletionConfirm)

        val task = repository.tasks.value.single()
        assertTrue(task.isManuallyCompleted)
        assertEquals("Two in Berlin", task.completionNote)
        assertTrue(viewModel.state.tasks.single().isCompleted)
    }

    @Test
    fun `starting a timer marks the task as running`() {
        repository.tasks.value = listOf(testTask(id = "timed"))
        val viewModel = createViewModel()

        viewModel.onAction(DailyTasksAction.OnStartTimerClick("timed"))

        assertTrue(viewModel.state.tasks.single().isRunning)
    }
}
