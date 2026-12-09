plugins {
    id("skylight.impl")
}

val parsedMapboxApiKey: String? by lazy {
    val property = findProperty("mapbox_api_key") as String?
    if (property == null) {
        logger.warn("No mapbox_api_key property set")
        null
    } else {
        property
    }
}

tasks.matching { it.name.startsWith("publish") }.configureEach {
    // Captured as a local: the configuration cache cannot serialize references to the script object
    val apiKey = parsedMapboxApiKey
    doFirst {
        requireNotNull(apiKey) {
            "No Mapbox API key set"
        }
    }
}

android {
    buildFeatures.buildConfig = true
    defaultConfig {
        val mapboxApiKey = parsedMapboxApiKey ?: "mapbox_api_key_not_set"
        buildConfigField("String", "MAPBOX_API_KEY", "\"$mapboxApiKey\"")
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":service:geocoder:api"))

    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.mapbox.services)
    implementation(libs.okhttp)
    implementation(libs.retrofit)
}
