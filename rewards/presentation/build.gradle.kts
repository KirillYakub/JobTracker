plugins {
    alias(libs.plugins.jobtracker.android.feature.ui)
}

dependencies {
    implementation(projects.rewards.domain)
    implementation(projects.core.domain)
    implementation(projects.core.presentation.ui)
    implementation(projects.core.presentation.designsystem)
}
