import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

// Builds the one Kotlin framework the iOS app links ("Shared"); every shared module reaches iOS through it.
plugins {
    id("booktracker.kmp-compose")
    id("booktracker.koin")
}

kotlin {
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.core)
            implementation(projects.shared.data)
            implementation(projects.shared.ui.navigation)
            implementation(projects.shared.ui.common)
            implementation(projects.shared.ui.designsystem)
            implementation(projects.shared.ui.feature.bookshelf)
            implementation(projects.shared.ui.feature.addbook)
            implementation(projects.shared.ui.feature.account)
            implementation(projects.shared.ui.feature.welcome)
            implementation(projects.shared.ui.feature.developer)
            implementation(libs.navigation3.ui)
            implementation(libs.lifecycle.viewmodel.navigation3)
            implementation(libs.koin.compose)
            implementation(libs.coil.compose)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.konsist)
        }
    }
}

// Konsist reads the sources of every module, also those Gradle does not compile for Android (e.g.
// iosMain) and the Android app. Declaring them as inputs makes Gradle rerun the architecture tests
// whenever any source changes, instead of treating the task as up to date or cached.
tasks.withType<Test>().configureEach {
    inputs
        .files(
            rootProject.fileTree("shared") {
                include("**/src/**/*.kt")
                exclude("**/build/**")
            },
            rootProject.fileTree("android/src") { include("**/*.kt") },
        ).withPropertyName("konsistSources")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
