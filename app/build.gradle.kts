plugins {
    alias(libs.plugins.jobtracker.android.application.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.kiras.jobtracker"

    defaultConfig {
        applicationId = "com.kiras.jobtracker"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
        }
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.database)
    implementation(projects.core.presentation.designsystem)
    implementation(projects.core.presentation.ui)

    implementation(projects.vacancy.domain)
    implementation(projects.vacancy.data)
    implementation(projects.vacancy.presentation)

    implementation(projects.statistics.domain)
    implementation(projects.statistics.data)
    implementation(projects.statistics.presentation)

    implementation(projects.rewards.domain)
    implementation(projects.rewards.data)
    implementation(projects.rewards.presentation)

    implementation(projects.tasks.domain)
    implementation(projects.tasks.data)
    implementation(projects.tasks.presentation)

    implementation(projects.companion.domain)
    implementation(projects.companion.data)
    implementation(projects.companion.presentation)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
