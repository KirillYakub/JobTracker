package com.kiras.vacancy.presentation.vacancy_list.model

import androidx.annotation.StringRes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.vacancy.presentation.R

enum class VacancyTableColumn(
    @StringRes val titleRes: Int,
    val width: Dp,
    val isCentered: Boolean = false,
    val stage: InterviewStage? = null
) {
    COMPANY(R.string.column_company, 150.dp),
    COUNTRY(R.string.column_country, 170.dp),
    POSITION(R.string.column_position, 190.dp),
    SITE(R.string.column_site, 130.dp),
    RECRUITER(R.string.column_recruiter, 96.dp, isCentered = true),
    LINK(R.string.column_link, 64.dp, isCentered = true),
    APPLIED(R.string.column_applied, 120.dp),
    SALARY(R.string.column_salary, 140.dp),
    CV(R.string.column_cv, 64.dp, isCentered = true),
    CV_SENT(R.string.stage_cv_sent, 80.dp, isCentered = true, stage = InterviewStage.CV_SENT),
    FIRST_STAGE(R.string.stage_first, 80.dp, isCentered = true, stage = InterviewStage.FIRST_STAGE),
    SECOND_STAGE(R.string.stage_second, 80.dp, isCentered = true, stage = InterviewStage.SECOND_STAGE),
    FINAL_STAGE(R.string.stage_final, 80.dp, isCentered = true, stage = InterviewStage.FINAL_STAGE),
    OFFER(R.string.stage_offer, 80.dp, isCentered = true, stage = InterviewStage.OFFER),
    REJECTED(R.string.column_rejected, 88.dp, isCentered = true)
}
