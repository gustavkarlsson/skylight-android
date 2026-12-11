plugins {
    id("skylight.library")
    id("skylight.hilt")
}

android {
    buildFeatures.resValues = true
    defaultConfig {
        resValue("string", "app_name", APP_NAME)
    }
}

dependencies {
    api(libs.arrow.core)
    api(libs.hilt.android)
    api(libs.kotlinx.coroutines.core)
    api(platform(libs.compose.bom))
    api(platform(libs.firebase.bom))

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
    testImplementation(libs.kotlinx.coroutines.test)
}
