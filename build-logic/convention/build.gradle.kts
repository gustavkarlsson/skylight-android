plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.ksp.gradle.plugin)
    compileOnly(libs.compose.compiler.gradle.plugin)
    compileOnly(libs.ktlint.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("library") {
            id = "skylight.library"
            implementationClass = "LibraryConventionPlugin"
        }
        register("api") {
            id = "skylight.api"
            implementationClass = "ApiConventionPlugin"
        }
        register("impl") {
            id = "skylight.impl"
            implementationClass = "ImplConventionPlugin"
        }
        register("fake") {
            id = "skylight.fake"
            implementationClass = "FakeConventionPlugin"
        }
        register("hilt") {
            id = "skylight.hilt"
            implementationClass = "HiltConventionPlugin"
        }
        register("compose") {
            id = "skylight.compose"
            implementationClass = "ComposeConventionPlugin"
        }
        register("app") {
            id = "skylight.app"
            implementationClass = "AppConventionPlugin"
        }
    }
}
