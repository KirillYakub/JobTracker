package com.kiras.companion.presentation.avatar

sealed interface AvatarAction {
    data object OnAvatarClick : AvatarAction
    data object OnBubbleDismiss : AvatarAction
}
