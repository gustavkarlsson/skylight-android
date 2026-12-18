plugins {
    id("skylight.fake")
}

dependencies {
    api(project(":core:time:api"))
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.datetime)
}
