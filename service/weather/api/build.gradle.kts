plugins {
    id("skylight.api")
}

dependencies {
    api(project(":core:location:api"))
    api(project(":service:chance"))

    api(libs.arrow.core)
    api(libs.kotlinx.coroutines.core)

    implementation(project(":core:common"))

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
