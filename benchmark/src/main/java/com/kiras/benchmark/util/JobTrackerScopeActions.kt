package com.kiras.benchmark.util

import android.graphics.Rect
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

fun MacrobenchmarkScope.seedVacancies(count: Int) {
    device.executeShellCommand(
        "am broadcast -f 32 -n $packageName/com.kiras.jobtracker.benchmark.SeedVacanciesReceiver --ei count $count"
    )
}

fun MacrobenchmarkScope.startAppWithVacancies(count: Int) {
    seedVacancies(count)
    pressHome()
    startActivityAndWait()
    clickTab("Job search")
    vacancyTableBounds()
}

fun MacrobenchmarkScope.vacancyTableBounds(): Rect {
    val selector = By.res("vacancy_table")
    check(device.wait(Until.hasObject(selector), 5_000)) { "Vacancy table did not appear" }
    return device.findObject(selector).visibleBounds
}

fun MacrobenchmarkScope.swipeVacancyTable(bounds: Rect, direction: Direction, steps: Int) {
    val insetX = bounds.width() / 5
    val insetY = bounds.height() / 5
    val left = bounds.left + insetX
    val right = bounds.right - insetX
    val top = bounds.top + insetY
    val bottom = bounds.bottom - insetY
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    when (direction) {
        Direction.DOWN -> device.swipe(centerX, bottom, centerX, top, steps)
        Direction.UP -> device.swipe(centerX, top, centerX, bottom, steps)
        Direction.LEFT -> device.swipe(right, centerY, left, centerY, steps)
        Direction.RIGHT -> device.swipe(left, centerY, right, centerY, steps)
    }
    device.waitForIdle()
}

fun MacrobenchmarkScope.clickTab(label: String) {
    val selector = By.desc(label)
    check(device.wait(Until.hasObject(selector), 5_000)) { "Tab $label not found" }
    device.findObject(selector).click()
    device.waitForIdle()
}
