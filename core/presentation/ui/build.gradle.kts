plugins {
    alias(libs.plugins.jobtracker.android.library.compose)
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.presentation.designsystem)

    implementation(libs.androidx.lifecycle.runtime.compose)
}
