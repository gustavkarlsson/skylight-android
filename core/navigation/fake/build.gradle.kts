plugins {
    id("skylight.fake")
}

dependencies {
    api(project(":core:navigation:api"))
    api(libs.kotlinx.coroutines.core)
}
