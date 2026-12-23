package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountProfile
import com.example.data.model.PersonThread
import com.example.data.model.ShortItem
import com.example.data.model.formatCount
import com.example.data.model.formatDuration
import com.example.ui.components.AvatarView
import com.example.ui.components.MediaOrQuoteSurface
import com.example.ui.theme.AbigramThemeExtras
import kotlinx.coroutines.delay

@Composable
fun ShortsScreen(
  account: AccountProfile,
  shorts: List<ShortItem>,
  activeIndex: Int,
  threads: List<PersonThread>,
  onSelectIndex: (Int) -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onRecordView: (String) -> Unit,
  onToggleLike: (ShortItem) -> Unit,
  onToggleSaved: (ShortItem) -> Unit,
  onToggleFavorite: (ShortItem) -> Unit,
  onAddShortToStory: (ShortItem) -> Unit,
  onOpenComments: (ShortItem) -> Unit,
  onToggleFollow: (PersonThread) -> Unit,
  onNewShort: () -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (shorts.isEmpty()) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("No Shorts yet", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onNewShort) {
          Icon(Icons.Filled.Add, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("New short")
        }
      }
    }
    return
  }

  val safeIndex = activeIndex.coerceIn(0, shorts.lastIndex)
  val currentShort = shorts[safeIndex]
  val authorThread = threads.firstOrNull { it.username == currentShort.authorUsername }

  var isPlaying by remember(currentShort.id) { mutableStateOf(true) }
  var elapsedSec by remember(currentShort.id) { mutableFloatStateOf(0f) }

  // Record a view once whenever the active short changes
  LaunchedEffect(currentShort.id) {
    onRecordView(currentShort.id)
  }

  LaunchedEffect(currentShort.id, isPlaying) {
    if (!isPlaying) return@LaunchedEffect
    while (elapsedSec < currentShort.durationSec.toFloat()) {
      delay(100L)
      elapsedSec = (elapsedSec + 0.1f).coerceAtMost(currentShort.durationSec.toFloat())
    }
    onNext()
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 780.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.Top,
      ) {
        ShortsPlayerCard(
          shortItem = currentShort,
          totalShorts = shorts.size,
          activeIndex = safeIndex,
          account = account,
          authorThread = authorThread,
          isPlaying = isPlaying,
          elapsedSec = elapsedSec,
          onTogglePlay = { isPlaying = !isPlaying },
          onNext = onNext,
          onPrevious = onPrevious,
          onToggleLike = { onToggleLike(currentShort) },
          onToggleSaved = { onToggleSaved(currentShort) },
          onToggleFavorite = { onToggleFavorite(currentShort) },
          onAddToStory = { onAddShortToStory(currentShort) },
          onOpenComments = { onOpenComments(currentShort) },
          onToggleFollow = { authorThread?.let(onToggleFollow) },
          onNotify = onNotify,
          modifier = Modifier.fillMaxHeight().aspectRatio(9f / 16f),
        )

        UpNextQueuePane(
          shorts = shorts,
          activeIndex = safeIndex,
          onSelectIndex = onSelectIndex,
          onNewShort = onNewShort,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        item {
          ShortsPlayerCard(
            shortItem = currentShort,
            totalShorts = shorts.size,
            activeIndex = safeIndex,
            account = account,
            authorThread = authorThread,
            isPlaying = isPlaying,
            elapsedSec = elapsedSec,
            onTogglePlay = { isPlaying = !isPlaying },
            onNext = onNext,
            onPrevious = onPrevious,
            onToggleLike = { onToggleLike(currentShort) },
            onToggleSaved = { onToggleSaved(currentShort) },
            onToggleFavorite = { onToggleFavorite(currentShort) },
            onAddToStory = { onAddShortToStory(currentShort) },
            onOpenComments = { onOpenComments(currentShort) },
            onToggleFollow = { authorThread?.let(onToggleFollow) },
            onNotify = onNotify,
            modifier = Modifier.fillMaxWidth().aspectRatio(9f / 16f),
          )
        }

        item {
          UpNextQueueSection(
            shorts = shorts,
            activeIndex = safeIndex,
            onSelectIndex = onSelectIndex,
            onNewShort = onNewShort,
          )
        }
      }
    }
  }
}

