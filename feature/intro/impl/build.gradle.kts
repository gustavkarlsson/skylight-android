plugins {
    id("skylight.impl")
    id("skylight.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:runversion:api"))
    implementation(project(":core:ui"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:privacypolicy:api"))

    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.kotlinx.coroutines.core)
}
