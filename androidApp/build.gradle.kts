plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

base {
    archivesName = "Tischuhr"
}

android {
    namespace = "app.tischuhr.android"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "app.tischuhr"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 7
        versionName = "1.5.0"
    }

    // Ausgaben ("Editionen"). Bisher gibt es nur Pro; eine zweite Variante (z. B. Free)
    // kommt später als weiterer Eintrag dazu. Pro behält die bisherige App-ID,
    // damit Updates über die vorhandene Installation gehen und Einstellungen bleiben.
    flavorDimensions += "edition"
    productFlavors {
        create("pro") {
            dimension = "edition"
            isDefault = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Für den Eigengebrauch: Release-APK mit dem Debug-Schlüssel signieren,
            // damit sie sich ohne eigenen Keystore direkt installieren lässt.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.savedstate)
    implementation(libs.compose.ui)
    implementation(libs.compose.runtime)

    // Screenshot-Tests ohne Gerät (Robolectric rendert die Oberfläche auf der JVM)
    testImplementation(libs.kotlinx.datetime)
    testImplementation(libs.compose.material3)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.junit)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
