package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AppTab
import com.example.data.model.MediaPreset
import com.example.data.model.QuoteTheme
import com.example.data.model.SettingsSection
import com.example.ui.theme.AbigramThemeExtras
import com.example.ui.theme.PlayfairDisplay
import com.example.ui.theme.gradientColors
import java.io.File

@Composable
fun AbigramBrandMark(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  val fg = MaterialTheme.colorScheme.onBackground
  val accent = MaterialTheme.colorScheme.primary
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(size * 0.28f))
        .border(2.dp, fg, RoundedCornerShape(size * 0.28f)),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(size * 0.42f)
          .border(1.8.dp, fg, CircleShape)
    )
    Box(
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(top = size * 0.16f, end = size * 0.16f)
          .size(size * 0.17f)
          .background(accent, CircleShape)
    )
  }
}

@Composable
fun AbigramWordmark(
  modifier: Modifier = Modifier,
  fontSizeSp: Int = 22,
  showMark: Boolean = true,
) {
  val accent = MaterialTheme.colorScheme.primary
  val text = buildAnnotatedString {
    append("Abigram")
    withStyle(
      SpanStyle(
        color = accent,
        fontStyle = FontStyle.Italic,
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Bold,
      )
    ) {
      append(".")
    }
  }
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    if (showMark) {
      AbigramBrandMark(size = (fontSizeSp + 4).dp)
      Spacer(Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.titleLarge.copy(fontSize = fontSizeSp.sp),
      color = MaterialTheme.colorScheme.onBackground,
    )
  }
}

