package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

object AbigramContact {
  const val NAME = "Abinet Adisu"
  const val USERNAME = "abinet0998"
  const val TELEGRAM_HANDLE = "@abex0998"
  const val TELEGRAM_URL = "https://t.me/abex0998"
  const val PHONE_DISPLAY = "+251998520701"
  const val PHONE_URI = "tel:+251998520701"
}

enum class AppTab(val label: String) {
  HOME("Home"),
  SHORTS("Shorts"),
  MESSAGES("Messages"),
  PROFILE("Profile"),
  SETTINGS("Settings"),
}

enum class SettingsSection(val label: String) {
  THEME("Theme"),
  NOTIFICATIONS("Notifications"),
  DEVICE("Device"),
  PRIVACY("Privacy & Security"),
  ABOUT("About & Contact"),
}

enum class ProfileTab(val label: String) {
  SHORTS("Shorts"),
  POSTS("Posts"),
  LIKED("Liked"),
  SAVED("Saved"),
  FAVORITES("Favorites"),
}

enum class FollowListTab(val label: String) {
  FOLLOWERS("Followers"),
  FOLLOWING("Following"),
}

enum class ThemeMode(val key: String, val label: String) {
  SYSTEM("system", "System"),
  LIGHT("light", "Light"),
  DARK("dark", "Dark");

  companion object {
    fun fromKey(key: String?): ThemeMode =
      entries.firstOrNull { it.key == key } ?: SYSTEM
  }
}

enum class AccentPreset(val key: String, val label: String) {
  DEFAULT("default", "Default"),
  TERRACOTTA("terracotta", "Terracotta"),
  OCEAN("ocean", "Ocean"),
  EMERALD("emerald", "Emerald"),
  AMBER("amber", "Amber");

  companion object {
    fun fromKey(key: String?): AccentPreset =
      entries.firstOrNull { it.key == key } ?: DEFAULT
  }
}

enum class QuoteTheme(val key: String, val label: String) {
  WARM("warm", "Warm"),
  SLATE("slate", "Slate"),
  SAGE("sage", "Sage"),
  AMBER("amber", "Amber");

  companion object {
    fun fromKey(key: String?): QuoteTheme =
      entries.firstOrNull { it.key == key } ?: WARM
  }
}

enum class VisibilityMode(val key: String, val label: String) {
  PUBLIC("public", "Public"),
  PRIVATE("private", "Private");

  companion object {
    fun fromKey(key: String?): VisibilityMode =
      entries.firstOrNull { it.key == key } ?: PUBLIC
  }
}

enum class MessageRequestMode(val key: String, val label: String) {
  EVERYONE("everyone", "Everyone"),
  CONTACTS("contacts", "Contacts");

  companion object {
    fun fromKey(key: String?): MessageRequestMode =
      entries.firstOrNull { it.key == key } ?: EVERYONE
  }
}

enum class ComposeKind(val label: String) {
  POST("Photo / Note Post"),
  SHORT("Short"),
  STORY("Profile Story"),
}

enum class MediaPreset(val key: String, val label: String, @DrawableRes val resId: Int) {
  BUGATTI("bugatti", "Bugatti", R.drawable.abigram_bugatti),
  CAR("car", "Night Car", R.drawable.abigram_car),
  MOTIVATION("motivation", "Sunrise", R.drawable.abigram_motivation),
  MORNING("morning", "Morning", R.drawable.abigram_morning),
  POSTER("poster", "Poster", R.drawable.abigram_poster),
  MATCHDAY("matchday", "Match Day", R.drawable.abigram_matchday),
  BOOKS("books", "Books", R.drawable.abigram_books),
  AVATAR("avatar", "Avatar", R.drawable.abigram_avatar);

  companion object {
    val composePresets: List<MediaPreset> =
      listOf(BUGATTI, CAR, MOTIVATION, MORNING, POSTER, MATCHDAY, BOOKS)

    fun resolveDrawable(key: String?): Int? =
      entries.firstOrNull { it.key == key }?.resId
  }
}

data class AuthState(
  val loggedIn: Boolean = false,
  val email: String = "",
  val provider: String = "local",
  val passwordHash: String? = null,
  val locked: Boolean = false,
)

data class AccountProfile(
  val displayName: String = "abinet",
  val fullName: String = "Abinet Adisu",
  val username: String = "abinet0998",
  val bio: String = "New on Abigram.",
  val initials: String = "AA",
  val avatarKey: String? = "avatar",
  val customAvatarPath: String? = null,
)

