plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:permissions:api"))

    implementation(libs.androidx.annotation)
    implementation(libs.androidx.core.ktx)
    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.play.services.location)
}
