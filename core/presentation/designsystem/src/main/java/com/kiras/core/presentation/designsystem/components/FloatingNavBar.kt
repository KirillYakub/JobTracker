package com.kiras.core.presentation.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Work
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.NavPillBorderDark
import com.kiras.core.presentation.designsystem.NavPillContainer
import com.kiras.core.presentation.designsystem.NavPillContent
import com.kiras.core.presentation.designsystem.NavPillSelectedContainer
import com.kiras.core.presentation.designsystem.NavPillSelectedContent
import com.kiras.core.presentation.designsystem.components.tour.tourTarget

@Composable
fun FloatingNavBar(
    items: List<FloatingNavItem>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = NavPillContainer,
        contentColor = NavPillContent,
        border = if (isSystemInDarkTheme()) BorderStroke(1.dp, NavPillBorderDark) else null,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .padding(6.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val itemModifier = Modifier
                    .semantics {
                        selected = item.isSelected
                        role = Role.Tab
                    }
                    .then(item.tourTarget?.let { Modifier.tourTarget(it) } ?: Modifier)
                if (item.isSelected) {
                    FilledIconButton(
                        onClick = { onItemClick(item.key) },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = NavPillSelectedContainer,
                            contentColor = NavPillSelectedContent
                        ),
                        modifier = itemModifier
                    ) {
                        Icon(imageVector = item.icon, contentDescription = item.contentDescription)
                    }
                } else {
                    IconButton(
                        onClick = { onItemClick(item.key) },
                        colors = IconButtonDefaults.iconButtonColors(contentColor = NavPillContent),
                        modifier = itemModifier
                    ) {
                        Icon(imageVector = item.icon, contentDescription = item.contentDescription)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun FloatingNavBarPreview() {
    JobTrackerTheme {
        FloatingNavBar(
            items = listOf(
                FloatingNavItem(key = "today", icon = Icons.Default.CheckCircle, contentDescription = "Today", isSelected = true),
                FloatingNavItem(key = "results", icon = Icons.Default.BarChart, contentDescription = "Results", isSelected = false),
                FloatingNavItem(key = "jobs", icon = Icons.Default.Work, contentDescription = "Job search", isSelected = false)
            ),
            onItemClick = {}
        )
    }
}
