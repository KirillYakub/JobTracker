plugins {
    alias(libs.plugins.jobtracker.android.feature.ui)
}

dependencies {
    implementation(projects.statistics.domain)
    implementation(projects.core.domain)
    implementation(projects.core.presentation.ui)
    implementation(projects.core.presentation.designsystem)
}
