plugins {
    id("com.android.library")
    kotlin("android")
    alias(libs.plugins.ksp)
    kotlin("plugin.parcelize")
    alias(libs.plugins.compose.compiler)
}
val googleMapsApiKey: String by lazy {
    val property = findProperty("google_maps_api_key") as String?
    if (property == null) {
        logger.warn("No google_maps_api_key property set")
        "unset_google_maps_api_key"
    } else {
        property
    }
}

android {
    commonConfig()
    composeConfig()
    namespace = "se.gustavkarlsson.skylight.android.feature.placesearch"
    buildTypes {
        debug {
            resValue("string", "google_maps_api_key", googleMapsApiKey)
        }
        release {
            resValue("string", "google_maps_api_key", googleMapsApiKey)
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":lib:ui-compose"))
    implementation(project(":lib:places"))
    implementation(project(":lib:location"))
    implementation(project(":lib:geocoder"))
    implementation(project(":lib:reversegeocoder"))
    implementation(project(":lib:permissions"))

    implementation(libs.conveyor.core)
    implementation(libs.google.maps.compose)

    ksp(libs.kotlin.inject.compiler)
}
