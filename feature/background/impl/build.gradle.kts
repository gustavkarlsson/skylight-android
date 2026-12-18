plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:time:api"))
    implementation(project(":service:aurora:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:places:api"))
    implementation(project(":service:settings:api"))
    implementation(libs.androidx.workmanager.runtime.ktx)
    implementation(libs.androidx.datastore.preferences)
    testImplementation(project(":core:time:fake"))
    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
    implementation(libs.androidx.core.ktx)
    implementation(libs.textref)
    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime)
}
