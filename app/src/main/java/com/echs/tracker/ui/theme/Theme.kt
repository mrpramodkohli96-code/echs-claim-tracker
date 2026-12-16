package com.echs.tracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val SafeGreen = Color(0xFF10B981)
val CautionAmber = Color(0xFFF59E0B)
val SkyAccent = Color(0xFF0EA5E9)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ForgeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(28.dp)
)

val LocalThemeConfig = staticCompositionLocalOf { ThemeConfig() }

val ColorScheme.isLight: Boolean
    get() = (0.299f * background.red + 0.587f * background.green + 0.114f * background.blue) > 0.5f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EchsTheme(
    config: ThemeConfig,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = remember(config) {
        McuColorSchemeFactory.buildColorScheme(context, config)
    }

    val view = LocalView.current
    val lightBars = colorScheme.isLight
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = lightBars
                    isAppearanceLightNavigationBars = lightBars
                }
            }
        }
    }

    CompositionLocalProvider(LocalThemeConfig provides config) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = ForgeShapes,
            typography = forgeTypography(),
            content = content
        )
    }
}
