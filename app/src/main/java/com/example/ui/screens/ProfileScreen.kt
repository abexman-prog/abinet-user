package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountProfile
import com.example.data.model.FeedPost
import com.example.data.model.FollowListTab
import com.example.data.model.ProfileStory
import com.example.data.model.ProfileTab
import com.example.data.model.ShortItem
import com.example.data.model.formatCount
import com.example.ui.components.AvatarView
import com.example.ui.components.MediaOrQuoteSurface
import com.example.ui.components.ProfileStoriesRow
import com.example.ui.theme.AbigramThemeExtras

private data class GridMediaTile(
  val id: String,
  val imageKey: String?,
  val imagePath: String?,
  val quoteTheme: String?,
  val caption: String,
  val isShort: Boolean,
  val views: Int?,
  val badgeText: String?,
  val isFavorite: Boolean,
  val sourcePost: FeedPost? = null,
  val sourceShort: ShortItem? = null,
)

@Composable
fun ProfileScreen(
  account: AccountProfile,
  email: String,
  posts: List<FeedPost>,
  shorts: List<ShortItem>,
  stories: List<ProfileStory>,
  followersCount: Int,
  followingCount: Int,
  activeTab: ProfileTab,
  onSelectTab: (ProfileTab) -> Unit,
  onEditProfile: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenFollowSheet: (FollowListTab) -> Unit,
  onAddNewStory: () -> Unit,
  onOpenStory: (Int) -> Unit,
  onAddPostToStory: (FeedPost) -> Unit,
  onAddShortToStory: (ShortItem) -> Unit,
  onOpenShort: (String) -> Unit,
  onOpenFeed: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val myPosts = posts.filter { it.authorUsername == account.username || it.id == "post-car-1" }
  val allMyShorts =
    shorts.filter { it.authorUsername == account.username || it.id == "short-motivation-1" }
      .ifEmpty { shorts }
  val totalShortViews = allMyShorts.sumOf { it.views }

  val likedItems =
    shorts.filter { it.liked }.map {
      GridMediaTile(it.id, it.imageKey, it.imagePath, it.quoteTheme, it.caption, true, it.views, it.durationLabel, it.favorited, sourceShort = it)
    } +
      posts.filter { it.liked }.map {
        GridMediaTile(it.id, it.imageKey, it.imagePath, it.quoteTheme, it.caption, false, null, null, false, sourcePost = it)
      }

  val savedItems =
    shorts.filter { it.saved }.map {
      GridMediaTile(it.id, it.imageKey, it.imagePath, it.quoteTheme, it.caption, true, it.views, it.durationLabel, it.favorited, sourceShort = it)
    } +
      posts.filter { it.saved }.map {
        GridMediaTile(it.id, it.imageKey, it.imagePath, it.quoteTheme, it.caption, false, null, null, false, sourcePost = it)
      }

  val favoriteShorts =
    shorts.filter { it.favorited }.map {
      GridMediaTile(it.id, it.imageKey, it.imagePath, it.quoteTheme, it.caption, true, it.views, it.durationLabel, true, sourceShort = it)
    }

  val displayedTiles =
    when (activeTab) {
      ProfileTab.SHORTS ->
        allMyShorts.map {
          GridMediaTile(it.id, it.imageKey, it.imagePath, it.quoteTheme, it.caption, true, it.views, it.durationLabel, it.favorited, sourceShort = it)
        }
      ProfileTab.POSTS ->
        myPosts.map {
          GridMediaTile(it.id, it.imageKey, it.imagePath, it.quoteTheme, it.caption, false, null, null, false, sourcePost = it)
        }
      ProfileTab.LIKED -> likedItems
      ProfileTab.SAVED -> savedItems
      ProfileTab.FAVORITES -> favoriteShorts
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Profile header card
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(modifier = Modifier.clickable(onClick = onEditProfile).testTag("profile_avatar_button")) {
                AvatarView(
                  initials = account.initials,
                  avatarKey = account.avatarKey,
                  customAvatarPath = account.customAvatarPath,
                  size = 76.dp,
                )
              }
              Spacer(Modifier.width(12.dp))
              Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
              ) {
                ProfileStatColumn(count = myPosts.size, label = "Posts", onClick = { onSelectTab(ProfileTab.POSTS) })
                ProfileStatColumn(
                  count = followersCount,
                  label = "Followers",
                  onClick = { onOpenFollowSheet(FollowListTab.FOLLOWERS) },
                  testTag = "profile_stat_followers",
                )
                ProfileStatColumn(
                  count = followingCount,
                  label = "Following",
                  onClick = { onOpenFollowSheet(FollowListTab.FOLLOWING) },
                  testTag = "profile_stat_following",
                )
              }
            }

            Spacer(Modifier.height(14.dp))
            Text(
              text = account.fullName.ifBlank { account.displayName },
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "@${account.username}" + if (email.isNotBlank()) " · $email" else "",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(999.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    Icons.Filled.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                  )
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = "${formatCount(totalShortViews)} Short views",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
              Text(
                text = "${allMyShorts.size} Shorts · ${stories.size} Stories",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.height(8.dp))
            Text(
              text = account.bio,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(16.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onEditProfile,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.weight(1f).height(48.dp).testTag("profile_edit_button"),
              ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Edit profile")
              }
              OutlinedButton(
                onClick = onOpenSettings,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.weight(1f).height(48.dp).testTag("profile_settings_button"),
              ) {
                Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Settings")
              }
            }
          }
        }
      }

      // Profile Stories row (every photo or Short can be added & viewed here)
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Profile Stories", style = MaterialTheme.typography.titleSmall)
              Text(
                text = "Tap any story to view",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            ProfileStoriesRow(
              stories = stories,
              onAddStory = onAddNewStory,
              onOpenStory = onOpenStory,
            )
          }
        }
      }

      // Sub-tabs: Shorts & views BEFORE Liked!
      item {
        PrimaryScrollableTabRow(
          selectedTabIndex = ProfileTab.entries.indexOf(activeTab),
          containerColor = MaterialTheme.colorScheme.background,
          edgePadding = 0.dp,
        ) {
          ProfileTab.entries.forEach { tab ->
            Tab(
              selected = tab == activeTab,
              onClick = { onSelectTab(tab) },
              text = { Text(tab.label) },
              modifier = Modifier.testTag("profile_tab_${tab.name.lowercase()}"),
            )
          }
        }
      }

      // 3-column media grid
      if (displayedTiles.isEmpty()) {
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("Nothing here yet", style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(4.dp))
              Text(
                text =
                  when (activeTab) {
                    ProfileTab.LIKED -> "Like Shorts or posts to see them here."
                    ProfileTab.SAVED -> "Bookmark posts or Shorts to keep them here."
                    ProfileTab.FAVORITES -> "Star Shorts while watching to build your favorites."
                    else -> "Create a new post or Short using the + button."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        val rows = displayedTiles.chunked(3)
        items(rows.size) { rowIndex ->
          val row = rows[rowIndex]
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            row.forEach { tile ->
              Box(
                modifier =
                  Modifier.weight(1f)
                    .aspectRatio(if (tile.isShort) 0.75f else 1f)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, AbigramThemeExtras.colors.border, RoundedCornerShape(14.dp))
                    .clickable {
                      if (tile.isShort) onOpenShort(tile.id) else onOpenFeed()
                    }
                    .testTag("profile_grid_item_${tile.id}"),
              ) {
                MediaOrQuoteSurface(
                  imageKey = tile.imageKey,
                  imagePath = tile.imagePath,
                  quoteTheme = tile.quoteTheme,
                  caption = tile.caption,
                  contentDescription = tile.caption,
                  modifier = Modifier.fillMaxSize(),
                )

                // Quick "+ Story" button on every pic/video tile
                IconButton(
                  onClick = {
                    tile.sourceShort?.let(onAddShortToStory)
                      ?: tile.sourcePost?.let(onAddPostToStory)
                  },
                  modifier =
                    Modifier.align(Alignment.TopEnd)
                      .testTag("profile_tile_add_story_${tile.id}"),
                ) {
                  Box(
                    modifier =
                      Modifier.size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      Icons.Filled.AddCircleOutline,
                      contentDescription = "Add to Profile Stories",
                      tint = Color.White,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }

                if (tile.isFavorite) {
                  Icon(
                    Icons.Filled.Star,
                    contentDescription = "Favorite",
                    tint = AbigramThemeExtras.colors.favoriteActive,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp).size(16.dp),
                  )
                }

                // Bottom info strip showing Views for Shorts BEFORE caption
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .align(Alignment.BottomCenter)
                      .background(Color.Black.copy(alpha = 0.55f))
                      .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                  if (tile.isShort && tile.views != null) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                      )
                      Text(
                        text = "${formatCount(tile.views)} views",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White,
                      )
                    }
                  }
                  Text(
                    text = tile.caption,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
            repeat(3 - row.size) {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatColumn(
  count: Int,
  label: String,
  onClick: () -> Unit,
  testTag: String? = null,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      Modifier.clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 6.dp)
        .let { if (testTag != null) it.testTag(testTag) else it },
  ) {
    Text(
      text = formatCount(count),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
