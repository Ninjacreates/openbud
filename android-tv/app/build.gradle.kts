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
        versionCode = 1
        versionName = "0.1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
