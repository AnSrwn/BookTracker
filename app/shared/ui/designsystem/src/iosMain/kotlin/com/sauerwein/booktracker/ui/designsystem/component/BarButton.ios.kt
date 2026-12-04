package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.loading
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.cValue
import org.jetbrains.compose.resources.stringResource
import platform.Foundation.NSOperatingSystemVersion
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UIButtonConfiguration
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIImageSymbolConfiguration
import platform.UIKit.UIImageSymbolWeightSemibold
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.setAccessibilityLabel
import platform.UIKit.setAccessibilityValue

// The size of the symbols in native iOS bar buttons
private const val SYMBOL_POINT_SIZE = 17.0

@OptIn(ExperimentalForeignApi::class)
private val hasLiquidGlass: Boolean by lazy {
    NSProcessInfo.processInfo.isOperatingSystemAtLeastVersion(
        cValue<NSOperatingSystemVersion> { majorVersion = 26 },
    )
}

@Composable
internal actual fun BarButton(
    icon: IconToken,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    loading: Boolean,
) {
    if (hasLiquidGlass) {
        GlassBarButton(icon, label, onClick, enabled, loading)
    } else {
        IconActionButton(icon, label, onClick, enabled = enabled, loading = loading)
    }
}

// The overlay puts the native view above the Compose canvas, so the glass refracts the screen
// behind it. Native accessibility lets VoiceOver read the UIKit button.
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun GlassBarButton(
    icon: IconToken,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    loading: Boolean,
) {
    val click = rememberUpdatedState(guardedClick(loading, onClick))
    val tint = BookTrackerTheme.colors.onSurface.toUIColor()
    val dark = BookTrackerTheme.isDark
    val busy = stringResource(Res.string.loading)
    // Native iOS bars keep glass buttons further from the screen edge than Material does
    Box(Modifier.padding(horizontal = Spacing.xs).size(Sizes.touchTarget), contentAlignment = Alignment.Center) {
        UIKitView(
            factory = {
                UIButton.buttonWithConfiguration(
                    UIButtonConfiguration.glassButtonConfiguration(),
                    primaryAction = UIAction.actionWithHandler { click.value() },
                )
            },
            modifier = Modifier.size(Sizes.barButton),
            update = { button ->
                button.configuration =
                    UIButtonConfiguration.glassButtonConfiguration().apply {
                        setImage(UIImage.systemImageNamed(icon.symbol))
                        setPreferredSymbolConfigurationForImage(
                            UIImageSymbolConfiguration.configurationWithPointSize(
                                SYMBOL_POINT_SIZE,
                                UIImageSymbolWeightSemibold,
                            ),
                        )
                        setBaseForegroundColor(tint)
                        setShowsActivityIndicator(loading)
                    }
                button.enabled = enabled
                button.overrideUserInterfaceStyle =
                    if (dark) UIUserInterfaceStyle.UIUserInterfaceStyleDark else UIUserInterfaceStyle.UIUserInterfaceStyleLight
                button.setAccessibilityLabel(label)
                button.setAccessibilityValue(if (loading) busy else null)
            },
            properties = UIKitInteropProperties(isNativeAccessibilityEnabled = true, placedAsOverlay = true),
        )
    }
}

private fun Color.toUIColor(): UIColor =
    UIColor.colorWithRed(red.toDouble(), green = green.toDouble(), blue = blue.toDouble(), alpha = alpha.toDouble())
