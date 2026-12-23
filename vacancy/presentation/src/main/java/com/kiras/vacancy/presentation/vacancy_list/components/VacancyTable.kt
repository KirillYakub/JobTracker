package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.kiras.vacancy.presentation.vacancy_list.VacancyListAction
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyRowUi

@Composable
fun VacancyTable(
    vacancies: List<VacancyRowUi>,
    onAction: (VacancyListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalScrollState = rememberScrollState()
    LazyColumn(
        modifier = modifier.testTag("vacancy_table"),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        stickyHeader(key = "header") {
            VacancyTableHeader(horizontalScrollState = horizontalScrollState)
            HorizontalDivider()
        }
        items(items = vacancies, key = { it.id }) { vacancy ->
            VacancyTableRow(
                vacancy = vacancy,
                horizontalScrollState = horizontalScrollState,
                onAction = onAction
            )
            HorizontalDivider()
        }
    }
}
