package com.kiras.core.presentation.designsystem.components.tour

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Rect

@Stable
class TourTargetRegistry {

    private val bounds = mutableStateMapOf<TourTarget, Rect>()

    fun update(target: TourTarget, rect: Rect) {
        if (bounds[target] != rect) bounds[target] = rect
    }

    fun remove(target: TourTarget) {
        bounds.remove(target)
    }

    fun boundsOf(target: TourTarget): Rect? = bounds[target]
}