data class NotificationPrefs(
  val likes: Boolean = true,
  val comments: Boolean = true,
  val messages: Boolean = true,
  val shorts: Boolean = false,
  val sound: Boolean = true,
)

data class PrivacyPrefs(
  val visibility: VisibilityMode = VisibilityMode.PUBLIC,
  val messageRequests: MessageRequestMode = MessageRequestMode.EVERYONE,
  val autoLock: Boolean = true,
)

data class AppSettings(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val accentPreset: AccentPreset = AccentPreset.DEFAULT,
  val notifications: NotificationPrefs = NotificationPrefs(),
  val privacy: PrivacyPrefs = PrivacyPrefs(),
)

data class CommentItem(
  val id: String,
  val targetId: String,
  val targetType: String, // "post" or "short"
  val authorUsername: String,
  val text: String,
  val timeLabel: String,
  val createdAt: Long,
)

data class FeedPost(
  val id: String,
  val authorUsername: String,
  val authorName: String,
  val initials: String,
  val timeLabel: String,
  val imageKey: String? = null,
  val imagePath: String? = null,
  val quoteTheme: String? = null,
  val altText: String = "",
  val caption: String,
  val likes: Int = 0,
  val liked: Boolean = false,
  val saved: Boolean = false,
  val comments: List<CommentItem> = emptyList(),
  val createdAt: Long,
  val canDelete: Boolean = true,
)

data class ShortItem(
  val id: String,
  val authorUsername: String,
  val authorName: String,
  val initials: String,
  val badge: String = "Short",
  val durationLabel: String = "0:08",
  val durationSec: Int = 8,
  val imageKey: String? = null,
  val imagePath: String? = null,
  val quoteTheme: String? = null,
  val altText: String = "",
  val caption: String,
  val views: Int = 0,
  val likes: Int = 0,
  val liked: Boolean = false,
  val saved: Boolean = false,
  val favorited: Boolean = false,
  val comments: List<CommentItem> = emptyList(),
  val createdAt: Long,
)

data class ProfileStory(
  val id: String,
  val authorUsername: String,
  val authorName: String,
  val initials: String,
  val title: String,
  val caption: String,
  val imageKey: String? = null,
  val imagePath: String? = null,
  val quoteTheme: String? = null,
  val mediaType: String = "photo", // "photo" or "short"
  val durationSec: Int = 6,
  val views: Int = 0,
  val liked: Boolean = false,
  val likes: Int = 0,
  val createdAt: Long,
  val sourceId: String? = null,
  val seen: Boolean = false,
)

data class PersonThread(
  val username: String,
  val name: String,
  val role: String,
  val initials: String,
  val following: Boolean = false,
  val followsYou: Boolean = false,
  val followersCount: Int = 0,
)

data class SearchableUser(
  val username: String,
  val name: String,
  val subtitle: String,
  val initials: String,
  val isCurrentUser: Boolean,
  val isFounder: Boolean,
  val avatarKey: String? = null,
  val customAvatarPath: String? = null,
  val thread: PersonThread? = null,
  val followersCount: Int = 0,
  val followsYou: Boolean = false,
)

data class ChatMessage(
  val id: String,
  val threadUsername: String,
  val senderUsername: String,
  val text: String,
  val timeLabel: String,
  val createdAt: Long,
)

data class DeviceInfoSnapshot(
  val manufacturer: String = "",
  val model: String = "",
  val androidVersion: String = "",
  val sdkInt: Int = 0,
  val resolution: String = "",
  val online: Boolean = false,
  val networkLabel: String = "Offline",
  val storageUsedKb: Long = 0L,
)

fun extractHashtags(text: String): List<String> =
  Regex("#([A-Za-z0-9_]+)")
    .findAll(text)
    .map { "#${it.groupValues[1].lowercase()}" }
    .distinct()
    .toList()

fun computeInitials(name: String): String {
  val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
  return when {
    parts.isEmpty() -> "AB"
    parts.size == 1 -> parts[0].take(2).uppercase()
    else -> "${parts.first().first()}${parts.last().first()}".uppercase()
  }
}

fun formatDuration(seconds: Int): String {
  val clamped = seconds.coerceAtLeast(0)
  val mins = clamped / 60
  val secs = clamped % 60
  return "%d:%02d".format(mins, secs)
}

fun formatCount(value: Int): String =
  when {
    value >= 1_000_000 -> "%.1fM".format(value / 1_000_000f).replace(".0M", "M")
    value >= 1_000 -> "%.1fK".format(value / 1_000f).replace(".0K", "K")
    else -> value.toString()
  }
