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
    primary = PantoneUltramarine,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2F4574),
    onPrimaryContainer = Color(0xFFD6E2FF),
    secondary = PantoneIslandParadise,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF004F53),
    onSecondaryContainer = PantoneIslandParadise,
    tertiary = PantoneIslandParadise,
    onTertiary = Color.Black,
    background = Color.Transparent,
    surface = DarkSurface,
    onBackground = Color(0xFFE2E2E9),
    onSurface = Color(0xFFE2E2E9)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PantoneUltramarine,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5EEFF),
    onPrimaryContainer = PantoneUltramarine,
    secondary = PantoneIslandParadise,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFFE0F7F8),
    onSecondaryContainer = Color(0xFF00373A),
    tertiary = PantoneUltramarine,
    onTertiary = Color.White,
    background = Color.Transparent,
    surface = LightSurface,
    onBackground = Color(0xFF191C20),
    onSurface = Color(0xFF191C20)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  // Disable dynamic color by default to preserve the brand's unique Pantone identity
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
