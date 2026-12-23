package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountProfile
import com.example.data.model.FeedPost
import com.example.data.model.PersonThread
import com.example.data.model.ProfileStory
import com.example.data.model.formatCount
import com.example.ui.components.AvatarView
import com.example.ui.components.MediaOrQuoteSurface
import com.example.ui.components.ProfileStoriesRow
import com.example.ui.theme.AbigramThemeExtras
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
  account: AccountProfile,
  posts: List<FeedPost>,
  stories: List<ProfileStory>,
  threads: List<PersonThread>,
  hashtags: List<String>,
  activeHashtag: String?,
  onSelectHashtag: (String?) -> Unit,
  onToggleLike: (FeedPost, Boolean) -> Unit,
  onToggleSaved: (FeedPost) -> Unit,
  onAddPostToStory: (FeedPost) -> Unit,
  onAddNewStory: () -> Unit,
  onOpenStory: (Int) -> Unit,
  onToggleFollow: (PersonThread) -> Unit,
  onOpenComments: (FeedPost) -> Unit,
  onDeletePost: (String) -> Unit,
  onWatchShorts: () -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
      contentPadding = PaddingValues(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Stories strip at top of Home feed
      item {
        ProfileStoriesRow(
          stories = stories,
          onAddStory = onAddNewStory,
          onOpenStory = onOpenStory,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
      }

      // Dynamic Hashtag Filters
      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = activeHashtag == null,
              onClick = { onSelectHashtag(null) },
              label = { Text("All") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.testTag("hashtag_chip_all"),
            )
          }
          items(hashtags) { tag ->
            FilterChip(
              selected = activeHashtag == tag,
              onClick = { onSelectHashtag(tag) },
              label = { Text(tag) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.testTag("hashtag_chip_${tag.removePrefix("#")}"),
            )
          }
        }
      }

      if (posts.isEmpty()) {
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("No posts match this tag", style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(6.dp))
              Text(
                "Select All or publish a new photo or note post.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(12.dp))
              TextButton(onClick = { onSelectHashtag(null) }) { Text("Show all posts") }
            }
          }
        }
      } else {
        items(posts, key = { it.id }) { post ->
          val authorThread = threads.firstOrNull { it.username == post.authorUsername }
          FeedPostCard(
            post = post,
            isCurrentUser = post.authorUsername == account.username,
            authorThread = authorThread,
            avatarKey = if (post.authorUsername == account.username) account.avatarKey else null,
            customAvatarPath =
              if (post.authorUsername == account.username) account.customAvatarPath else null,
            onHashtagClick = { tag -> onSelectHashtag(tag) },
            onToggleLike = { forceLike -> onToggleLike(post, forceLike) },
            onToggleSaved = { onToggleSaved(post) },
            onAddToStory = { onAddPostToStory(post) },
            onToggleFollow = { authorThread?.let(onToggleFollow) },
            onOpenComments = { onOpenComments(post) },
            onDelete = { onDeletePost(post.id) },
            onShare = {
              val shareText = "${post.authorName} on Abigram.: ${post.caption}"
              val intent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, shareText)
                }
              context.startActivity(Intent.createChooser(intent, "Share Abigram post"))
              onNotify("Share dialog opened")
            },
            onWatchShorts = onWatchShorts,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun FeedPostCard(
  post: FeedPost,
  isCurrentUser: Boolean,
  authorThread: PersonThread?,
  avatarKey: String?,
  customAvatarPath: String?,
  onHashtagClick: (String) -> Unit,
  onToggleLike: (forceLikeOnly: Boolean) -> Unit,
  onToggleSaved: () -> Unit,
  onAddToStory: () -> Unit,
  onToggleFollow: () -> Unit,
  onOpenComments: () -> Unit,
  onDelete: () -> Unit,
  onShare: () -> Unit,
  onWatchShorts: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showHeartBurst by remember { mutableStateOf(false) }

  LaunchedEffect(showHeartBurst) {
    if (showHeartBurst) {
      delay(700L)
      showHeartBurst = false
    }
  }

  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      modifier
        .fillMaxWidth()
        .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large)
        .testTag("post_card_${post.id}"),
  ) {
    Column {
      // Author header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AvatarView(
          initials = post.initials,
          avatarKey = avatarKey,
          customAvatarPath = customAvatarPath,
          size = 40.dp,
          isFounder = post.authorUsername == "abigram",
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = post.authorName,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              "@${post.authorUsername} · ${post.timeLabel}" +
                (authorThread?.let { " · ${formatCount(it.followersCount)} followers" } ?: ""),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (authorThread != null && !isCurrentUser) {
          OutlinedButton(
            onClick = onToggleFollow,
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor =
                  if (authorThread.following) Color.Transparent
                  else MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
              ),
            modifier = Modifier.testTag("post_follow_${post.id}"),
          ) {
            Text(
              text = if (authorThread.following) "Following" else "Follow",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
        IconButton(onClick = onShare, modifier = Modifier.testTag("post_share_${post.id}")) {
          Icon(
            Icons.Filled.Share,
            contentDescription = "Share post",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (isCurrentUser && post.canDelete) {
          IconButton(onClick = onDelete, modifier = Modifier.testTag("post_delete_${post.id}")) {
            Icon(
              Icons.Filled.DeleteOutline,
              contentDescription = "Delete post",
              tint = AbigramThemeExtras.colors.danger,
            )
          }
        }
      }

      // 4:3 Media or Quote card with double-tap like burst
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(4f / 3f)
            .background(MaterialTheme.colorScheme.secondary)
            .pointerInput(post.id) {
              detectTapGestures(
                onDoubleTap = {
                  onToggleLike(true)
                  showHeartBurst = true
                }
              )
            },
        contentAlignment = Alignment.Center,
      ) {
        MediaOrQuoteSurface(
          imageKey = post.imageKey,
          imagePath = post.imagePath,
          quoteTheme = post.quoteTheme,
          caption = post.caption,
          contentDescription = post.altText.ifBlank { post.caption },
          modifier = Modifier.fillMaxSize(),
        )
        androidx.compose.animation.AnimatedVisibility(
          visible = showHeartBurst,
          enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
          exit = fadeOut() + scaleOut(),
        ) {
          Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = AbigramThemeExtras.colors.likeActive,
            modifier = Modifier.size(92.dp),
          )
        }
      }

      // Action bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { onToggleLike(false) },
          modifier = Modifier.testTag("post_like_${post.id}"),
        ) {
          Icon(
            imageVector = if (post.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (post.liked) "Unlike post" else "Like post",
            tint =
              if (post.liked) AbigramThemeExtras.colors.likeActive
              else MaterialTheme.colorScheme.onSurface,
          )
        }
        IconButton(
          onClick = onOpenComments,
          modifier = Modifier.testTag("post_comment_${post.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ChatBubbleOutline,
            contentDescription = "Comments",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
        IconButton(
          onClick = onToggleSaved,
          modifier = Modifier.testTag("post_save_${post.id}"),
        ) {
          Icon(
            imageVector = if (post.saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (post.saved) "Unsave post" else "Save post",
            tint =
              if (post.saved) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurface,
          )
        }
        IconButton(
          onClick = onAddToStory,
          modifier = Modifier.testTag("post_add_story_${post.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.AddCircleOutline,
            contentDescription = "Add photo to Profile Stories",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        Spacer(Modifier.weight(1f))
        TextButton(
          onClick = onWatchShorts,
          modifier = Modifier.testTag("post_watch_shorts_${post.id}"),
        ) {
          Text("Watch Shorts")
          Spacer(Modifier.width(4.dp))
          Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      // Counts & Caption
      Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) {
        Text(
          text =
            "${post.likes} ${if (post.likes == 1) "like" else "likes"} · ${post.comments.size} ${if (post.comments.size == 1) "comment" else "comments"}",
          style = MaterialTheme.typography.labelLarge,
        )
        Spacer(Modifier.height(4.dp))
        HashtagCaptionText(
          authorUsername = post.authorUsername,
          caption = post.caption,
          onHashtagClick = onHashtagClick,
        )
      }
    }
  }
}

@Suppress("DEPRECATION")
@Composable
fun HashtagCaptionText(
  authorUsername: String,
  caption: String,
  onHashtagClick: (String) -> Unit,
  textColor: Color = MaterialTheme.colorScheme.onSurface,
  modifier: Modifier = Modifier,
) {
  val accent = MaterialTheme.colorScheme.primary
  val annotated =
    remember(authorUsername, caption, accent, textColor) {
      buildAnnotatedString {
        pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = textColor))
        append(authorUsername)
        pop()
        append(" ")
        val regex = Regex("#([A-Za-z0-9_]+)")
        var lastIndex = 0
        for (match in regex.findAll(caption)) {
          if (match.range.first > lastIndex) {
            append(caption.substring(lastIndex, match.range.first))
          }
          val tag = match.value.lowercase()
          pushStringAnnotation(tag = "HASHTAG", annotation = tag)
          pushStyle(SpanStyle(color = accent, fontWeight = FontWeight.SemiBold))
          append(match.value)
          pop()
          pop()
          lastIndex = match.range.last + 1
        }
        if (lastIndex < caption.length) {
          append(caption.substring(lastIndex))
        }
      }
    }

  ClickableText(
    text = annotated,
    style = MaterialTheme.typography.bodyMedium.copy(color = textColor),
    modifier = modifier,
    onClick = { offset ->
      annotated
        .getStringAnnotations(tag = "HASHTAG", start = offset, end = offset)
        .firstOrNull()
        ?.let { onHashtagClick(it.item) }
    },
  )
}
