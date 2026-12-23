package com.kiras.companion.domain

import kotlinx.coroutines.flow.Flow

interface CompanionRepository {

    fun observeProfile(): Flow<CompanionProfile>

    fun observeMoodInputs(): Flow<MoodInputs>

    suspend fun saveUserName(name: String)

    suspend fun completeOnboarding()
}
