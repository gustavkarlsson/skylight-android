import com.android.build.api.variant.BuildConfigField
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.RepositoryBuilder

buildscript {
    dependencies {
        classpath(libs.jgit)
    }
}

plugins {
    id("skylight.impl")
    id("skylight.compose")
    alias(libs.plugins.kotlin.parcelize)
}

/** Reads the git branch and commit of [Parameters.rootDir], re-evaluated on every build. */
abstract class GitInfoValueSource : ValueSource<String, GitInfoValueSource.Parameters> {
    interface Parameters : ValueSourceParameters {
        val rootDir: DirectoryProperty
    }

    override fun obtain(): String {
        val repo = RepositoryBuilder().run {
            readEnvironment()
            findGitDir(parameters.rootDir.get().asFile)
            build()
        }
        val head = repo.exactRef("HEAD")
        val branch = Git(repo).branchList().call()
            .find { it.objectId == head.objectId }
            ?.name?.replace(".*/".toRegex(), "")
            ?: "None"
        return "$branch ${head.objectId.name}"
    }
}

val gitInfo = providers.of(GitInfoValueSource::class) {
    parameters.rootDir.set(rootProject.layout.projectDirectory)
}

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
        variant.buildConfigFields?.put(
            "GIT_BRANCH",
            gitInfo.map { BuildConfigField("String", "\"${it.substringBefore(' ')}\"", null) },
        )
        variant.buildConfigFields?.put(
            "GIT_SHA1",
            gitInfo.map { BuildConfigField("String", "\"${it.substringAfter(' ')}\"", null) },
        )
        variant.buildConfigFields?.put(
            "BUILD_TIME_MILLIS",
            providers.provider { BuildConfigField("long", "${System.currentTimeMillis()}L", null) },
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
