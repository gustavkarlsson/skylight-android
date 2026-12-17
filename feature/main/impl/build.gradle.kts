plugins {
    id("skylight.impl")
    id("skylight.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:permissions:api"))
    implementation(project(":core:time:api"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:main:api"))
    implementation(project(":feature:placeselect:api"))
    implementation(project(":service:aurora:api"))
    implementation(project(":service:chance"))
    implementation(project(":service:darkness:api"))
    implementation(project(":service:geomaglocation:api"))
    implementation(project(":service:kpindex:api"))
    implementation(project(":service:places:api"))
    implementation(project(":service:reversegeocoder:api"))
    implementation(project(":service:settings:api"))
    implementation(project(":service:weather:api"))

    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.arrow.core)
    implementation(libs.compose.animation)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.conveyor.core)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime)
    implementation(libs.textref)

    testImplementation(libs.junit)
    testImplementation(libs.assertk) {
        exclude("org.jetbrains.kotlin")
    }
}
