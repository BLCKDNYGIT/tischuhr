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
        versionCode = 10
        versionName = "1.6.2"
    }

    // Ausgaben ("Editionen"). Pro behält die bisherige App-ID, damit Updates über die
    // vorhandene Installation gehen und Einstellungen bleiben.
    // Lite: zum Weitergeben an Tester. Ohne Kalender- und Benachrichtigungszugriff
    // (diese Rechte lassen Play Protect bei selbst installierten Apps anschlagen),
    // ohne Import und Widget (dort ausgegraut mit "Pro"-Hinweis).
    // Eigene App-ID, damit Lite und Pro nebeneinander installiert sein können.
    flavorDimensions += "edition"
    productFlavors {
        create("pro") {
            dimension = "edition"
            isDefault = true
            buildConfigField("boolean", "PRO", "true")
            resValue("string", "app_name", "Tischuhr")
        }
        create("lite") {
            dimension = "edition"
            applicationIdSuffix = ".lite"
            buildConfigField("boolean", "PRO", "false")
            resValue("string", "app_name", "Tischuhr Lite")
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
        buildConfig = true
        resValues = true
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
