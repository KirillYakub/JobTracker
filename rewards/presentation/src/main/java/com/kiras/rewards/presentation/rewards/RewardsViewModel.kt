package com.kiras.rewards.presentation.rewards

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.core.domain.util.onFailure
import com.kiras.core.presentation.ui.asUiText
import com.kiras.rewards.domain.RewardClaim
import com.kiras.rewards.domain.RewardProgressCalculator
import com.kiras.rewards.domain.RewardRepository
import com.kiras.rewards.domain.RewardRule
import com.kiras.rewards.presentation.rewards.model.PendingClaimUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID

class RewardsViewModel(
    private val rewardRepository: RewardRepository
) : ViewModel() {

    var state by mutableStateOf(RewardsState())
        private set

    private val eventChannel = Channel<RewardsEvent>()
    val events = eventChannel.receiveAsFlow()

    init {
        combine(
            rewardRepository.observeRules(),
            rewardRepository.observeClaims(),
            rewardRepository.observeVacancyCount()
        ) { rules, claims, vacancyCount ->
            state = state.copy(
                rewards = rules.map { RewardProgressCalculator.calculate(it, vacancyCount, claims) },
                vacancyCount = vacancyCount,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    fun onAction(action: RewardsAction) {
        when (action) {
            RewardsAction.OnAddRewardClick -> state = state.copy(
                isAddDialogVisible = true,
                newRewardTitle = "",
                newRewardInterval = DEFAULT_INTERVAL.toString(),
                canAddReward = false
            )
            RewardsAction.OnAddRewardDismiss -> state = state.copy(isAddDialogVisible = false)
            is RewardsAction.OnRewardTitleChange -> updateNewReward(title = action.value)
            is RewardsAction.OnRewardIntervalChange -> updateNewReward(
                interval = action.value.filter(Char::isDigit).take(MAX_INTERVAL_DIGITS)
            )
            RewardsAction.OnAddRewardConfirm -> addReward()
            is RewardsAction.OnMilestoneClick -> requestClaim(action.ruleId, action.milestone)
            RewardsAction.OnClaimConfirm -> claimReward()
            RewardsAction.OnClaimDismiss -> state = state.copy(pendingClaim = null)
            is RewardsAction.OnDeleteRewardClick -> state = state.copy(
                rewardToDelete = state.rewards.find { it.rule.id == action.ruleId }?.rule
            )
            RewardsAction.OnDeleteRewardConfirm -> deleteReward()
            RewardsAction.OnDeleteRewardDismiss -> state = state.copy(rewardToDelete = null)
        }
    }

    private fun updateNewReward(title: String = state.newRewardTitle, interval: String = state.newRewardInterval) {
        state = state.copy(
            newRewardTitle = title,
            newRewardInterval = interval,
            canAddReward = title.isNotBlank() && (interval.toIntOrNull() ?: 0) > 0
        )
    }

    private fun addReward() {
        if (!state.canAddReward) return
        val rule = RewardRule(
            id = UUID.randomUUID().toString(),
            title = state.newRewardTitle.trim(),
            everyVacancies = state.newRewardInterval.toInt(),
            createdAt = Instant.now()
        )
        state = state.copy(isAddDialogVisible = false)
        viewModelScope.launch {
            rewardRepository.addRule(rule)
                .onFailure { error -> eventChannel.send(RewardsEvent.ShowError(error.asUiText())) }
        }
    }

    private fun requestClaim(ruleId: String, milestone: Int) {
        val progress = state.rewards.find { it.rule.id == ruleId } ?: return
        val isAlreadyClaimed = progress.milestones.any { it.vacancyCount == milestone && it.isClaimed }
        if (isAlreadyClaimed || !RewardProgressCalculator.canClaim(progress.rule, state.vacancyCount, milestone)) return
        state = state.copy(pendingClaim = PendingClaimUi(ruleId, progress.rule.title, milestone))
    }

    private fun claimReward() {
        val pending = state.pendingClaim ?: return
        state = state.copy(pendingClaim = null)
        viewModelScope.launch {
            rewardRepository.claimReward(RewardClaim(pending.ruleId, pending.milestone, Instant.now()))
                .onFailure { error -> eventChannel.send(RewardsEvent.ShowError(error.asUiText())) }
        }
    }

    private fun deleteReward() {
        val rule = state.rewardToDelete ?: return
        state = state.copy(rewardToDelete = null)
        viewModelScope.launch {
            rewardRepository.deleteRule(rule.id)
        }
    }

    private companion object {
        const val DEFAULT_INTERVAL = 5
        const val MAX_INTERVAL_DIGITS = 3
    }
}
