plugins {
    id("skylight.api")
}

dependencies {
    api(libs.arrow.core)
    api(libs.kotlinx.coroutines.core)

    implementation(project(":core:common"))
}
