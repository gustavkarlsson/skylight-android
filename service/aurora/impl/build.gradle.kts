plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":service:aurora:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:darkness:api"))
    implementation(project(":service:geomaglocation:api"))
    implementation(project(":service:kpindex:api"))
    implementation(project(":service:weather:api"))

    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.textref)

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
    testImplementation(libs.kotlinx.coroutines.test)
}
