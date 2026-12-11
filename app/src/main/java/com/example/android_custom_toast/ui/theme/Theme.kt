package com.example.android_custom_toast.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F3A34),
    onPrimary = Color(0xFFF7F4EE),
    primaryContainer = Color(0xFFD5E4DC),
    onPrimaryContainer = Color(0xFF0E241F),
    secondary = Color(0xFF8C4A2F),
    onSecondary = Color(0xFFFFF8F4),
    background = Color(0xFFF3F0E8),
    onBackground = Color(0xFF1C1B19),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF1C1B19),
    surfaceVariant = Color(0xFFE7E1D6),
    onSurfaceVariant = Color(0xFF554F46),
    outline = Color(0xFFD0C9BC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD5E4DC),
    onPrimary = Color(0xFF0E241F),
    primaryContainer = Color(0xFF24463E),
    onPrimaryContainer = Color(0xFFD5E4DC),
    secondary = Color(0xFFE7B79A),
    onSecondary = Color(0xFF3F2214),
    background = Color(0xFF141311),
    onBackground = Color(0xFFE8E4DC),
    surface = Color(0xFF1E1C19),
    onSurface = Color(0xFFE8E4DC),
    surfaceVariant = Color(0xFF3A3631),
    onSurfaceVariant = Color(0xFFCBC4B8),
    outline = Color(0xFF4A453E),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
)

@Composable
fun CustomToastTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
