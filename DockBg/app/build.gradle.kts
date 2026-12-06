plugins {
    // AGP 9 内置 Kotlin 支持，不能再额外应用 org.jetbrains.kotlin.android
    id("com.android.application")
}

android {
    namespace = "io.github.vastcoreos.dockbg"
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

    signingConfigs {
        // 固定签名，保证后续版本可以直接覆盖安装；密钥随仓库一起保存（仅本模块使用）
        create("module") {
            storeFile = rootProject.file("keystore/datadisplay.jks")
            storePassword = "datadisplay123"
            keyAlias = "datadisplay"
            keyPassword = "datadisplay123"
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("module")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("module")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    // Xposed 运行时由框架提供，绝不能打进 APK
    compileOnly("io.github.libxposed:api:102.0.0")
    implementation("io.github.lingqiqi5211.ezhooktool:core:1.3.0")
    implementation("io.github.lingqiqi5211.ezhooktool:hook-xposed-102:1.3.0")
    // 反射调用系统私有 API（HomeDockWindow 大量使用）
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")
}