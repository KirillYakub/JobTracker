package com.kiras.rewards.presentation.rewards

import com.kiras.core.domain.util.DataError
import com.kiras.core.presentation.ui.R
import com.kiras.core.presentation.ui.UiText
import com.kiras.rewards.domain.RewardMilestone
import com.kiras.rewards.domain.RewardRule
import com.kiras.rewards.presentation.fakes.FakeRewardRepository
import com.kiras.rewards.presentation.rewards.model.PendingClaimUi
import com.kiras.rewards.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class RewardsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRewardRepository

    private val chocolate = RewardRule(id = "chocolate", title = "Chocolate", everyVacancies = 5, createdAt = Instant.EPOCH)

    @Before
    fun setUp() {
        repository = FakeRewardRepository()
        repository.rules.value = listOf(chocolate)
        repository.vacancyCount.value = 11
    }

    @Test
    fun `earned milestones are shown for every full interval`() {
        val viewModel = RewardsViewModel(repository)

        val progress = viewModel.state.rewards.single()
        assertEquals(listOf(RewardMilestone(5, false), RewardMilestone(10, false)), progress.milestones)
        assertEquals(4, progress.vacanciesUntilNext)
        assertFalse(viewModel.state.isLoading)
    }

    @Test
    fun `claiming asks for confirmation before marking the reward as received`() {
        val viewModel = RewardsViewModel(repository)

        viewModel.onAction(RewardsAction.OnMilestoneClick("chocolate", 5))

        assertEquals(PendingClaimUi("chocolate", "Chocolate", 5), viewModel.state.pendingClaim)
        assertTrue(repository.claims.value.isEmpty())

        viewModel.onAction(RewardsAction.OnClaimConfirm)

        assertNull(viewModel.state.pendingClaim)
        assertEquals(listOf(5), repository.claims.value.map { it.milestone })
        assertEquals(RewardMilestone(5, true), viewModel.state.rewards.single().milestones.first())
    }

    @Test
    fun `dismissing the confirmation keeps the reward unclaimed`() {
        val viewModel = RewardsViewModel(repository)

        viewModel.onAction(RewardsAction.OnMilestoneClick("chocolate", 5))
        viewModel.onAction(RewardsAction.OnClaimDismiss)

        assertNull(viewModel.state.pendingClaim)
        assertTrue(repository.claims.value.isEmpty())
    }

    @Test
    fun `a received reward cannot be unchecked`() {
        val viewModel = RewardsViewModel(repository)
        viewModel.onAction(RewardsAction.OnMilestoneClick("chocolate", 5))
        viewModel.onAction(RewardsAction.OnClaimConfirm)

        viewModel.onAction(RewardsAction.OnMilestoneClick("chocolate", 5))

        assertNull(viewModel.state.pendingClaim)
        assertTrue(viewModel.state.rewards.single().milestones.first().isClaimed)
    }

    @Test
    fun `milestones that are not earned yet cannot be claimed`() {
        val viewModel = RewardsViewModel(repository)

        viewModel.onAction(RewardsAction.OnMilestoneClick("chocolate", 15))

        assertNull(viewModel.state.pendingClaim)
    }

    @Test
    fun `adding a reward needs a title and a positive interval`() {
        val viewModel = RewardsViewModel(repository)
        viewModel.onAction(RewardsAction.OnAddRewardClick)

        assertFalse(viewModel.state.canAddReward)
        viewModel.onAction(RewardsAction.OnRewardTitleChange("  Ice cream  "))
        viewModel.onAction(RewardsAction.OnRewardIntervalChange("0"))
        assertFalse(viewModel.state.canAddReward)
        viewModel.onAction(RewardsAction.OnRewardIntervalChange("1a0"))
        assertTrue(viewModel.state.canAddReward)

        viewModel.onAction(RewardsAction.OnAddRewardConfirm)

        val added = repository.rules.value.last()
        assertEquals("Ice cream", added.title)
        assertEquals(10, added.everyVacancies)
        assertFalse(viewModel.state.isAddDialogVisible)
    }

    @Test
    fun `failing to add a reward shows an error`() = runTest {
        repository.addRuleError = DataError.Local.DISK_FULL
        val viewModel = RewardsViewModel(repository)
        val events = mutableListOf<RewardsEvent>()
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.events.toList(events) }

        viewModel.onAction(RewardsAction.OnAddRewardClick)
        viewModel.onAction(RewardsAction.OnRewardTitleChange("Chocolate"))
        viewModel.onAction(RewardsAction.OnAddRewardConfirm)

        assertEquals(listOf(RewardsEvent.ShowError(UiText.StringResource(R.string.error_disk_full))), events)
    }

    @Test
    fun `deleting a reward removes it after confirmation`() {
        val viewModel = RewardsViewModel(repository)

        viewModel.onAction(RewardsAction.OnDeleteRewardClick("chocolate"))
        assertEquals(chocolate, viewModel.state.rewardToDelete)
        viewModel.onAction(RewardsAction.OnDeleteRewardConfirm)

        assertTrue(viewModel.state.rewards.isEmpty())
    }
}
