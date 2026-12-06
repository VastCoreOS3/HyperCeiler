import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.github.vastcoreos.datadisplay"
    compileSdk = 37
    compileSdkMinor = 0

    defaultConfig {
        applicationId = namespace
        minSdk = 35
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            merges += listOf("META-INF/xposed/*")
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    // Xposed 运行时由框架提供，绝不能打进 APK
    compileOnly("io.github.libxposed:api:102.0.0")
    implementation("io.github.lingqiqi5211.ezhooktool:core:1.3.0")
    implementation("io.github.lingqiqi5211.ezhooktool:hook-xposed-102:1.3.0")
}