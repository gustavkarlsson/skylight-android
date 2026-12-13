plugins {
    id("skylight.api")
}

dependencies {
    api(project(":core:common"))
    api(project(":core:location:api"))
    api(project(":service:chance"))

    api(libs.kotlinx.coroutines.core)

    implementation(libs.arrow.core)

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
