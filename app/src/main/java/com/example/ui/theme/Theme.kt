package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalThemeIsDark = staticCompositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),        // Blue 500
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A), // Dark blue container
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF94A3B8),      // Slate 500
    onSecondary = Color(0xFF0F172A),
    background = Color(0xFF121212),     // Beautiful deep dark gray
    onBackground = Color(0xFFECECEC),   // Off-white text
    surface = Color(0xFF1E1E1E),        // Elevated dark gray for cards
    onSurface = Color(0xFFECECEC),
    surfaceVariant = Color(0xFF2D2D2D), // Slightly lighter gray for containers/fields
    onSurfaceVariant = Color(0xFFB0B0B0),
    outline = Color(0xFF3C3C3C),        // Gray border
    outlineVariant = Color(0xFF2D2D2D)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),        // Blue 600
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), // Blue 100
    onPrimaryContainer = Color(0xFF1E40AF),
    secondary = Color(0xFF475569),      // Slate 600
    onSecondary = Color.White,
    background = Color(0xFFF8FAFC),     // Slate 50
    onBackground = Color(0xFF0F172A),   // Slate 900
    surface = Color.White,              // Pure white cards
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9), // Slate 100
    onSurfaceVariant = Color(0xFF475569), // Slate 600
    outline = Color(0xFFE2E8F0)         // Slate 200
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled by default to maintain beautiful, brand-accurate premium colors
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as Activity).window
      WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
    }
  }

  CompositionLocalProvider(LocalThemeIsDark provides darkTheme) {
      MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
  }
}
