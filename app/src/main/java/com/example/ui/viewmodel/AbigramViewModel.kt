package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AbigramRepository
import com.example.data.local.SecurityUtils
import com.example.data.mapPostsWithComments
import com.example.data.mapShortsWithComments
import com.example.data.model.AccentPreset
import com.example.data.model.AccountProfile
import com.example.data.model.AppSettings
import com.example.data.model.AppTab
import com.example.data.model.AuthState
import com.example.data.model.ChatMessage
import com.example.data.model.ComposeKind
import com.example.data.model.DeviceInfoSnapshot
import com.example.data.model.FeedPost
import com.example.data.model.FollowListTab
import com.example.data.model.MessageRequestMode
import com.example.data.model.NotificationPrefs
import com.example.data.model.PersonThread
import com.example.data.model.ProfileStory
import com.example.data.model.ProfileTab
import com.example.data.model.SearchableUser
import com.example.data.model.SettingsSection
import com.example.data.model.ShortItem
import com.example.data.model.ThemeMode
import com.example.data.model.VisibilityMode
import com.example.data.model.computeInitials
import com.example.data.model.extractHashtags
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CommentsTarget(
  val id: String,
  val type: String, // "post" or "short"
  val title: String,
)

data class AbigramUiState(
  val isReady: Boolean = false,
  val auth: AuthState = AuthState(),
  val account: AccountProfile = AccountProfile(),
  val settings: AppSettings = AppSettings(),
  val currentTab: AppTab = AppTab.HOME,
  val settingsSection: SettingsSection = SettingsSection.THEME,
  val profileTab: ProfileTab = ProfileTab.SHORTS,
  val activeHashtag: String? = null,
  val activeShortIndex: Int = 0,
  val activeChatUsername: String = "abigram",
  val posts: List<FeedPost> = emptyList(),
  val shorts: List<ShortItem> = emptyList(),
  val stories: List<ProfileStory> = emptyList(),
  val threads: List<PersonThread> = emptyList(),
  val messages: List<ChatMessage> = emptyList(),
  val deviceInfo: DeviceInfoSnapshot = DeviceInfoSnapshot(),
  val showComposeSheet: Boolean = false,
  val composeDefaultKind: ComposeKind = ComposeKind.POST,
  val showEditProfileSheet: Boolean = false,
  val showGoogleSheet: Boolean = false,
  val commentsTarget: CommentsTarget? = null,
  val activeStoryIndex: Int? = null,
  val followSheetTab: FollowListTab? = null,
  val showSearchSheet: Boolean = false,
) {
  val allHashtags: List<String>
    get() =
      (posts.flatMap { extractHashtags(it.caption) } +
          shorts.flatMap { extractHashtags(it.caption) })
        .distinct()
        .sorted()

  val filteredPosts: List<FeedPost>
    get() =
      if (activeHashtag.isNullOrBlank()) posts
      else posts.filter { extractHashtags(it.caption).contains(activeHashtag.lowercase()) }

  val activeThreadMessages: List<ChatMessage>
    get() = messages.filter { it.threadUsername == activeChatUsername }

  val followersList: List<PersonThread>
    get() = threads.filter { it.followsYou }

  val followingList: List<PersonThread>
    get() = threads.filter { it.following }

  val allUsers: List<SearchableUser>
    get() {
      val map = LinkedHashMap<String, SearchableUser>()
      val selfKey = account.username.lowercase()
      map[selfKey] =
        SearchableUser(
          username = account.username,
          name = account.fullName.ifBlank { account.displayName },
          subtitle = account.bio,
          initials = account.initials,
          isCurrentUser = true,
          isFounder = account.username.equals("abigram", ignoreCase = true),
          avatarKey = account.avatarKey,
          customAvatarPath = account.customAvatarPath,
          thread = null,
          followersCount = followersList.size,
          followsYou = false,
        )
      threads.forEach { t ->
        val key = t.username.lowercase()
        if (!map.containsKey(key)) {
          map[key] =
            SearchableUser(
              username = t.username,
              name = t.name,
              subtitle = t.role,
              initials = t.initials,
              isCurrentUser = false,
              isFounder = t.username.equals("abigram", ignoreCase = true),
              avatarKey = null,
              customAvatarPath = null,
              thread = t,
              followersCount = t.followersCount,
              followsYou = t.followsYou,
            )
        }
      }
      posts.forEach { p ->
        val key = p.authorUsername.lowercase()
        if (!map.containsKey(key)) {
          map[key] =
            SearchableUser(
              username = p.authorUsername,
              name = p.authorName,
              subtitle = "Creator",
              initials = p.initials,
              isCurrentUser = false,
              isFounder = p.authorUsername.equals("abigram", ignoreCase = true),
              thread = null,
            )
        }
      }
      shorts.forEach { s ->
        val key = s.authorUsername.lowercase()
        if (!map.containsKey(key)) {
          map[key] =
            SearchableUser(
              username = s.authorUsername,
              name = s.authorName,
              subtitle = "Creator",
              initials = s.initials,
              isCurrentUser = false,
              isFounder = s.authorUsername.equals("abigram", ignoreCase = true),
              thread = null,
            )
        }
      }
      return map.values.toList()
    }
}

