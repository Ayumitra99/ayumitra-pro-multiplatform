plugins {
    id("com.google.gms.google-services") version "4.4.2" apply false
}


android {
    namespace = "com.ayumitra.pro.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ayumitra.pro.android"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("ayumitra-release.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "AyuMitra@2026"
            keyAlias = "ayumitra"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "AyuMitra@2026"
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            // Anti-Hack Code Obfuscation & App Size Shrinker
            isMinifyEnabled = true
            isShrinkResources = true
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
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
}

