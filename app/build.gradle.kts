import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// Helper to read .env file from root directory
val envFile = rootProject.file(".env")
val envProperties = Properties()
if (envFile.exists()) {
    FileInputStream(envFile).use { envProperties.load(it) }
}

fun getEnv(key: String, defaultValue: String = ""): String {
    return envProperties.getProperty(key) ?: System.getenv(key) ?: defaultValue
}

android {
    namespace = "com.aadharshila.institute"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.aadharshila.institute"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Expose .env secrets and properties into BuildConfig
        buildConfigField("String", "FIREBASE_API_KEY", "\"${getEnv("FIREBASE_API_KEY")}\"")
        buildConfigField("String", "FIREBASE_AUTH_DOMAIN", "\"${getEnv("FIREBASE_AUTH_DOMAIN")}\"")
        buildConfigField("String", "FIREBASE_DATABASE_URL", "\"${getEnv("FIREBASE_DATABASE_URL")}\"")
        buildConfigField("String", "FIREBASE_PROJECT_ID", "\"${getEnv("FIREBASE_PROJECT_ID")}\"")
        buildConfigField("String", "FIREBASE_STORAGE_BUCKET", "\"${getEnv("FIREBASE_STORAGE_BUCKET")}\"")
        buildConfigField("String", "FIREBASE_MESSAGING_SENDER_ID", "\"${getEnv("FIREBASE_MESSAGING_SENDER_ID")}\"")
        buildConfigField("String", "FIREBASE_APP_ID", "\"${getEnv("FIREBASE_APP_ID")}\"")
        buildConfigField("String", "FIREBASE_MEASUREMENT_ID", "\"${getEnv("FIREBASE_MEASUREMENT_ID")}\"")
        buildConfigField("String", "INSTITUTE_NAME", "\"${getEnv("INSTITUTE_NAME", "AADHARSHILA")}\"")
        buildConfigField("String", "INSTITUTE_TAGLINE", "\"${getEnv("INSTITUTE_TAGLINE", "IIT-JEE / NEET / FOUNDATION")}\"")
        buildConfigField("int", "SESSION_MAX_DAYS", getEnv("SESSION_MAX_DAYS", "15"))
    }

    splits {
        abi {
            isEnable = false
        }
        density {
            isEnable = false
        }
    }

    signingConfigs {
        create("release") {
            val keystoreFile = rootProject.file("release.jks")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = getEnv("KEYSTORE_PASSWORD", "android")
                keyAlias = getEnv("KEY_ALIAS", "aadharshila")
                keyPassword = getEnv("KEY_PASSWORD", "android")
            } else {
                // Fallback to debug signature if custom keystore not present
                // Ensuring release APK is always signed and installable
                initWith(getByName("debug"))
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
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
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)

    // Networking & JSON
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
