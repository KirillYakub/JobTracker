package com.kiras.companion.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CompanionMoodCalculatorTest {

    private val calm = MoodInputs(
        hasRunningTimer = false,
        tasksToday = 2,
        doneToday = 1,
        hasTaskForTomorrow = true,
        hour = 12,
        hasRecentRejection = false
    )

    @Test
    fun `a running timer always means studying`() {
        assertEquals(CompanionMood.STUDYING, CompanionMoodCalculator.calculate(calm.copy(hasRunningTimer = true, hour = 23)))
    }

    @Test
    fun `late at night Moko is sleepy`() {
        assertEquals(CompanionMood.SLEEPY, CompanionMoodCalculator.calculate(calm.copy(hour = 23)))
    }

    @Test
    fun `a fresh rejection makes Moko cheer the user up`() {
        assertEquals(CompanionMood.CHEERING, CompanionMoodCalculator.calculate(calm.copy(hasRecentRejection = true)))
    }

    @Test
    fun `all of today's tasks done makes Moko proud`() {
        assertEquals(CompanionMood.PROUD, CompanionMoodCalculator.calculate(calm.copy(doneToday = 2)))
    }

    @Test
    fun `after six pm without a plan for tomorrow Moko is bored`() {
        assertEquals(CompanionMood.BORED, CompanionMoodCalculator.calculate(calm.copy(hour = 19, hasTaskForTomorrow = false)))
    }

    @Test
    fun `otherwise Moko is happy`() {
        assertEquals(CompanionMood.HAPPY, CompanionMoodCalculator.calculate(calm))
    }
}
