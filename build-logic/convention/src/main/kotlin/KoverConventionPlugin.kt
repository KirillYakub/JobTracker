import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class KoverConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlinx.kover")
            val sourceVariant = when {
                pluginManager.hasPlugin("com.android.base") -> ANDROID_SOURCE_VARIANT
                pluginManager.hasPlugin("org.jetbrains.kotlin.jvm") -> JVM_SOURCE_VARIANT
                else -> null
            }
            extensions.configure<KoverProjectExtension> {
                currentProject {
                    createVariant(COVERAGE_VARIANT) {
                        if (sourceVariant != null) add(sourceVariant)
                    }
                }
                reports {
                    filters {
                        excludes {
                            annotatedBy(
                                "androidx.compose.runtime.Composable",
                                "androidx.compose.ui.tooling.preview.Preview",
                            )
                            packages("*.di")
                            classes(
                                "*ComposableSingletons*",
                                "*_Impl",
                                "*_Impl\$*",
                                "*\$\$serializer",
                                "*.BuildConfig",
                                "*.R",
                                "*.R\$*",
                                "*Route",
                                "*Route\$*",
                                "*.JobTrackerDatabase*",
                                "*.JobTrackerApp",
                                "*.MainActivity",
                                "*.designsystem.ColorKt",
                                "*.designsystem.ChartColorsKt",
                                "*.designsystem.TypographyKt",
                            )
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val COVERAGE_VARIANT = "coverage"
        const val ANDROID_SOURCE_VARIANT = "debug"
        const val JVM_SOURCE_VARIANT = "jvm"
    }
}
