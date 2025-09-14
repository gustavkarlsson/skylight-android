plugins {
    id("com.android.library")
    kotlin("android")
    alias(libs.plugins.ksp)
    kotlin("plugin.parcelize")
    alias(libs.plugins.compose.compiler)
}

android {
    commonConfig()
    composeConfig()
    namespace = "se.gustavkarlsson.skylight.android.feature.placeselect"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":lib:ui-compose"))
    implementation(project(":lib:places"))
    implementation(project(":lib:location"))
    implementation(project(":lib:reversegeocoder"))
    implementation(project(":lib:settings"))

    implementation(libs.conveyor.core)

    ksp(libs.kotlin.inject.compiler)
}
