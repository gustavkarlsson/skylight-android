plugins {
    id("skylight.api")
    id("skylight.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

dependencies {
    api(libs.compose.runtime)
    api(libs.kotlinx.coroutines.core)
}
