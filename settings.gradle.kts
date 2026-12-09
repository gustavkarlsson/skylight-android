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
        mavenCentral()
        google()
        maven { setUrl("https://s3.amazonaws.com/repo.commonsware.com") }
        maven { setUrl("https://jitpack.io") }
        maven { setUrl("https://oss.sonatype.org/content/repositories/snapshots") }
        maven { setUrl("https://plugins.gradle.org/m2/") }
        maven { setUrl("https://api.mapbox.com/downloads/v2/releases/maven") }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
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
    ":core:navigation:impl",
    ":core:okhttp:impl",
    ":core:permissions:api",
    ":core:permissions:impl",
    ":core:runversion:api",
    ":core:runversion:impl",
    ":core:scopedservice:api",
    ":core:scopedservice:impl",
    ":core:time:api",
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
    ":service:settings:impl",
    ":service:weather:api",
    ":service:weather:impl",

    ":feature:about:api",
    ":feature:about:impl",
    ":feature:background:impl",
    ":feature:googleplayservices:impl",
    ":feature:intro:impl",
    ":feature:main:api",
    ":feature:main:impl",
    ":feature:privacypolicy:api",
    ":feature:privacypolicy:impl",
    ":feature:settings:api",
    ":feature:settings:impl",
)
