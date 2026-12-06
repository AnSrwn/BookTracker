plugins {
    id("booktracker.kmp-library")
    id("booktracker.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
        }
    }
}
