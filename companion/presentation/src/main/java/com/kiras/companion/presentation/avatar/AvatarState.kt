package com.kiras.companion.presentation.avatar

import com.kiras.companion.domain.CompanionMood

data class AvatarState(
    val mood: CompanionMood = CompanionMood.HAPPY,
    val userName: String = "",
    val isBubbleVisible: Boolean = false
)
