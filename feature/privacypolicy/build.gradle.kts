plugins {
    id("com.android.library")
    kotlin("android")
    kotlin("plugin.parcelize")
    alias(libs.plugins.compose.compiler)
}

android {
    commonConfig()
    composeConfig()
    namespace = "se.gustavkarlsson.skylight.android.feature.privacypolicy"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":lib:ui-compose"))
}

abstract class CopyPrivacyPolicyTask : DefaultTask() {
    @get:InputFile
    abstract val source: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val rawDir = outputDir.get().dir("raw").asFile
        rawDir.deleteRecursively()
        rawDir.mkdirs()
        source.get().asFile.copyTo(File(rawDir, "privacy_policy.md"))
    }
}

val copyPrivacyPolicyFile = tasks.register<CopyPrivacyPolicyTask>("copyPrivacyPolicyFile") {
    description = "Copies the privacy policy file to a generated res directory"
    source.set(rootProject.layout.projectDirectory.file("PRIVACY_POLICY.md"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.res?.addGeneratedSourceDirectory(copyPrivacyPolicyFile, CopyPrivacyPolicyTask::outputDir)
    }
}
