plugins {
    id("booktracker.android-app")
}

android {
    namespace = "com.sauerwein.booktracker.android"

    defaultConfig {
        applicationId = "com.sauerwein.booktracker"
        versionCode = 1
        versionName = "0.1.0"
    }

    // The dev app has its own app id, so it installs next to the prod app
    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            // Must match AppFlavor.redirectScheme
            manifestPlaceholders["authRedirectScheme"] = "booktracker-dev"
        }
        create("prod") {
            dimension = "environment"
            manifestPlaceholders["authRedirectScheme"] = "booktracker"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Signed with the debug key until the release step sets up real signing
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(projects.shared.app)
    implementation(libs.androidx.activity.compose)
}
