plugins {
    id("skylight.library")
    id("skylight.hilt")
}

dependencies {
    api(libs.hilt.android)
    api(libs.textref)
}
