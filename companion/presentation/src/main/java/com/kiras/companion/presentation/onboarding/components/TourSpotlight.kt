package com.kiras.companion.presentation.onboarding.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun TourSpotlight(
    targetRect: Rect?,
    modifier: Modifier = Modifier
) {
    val scrim = MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f)
    val ring = MaterialTheme.colorScheme.secondaryContainer
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    ) {
        drawRect(color = scrim)
        if (targetRect != null) {
            val padding = 8.dp.toPx()
            val hole = targetRect.inflate(padding)
            val corner = CornerRadius(20.dp.toPx(), 20.dp.toPx())
            drawRoundRect(
                color = Color.Black,
                topLeft = Offset(hole.left, hole.top),
                size = Size(hole.width, hole.height),
                cornerRadius = corner,
                blendMode = BlendMode.Clear
            )
            drawRoundRect(
                color = ring,
                topLeft = Offset(hole.left, hole.top),
                size = Size(hole.width, hole.height),
                cornerRadius = corner,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}
