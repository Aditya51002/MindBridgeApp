package com.example.mindbridgeapp.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.mindbridgeapp.core.designsystem.color.ColorTokens
import com.example.mindbridgeapp.core.designsystem.color.ExtendedColors
import com.example.mindbridgeapp.core.designsystem.shapes.CalmWeekShapesTokens
import com.example.mindbridgeapp.core.designsystem.shapes.LocalCalmWeekShapes
import com.example.mindbridgeapp.core.designsystem.shapes.M3CalmWeekShapes
import com.example.mindbridgeapp.core.designsystem.tokens.CalmWeekSpacing
import com.example.mindbridgeapp.core.designsystem.tokens.LocalCalmWeekSpacing

val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }

private val LightColorScheme = lightColorScheme(
    primary = ColorTokens.PrimaryLight,
    onPrimary = ColorTokens.SurfaceLight,
    primaryContainer = ColorTokens.PrimaryLightVariant,
    onPrimaryContainer = ColorTokens.PrimaryDarkLight,
    secondary = ColorTokens.SecondaryLight,
    onSecondary = ColorTokens.TextPrimaryLight,
    secondaryContainer = ColorTokens.SecondaryLightVariant,
    onSecondaryContainer = ColorTokens.TextPrimaryLight,
    background = ColorTokens.BackgroundLight,
    onBackground = ColorTokens.TextPrimaryLight,
    surface = ColorTokens.SurfaceLight,
    onSurface = ColorTokens.TextPrimaryLight,
    surfaceVariant = ColorTokens.SurfaceVariantLight,
    onSurfaceVariant = ColorTokens.TextSecondaryLight,
    outline = ColorTokens.BorderLight,
    error = ColorTokens.ErrorLight,
    onError = ColorTokens.SurfaceLight
)

private val DarkColorScheme = darkColorScheme(
    primary = ColorTokens.PrimaryDark,
    onPrimary = ColorTokens.BackgroundDark,
    primaryContainer = ColorTokens.SurfaceVariantDark,
    onPrimaryContainer = ColorTokens.TextPrimaryDark,
    secondary = ColorTokens.SecondaryDark,
    onSecondary = ColorTokens.BackgroundDark,
    secondaryContainer = ColorTokens.SurfaceVariantDark,
    onSecondaryContainer = ColorTokens.TextPrimaryDark,
    background = ColorTokens.BackgroundDark,
    onBackground = ColorTokens.TextPrimaryDark,
    surface = ColorTokens.SurfaceDark,
    onSurface = ColorTokens.TextPrimaryDark,
    surfaceVariant = ColorTokens.SurfaceVariantDark,
    onSurfaceVariant = ColorTokens.TextSecondaryDark,
    outline = ColorTokens.BorderDark,
    error = ColorTokens.ErrorDark,
    onError = ColorTokens.BackgroundDark
)

@Composable
fun CalmWeekTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ExtendedColors(
            border = ColorTokens.BorderDark,
            success = ColorTokens.SecondaryDark
        )
    } else {
        ExtendedColors(
            border = ColorTokens.BorderLight,
            success = ColorTokens.SuccessLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalCalmWeekSpacing provides CalmWeekSpacing(),
        LocalCalmWeekShapes provides CalmWeekShapesTokens(),
        LocalExtendedColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalmWeekTypography,
            shapes = M3CalmWeekShapes,
            content = content
        )
    }
}
