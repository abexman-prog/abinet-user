package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccountProfile
import com.example.data.model.FollowListTab
import com.example.data.model.PersonThread
import com.example.data.model.ProfileStory
import com.example.data.model.formatCount
import com.example.ui.theme.AbigramThemeExtras
import kotlinx.coroutines.delay

@Composable
fun ProfileStoriesRow(
  stories: List<ProfileStory>,
  onAddStory: () -> Unit,
  onOpenStory: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // "+ Add Story" button ring
    item(key = "add_story_ring") {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.width(72.dp)
            .clickable(onClick = onAddStory)
            .testTag("story_add_button"),
      ) {
        Box(
          modifier =
            Modifier.size(66.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.secondary)
              .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Add to Profile Stories",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = "New story",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )
      }
    }

    itemsIndexed(stories, key = { _, s -> s.id }) { index, story ->
      val ringBrush =
        if (!story.seen) {
          Brush.linearGradient(
            listOf(MaterialTheme.colorScheme.primary, Color(0xFFF59E0B))
          )
        } else {
          Brush.linearGradient(
            listOf(AbigramThemeExtras.colors.border, AbigramThemeExtras.colors.border)
          )
        }
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.width(72.dp)
            .clickable { onOpenStory(index) }
            .testTag("story_ring_${story.id}"),
      ) {
        Box(
          modifier =
            Modifier.size(66.dp)
              .clip(CircleShape)
              .border(width = 2.5.dp, brush = ringBrush, shape = CircleShape)
              .padding(4.dp),
          contentAlignment = Alignment.Center,
        ) {
          MediaOrQuoteSurface(
            imageKey = story.imageKey,
            imagePath = story.imagePath,
            quoteTheme = story.quoteTheme,
            caption = story.caption,
            contentDescription = story.title,
            modifier = Modifier.fillMaxSize().clip(CircleShape),
          )
          if (story.mediaType == "short") {
            Box(
              modifier =
                Modifier.align(Alignment.BottomEnd)
                  .size(20.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.72f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Video short story",
                tint = Color.White,
                modifier = Modifier.size(13.dp),
              )
            }
          }
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = story.title,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = if (!story.seen) FontWeight.SemiBold else FontWeight.Normal,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
fun StoryViewerDialog(
  stories: List<ProfileStory>,
  activeIndex: Int,
  account: AccountProfile,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onToggleLike: (ProfileStory) -> Unit,
  onDelete: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  if (stories.isEmpty()) return
  val safeIndex = activeIndex.coerceIn(0, stories.lastIndex)
  val story = stories[safeIndex]

  var isPaused by remember(story.id) { mutableStateOf(false) }
  var elapsedSec by remember(story.id) { mutableFloatStateOf(0f) }

  LaunchedEffect(story.id, isPaused) {
    if (isPaused) return@LaunchedEffect
    while (elapsedSec < story.durationSec.toFloat()) {
      delay(100L)
      elapsedSec = (elapsedSec + 0.1f).coerceAtMost(story.durationSec.toFloat())
    }
    onNext()
  }

  val kenBurns = rememberInfiniteTransition(label = "story_kb")
  val scale by
    kenBurns.animateFloat(
      initialValue = 1.0f,
      targetValue = 1.07f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 7_500, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "story_scale",
    )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
  ) {
    BackHandler(onBack = onDismiss)
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .pointerInput(story.id) {
            detectTapGestures(
              onTap = { offset ->
                val width = size.width.toFloat().coerceAtLeast(1f)
                when {
                  offset.x < width * 0.28f -> onPrevious()
                  offset.x > width * 0.72f -> onNext()
                  else -> isPaused = !isPaused
                }
              }
            )
          }
          .testTag("story_viewer_root"),
    ) {
      MediaOrQuoteSurface(
        imageKey = story.imageKey,
        imagePath = story.imagePath,
        quoteTheme = story.quoteTheme,
        caption = story.caption,
        contentDescription = story.caption,
        modifier =
          Modifier.fillMaxSize().graphicsLayer {
            if (story.mediaType == "short" && !isPaused) {
              scaleX = scale
              scaleY = scale
            }
          },
      )

      // Top & bottom scrims
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(140.dp)
            .align(Alignment.TopCenter)
            .background(
              Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent))
            )
      )
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(180.dp)
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)))
            )
      )

      // Top segments + author header
      Column(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          val ratio = (elapsedSec / story.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
          repeat(stories.size) { idx ->
            Box(
              modifier =
                Modifier.weight(1f)
                  .height(3.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.35f))
            ) {
              val fill =
                when {
                  idx < safeIndex -> 1f
                  idx == safeIndex -> ratio
                  else -> 0f
                }
              if (fill > 0f) {
                Box(
                  modifier = Modifier.fillMaxWidth(fill).fillMaxHeight().background(Color.White, CircleShape)
                )
              }
            }
          }
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          AvatarView(
            initials = story.initials,
            avatarKey = if (story.authorUsername == account.username) account.avatarKey else null,
            customAvatarPath =
              if (story.authorUsername == account.username) account.customAvatarPath else null,
            size = 36.dp,
            isFounder = story.authorUsername == "abigram",
          )
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = story.title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (story.mediaType == "short") {
                Spacer(Modifier.width(6.dp))
                Surface(
                  color = MaterialTheme.colorScheme.primary,
                  shape = RoundedCornerShape(999.dp),
                ) {
                  Text(
                    text = "Short",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }
            Text(
              text = "@${story.authorUsername}",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.8f),
            )
          }

          if (story.authorUsername == account.username) {
            IconButton(
              onClick = { onDelete(story.id) },
              modifier = Modifier.testTag("story_delete_button"),
            ) {
              Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete story", tint = Color.White)
            }
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("story_close_button")) {
            Icon(Icons.Filled.Close, contentDescription = "Close story", tint = Color.White)
          }
        }
      }

      // Pause badge
      AnimatedVisibility(
        visible = isPaused,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.Center),
      ) {
        Surface(color = Color.Black.copy(alpha = 0.55f), shape = CircleShape) {
          Text(
            text = "Paused",
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
          )
        }
      }

      // Bottom caption, Views (before Likes), and Like button
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 22.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = story.caption,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(8.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            // Views shown BEFORE likes
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Filled.Visibility,
                contentDescription = "Views",
                tint = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = "${formatCount(story.views)} views",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
              )
            }
            Text(
              text = "${formatCount(story.likes)} ${if (story.likes == 1) "like" else "likes"}",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.8f),
            )
          }
        }
        Spacer(Modifier.width(12.dp))
        IconButton(
          onClick = { onToggleLike(story) },
          modifier = Modifier.testTag("story_like_button"),
        ) {
          Icon(
            imageVector = if (story.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (story.liked) "Unlike story" else "Like story",
            tint = if (story.liked) AbigramThemeExtras.colors.likeActive else Color.White,
            modifier = Modifier.size(28.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowListSheet(
  initialTab: FollowListTab,
  followers: List<PersonThread>,
  following: List<PersonThread>,
  onToggleFollow: (PersonThread) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
  var searchQuery by remember { mutableStateOf("") }
  val normalized = searchQuery.trim().removePrefix("@").lowercase()
  val activeList =
    remember(selectedTab, followers, following, normalized) {
      val base = if (selectedTab == FollowListTab.FOLLOWERS) followers else following
      if (normalized.isEmpty()) base
      else base.filter {
        it.username.lowercase().contains(normalized) || it.name.lowercase().contains(normalized)
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Connections", style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
      }

      PrimaryTabRow(selectedTabIndex = FollowListTab.entries.indexOf(selectedTab)) {
        FollowListTab.entries.forEach { tab ->
          val count = if (tab == FollowListTab.FOLLOWERS) followers.size else following.size
          Tab(
            selected = selectedTab == tab,
            onClick = { selectedTab = tab },
            text = { Text("${tab.label} ($count)") },
            modifier = Modifier.testTag("follow_sheet_tab_${tab.name.lowercase()}"),
          )
        }
      }

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search by @username or name...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Filled.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("follow_sheet_search_input"),
      )

      if (activeList.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 20.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text =
              when {
                normalized.isNotEmpty() -> "No matches for \"$searchQuery\"."
                selectedTab == FollowListTab.FOLLOWERS -> "No followers yet."
                else -> "You're not following anyone yet. Tap Follow on any creator to add them here."
              },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(activeList, key = { it.username }) { person ->
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.background,
              modifier =
                Modifier.fillMaxWidth()
                  .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.medium),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                AvatarView(
                  initials = person.initials,
                  avatarKey = null,
                  customAvatarPath = null,
                  size = 44.dp,
                  isFounder = person.username == "abigram",
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(person.name, style = MaterialTheme.typography.titleSmall)
                  Text(
                    text = "@${person.username} · ${formatCount(person.followersCount)} followers",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (person.following) {
                  OutlinedButton(
                    onClick = { onToggleFollow(person) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("follow_sheet_toggle_${person.username}"),
                  ) {
                    Text("Following")
                  }
                } else {
                  Button(
                    onClick = { onToggleFollow(person) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("follow_sheet_toggle_${person.username}"),
                  ) {
                    Text("Follow")
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
