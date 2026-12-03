plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.masjidassunnah.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.masjidassunnah.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "META-INF/versions/**"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.animation:animation")
    // Full icon set — the app uses SF-Symbol-equivalent glyphs throughout.
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    implementation("androidx.navigation:navigation-compose:2.8.4")

    // JSON: Masjidbox + Supabase payloads, and the on-disk cache.
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Event imagery — Coil is the standard Compose image loader.
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Chrome Custom Tabs — the Android equivalent of SFSafariViewController.
    implementation("androidx.browser:browser:1.8.0")

    // Haze — real backdrop blur (Liquid Glass) for the floating tab bar.
    implementation("dev.chrisbanes.haze:haze:1.2.2")
    implementation("dev.chrisbanes.haze:haze-materials:1.2.2")
}
