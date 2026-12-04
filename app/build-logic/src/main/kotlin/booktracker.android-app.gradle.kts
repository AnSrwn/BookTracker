// AGP 9 compiles Kotlin itself, so no kotlin-android plugin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    compileSdk {
        version =
            release(catalogVersion("android-compileSdk").toInt()) {
                minorApiLevel = catalogVersion("android-compileSdkMinor").toInt()
            }
    }

    defaultConfig {
        minSdk = catalogVersion("android-minSdk").toInt()
        targetSdk = catalogVersion("android-targetSdk").toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(catalogVersion("jvmTarget"))
        targetCompatibility = JavaVersion.toVersion(catalogVersion("jvmTarget"))
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}
