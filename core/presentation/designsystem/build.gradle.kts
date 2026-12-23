plugins {
    alias(libs.plugins.jobtracker.android.library.compose)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.extended)
}
