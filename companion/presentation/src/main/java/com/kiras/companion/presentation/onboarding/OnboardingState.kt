package com.kiras.companion.presentation.onboarding

import com.kiras.companion.presentation.onboarding.model.OnboardingPhase
import com.kiras.companion.presentation.onboarding.model.TourStep

data class OnboardingState(
    val isVisible: Boolean = false,
    val phase: OnboardingPhase = OnboardingPhase.INTRO,
    val tourStep: TourStep = TourStep.entries.first(),
    val name: String = "",
    val savedName: String = ""
) {
    val canConfirmName: Boolean
        get() = name.isNotBlank()
}
