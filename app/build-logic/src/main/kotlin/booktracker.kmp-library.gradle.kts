import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// No Compose here: shared/core uses only this plugin, so a Compose or Ktor import there does not compile
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

kotlin {
    android {
        namespace = booktrackerNamespace
        compileSdk {
            version =
                release(catalogVersion("android-compileSdk").toInt()) {
                    minorApiLevel = catalogVersion("android-compileSdkMinor").toInt()
                }
        }
        minSdk = catalogVersion("android-minSdk").toInt()
        compilerOptions { jvmTarget.set(JvmTarget.fromTarget(catalogVersion("jvmTarget"))) }
        // Unit tests of commonTest run on the JVM as Android host tests (testAndroidHostTest)
        withHostTest {}
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonTest.dependencies {
            implementation(catalogLibrary("kotlin-test"))
        }
    }
}
