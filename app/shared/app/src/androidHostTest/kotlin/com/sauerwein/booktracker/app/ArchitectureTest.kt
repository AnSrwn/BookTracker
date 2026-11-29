package com.sauerwein.booktracker.app

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.Test

/**
 * Rules of ADR-002, ADR-003 and ADR-007 that the compiler does not check. Konsist reads the
 * production sources of every module in app/, so these tests cover all modules from here.
 */
class ArchitectureTest {
    private val files = Konsist.scopeFromProduction().files

    @Test
    fun coreImportsNoOtherLayer() {
        assertLayerImportsOnly(layer = CORE, allowed = listOf(CORE))
    }

    @Test
    fun theDataLayerImportsOnlyCore() {
        assertLayerImportsOnly(layer = DATA, allowed = listOf(CORE, DATA))
    }

    @Test
    fun theUiLayerImportsOnlyCoreAndUi() {
        assertLayerImportsOnly(layer = UI, allowed = listOf(CORE, UI))
    }

    @Test
    fun aFeatureNeverImportsAnotherFeature() {
        files
            .filter { it.packageName().startsWith("$FEATURE.") }
            .assertTrue { file ->
                val own = "$FEATURE." + file.packageName().removePrefix("$FEATURE.").substringBefore('.')
                file.imports.none { it.name.isIn(FEATURE) && !it.name.isIn(own) }
            }
    }

    @Test
    fun koinModulesAndTheKoinApplicationLiveInDiPackages() {
        Konsist
            .scopeFromProduction()
            .classes()
            .filter { it.hasAnnotation("Module") || it.hasAnnotation("KoinApplication") }
            .assertTrue {
                it.packagee
                    ?.name
                    .orEmpty()
                    .endsWith(".di")
            }
    }

    /**
     * Without `@Configuration` or `@ComponentScan`, `@KoinApplication` silently misses a module at
     * runtime. A scan of exactly the own package stops a copied module from scanning another feature.
     */
    @Test
    fun everyModuleIsARootModuleThatScansItsOwnPackage() {
        Konsist
            .scopeFromProduction()
            .classes()
            .filter { it.hasAnnotation("Module") }
            .assertTrue { module ->
                val scanned = module.componentScanPackage()
                module.hasAnnotation("Configuration") &&
                    scanned != null &&
                    scanned == module.packagee?.name?.removeSuffix(".di")
            }
    }

    /** These bypass the compile-time graph check. */
    @Test
    fun noKoinDslKspOrServiceLocator() {
        files.assertTrue { file ->
            file.imports.none { import ->
                FORBIDDEN_KOIN_IMPORTS.any { import.name == it || import.name.startsWith("$it.") }
            }
        }
    }

    /**
     * Koin auto-binds direct parents only. An `object`, a missing `@Singleton` or a base class in
     * between compiles, but the screen is never collected and navigation crashes.
     */
    @Test
    fun everyDestinationIsACollectableSingletonInAScreenPackage() {
        val scope = Konsist.scopeFromProduction()
        scope
            .objects()
            .filter { candidate -> candidate.parents(indirectParents = true).any { it.name.substringBefore('<') == "ScreenDestination" } }
            .assertTrue { false }
        scope
            .classes()
            .filter { it.extends("ScreenDestination", indirect = true) }
            .assertTrue { it.extends("ScreenDestination") && it.hasAnnotation("Singleton") && it.isInScreenPackage() }
    }

    @Test
    fun everyScreenHasContractScreenViewModelAndDestination() {
        val screenFiles = files.filter { it.isInScreenPackage() }
        screenFiles
            .filter { it.name.endsWith("Destination") }
            .assertTrue { destination ->
                val screen = destination.name.removeSuffix("Destination")
                val siblings = screenFiles.filter { it.packageName() == destination.packageName() }.map { it.name }
                listOf("Contract", "Screen", "ViewModel").all { "$screen$it" in siblings } &&
                    destination.imports.any { it.name == "org.koin.compose.viewmodel.koinViewModel" }
            }
    }

    @Test
    fun everyViewModelIsAKoinViewModelInAScreenPackage() {
        Konsist
            .scopeFromProduction()
            .classes()
            .filter { it.extends("ScreenViewModel") }
            .assertTrue { it.hasAnnotation("KoinViewModel") && it.isInScreenPackage() }
    }

    @Test
    fun screensKnowNoViewModelAndOnlyDestinationsGetOne() {
        files
            .filter { it.name.endsWith("Screen") && it.packageName().startsWith("$FEATURE.") }
            .assertTrue { file ->
                file.imports.none { it.name.startsWith("org.koin") } &&
                    !Regex("""\b[A-Z]\w*ViewModel\b""").containsMatchIn(file.text)
            }
        files
            .filter { file -> file.imports.any { it.name == "org.koin.compose.viewmodel.koinViewModel" } }
            .assertTrue { it.name.endsWith("Destination") }
    }

    /** So that every screen works in a preview. */
    @Test
    fun screensTakeOnlyStateAndOnEvent() {
        files
            .filter { it.name.endsWith("Screen") && it.packageName().startsWith("$FEATURE.") }
            .flatMap { it.functions() }
            .filter { it.name.endsWith("Screen") }
            .assertTrue { screen -> screen.parameters.all { it.name in setOf("state", "onEvent", "modifier") } }
    }

