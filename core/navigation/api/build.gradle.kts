plugins {
    id("skylight.api")
    id("skylight.compose")
}

dependencies {
    api(libs.compose.runtime)
    api(libs.kotlinx.coroutines.core)
}