@Composable
private fun ShortsPlayerCard(
  shortItem: ShortItem,
  totalShorts: Int,
  activeIndex: Int,
  account: AccountProfile,
  authorThread: PersonThread?,
  isPlaying: Boolean,
  elapsedSec: Float,
  onTogglePlay: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onToggleLike: () -> Unit,
  onToggleSaved: () -> Unit,
  onToggleFavorite: () -> Unit,
  onAddToStory: () -> Unit,
  onOpenComments: () -> Unit,
  onToggleFollow: () -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val kenBurns = rememberInfiniteTransition(label = "ken_burns")
  val scale by
    kenBurns.animateFloat(
      initialValue = 1.0f,
      targetValue = 1.09f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 8_500, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "kb_scale",
    )
  val panY by
    kenBurns.animateFloat(
      initialValue = -10f,
      targetValue = 10f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 8_500, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "kb_pan",
    )

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(24.dp))
        .background(Color.Black)
        .border(1.dp, AbigramThemeExtras.colors.border, RoundedCornerShape(24.dp))
        .pointerInput(shortItem.id) { detectTapGestures(onTap = { onTogglePlay() }) }
        .testTag("shorts_player_stage"),
  ) {
    MediaOrQuoteSurface(
      imageKey = shortItem.imageKey,
      imagePath = shortItem.imagePath,
      quoteTheme = shortItem.quoteTheme,
      caption = shortItem.caption,
      contentDescription = shortItem.altText.ifBlank { shortItem.caption },
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          scaleX = if (isPlaying) scale else 1.02f
          scaleY = if (isPlaying) scale else 1.02f
          translationY = if (isPlaying) panY else 0f
        },
    )

    // Top & bottom scrim gradients
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(110.dp)
          .align(Alignment.TopCenter)
          .background(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent))
          )
    )
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(220.dp)
          .align(Alignment.BottomCenter)
          .background(
            Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)))
          )
    )

    // Segmented progress bar & badge header
    Column(
      modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        val ratio = (elapsedSec / shortItem.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
        repeat(totalShorts) { idx ->
          Box(
            modifier =
              Modifier.weight(1f)
                .height(3.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.35f))
          ) {
            val fill =
              when {
                idx < activeIndex -> 1f
                idx == activeIndex -> ratio
                else -> 0f
              }
            if (fill > 0f) {
              Box(
                modifier =
                  Modifier.fillMaxWidth(fill)
                    .fillMaxHeight()
                    .background(Color.White, CircleShape)
              )
            }
          }
        }
      }

      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color.Black.copy(alpha = 0.45f),
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = shortItem.badge,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Surface(
          color = Color.Black.copy(alpha = 0.45f),
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = "${formatDuration(elapsedSec.toInt())} / ${shortItem.durationLabel}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }

    // Center Paused overlay
    AnimatedVisibility(
      visible = !isPlaying,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.Center),
    ) {
      Surface(
        color = Color.Black.copy(alpha = 0.55f),
        shape = CircleShape,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = "Paused", tint = Color.White)
          Spacer(Modifier.width(6.dp))
          Text("Paused", color = Color.White, style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Right vertical action rail: Views strictly BEFORE Like, plus Add to Story
    Column(
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(end = 10.dp, bottom = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(onClick = onPrevious, modifier = Modifier.testTag("shorts_prev_button")) {
        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Previous short", tint = Color.White)
      }
      IconButton(onClick = onNext, modifier = Modifier.testTag("shorts_next_button")) {
        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Next short", tint = Color.White)
      }

      // Views indicator BEFORE Likes
      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 2.dp)) {
        Icon(
          Icons.Filled.Visibility,
          contentDescription = "Views",
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = formatCount(shortItem.views),
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
          color = Color.White,
        )
      }

      ShortActionItem(
        icon = if (shortItem.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
        label = formatCount(shortItem.likes),
        tint = if (shortItem.liked) AbigramThemeExtras.colors.likeActive else Color.White,
        contentDescription = "Like short",
        testTag = "shorts_like_button",
        onClick = onToggleLike,
      )
      ShortActionItem(
        icon = Icons.Outlined.ChatBubbleOutline,
        label = shortItem.comments.size.toString(),
        tint = Color.White,
        contentDescription = "Comments",
        testTag = "shorts_comment_button",
        onClick = onOpenComments,
      )
      ShortActionItem(
        icon = if (shortItem.favorited) Icons.Filled.Star else Icons.Outlined.StarOutline,
        label = if (shortItem.favorited) "Star" else "Fav",
        tint = if (shortItem.favorited) AbigramThemeExtras.colors.favoriteActive else Color.White,
        contentDescription = "Favorite short",
        testTag = "shorts_favorite_button",
        onClick = onToggleFavorite,
      )
      ShortActionItem(
        icon = if (shortItem.saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
        label = if (shortItem.saved) "Saved" else "Save",
        tint = if (shortItem.saved) MaterialTheme.colorScheme.primary else Color.White,
        contentDescription = "Save short",
        testTag = "shorts_save_button",
        onClick = onToggleSaved,
      )
      ShortActionItem(
        icon = Icons.Filled.AddCircleOutline,
        label = "Story",
        tint = Color.White,
        contentDescription = "Add Short to Profile Stories",
        testTag = "shorts_add_story_button",
        onClick = onAddToStory,
      )
      ShortActionItem(
        icon = Icons.Filled.Share,
        label = "Share",
        tint = Color.White,
        contentDescription = "Share short",
        testTag = "shorts_share_button",
        onClick = {
          val intent =
            Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_TEXT, "${shortItem.authorName} Short on Abigram.: ${shortItem.caption}")
            }
          context.startActivity(Intent.createChooser(intent, "Share Abigram Short"))
          onNotify("Share dialog opened")
        },
      )
    }

    // Bottom author overlay
    Column(
      modifier =
        Modifier.align(Alignment.BottomStart)
          .fillMaxWidth(0.76f)
          .padding(start = 16.dp, bottom = 22.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        AvatarView(
          initials = shortItem.initials,
          avatarKey = if (shortItem.authorUsername == account.username) account.avatarKey else null,
          customAvatarPath =
            if (shortItem.authorUsername == account.username) account.customAvatarPath else null,
          size = 38.dp,
          isFounder = shortItem.authorUsername == "abigram",
        )
        Spacer(Modifier.width(8.dp))
        Column {
          Text(
            text = shortItem.authorName,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
          )
          Text(
            text =
              "@${shortItem.authorUsername}" +
                (authorThread?.let { " · ${formatCount(it.followersCount)} followers" } ?: ""),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f),
          )
        }
        if (authorThread != null) {
          Spacer(Modifier.width(10.dp))
          OutlinedButton(
            onClick = onToggleFollow,
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor =
                  if (authorThread.following) Color.White.copy(alpha = 0.22f)
                  else MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
              ),
            modifier = Modifier.testTag("shorts_follow_button"),
          ) {
            Text(
              text = if (authorThread.following) "Following" else "Follow",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }
      Spacer(Modifier.height(10.dp))
      Text(
        text = shortItem.caption,
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(6.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.78f),
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
          text = if (isPlaying) "Tap screen to pause" else "Tap screen to resume",
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.78f),
        )
      }
    }
  }
}

