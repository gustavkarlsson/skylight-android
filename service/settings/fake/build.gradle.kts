plugins {
    id("skylight.fake")
}

dependencies {
    api(project(":service:chance"))
    api(project(":service:places:api"))
    api(project(":service:settings:api"))
    api(libs.kotlinx.coroutines.core)
}
