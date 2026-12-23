package com.kiras.companion.presentation.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiras.companion.domain.CompanionRepository
import com.kiras.companion.presentation.onboarding.model.OnboardingPhase
import com.kiras.companion.presentation.onboarding.model.TourStep
import com.kiras.companion.presentation.util.CompanionTab
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val companionRepository: CompanionRepository
) : ViewModel() {

    var state by mutableStateOf(OnboardingState())
        private set

    private val eventChannel = Channel<OnboardingEvent>()
    val events = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            val profile = companionRepository.observeProfile().first()
            if (!profile.isOnboardingDone) {
                state = state.copy(isVisible = true, name = profile.userName, savedName = profile.userName)
            }
        }
    }

    fun onAction(action: OnboardingAction) {
        when (action) {
            OnboardingAction.OnNextClick, OnboardingAction.OnNotificationPermissionResult -> next()
            is OnboardingAction.OnNameChange -> state = state.copy(name = action.value.take(MAX_NAME_LENGTH))
            OnboardingAction.OnNameConfirm -> confirmName()
            OnboardingAction.OnAllowNotificationsClick -> Unit
        }
    }

    private fun next() {
        when (state.phase) {
            OnboardingPhase.INTRO -> state = state.copy(phase = OnboardingPhase.ASK_NAME)
            OnboardingPhase.ASK_NAME -> confirmName()
            OnboardingPhase.GREETING -> showStep(TourStep.entries.first())
            OnboardingPhase.TOUR -> {
                val nextStep = TourStep.entries.getOrNull(state.tourStep.ordinal + 1)
                if (nextStep != null) {
                    showStep(nextStep)
                } else {
                    state = state.copy(phase = OnboardingPhase.FINISH)
                }
            }
            OnboardingPhase.FINISH -> finish()
        }
    }

    private fun confirmName() {
        val name = state.name.trim()
        if (name.isEmpty()) return
        state = state.copy(phase = OnboardingPhase.GREETING, name = name, savedName = name)
        viewModelScope.launch { companionRepository.saveUserName(name) }
    }

    private fun showStep(step: TourStep) {
        state = state.copy(phase = OnboardingPhase.TOUR, tourStep = step)
        viewModelScope.launch { eventChannel.send(OnboardingEvent.OpenTab(step.tab)) }
    }

    private fun finish() {
        viewModelScope.launch {
            companionRepository.completeOnboarding()
            state = state.copy(isVisible = false)
            eventChannel.send(OnboardingEvent.OpenTab(CompanionTab.VACANCIES))
        }
    }

    private companion object {
        const val MAX_NAME_LENGTH = 30
    }
}
