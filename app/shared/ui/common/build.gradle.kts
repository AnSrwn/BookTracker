// UI architecture shared by all features: ScreenViewModel, ScreenHost, ScreenDestination and the
// global snackbar (SnackbarController, GlobalSnackbarHost). No look:
// colors, type and components live in shared/ui/designsystem.
plugins {
    id("booktracker.kmp-compose")
    id("booktracker.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":shared:ui:navigation"))
            api(libs.lifecycle.viewmodel)
            api(libs.kotlinx.coroutines.core)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.koin.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
