import com.android.build.api.variant.BuildConfigField

plugins {
    id("skylight.impl")
    id("skylight.compose")
    alias(libs.plugins.kotlin.parcelize)
}

// Git and build time info is only baked into release builds. Debug builds get empty values, so that they don't
// rebuild on every commit and can share build cache entries across branches and worktrees.
fun git(vararg args: String): Provider<String> = providers.exec {
    commandLine("git", *args)
    isIgnoreExitValue = true
}.standardOutput.asText.map { it.trim() }

val gitSha1 = git("rev-parse", "HEAD")

val gitBranch = git("rev-parse", "--abbrev-ref", "HEAD")
    .map { if (it.isEmpty() || it == "HEAD") "None" else it }

// The commit time rather than the current time, so that building the same commit gives the same output
val gitCommitTimeMillis = git("log", "-1", "--format=%ct")
    .map { it.toLongOrNull()?.times(1000) ?: 0L }

android {
    buildFeatures.buildConfig = true

    flavorDimensions += "environment"

    productFlavors {
        create("production") {
            dimension = "environment"
            buildConfigField("boolean", "DEVELOP", "false")
        }

        create("develop") {
            dimension = "environment"
            buildConfigField("boolean", "DEVELOP", "true")
        }
    }
}

androidComponents {
    onVariants { variant ->
        val isRelease = variant.buildType == "release"
        fun releaseOnly(value: Provider<String>) = if (isRelease) value else provider { "" }
        variant.buildConfigFields?.put(
            "GIT_BRANCH",
            releaseOnly(gitBranch).map { BuildConfigField("String", "\"$it\"", null) },
        )
        variant.buildConfigFields?.put(
            "GIT_SHA1",
            releaseOnly(gitSha1).map { BuildConfigField("String", "\"$it\"", null) },
        )
        variant.buildConfigFields?.put(
            "BUILD_TIME_MILLIS",
            (if (isRelease) gitCommitTimeMillis else provider { 0L }).map { BuildConfigField("long", "${it}L", null) },
        )
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:scopedservice:api"))
    implementation(project(":core:time:api"))
    implementation(project(":core:ui"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:about:api"))

    implementation(libs.androidx.appcompat)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.kotlinx.datetime)
    implementation(libs.textref)
}
