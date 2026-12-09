plugins {
    id("skylight.impl")
    alias(libs.plugins.sqldelight)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:time:api"))
    implementation(project(":service:places:api"))

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.arrow.core)
    implementation(libs.bundles.sqldelight)
    implementation(libs.kotlinx.coroutines.core)
}

sqldelight {
    databases {
        create("Database") {
            packageName.set("se.gustavkarlsson.skylight.android.service.places.impl")
            schemaOutputDirectory.set(file("src/main/sqldelight"))
            verifyMigrations.set(true)
        }
    }
}
