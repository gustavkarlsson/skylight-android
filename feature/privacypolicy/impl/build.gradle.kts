plugins {
    id("skylight.impl")
    id("skylight.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:ui-compose"))
    implementation(project(":feature:privacypolicy:api"))

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.core)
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
