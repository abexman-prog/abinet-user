package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.PasswordStrength
import com.example.data.local.SecurityUtils
import com.example.data.model.AbigramContact
import com.example.data.model.AccentPreset
import com.example.data.model.AppSettings
import com.example.data.model.AuthState
import com.example.data.model.DeviceInfoSnapshot
import com.example.data.model.MessageRequestMode
import com.example.data.model.NotificationPrefs
import com.example.data.model.SettingsSection
import com.example.data.model.ThemeMode
import com.example.data.model.VisibilityMode
import com.example.ui.components.AbigramWordmark
import com.example.ui.components.AvatarView
import com.example.ui.theme.AbigramThemeExtras
import com.example.ui.theme.primaryColor

@Composable
fun SettingsScreen(
  settings: AppSettings,
  auth: AuthState,
  deviceInfo: DeviceInfoSnapshot,
  selectedSection: SettingsSection,
  onSelectSection: (SettingsSection) -> Unit,
  onThemeModeChange: (ThemeMode) -> Unit,
  onAccentChange: (AccentPreset) -> Unit,
  onNotificationsChange: ((NotificationPrefs) -> NotificationPrefs) -> Unit,
  onTestAlert: () -> Unit,
  onRefreshDevice: () -> Unit,
  onSetPassword: (String, String) -> String?,
  onRemovePassword: () -> Unit,
  onLockAppNow: () -> Unit,
  onAutoLockChange: (Boolean) -> Unit,
  onVisibilityChange: (VisibilityMode) -> Unit,
  onMessageRequestsChange: (MessageRequestMode) -> Unit,
  onLogOut: () -> Unit,
  onResetAllData: () -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var confirmResetDialog by remember { mutableStateOf(false) }

  if (confirmResetDialog) {
    AlertDialog(
      onDismissRequest = { confirmResetDialog = false },
      title = { Text("Reset all app data?") },
      text = {
        Text(
          "This clears your local posts, Shorts, messages, profile edits, settings, and App Password, restoring Abigram's default sample data."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            confirmResetDialog = false
            onResetAllData()
          },
          colors = ButtonDefaults.buttonColors(containerColor = AbigramThemeExtras.colors.danger),
          modifier = Modifier.testTag("settings_confirm_reset_button"),
        ) {
          Text("Reset all")
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmResetDialog = false }) { Text("Cancel") }
      },
    )
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 780.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier =
            Modifier.width(260.dp)
              .fillMaxHeight()
              .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Settings",
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
            SettingsSection.entries.forEach { section ->
              val selected = section == selectedSection
              Surface(
                shape = MaterialTheme.shapes.small,
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else Color.Transparent,
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { onSelectSection(section) }
                    .testTag("settings_nav_${section.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = section.icon(),
                    contentDescription = null,
                    tint =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(Modifier.width(12.dp))
                  Text(
                    text = section.label,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        LazyColumn(
          modifier = Modifier.weight(1f).widthIn(max = 680.dp),
          contentPadding = PaddingValues(bottom = 28.dp),
        ) {
          item {
            SettingsSectionBody(
              section = selectedSection,
              settings = settings,
              auth = auth,
              deviceInfo = deviceInfo,
              onThemeModeChange = onThemeModeChange,
              onAccentChange = onAccentChange,
              onNotificationsChange = onNotificationsChange,
              onTestAlert = onTestAlert,
              onRefreshDevice = onRefreshDevice,
              onSetPassword = onSetPassword,
              onRemovePassword = onRemovePassword,
              onLockAppNow = onLockAppNow,
              onAutoLockChange = onAutoLockChange,
              onVisibilityChange = onVisibilityChange,
              onMessageRequestsChange = onMessageRequestsChange,
              onLogOut = onLogOut,
              onRequestReset = { confirmResetDialog = true },
              onNotify = onNotify,
            )
          }
        }
      }
    } else {
      Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(SettingsSection.entries) { section ->
            FilterChip(
              selected = section == selectedSection,
              onClick = { onSelectSection(section) },
              label = { Text(section.label) },
              leadingIcon = { Icon(section.icon(), contentDescription = null, modifier = Modifier.size(16.dp)) },
              modifier = Modifier.testTag("settings_chip_${section.name.lowercase()}"),
            )
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
          item {
            SettingsSectionBody(
              section = selectedSection,
              settings = settings,
              auth = auth,
              deviceInfo = deviceInfo,
              onThemeModeChange = onThemeModeChange,
              onAccentChange = onAccentChange,
              onNotificationsChange = onNotificationsChange,
              onTestAlert = onTestAlert,
              onRefreshDevice = onRefreshDevice,
              onSetPassword = onSetPassword,
              onRemovePassword = onRemovePassword,
              onLockAppNow = onLockAppNow,
              onAutoLockChange = onAutoLockChange,
              onVisibilityChange = onVisibilityChange,
              onMessageRequestsChange = onMessageRequestsChange,
              onLogOut = onLogOut,
              onRequestReset = { confirmResetDialog = true },
              onNotify = onNotify,
            )
          }
        }
      }
    }
  }
}

