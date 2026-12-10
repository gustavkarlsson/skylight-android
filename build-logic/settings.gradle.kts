plugins {
    // Workaround for gradle/gradle#26020: on the settings classloader, kotlin-dsl (and the Kotlin Gradle plugin it
    // brings) is loaded above the generated version catalog accessors, so adding or removing a catalog entry doesn't make
    // this build's tasks miss the build cache. See docs/gradle-plugins.md.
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
