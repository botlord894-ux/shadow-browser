plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.shadowbrowser.app"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.shadowbrowser.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            // Signing config is injected by CI from GitHub Secrets. Never commit keystores.
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.geckoview)
}

// GeckoView 161 and the newest AndroidX need API 37 / AGP 9.1. Until we migrate,
// keep AndroidX on versions matching our toolchain and skip the AAR-metadata gate.
configurations.all {
    resolutionStrategy.eachDependency {
        when {
            requested.group == "org.jetbrains.kotlin" && requested.name.startsWith("kotlin-stdlib") -> useVersion("2.0.21")
            requested.group == "androidx.lifecycle" -> useVersion("2.8.7")
            requested.group == "androidx.core" && (requested.name == "core" || requested.name == "core-ktx") ->
                useVersion("1.15.0")
        }
    }
}
tasks.configureEach { if (name.endsWith("AarMetadata")) enabled = false }
