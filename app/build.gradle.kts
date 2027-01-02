import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun signingProp(name: String): String? =
    (localProps.getProperty(name) ?: System.getenv(name))?.trim()?.takeIf { it.isNotEmpty() }

val releaseStoreFilePath = signingProp("LUMORA_STORE_FILE")
val releaseStorePassword = signingProp("LUMORA_STORE_PASSWORD")
val releaseKeyAlias = signingProp("LUMORA_KEY_ALIAS")
val releaseKeyPassword = signingProp("LUMORA_KEY_PASSWORD")
val hasReleaseSigning = releaseStoreFilePath != null &&
    releaseStorePassword != null &&
    releaseKeyAlias != null &&
    releaseKeyPassword != null &&
    file(releaseStoreFilePath).exists()

// Separate upload key for Google Play (Play App Signing re-signs the delivered APKs).
val playStoreFilePath = signingProp("LUMORA_PLAY_STORE_FILE")
val playStorePassword = signingProp("LUMORA_PLAY_STORE_PASSWORD")
val playKeyAlias = signingProp("LUMORA_PLAY_KEY_ALIAS")
val playKeyPassword = signingProp("LUMORA_PLAY_KEY_PASSWORD")
val hasPlaySigning = playStoreFilePath != null &&
    playStorePassword != null &&
    playKeyAlias != null &&
    playKeyPassword != null &&
    file(playStoreFilePath).exists()

android {
    namespace = "com.bykyo.lumora"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bykyo.lumora"
        minSdk = 26
        targetSdk = 36
        versionCode = 10
        versionName = "1.0.0"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFilePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = false
            }
        }
        if (hasPlaySigning) {
            create("playUpload") {
                storeFile = file(playStoreFilePath!!)
                storePassword = playStorePassword
                keyAlias = playKeyAlias
                keyPassword = playKeyPassword
            }
        }
    }

    // github: APK published on GitHub Releases, unchanged behaviour.
    // playStore: AAB for Google Play, without the permissions removed in src/playStore/AndroidManifest.xml.
    // Signing is set per flavor because a signingConfig on the build type would override it.
    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            isDefault = true
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        create("playStore") {
            dimension = "distribution"
            if (hasPlaySigning) {
                signingConfig = signingConfigs.getByName("playUpload")
            }
        }
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":device-profiles"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
}
