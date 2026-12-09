plugins {
    // Declared here so that all modules share one classloader for them; applied by the modules or by build-logic.
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.sqldelight) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.protobuf) apply false
    alias(libs.plugins.googleservices) apply false
    alias(libs.plugins.crashlytics) apply false
    alias(libs.plugins.playpublisher) apply false
    alias(libs.plugins.ktlint)
    alias(libs.plugins.dependency.analysis)
}

dependencyAnalysis {
    abi {
        exclusions {
            // Only :app consumes impl modules, so their declarations (internal in Kotlin, public in bytecode)
            // are no one's ABI. Hilt's generated aggregation classes are not either.
            excludeClasses(
                ".*\\.impl\\..*",
                "hilt_aggregated_deps\\..*",
                "dagger\\.hilt\\.internal\\..*",
            )
        }
    }
    structure {
        // Families of artifacts that are used through one entry point. Declaring the primary one is enough.
        bundle("hilt") {
            primary("com.google.dagger:hilt-android")
            includeGroup("com.google.dagger")
            include("javax\\.inject:javax\\.inject")
        }
        bundle("coroutines") {
            primary("org.jetbrains.kotlinx:kotlinx-coroutines-core")
            include("org\\.jetbrains\\.kotlinx:kotlinx-coroutines-.*")
        }
        bundle("androidx-core") {
            primary("androidx.core:core-ktx")
            include("androidx\\.core:core.*")
        }
        bundle("lifecycle") {
            primary("androidx.lifecycle:lifecycle-runtime-ktx")
            includeGroup("androidx.lifecycle")
        }
        bundle("activity") {
            primary("androidx.activity:activity-compose")
            includeGroup("androidx.activity")
        }
        bundle("compose-ui") {
            primary("androidx.compose.ui:ui")
            includeGroup("androidx.compose.ui")
        }
        bundle("compose-foundation") {
            primary("androidx.compose.foundation:foundation")
            includeGroup("androidx.compose.foundation")
        }
        bundle("compose-runtime") {
            primary("androidx.compose.runtime:runtime")
            includeGroup("androidx.compose.runtime")
        }
        bundle("compose-animation") {
            primary("androidx.compose.animation:animation")
            includeGroup("androidx.compose.animation")
        }
        bundle("datastore") {
            includeGroup("androidx.datastore")
        }
        bundle("sqldelight") {
            primary("app.cash.sqldelight:android-driver")
            includeGroup("app.cash.sqldelight")
            include("androidx\\.sqlite:.*")
        }
        bundle("serialization") {
            primary("org.jetbrains.kotlinx:kotlinx-serialization-json")
            include("org\\.jetbrains\\.kotlinx:kotlinx-serialization-.*")
        }
        bundle("assent") {
            primary("com.afollestad.assent:coroutines")
            includeGroup("com.afollestad.assent")
        }
        bundle("work") {
            primary("androidx.work:work-runtime-ktx")
            includeGroup("androidx.work")
        }
        bundle("mapbox") {
            primary("com.mapbox.mapboxsdk:mapbox-sdk-services")
            includeGroup("com.mapbox.mapboxsdk")
        }
        bundle("textref") {
            // JitPack serves the same library under two coordinates
            include("com\\.github\\.ioki-mobility.*")
        }
    }
    issues {
        all {
            onAny {
                severity("fail")
            }
            onUnusedDependencies {
                // Added to the store bundle together with Store5 (b4c6e7dc). Remove once verified unnecessary at runtime.
                exclude(libs.atomicfu)
            }
            onModuleStructure {
                // Some api modules could be plain JVM modules; not supported by build-logic yet
                severity("ignore")
            }
            onUsedTransitiveDependencies {
                // Added by the parcelize compiler plugin
                exclude("org.jetbrains.kotlin:kotlin-parcelize-runtime")
                // Provides Dispatchers.Main through a ServiceLoader; :app gets it through coroutines-core
                exclude("org.jetbrains.kotlinx:kotlinx-coroutines-android")
                // Dagger's lint checks, packaged as a runtime AAR
                exclude("com.google.dagger:dagger-lint-aar")
            }
        }
    }
}

// `./gradlew check` also verifies that every module declares exactly the dependencies it uses.
tasks.register("check") {
    group = "verification"
    dependsOn("buildHealth")
}

ktlint {
    android.set(true)
    version.set("0.50.0")
    enableExperimentalRules.set(true)
}
