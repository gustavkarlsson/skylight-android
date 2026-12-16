plugins {
    id("skylight.impl")
    id("skylight.compose")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:placesearch:api"))
    implementation(project(":feature:placeselect:api"))
    implementation(project(":feature:settings:api"))
    implementation(project(":service:aurora:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:places:api"))
    implementation(project(":service:reversegeocoder:api"))
    implementation(project(":service:settings:api"))

    implementation(libs.androidx.annotation)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.arrow.core)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.compose.animation)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
    implementation(libs.compose.runtime.saveable)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.reorderable)
    implementation(libs.textref)

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
