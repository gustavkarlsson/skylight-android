plugins {
    id("skylight.impl")
    id("skylight.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:about:api"))
    implementation(project(":feature:privacypolicy:api"))
    implementation(project(":feature:settings:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:settings:api"))

    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.textref)

    testImplementation(project(":core:navigation:fake"))
    testImplementation(project(":service:settings:fake"))
    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
    testImplementation(libs.kotlinx.coroutines.test)
}
