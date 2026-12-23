plugins {
    alias(libs.plugins.jobtracker.jvm.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
