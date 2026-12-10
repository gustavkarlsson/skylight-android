plugins {
    // On the settings classloader, kotlin-dsl (and the Kotlin Gradle plugin it brings) is loaded above the generated
    // version catalog accessors. Otherwise, adding or removing a catalog entry changes the classloader of every task
    // from those plugins, and all of them miss the build cache (gradle/gradle#26020).
    `kotlin-dsl` apply false
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
