package com.kiras.companion.presentation.onboarding

sealed interface OnboardingAction {
    data object OnNextClick : OnboardingAction
    data class OnNameChange(val value: String) : OnboardingAction
    data object OnNameConfirm : OnboardingAction
    data object OnAllowNotificationsClick : OnboardingAction
    data object OnNotificationPermissionResult : OnboardingAction
}
