plugins {
    id("booktracker.kmp-library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    android {
        // Compose resources need Android resources in the KMP library plugin, or the app crashes at runtime
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(catalogLibrary("compose-runtime"))
            implementation(catalogLibrary("compose-foundation"))
            implementation(catalogLibrary("compose-ui"))
            implementation(catalogLibrary("compose-material3"))
            implementation(catalogLibrary("compose-components-resources"))
            implementation(catalogLibrary("compose-ui-tooling-preview"))
        }
    }
}

// Renders the @Preview functions in Android Studio; only on the library's own runtime classpath, not in the app
dependencies {
    "androidRuntimeClasspath"(catalogLibrary("compose-ui-tooling"))
}

compose.resources {
    packageOfResClass = "$booktrackerNamespace.resources"
}
