plugins {
    id("skylight.impl")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val parsedOpenWeatherMapApiKey: String? by lazy {
    val property = findProperty("openweathermap_api_key") as String?
    if (property == null) {
        logger.warn("No openweathermap_api_key property set")
        null
    } else {
        property
    }
}

tasks.matching { it.name.startsWith("publish") }.configureEach {
    // Captured as a local: the configuration cache cannot serialize references to the script object
    val apiKey = parsedOpenWeatherMapApiKey
    doFirst {
        requireNotNull(apiKey) {
            "No OpenWeatherMap API key set"
        }
    }
}

android {
    buildFeatures.buildConfig = true
    defaultConfig {
        val openWeatherMapApiKey = parsedOpenWeatherMapApiKey ?: "openweathermap_api_key_not_set"
        buildConfigField("String", "OPENWEATHERMAP_API_KEY", "\"$openWeatherMapApiKey\"")
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:time:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:weather:api"))
    implementation(libs.bundles.retrofit)
    implementation(libs.bundles.store)
    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
    implementation(libs.textref)
    implementation(libs.okhttp)
    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
}
