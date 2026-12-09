plugins {
    id("skylight.api")
}

dependencies {
    api(project(":core:location:api"))

    api(libs.kotlinx.coroutines.core)

    implementation(libs.arrow.core)
}
