// KSP runs only here, for Room's generated code; Koin uses its compiler plugin (ADR-007)
plugins {
    id("booktracker.kmp-library")
    id("com.google.devtools.ksp")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(catalogLibrary("room-runtime"))
            implementation(catalogLibrary("sqlite-bundled"))
        }
    }
}

// One configuration per target: a common one does not generate the code the targets need
dependencies {
    listOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64").forEach { target ->
        add(target, catalogLibrary("room-compiler"))
    }
}