private fun SettingsSection.icon(): ImageVector =
  when (this) {
    SettingsSection.THEME -> Icons.Filled.Palette
    SettingsSection.NOTIFICATIONS -> Icons.Filled.Notifications
    SettingsSection.DEVICE -> Icons.Filled.PhoneAndroid
    SettingsSection.PRIVACY -> Icons.Filled.Security
    SettingsSection.ABOUT -> Icons.Outlined.Info
  }

@Composable
private fun SettingsSectionBody(
  section: SettingsSection,
  settings: AppSettings,
  auth: AuthState,
  deviceInfo: DeviceInfoSnapshot,
  onThemeModeChange: (ThemeMode) -> Unit,
  onAccentChange: (AccentPreset) -> Unit,
  onNotificationsChange: ((NotificationPrefs) -> NotificationPrefs) -> Unit,
  onTestAlert: () -> Unit,
  onRefreshDevice: () -> Unit,
  onSetPassword: (String, String) -> String?,
  onRemovePassword: () -> Unit,
  onLockAppNow: () -> Unit,
  onAutoLockChange: (Boolean) -> Unit,
  onVisibilityChange: (VisibilityMode) -> Unit,
  onMessageRequestsChange: (MessageRequestMode) -> Unit,
  onLogOut: () -> Unit,
  onRequestReset: () -> Unit,
  onNotify: (String) -> Unit,
) {
  when (section) {
    SettingsSection.THEME -> ThemeSettingsCard(settings, onThemeModeChange, onAccentChange)
    SettingsSection.NOTIFICATIONS ->
      NotificationsSettingsCard(settings.notifications, onNotificationsChange, onTestAlert)
    SettingsSection.DEVICE ->
      DeviceSettingsCard(deviceInfo, onRefreshDevice, onLogOut, onRequestReset)
    SettingsSection.PRIVACY ->
      PrivacySettingsCard(
        auth = auth,
        settings = settings,
        onSetPassword = onSetPassword,
        onRemovePassword = onRemovePassword,
        onLockAppNow = onLockAppNow,
        onAutoLockChange = onAutoLockChange,
        onVisibilityChange = onVisibilityChange,
        onMessageRequestsChange = onMessageRequestsChange,
      )
    SettingsSection.ABOUT -> AboutContactSettingsCard(onNotify)
  }
}

@Composable
private fun SettingsCard(title: String, subtitle: String, content: @Composable () -> Unit) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
  ) {
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Column {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(
          subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      HorizontalDivider(color = AbigramThemeExtras.colors.border)
      content()
    }
  }
}

