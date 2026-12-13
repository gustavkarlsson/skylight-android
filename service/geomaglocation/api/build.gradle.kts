plugins {
    id("skylight.api")
}

dependencies {
    api(project(":core:location:api"))
    api(project(":service:chance"))

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
