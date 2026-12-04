import com.android.build.api.dsl.CommonExtension

fun CommonExtension.commonConfig() {
    compileSdk = 36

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
