plugins {
    id("booktracker.kmp-compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.coil.compose)
        }
    }
}