@Composable
fun AvatarView(
  initials: String,
  avatarKey: String?,
  customAvatarPath: String?,
  size: Dp,
  modifier: Modifier = Modifier,
  isFounder: Boolean = false,
) {
  val borderColor = AbigramThemeExtras.colors.border
  val bgColor =
    if (isFounder) MaterialTheme.colorScheme.onBackground
    else MaterialTheme.colorScheme.secondary
  val fgColor =
    if (isFounder) MaterialTheme.colorScheme.background
    else MaterialTheme.colorScheme.onSecondary

  val customFile = customAvatarPath?.let { File(it) }?.takeIf { it.exists() }
  val drawableRes = MediaPreset.resolveDrawable(avatarKey)

  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(bgColor)
        .border(1.dp, borderColor, CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    when {
      customFile != null -> {
        AsyncImage(
          model = customFile,
          contentDescription = "$initials avatar",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      drawableRes != null -> {
        Image(
          painter = painterResource(drawableRes),
          contentDescription = "$initials avatar",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      else -> {
        Text(
          text = initials.take(2).uppercase(),
          style = MaterialTheme.typography.labelLarge.copy(fontSize = (size.value * 0.36f).sp),
          color = fgColor,
        )
      }
    }
  }
}

@Composable
fun MediaOrQuoteSurface(
  imageKey: String?,
  imagePath: String?,
  quoteTheme: String?,
  caption: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val customFile = imagePath?.let { File(it) }?.takeIf { it.exists() }
  val drawableRes = MediaPreset.resolveDrawable(imageKey)

  when {
    customFile != null -> {
      AsyncImage(
        model = customFile,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
      )
    }
    drawableRes != null -> {
      Image(
        painter = painterResource(drawableRes),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
      )
    }
    else -> {
      val theme = QuoteTheme.fromKey(quoteTheme)
      Box(
        modifier =
          modifier.background(
            Brush.linearGradient(colors = theme.gradientColors())
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = caption.ifBlank { "Abigram." },
          style =
            MaterialTheme.typography.headlineMedium.copy(
              fontFamily = PlayfairDisplay,
              fontStyle = FontStyle.Italic,
            ),
          color = Color.White,
          textAlign = TextAlign.Center,
          maxLines = 6,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(28.dp),
        )
      }
    }
  }
}

@Composable
fun AbigramTopBar(
  currentTab: AppTab,
  hasPassword: Boolean,
  onLogoClick: () -> Unit,
  onSearchClick: () -> Unit,
  onCreateClick: () -> Unit,
  onOpenSettingsSection: (SettingsSection) -> Unit,
  onLockApp: () -> Unit,
  onLogOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          onClick = onLogoClick,
          color = Color.Transparent,
          modifier = Modifier.testTag("topbar_logo"),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
            AbigramWordmark(fontSizeSp = 20)
            if (currentTab != AppTab.HOME) {
              Text(
                text = "  /  ${currentTab.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onSearchClick,
            modifier = Modifier.testTag("topbar_search_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = "Search users",
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }

          IconButton(
            onClick = onCreateClick,
            modifier = Modifier.testTag("topbar_create_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = "Create post or short",
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }

          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier = Modifier.testTag("topbar_menu_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Menu,
                contentDescription = "Open menu",
                tint = MaterialTheme.colorScheme.onBackground,
              )
            }

            DropdownMenu(
              expanded = menuExpanded,
              onDismissRequest = { menuExpanded = false },
            ) {
              DropdownMenuItem(
                text = { Text("Theme") },
                leadingIcon = { Icon(Icons.Filled.Palette, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onOpenSettingsSection(SettingsSection.THEME)
                },
              )
              DropdownMenuItem(
                text = { Text("Notifications") },
                leadingIcon = { Icon(Icons.Filled.Notifications, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onOpenSettingsSection(SettingsSection.NOTIFICATIONS)
                },
              )
              DropdownMenuItem(
                text = { Text("Device") },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onOpenSettingsSection(SettingsSection.DEVICE)
                },
              )
              DropdownMenuItem(
                text = { Text("Privacy & Security") },
                leadingIcon = { Icon(Icons.Filled.Security, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onOpenSettingsSection(SettingsSection.PRIVACY)
                },
              )
              DropdownMenuItem(
                text = { Text("About & Contact") },
                leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onOpenSettingsSection(SettingsSection.ABOUT)
                },
              )
              HorizontalDivider()
              if (hasPassword) {
                DropdownMenuItem(
                  text = { Text("Lock app") },
                  leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                  onClick = {
                    menuExpanded = false
                    onLockApp()
                  },
                )
              }
              DropdownMenuItem(
                text = { Text("Log out", color = AbigramThemeExtras.colors.danger) },
                leadingIcon = {
                  Icon(
                    Icons.Filled.Logout,
                    contentDescription = null,
                    tint = AbigramThemeExtras.colors.danger,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onLogOut()
                },
              )
            }
          }
        }
      }
      HorizontalDivider(color = AbigramThemeExtras.colors.border)
    }
  }
}

@Composable
fun AbigramBottomBar(
  currentTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
  onCreateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 0.dp,
    modifier = modifier.border(width = 0.5.dp, color = AbigramThemeExtras.colors.border),
  ) {
    NavigationBarItem(
      selected = currentTab == AppTab.HOME,
      onClick = { onSelectTab(AppTab.HOME) },
      icon = {
        Icon(
          if (currentTab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
          contentDescription = "Home",
        )
      },
      label = { Text("Home") },
      colors =
        NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        ),
      modifier = Modifier.testTag("nav_home"),
    )
    NavigationBarItem(
      selected = currentTab == AppTab.SHORTS,
      onClick = { onSelectTab(AppTab.SHORTS) },
      icon = {
        Icon(
          if (currentTab == AppTab.SHORTS) Icons.Filled.PlayArrow else Icons.Outlined.PlayArrow,
          contentDescription = "Shorts",
        )
      },
      label = { Text("Shorts") },
      colors =
        NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        ),
      modifier = Modifier.testTag("nav_shorts"),
    )
    NavigationBarItem(
      selected = false,
      onClick = onCreateClick,
      icon = { Icon(Icons.Filled.Add, contentDescription = "Create") },
      label = { Text("Post") },
      modifier = Modifier.testTag("nav_create"),
    )
    NavigationBarItem(
      selected = currentTab == AppTab.MESSAGES,
      onClick = { onSelectTab(AppTab.MESSAGES) },
      icon = { Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Messages") },
      label = { Text("Chats") },
      colors =
        NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        ),
      modifier = Modifier.testTag("nav_messages"),
    )
    NavigationBarItem(
      selected = currentTab == AppTab.PROFILE || currentTab == AppTab.SETTINGS,
      onClick = { onSelectTab(AppTab.PROFILE) },
      icon = {
        Icon(
          if (currentTab == AppTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
          contentDescription = "Profile",
        )
      },
      label = { Text("Profile") },
      colors =
        NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        ),
      modifier = Modifier.testTag("nav_profile"),
    )
  }
}

@Composable
fun AbigramNavRail(
  currentTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
  onCreateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationRail(
    containerColor = AbigramThemeExtras.colors.sidebar,
    header = {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
      ) {
        AbigramBrandMark(size = 30.dp)
      }
    },
    modifier = modifier.border(width = 0.5.dp, color = AbigramThemeExtras.colors.border),
  ) {
    NavigationRailItem(
      selected = currentTab == AppTab.HOME,
      onClick = { onSelectTab(AppTab.HOME) },
      icon = { Icon(if (currentTab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
      label = { Text("Home") },
    )
    NavigationRailItem(
      selected = currentTab == AppTab.SHORTS,
      onClick = { onSelectTab(AppTab.SHORTS) },
      icon = { Icon(if (currentTab == AppTab.SHORTS) Icons.Filled.PlayArrow else Icons.Outlined.PlayArrow, contentDescription = "Shorts") },
      label = { Text("Shorts") },
    )
    NavigationRailItem(
      selected = false,
      onClick = onCreateClick,
      icon = { Icon(Icons.Filled.Add, contentDescription = "Create") },
      label = { Text("Create") },
    )
    NavigationRailItem(
      selected = currentTab == AppTab.MESSAGES,
      onClick = { onSelectTab(AppTab.MESSAGES) },
      icon = { Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Messages") },
      label = { Text("Messages") },
    )
    NavigationRailItem(
      selected = currentTab == AppTab.PROFILE,
      onClick = { onSelectTab(AppTab.PROFILE) },
      icon = { Icon(if (currentTab == AppTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profile") },
      label = { Text("Profile") },
    )
    NavigationRailItem(
      selected = currentTab == AppTab.SETTINGS,
      onClick = { onSelectTab(AppTab.SETTINGS) },
      icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
      label = { Text("Settings") },
    )
  }
}
