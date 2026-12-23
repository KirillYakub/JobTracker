package com.kiras.core.presentation.designsystem.components

import androidx.compose.ui.graphics.vector.ImageVector
import com.kiras.core.presentation.designsystem.components.tour.TourTarget

data class FloatingNavItem(
    val key: String,
    val icon: ImageVector,
    val contentDescription: String,
    val isSelected: Boolean,
    val tourTarget: TourTarget? = null
)
