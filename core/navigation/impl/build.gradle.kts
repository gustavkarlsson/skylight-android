plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation:api"))

    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
}
