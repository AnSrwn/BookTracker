plugins {
    id("booktracker.kmp-compose")
    id("booktracker.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":shared:ui:navigation"))
            implementation(project(":shared:ui:designsystem"))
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
