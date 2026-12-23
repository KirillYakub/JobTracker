package com.kiras.companion.presentation.fakes

import com.kiras.companion.domain.CompanionProfile
import com.kiras.companion.domain.CompanionRepository
import com.kiras.companion.domain.MoodInputs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCompanionRepository(
    profile: CompanionProfile = CompanionProfile(userName = "", isOnboardingDone = false)
) : CompanionRepository {

    val profile = MutableStateFlow(profile)
    val moodInputs = MutableStateFlow(
        MoodInputs(
            hasRunningTimer = false,
            tasksToday = 0,
            doneToday = 0,
            hasTaskForTomorrow = false,
            hour = 12,
            hasRecentRejection = false
        )
    )

    override fun observeProfile(): Flow<CompanionProfile> = profile

    override fun observeMoodInputs(): Flow<MoodInputs> = moodInputs

    override suspend fun saveUserName(name: String) {
        profile.value = profile.value.copy(userName = name)
    }

    override suspend fun completeOnboarding() {
        profile.value = profile.value.copy(isOnboardingDone = true)
    }
}
