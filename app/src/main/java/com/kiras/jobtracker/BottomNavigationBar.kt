package com.kiras.jobtracker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun BottomNavigationBar(
    selectedTab: BottomTab,
    onTabClick: (BottomTab) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == BottomTab.VACANCIES,
            onClick = { onTabClick(BottomTab.VACANCIES) },
            icon = { Icon(imageVector = Icons.Default.TableChart, contentDescription = null) },
            label = { Text(text = stringResource(R.string.nav_vacancies)) }
        )
        NavigationBarItem(
            selected = selectedTab == BottomTab.STATISTICS,
            onClick = { onTabClick(BottomTab.STATISTICS) },
            icon = { Icon(imageVector = Icons.Default.PieChart, contentDescription = null) },
            label = { Text(text = stringResource(R.string.nav_statistics)) }
        )
        NavigationBarItem(
            selected = selectedTab == BottomTab.REWARDS,
            onClick = { onTabClick(BottomTab.REWARDS) },
            icon = { Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null) },
            label = { Text(text = stringResource(R.string.nav_rewards)) }
        )
    }
}