private data class LocalNavState(
  val currentTab: AppTab = AppTab.HOME,
  val settingsSection: SettingsSection = SettingsSection.THEME,
  val profileTab: ProfileTab = ProfileTab.SHORTS,
  val activeHashtag: String? = null,
  val activeShortIndex: Int = 0,
  val activeChatUsername: String = "abigram",
  val showComposeSheet: Boolean = false,
  val composeDefaultKind: ComposeKind = ComposeKind.POST,
  val showEditProfileSheet: Boolean = false,
  val showGoogleSheet: Boolean = false,
  val commentsTarget: CommentsTarget? = null,
  val activeStoryIndex: Int? = null,
  val followSheetTab: FollowListTab? = null,
  val showSearchSheet: Boolean = false,
)

class AbigramViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = AbigramRepository(application.applicationContext)

  private val isReadyFlow = MutableStateFlow(false)
  private val navStateFlow = MutableStateFlow(LocalNavState())
  private val deviceInfoFlow = MutableStateFlow(DeviceInfoSnapshot())

  private val _toastFlow = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val toastFlow: SharedFlow<String> = _toastFlow.asSharedFlow()

  val uiState: StateFlow<AbigramUiState> =
    combine(
      combine(isReadyFlow, repo.prefsFlow, deviceInfoFlow) { ready, prefs, device ->
        Triple(ready, prefs, device)
      },
      combine(repo.postsFlow, repo.shortsFlow, repo.commentsFlow) { posts, shorts, comments ->
        Pair(mapPostsWithComments(posts, comments), mapShortsWithComments(shorts, comments))
      },
      combine(repo.storiesFlow, repo.threadsFlow, repo.messagesFlow, navStateFlow) {
        stories,
        threads,
        messages,
        nav ->
        arrayOf(stories, threads, messages, nav)
      },
    ) { (ready, prefs, device), (posts, shorts), packed ->
      @Suppress("UNCHECKED_CAST")
      val stories = packed[0] as List<ProfileStory>
      @Suppress("UNCHECKED_CAST")
      val threads = packed[1] as List<PersonThread>
      @Suppress("UNCHECKED_CAST")
      val messages = packed[2] as List<ChatMessage>
      val nav = packed[3] as LocalNavState
      val safeShortIndex =
        if (shorts.isEmpty()) 0 else nav.activeShortIndex.coerceIn(0, shorts.lastIndex)
      val safeStoryIndex =
        nav.activeStoryIndex?.let { idx ->
          if (stories.isEmpty()) null else idx.coerceIn(0, stories.lastIndex)
        }
      AbigramUiState(
        isReady = ready,
        auth = prefs.auth,
        account = prefs.account,
        settings = prefs.settings,
        currentTab = nav.currentTab,
        settingsSection = nav.settingsSection,
        profileTab = nav.profileTab,
        activeHashtag = nav.activeHashtag,
        activeShortIndex = safeShortIndex,
        activeChatUsername = nav.activeChatUsername,
        posts = posts,
        shorts = shorts,
        stories = stories,
        threads = threads,
        messages = messages,
        deviceInfo = device,
        showComposeSheet = nav.showComposeSheet,
        composeDefaultKind = nav.composeDefaultKind,
        showEditProfileSheet = nav.showEditProfileSheet,
        showGoogleSheet = nav.showGoogleSheet,
        commentsTarget = nav.commentsTarget,
        activeStoryIndex = safeStoryIndex,
        followSheetTab = nav.followSheetTab,
        showSearchSheet = nav.showSearchSheet,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = AbigramUiState(),
    )

  init {
    viewModelScope.launch {
      repo.ensureSeeded()
      deviceInfoFlow.value = repo.collectDeviceInfo()
      isReadyFlow.value = true
    }
  }

  private fun toast(message: String) {
    _toastFlow.tryEmit(message)
  }

  fun refreshDeviceInfo() {
    viewModelScope.launch { deviceInfoFlow.value = repo.collectDeviceInfo() }
  }

  // Navigation
  fun selectTab(tab: AppTab) {
    navStateFlow.update { it.copy(currentTab = tab) }
    if (tab == AppTab.SETTINGS) refreshDeviceInfo()
  }

  fun openSettings(section: SettingsSection) {
    navStateFlow.update { it.copy(currentTab = AppTab.SETTINGS, settingsSection = section) }
    if (section == SettingsSection.DEVICE) refreshDeviceInfo()
  }

  fun selectSettingsSection(section: SettingsSection) {
    navStateFlow.update { it.copy(settingsSection = section) }
    if (section == SettingsSection.DEVICE) refreshDeviceInfo()
  }

  fun selectProfileTab(tab: ProfileTab) {
    navStateFlow.update { it.copy(profileTab = tab) }
  }

  fun selectHashtag(tag: String?) {
    navStateFlow.update { current ->
      val next = if (current.activeHashtag == tag) null else tag
      current.copy(activeHashtag = next, currentTab = AppTab.HOME)
    }
  }

  fun selectShortIndex(index: Int) {
    val count = uiState.value.shorts.size
    if (count == 0) return
    navStateFlow.update { it.copy(activeShortIndex = index.coerceIn(0, count - 1)) }
  }

  fun nextShort() {
    val count = uiState.value.shorts.size
    if (count == 0) return
    navStateFlow.update { it.copy(activeShortIndex = (it.activeShortIndex + 1) % count) }
  }

  fun previousShort() {
    val count = uiState.value.shorts.size
    if (count == 0) return
    navStateFlow.update {
      it.copy(activeShortIndex = if (it.activeShortIndex - 1 < 0) count - 1 else it.activeShortIndex - 1)
    }
  }

  fun openShortById(shortId: String) {
    val idx = uiState.value.shorts.indexOfFirst { it.id == shortId }
    if (idx >= 0) {
      navStateFlow.update { it.copy(currentTab = AppTab.SHORTS, activeShortIndex = idx) }
    }
  }

  fun selectChat(username: String) {
    navStateFlow.update { it.copy(activeChatUsername = username) }
  }

  // Modals
  fun openCompose(kind: ComposeKind = ComposeKind.POST) {
    navStateFlow.update { it.copy(showComposeSheet = true, composeDefaultKind = kind) }
  }

  fun closeCompose() {
    navStateFlow.update { it.copy(showComposeSheet = false) }
  }

  fun openEditProfile() {
    navStateFlow.update { it.copy(showEditProfileSheet = true) }
  }

  fun closeEditProfile() {
    navStateFlow.update { it.copy(showEditProfileSheet = false) }
  }

  fun openGoogleDialog() {
    navStateFlow.update { it.copy(showGoogleSheet = true) }
  }

  fun closeGoogleDialog() {
    navStateFlow.update { it.copy(showGoogleSheet = false) }
  }

  fun openComments(id: String, type: String, title: String) {
    navStateFlow.update { it.copy(commentsTarget = CommentsTarget(id, type, title)) }
  }

  fun closeComments() {
    navStateFlow.update { it.copy(commentsTarget = null) }
  }

  fun openFollowSheet(tab: FollowListTab) {
    navStateFlow.update { it.copy(followSheetTab = tab) }
  }

  fun closeFollowSheet() {
    navStateFlow.update { it.copy(followSheetTab = null) }
  }

  fun openSearchSheet() {
    navStateFlow.update { it.copy(showSearchSheet = true) }
  }

  fun closeSearchSheet() {
    navStateFlow.update { it.copy(showSearchSheet = false) }
  }

  fun openChatWith(username: String) {
    navStateFlow.update {
      it.copy(
        currentTab = AppTab.MESSAGES,
        activeChatUsername = username,
        showSearchSheet = false,
      )
    }
  }

  // Stories
  fun openStoryAt(index: Int) {
    val stories = uiState.value.stories
    if (stories.isEmpty()) return
    val clamped = index.coerceIn(0, stories.lastIndex)
    navStateFlow.update { it.copy(activeStoryIndex = clamped) }
    viewModelScope.launch { repo.markStoryViewed(stories[clamped].id) }
  }

  fun closeStoryViewer() {
    navStateFlow.update { it.copy(activeStoryIndex = null) }
  }

  fun nextStory() {
    val stories = uiState.value.stories
    val current = navStateFlow.value.activeStoryIndex ?: return
    if (current + 1 < stories.size) {
      val nextIdx = current + 1
      navStateFlow.update { it.copy(activeStoryIndex = nextIdx) }
      viewModelScope.launch { repo.markStoryViewed(stories[nextIdx].id) }
    } else {
      navStateFlow.update { it.copy(activeStoryIndex = null) }
    }
  }

  fun previousStory() {
    val stories = uiState.value.stories
    val current = navStateFlow.value.activeStoryIndex ?: return
    val prevIdx = (current - 1).coerceAtLeast(0)
    navStateFlow.update { it.copy(activeStoryIndex = prevIdx) }
    viewModelScope.launch { repo.markStoryViewed(stories[prevIdx].id) }
  }

  fun addPostToStory(post: FeedPost) {
    viewModelScope.launch {
      repo.createStory(
        account = uiState.value.account,
        title = post.caption.split(Regex("\\s+")).take(2).joinToString(" ").ifBlank { "Photo Story" },
        caption = post.caption,
        imageKey = post.imageKey,
        imagePath = post.imagePath,
        quoteTheme = post.quoteTheme,
        mediaType = "photo",
        durationSec = 6,
        sourceId = post.id,
      )
      refreshDeviceInfo()
      toast("Added photo to Profile Stories")
    }
  }

  fun addShortToStory(shortItem: ShortItem) {
    viewModelScope.launch {
      repo.createStory(
        account = uiState.value.account,
        title = shortItem.caption.split(Regex("\\s+")).take(2).joinToString(" ").ifBlank { "Short Story" },
        caption = shortItem.caption,
        imageKey = shortItem.imageKey,
        imagePath = shortItem.imagePath,
        quoteTheme = shortItem.quoteTheme,
        mediaType = "short",
        durationSec = shortItem.durationSec.coerceIn(6, 12),
        sourceId = shortItem.id,
      )
      refreshDeviceInfo()
      toast("Added Short to Profile Stories")
    }
  }

  fun createStory(
    caption: String,
    imageKey: String?,
    pickedUri: Uri?,
    quoteTheme: String?,
    mediaType: String = "photo",
    durationSec: Int = 6,
  ) {
    viewModelScope.launch {
      val path = pickedUri?.let { repo.copyMediaToAppStorage(it) }
      val finalKey = if (path != null || quoteTheme != null) null else imageKey
      repo.createStory(
        account = uiState.value.account,
        title = caption.split(Regex("\\s+")).take(2).joinToString(" ").ifBlank { "Story" },
        caption = caption,
        imageKey = finalKey,
        imagePath = path,
        quoteTheme = quoteTheme,
        mediaType = mediaType,
        durationSec = durationSec,
      )
      navStateFlow.update { it.copy(showComposeSheet = false) }
      refreshDeviceInfo()
      toast("Added to Profile Stories")
    }
  }

  fun toggleStoryLike(story: ProfileStory) {
    viewModelScope.launch { repo.toggleStoryLike(story) }
  }

  fun deleteStory(storyId: String) {
    viewModelScope.launch {
      repo.deleteStory(storyId)
      val remaining = uiState.value.stories.size - 1
      if (remaining <= 0) {
        navStateFlow.update { it.copy(activeStoryIndex = null) }
      }
      refreshDeviceInfo()
      toast("Removed from Profile Stories")
    }
  }

  // Auth & Lock
  fun signInLocal(email: String, displayName: String, rawPassword: String, isCreateAccount: Boolean): String? {
    val cleanEmail = email.trim()
    if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
      return "Enter a valid email address."
    }
    if (isCreateAccount && rawPassword.isNotEmpty() && rawPassword.length < 4) {
      return "App Password must be at least 4 characters."
    }
    val current = uiState.value
    if (!isCreateAccount && !current.auth.passwordHash.isNullOrBlank()) {
      if (rawPassword.isEmpty()) return "Enter your App Password to log in."
      if (!SecurityUtils.verifyPassword(rawPassword, current.auth.passwordHash)) {
        return "Incorrect password for this device account."
      }
    }
    val passwordHash =
      when {
        isCreateAccount && rawPassword.length >= 4 -> SecurityUtils.hashPassword(rawPassword)
        !isCreateAccount -> current.auth.passwordHash
        else -> current.auth.passwordHash
      }

    viewModelScope.launch {
      val name =
        displayName.trim().ifBlank {
          current.account.displayName.ifBlank { cleanEmail.substringBefore("@") }
        }
      val fullName =
        if (name.equals("abinet", ignoreCase = true)) "Abinet Adisu"
        else current.account.fullName.takeIf { it.isNotBlank() && !isCreateAccount } ?: name
      val username =
        if (isCreateAccount) {
          val candidate = cleanEmail.substringBefore("@").lowercase().replace(Regex("[^a-z0-9._]"), "")
          candidate.ifBlank { "abinet0998" }
        } else {
          current.account.username
        }
      repo.saveAccount(
        current.account.copy(
          displayName = name,
          fullName = fullName,
          username = username,
          initials = computeInitials(fullName),
        )
      )
      repo.saveAuth(
        AuthState(
          loggedIn = true,
          email = cleanEmail,
          provider = "local",
          passwordHash = passwordHash,
          locked = false,
        )
      )
      navStateFlow.update { it.copy(currentTab = AppTab.HOME) }
      toast(if (isCreateAccount) "Welcome to Abigram, $name!" else "Logged in as $name")
    }
    return null
  }

  fun signInGoogleMock(email: String, name: String) {
    val cleanEmail = email.trim().ifBlank { "abinet0998@gmail.com" }
    val cleanName = name.trim().ifBlank { "Abinet Adisu" }
    viewModelScope.launch {
      val current = uiState.value
      repo.saveAccount(
        current.account.copy(
          displayName = cleanName.substringBefore(" ").lowercase(),
          fullName = cleanName,
          username = if (cleanEmail.startsWith("abinet")) "abinet0998" else cleanEmail.substringBefore("@"),
          initials = computeInitials(cleanName),
        )
      )
      repo.saveAuth(
        current.auth.copy(
          loggedIn = true,
          email = cleanEmail,
          provider = "google",
          locked = false,
        )
      )
      navStateFlow.update { it.copy(showGoogleSheet = false, currentTab = AppTab.HOME) }
      toast("Signed in with Google (local demo)")
    }
  }

  fun unlockWithPassword(rawPassword: String): Boolean {
    val hash = uiState.value.auth.passwordHash ?: return true
    val ok = SecurityUtils.verifyPassword(rawPassword, hash)
    if (ok) {
      viewModelScope.launch { repo.saveAuth(uiState.value.auth.copy(locked = false)) }
      toast("App unlocked")
    }
    return ok
  }

  fun lockAppNow() {
    val auth = uiState.value.auth
    if (auth.passwordHash.isNullOrBlank()) {
      toast("Set an App Password first in Privacy & Security")
      return
    }
    viewModelScope.launch { repo.saveAuth(auth.copy(locked = true)) }
  }

  fun logOut() {
    viewModelScope.launch {
      repo.saveAuth(uiState.value.auth.copy(loggedIn = false, locked = false))
      navStateFlow.value = LocalNavState()
      toast("Logged out from this device")
    }
  }

  fun setAppPassword(newPassword: String, confirmPassword: String): String? {
    if (newPassword.length < 4) return "Password must be at least 4 characters."
    if (newPassword != confirmPassword) return "Passwords do not match."
    val hash = SecurityUtils.hashPassword(newPassword)
    viewModelScope.launch {
      repo.saveAuth(uiState.value.auth.copy(passwordHash = hash))
      toast("App Password saved locally (SHA-256)")
    }
    return null
  }

  fun removeAppPassword() {
    viewModelScope.launch {
      repo.saveAuth(uiState.value.auth.copy(passwordHash = null, locked = false))
      toast("App Password removed")
    }
  }

  // Feed & Shorts actions
  fun createPost(
    caption: String,
    imageKey: String?,
    pickedUri: Uri?,
    quoteTheme: String?,
  ) {
    viewModelScope.launch {
      val path = pickedUri?.let { repo.copyMediaToAppStorage(it) }
      val finalKey = if (path != null || quoteTheme != null) null else imageKey
      repo.createPost(uiState.value.account, caption, finalKey, path, quoteTheme)
      navStateFlow.update { it.copy(showComposeSheet = false, currentTab = AppTab.HOME, activeHashtag = null) }
      refreshDeviceInfo()
      toast("Post published")
    }
  }

  fun createShort(
    caption: String,
    durationSec: Int,
    imageKey: String?,
    pickedUri: Uri?,
    quoteTheme: String?,
  ) {
    viewModelScope.launch {
      val path = pickedUri?.let { repo.copyMediaToAppStorage(it) }
      val finalKey = if (path != null || quoteTheme != null) null else imageKey
      repo.createShort(uiState.value.account, caption, durationSec, finalKey, path, quoteTheme)
      val nextIndex = uiState.value.shorts.size
      navStateFlow.update {
        it.copy(
          showComposeSheet = false,
          currentTab = AppTab.SHORTS,
          activeShortIndex = nextIndex,
        )
      }
      refreshDeviceInfo()
      toast("Short published")
    }
  }

  fun deletePost(postId: String) {
    viewModelScope.launch {
      repo.deletePost(postId)
      refreshDeviceInfo()
      toast("Post deleted")
    }
  }

  fun togglePostLike(post: FeedPost, forceLikeOnly: Boolean = false) {
    if (forceLikeOnly && post.liked) return
    viewModelScope.launch { repo.togglePostLike(post) }
  }

  fun togglePostSaved(post: FeedPost) {
    viewModelScope.launch {
      repo.togglePostSaved(post)
      toast(if (!post.saved) "Saved post" else "Removed from saved")
    }
  }

  fun recordShortView(shortId: String) {
    viewModelScope.launch { repo.incrementShortViews(shortId) }
  }

  fun toggleShortLike(shortItem: ShortItem) {
    viewModelScope.launch { repo.toggleShortLike(shortItem) }
  }

  fun toggleShortSaved(shortItem: ShortItem) {
    viewModelScope.launch {
      repo.toggleShortSaved(shortItem)
      toast(if (!shortItem.saved) "Saved short" else "Removed from saved")
    }
  }

  fun toggleShortFavorite(shortItem: ShortItem) {
    viewModelScope.launch {
      repo.toggleShortFavorite(shortItem)
      toast(if (!shortItem.favorited) "Added to favorites" else "Removed from favorites")
    }
  }

  fun addComment(targetId: String, targetType: String, text: String) {
    viewModelScope.launch {
      repo.addComment(targetId, targetType, uiState.value.account.username, text)
    }
  }

  fun deleteComment(commentId: String) {
    viewModelScope.launch { repo.deleteComment(commentId) }
  }

  fun toggleFollow(thread: PersonThread) {
    viewModelScope.launch {
      repo.toggleFollowing(thread)
      toast(if (!thread.following) "Following @${thread.username}" else "Unfollowed @${thread.username}")
    }
  }

  // Messages
  fun sendMessage(text: String) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    val threadUsername = uiState.value.activeChatUsername
    val sender = uiState.value.account.username
    viewModelScope.launch {
      val count = repo.sendMessage(threadUsername, sender, clean)
      if (threadUsername == "abigram" && count == 2) {
        delay(650L)
        repo.sendMessage(
          threadUsername = "abigram",
          senderUsername = "abigram",
          text =
            "Got your message! Reach Abinet anytime via Telegram @abex0998 or +251998520701 (in Settings → About & Contact).",
        )
        if (uiState.value.settings.notifications.messages) {
          toast("New message from @abigram")
        }
      }
    }
  }

  // Account Profile
  fun updateProfile(
    displayName: String,
    username: String,
    bio: String,
    pickedAvatarUri: Uri?,
    useBugattiPreset: Boolean,
    removeAvatar: Boolean,
  ) {
    viewModelScope.launch {
      val current = uiState.value.account
      val copiedPath = pickedAvatarUri?.let { repo.copyMediaToAppStorage(it) }
      val nextAvatarKey =
        when {
          copiedPath != null -> null
          removeAvatar -> null
          useBugattiPreset -> "avatar"
          else -> current.avatarKey
        }
      val nextCustomPath =
        when {
          copiedPath != null -> copiedPath
          removeAvatar || useBugattiPreset -> null
          else -> current.customAvatarPath
        }
      val cleanDisplay = displayName.trim().ifBlank { current.displayName }
      val cleanUsername =
        username.trim().lowercase().replace(Regex("[^a-z0-9._]"), "").ifBlank { current.username }
      repo.saveAccount(
        current.copy(
          displayName = cleanDisplay,
          fullName = cleanDisplay.takeIf { !it.equals("abinet", ignoreCase = true) } ?: "Abinet Adisu",
          username = cleanUsername,
          bio = bio.trim().ifBlank { "New on Abigram." },
          initials = computeInitials(cleanDisplay),
          avatarKey = nextAvatarKey,
          customAvatarPath = nextCustomPath,
        )
      )
      navStateFlow.update { it.copy(showEditProfileSheet = false) }
      refreshDeviceInfo()
      toast("Profile updated")
    }
  }

  // Settings
  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repo.saveSettings(uiState.value.settings.copy(themeMode = mode)) }
  }

  fun setAccentPreset(accent: AccentPreset) {
    viewModelScope.launch { repo.saveSettings(uiState.value.settings.copy(accentPreset = accent)) }
  }

  fun updateNotifications(transform: (NotificationPrefs) -> NotificationPrefs) {
    val current = uiState.value.settings
    viewModelScope.launch { repo.saveSettings(current.copy(notifications = transform(current.notifications))) }
  }

  fun sendTestAlert() {
    val prefs = uiState.value.settings.notifications
    val soundLabel = if (prefs.sound) "with sound" else "muted"
    toast("Test notification sent ($soundLabel)")
  }

  fun setVisibility(visibility: VisibilityMode) {
    val current = uiState.value.settings
    viewModelScope.launch { repo.saveSettings(current.copy(privacy = current.privacy.copy(visibility = visibility))) }
  }

  fun setMessageRequests(mode: MessageRequestMode) {
    val current = uiState.value.settings
    viewModelScope.launch { repo.saveSettings(current.copy(privacy = current.privacy.copy(messageRequests = mode))) }
  }

  fun setAutoLock(enabled: Boolean) {
    val current = uiState.value.settings
    viewModelScope.launch { repo.saveSettings(current.copy(privacy = current.privacy.copy(autoLock = enabled))) }
  }

  fun resetAllData() {
    viewModelScope.launch {
      repo.resetAllData()
      navStateFlow.value = LocalNavState()
      refreshDeviceInfo()
      toast("All local app data reset to defaults")
    }
  }
}
