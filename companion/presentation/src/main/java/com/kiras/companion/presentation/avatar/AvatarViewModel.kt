package com.kiras.companion.presentation.avatar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.companion.domain.CompanionMoodCalculator
import com.kiras.companion.domain.CompanionRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AvatarViewModel(
    companionRepository: CompanionRepository
) : ViewModel() {

    var state by mutableStateOf(AvatarState())
        private set

    init {
        combine(
            companionRepository.observeProfile(),
            companionRepository.observeMoodInputs()
        ) { profile, inputs -> profile.userName to CompanionMoodCalculator.calculate(inputs) }
            .onEach { (name, mood) -> state = state.copy(userName = name, mood = mood) }
            .launchIn(viewModelScope)
    }

    fun onAction(action: AvatarAction) {
        when (action) {
            AvatarAction.OnAvatarClick -> state = state.copy(isBubbleVisible = !state.isBubbleVisible)
            AvatarAction.OnBubbleDismiss -> state = state.copy(isBubbleVisible = false)
        }
    }
}
