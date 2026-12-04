plugins {
    id("com.android.library")
}

android {
    commonConfig()
    namespace = "se.gustavkarlsson.skylight.android.lib.ui"
}

dependencies {
    implementation(project(":core"))
    api(project(":lib:navigation"))
    api(project(":lib:scopedservice"))
}
