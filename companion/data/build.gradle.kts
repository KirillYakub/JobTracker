plugins {
    alias(libs.plugins.jobtracker.android.library)
    alias(libs.plugins.jobtracker.android.room)
}

dependencies {
    implementation(projects.companion.domain)
    implementation(projects.core.domain)
    implementation(projects.core.database)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
}
