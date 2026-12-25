plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// The build number goes up with every GitHub run, so each APK is newer than the last and installs over it.
val runNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
val commit = (System.getenv("GITHUB_SHA") ?: "lokal").take(7)

android {
    namespace = "com.rudi.game"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rudi.game"
        minSdk = 21
        targetSdk = 35
        versionCode = runNumber
        versionName = "0.1.$runNumber"
        buildConfigField("String", "COMMIT", "\"$commit\"")
        buildConfigField("int", "BUILD", "$runNumber")
    }

    buildFeatures {
        buildConfig = true
    }

    // One key for every build (from the CI's secret or its cache, see build-apk.yml), so an update
    // keeps the saves. Without it (a local build) the usual debug key is used.
    signingConfigs {
        create("fixed") {
            val ks = System.getenv("SIGNING_KEYSTORE")
            if (ks != null && file(ks).exists()) {
                storeFile = file(ks)
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            signingConfigs.getByName("fixed").takeIf { it.storeFile != null }?.let { signingConfig = it }
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
