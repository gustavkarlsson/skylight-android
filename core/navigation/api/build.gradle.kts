plugins {
    id("skylight.api")
    id("skylight.compose")
    alias(libs.plugins.kotlin.parcelize)
}

dependencies {
    api(libs.compose.runtime)
    api(libs.kotlinx.coroutines.core)
}
