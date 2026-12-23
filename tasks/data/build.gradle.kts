plugins {
    alias(libs.plugins.jobtracker.android.library)
    alias(libs.plugins.jobtracker.android.room)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.tasks.domain)
    implementation(projects.core.domain)
    implementation(projects.core.database)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.work.runtime.ktx)
}
