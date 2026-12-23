package com.kiras.core.presentation.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FilterChipRow(
    allLabel: String,
    options: List<FilterChipOption>,
    selectedKeys: Set<String>,
    onAllClick: () -> Unit,
    onOptionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all") {
            FilterChip(
                selected = selectedKeys.isEmpty(),
                onClick = onAllClick,
                label = { Text(text = allLabel) }
            )
        }
        items(items = options, key = { it.key }) { option ->
            FilterChip(
                selected = option.key in selectedKeys,
                onClick = { onOptionClick(option.key) },
                label = { Text(text = option.label) }
            )
        }
    }
}
