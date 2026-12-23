package com.kiras.companion.presentation.onboarding.model

import androidx.annotation.StringRes
import com.kiras.companion.presentation.R
import com.kiras.companion.presentation.util.CompanionTab
import com.kiras.core.presentation.designsystem.components.tour.TourTarget

enum class TourStep(
    val tab: CompanionTab,
    val target: TourTarget?,
    @StringRes val textRes: Int,
    val asksForNotifications: Boolean = false
) {
    ADD_TASK(CompanionTab.TASKS, TourTarget.ADD_TASK, R.string.tour_add_task),
    TASK_PROGRESS(CompanionTab.TASKS, TourTarget.TASK_DAY_CARD, R.string.tour_task_progress),
    TASK_RESULTS(CompanionTab.TASKS, TourTarget.RESULTS_TAB, R.string.tour_task_results),
    REMINDER(CompanionTab.TASKS, null, R.string.tour_reminder, asksForNotifications = true),
    JOB_SEARCH(CompanionTab.TASKS, TourTarget.JOB_SEARCH_TAB, R.string.tour_job_search),
    ADD_VACANCY(CompanionTab.VACANCIES, TourTarget.ADD_VACANCY, R.string.tour_add_vacancy),
    VACANCY_STAGE(CompanionTab.VACANCIES, TourTarget.VACANCY_STAGE, R.string.tour_vacancy_stage),
    VACANCY_MENU(CompanionTab.VACANCIES, TourTarget.VACANCY_MENU, R.string.tour_vacancy_menu),
    STATISTICS(CompanionTab.STATISTICS, TourTarget.STATISTICS_TAB, R.string.tour_statistics),
    REWARDS(CompanionTab.REWARDS, TourTarget.REWARDS_TAB, R.string.tour_rewards),
    BACK_TO_TASKS(CompanionTab.REWARDS, TourTarget.TASKS_TAB, R.string.tour_back_to_tasks)
}
