package com.kiras.companion.presentation.onboarding

import com.kiras.companion.domain.CompanionProfile
import com.kiras.companion.presentation.fakes.FakeCompanionRepository
import com.kiras.companion.presentation.onboarding.model.OnboardingPhase
import com.kiras.companion.presentation.onboarding.model.TourStep
import com.kiras.companion.presentation.testutil.MainDispatcherRule
import com.kiras.companion.presentation.util.CompanionTab
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun TestScope.collectEvents(viewModel: OnboardingViewModel): List<OnboardingEvent> {
        val events = mutableListOf<OnboardingEvent>()
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.events.toList(events) }
        return events
    }

    @Test
    fun `first launch shows the onboarding`() {
        val viewModel = OnboardingViewModel(FakeCompanionRepository())

        assertTrue(viewModel.state.isVisible)
        assertEquals(OnboardingPhase.INTRO, viewModel.state.phase)
    }

    @Test
    fun `finished onboarding is not shown again`() {
        val repository = FakeCompanionRepository(CompanionProfile(userName = "Alex", isOnboardingDone = true))

        assertFalse(OnboardingViewModel(repository).state.isVisible)
    }

    @Test
    fun `the tour cannot continue without a name`() {
        val viewModel = OnboardingViewModel(FakeCompanionRepository())

        viewModel.onAction(OnboardingAction.OnNextClick)
        viewModel.onAction(OnboardingAction.OnNameChange("   "))
        viewModel.onAction(OnboardingAction.OnNameConfirm)

        assertEquals(OnboardingPhase.ASK_NAME, viewModel.state.phase)
        assertFalse(viewModel.state.canConfirmName)
    }

    @Test
    fun `entering a name saves it and greets the user`() {
        val repository = FakeCompanionRepository()
        val viewModel = OnboardingViewModel(repository)

        viewModel.onAction(OnboardingAction.OnNextClick)
        viewModel.onAction(OnboardingAction.OnNameChange("  Alex "))
        viewModel.onAction(OnboardingAction.OnNameConfirm)

        assertEquals(OnboardingPhase.GREETING, viewModel.state.phase)
        assertEquals("Alex", repository.profile.value.userName)
    }

    @Test
    fun `walking through every step finishes the onboarding`() = runTest {
        val repository = FakeCompanionRepository()
        val viewModel = OnboardingViewModel(repository)
        val events = collectEvents(viewModel)

        viewModel.onAction(OnboardingAction.OnNextClick)
        viewModel.onAction(OnboardingAction.OnNameChange("Alex"))
        viewModel.onAction(OnboardingAction.OnNameConfirm)
        repeat(TourStep.entries.size + 2) { viewModel.onAction(OnboardingAction.OnNextClick) }

        assertTrue(repository.profile.value.isOnboardingDone)
        assertFalse(viewModel.state.isVisible)
        assertEquals(OnboardingEvent.OpenTab(CompanionTab.TASKS), events.first())
        assertEquals(OnboardingEvent.OpenTab(CompanionTab.TASKS), events.last())
        assertEquals(TourStep.entries.size + 1, events.size)
    }
}
