package com.kiras.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import com.kiras.benchmark.util.clickTab
import com.kiras.benchmark.util.startAppWithVacancies
import com.kiras.benchmark.util.vacancyTableBounds
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class NavigationJankBenchmark(private val compilationMode: CompilationMode) {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun switchBottomTabs() = benchmarkRule.measureRepeated(
        packageName = PACKAGE_NAME,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = compilationMode,
        iterations = ITERATIONS,
        setupBlock = { startAppWithVacancies(VACANCY_COUNT) }
    ) {
        clickTab("Statistics")
        clickTab("Rewards")
        clickTab("Vacancies")
        vacancyTableBounds()
    }

    companion object {
        private const val PACKAGE_NAME = "com.kiras.jobtracker"
        private const val ITERATIONS = 5
        private const val VACANCY_COUNT = 200

        @JvmStatic
        @Parameterized.Parameters(name = "compilation={0}")
        fun compilationModes(): List<CompilationMode> = listOf(CompilationMode.None(), CompilationMode.Full())
    }
}
