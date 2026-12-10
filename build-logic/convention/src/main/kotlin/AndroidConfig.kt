import com.android.build.api.dsl.CommonExtension
import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.DeviceTestBuilder
import com.android.build.api.variant.HasDeviceTestsBuilder
import com.android.build.api.variant.HasHostTestsBuilder
import com.android.build.api.variant.HostTestBuilder
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jlleitschuh.gradle.ktlint.KtlintExtension

internal const val BASE_NAMESPACE = "se.gustavkarlsson.skylight.android"

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/**
 * The Android namespace (and root Kotlin package) of a module, derived from its Gradle path:
 * `:service:weather:impl` -> `se.gustavkarlsson.skylight.android.service.weather.impl`,
 * `:core:ui-compose` -> `se.gustavkarlsson.skylight.android.core.ui.compose`.
 */
internal fun Project.derivedNamespace(): String =
    BASE_NAMESPACE + path.replace(':', '.').replace('-', '.')

internal fun CommonExtension.commonConfig() {
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    packaging.resources.excludes += listOf(
        "META-INF/LICENSE",
        "META-INF/NOTICE",
        "META-INF/*.kotlin_module",
    )

    testOptions.apply {
        unitTests.isReturnDefaultValues = true
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }

    defaultConfig.apply {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["clearPackageData"] = "true"
    }
}

internal fun Project.configureKotlin(explicitApi: Boolean) {
    pluginManager.apply("org.jlleitschuh.gradle.ktlint")
    extensions.configure<KtlintExtension> {
        android.set(true)
        version.set("0.50.0")
        enableExperimentalRules.set(true)
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            progressiveMode.set(true)
        }
    }

    extensions.configure<KotlinProjectExtension> {
        jvmToolchain(17)
        if (explicitApi) explicitApi()
    }
}

/**
 * Turns off the unit test and device test (`androidTest`) components of a module that has no sources for them, so
 * that their tasks (compilation, lint analysis, test runs, ...) are not configured or run for nothing.
 */
internal fun Project.disableTestsWithoutSources() {
    val hasUnitTests = file("src/test").exists()
    val hasDeviceTests = file("src/androidTest").exists()
    val androidComponents = extensions.getByName("androidComponents") as AndroidComponentsExtension<*, *, *>
    androidComponents.beforeVariants { variant ->
        if (!hasUnitTests) {
            (variant as? HasHostTestsBuilder)?.hostTests?.get(HostTestBuilder.UNIT_TEST_TYPE)?.enable = false
        }
        if (!hasDeviceTests) {
            (variant as? HasDeviceTestsBuilder)?.deviceTests?.get(DeviceTestBuilder.ANDROID_TEST_TYPE)?.enable = false
        }
    }
}
