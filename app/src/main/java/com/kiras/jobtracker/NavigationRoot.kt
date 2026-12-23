package com.kiras.jobtracker

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.navDeepLink
import com.kiras.companion.presentation.avatar.AvatarScreenRoot
import com.kiras.companion.presentation.onboarding.OnboardingScreenRoot
import com.kiras.companion.presentation.util.CompanionTab
import com.kiras.core.presentation.designsystem.components.tour.LocalTourTargetRegistry
import com.kiras.core.presentation.designsystem.components.tour.TourTargetRegistry
import com.kiras.rewards.presentation.rewards.RewardsScreenRoot
import com.kiras.rewards.presentation.util.RewardsGraphRoute
import com.kiras.rewards.presentation.util.RewardsRoute
import com.kiras.statistics.presentation.statistics.StatisticsScreenRoot
import com.kiras.statistics.presentation.util.StatisticsGraphRoute
import com.kiras.statistics.presentation.util.StatisticsRoute
import com.kiras.tasks.presentation.daily_tasks.DailyTasksScreenRoot
import com.kiras.tasks.presentation.task_summary.TaskSummaryScreenRoot
import com.kiras.tasks.presentation.task_timer.TaskTimerScreenRoot
import com.kiras.tasks.presentation.util.DailyTasksRoute
import com.kiras.tasks.presentation.util.TaskSummaryRoute
import com.kiras.tasks.presentation.util.TaskTimerRoute
import com.kiras.tasks.presentation.util.TasksGraphRoute
import com.kiras.vacancy.presentation.util.VacancyEditRoute
import com.kiras.vacancy.presentation.util.VacancyGraphRoute
import com.kiras.vacancy.presentation.util.VacancyListRoute
import com.kiras.vacancy.presentation.vacancy_edit.VacancyEditScreenRoot
import com.kiras.vacancy.presentation.vacancy_list.VacancyListScreenRoot

@Composable
fun NavigationRoot(navController: NavHostController) {
    val tourTargetRegistry = remember { TourTargetRegistry() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val selectedTab = when {
        destination == null -> null
        destination.hasRoute<DailyTasksRoute>() -> BottomTab.TODAY
        destination.hasRoute<TaskSummaryRoute>() -> BottomTab.RESULTS
        destination.hasRoute<VacancyListRoute>() -> BottomTab.VACANCIES
        destination.hasRoute<StatisticsRoute>() -> BottomTab.STATISTICS
        destination.hasRoute<RewardsRoute>() -> BottomTab.REWARDS
        else -> null
    }

    fun navigateToTab(tab: BottomTab) {
        val route: Any = when (tab) {
            BottomTab.TODAY -> TasksGraphRoute
            BottomTab.RESULTS -> TaskSummaryRoute()
            BottomTab.VACANCIES -> VacancyGraphRoute
            BottomTab.STATISTICS -> StatisticsGraphRoute
            BottomTab.REWARDS -> RewardsGraphRoute
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val avatar: @Composable () -> Unit = { AvatarScreenRoot() }

    CompositionLocalProvider(LocalTourTargetRegistry provides tourTargetRegistry) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = TasksGraphRoute,
                modifier = Modifier.fillMaxSize()
            ) {
                navigation<TasksGraphRoute>(startDestination = DailyTasksRoute()) {
                    composable<DailyTasksRoute>(
                        deepLinks = listOf(navDeepLink<DailyTasksRoute>(basePath = "jobtracker://tasks/plan"))
                    ) {
                        DailyTasksScreenRoot(
                            onOpenTimer = { taskId -> navController.navigate(TaskTimerRoute(taskId)) },
                            avatar = avatar
                        )
                    }
                    composable<TaskTimerRoute> {
                        TaskTimerScreenRoot(
                            onBackClick = { navController.navigateUp() }
                        )
                    }
                    composable<TaskSummaryRoute>(
                        deepLinks = listOf(navDeepLink<TaskSummaryRoute>(basePath = "jobtracker://tasks/summary"))
                    ) {
                        TaskSummaryScreenRoot(avatar = avatar)
                    }
                }
                navigation<VacancyGraphRoute>(startDestination = VacancyListRoute) {
                    composable<VacancyListRoute> {
                        VacancyListScreenRoot(
                            onAddVacancyClick = { navController.navigate(VacancyEditRoute()) },
                            onVacancyClick = { id -> navController.navigate(VacancyEditRoute(vacancyId = id)) },
                            avatar = avatar
                        )
                    }
                    composable<VacancyEditRoute> {
                        VacancyEditScreenRoot(
                            onBackClick = { navController.navigateUp() }
                        )
                    }
                }
                navigation<StatisticsGraphRoute>(startDestination = StatisticsRoute) {
                    composable<StatisticsRoute> {
                        StatisticsScreenRoot(avatar = avatar)
                    }
                }
                navigation<RewardsGraphRoute>(startDestination = RewardsRoute) {
                    composable<RewardsRoute> {
                        RewardsScreenRoot(avatar = avatar)
                    }
                }
            }
            if (selectedTab != null) {
                BottomNavigationBar(
                    selectedTab = selectedTab,
                    onTabClick = ::navigateToTab,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(start = 16.dp, bottom = 16.dp)
                )
            }
            OnboardingScreenRoot(
                onTabRequest = { tab -> navigateToTab(tab.toBottomTab()) }
            )
        }
    }
}

private fun CompanionTab.toBottomTab(): BottomTab = when (this) {
    CompanionTab.TASKS -> BottomTab.TODAY
    CompanionTab.VACANCIES -> BottomTab.VACANCIES
    CompanionTab.STATISTICS -> BottomTab.STATISTICS
    CompanionTab.REWARDS -> BottomTab.REWARDS
}
