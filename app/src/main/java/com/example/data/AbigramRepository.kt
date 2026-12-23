package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import com.example.data.local.AbigramDatabase
import com.example.data.local.AbigramPreferences
import com.example.data.local.CommentEntity
import com.example.data.local.MessageEntity
import com.example.data.local.PostEntity
import com.example.data.local.ShortEntity
import com.example.data.local.StoredPreferences
import com.example.data.local.StoryEntity
import com.example.data.local.ThreadEntity
import com.example.data.model.AccountProfile
import com.example.data.model.AppSettings
import com.example.data.model.AuthState
import com.example.data.model.ChatMessage
import com.example.data.model.CommentItem
import com.example.data.model.DeviceInfoSnapshot
import com.example.data.model.FeedPost
import com.example.data.model.PersonThread
import com.example.data.model.ProfileStory
import com.example.data.model.ShortItem
import com.example.data.model.formatDuration
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AbigramRepository(private val context: Context) {
  private val db = AbigramDatabase.getInstance(context)
  private val dao = db.dao()
  val preferences = AbigramPreferences(context)

  val prefsFlow: Flow<StoredPreferences> = preferences.preferencesFlow

  val postsFlow: Flow<List<PostEntity>> = dao.observePosts()
  val shortsFlow: Flow<List<ShortEntity>> = dao.observeShorts()
  val storiesFlow: Flow<List<ProfileStory>> =
    dao.observeStories().map { list ->
      list.map {
        ProfileStory(
          id = it.id,
          authorUsername = it.authorUsername,
          authorName = it.authorName,
          initials = it.initials,
          title = it.title,
          caption = it.caption,
          imageKey = it.imageKey,
          imagePath = it.imagePath,
          quoteTheme = it.quoteTheme,
          mediaType = it.mediaType,
          durationSec = it.durationSec,
          views = it.views,
          liked = it.liked,
          likes = it.likes,
          createdAt = it.createdAt,
          sourceId = it.sourceId,
          seen = it.seen,
        )
      }
    }
  val commentsFlow: Flow<List<CommentEntity>> = dao.observeComments()
  val threadsFlow: Flow<List<PersonThread>> =
    dao.observeThreads().map { list ->
      list.map {
        PersonThread(
          username = it.username,
          name = it.name,
          role = it.role,
          initials = it.initials,
          following = it.following,
          followsYou = it.followsYou,
          followersCount = it.followersCount,
        )
      }
    }
  val messagesFlow: Flow<List<ChatMessage>> =
    dao.observeMessages().map { list ->
      list.map {
        ChatMessage(it.id, it.threadUsername, it.senderUsername, it.text, it.timeLabel, it.createdAt)
      }
    }

  suspend fun ensureSeeded() {
    val currentPrefs = preferences.preferencesFlow.first()
    if (!currentPrefs.seeded || (dao.countPosts() == 0 && dao.countShorts() == 0)) {
      seedDefaultContent()
      preferences.markSeeded()
    } else {
      if (dao.countStories() == 0) {
        seedDefaultStories()
      }
      if (currentPrefs.auth.loggedIn &&
        !currentPrefs.auth.passwordHash.isNullOrBlank() &&
        currentPrefs.settings.privacy.autoLock
      ) {
        preferences.updateAuth(currentPrefs.auth.copy(locked = true))
      }
    }
  }

  private suspend fun seedDefaultStories() {
    val now = System.currentTimeMillis()
    dao.upsertStories(
      listOf(
        StoryEntity(
          id = "story-seed-bugatti",
          authorUsername = "abinet0998",
          authorName = "Abinet Adisu",
          initials = "AA",
          title = "Night Drive",
          caption = "Night in the city. #cars",
          imageKey = "car",
          imagePath = null,
          quoteTheme = null,
          mediaType = "photo",
          durationSec = 6,
          views = 14,
          liked = false,
          likes = 3,
          createdAt = now - 2_400_000L,
          sourceId = "post-car-1",
          seen = false,
        ),
        StoryEntity(
          id = "story-seed-motivation",
          authorUsername = "abinet0998",
          authorName = "Abinet Adisu",
          initials = "AA",
          title = "Motivation",
          caption = "Big dreams. Good plan. Real action. #motivation",
          imageKey = "motivation",
          imagePath = null,
          quoteTheme = null,
          mediaType = "short",
          durationSec = 8,
          views = 28,
          liked = true,
          likes = 7,
          createdAt = now - 1_200_000L,
          sourceId = "short-motivation-1",
          seen = false,
        ),
      )
    )
  }

  private suspend fun seedDefaultContent() {
    val now = System.currentTimeMillis()

    dao.upsertThreads(
      listOf(
        ThreadEntity(
          username = "abigram",
          name = "Abigram",
          role = "Founder",
          initials = "A",
          following = false,
          followsYou = true,
          followersCount = 128,
        )
      )
    )

    dao.upsertPosts(
      listOf(
        PostEntity(
          id = "post-car-1",
          authorUsername = "abinet0998",
          authorName = "Abinet Adisu",
          initials = "AA",
          timeLabel = "1h",
          imageKey = "car",
          imagePath = null,
          quoteTheme = null,
          altText = "A yellow sports car in a rainy neon-lit city street at night",
          caption = "Night in the city. #cars",
          likes = 0,
          liked = false,
          saved = false,
          createdAt = now - 3_600_000L,
          canDelete = false,
        )
      )
    )

    dao.upsertShorts(
      listOf(
        ShortEntity(
          id = "short-motivation-1",
          authorUsername = "abinet0998",
          authorName = "Abinet Adisu",
          initials = "AA",
          badge = "Short",
          durationLabel = "1:00",
          durationSec = 60,
          imageKey = "motivation",
          imagePath = null,
          quoteTheme = null,
          altText = "Golden hour sunrise over misty mountain ridge",
          caption = "Big dreams. Good plan. Real action. #motivation",
          views = 24,
          likes = 1,
          liked = true,
          saved = true,
          favorited = false,
          createdAt = now - 500_000L,
        ),
        ShortEntity(
          id = "short-morning-2",
          authorUsername = "abigram",
          authorName = "Abigram",
          initials = "A",
          badge = "Sample",
          durationLabel = "0:08",
          durationSec = 8,
          imageKey = "morning",
          imagePath = null,
          quoteTheme = null,
          altText = "Soft coral and gold sunrise over misty rolling hills",
          caption = "Sample short: morning colors. #sample",
          views = 12,
          likes = 0,
          liked = false,
          saved = false,
          favorited = false,
          createdAt = now - 400_000L,
        ),
        ShortEntity(
          id = "short-poster-3",
          authorUsername = "abigram",
          authorName = "Abigram",
          initials = "A",
          badge = "Sample",
          durationLabel = "0:08",
          durationSec = 8,
          imageKey = "poster",
          imagePath = null,
          quoteTheme = null,
          altText = "Geometric poster sketch on wooden studio desk",
          caption = "Sample short: poster sketch. #design",
          views = 9,
          likes = 0,
          liked = false,
          saved = false,
          favorited = false,
          createdAt = now - 300_000L,
        ),
        ShortEntity(
          id = "short-match-4",
          authorUsername = "abigram",
          authorName = "Abigram",
          initials = "A",
          badge = "Sample",
          durationLabel = "0:08",
          durationSec = 8,
          imageKey = "matchday",
          imagePath = null,
          quoteTheme = null,
          altText = "Evening floodlit football stadium pitch",
          caption = "Sample short: match day. #sample",
          views = 15,
          likes = 0,
          liked = false,
          saved = false,
          favorited = false,
          createdAt = now - 200_000L,
        ),
        ShortEntity(
          id = "short-books-5",
          authorUsername = "abigram",
          authorName = "Abigram",
          initials = "A",
          badge = "Sample",
          durationLabel = "0:08",
          durationSec = 8,
          imageKey = "books",
          imagePath = null,
          quoteTheme = null,
          altText = "Stacked hardcover books under warm brass desk lamp",
          caption = "Sample short: reading list. #books",
          views = 11,
          likes = 0,
          liked = false,
          saved = false,
          favorited = false,
          createdAt = now - 100_000L,
        ),
      )
    )

    seedDefaultStories()

    dao.upsertComments(
      listOf(
        CommentEntity(
          id = "c-seed-1",
          targetId = "short-motivation-1",
          targetType = "short",
          authorUsername = "abigram",
          text = "Strong start. Welcome to Abigram!",
          timeLabel = "42m",
          createdAt = now - 2_520_000L,
        )
      )
    )

    dao.upsertMessages(
      listOf(
        MessageEntity(
          id = "m-welcome-1",
          threadUsername = "abigram",
          senderUsername = "abigram",
          text =
            "Welcome to Abigram! You can post photos, watch Shorts, add any photo or video to Profile Stories, follow creators, and set an App Password in Settings.",
          timeLabel = "1h",
          createdAt = now - 3_600_000L,
        )
      )
    )
  }

  suspend fun saveAuth(auth: AuthState) = preferences.updateAuth(auth)

  suspend fun saveAccount(account: AccountProfile) = preferences.updateAccount(account)

  suspend fun saveSettings(settings: AppSettings) = preferences.updateSettings(settings)

  suspend fun createPost(
    account: AccountProfile,
    caption: String,
    imageKey: String?,
    imagePath: String?,
    quoteTheme: String?,
  ) {
    dao.upsertPost(
      PostEntity(
        id = "post-${UUID.randomUUID()}",
        authorUsername = account.username,
        authorName = account.fullName.ifBlank { account.displayName },
        initials = account.initials,
        timeLabel = "Just now",
        imageKey = imageKey,
        imagePath = imagePath,
        quoteTheme = quoteTheme,
        altText = caption.ifBlank { "Shared post on Abigram" },
        caption = caption.trim(),
        likes = 0,
        liked = false,
        saved = false,
        createdAt = System.currentTimeMillis(),
        canDelete = true,
      )
    )
  }

  suspend fun createShort(
    account: AccountProfile,
    caption: String,
    durationSec: Int,
    imageKey: String?,
    imagePath: String?,
    quoteTheme: String?,
  ) {
    dao.upsertShort(
      ShortEntity(
        id = "short-${UUID.randomUUID()}",
        authorUsername = account.username,
        authorName = account.fullName.ifBlank { account.displayName },
        initials = account.initials,
        badge = "Short",
        durationLabel = formatDuration(durationSec),
        durationSec = durationSec,
        imageKey = imageKey,
        imagePath = imagePath,
        quoteTheme = quoteTheme,
        altText = caption.ifBlank { "Shared short on Abigram" },
        caption = caption.trim(),
        views = 0,
        likes = 0,
        liked = false,
        saved = false,
        favorited = false,
        createdAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun createStory(
    account: AccountProfile,
    title: String,
    caption: String,
    imageKey: String?,
    imagePath: String?,
    quoteTheme: String?,
    mediaType: String,
    durationSec: Int,
    sourceId: String? = null,
  ) {
    val cleanTitle =
      title.trim().ifBlank {
        caption.trim().split(Regex("\\s+")).take(2).joinToString(" ").ifBlank { "Story" }
      }
    dao.upsertStory(
      StoryEntity(
        id = "story-${UUID.randomUUID()}",
        authorUsername = account.username,
        authorName = account.fullName.ifBlank { account.displayName },
        initials = account.initials,
        title = cleanTitle.take(18),
        caption = caption.trim().ifBlank { "Added to Profile Stories" },
        imageKey = imageKey,
        imagePath = imagePath,
        quoteTheme = quoteTheme,
        mediaType = mediaType,
        durationSec = durationSec.coerceIn(5, 15),
        views = 0,
        liked = false,
        likes = 0,
        createdAt = System.currentTimeMillis(),
        sourceId = sourceId,
        seen = false,
      )
    )
  }

  suspend fun markStoryViewed(storyId: String) {
    dao.markStoryViewed(storyId)
  }

  suspend fun toggleStoryLike(story: ProfileStory) {
    val nextLiked = !story.liked
    val nextLikes = (story.likes + if (nextLiked) 1 else -1).coerceAtLeast(0)
    dao.updateStoryLike(story.id, nextLiked, nextLikes)
  }

  suspend fun deleteStory(storyId: String) {
    dao.deleteStory(storyId)
  }

  suspend fun deletePost(postId: String) {
    dao.deleteCommentsForTarget(postId)
    dao.deletePost(postId)
  }

  suspend fun togglePostLike(post: FeedPost) {
    val nextLiked = !post.liked
    val nextLikes = (post.likes + if (nextLiked) 1 else -1).coerceAtLeast(0)
    dao.updatePostLike(post.id, nextLiked, nextLikes)
  }

  suspend fun togglePostSaved(post: FeedPost) {
    dao.updatePostSaved(post.id, !post.saved)
  }

  suspend fun incrementShortViews(shortId: String) {
    dao.incrementShortViews(shortId)
  }

  suspend fun toggleShortLike(shortItem: ShortItem) {
    val nextLiked = !shortItem.liked
    val nextLikes = (shortItem.likes + if (nextLiked) 1 else -1).coerceAtLeast(0)
    dao.updateShortLike(shortItem.id, nextLiked, nextLikes)
  }

  suspend fun toggleShortSaved(shortItem: ShortItem) {
    dao.updateShortSaved(shortItem.id, !shortItem.saved)
  }

  suspend fun toggleShortFavorite(shortItem: ShortItem) {
    dao.updateShortFavorite(shortItem.id, !shortItem.favorited)
  }

  suspend fun addComment(
    targetId: String,
    targetType: String,
    authorUsername: String,
    text: String,
  ) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    dao.upsertComment(
      CommentEntity(
        id = "c-${UUID.randomUUID()}",
        targetId = targetId,
        targetType = targetType,
        authorUsername = authorUsername,
        text = clean,
        timeLabel = "now",
        createdAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deleteComment(commentId: String) {
    dao.deleteComment(commentId)
  }

  suspend fun toggleFollowing(thread: PersonThread) {
    val nextFollowing = !thread.following
    val nextCount = (thread.followersCount + if (nextFollowing) 1 else -1).coerceAtLeast(0)
    dao.updateThreadFollowing(thread.username, nextFollowing, nextCount)
  }

  suspend fun sendMessage(threadUsername: String, senderUsername: String, text: String): Int {
    val clean = text.trim()
    if (clean.isEmpty()) return 0
    dao.upsertMessage(
      MessageEntity(
        id = "m-${UUID.randomUUID()}",
        threadUsername = threadUsername,
        senderUsername = senderUsername,
        text = clean,
        timeLabel = "now",
        createdAt = System.currentTimeMillis(),
      )
    )
    return dao.countMessagesInThread(threadUsername)
  }

  suspend fun copyMediaToAppStorage(uri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val dir = File(context.filesDir, "media").apply { mkdirs() }
        val target = File(dir, "img_${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
          target.outputStream().use { output -> input.copyTo(output) }
        } ?: return@withContext null
        target.absolutePath
      }.getOrNull()
    }

  suspend fun resetAllData() {
    withContext(Dispatchers.IO) {
      dao.clearComments()
      dao.clearMessages()
      dao.clearPosts()
      dao.clearShorts()
      dao.clearStories()
      dao.clearThreads()
      File(context.filesDir, "media").deleteRecursively()
      preferences.clearAll()
      seedDefaultContent()
      preferences.markSeeded()
    }
  }

  suspend fun collectDeviceInfo(): DeviceInfoSnapshot =
    withContext(Dispatchers.IO) {
      val cm = context.getSystemService(ConnectivityManager::class.java)
      val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
      val online =
        caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
          caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
      val networkLabel =
        when {
          !online -> "Offline"
          caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
          caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
          caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
          else -> "Online"
        }

      val metrics = context.resources.displayMetrics
      val dbFile = context.getDatabasePath(AbigramDatabase.DB_NAME)
      val dbBytes =
        listOf(dbFile, File(dbFile.path + "-wal"), File(dbFile.path + "-shm"))
          .sumOf { if (it.exists()) it.length() else 0L }
      val mediaDir = File(context.filesDir, "media")
      val mediaBytes =
        if (mediaDir.exists()) mediaDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        else 0L
      val dsFile = File(context.filesDir, "datastore/abigram_preferences.preferences_pb")
      val dsBytes = if (dsFile.exists()) dsFile.length() else 0L
      val totalKb = ((dbBytes + mediaBytes + dsBytes) / 1024L).coerceAtLeast(1L)

      DeviceInfoSnapshot(
        manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
        model = Build.MODEL,
        androidVersion = "Android ${Build.VERSION.RELEASE}",
        sdkInt = Build.VERSION.SDK_INT,
        resolution = "${metrics.widthPixels} × ${metrics.heightPixels} px",
        online = online,
        networkLabel = networkLabel,
        storageUsedKb = totalKb,
      )
    }
}

fun mapPostsWithComments(
  posts: List<PostEntity>,
  comments: List<CommentEntity>,
): List<FeedPost> {
  val byPost =
    comments
      .filter { it.targetType == "post" }
      .groupBy { it.targetId }
      .mapValues { entry ->
        entry.value.map {
          CommentItem(it.id, it.targetId, it.targetType, it.authorUsername, it.text, it.timeLabel, it.createdAt)
        }
      }
  return posts.map {
    FeedPost(
      id = it.id,
      authorUsername = it.authorUsername,
      authorName = it.authorName,
      initials = it.initials,
      timeLabel = it.timeLabel,
      imageKey = it.imageKey,
      imagePath = it.imagePath,
      quoteTheme = it.quoteTheme,
      altText = it.altText,
      caption = it.caption,
      likes = it.likes,
      liked = it.liked,
      saved = it.saved,
      comments = byPost[it.id].orEmpty(),
      createdAt = it.createdAt,
      canDelete = it.canDelete,
    )
  }
}

fun mapShortsWithComments(
  shorts: List<ShortEntity>,
  comments: List<CommentEntity>,
): List<ShortItem> {
  val byShort =
    comments
      .filter { it.targetType == "short" }
      .groupBy { it.targetId }
      .mapValues { entry ->
        entry.value.map {
          CommentItem(it.id, it.targetId, it.targetType, it.authorUsername, it.text, it.timeLabel, it.createdAt)
        }
      }
  return shorts.map {
    ShortItem(
      id = it.id,
      authorUsername = it.authorUsername,
      authorName = it.authorName,
      initials = it.initials,
      badge = it.badge,
      durationLabel = it.durationLabel,
      durationSec = it.durationSec,
      imageKey = it.imageKey,
      imagePath = it.imagePath,
      quoteTheme = it.quoteTheme,
      altText = it.altText,
      caption = it.caption,
      views = it.views,
      likes = it.likes,
      liked = it.liked,
      saved = it.saved,
      favorited = it.favorited,
      comments = byShort[it.id].orEmpty(),
      createdAt = it.createdAt,
    )
  }
}
