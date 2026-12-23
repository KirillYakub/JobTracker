package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp

@Composable
fun TableTextCell(
    text: String,
    width: Dp,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium
) {
    TableCell(width = width, modifier = modifier) {
        Text(
            text = text,
            style = style,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
