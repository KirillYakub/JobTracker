package com.kiras.core.presentation.designsystem.components.tour

import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

fun Modifier.tourTarget(target: TourTarget): Modifier = composed {
    val registry = LocalTourTargetRegistry.current
    if (registry == null) {
        Modifier
    } else {
        DisposableEffect(registry, target) {
            onDispose { registry.remove(target) }
        }
        Modifier.onGloballyPositioned { coordinates -> registry.update(target, coordinates.boundsInRoot()) }
    }
}
