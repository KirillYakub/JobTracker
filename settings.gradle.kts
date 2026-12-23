pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "JobTracker"
include(":app")

include(":core:domain")
include(":core:database")
include(":core:presentation:designsystem")
include(":core:presentation:ui")

include(":vacancy:domain")
include(":vacancy:data")
include(":vacancy:presentation")

include(":statistics:domain")
include(":statistics:data")
include(":statistics:presentation")

include(":rewards:domain")
include(":rewards:data")
include(":rewards:presentation")

include(":tasks:domain")
include(":tasks:data")
include(":tasks:presentation")

include(":companion:domain")
include(":companion:data")
include(":companion:presentation")

include(":benchmark")
