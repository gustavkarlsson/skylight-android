import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register

internal enum class ModuleType { App, Library, Api, Impl, Fake }

internal enum class Layer { App, Core, Service, Feature }

/** A module, classified by its Gradle path. See docs/modularization.md. */
internal data class Module(val path: String) {
    private val segments = path.removePrefix(":").split(':')

    val type: ModuleType = when {
        path == ":app" -> ModuleType.App
        segments.last() == "api" -> ModuleType.Api
        segments.last() == "impl" -> ModuleType.Impl
        segments.last() == "fake" -> ModuleType.Fake
        else -> ModuleType.Library
    }

    val layer: Layer = when (segments.first()) {
        "app" -> Layer.App
        "core" -> Layer.Core
        "service" -> Layer.Service
        "feature" -> Layer.Feature
        else -> throw GradleException("$path is not in a known layer (core, service or feature)")
    }

    override fun toString() = path
}

/**
 * Returns why [from] must not depend on [to], or null if it may.
 * [fromTest] is true when the dependency is declared for a test source set.
 */
internal fun dependencyViolation(from: Module, to: Module, fromTest: Boolean): String? {
    if (from.type == ModuleType.App) return null
    return when {
        to.type == ModuleType.App -> "nothing may depend on :app"
        to.type == ModuleType.Impl -> "only :app may depend on an impl module; depend on its api instead"
        to.type == ModuleType.Fake && !fromTest -> "fake modules may only be used by tests"
        from.layer == Layer.Core && to.layer != Layer.Core -> "core modules may only depend on core modules"
        from.layer == Layer.Service && to.layer == Layer.Feature -> "service modules may not depend on feature modules"
        from.layer == Layer.Feature && from.type == ModuleType.Api && to.path != ":core:navigation:api" ->
            "a feature api holds only destination keys, so it may only depend on :core:navigation:api"
        from.layer == Layer.Feature && to.layer == Layer.Feature && to.type == ModuleType.Library ->
            "features may only depend on another feature's api"
        else -> null
    }
}

private fun isTestConfiguration(name: String) =
    name.startsWith("test") || name.startsWith("androidTest") || name.contains("UnitTest") || name.contains("AndroidTest")

@CacheableTask
internal abstract class CheckModuleDependenciesTask : DefaultTask() {
    @get:Input
    abstract val modulePath: Property<String>

    /** Entries of the form `configurationName -> :project:path`. */
    @get:Input
    abstract val projectDependencies: ListProperty<String>

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun check() {
        val from = Module(modulePath.get())
        val violations = projectDependencies.get().mapNotNull { entry ->
            val (configuration, toPath) = entry.split(" -> ")
            dependencyViolation(from, Module(toPath), isTestConfiguration(configuration))
                ?.let { reason -> "$configuration($toPath): $reason" }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Module dependency rules violated in $from (see docs/modularization.md):\n" +
                    violations.joinToString("\n") { "  - $it" },
            )
        }
        reportFile.get().asFile.writeText("OK\n")
    }
}

internal fun Project.registerModuleDependencyCheck() {
    val projectPath = path
    val checkTask = tasks.register<CheckModuleDependenciesTask>("checkModuleDependencies") {
        group = "verification"
        description = "Checks that this module only depends on modules the architecture allows."
        modulePath.set(projectPath)
        projectDependencies.set(
            provider {
                configurations.flatMap { configuration ->
                    configuration.dependencies.withType(ProjectDependency::class.java)
                        .filter { it.path != projectPath } // AGP adds a module to its own test classpaths
                        .map { "${configuration.name} -> ${it.path}" }
                }.distinct().sorted()
            },
        )
        reportFile.set(layout.buildDirectory.file("reports/module-dependencies.txt"))
    }
    tasks.matching { it.name == "check" }.configureEach { dependsOn(checkTask) }
}
