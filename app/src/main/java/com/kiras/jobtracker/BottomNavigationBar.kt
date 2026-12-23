package com.kiras.jobtracker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kiras.core.presentation.designsystem.components.FloatingNavBar
import com.kiras.core.presentation.designsystem.components.FloatingNavItem
import com.kiras.core.presentation.designsystem.components.tour.TourTarget

@Composable
fun BottomNavigationBar(
    selectedTab: BottomTab,
    onTabClick: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isTasksPart = selectedTab == BottomTab.TODAY || selectedTab == BottomTab.RESULTS
    val items = if (isTasksPart) {
        listOf(
            FloatingNavItem(BottomTab.TODAY.name, Icons.Default.Today, stringResource(R.string.nav_today), selectedTab == BottomTab.TODAY, TourTarget.TODAY_TAB),
            FloatingNavItem(BottomTab.RESULTS.name, Icons.Default.BarChart, stringResource(R.string.nav_results), selectedTab == BottomTab.RESULTS, TourTarget.RESULTS_TAB),
            FloatingNavItem(BottomTab.VACANCIES.name, Icons.Default.Work, stringResource(R.string.nav_job_search), false, TourTarget.JOB_SEARCH_TAB)
        )
    } else {
        listOf(
            FloatingNavItem(BottomTab.VACANCIES.name, Icons.Default.Work, stringResource(R.string.nav_vacancies), selectedTab == BottomTab.VACANCIES, TourTarget.VACANCIES_TAB),
            FloatingNavItem(BottomTab.STATISTICS.name, Icons.Default.PieChart, stringResource(R.string.nav_statistics), selectedTab == BottomTab.STATISTICS, TourTarget.STATISTICS_TAB),
            FloatingNavItem(BottomTab.REWARDS.name, Icons.Default.EmojiEvents, stringResource(R.string.nav_rewards), selectedTab == BottomTab.REWARDS, TourTarget.REWARDS_TAB),
            FloatingNavItem(BottomTab.TODAY.name, Icons.Default.CheckCircle, stringResource(R.string.nav_tasks), false, TourTarget.TASKS_TAB)
        )
    }
    FloatingNavBar(
        items = items,
        onItemClick = { key -> onTabClick(BottomTab.valueOf(key)) },
        modifier = modifier
    )
}
