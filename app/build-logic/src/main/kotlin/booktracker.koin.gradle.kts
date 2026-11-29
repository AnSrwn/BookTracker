// The Koin Compiler Plugin, not KSP: it checks the whole graph at build time (ADR-007)
plugins {
    id("booktracker.kmp-library")
    id("io.insert-koin.compiler.plugin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project.dependencies.platform(catalogLibrary("koin-bom")))
            implementation(catalogLibrary("koin-core"))
            implementation(catalogLibrary("koin-annotations"))
        }
    }
}
