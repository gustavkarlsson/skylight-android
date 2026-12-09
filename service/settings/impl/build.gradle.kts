plugins {
    id("skylight.impl")
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.protobuf)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":service:chance"))
    implementation(project(":service:places:api"))
    implementation(project(":service:settings:api"))
    // Legacy. Only exists for migration purposes
    implementation(libs.bundles.sqldelight)

    implementation(libs.androidx.datastore)
    implementation(libs.protobuf.javalite)
    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines.core)
}

sqldelight {
    databases {
        create("Database") {
            packageName.set("se.gustavkarlsson.skylight.android.service.settings.impl")
            schemaOutputDirectory.set(file("src/main/sqldelight"))
            verifyMigrations.set(true)
        }
    }
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:${libs.versions.protobuf.get()}"
    }

    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}
