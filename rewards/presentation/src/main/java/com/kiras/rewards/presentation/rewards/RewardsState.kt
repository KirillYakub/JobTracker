package com.kiras.rewards.presentation.rewards

import com.kiras.rewards.domain.RewardProgress
import com.kiras.rewards.domain.RewardRule
import com.kiras.rewards.presentation.rewards.model.PendingClaimUi

data class RewardsState(
    val rewards: List<RewardProgress> = emptyList(),
    val vacancyCount: Int = 0,
    val isLoading: Boolean = true,
    val isAddDialogVisible: Boolean = false,
    val newRewardTitle: String = "",
    val newRewardInterval: String = "",
    val canAddReward: Boolean = false,
    val pendingClaim: PendingClaimUi? = null,
    val rewardToDelete: RewardRule? = null
)
