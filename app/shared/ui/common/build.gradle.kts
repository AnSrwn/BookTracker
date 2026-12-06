plugins {
    id("booktracker.kmp-compose")
    id("booktracker.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":shared:ui:navigation"))
            implementation(project(":shared:core"))
            implementation(project(":shared:ui:designsystem"))
            api(libs.lifecycle.viewmodel)
            api(libs.kotlinx.coroutines.core)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.koin.compose)
        }
        androidMain.dependencies {
            implementation(libs.androidx.browser)
            implementation(libs.androidx.activity.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
