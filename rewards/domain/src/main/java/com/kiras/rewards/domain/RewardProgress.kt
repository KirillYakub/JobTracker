package com.kiras.rewards.domain

data class RewardProgress(
    val rule: RewardRule,
    val milestones: List<RewardMilestone>,
    val nextMilestone: Int,
    val vacanciesUntilNext: Int
) {

    val unclaimedCount: Int
        get() = milestones.count { !it.isClaimed }
}
