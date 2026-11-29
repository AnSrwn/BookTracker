plugins {
    id("booktracker.kmp-library")
    id("booktracker.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared:core"))
        }
    }
}
