package com.kiras.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.Direction
import com.kiras.benchmark.util.startAppWithVacancies
import com.kiras.benchmark.util.swipeVacancyTable
import com.kiras.benchmark.util.vacancyTableBounds
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class VacancyListJankBenchmark(private val compilationMode: CompilationMode) {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun scrollVacancyListVertically() = benchmarkRule.measureRepeated(
        packageName = PACKAGE_NAME,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = compilationMode,
        iterations = ITERATIONS,
        setupBlock = { startAppWithVacancies(VACANCY_COUNT) }
    ) {
        val bounds = vacancyTableBounds()
        repeat(GESTURE_COUNT) { swipeVacancyTable(bounds, Direction.DOWN, FLING_STEPS) }
        repeat(GESTURE_COUNT) { swipeVacancyTable(bounds, Direction.UP, FLING_STEPS) }
    }

    @Test
    fun scrollVacancyTableHorizontally() = benchmarkRule.measureRepeated(
        packageName = PACKAGE_NAME,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = compilationMode,
        iterations = ITERATIONS,
        setupBlock = { startAppWithVacancies(VACANCY_COUNT) }
    ) {
        val bounds = vacancyTableBounds()
        repeat(GESTURE_COUNT) { swipeVacancyTable(bounds, Direction.LEFT, DRAG_STEPS) }
        repeat(GESTURE_COUNT) { swipeVacancyTable(bounds, Direction.RIGHT, DRAG_STEPS) }
    }

    companion object {
        private const val PACKAGE_NAME = "com.kiras.jobtracker"
        private const val ITERATIONS = 5
        private const val VACANCY_COUNT = 200
        private const val GESTURE_COUNT = 3
        private const val FLING_STEPS = 5
        private const val DRAG_STEPS = 40

        @JvmStatic
        @Parameterized.Parameters(name = "compilation={0}")
        fun compilationModes(): List<CompilationMode> = listOf(CompilationMode.None(), CompilationMode.Full())
    }
}
