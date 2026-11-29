plugins {
    id("booktracker.kmp-compose")
    id("booktracker.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared:core"))
            implementation(project(":shared:ui:navigation"))
            implementation(project(":shared:ui:common"))
            implementation(project(":shared:ui:designsystem"))
            implementation(catalogLibrary("navigation3-ui"))
            implementation(catalogLibrary("lifecycle-viewmodel"))
            implementation(catalogLibrary("koin-compose-viewmodel"))
        }
        commonTest.dependencies {
            implementation(catalogLibrary("kotlinx-coroutines-test"))
        }
    }
}
