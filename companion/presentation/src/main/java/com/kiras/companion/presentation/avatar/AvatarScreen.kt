package com.kiras.companion.presentation.avatar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.kiras.companion.domain.CompanionMood
import com.kiras.companion.presentation.R
import com.kiras.companion.presentation.avatar.mappers.toMokoMood
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.moko.MokoAvatar
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AvatarScreenRoot(
    viewModel: AvatarViewModel = koinViewModel()
) {
    AvatarScreen(
        state = viewModel.state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun AvatarScreen(
    state: AvatarState,
    onAction: (AvatarAction) -> Unit
) {
    Box {
        IconButton(onClick = { onAction(AvatarAction.OnAvatarClick) }) {
            MokoAvatar(
                mood = state.mood.toMokoMood(),
                contentDescription = stringResource(R.string.moko_description),
                modifier = Modifier.size(36.dp)
            )
        }
        if (state.isBubbleVisible) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, with(LocalDensity.current) { 52.dp.roundToPx() }),
                onDismissRequest = { onAction(AvatarAction.OnBubbleDismiss) },
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .widthIn(max = 280.dp)
                ) {
                    Text(
                        text = bubbleText(state),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun bubbleText(state: AvatarState): String {
    val name = state.userName
    return when (state.mood) {
        CompanionMood.HAPPY -> stringResource(R.string.avatar_happy, name)
        CompanionMood.STUDYING -> stringResource(R.string.avatar_studying, name)
        CompanionMood.PROUD -> stringResource(R.string.avatar_proud, name)
        CompanionMood.BORED -> stringResource(R.string.avatar_bored)
        CompanionMood.CHEERING -> stringResource(R.string.avatar_cheering, name)
        CompanionMood.SLEEPY -> stringResource(R.string.avatar_sleepy, name)
    }
}

@Preview(showBackground = true)
@Composable
private fun AvatarScreenPreview() {
    JobTrackerTheme {
        AvatarScreen(
            state = AvatarState(mood = CompanionMood.HAPPY, userName = "Alex", isBubbleVisible = true),
            onAction = {}
        )
    }
}
