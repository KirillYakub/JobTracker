package com.kiras.tasks.presentation.daily_tasks.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.util.toShortDate
import java.time.LocalDate

@Composable
fun DateSwitcher(
    selectedDate: LocalDate,
    today: LocalDate,
    onTodayClick: () -> Unit,
    onTomorrowClick: () -> Unit,
    onPickDateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isToday = selectedDate == today
    val isTomorrow = selectedDate == today.plusDays(1)
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    )
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = isToday,
            onClick = onTodayClick,
            label = { Text(text = stringResource(R.string.today)) },
            shape = CircleShape,
            colors = chipColors
        )
        FilterChip(
            selected = isTomorrow,
            onClick = onTomorrowClick,
            label = { Text(text = stringResource(R.string.tomorrow)) },
            shape = CircleShape,
            colors = chipColors
        )
        FilterChip(
            selected = !isToday && !isTomorrow,
            onClick = onPickDateClick,
            label = {
                Text(text = if (!isToday && !isTomorrow) selectedDate.toShortDate() else stringResource(R.string.pick_date))
            },
            leadingIcon = { Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null) },
            shape = CircleShape,
            colors = chipColors
        )
    }
}
