plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "me.ivanosh.tabex"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "me.ivanosh.tabex"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 5
        versionName = "1.3.1"
    }

    // Ключ разработчика хранится вне репозитория: локально — путь из окружения,
    // в CI — раскодированный секрет. Пароли — RELEASE_* (CI); локально допускаются
    // общие переменные разработчика BILLKEEPER_* — ключ у приложений один.
    // Нет ключа (F-Droid, форки, CI без секретов) — release собирается неподписанным.
    val releaseKeystore = rootProject.file(System.getenv("TABEX_KEYSTORE_PATH") ?: "release-key.keystore")
    val releaseSigning = if (releaseKeystore.exists()) {
        signingConfigs.create("release") {
            fun env(name: String, fallback: String) = System.getenv(name) ?: System.getenv(fallback)
            storeFile = releaseKeystore
            storePassword = env("RELEASE_STORE_PASSWORD", "BILLKEEPER_STORE_PASSWORD")
            keyAlias = env("RELEASE_KEY_ALIAS", "BILLKEEPER_ALIAS")
            keyPassword = env("RELEASE_KEY_PASSWORD", "BILLKEEPER_KEY_PASSWORD")
        }
    } else {
        null
    }

    // github — APK для GitHub Releases / Obtainium со встроенным апдейтером (единственный сетевой код);
    // fdroid — без сети и апдейтера, обновляется через F-Droid.
    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            buildConfigField("String", "UPDATE_REPO", "\"ivanosh/TabexTracker\"")
        }
        create("fdroid") {
            dimension = "distribution"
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
            signingConfig = releaseSigning
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    dependenciesInfo {
        // Блок зависимостей, зашифрованный ключом Google, F-Droid не принимает.
        includeInApk = false
        includeInBundle = false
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
