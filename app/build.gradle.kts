plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.black.blackjarvis"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.black.blackjarvis"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "PICOVOICE_ACCESS_KEY", "\"${project.findProperty("PICOVOICE_ACCESS_KEY") ?: ""}\"")
        buildConfigField("String", "OPENAI_MODEL", "\"gpt-4o-mini\"")
    }
    buildFeatures { buildConfig = true }
}

dependencies {
    implementation("ai.picovoice:porcupine-android:3.0.3")
}
