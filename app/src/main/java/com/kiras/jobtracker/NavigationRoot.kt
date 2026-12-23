package com.kiras.jobtracker

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import com.kiras.rewards.presentation.rewards.RewardsScreenRoot
import com.kiras.rewards.presentation.util.RewardsGraphRoute
import com.kiras.rewards.presentation.util.RewardsRoute
import com.kiras.statistics.presentation.statistics.StatisticsScreenRoot
import com.kiras.statistics.presentation.util.StatisticsGraphRoute
import com.kiras.statistics.presentation.util.StatisticsRoute
import com.kiras.vacancy.presentation.util.VacancyEditRoute
import com.kiras.vacancy.presentation.util.VacancyGraphRoute
import com.kiras.vacancy.presentation.util.VacancyListRoute
import com.kiras.vacancy.presentation.vacancy_edit.VacancyEditScreenRoot
import com.kiras.vacancy.presentation.vacancy_list.VacancyListScreenRoot

@Composable
fun NavigationRoot(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val isBottomBarVisible = destination?.hasRoute<VacancyListRoute>() == true ||
        destination?.hasRoute<StatisticsRoute>() == true ||
        destination?.hasRoute<RewardsRoute>() == true
    val hierarchy = destination?.hierarchy.orEmpty()
    val selectedTab = when {
        hierarchy.any { it.hasRoute<StatisticsGraphRoute>() } -> BottomTab.STATISTICS
        hierarchy.any { it.hasRoute<RewardsGraphRoute>() } -> BottomTab.REWARDS
        else -> BottomTab.VACANCIES
    }

    fun navigateToTab(tab: BottomTab) {
        val route: Any = when (tab) {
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
                        onVacancyClick = { id -> navController.navigate(VacancyEditRoute(vacancyId = id)) }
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
                    StatisticsScreenRoot()
                }
            }
            navigation<RewardsGraphRoute>(startDestination = RewardsRoute) {
                composable<RewardsRoute> {
                    RewardsScreenRoot()
                }
            }
        }
    }
}
