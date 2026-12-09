plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.codandobots.gatinho"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.codandobots.gatinho"
        minSdk = 26          // Android 8.0 ou superior
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
// Sem dependências externas: o app usa só o que já vem no Android.
