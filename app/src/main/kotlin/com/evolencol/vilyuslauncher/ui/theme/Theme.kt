package com.evolencol.vilyuslauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Authentic iOS 27 System Colors
object IosColors {
    val Blue = Color(0xFF0A84FF)
    val BlueLight = Color(0xFF007AFF)
    val Green = Color(0xFF30D158)
    val Indigo = Color(0xFF5E5CE6)
    val Orange = Color(0xFFFF9F0A)
    val Pink = Color(0xFFFF375F)
    val Purple = Color(0xFFBF5AF2)
    val Red = Color(0xFFFF453A)
    val Teal = Color(0xFF64D2FF)
    val Cyan = Color(0xFF5AC8FA)
    val Yellow = Color(0xFFFFD60A)
    val Mint = Color(0xFF00C7BE)
    val Gray = Color(0xFF8E8E93)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkElevated = Color(0xFF2C2C2E)
    val DarkGroup = Color(0xFF141416)
    val LightGroup = Color(0xFFF2F2F7)
    val LightSurface = Color(0xFFFFFFFF)
}

@Immutable
data class LiquidGlassConfig(
    /** 0f = ultraclear glass, 1f = fully tinted frosted glass (iOS 27 Liquid Glass Slider) */
    val clarityToTint: Float = 0.35f,
    val isDark: Boolean = true,
    val tintColor: Color = IosColors.Blue,
    val tintEnabled: Boolean = false
)

val LocalLiquidGlass = staticCompositionLocalOf { LiquidGlassConfig() }

private val DarkScheme = darkColorScheme(
    primary = IosColors.Blue,
    secondary = IosColors.Teal,
    tertiary = IosColors.Purple,
    background = Color(0xFF000000),
    surface = IosColors.DarkSurface,
    surfaceVariant = IosColors.DarkElevated,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFEBEBF5).copy(alpha = 0.65f)
)

private val LightScheme = lightColorScheme(
    primary = IosColors.BlueLight,
    secondary = IosColors.Cyan,
    tertiary = IosColors.Indigo,
    background = IosColors.LightGroup,
    surface = IosColors.LightSurface,
    surfaceVariant = Color(0xFFE5E5EA),
    onPrimary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
    onSurfaceVariant = Color(0xFF3C3C43).copy(alpha = 0.65f)
)

@Composable
fun VilyusLauncherTheme(
    darkTheme: Boolean = true,
    liquidGlass: LiquidGlassConfig = LiquidGlassConfig(isDark = darkTheme),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLiquidGlass provides liquidGlass) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = VilyusTypography,
            content = content
        )
    }
}
