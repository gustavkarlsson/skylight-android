pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        google()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Repositories that only host a few dependencies are limited to them, so that Gradle doesn't look
        // up every other dependency there too.
        exclusiveContent {
            forRepository { maven { setUrl("https://jitpack.io") } }
            filter {
                includeGroup("com.github.gustavkarlsson.conveyor")
                includeGroupByRegex("com\\.github\\.ioki-mobility.*")
            }
        }
        exclusiveContent {
            forRepository { maven { setUrl("https://api.mapbox.com/downloads/v2/releases/maven") } }
            filter { includeGroup("com.mapbox.mapboxsdk") }
        }
        google {
            content {
                includeGroupByRegex("androidx\\..*")
                includeGroupByRegex("com\\.android(\\..*)?")
                includeGroupByRegex("com\\.google\\..*")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    // Workaround for gradle/gradle#26020: puts build-logic and, through its runtime dependencies, every plugin the build
    // uses on the settings classloader, above the generated version catalog accessors. Otherwise adding or removing a
    // catalog entry makes nearly every task miss the build cache. Apply plugins by id without a version. See
    // docs/gradle-plugins.md, including how to remove this once Gradle fixes the issue.
    id("skylight.library") apply false
}

// Set explicitly: it defaults to the directory name, which differs between worktrees and would make
// tasks that use the project group (like lint) miss the build cache.
rootProject.name = "skylight-android"

// Module layout and rules: docs/modularization.md
include(
    ":app",

    ":core:common",
    ":core:location:api",
    ":core:location:impl",
    ":core:navigation:api",
    ":core:navigation:fake",
    ":core:navigation:impl",
    ":core:okhttp:impl",
    ":core:permissions:api",
    ":core:permissions:impl",
    ":core:runversion:api",
    ":core:runversion:impl",
    ":core:time:api",
    ":core:time:fake",
    ":core:time:impl",
    ":core:ui",
    ":core:ui-compose",

    ":service:aurora:api",
    ":service:aurora:impl",
    ":service:chance",
    ":service:darkness:api",
    ":service:darkness:impl",
    ":service:geocoder:api",
    ":service:geocoder:impl",
    ":service:geomaglocation:api",
    ":service:geomaglocation:impl",
    ":service:kpindex:api",
    ":service:kpindex:impl",
    ":service:places:api",
    ":service:places:impl",
    ":service:reversegeocoder:api",
    ":service:reversegeocoder:impl",
    ":service:settings:api",
    ":service:settings:fake",
    ":service:settings:impl",
    ":service:weather:api",
    ":service:weather:impl",

    ":feature:about:api",
    ":feature:about:impl",
    ":feature:background:impl",
    ":feature:debugmenu:impl",
    ":feature:googleplayservices:impl",
    ":feature:intro:impl",
    ":feature:main:api",
    ":feature:main:impl",
    ":feature:placesearch:api",
    ":feature:placesearch:impl",
    ":feature:placeselect:api",
    ":feature:placeselect:impl",
    ":feature:privacypolicy:api",
    ":feature:privacypolicy:impl",
    ":feature:settings:api",
    ":feature:settings:impl",
)
