package com.starboyzind.hazripro.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.starboyzind.hazripro.data.model.ThemeMode

@Immutable
data class HazriLayeredColors(
    val outerBackground: Color,
    val dashboardContainer: Color,
    val nestedCard: Color,
    val innerTile: Color,
    val borderSubtle: Color,
    val accentPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val LocalHazriColors = staticCompositionLocalOf {
    HazriLayeredColors(
        outerBackground = Color.Black,
        dashboardContainer = Color(0xFF0A0A0A),
        nestedCard = Color(0xFF111111),
        innerTile = Color(0xFF1A1A1A),
        borderSubtle = Color(0xFF262626),
        accentPrimary = Color(0xFF22C55E),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8)
    )
}

private val PitchBlackColorScheme = darkColorScheme(
    primary = Color(0xFF22C55E),
    onPrimary = Color.Black,
    secondary = Color(0xFF3B82F6),
    onSecondary = Color.White,
    background = Color(0xFF000000),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF111111),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF2A2A2A)
)

private val CrispWhiteColorScheme = lightColorScheme(
    primary = Color(0xFF16A34A),
    onPrimary = Color.White,
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF4F5F7),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE8EAEE),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFE2E8F0)
)

@Composable
fun HazriProTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val colorScheme = when (themeMode) {
        ThemeMode.PITCH_BLACK -> PitchBlackColorScheme
        ThemeMode.CRISP_WHITE -> CrispWhiteColorScheme
        ThemeMode.DYNAMIC_COLOR -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (systemDark) PitchBlackColorScheme else CrispWhiteColorScheme
            }
        }
    }

    val layeredColors = when (themeMode) {
        ThemeMode.PITCH_BLACK -> HazriLayeredColors(
            outerBackground = Color(0xFF000000),
            dashboardContainer = Color(0xFF080808),
            nestedCard = Color(0xFF111111),
            innerTile = Color(0xFF1A1A1A),
            borderSubtle = Color(0xFF242424),
            accentPrimary = Color(0xFF22C55E),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8)
        )
        ThemeMode.CRISP_WHITE -> HazriLayeredColors(
            outerBackground = Color(0xFFFFFFFF),
            dashboardContainer = Color(0xFFF9FAFB),
            nestedCard = Color(0xFFF4F5F7),
            innerTile = Color(0xFFFFFFFF),
            borderSubtle = Color(0xFFE2E8F0),
            accentPrimary = Color(0xFF16A34A),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF64748B)
        )
        ThemeMode.DYNAMIC_COLOR -> HazriLayeredColors(
            outerBackground = colorScheme.background,
            dashboardContainer = colorScheme.surface,
            nestedCard = colorScheme.surfaceContainerHigh,
            innerTile = colorScheme.surfaceContainerHighest,
            borderSubtle = colorScheme.outlineVariant,
            accentPrimary = colorScheme.primary,
            textPrimary = colorScheme.onSurface,
            textSecondary = colorScheme.onSurfaceVariant
        )
    }

    CompositionLocalProvider(LocalHazriColors provides layeredColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
