plugins {
    id("org.gradle.kotlin.kotlin-dsl")
}

kotlin {
    jvmToolchain {
        // Synchronize with github workflows and gradle-daemon-jvm.properties
        languageVersion.set(JavaLanguageVersion.of(25))
        vendor.set(JvmVendorSpec.ADOPTIUM) // Adoptium == Temurin
    }
}

// Every plugin the build uses is a runtime dependency, so that the main build's settings script puts them all on the
// settings classloader by requesting one of the plugins below (workaround for gradle/gradle#26020). A new plugin must be
// added to the list below too. See docs/gradle-plugins.md.
dependencies {
    implementation(libs.android.gradle.plugin)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.ksp.gradle.plugin)
    implementation(libs.compose.compiler.gradle.plugin)
    implementation(libs.ktlint.gradle.plugin)
    listOf(
        libs.plugins.android.application,
        libs.plugins.android.library,
        libs.plugins.kotlin.parcelize,
        libs.plugins.kotlin.serialization,
        libs.plugins.compose.compiler,
        libs.plugins.ksp,
        libs.plugins.hilt,
        libs.plugins.sqldelight,
        libs.plugins.protobuf,
        libs.plugins.googleservices,
        libs.plugins.crashlytics,
        libs.plugins.playpublisher,
        libs.plugins.ktlint,
        libs.plugins.dependency.analysis,
    ).forEach { plugin ->
        runtimeOnly(plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" })
    }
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
