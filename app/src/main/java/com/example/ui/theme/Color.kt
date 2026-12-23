package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.AccentPreset
import com.example.data.model.QuoteTheme

// Light palette (Warm Stone)
val LightBackground = Color(0xFFF7F6F3)
val LightSurface = Color(0xFFFFFFFF)
val LightSidebar = Color(0xFFF2F0EC)
val LightBorder = Color(0xFFE5E2DC)
val LightForeground = Color(0xFF181715)
val LightMuted = Color(0xFF66625A)
val LightPlaceholder = Color(0xFF948F86)
val LightSecondary = Color(0xFFEBE8E2)
val LightSecondaryForeground = Color(0xFF272522)
val LightAccentSurface = Color(0xFFF3E4E0)

// Dark palette (Charcoal)
val DarkBackground = Color(0xFF111110)
val DarkSurface = Color(0xFF191917)
val DarkSidebar = Color(0xFF141412)
val DarkBorder = Color(0xFF2A2926)
val DarkForeground = Color(0xFFF2F0EC)
val DarkMuted = Color(0xFFA09B92)
val DarkPlaceholder = Color(0xFF706B63)
val DarkSecondary = Color(0xFF262522)
val DarkSecondaryForeground = Color(0xFFEAE7E1)
val DarkAccentSurface = Color(0xFF31211D)

// Semantic / Accent presets
val AccentTerracotta = Color(0xFFD94E34)
val AccentOcean = Color(0xFF2563EB)
val AccentEmerald = Color(0xFF0F766E)
val AccentAmber = Color(0xFFB45309)

val LikeActiveRed = Color(0xFFEF4444)
val FavoriteActiveGold = Color(0xFFF59E0B)
val StatusOnlineGreen = Color(0xFF16A34A)
val StatusDangerRed = Color(0xFFDC2626)

fun AccentPreset.primaryColor(): Color =
  when (this) {
    AccentPreset.DEFAULT,
    AccentPreset.TERRACOTTA -> AccentTerracotta
    AccentPreset.OCEAN -> AccentOcean
    AccentPreset.EMERALD -> AccentEmerald
    AccentPreset.AMBER -> AccentAmber
  }

fun AccentPreset.containerColor(isDark: Boolean): Color =
  when (this) {
    AccentPreset.DEFAULT,
    AccentPreset.TERRACOTTA -> if (isDark) Color(0xFF36211C) else Color(0xFFF8E6E2)
    AccentPreset.OCEAN -> if (isDark) Color(0xFF1A2640) else Color(0xFFE3ECFD)
    AccentPreset.EMERALD -> if (isDark) Color(0xFF142E2B) else Color(0xFFDDF1EE)
    AccentPreset.AMBER -> if (isDark) Color(0xFF332613) else Color(0xFFF7EBD9)
  }

fun QuoteTheme.gradientColors(): List<Color> =
  when (this) {
    QuoteTheme.WARM -> listOf(Color(0xFF27211D), Color(0xFF4E3424), Color(0xFF7D4F32))
    QuoteTheme.SLATE -> listOf(Color(0xFF161D24), Color(0xFF243342), Color(0xFF374E63))
    QuoteTheme.SAGE -> listOf(Color(0xFF18231E), Color(0xFF273E34), Color(0xFF3B5F4F))
    QuoteTheme.AMBER -> listOf(Color(0xFF292014), Color(0xFF59411B), Color(0xFF8A6426))
  }
