package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyTableColumn

@Composable
fun VacancyTableHeader(
    horizontalScrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell(VacancyTableColumn.COMPANY)
        VerticalDivider()
        Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
            VacancyTableColumn.entries
                .filter { it != VacancyTableColumn.COMPANY }
                .forEach { column -> HeaderCell(column) }
        }
    }
}

@Composable
private fun HeaderCell(column: VacancyTableColumn) {
    val isCentered = column.isCentered
    TableCell(
        width = column.width,
        contentAlignment = if (isCentered) Alignment.Center else Alignment.CenterStart
    ) {
        Text(
            text = stringResource(column.titleRes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
            maxLines = 2
        )
    }
}
