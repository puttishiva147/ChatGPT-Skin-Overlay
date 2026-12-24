plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.chatgpt.overlay"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.chatgpt.overlay"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

// Optional stable CI debug signing. Keep a unique signing key for this app.
val persistentDebugStoreFile = System.getenv("ANDROID_KEYSTORE_PATH")
val persistentDebugStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val persistentDebugKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
val persistentDebugKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")
val hasPersistentDebugSigning = !persistentDebugStoreFile.isNullOrBlank() && !persistentDebugStorePassword.isNullOrBlank() && !persistentDebugKeyAlias.isNullOrBlank() && !persistentDebugKeyPassword.isNullOrBlank() && file(persistentDebugStoreFile!!).isFile
android {
    if (hasPersistentDebugSigning) {
        signingConfigs.create("persistentDebug") {
            storeFile = file(persistentDebugStoreFile!!)
            storePassword = persistentDebugStorePassword
            keyAlias = persistentDebugKeyAlias
            keyPassword = persistentDebugKeyPassword
        }
        buildTypes.getByName("debug").signingConfig = signingConfigs.getByName("persistentDebug")
    }
}
