import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Shared setup of every Android library module, whatever its [ModuleType]. */
private fun Project.configureAndroidLibrary(expectedType: ModuleType) {
    val actualType = Module(path).type
    check(actualType == expectedType) {
        "$path applies the convention plugin for $expectedType modules, but its path makes it a $actualType module. " +
            "See docs/modularization.md."
    }
    pluginManager.apply("com.android.library")
    extensions.configure<LibraryExtension> {
        commonConfig()
        namespace = derivedNamespace()
    }
    disableDeviceTestsWithoutSources()
    configureKotlin(explicitApi = true)
    registerModuleDependencyCheck()
    pluginManager.apply("com.autonomousapps.dependency-analysis")
}

/** A single module whose whole content is public API: toolkits, base classes, shared models. */
class LibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureAndroidLibrary(ModuleType.Library)
}

/** The public interfaces and models of a component. No DI, no implementation. */
class ApiConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureAndroidLibrary(ModuleType.Api)
}

/** The implementation of a component and its Hilt bindings. Only `:app` may depend on it. */
class ImplConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.configureAndroidLibrary(ModuleType.Impl)
        target.pluginManager.apply(HiltConventionPlugin::class.java)
    }
}

/** Test doubles of a component's API. Only test source sets may depend on it. */
class FakeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureAndroidLibrary(ModuleType.Fake)
}

/** Adds Hilt with KSP. Applied by `skylight.impl`; a library module that declares Hilt bindings applies it too. */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.google.devtools.ksp")
        dependencies {
            add("implementation", libs.findLibrary("hilt-android").get())
            add("ksp", libs.findLibrary("hilt-compiler").get())
        }
    }
}

/** Enables Jetpack Compose in an Android module. */
class ComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.withPlugin("com.android.library") {
            extensions.configure<LibraryExtension> { enableCompose(this) }
        }
        pluginManager.withPlugin("com.android.application") {
            extensions.configure<ApplicationExtension> { enableCompose(this) }
        }
    }

    private fun Project.enableCompose(extension: CommonExtension) {
        extension.buildFeatures.compose = true
        dependencies {
            // api, so that modules exposing Compose types also pass the versions on to their consumers
            add("api", platform(libs.findLibrary("compose-bom").get()))
        }
    }
}

/** The `:app` module: the composition root, which may depend on everything. */
class AppConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        extensions.configure<ApplicationExtension> {
            commonConfig()
            namespace = BASE_NAMESPACE
        }
        disableDeviceTestsWithoutSources()
        configureKotlin(explicitApi = false)
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        dependencies {
            add("implementation", libs.findLibrary("hilt-android").get())
            add("ksp", libs.findLibrary("hilt-compiler").get())
        }
        registerModuleDependencyCheck()
        pluginManager.apply("com.autonomousapps.dependency-analysis")
    }
}