    @Test
    fun contractTypesLiveOnlyInContractFiles() {
        val screenFiles = files.filter { it.isInScreenPackage() }
        screenFiles
            .filter { file -> file.topLevelTypeNames().any { it.isContractType() } }
            .assertTrue { it.name.endsWith("Contract") }
        screenFiles
            .filter { it.name.endsWith("Contract") }
            .assertTrue { file ->
                file.functions(includeNested = false).isEmpty() && file.topLevelTypeNames().all { it.isContractType() }
            }
    }

    @Test
    fun screenAndViewModelFilesHoldNoOtherTypes() {
        val screenFiles = files.filter { it.isInScreenPackage() }
        screenFiles
            .filter { it.name.endsWith("Screen") }
            .assertTrue { it.topLevelTypeNames().isEmpty() }
        screenFiles
            .filter { it.name.endsWith("ViewModel") }
            .assertTrue { file -> file.topLevelTypeNames() == listOf(file.name) }
    }

    /**
     * If a destination handled an event, the ViewModel would need a no-op branch for it, and a new
     * event could get lost. A destination that never names its event type cannot handle one.
     */
    @Test
    fun destinationsNeverHandleEvents() {
        files
            .filter { it.isInScreenPackage() && it.name.endsWith("Destination") }
            .assertTrue { destination ->
                val event = destination.name.removeSuffix("Destination") + "Event"
                !Regex("""\b$event\b""").containsMatchIn(destination.text)
            }
    }

    /** Comments may name the controller; only code counts. */
    @Test
    fun onlyUiCommonDrawsSnackbarsAndOnlyDestinationsShowMessages() {
        val outsideCommon = files.filter { !it.packageName().isIn("$UI.common") }
        outsideCommon.assertTrue { file ->
            file.imports.none { import ->
                SNACKBAR_PACKAGES.any { import.name.startsWith("$it.Snackbar") || (import.isWildcard && import.name == it) }
            }
        }
        outsideCommon
            .filter { !it.packageName().isIn(APP) }
            .filter { Regex("""\bSnackbarController\b""").containsMatchIn(it.text.replace(COMMENTS, "")) }
            .assertTrue { it.name.endsWith("Destination") }
    }

    private fun assertLayerImportsOnly(
        layer: String,
        allowed: List<String>,
    ) {
        files
            .filter { it.packageName().isIn(layer) }
            .assertTrue { file ->
                file.imports
                    .map { it.name }
                    .filter { it.isIn(ROOT) }
                    .all { import -> allowed.any { import.isIn(it) } }
            }
    }

    private fun KoFileDeclaration.packageName() = packagee?.name.orEmpty()

    private fun KoFileDeclaration.isInScreenPackage() = isScreenPackage(packageName())

    private fun KoFileDeclaration.topLevelTypeNames() =
        classes(includeNested = false).map { it.name } +
            interfaces(includeNested = false).map { it.name } +
            objects(includeNested = false).map { it.name }

    private fun String.isContractType() = endsWith("State") || endsWith("Event") || endsWith("Effect")

    private fun KoClassDeclaration.hasAnnotation(simpleName: String) = annotations.any { it.name == simpleName }

    private fun KoClassDeclaration.extends(
        simpleName: String,
        indirect: Boolean = false,
    ) = parents(indirectParents = indirect).any { it.name.substringBefore('<') == simpleName }

    private fun KoClassDeclaration.componentScanPackage(): String? =
        annotations
            .firstOrNull { it.name == "ComponentScan" }
            ?.text
            ?.let { Regex("\"([^\"]+)\"").find(it)?.groupValues?.get(1) }

    private fun KoClassDeclaration.isInScreenPackage() = isScreenPackage(packagee?.name.orEmpty())

    /** `…ui.feature.<feature>.<screen>`, not the feature root, `di` or `resources`. */
    private fun isScreenPackage(name: String): Boolean {
        val rest = name.removePrefix("$FEATURE.").split('.')
        return name.startsWith("$FEATURE.") && rest.size == 2 && rest[1] !in setOf("di", "resources")
    }

    /** Not true for `…dataX` under `…data`. */
    private fun String.isIn(prefix: String) = this == prefix || startsWith("$prefix.")

    private companion object {
        const val ROOT = "com.sauerwein.booktracker"
        const val CORE = "$ROOT.core"
        const val DATA = "$ROOT.data"
        const val UI = "$ROOT.ui"
        const val FEATURE = "$ROOT.ui.feature"
        const val APP = "$ROOT.app"
        val SNACKBAR_PACKAGES = listOf("androidx.compose.material3", "androidx.compose.material")

        val COMMENTS = Regex("""/\*[\s\S]*?\*/|//[^\n]*""")
        val FORBIDDEN_KOIN_IMPORTS =
            listOf(
                "org.koin.dsl",
                "org.koin.ksp",
                "org.koin.core.context.startKoin",
                "org.koin.core.component.KoinComponent",
                "org.koin.core.component.inject",
            )
    }
}
