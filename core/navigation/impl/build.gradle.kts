plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation:api"))

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
