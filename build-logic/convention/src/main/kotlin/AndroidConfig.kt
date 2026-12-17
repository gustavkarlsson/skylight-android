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
import java.io.File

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
 *
 * The unit test component is kept when preview rendering is detected, because AGP's Compose preview renderer runs as a
 * host test and needs that component to package resources into the Layoutlib resource APK. `android preview render`
 * sets `com.android.cli.gradle.plugin.dir`, and `-Pskylight.keepUnitTests=true` is the explicit escape hatch.
 *
 * Looks for source files in the directories configured for the `test*` and `androidTest*` source sets (including
 * flavor and build type specific ones), so custom source directories count too. The source sets are matched by name
 * because AGP exposes no other way to tell test source sets apart, and the variant API that knows a test component's
 * sources (`onVariants`) runs too late to turn the component off.
 */
internal fun Project.disableTestsWithoutSources() {
    val android = extensions.getByType<CommonExtension>()
    fun hasSources(prefix: String): Boolean = android.sourceSets
        .filter { it.name.startsWith(prefix) }
        .flatMap { listOf(it.java, it.kotlin) }
        .flatMap { it.directories }
        .any { file(it).containsFiles() }
    // Evaluated once, after the module's build script has configured its source sets
    val hasUnitTests by lazy { hasSources("test") }
    val hasDeviceTests by lazy { hasSources("androidTest") }
    val keepUnitTests = providers.gradleProperty("com.android.cli.gradle.plugin.dir").isPresent ||
        providers.gradleProperty("skylight.keepUnitTests").orNull == "true"
    val androidComponents = extensions.getByType(AndroidComponentsExtension::class.java)
    androidComponents.beforeVariants { variant ->
        if (!hasUnitTests && !keepUnitTests) {
            (variant as? HasHostTestsBuilder)?.hostTests?.get(HostTestBuilder.UNIT_TEST_TYPE)?.enable = false
        }
        if (!hasDeviceTests) {
            (variant as? HasDeviceTestsBuilder)?.deviceTests?.get(DeviceTestBuilder.ANDROID_TEST_TYPE)?.enable = false
        }
    }
}

// Calls listFiles() directly rather than walkTopDown(), so that the configuration cache tracks the directory contents
// and notices when test files are added or removed.
private fun File.containsFiles(): Boolean = listFiles()?.any { it.isFile || it.containsFiles() } ?: false
