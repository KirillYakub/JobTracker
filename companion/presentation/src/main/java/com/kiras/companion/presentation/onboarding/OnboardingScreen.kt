package com.kiras.companion.presentation.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kiras.companion.presentation.R
import com.kiras.companion.presentation.onboarding.components.SpeechBubble
import com.kiras.companion.presentation.onboarding.components.TourSpotlight
import com.kiras.companion.presentation.onboarding.components.UserBubble
import com.kiras.companion.presentation.onboarding.model.OnboardingPhase
import com.kiras.companion.presentation.onboarding.model.TourStep
import com.kiras.companion.presentation.util.CompanionTab
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.moko.MokoAvatar
import com.kiras.core.presentation.designsystem.components.moko.MokoMood
import com.kiras.core.presentation.designsystem.components.tour.LocalTourTargetRegistry
import com.kiras.core.presentation.ui.ObserveAsEvents
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingScreenRoot(
    onTabRequest: (CompanionTab) -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onAction(OnboardingAction.OnNotificationPermissionResult)
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is OnboardingEvent.OpenTab -> onTabRequest(event.tab)
        }
    }

    val state = viewModel.state
    if (!state.isVisible) return

    val needsNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

    BackHandler {}

    OnboardingScreen(
        state = state,
        targetRect = state.tourStep.target
            ?.takeIf { state.phase == OnboardingPhase.TOUR }
            ?.let { LocalTourTargetRegistry.current?.boundsOf(it) },
        needsNotificationPermission = needsNotificationPermission,
        onAction = { action ->
            if (action == OnboardingAction.OnAllowNotificationsClick) {
                if (needsNotificationPermission) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.onAction(OnboardingAction.OnNextClick)
                }
            } else {
                viewModel.onAction(action)
            }
        }
    )
}

@Composable
private fun OnboardingScreen(
    state: OnboardingState,
    targetRect: Rect?,
    needsNotificationPermission: Boolean,
    onAction: (OnboardingAction) -> Unit
) {
    var screenHeight by remember { mutableStateOf(0) }
    var screenWidth by remember { mutableStateOf(0) }
    val slide = remember { Animatable(-1f) }
    var isBubbleVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        slide.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        isBubbleVisible = true
    }
    val isPanelOnTop = targetRect != null && targetRect.center.y > screenHeight / 2f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged {
                screenHeight = it.height
                screenWidth = it.width
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        TourSpotlight(targetRect = targetRect)
        Row(
            modifier = Modifier
                .align(if (isPanelOnTop) Alignment.TopStart else Alignment.BottomStart)
                .safeDrawingPadding()
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .imePadding()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = if (isPanelOnTop) 16.dp else 96.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            MokoAvatar(
                mood = onboardingMood(state),
                contentDescription = stringResource(R.string.moko_description),
                modifier = Modifier
                    .width(96.dp)
                    .graphicsLayer { translationX = slide.value * (screenWidth + size.width) }
            )
            AnimatedVisibility(
                visible = isBubbleVisible,
                enter = fadeIn() + slideInVertically { it / 3 },
                modifier = Modifier.weight(1f)
            ) {
                AnimatedContent(
                    targetState = state.phase to state.tourStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboarding_message"
                ) { (phase, step) ->
                    ChatColumn(
                        state = state.copy(phase = phase, tourStep = step),
                        needsNotificationPermission = needsNotificationPermission,
                        onAction = onAction
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatColumn(
    state: OnboardingState,
    needsNotificationPermission: Boolean,
    onAction: (OnboardingAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (state.phase) {
            OnboardingPhase.INTRO -> {
                SpeechBubble(text = stringResource(R.string.onboarding_intro_1))
                SpeechBubble(text = stringResource(R.string.onboarding_intro_2))
                ChatButton(text = stringResource(R.string.onboarding_intro_button), onClick = { onAction(OnboardingAction.OnNextClick) })
            }
            OnboardingPhase.ASK_NAME -> {
                SpeechBubble(text = stringResource(R.string.onboarding_ask_name))
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { onAction(OnboardingAction.OnNameChange(it)) },
                    label = { Text(text = stringResource(R.string.onboarding_name_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onAction(OnboardingAction.OnNameConfirm) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                ChatButton(
                    text = stringResource(R.string.onboarding_name_button),
                    enabled = state.canConfirmName,
                    onClick = { onAction(OnboardingAction.OnNameConfirm) }
                )
            }
            OnboardingPhase.GREETING -> {
                UserBubble(text = state.savedName, modifier = Modifier.align(Alignment.End))
                SpeechBubble(text = stringResource(R.string.onboarding_greeting, state.savedName))
                ChatButton(text = stringResource(R.string.onboarding_greeting_button), onClick = { onAction(OnboardingAction.OnNextClick) })
            }
            OnboardingPhase.TOUR -> {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_step, state.tourStep.ordinal + 1, TourStep.entries.size),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                SpeechBubble(text = stringResource(state.tourStep.textRes))
                if (state.tourStep.asksForNotifications && needsNotificationPermission) {
                    ChatButton(
                        text = stringResource(R.string.onboarding_allow_notifications),
                        onClick = { onAction(OnboardingAction.OnAllowNotificationsClick) }
                    )
                } else {
                    ChatButton(text = stringResource(R.string.onboarding_next), onClick = { onAction(OnboardingAction.OnNextClick) })
                }
            }
            OnboardingPhase.FINISH -> {
                SpeechBubble(text = stringResource(R.string.onboarding_finish, state.savedName))
                ChatButton(text = stringResource(R.string.onboarding_finish_button), onClick = { onAction(OnboardingAction.OnNextClick) })
            }
        }
    }
}

@Composable
private fun ChatButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = text)
    }
}

private fun onboardingMood(state: OnboardingState): MokoMood = when (state.phase) {
    OnboardingPhase.INTRO, OnboardingPhase.ASK_NAME -> MokoMood.HAPPY
    OnboardingPhase.GREETING -> MokoMood.EXCITED
    OnboardingPhase.TOUR -> if (state.tourStep == TourStep.TASK_PROGRESS) MokoMood.STUDYING else MokoMood.HAPPY
    OnboardingPhase.FINISH -> MokoMood.PROUD
}

@Preview(showBackground = true)
@Composable
private fun OnboardingScreenPreview() {
    JobTrackerTheme {
        OnboardingScreen(
            state = OnboardingState(isVisible = true, phase = OnboardingPhase.GREETING, name = "Alex", savedName = "Alex"),
            targetRect = null,
            needsNotificationPermission = false,
            onAction = {}
        )
    }
}
