plugins {
    alias(libs.plugins.jobtracker.android.library)
    alias(libs.plugins.jobtracker.android.room)
}

dependencies {
    implementation(projects.core.domain)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
}
