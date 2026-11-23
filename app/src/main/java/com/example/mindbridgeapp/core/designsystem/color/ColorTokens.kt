package com.example.mindbridgeapp.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

object ColorTokens {
    // Light Theme Palette
    val PrimaryLight = Color(0xFF8B7CF6)
    val PrimaryDarkLight = Color(0xFF6957D9)
    val PrimaryLightVariant = Color(0xFFEAE6FF)
    val SecondaryLight = Color(0xFF79C9B5)
    val SecondaryLightVariant = Color(0xFFDDF5EC)
    val BackgroundLight = Color(0xFFF8F7FC)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceVariantLight = Color(0xFFF0EEF7)
    val TextPrimaryLight = Color(0xFF252238)
    val TextSecondaryLight = Color(0xFF77748B)
    val BorderLight = Color(0xFFE6E2EF)
    val ErrorLight = Color(0xFFD95765)
    val WarningLight = Color(0xFFE9A64B)
    val SuccessLight = Color(0xFF4B9C7B)

    // Dark Theme Palette
    val BackgroundDark = Color(0xFF151421)
    val SurfaceDark = Color(0xFF211F30)
    val SurfaceVariantDark = Color(0xFF302D42)
    val PrimaryDark = Color(0xFFA69AFF)
    val SecondaryDark = Color(0xFF88D9C0)
    val TextPrimaryDark = Color(0xFFF5F3FC)
    val TextSecondaryDark = Color(0xFFB5B0C7)
    val BorderDark = Color(0xFF403C53)
    val ErrorDark = Color(0xFFE57373)

    // Stress Level Indicators
    val StressLow = Color(0xFF4B9C7B)
    val StressModerate = Color(0xFFE9B949)
    val StressElevated = Color(0xFFE98B4A)
    val StressHigh = Color(0xFFD95765)
}

@Immutable
data class ExtendedColors(
    val stressLow: Color = ColorTokens.StressLow,
    val stressModerate: Color = ColorTokens.StressModerate,
    val stressElevated: Color = ColorTokens.StressElevated,
    val stressHigh: Color = ColorTokens.StressHigh,
    val border: Color = ColorTokens.BorderLight,
    val success: Color = ColorTokens.SuccessLight,
    val warning: Color = ColorTokens.WarningLight
)
