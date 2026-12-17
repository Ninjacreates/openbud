plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.ninjacreates.openbud.tv"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.ninjacreates.openbud.tv"
        minSdk = 23
        // First prototype targets the user's Android TV 9 device (API 28).
        targetSdk = 28
        versionCode = 100 + (System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 0)
        versionName = "0.2.0-lab"
    }
    signingConfigs {
        // Public test key so updates install over each other. Not for releases.
        getByName("debug") {
            storeFile = rootProject.file("signing/openbud-dev.keystore")
            storePassword = "android"
            keyAlias = "openbud"
            keyPassword = "android"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