@Composable
private fun ThemeSettingsCard(
  settings: AppSettings,
  onThemeModeChange: (ThemeMode) -> Unit,
  onAccentChange: (AccentPreset) -> Unit,
) {
  SettingsCard(
    title = "Theme",
    subtitle = "Choose appearance mode and accent color for Abigram.",
  ) {
    Text("Color mode", style = MaterialTheme.typography.titleSmall)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ThemeMode.entries.forEach { mode ->
        val selected = settings.themeMode == mode
        Surface(
          onClick = { onThemeModeChange(mode) },
          shape = MaterialTheme.shapes.small,
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.secondary,
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .border(
                if (selected) 1.5.dp else 0.dp,
                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                MaterialTheme.shapes.small,
              )
              .testTag("theme_mode_${mode.key}"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = mode.label,
              style = MaterialTheme.typography.labelLarge,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSecondary,
            )
          }
        }
      }
    }

    Spacer(Modifier.height(6.dp))
    Text("Accent color", style = MaterialTheme.typography.titleSmall)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      AccentPreset.entries.forEach { accent ->
        val selected = settings.accentPreset == accent
        Surface(
          onClick = { onAccentChange(accent) },
          shape = MaterialTheme.shapes.small,
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.background,
          modifier =
            Modifier.fillMaxWidth()
              .border(
                width = if (selected) 1.5.dp else 1.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else AbigramThemeExtras.colors.border,
                shape = MaterialTheme.shapes.small,
              )
              .testTag("accent_preset_${accent.key}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier.size(22.dp).clip(CircleShape).background(accent.primaryColor()),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
              }
            }
            Spacer(Modifier.width(12.dp))
            Text(accent.label, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun NotificationsSettingsCard(
  prefs: NotificationPrefs,
  onChange: ((NotificationPrefs) -> NotificationPrefs) -> Unit,
  onTestAlert: () -> Unit,
) {
  SettingsCard(
    title = "Notifications",
    subtitle = "Control which in-app alerts appear while using Abigram.",
  ) {
    ToggleRow("Likes", "Notify when someone likes a post or Short", prefs.likes) {
      onChange { p -> p.copy(likes = it) }
    }
    ToggleRow("Comments", "Notify on replies and comments", prefs.comments) {
      onChange { p -> p.copy(comments = it) }
    }
    ToggleRow("Direct messages", "Notify for new messages in Chats", prefs.messages) {
      onChange { p -> p.copy(messages = it) }
    }
    ToggleRow("Shorts highlights", "Surface featured sample Shorts", prefs.shorts) {
      onChange { p -> p.copy(shorts = it) }
    }
    ToggleRow("Notification sound", "Include sound flag on alerts", prefs.sound) {
      onChange { p -> p.copy(sound = it) }
    }
    Spacer(Modifier.height(4.dp))
    Button(
      onClick = onTestAlert,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("notifications_test_button"),
    ) {
      Text("Test alert")
    }
  }
}

@Composable
private fun ToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.width(12.dp))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
private fun DeviceSettingsCard(
  info: DeviceInfoSnapshot,
  onRefresh: () -> Unit,
  onLogOut: () -> Unit,
  onRequestReset: () -> Unit,
) {
  SettingsCard(
    title = "Device",
    subtitle = "Live hardware details, network state, and local storage usage.",
  ) {
    InfoRow("Device", "${info.manufacturer} ${info.model}".trim())
    InfoRow("OS Version", "${info.androidVersion} (API ${info.sdkInt})")
    InfoRow("Display", info.resolution)
    InfoRow(
      "Network",
      info.networkLabel,
      valueColor =
        if (info.online) AbigramThemeExtras.colors.onlineGreen
        else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    InfoRow("Local storage used", "${info.storageUsedKb} KB")

    Spacer(Modifier.height(6.dp))
    OutlinedButton(
      onClick = onRefresh,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("device_refresh_button"),
    ) {
      Text("Refresh device status")
    }
    OutlinedButton(
      onClick = onLogOut,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("device_logout_button"),
    ) {
      Text("Log out of this device")
    }
    Button(
      onClick = onRequestReset,
      colors = ButtonDefaults.buttonColors(containerColor = AbigramThemeExtras.colors.danger),
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("device_reset_button"),
    ) {
      Text("Reset all app data")
    }
  }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.labelSmall, color = valueColor, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
private fun PrivacySettingsCard(
  auth: AuthState,
  settings: AppSettings,
  onSetPassword: (String, String) -> String?,
  onRemovePassword: () -> Unit,
  onLockAppNow: () -> Unit,
  onAutoLockChange: (Boolean) -> Unit,
  onVisibilityChange: (VisibilityMode) -> Unit,
  onMessageRequestsChange: (MessageRequestMode) -> Unit,
) {
  var newPassword by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }
  val hasPassword = !auth.passwordHash.isNullOrBlank()
  val strength = SecurityUtils.evaluateStrength(newPassword)

  SettingsCard(
    title = "Privacy & Security",
    subtitle = "Manage your local SHA-256 App Password and visibility preferences.",
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("App Password", style = MaterialTheme.typography.titleSmall)
      }
      Surface(
        shape = RoundedCornerShape(999.dp),
        color =
          if (hasPassword) AbigramThemeExtras.colors.onlineGreen.copy(alpha = 0.15f)
          else MaterialTheme.colorScheme.secondary,
      ) {
        Text(
          text = if (hasPassword) "Active" else "Not set",
          style = MaterialTheme.typography.labelSmall,
          color =
            if (hasPassword) AbigramThemeExtras.colors.onlineGreen
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }

    OutlinedTextField(
      value = newPassword,
      onValueChange = {
        newPassword = it
        errorText = null
      },
      label = { Text(if (hasPassword) "New password" else "Create password (min 4 chars)") },
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("privacy_password_input"),
    )

    if (newPassword.isNotEmpty()) {
      val color =
        when (strength) {
          PasswordStrength.WEAK -> AbigramThemeExtras.colors.danger
          PasswordStrength.FAIR -> AbigramThemeExtras.colors.favoriteActive
          PasswordStrength.STRONG -> AbigramThemeExtras.colors.onlineGreen
        }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        repeat(3) { idx ->
          Box(
            modifier =
              Modifier.weight(1f)
                .height(6.dp)
                .clip(CircleShape)
                .background(if (idx < strength.score) color else MaterialTheme.colorScheme.secondary)
          )
        }
        Spacer(Modifier.width(6.dp))
        Text(strength.label, style = MaterialTheme.typography.labelSmall, color = color)
      }
    }

    OutlinedTextField(
      value = confirmPassword,
      onValueChange = {
        confirmPassword = it
        errorText = null
      },
      label = { Text("Confirm password") },
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("privacy_confirm_password_input"),
    )

    if (!errorText.isNullOrBlank()) {
      Text(errorText.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }

    Button(
      onClick = {
        val err = onSetPassword(newPassword, confirmPassword)
        errorText = err
        if (err == null) {
          newPassword = ""
          confirmPassword = ""
        }
      },
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("privacy_save_password_button"),
    ) {
      Text(if (hasPassword) "Update App Password" else "Enable App Password")
    }

    if (hasPassword) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onLockAppNow,
          modifier = Modifier.weight(1f).height(48.dp).testTag("privacy_lock_now_button"),
        ) {
          Text("Lock app now")
        }
        OutlinedButton(
          onClick = onRemovePassword,
          modifier = Modifier.weight(1f).height(48.dp).testTag("privacy_remove_password_button"),
        ) {
          Text("Remove", color = AbigramThemeExtras.colors.danger)
        }
      }
    }

    ToggleRow(
      title = "Auto-lock on reload",
      subtitle = "Prompt for App Password every time Abigram opens",
      checked = settings.privacy.autoLock,
      onCheckedChange = onAutoLockChange,
    )

    HorizontalDivider(color = AbigramThemeExtras.colors.border)

    Text("Account visibility", style = MaterialTheme.typography.titleSmall)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      VisibilityMode.entries.forEach { mode ->
        FilterChip(
          selected = settings.privacy.visibility == mode,
          onClick = { onVisibilityChange(mode) },
          label = { Text(mode.label) },
          modifier = Modifier.testTag("privacy_visibility_${mode.key}"),
        )
      }
    }

    Text("Message requests", style = MaterialTheme.typography.titleSmall)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MessageRequestMode.entries.forEach { mode ->
        FilterChip(
          selected = settings.privacy.messageRequests == mode,
          onClick = { onMessageRequestsChange(mode) },
          label = { Text(mode.label) },
          modifier = Modifier.testTag("privacy_requests_${mode.key}"),
        )
      }
    }

    Text(
      text = "Security note: your password is stored locally using salted SHA-256 hashing (\"abigram:\" + password). Keep a backup in mind — resetting app data clears it.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun AboutContactSettingsCard(onNotify: (String) -> Unit) {
  val context = LocalContext.current

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    SettingsCard(
      title = "About Abigram",
      subtitle = "Version v1.0 · Local Social Experience",
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        AbigramWordmark(fontSizeSp = 24)
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "v1.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
      Text(
        text =
          "Abigram. brings your photo feed, vertical Shorts, direct messages, custom themes, notification preferences, and local App Password lock into one calm, responsive app.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    SettingsCard(
      title = "About me — ${AbigramContact.NAME}",
      subtitle = "Creator & Direct Contact",
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        AvatarView(
          initials = "AA",
          avatarKey = "avatar",
          customAvatarPath = null,
          size = 56.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column {
          Text(AbigramContact.NAME, style = MaterialTheme.typography.titleMedium)
          Text(
            "@${AbigramContact.USERNAME}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            "Creator of Abigram. Reach out anytime via Telegram or phone.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(Modifier.height(4.dp))
      ContactActionRow(
        icon = Icons.Filled.Send,
        label = "Telegram",
        value = AbigramContact.TELEGRAM_HANDLE,
        onOpen = { openExternal(context, AbigramContact.TELEGRAM_URL, onNotify) },
        onCopy = {
          copyText(context, "Abigram Telegram", AbigramContact.TELEGRAM_HANDLE)
          onNotify("Copied ${AbigramContact.TELEGRAM_HANDLE}")
        },
        testTag = "about_contact_telegram",
      )
      ContactActionRow(
        icon = Icons.Filled.Call,
        label = "Phone",
        value = AbigramContact.PHONE_DISPLAY,
        onOpen = { openExternal(context, AbigramContact.PHONE_URI, onNotify) },
        onCopy = {
          copyText(context, "Abigram Phone", AbigramContact.PHONE_DISPLAY)
          onNotify("Copied ${AbigramContact.PHONE_DISPLAY}")
        },
        testTag = "about_contact_phone",
      )
    }
  }
}

@Composable
private fun ContactActionRow(
  icon: ImageVector,
  label: String,
  value: String,
  onOpen: () -> Unit,
  onCopy: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.background,
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.small)
        .clickable(onClick = onOpen)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
      }
      IconButton(onClick = onCopy) {
        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label")
      }
    }
  }
}
