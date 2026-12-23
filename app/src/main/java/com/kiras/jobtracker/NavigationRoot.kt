package com.kiras.jobtracker

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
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
    val isBottomBarVisible = destination?.hasRoute<VacancyListRoute>() == true ||
        destination?.hasRoute<DailyTasksRoute>() == true ||
        destination?.hasRoute<StatisticsRoute>() == true ||
        destination?.hasRoute<RewardsRoute>() == true
    val hierarchy = destination?.hierarchy.orEmpty()
    val selectedTab = when {
        hierarchy.any { it.hasRoute<TasksGraphRoute>() } -> BottomTab.TASKS
        hierarchy.any { it.hasRoute<StatisticsGraphRoute>() } -> BottomTab.STATISTICS
        hierarchy.any { it.hasRoute<RewardsGraphRoute>() } -> BottomTab.REWARDS
        else -> BottomTab.VACANCIES
    }

    fun navigateToTab(tab: BottomTab) {
        val route: Any = when (tab) {
            BottomTab.VACANCIES -> VacancyGraphRoute
            BottomTab.TASKS -> TasksGraphRoute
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
            Scaffold(
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    if (isBottomBarVisible) {
                        BottomNavigationBar(
                            selectedTab = selectedTab,
                            onTabClick = ::navigateToTab
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = VacancyGraphRoute,
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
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
                    navigation<TasksGraphRoute>(startDestination = DailyTasksRoute()) {
                        composable<DailyTasksRoute>(
                            deepLinks = listOf(navDeepLink<DailyTasksRoute>(basePath = "jobtracker://tasks/plan"))
                        ) {
                            DailyTasksScreenRoot(
                                onOpenTimer = { taskId -> navController.navigate(TaskTimerRoute(taskId)) },
                                onOpenResults = { navController.navigate(TaskSummaryRoute()) },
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
                            TaskSummaryScreenRoot(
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
            }
            OnboardingScreenRoot(
                onTabRequest = { tab -> navigateToTab(tab.toBottomTab()) }
            )
        }
    }
}

private fun CompanionTab.toBottomTab(): BottomTab = when (this) {
    CompanionTab.VACANCIES -> BottomTab.VACANCIES
    CompanionTab.TASKS -> BottomTab.TASKS
    CompanionTab.STATISTICS -> BottomTab.STATISTICS
    CompanionTab.REWARDS -> BottomTab.REWARDS
}
