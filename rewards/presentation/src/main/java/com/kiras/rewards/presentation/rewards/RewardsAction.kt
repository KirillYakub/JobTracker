package com.kiras.rewards.presentation.rewards

sealed interface RewardsAction {
    data object OnAddRewardClick : RewardsAction
    data object OnAddRewardDismiss : RewardsAction
    data class OnRewardTitleChange(val value: String) : RewardsAction
    data class OnRewardIntervalChange(val value: String) : RewardsAction
    data object OnAddRewardConfirm : RewardsAction
    data class OnMilestoneClick(val ruleId: String, val milestone: Int) : RewardsAction
    data object OnClaimConfirm : RewardsAction
    data object OnClaimDismiss : RewardsAction
    data class OnDeleteRewardClick(val ruleId: String) : RewardsAction
    data object OnDeleteRewardConfirm : RewardsAction
    data object OnDeleteRewardDismiss : RewardsAction
}
