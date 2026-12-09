plugins {
    id("skylight.api")
    id("skylight.compose")
    alias(libs.plugins.kotlin.parcelize)
}

dependencies {
    api(libs.androidx.appcompat)
    api(libs.compose.runtime)
    api(libs.kotlinx.coroutines.core)

    implementation(project(":core:common"))
    implementation(project(":core:scopedservice:api"))

    implementation(libs.arrow.core)
}