@Composable
private fun ShortActionItem(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  tint: Color,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    IconButton(onClick = onClick, modifier = Modifier.testTag(testTag)) {
      Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(24.dp))
    }
    Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White)
  }
}

@Composable
private fun UpNextQueuePane(
  shorts: List<ShortItem>,
  activeIndex: Int,
  onSelectIndex: (Int) -> Unit,
  onNewShort: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier.border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Up next", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onNewShort, modifier = Modifier.testTag("shorts_new_button")) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("New short")
        }
      }
      Spacer(Modifier.height(12.dp))
      LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(shorts, key = { _, s -> s.id }) { index, item ->
          UpNextRow(item = item, selected = index == activeIndex, onClick = { onSelectIndex(index) })
        }
      }
    }
  }
}

@Composable
private fun UpNextQueueSection(
  shorts: List<ShortItem>,
  activeIndex: Int,
  onSelectIndex: (Int) -> Unit,
  onNewShort: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Up next", style = MaterialTheme.typography.titleMedium)
      Button(onClick = onNewShort, modifier = Modifier.testTag("shorts_new_button")) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("New short")
      }
    }
    shorts.forEachIndexed { index, item ->
      UpNextRow(item = item, selected = index == activeIndex, onClick = { onSelectIndex(index) })
    }
  }
}

@Composable
private fun UpNextRow(
  item: ShortItem,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surface,
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (selected) 1.5.dp else 1.dp,
          color = if (selected) MaterialTheme.colorScheme.primary else AbigramThemeExtras.colors.border,
          shape = MaterialTheme.shapes.medium,
        )
        .clickable(onClick = onClick)
        .testTag("shorts_queue_item_${item.id}"),
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MediaOrQuoteSurface(
        imageKey = item.imageKey,
        imagePath = item.imagePath,
        quoteTheme = item.quoteTheme,
        caption = item.caption,
        contentDescription = item.caption,
        modifier = Modifier.size(width = 48.dp, height = 64.dp).clip(RoundedCornerShape(8.dp)),
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.caption,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = "@${item.authorUsername} · ${formatCount(item.views)} views · ${item.durationLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (selected) {
        Icon(
          Icons.Filled.PlayArrow,
          contentDescription = "Now playing",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
