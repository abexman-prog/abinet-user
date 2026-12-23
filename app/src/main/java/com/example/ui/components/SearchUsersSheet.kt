package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PersonThread
import com.example.data.model.SearchableUser
import com.example.data.model.formatCount
import com.example.ui.theme.AbigramThemeExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchUsersSheet(
  users: List<SearchableUser>,
  initialQuery: String = "",
  onToggleFollow: (PersonThread) -> Unit,
  onOpenMessage: (String) -> Unit,
  onOpenProfile: () -> Unit,
  onDismiss: () -> Unit,
) {
  var query by remember(initialQuery) { mutableStateOf(initialQuery) }
  val normalizedQuery = query.trim().removePrefix("@").lowercase()
  val filteredUsers =
    remember(users, normalizedQuery) {
      if (normalizedQuery.isEmpty()) users
      else
        users.filter { user ->
          user.username.lowercase().contains(normalizedQuery) ||
            user.name.lowercase().contains(normalizedQuery) ||
            user.subtitle.lowercase().contains(normalizedQuery)
        }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Search people", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Find every user on Abigram by username or name",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("search_close_button")) {
          Icon(Icons.Filled.Close, contentDescription = "Close search")
        }
      }

      Spacer(Modifier.height(12.dp))

      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Search by @username or name...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(
              onClick = { query = "" },
              modifier = Modifier.testTag("search_clear_button"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth().testTag("search_users_input"),
      )

      Spacer(Modifier.height(10.dp))
      Text(
        text =
          if (normalizedQuery.isEmpty()) "All users (${filteredUsers.size})"
          else "${filteredUsers.size} ${if (filteredUsers.size == 1) "result" else "results"}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(8.dp))

      if (filteredUsers.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "No users found matching \"$query\".\nTry another name or @username.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
          contentPadding = PaddingValues(vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(filteredUsers, key = { it.username }) { user ->
            SearchUserRow(
              user = user,
              onCardClick = {
                if (user.isCurrentUser) onOpenProfile() else onOpenMessage(user.username)
                onDismiss()
              },
              onToggleFollow = { user.thread?.let(onToggleFollow) },
              onMessage = {
                onOpenMessage(user.username)
                onDismiss()
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SearchUserRow(
  user: SearchableUser,
  onCardClick: () -> Unit,
  onToggleFollow: () -> Unit,
  onMessage: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.background,
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.medium)
        .clickable(onClick = onCardClick)
        .testTag("search_user_row_${user.username}"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AvatarView(
        initials = user.initials,
        avatarKey = user.avatarKey,
        customAvatarPath = user.customAvatarPath,
        size = 46.dp,
        isFounder = user.isFounder,
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = user.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          when {
            user.isCurrentUser -> {
              BadgePill(text = "You", primary = true)
            }
            user.isFounder -> {
              BadgePill(text = "Founder", primary = true)
            }
            user.followsYou -> {
              BadgePill(text = "Follows you", primary = false)
            }
          }
        }
        Text(
          text = "@${user.username} · ${formatCount(user.followersCount)} followers",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (user.subtitle.isNotBlank()) {
          Text(
            text = user.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (user.isCurrentUser) {
        OutlinedButton(
          onClick = onCardClick,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.testTag("search_open_self_profile"),
        ) {
          Text("Profile")
        }
      } else {
        IconButton(
          onClick = onMessage,
          modifier = Modifier.testTag("search_message_${user.username}"),
        ) {
          Icon(
            Icons.Outlined.ChatBubbleOutline,
            contentDescription = "Message @${user.username}",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        val thread = user.thread
        if (thread != null) {
          if (thread.following) {
            OutlinedButton(
              onClick = onToggleFollow,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("search_follow_${user.username}"),
            ) {
              Text("Following")
            }
          } else {
            Button(
              onClick = onToggleFollow,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier.testTag("search_follow_${user.username}"),
            ) {
              Text("Follow")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BadgePill(text: String, primary: Boolean) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color =
      if (primary) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.secondary,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color =
        if (primary) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSecondary,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
    )
  }
}
