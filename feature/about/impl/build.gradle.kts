plugins {
    id("skylight.impl")
    id("skylight.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

android {
    buildFeatures.buildConfig = true

    flavorDimensions += "environment"

    productFlavors {
        create("production") {
            dimension = "environment"
            buildConfigField("boolean", "DEVELOP", "false")
        }

        create("develop") {
            dimension = "environment"
            buildConfigField("boolean", "DEVELOP", "true")
        }
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:ui"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:about:api"))

    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.textref)
}
