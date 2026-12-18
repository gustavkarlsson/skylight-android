plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:time:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:darkness:api"))
    implementation(libs.solarpositioning)
    testImplementation(project(":core:time:fake"))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
    implementation(libs.textref)
    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime)
}
