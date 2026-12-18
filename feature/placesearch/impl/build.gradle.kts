plugins {
    id("skylight.impl")
    id("skylight.compose")
}

val parsedGoogleMapsApiKey: String? by lazy {
    val property = findProperty("google_maps_api_key") as String?
    if (property == null) {
        logger.warn("No google_maps_api_key property set")
        null
    } else {
        property
    }
}

tasks.matching { it.name.startsWith("publish") }.configureEach {
    // Captured as a local: the configuration cache cannot serialize references to the script object
    val apiKey = parsedGoogleMapsApiKey
    doFirst {
        requireNotNull(apiKey) {
            "No Google Maps API key set"
        }
    }
}

android {
    buildFeatures.resValues = true
    defaultConfig {
        val googleMapsApiKey = parsedGoogleMapsApiKey ?: "google_maps_api_key_not_set"
        resValue("string", "google_maps_api_key", googleMapsApiKey)
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:permissions:api"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:placesearch:api"))
    implementation(project(":feature:placeselect:api"))
    implementation(project(":service:geocoder:api"))
    implementation(project(":service:places:api"))
    implementation(project(":service:reversegeocoder:api"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.arrow.core)
    implementation(libs.compose.animation)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
    implementation(libs.compose.runtime.saveable)
    implementation(libs.compose.ui)
    implementation(libs.google.maps.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.play.services.maps)

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
