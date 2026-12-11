package com.shazaya.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

const val THEME_SYSTEM = 0
const val THEME_LIGHT = 1
const val THEME_DARK = 2

private val AmoledDarkScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    primaryContainer = PurpleDark,
    onPrimaryContainer = PurpleLight,
    secondary = CyanAccent,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003840),
    onSecondaryContainer = CyanAccent,
    tertiary = PurpleLight,
    background = AmoledBlack,
    onBackground = Color(0xFFEDE9F7),
    surface = AmoledBlack,
    onSurface = Color(0xFFEDE9F7),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB7B0CC),
    outline = DarkOutline,
    error = ErrorRed,
    onError = Color.Black
)

private val ElegantLightScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7DBFF),
    onPrimaryContainer = Color(0xFF2C1170),
    secondary = Color(0xFF008C9E),
    onSecondary = Color.White,
    tertiary = PurpleDark,
    background = LightBackground,
    onBackground = Color(0xFF1C1A24),
    surface = LightSurface,
    onSurface = Color(0xFF1C1A24),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF4A4458),
    outline = LightOutline,
    error = Color(0xFFB3261E),
    onError = Color.White
)

@Composable
fun ShazayaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: Int = THEME_SYSTEM,
    useDynamicColors: Boolean = true,
    content: @Composable () -> Unit
) {
    val resolvedDark = when (themeMode) {
        THEME_DARK -> true
        THEME_LIGHT -> false
        else -> darkTheme
    }

    val colorScheme = when {
        useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (resolvedDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        resolvedDark -> AmoledDarkScheme
        else -> ElegantLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShazayaTypography,
        content = content
    )
}
