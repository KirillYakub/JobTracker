package com.kiras.rewards.domain

object RewardProgressCalculator {

    fun calculate(rule: RewardRule, vacancyCount: Int, claims: List<RewardClaim>): RewardProgress {
        val claimedMilestones = claims
            .filter { it.ruleId == rule.id }
            .map { it.milestone }
            .toSet()
        val earnedMilestones = (1..vacancyCount / rule.everyVacancies).map { it * rule.everyVacancies }
        val milestones = (earnedMilestones + claimedMilestones)
            .distinct()
            .sorted()
            .map { RewardMilestone(vacancyCount = it, isClaimed = it in claimedMilestones) }
        val nextMilestone = (vacancyCount / rule.everyVacancies + 1) * rule.everyVacancies
        return RewardProgress(
            rule = rule,
            milestones = milestones,
            nextMilestone = nextMilestone,
            vacanciesUntilNext = nextMilestone - vacancyCount
        )
    }

    fun canClaim(rule: RewardRule, vacancyCount: Int, milestone: Int): Boolean {
        return milestone > 0 && milestone % rule.everyVacancies == 0 && milestone <= vacancyCount
    }
}
