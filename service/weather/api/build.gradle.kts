plugins {
    id("skylight.api")
}

dependencies {
    api(project(":core:location:api"))

    api(libs.arrow.core)
    api(libs.kotlinx.coroutines.core)

    implementation(project(":core:common"))
}
