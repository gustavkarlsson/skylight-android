plugins {
    id("skylight.api")
}

dependencies {
    api(project(":core:location:api"))

    api(libs.arrow.core)
}
