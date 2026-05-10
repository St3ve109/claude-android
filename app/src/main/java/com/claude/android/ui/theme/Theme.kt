package com.claude.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val ClaudeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val AccentSoftDk = Color(0xFF3A2519)

private val LightColorScheme = lightColorScheme(
    primary = Accent,
    onPrimary = Surface,
    primaryContainer = AccentSoft,
    onPrimaryContainer = AccentInk,
    secondary = Ink2,
    onSecondary = Surface,
    background = Bg,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = Bg2,
    onSurfaceVariant = Ink2,
    outline = Color(0x14_1F1D1A),
    outlineVariant = Color(0x22_1F1D1A),
    scrim = Color(0x5C_141209),
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = SurfaceDark,
    primaryContainer = AccentSoftDk,
    onPrimaryContainer = AccentInkDk,
    secondary = Ink2Dark,
    onSecondary = SurfaceDark,
    background = BgDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = Bg2Dark,
    onSurfaceVariant = Ink2Dark,
    outline = Color(0x14_F1ECE2),
    outlineVariant = Color(0x22_F1ECE2),
    scrim = Color(0x5C_141209),
)

data class ClaudeColors(
    val bg: Color,
    val bg2: Color,
    val surface: Color,
    val ink: Color,
    val ink2: Color,
    val muted: Color,
    val muted2: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentInk: Color,
    val swSage: Color, val swSageInk: Color,
    val swSand: Color, val swSandInk: Color,
    val swStone: Color, val swStoneInk: Color,
    val isDark: Boolean,
)

val LocalClaudeColors = compositionLocalOf {
    ClaudeColors(
        bg = Bg, bg2 = Bg2, surface = Surface, ink = Ink, ink2 = Ink2,
        muted = Muted, muted2 = Muted2, accent = Accent, accentSoft = AccentSoft,
        accentInk = AccentInk, swSage = SwSage, swSageInk = SwSageInk,
        swSand = SwSand, swSandInk = SwSandInk, swStone = SwStone, swStoneInk = SwStoneInk,
        isDark = false,
    )
}

@Composable
fun ClaudeTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val palette = if (darkTheme) ClaudeColors(
        bg = BgDark, bg2 = Bg2Dark, surface = SurfaceDark, ink = InkDark, ink2 = Ink2Dark,
        muted = MutedDark, muted2 = Muted2Dark, accent = AccentDark,
        accentSoft = AccentSoftDk, accentInk = AccentInkDk,
        swSage = SwSageDk, swSageInk = SwSageInkDk,
        swSand = SwSandDk, swSandInk = SwSandInkDk,
        swStone = SwStoneDk, swStoneInk = SwStoneInkDk,
        isDark = true,
    ) else ClaudeColors(
        bg = Bg, bg2 = Bg2, surface = Surface, ink = Ink, ink2 = Ink2,
        muted = Muted, muted2 = Muted2, accent = Accent, accentSoft = AccentSoft,
        accentInk = AccentInk, swSage = SwSage, swSageInk = SwSageInk,
        swSand = SwSand, swSandInk = SwSandInk, swStone = SwStone, swStoneInk = SwStoneInk,
        isDark = false,
    )
    CompositionLocalProvider(LocalClaudeColors provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = ClaudeTypography,
            shapes = ClaudeShapes,
            content = content,
        )
    }
}
