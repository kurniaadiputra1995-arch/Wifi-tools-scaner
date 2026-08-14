package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF0F3647),
    onPrimaryContainer = NeonCyan,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFF93C5FD),
    tertiary = EmeraldMatrix,
    onTertiary = Color.Black,
    background = CyberBackgroundDark,
    onBackground = LightTextPrimary,
    surface = CyberSurfaceDark,
    onSurface = LightTextPrimary,
    surfaceVariant = CyberSurfaceVariantDark,
    onSurfaceVariant = TitaniumText,
    outline = CyberCardBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E40AF),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = CyberBackgroundLight,
    onBackground = DarkTextPrimary,
    surface = CyberSurfaceLight,
    onSurface = DarkTextPrimary,
    surfaceVariant = CyberSurfaceVariantLight,
    onSurfaceVariant = Color(0xFF475569),
    outline = CyberCardBorderLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
