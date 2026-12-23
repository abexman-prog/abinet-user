package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AccentPreset
import com.example.data.model.ThemeMode

data class AbigramExtendedColors(
  val isDark: Boolean,
  val sidebar: Color,
  val border: Color,
  val placeholder: Color,
  val likeActive: Color,
  val favoriteActive: Color,
  val onlineGreen: Color,
  val danger: Color,
)

private val LocalAbigramColors =
  staticCompositionLocalOf {
    AbigramExtendedColors(
      isDark = false,
      sidebar = LightSidebar,
      border = LightBorder,
      placeholder = LightPlaceholder,
      likeActive = LikeActiveRed,
      favoriteActive = FavoriteActiveGold,
      onlineGreen = StatusOnlineGreen,
      danger = StatusDangerRed,
    )
  }

object AbigramThemeExtras {
  val colors: AbigramExtendedColors
    @Composable @ReadOnlyComposable get() = LocalAbigramColors.current
}

private val AbigramShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AbigramTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  accentPreset: AccentPreset = AccentPreset.DEFAULT,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> systemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val primary = accentPreset.primaryColor()
  val primaryContainer = accentPreset.containerColor(isDark)

  val colorScheme =
    if (isDark) {
      darkColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primaryContainer,
        onPrimaryContainer = DarkForeground,
        secondary = DarkSecondary,
        onSecondary = DarkSecondaryForeground,
        secondaryContainer = DarkAccentSurface,
        onSecondaryContainer = DarkForeground,
        background = DarkBackground,
        onBackground = DarkForeground,
        surface = DarkSurface,
        onSurface = DarkForeground,
        surfaceVariant = DarkSecondary,
        onSurfaceVariant = DarkMuted,
        outline = DarkBorder,
        outlineVariant = DarkBorder,
        error = StatusDangerRed,
        onError = Color.White,
      )
    } else {
      lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primaryContainer,
        onPrimaryContainer = LightForeground,
        secondary = LightSecondary,
        onSecondary = LightSecondaryForeground,
        secondaryContainer = LightAccentSurface,
        onSecondaryContainer = LightForeground,
        background = LightBackground,
        onBackground = LightForeground,
        surface = LightSurface,
        onSurface = LightForeground,
        surfaceVariant = LightSecondary,
        onSurfaceVariant = LightMuted,
        outline = LightBorder,
        outlineVariant = LightBorder,
        error = StatusDangerRed,
        onError = Color.White,
      )
    }

  val extended =
    AbigramExtendedColors(
      isDark = isDark,
      sidebar = if (isDark) DarkSidebar else LightSidebar,
      border = if (isDark) DarkBorder else LightBorder,
      placeholder = if (isDark) DarkPlaceholder else LightPlaceholder,
      likeActive = LikeActiveRed,
      favoriteActive = FavoriteActiveGold,
      onlineGreen = StatusOnlineGreen,
      danger = StatusDangerRed,
    )

  CompositionLocalProvider(LocalAbigramColors provides extended) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AbigramTypography,
      shapes = AbigramShapes,
      content = content,
    )
  }
}
