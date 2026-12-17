import com.android.build.api.variant.ResValue

plugins {
    id("skylight.app")
    id("skylight.compose")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("com.github.triplet.play")
}

val versionNameProperty: String? by lazy {
    val property = findProperty("version_name") as String?
    if (property == null) {
        logger.debug("No version_name property set")
        null
    } else {
        property
    }
}

val parsedVersionName: String? by lazy {
    val versionName = versionNameProperty?.trim()?.takeIf { it.matches(Regex("\\d{1,2}\\.\\d{1,2}\\.\\d{1,2}")) }
    if (versionName == null) {
        logger.debug("Could not parse version name from '$versionNameProperty'")
        null
    } else {
        versionName
    }
}

val parsedVersionCode: Int? by lazy {
    val versionName = parsedVersionName
    if (versionName == null) {
        logger.debug("Could not parse version code from '$versionName'")
        null
    } else {
        generateVersionCode(versionName)
    }
}

/**
 * Calculates an Android version code from a version number string.<br>
 * Because of legacy reasons, every code ends with 01
 * Examples:
 * <ul>
 *     <li>"0.0.1" => 101</li><
 *     <li>"1.2.3" => 1020301</li>
 *     <li>"11.22.33" => 11223301</li>
 * </ul>
 * @param version A version number following "semantic versioning"
 * @return A version code
 */
fun generateVersionCode(version: String): Int {
    val type = 1
    val (major, minor, patch) = version
        .split('.')
        .map { it.replace("\\D".toRegex(), "") }
        .map { it.toInt() }
    require(major in 0..2000)
    require(minor in 0..99)
    require(patch in 0..99)
    require(type in 0..99)
    val versionCode = (major * 1000000) + (minor * 10000) + (patch * 100) + type
    require(versionCode in 1..2100000000)
    return versionCode
}

tasks.matching { it.name.startsWith("publish") }.configureEach {
    // Captured as locals: the configuration cache cannot serialize references to the script object
    val versionName = parsedVersionName
    val versionCode = parsedVersionCode
    doFirst {
        requireNotNull(versionName) {
            "No version name set"
        }
        requireNotNull(versionCode) {
            "No version code set"
        }
    }
}

play {
    serviceAccountCredentials.set(file("play-service-account.json"))
    track.set("alpha")
    defaultToAppBundles.set(true)
}

android {
    buildFeatures.buildConfig = true
    buildFeatures.resValues = true

    defaultConfig {
        applicationId = "se.gustavkarlsson.skylight.android"
        targetSdk = 37
        versionCode = parsedVersionCode ?: 99999999
        versionName = parsedVersionName ?: "99.99.99"
    }

    signingConfigs {
        create("release") {
            storeFile = findProperty("android_store_file")?.let { File(it as String) } ?: file("dummy-keystore.jks")
            storePassword = findProperty("android_store_password") as String? ?: "password"
            keyAlias = findProperty("android_key_alias") as String? ?: "dummy"
            keyPassword = findProperty("android_key_password") as String? ?: "password"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs["release"]
            proguardFile(getDefaultProguardFile("proguard-android-optimize.txt"))
            proguardFile("proguard-rules.pro")
        }

        getByName("debug")
    }

    flavorDimensions += "environment"

    productFlavors {
        create("production") {
            dimension = "environment"
            buildConfigField("boolean", "DEVELOP", "false")
        }

        create("develop") {
            dimension = "environment"
            buildConfigField("boolean", "DEVELOP", "true")
            versionNameSuffix = "-develop"
            applicationIdSuffix = ".develop"
        }
    }

    packaging {
        with(resources.excludes) {
            add("META-INF/licenses/**")
            add("META-INF/AL2.0")
            add("META-INF/LGPL2.1")
        }
    }
}

androidComponents {
    onVariants { variant ->
        val flavorName = variant.flavorName.orEmpty()
        val buildTypeName = variant.buildType.orEmpty()
        val isProductionRelease = buildTypeName == "release" && flavorName == "production"

        val manifestAName = buildString {
            if (isProductionRelease) {
                append(APP_NAME)
            } else {
                append(APP_INITIALS)
                append(' ')
                append(flavorName.take(3).replaceFirstChar(Char::uppercaseChar))
                append(buildTypeName.take(3).replaceFirstChar(Char::uppercaseChar))
            }
        }
        variant.resValues.put(
            variant.makeResValueKey("string", "app_name_manifest"),
            ResValue(manifestAName),
        )
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:location:api"))
    implementation(project(":core:location:impl"))
    implementation(project(":core:navigation:api"))
    implementation(project(":core:navigation:impl"))
    implementation(project(":core:okhttp:impl"))
    implementation(project(":core:permissions:api"))
    implementation(project(":core:permissions:impl"))
    implementation(project(":core:runversion:api"))
    implementation(project(":core:runversion:impl"))
    implementation(project(":core:time:api"))
    implementation(project(":core:time:impl"))
    implementation(project(":core:ui-compose"))
    implementation(project(":service:aurora:api"))
    implementation(project(":service:aurora:impl"))
    implementation(project(":service:chance"))
    implementation(project(":service:darkness:api"))
    implementation(project(":service:darkness:impl"))
    implementation(project(":service:geocoder:api"))
    implementation(project(":service:geocoder:impl"))
    implementation(project(":service:geomaglocation:api"))
    implementation(project(":service:geomaglocation:impl"))
    implementation(project(":service:kpindex:api"))
    implementation(project(":service:kpindex:impl"))
    implementation(project(":service:places:api"))
    implementation(project(":service:places:impl"))
    implementation(project(":service:reversegeocoder:api"))
    implementation(project(":service:reversegeocoder:impl"))
    implementation(project(":service:settings:api"))
    implementation(project(":service:settings:impl"))
    implementation(project(":service:weather:api"))
    implementation(project(":service:weather:impl"))
    implementation(project(":feature:about:api"))
    implementation(project(":feature:about:impl"))
    implementation(project(":feature:background:impl"))
    implementation(project(":feature:googleplayservices:impl"))
    implementation(project(":feature:intro:impl"))
    implementation(project(":feature:main:api"))
    implementation(project(":feature:main:impl"))
    implementation(project(":feature:placesearch:impl"))
    implementation(project(":feature:placeselect:impl"))
    implementation(project(":feature:privacypolicy:api"))
    implementation(project(":feature:privacypolicy:impl"))
    implementation(project(":feature:settings:api"))
    implementation(project(":feature:settings:impl"))

    // Debug builds only: the in-app debug menu and its trigger overlay
    debugImplementation(project(":feature:debugmenu:impl"))

    implementation(libs.androidx.annotation)

    // DI (hilt-android and hilt-compiler come from the skylight.app convention plugin)
    // Hilt 2.61 bundles a kotlin-metadata-jvm that cannot read the metadata of our Kotlin version
    annotationProcessor(libs.kotlin.metadata.jvm)

    // Crashlytics
    implementation(libs.firebase.crashlytics)

    // Leakcanary
    debugRuntimeOnly(libs.leakcanary.android)

    // Logcat
    implementation(libs.logcat)

    // Compose
    implementation(libs.compose.animation)
    implementation(libs.compose.foundation)

    // Navigation
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.navigationevent)

    // Testing
    // TODO Make version catalog bundle
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.compose.runtime.saveable)
    implementation(libs.compose.ui)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.kotlinx.coroutines.core)
}
