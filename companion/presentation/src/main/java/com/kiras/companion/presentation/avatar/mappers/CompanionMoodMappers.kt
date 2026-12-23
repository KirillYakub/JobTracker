package com.kiras.companion.presentation.avatar.mappers

import com.kiras.companion.domain.CompanionMood
import com.kiras.core.presentation.designsystem.components.moko.MokoMood

fun CompanionMood.toMokoMood(): MokoMood = when (this) {
    CompanionMood.HAPPY -> MokoMood.HAPPY
    CompanionMood.STUDYING -> MokoMood.STUDYING
    CompanionMood.PROUD -> MokoMood.PROUD
    CompanionMood.BORED -> MokoMood.BORED
    CompanionMood.CHEERING -> MokoMood.CHEERING
    CompanionMood.SLEEPY -> MokoMood.SLEEPY
}
