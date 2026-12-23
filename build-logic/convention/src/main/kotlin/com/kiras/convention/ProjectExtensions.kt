package com.kiras.convention

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

fun VersionCatalog.versionInt(alias: String): Int = findVersion(alias).get().requiredVersion.toInt()

fun VersionCatalog.versionString(alias: String): String = findVersion(alias).get().requiredVersion

fun Project.pathToNamespace(): String = "com.kiras." + path.removePrefix(":").replace(':', '.').replace('-', '_')
