package com.kiras.jobtracker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.kiras.core.presentation.designsystem.components.tour.TourTarget
import com.kiras.core.presentation.designsystem.components.tour.tourTarget

@Composable
fun BottomNavigationBar(
    selectedTab: BottomTab,
    onTabClick: (BottomTab) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabClick(tab) },
                icon = { Icon(imageVector = tab.icon(), contentDescription = null) },
                label = { Text(text = stringResource(tab.labelRes())) },
                colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.tourTarget(tab.tourTarget())
            )
        }
    }
}

private fun BottomTab.icon(): ImageVector = when (this) {
    BottomTab.VACANCIES -> Icons.Default.Work
    BottomTab.TASKS -> Icons.Default.CheckCircle
    BottomTab.STATISTICS -> Icons.Default.PieChart
    BottomTab.REWARDS -> Icons.Default.EmojiEvents
}

private fun BottomTab.labelRes(): Int = when (this) {
    BottomTab.VACANCIES -> R.string.nav_vacancies
    BottomTab.TASKS -> R.string.nav_tasks
    BottomTab.STATISTICS -> R.string.nav_statistics
    BottomTab.REWARDS -> R.string.nav_rewards
}

private fun BottomTab.tourTarget(): TourTarget = when (this) {
    BottomTab.VACANCIES -> TourTarget.VACANCIES_TAB
    BottomTab.TASKS -> TourTarget.TASKS_TAB
    BottomTab.STATISTICS -> TourTarget.STATISTICS_TAB
    BottomTab.REWARDS -> TourTarget.REWARDS_TAB
}
