plugins {
    id("skylight.api")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

dependencies {
    api(project(":core:navigation:api"))
}
