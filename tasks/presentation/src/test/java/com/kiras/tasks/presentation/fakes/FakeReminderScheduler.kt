package com.kiras.tasks.presentation.fakes

import com.kiras.tasks.domain.reminder.ReminderScheduler

class FakeReminderScheduler : ReminderScheduler {

    var scheduleCount = 0
        private set

    override fun scheduleReminders() {
        scheduleCount++
    }
}
