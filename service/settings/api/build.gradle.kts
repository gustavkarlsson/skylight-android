plugins {
    id("skylight.api")
}

dependencies {
    api(project(":service:chance"))
    api(project(":service:places:api"))

    api(libs.kotlinx.coroutines.core)
}
