package com.kiras.rewards.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class RewardProgressCalculatorTest {

    private val chocolate = RewardRule(id = "chocolate", title = "Chocolate", everyVacancies = 5, createdAt = Instant.EPOCH)

    private fun claim(milestone: Int, ruleId: String = chocolate.id) = RewardClaim(ruleId, milestone, Instant.EPOCH)

    @Test
    fun `no milestones are earned before the first interval is reached`() {
        val progress = RewardProgressCalculator.calculate(chocolate, vacancyCount = 4, claims = emptyList())

        assertEquals(emptyList<RewardMilestone>(), progress.milestones)
        assertEquals(5, progress.nextMilestone)
        assertEquals(1, progress.vacanciesUntilNext)
    }

    @Test
    fun `every full interval earns one milestone`() {
        val progress = RewardProgressCalculator.calculate(chocolate, vacancyCount = 12, claims = emptyList())

        assertEquals(listOf(5, 10), progress.milestones.map { it.vacancyCount })
        assertEquals(2, progress.unclaimedCount)
        assertEquals(15, progress.nextMilestone)
        assertEquals(3, progress.vacanciesUntilNext)
    }

    @Test
    fun `claimed milestones are marked and other rules claims are ignored`() {
        val progress = RewardProgressCalculator.calculate(
            chocolate,
            vacancyCount = 10,
            claims = listOf(claim(5), claim(10, ruleId = "other"))
        )

        assertEquals(listOf(RewardMilestone(5, true), RewardMilestone(10, false)), progress.milestones)
        assertEquals(1, progress.unclaimedCount)
    }

    @Test
    fun `claimed milestones stay visible after vacancies are deleted`() {
        val progress = RewardProgressCalculator.calculate(chocolate, vacancyCount = 3, claims = listOf(claim(5)))

        assertEquals(listOf(RewardMilestone(5, true)), progress.milestones)
        assertEquals(0, progress.unclaimedCount)
    }

    @Test
    fun `only earned interval milestones can be claimed`() {
        assertTrue(RewardProgressCalculator.canClaim(chocolate, vacancyCount = 10, milestone = 10))
        assertFalse(RewardProgressCalculator.canClaim(chocolate, vacancyCount = 9, milestone = 10))
        assertFalse(RewardProgressCalculator.canClaim(chocolate, vacancyCount = 10, milestone = 7))
        assertFalse(RewardProgressCalculator.canClaim(chocolate, vacancyCount = 10, milestone = 0))
    }
}
