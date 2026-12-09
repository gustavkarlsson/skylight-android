plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:time:api"))

    implementation(libs.kotlinx.datetime)
}
