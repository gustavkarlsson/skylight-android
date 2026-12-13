plugins {
    id("skylight.api")
}

dependencies {
    api(project(":core:location:api"))
    api(project(":service:chance"))

    api(libs.kotlinx.coroutines.core)

    implementation(project(":core:common"))

    implementation(libs.arrow.core)

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
