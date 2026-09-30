import com.github.triplet.gradle.androidpublisher.ReleaseStatus

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.play.publisher)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "me.ivanosh.tabex"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "me.ivanosh.tabex"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 2
        versionName = "1.1"
    }

    signingConfigs {
        // Upload-ключ разработчика хранится вне репозитория: локально — путь из окружения,
        // в CI — раскодированный секрет. Пароли — RELEASE_* (CI); локально допускаются
        // общие переменные разработчика BILLKEEPER_* — ключ у приложений один.
        create("release") {
            fun env(name: String, fallback: String) = System.getenv(name) ?: System.getenv(fallback)
            storeFile = rootProject.file(System.getenv("TABEX_KEYSTORE_PATH") ?: "release-key.keystore")
            storePassword = env("RELEASE_STORE_PASSWORD", "BILLKEEPER_STORE_PASSWORD")
            keyAlias = env("RELEASE_KEY_ALIAS", "BILLKEEPER_ALIAS")
            keyPassword = env("RELEASE_KEY_PASSWORD", "BILLKEEPER_KEY_PASSWORD")
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    androidResources {
        // Выбор языка приложения в системных настройках (Android 13+).
        generateLocaleConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

play {
    serviceAccountCredentials.set(file("play-service-account.json"))
    track.set("alpha")
    releaseStatus.set(ReleaseStatus.COMPLETED)
    defaultToAppBundles.set(true)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
