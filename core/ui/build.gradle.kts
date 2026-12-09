plugins {
    id("skylight.library")
}

dependencies {
    api(project(":core:scopedservice:api"))

    api(libs.kotlinx.coroutines.core)

    implementation(libs.androidx.annotation)
}
