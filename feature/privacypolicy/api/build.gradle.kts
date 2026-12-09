plugins {
    id("skylight.api")
    alias(libs.plugins.kotlin.parcelize)
}

dependencies {
    api(project(":core:navigation:api"))
}
