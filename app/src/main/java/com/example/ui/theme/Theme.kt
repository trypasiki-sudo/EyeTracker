package com.example.ui.theme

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

private val DarkColorScheme =
  darkColorScheme(
    primary = PrimaryBlue,
    secondary = AccentEmerald,
    tertiary = AccentBlue,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onPrimary = Color.White,
    onSecondary = BackgroundDark,
    onTertiary = BackgroundDark,
    onBackground = TextDark,
    onSurface = TextDark,
    onSurfaceVariant = TextDark,
    outline = BorderDark
  )

private val LightColorScheme = DarkColorScheme // Force dark theme for this specific design

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false, // Disable dynamic colors to enforce the specific theme
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme // Always use the dark color scheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
