plugins {
    id("skylight.impl")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:time:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:kpindex:api"))
    implementation(libs.bundles.retrofit)
    implementation(libs.bundles.store)
    testImplementation(libs.junit)
    testImplementation(libs.atrium)
    implementation(libs.textref)
    implementation(libs.okhttp)
    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
}
