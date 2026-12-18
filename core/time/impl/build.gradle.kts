plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:time:api"))

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime)
}
