plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.jobtracker.kover)
}

dependencies {
    kover(projects.app)

    kover(projects.core.domain)
    kover(projects.core.database)
    kover(projects.core.presentation.designsystem)
    kover(projects.core.presentation.ui)

    kover(projects.vacancy.domain)
    kover(projects.vacancy.data)
    kover(projects.vacancy.presentation)

    kover(projects.statistics.domain)
    kover(projects.statistics.data)
    kover(projects.statistics.presentation)

    kover(projects.rewards.domain)
    kover(projects.rewards.data)
    kover(projects.rewards.presentation)
}
