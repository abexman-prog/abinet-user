package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentPreset
import com.example.data.model.AccountProfile
import com.example.data.model.AppSettings
import com.example.data.model.AuthState
import com.example.data.model.MessageRequestMode
import com.example.data.model.NotificationPrefs
import com.example.data.model.PrivacyPrefs
import com.example.data.model.ThemeMode
import com.example.data.model.VisibilityMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.abigramDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "abigram_preferences")

data class StoredPreferences(
  val auth: AuthState = AuthState(),
  val account: AccountProfile = AccountProfile(),
  val settings: AppSettings = AppSettings(),
  val seeded: Boolean = false,
)

class AbigramPreferences(private val context: Context) {
  private object Keys {
    val SEEDED = booleanPreferencesKey("seeded")
    val LOGGED_IN = booleanPreferencesKey("auth_logged_in")
    val EMAIL = stringPreferencesKey("auth_email")
    val PROVIDER = stringPreferencesKey("auth_provider")
    val PASSWORD_HASH = stringPreferencesKey("auth_password_hash")
    val LOCKED = booleanPreferencesKey("auth_locked")

    val DISPLAY_NAME = stringPreferencesKey("account_display_name")
    val FULL_NAME = stringPreferencesKey("account_full_name")
    val USERNAME = stringPreferencesKey("account_username")
    val BIO = stringPreferencesKey("account_bio")
    val INITIALS = stringPreferencesKey("account_initials")
    val AVATAR_KEY = stringPreferencesKey("account_avatar_key")
    val AVATAR_REMOVED = booleanPreferencesKey("account_avatar_removed")
    val CUSTOM_AVATAR_PATH = stringPreferencesKey("account_custom_avatar_path")

    val THEME_MODE = stringPreferencesKey("settings_theme_mode")
    val ACCENT_PRESET = stringPreferencesKey("settings_accent_preset")
    val NOTIF_LIKES = booleanPreferencesKey("notif_likes")
    val NOTIF_COMMENTS = booleanPreferencesKey("notif_comments")
    val NOTIF_MESSAGES = booleanPreferencesKey("notif_messages")
    val NOTIF_SHORTS = booleanPreferencesKey("notif_shorts")
    val NOTIF_SOUND = booleanPreferencesKey("notif_sound")

    val PRIVACY_VISIBILITY = stringPreferencesKey("privacy_visibility")
    val PRIVACY_MESSAGE_REQUESTS = stringPreferencesKey("privacy_message_requests")
    val PRIVACY_AUTO_LOCK = booleanPreferencesKey("privacy_auto_lock")
  }

  val preferencesFlow: Flow<StoredPreferences> =
    context.abigramDataStore.data.map { prefs ->
      val avatarRemoved = prefs[Keys.AVATAR_REMOVED] ?: false
      val customPath = prefs[Keys.CUSTOM_AVATAR_PATH]?.takeIf { it.isNotBlank() }
      val avatarKey =
        when {
          customPath != null -> null
          avatarRemoved -> null
          else -> prefs[Keys.AVATAR_KEY] ?: "avatar"
        }
      StoredPreferences(
        auth =
          AuthState(
            loggedIn = prefs[Keys.LOGGED_IN] ?: false,
            email = prefs[Keys.EMAIL] ?: "",
            provider = prefs[Keys.PROVIDER] ?: "local",
            passwordHash = prefs[Keys.PASSWORD_HASH]?.takeIf { it.isNotBlank() },
            locked = prefs[Keys.LOCKED] ?: false,
          ),
        account =
          AccountProfile(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "abinet",
            fullName = prefs[Keys.FULL_NAME] ?: "Abinet Adisu",
            username = prefs[Keys.USERNAME] ?: "abinet0998",
            bio = prefs[Keys.BIO] ?: "New on Abigram.",
            initials = prefs[Keys.INITIALS] ?: "AA",
            avatarKey = avatarKey,
            customAvatarPath = customPath,
          ),
        settings =
          AppSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            accentPreset = AccentPreset.fromKey(prefs[Keys.ACCENT_PRESET]),
            notifications =
              NotificationPrefs(
                likes = prefs[Keys.NOTIF_LIKES] ?: true,
                comments = prefs[Keys.NOTIF_COMMENTS] ?: true,
                messages = prefs[Keys.NOTIF_MESSAGES] ?: true,
                shorts = prefs[Keys.NOTIF_SHORTS] ?: false,
                sound = prefs[Keys.NOTIF_SOUND] ?: true,
              ),
            privacy =
              PrivacyPrefs(
                visibility = VisibilityMode.fromKey(prefs[Keys.PRIVACY_VISIBILITY]),
                messageRequests = MessageRequestMode.fromKey(prefs[Keys.PRIVACY_MESSAGE_REQUESTS]),
                autoLock = prefs[Keys.PRIVACY_AUTO_LOCK] ?: true,
              ),
          ),
        seeded = prefs[Keys.SEEDED] ?: false,
      )
    }

  suspend fun markSeeded() {
    context.abigramDataStore.edit { it[Keys.SEEDED] = true }
  }

  suspend fun updateAuth(auth: AuthState) {
    context.abigramDataStore.edit { prefs ->
      prefs[Keys.LOGGED_IN] = auth.loggedIn
      prefs[Keys.EMAIL] = auth.email
      prefs[Keys.PROVIDER] = auth.provider
      if (auth.passwordHash.isNullOrBlank()) {
        prefs.remove(Keys.PASSWORD_HASH)
      } else {
        prefs[Keys.PASSWORD_HASH] = auth.passwordHash
      }
      prefs[Keys.LOCKED] = auth.locked
    }
  }

  suspend fun updateAccount(account: AccountProfile) {
    context.abigramDataStore.edit { prefs ->
      prefs[Keys.DISPLAY_NAME] = account.displayName
      prefs[Keys.FULL_NAME] = account.fullName
      prefs[Keys.USERNAME] = account.username
      prefs[Keys.BIO] = account.bio
      prefs[Keys.INITIALS] = account.initials
      if (account.customAvatarPath.isNullOrBlank()) {
        prefs.remove(Keys.CUSTOM_AVATAR_PATH)
      } else {
        prefs[Keys.CUSTOM_AVATAR_PATH] = account.customAvatarPath
      }
      if (account.avatarKey.isNullOrBlank()) {
        prefs.remove(Keys.AVATAR_KEY)
        prefs[Keys.AVATAR_REMOVED] = account.customAvatarPath.isNullOrBlank()
      } else {
        prefs[Keys.AVATAR_KEY] = account.avatarKey
        prefs[Keys.AVATAR_REMOVED] = false
      }
    }
  }

  suspend fun updateSettings(settings: AppSettings) {
    context.abigramDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = settings.themeMode.key
      prefs[Keys.ACCENT_PRESET] = settings.accentPreset.key
      prefs[Keys.NOTIF_LIKES] = settings.notifications.likes
      prefs[Keys.NOTIF_COMMENTS] = settings.notifications.comments
      prefs[Keys.NOTIF_MESSAGES] = settings.notifications.messages
      prefs[Keys.NOTIF_SHORTS] = settings.notifications.shorts
      prefs[Keys.NOTIF_SOUND] = settings.notifications.sound
      prefs[Keys.PRIVACY_VISIBILITY] = settings.privacy.visibility.key
      prefs[Keys.PRIVACY_MESSAGE_REQUESTS] = settings.privacy.messageRequests.key
      prefs[Keys.PRIVACY_AUTO_LOCK] = settings.privacy.autoLock
    }
  }

  suspend fun clearAll() {
    context.abigramDataStore.edit { it.clear() }
  }
}
