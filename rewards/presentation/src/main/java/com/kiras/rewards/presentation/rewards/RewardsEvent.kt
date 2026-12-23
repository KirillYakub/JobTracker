package com.kiras.rewards.presentation.rewards

import com.kiras.core.presentation.ui.UiText

sealed interface RewardsEvent {
    data class ShowError(val message: UiText) : RewardsEvent
}
