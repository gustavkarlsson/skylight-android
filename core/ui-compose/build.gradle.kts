plugins {
    id("skylight.library")
    id("skylight.compose")
}

dependencies {
    api(libs.androidx.lifecycle.runtime.compose)
    api(libs.androidx.lifecycle.runtime.ktx)
    api(libs.compose.foundation)
    api(libs.compose.material3)
    api(libs.compose.material.icons.core)
    api(libs.compose.material.icons.extended)
    api(libs.compose.runtime)
    api(libs.compose.ui)
    api(libs.compose.ui.tooling.preview)
    api(libs.kotlinx.coroutines.core)
    api(libs.textref)

    implementation(libs.compose.animation)
    implementation(libs.markwon.core)

    debugApi(libs.compose.ui.tooling)
}
