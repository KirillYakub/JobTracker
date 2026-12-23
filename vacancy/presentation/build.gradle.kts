plugins {
    alias(libs.plugins.jobtracker.android.feature.ui)
}

dependencies {
    implementation(projects.vacancy.domain)
    implementation(projects.core.domain)
    implementation(projects.core.presentation.ui)
    implementation(projects.core.presentation.designsystem)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
}
