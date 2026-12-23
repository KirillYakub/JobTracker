package com.kiras.companion.presentation.onboarding

import com.kiras.companion.presentation.util.CompanionTab

sealed interface OnboardingEvent {
    data class OpenTab(val tab: CompanionTab) : OnboardingEvent
}
