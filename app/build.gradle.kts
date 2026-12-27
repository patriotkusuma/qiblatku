plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "id.qiblatku.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "id.qiblatku.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 14
        versionName = "2.0.0"

        // Inti Rust dikompilasi untuk arm64 dan armeabi-v7a (HP lama).
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    // Kunci rilis dibaca dari properti Gradle / variabel lingkungan di
    // luar repo (QIBLATKU_KEYSTORE, QIBLATKU_KEY_ALIAS,
    // QIBLATKU_STORE_PASSWORD, QIBLATKU_KEY_PASSWORD). Kata sandi tidak
    // pernah ditulis di repo. Tanpa properti itu, build release tidak
    // ditandatangani kunci rilis.
    signingConfigs {
        create("release") {
            val keystorePath = providers.gradleProperty("qiblatku.keystore")
                .orElse(providers.environmentVariable("QIBLATKU_KEYSTORE"))
                .orNull
            if (keystorePath != null) {
                storeFile = file(keystorePath)
                storePassword = providers.gradleProperty("qiblatku.storePassword")
                    .orElse(providers.environmentVariable("QIBLATKU_STORE_PASSWORD"))
                    .orNull
                keyAlias = providers.gradleProperty("qiblatku.keyAlias")
                    .orElse(providers.environmentVariable("QIBLATKU_KEY_ALIAS"))
                    .orElse("qiblatku").get()
                keyPassword = providers.gradleProperty("qiblatku.keyPassword")
                    .orElse(providers.environmentVariable("QIBLATKU_KEY_PASSWORD"))
                    .orNull
            }
        }
    }

    buildTypes {
        release {
            // R8 aktif di jalur Gradle; aturan keep JNI ada di
            // proguard-rules.pro. Jalur manual VM memakai d8 --release.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    // Pustaka native Rust (.so) diletakkan oleh build-apk.sh ke
    // src/main/jniLibs/<abi>/libqiblat_core.so
    sourceSets {
        getByName("main") {
            jniLibs.srcDirs("src/main/jniLibs")
        }
    }
}

dependencies {
    // Sengaja tanpa AndroidX/Compose: UI memakai framework Android langsung
    // agar build ringan. Logika perhitungan ada di Rust (rust-core/).
    implementation(kotlin("stdlib"))
    testImplementation("junit:junit:4.13.2")
}
