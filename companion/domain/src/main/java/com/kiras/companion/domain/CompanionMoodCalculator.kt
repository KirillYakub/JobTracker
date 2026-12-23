package com.kiras.companion.domain

object CompanionMoodCalculator {

    private const val NIGHT_START_HOUR = 23
    private const val NIGHT_END_HOUR = 6
    private const val PLANNING_HOUR = 18

    fun calculate(inputs: MoodInputs): CompanionMood = when {
        inputs.hasRunningTimer -> CompanionMood.STUDYING
        inputs.hour >= NIGHT_START_HOUR || inputs.hour < NIGHT_END_HOUR -> CompanionMood.SLEEPY
        inputs.hasRecentRejection -> CompanionMood.CHEERING
        inputs.tasksToday > 0 && inputs.doneToday >= inputs.tasksToday -> CompanionMood.PROUD
        inputs.hour >= PLANNING_HOUR && !inputs.hasTaskForTomorrow -> CompanionMood.BORED
        else -> CompanionMood.HAPPY
    }
}
