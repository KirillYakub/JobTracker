package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.components.tour.TourTarget
import com.kiras.core.presentation.designsystem.components.tour.tourTarget
import com.kiras.vacancy.presentation.vacancy_list.VacancyListAction
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyRowUi

@Composable
fun VacancyCardList(
    vacancies: List<VacancyRowUi>,
    onAction: (VacancyListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.testTag("vacancy_table"),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(items = vacancies, key = { _, vacancy -> vacancy.id }) { index, vacancy ->
            VacancyCard(
                vacancy = vacancy,
                onAction = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                stageBarModifier = if (index == 0) Modifier.tourTarget(TourTarget.VACANCY_STAGE) else Modifier
            )
        }
    }
}
