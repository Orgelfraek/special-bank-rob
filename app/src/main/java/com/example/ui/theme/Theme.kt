package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val HeistColorScheme = darkColorScheme(
  primary = HeistPrimary,
  secondary = HeistSecondary,
  tertiary = HeistTertiary,
  background = HeistBackground,
  surface = HeistSurface,
  surfaceVariant = HeistSurfaceVariant,
  error = HeistError,
  onPrimary = OnHeistPrimary,
  onSecondary = OnHeistSecondary,
  onBackground = OnHeistBackground,
  onSurface = OnHeistSurface
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark Theme for Heist Game atmosphere!
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  // Use our gorgeous heist color scheme
  val colorScheme = HeistColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
