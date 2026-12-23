package com.kiras.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

fun Project.configureKotlinAndroid(commonExtension: CommonExtension) {
    val javaVersion = JavaVersion.toVersion(libs.versionString("projectJavaVersion"))
    commonExtension.apply {
        compileSdk = libs.versionInt("projectCompileSdk")
        defaultConfig.minSdk = libs.versionInt("projectMinSdk")
        compileOptions.sourceCompatibility = javaVersion
        compileOptions.targetCompatibility = javaVersion
    }
    configureKotlin()
}

fun Project.configureKotlinJvm() {
    val javaVersion = JavaVersion.toVersion(libs.versionString("projectJavaVersion"))
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }
    configureKotlin()
}

private fun Project.configureKotlin() {
    val jvmTarget = JvmTarget.fromTarget(libs.versionString("projectJavaVersion"))
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(jvmTarget)
    }
}
