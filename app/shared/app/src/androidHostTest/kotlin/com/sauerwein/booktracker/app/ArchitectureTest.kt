package com.sauerwein.booktracker.app

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.Test

/**
 * Rules of ADR-002, ADR-003, ADR-007 and ADR-008 that the compiler does not check. Konsist reads the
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

    /** Showing a page belongs to the UI; data only builds the login URL and checks the redirect. */
    @Test
    fun theDataLayerHasNoUiCode() {
        files
            .filter { it.packageName().isIn(DATA) }
            .assertTrue { file -> file.imports.none { import -> UI_PLATFORM_PACKAGES.any { import.name.isIn(it) } } }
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

    /** Like the backend: one class per use case, named `XUseCase`, in its own file in `core.<area>.usecases`. */
    @Test
    fun everyUseCaseHasItsOwnFileInAUseCasesPackage() {
        files
            .filter { file ->
                val classes = file.classes(includeNested = false)
                val holdsUseCase = classes.any { it.name.endsWith("UseCase") || it.hasAnnotation("Factory") }

                file.packageName().isIn(CORE) && (holdsUseCase || file.packageName().endsWith(".usecases"))
            }.assertTrue { file ->
                val classes = file.classes(includeNested = false)

                classes.size == 1 &&
                    classes.single().name.endsWith("UseCase") &&
                    classes.single().name == file.name &&
                    file.packageName().endsWith(".usecases")
            }
    }

    /** Like the backend: the area package shows the repository, its models lie in `core.<area>.models`. */
    @Test
    fun coreKeepsModelsApartFromRepositories() {
        val coreFiles = files.filter { it.packageName().isIn(CORE) }

        coreFiles
            .filter { it.isInCoreAreaPackage() }
            .assertTrue { file ->
                file.classes(includeNested = false).isEmpty() &&
                    file.objects(includeNested = false).isEmpty() &&
                    file.interfaces(includeNested = false).all { it.name.endsWith("Repository") }
            }
        coreFiles
            .filter { it.packageName().endsWith(".models") }
            .assertTrue { file -> file.topLevelTypeNames().none { it.endsWith("Repository") || it.endsWith("UseCase") } }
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
    fun onlyDestinationsShowMessages() {
        files
            .filter { !it.packageName().isIn("$UI.common") && !it.packageName().isIn(APP) }
            .filter { Regex("""\bSnackbarController\b""").containsMatchIn(it.text.replace(COMMENTS, "")) }
            .assertTrue { it.name.endsWith("Destination") }
    }

    /** ADR-008: screens draw only design system components, so a part changes in one place. */
    @Test
    fun onlyTheDesignSystemUsesMaterial() {
        outsideDesignSystem().assertTrue { file ->
            // Code text, not only imports, so a fully qualified call counts too
            MATERIAL_PACKAGES.none { file.text.replace(COMMENTS, "").contains("$it.") }
        }
    }

    /** ADR-008: sizes and spacing come from the design system tokens. Comments may show a size. */
    @Test
    fun onlyTheDesignSystemWritesSizes() {
        outsideDesignSystem().assertTrue { file ->
            file.imports.none { it.name in UNIT_IMPORTS } && !UNIT_LITERAL.containsMatchIn(file.text.replace(COMMENTS, ""))
        }
    }

    /** ADR-008: colors, fonts and shapes come from the theme; text, fields and pictures from its components. */
    @Test
    fun onlyTheDesignSystemDefinesStyles() {
        outsideDesignSystem().assertTrue { file ->
            file.imports.none { import -> import.name in STYLE_IMPORTS || import.name.isIn(SHAPE_PACKAGE) }
        }
    }

    /** ADR-008: a tap outside an input field closes the keyboard; ScreenScaffold does it for the whole screen. */
    @Test
    fun inputFieldsHideTheKeyboardOnTapOutside() {
        outsideDesignSystem()
            .filter { INPUT_FIELD_CALL.containsMatchIn(it.text.replace(COMMENTS, "")) }
            .assertTrue { KEYBOARD_DISMISS_CALL.containsMatchIn(it.text.replace(COMMENTS, "")) }
    }

    /**
     * Every design system component and every screen can be seen in Android Studio without running
     * the app. A preview counts only if it calls the part itself, not through a helper.
     */
    @Test
    fun everyComponentAndScreenHasAPreview() {
        files
            .filter { it.isPreviewedUiFile() }
            .assertTrue { file ->
                val functions = file.functions(includeNested = false, includeLocal = false)
                val previewCode = functions.filter { it.isPreview() }.joinToString("\n") { it.text }
                functions
                    .filter { it.needsPreview(file) }
                    .all { Regex("""\b${it.name}\s*[({]""").containsMatchIn(previewCode) }
            }
    }

    /** Previews stay out of the module's API and always show light and dark. */
    @Test
    fun previewsArePrivateAndShowBothThemes() {
        files
            .flatMap { it.functions(includeNested = false, includeLocal = false) }
            .filter { it.isPreview() }
            .assertTrue { it.hasPrivateModifier && it.annotations.any { annotation -> annotation.name == THEME_PREVIEWS } }
    }

    private fun KoFileDeclaration.isPreviewedUiFile(): Boolean {
        val pkg = packageName()
        val component = pkg.isIn(DESIGN_SYSTEM) && NOT_PREVIEWED_DESIGN_SYSTEM_PACKAGES.none { pkg.isIn(it) }
        return component || (isInScreenPackage() && name.endsWith("Screen"))
    }

    private fun KoFunctionDeclaration.isPreview() = annotations.any { it.name in PREVIEW_ANNOTATIONS }

    // Screens are internal; in the design system every public composable whose name starts upper case is a part
    private fun KoFunctionDeclaration.needsPreview(file: KoFileDeclaration): Boolean {
        if (!annotations.any { it.name == "Composable" } || isPreview()) return false
        return if (file.packageName().isIn(DESIGN_SYSTEM)) {
            !hasPrivateModifier && !hasInternalModifier && name.first().isUpperCase()
        } else {
            name == file.name
        }
    }

    // Inside means package and path both, so a file in another module cannot opt out by declaring a design system package
    private fun outsideDesignSystem() = files.filter { !(it.packageName().isIn(DESIGN_SYSTEM) && DESIGN_SYSTEM_PATH in it.path) }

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

    /** `core.<area>` itself, not `di` or the packages below an area. */
    private fun KoFileDeclaration.isInCoreAreaPackage(): Boolean {
        val area = packageName().removePrefix("$CORE.")
        return packageName().startsWith("$CORE.") && '.' !in area && area != "di"
    }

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
        const val DESIGN_SYSTEM = "$ROOT.ui.designsystem"
        val NOT_PREVIEWED_DESIGN_SYSTEM_PACKAGES = listOf("$DESIGN_SYSTEM.theme", "$DESIGN_SYSTEM.preview", "$DESIGN_SYSTEM.resources")
        const val THEME_PREVIEWS = "ThemePreviews"
        val PREVIEW_ANNOTATIONS = setOf("Preview", THEME_PREVIEWS)
        val UI_PLATFORM_PACKAGES =
            listOf(
                "androidx.activity",
                "androidx.browser",
                "androidx.compose",
                "androidx.lifecycle",
                "platform.UIKit",
                "platform.AuthenticationServices",
            )
        val MATERIAL_PACKAGES = listOf("androidx.compose.material3", "androidx.compose.material")
        const val DESIGN_SYSTEM_PATH = "/shared/ui/designsystem/"
        val UNIT_IMPORTS =
            setOf(
                "androidx.compose.ui.unit.dp",
                "androidx.compose.ui.unit.sp",
                "androidx.compose.ui.unit.em",
                "androidx.compose.ui.unit.Dp",
                "androidx.compose.ui.unit.TextUnit",
                "androidx.compose.ui.unit.TextUnitType",
            )
        val UNIT_LITERAL = Regex("""\.(dp|sp|em)\b""")
        const val SHAPE_PACKAGE = "androidx.compose.foundation.shape"
        val STYLE_IMPORTS =
            setOf(
                "androidx.compose.ui.text.TextStyle",
                "androidx.compose.ui.text.font.FontFamily",
                "androidx.compose.ui.text.font.FontWeight",
                "androidx.compose.ui.graphics.Color",
                "androidx.compose.ui.graphics.Shape",
                "androidx.compose.foundation.text.BasicText",
                "androidx.compose.foundation.text.BasicTextField",
                "androidx.compose.foundation.Image",
                "androidx.compose.foundation.Canvas",
                "androidx.compose.ui.graphics.RectangleShape",
                "androidx.compose.ui.graphics.Brush",
                "androidx.compose.ui.graphics.SolidColor",
            )

        val INPUT_FIELD_CALL = Regex("""\b(InputField|SearchField)\s*\(""")
        val KEYBOARD_DISMISS_CALL = Regex("""\b(ScreenScaffold|hideKeyboardOnTapOutside)\s*\(""")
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
