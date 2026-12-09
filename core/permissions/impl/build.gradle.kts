plugins {
    id("skylight.impl")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:permissions:api"))

    implementation(libs.androidx.annotation)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment)
    implementation(libs.arrow.core)
    implementation(libs.assent.coroutines)
    implementation(libs.kotlinx.coroutines.core)
}
