package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AccountProfile
import com.example.data.model.CommentItem
import com.example.data.model.ComposeKind
import com.example.data.model.MediaPreset
import com.example.data.model.QuoteTheme
import com.example.ui.theme.AbigramThemeExtras
import com.example.ui.theme.PlayfairDisplay
import com.example.ui.theme.gradientColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeSheet(
  defaultKind: ComposeKind,
  onDismiss: () -> Unit,
  onPublishPost: (caption: String, imageKey: String?, pickedUri: Uri?, quoteTheme: String?) -> Unit,
  onPublishShort: (caption: String, durationSec: Int, imageKey: String?, pickedUri: Uri?, quoteTheme: String?) -> Unit,
  onPublishStory: (caption: String, imageKey: String?, pickedUri: Uri?, quoteTheme: String?, mediaType: String, durationSec: Int) -> Unit,
) {
  var kind by remember(defaultKind) { mutableStateOf(defaultKind) }
  var caption by remember { mutableStateOf("") }
  var selectedPreset by remember { mutableStateOf<MediaPreset?>(MediaPreset.BUGATTI) }
  var selectedQuoteTheme by remember { mutableStateOf<QuoteTheme?>(null) }
  var pickedUri by remember { mutableStateOf<Uri?>(null) }
  var shortDurationSec by remember { mutableIntStateOf(15) }
  var storyMediaType by remember { mutableStateOf("photo") }

  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        pickedUri = uri
        selectedPreset = null
        selectedQuoteTheme = null
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Create on Abigram", style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
      }

      // Kind toggle (Post / Short / Profile Story)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ComposeKind.entries) { item ->
          FilterChip(
            selected = kind == item,
            onClick = { kind = item },
            label = { Text(item.label) },
            modifier = Modifier.testTag("compose_kind_${item.name.lowercase()}"),
          )
        }
      }

      // Live preview
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(if (kind == ComposeKind.POST) 4f / 3f else 0.9f)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, AbigramThemeExtras.colors.border, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
      ) {
        when {
          pickedUri != null -> {
            AsyncImage(
              model = pickedUri,
              contentDescription = "Selected photo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          selectedPreset != null -> {
            Image(
              painter = painterResource(selectedPreset!!.resId),
              contentDescription = selectedPreset!!.label,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          else -> {
            val theme = selectedQuoteTheme ?: QuoteTheme.WARM
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(Brush.linearGradient(theme.gradientColors())),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = caption.ifBlank { "Write a quote or note..." },
                style =
                  MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlayfairDisplay,
                    fontStyle = FontStyle.Italic,
                  ),
                color = Color.White,
                modifier = Modifier.padding(20.dp),
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = {
          photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("compose_pick_photo_button"),
      ) {
        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Upload photo from gallery")
      }

      // Preset photos
      Text("Preset photos", style = MaterialTheme.typography.labelLarge)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(MediaPreset.composePresets) { preset ->
          val active = pickedUri == null && selectedQuoteTheme == null && selectedPreset == preset
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
              Modifier.clickable {
                  pickedUri = null
                  selectedQuoteTheme = null
                  selectedPreset = preset
                }
                .testTag("compose_preset_${preset.key}"),
          ) {
            Image(
              painter = painterResource(preset.resId),
              contentDescription = preset.label,
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(62.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .border(
                    width = if (active) 2.5.dp else 1.dp,
                    color = if (active) MaterialTheme.colorScheme.primary else AbigramThemeExtras.colors.border,
                    shape = RoundedCornerShape(10.dp),
                  ),
            )
            Text(preset.label, style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      // Quote card gradient themes
      Text("Quote card style", style = MaterialTheme.typography.labelLarge)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuoteTheme.entries.forEach { qt ->
          val active = pickedUri == null && selectedQuoteTheme == qt
          Surface(
            onClick = {
              pickedUri = null
              selectedPreset = null
              selectedQuoteTheme = qt
            },
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .border(
                  width = if (active) 2.5.dp else 1.dp,
                  color = if (active) MaterialTheme.colorScheme.primary else AbigramThemeExtras.colors.border,
                  shape = RoundedCornerShape(10.dp),
                )
                .testTag("compose_quote_${qt.key}"),
          ) {
            Box(
              modifier = Modifier.fillMaxSize().background(Brush.linearGradient(qt.gradientColors())),
              contentAlignment = Alignment.Center,
            ) {
              Text(qt.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      if (kind == ComposeKind.SHORT) {
        Text("Duration", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(8 to "0:08", 15 to "0:15", 60 to "1:00").forEach { (sec, label) ->
            FilterChip(
              selected = shortDurationSec == sec,
              onClick = { shortDurationSec = sec },
              label = { Text(label) },
              modifier = Modifier.testTag("compose_duration_$sec"),
            )
          }
        }
      } else if (kind == ComposeKind.STORY) {
        Text("Story style", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = storyMediaType == "photo",
            onClick = { storyMediaType = "photo" },
            label = { Text("Photo (6s)") },
            modifier = Modifier.testTag("compose_story_type_photo"),
          )
          FilterChip(
            selected = storyMediaType == "short",
            onClick = { storyMediaType = "short" },
            label = { Text("Video Short (8s)") },
            modifier = Modifier.testTag("compose_story_type_short"),
          )
        }
      }

      OutlinedTextField(
        value = caption,
        onValueChange = { caption = it },
        label = { Text(if (kind == ComposeKind.STORY) "Story title & caption" else "Caption & #hashtags") },
        placeholder = { Text("Share something great... #abigram") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("compose_caption_input"),
      )

      Button(
        onClick = {
          val finalCaption = caption.trim().ifBlank { "Shared on Abigram. #abigram" }
          when (kind) {
            ComposeKind.POST ->
              onPublishPost(finalCaption, selectedPreset?.key, pickedUri, selectedQuoteTheme?.key)
            ComposeKind.SHORT ->
              onPublishShort(finalCaption, shortDurationSec, selectedPreset?.key, pickedUri, selectedQuoteTheme?.key)
            ComposeKind.STORY ->
              onPublishStory(
                finalCaption,
                selectedPreset?.key,
                pickedUri,
                selectedQuoteTheme?.key,
                storyMediaType,
                if (storyMediaType == "short") 8 else 6,
              )
          }
        },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("compose_publish_button"),
      ) {
        Text(
          text =
            when (kind) {
              ComposeKind.POST -> "Publish Post"
              ComposeKind.SHORT -> "Publish Short"
              ComposeKind.STORY -> "Add to Profile Stories"
            },
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
  account: AccountProfile,
  onDismiss: () -> Unit,
  onSave: (
    displayName: String,
    username: String,
    bio: String,
    pickedUri: Uri?,
    useBugatti: Boolean,
    removeAvatar: Boolean,
  ) -> Unit,
) {
  var displayName by remember(account) { mutableStateOf(account.displayName) }
  var username by remember(account) { mutableStateOf(account.username) }
  var bio by remember(account) { mutableStateOf(account.bio) }
  var pickedUri by remember { mutableStateOf<Uri?>(null) }
  var useBugatti by remember { mutableStateOf(false) }
  var removeAvatar by remember { mutableStateOf(false) }

  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        pickedUri = uri
        useBugatti = false
        removeAvatar = false
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Edit profile", style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        when {
          pickedUri != null -> {
            AsyncImage(
              model = pickedUri,
              contentDescription = "New avatar preview",
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(72.dp).clip(RoundedCornerShape(36.dp)),
            )
          }
          else -> {
            AvatarView(
              initials = account.initials,
              avatarKey =
                when {
                  removeAvatar -> null
                  useBugatti -> "avatar"
                  else -> account.avatarKey
                },
              customAvatarPath =
                if (removeAvatar || useBugatti) null else account.customAvatarPath,
              size = 72.dp,
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedButton(
            onClick = {
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.testTag("edit_profile_pick_photo"),
          ) {
            Text("Upload photo")
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
              onClick = {
                pickedUri = null
                removeAvatar = false
                useBugatti = true
              },
              modifier = Modifier.testTag("edit_profile_use_bugatti"),
            ) {
              Text("Use Bugatti")
            }
            TextButton(
              onClick = {
                pickedUri = null
                useBugatti = false
                removeAvatar = true
              },
              modifier = Modifier.testTag("edit_profile_remove_photo"),
            ) {
              Text("Remove", color = AbigramThemeExtras.colors.danger)
            }
          }
        }
      }

      OutlinedTextField(
        value = displayName,
        onValueChange = { displayName = it },
        label = { Text("Display name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input"),
      )
      OutlinedTextField(
        value = username,
        onValueChange = { username = it },
        label = { Text("Username") },
        prefix = { Text("@") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("edit_profile_username_input"),
      )
      OutlinedTextField(
        value = bio,
        onValueChange = { bio = it },
        label = { Text("Bio") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio_input"),
      )

      Button(
        onClick = { onSave(displayName, username, bio, pickedUri, useBugatti, removeAvatar) },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_profile_save_button"),
      ) {
        Text("Save changes")
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(
  title: String,
  comments: List<CommentItem>,
  currentUsername: String,
  onAddComment: (String) -> Unit,
  onDeleteComment: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var draft by remember { mutableStateOf("") }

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
          Text("Comments", style = MaterialTheme.typography.titleLarge)
          Text(
            title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
      }

      HorizontalDivider(color = AbigramThemeExtras.colors.border, modifier = Modifier.padding(vertical = 8.dp))

      if (comments.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
          Text("No comments yet. Start the conversation!", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
          contentPadding = PaddingValues(vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(comments, key = { it.id }) { comment ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "@${comment.authorUsername} · ${comment.timeLabel}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(comment.text, style = MaterialTheme.typography.bodyMedium)
              }
              if (comment.authorUsername == currentUsername) {
                IconButton(
                  onClick = { onDeleteComment(comment.id) },
                  modifier = Modifier.testTag("comment_delete_${comment.id}"),
                ) {
                  Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Delete comment",
                    tint = AbigramThemeExtras.colors.danger,
                  )
                }
              }
            }
          }
        }
      }

      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = { Text("Add a comment...") },
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier.weight(1f).testTag("comment_input"),
        )
        FilledIconButton(
          onClick = {
            if (draft.isNotBlank()) {
              onAddComment(draft)
              draft = ""
            }
          },
          modifier = Modifier.size(48.dp).testTag("comment_send_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post comment")
        }
      }
    }
  }
}

@Composable
fun GoogleQuickSignInDialog(
  onDismiss: () -> Unit,
  onSelectAccount: (email: String, name: String) -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Choose an account") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          "Local demo sign-in — no external Google account is contacted.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          onClick = { onSelectAccount("abinet0998@gmail.com", "Abinet Adisu") },
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.fillMaxWidth().testTag("google_account_abinet"),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AvatarView(initials = "AA", avatarKey = "avatar", customAvatarPath = null, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column {
              Text("Abinet Adisu", style = MaterialTheme.typography.titleSmall)
              Text("abinet0998@gmail.com", style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }
    },
    confirmButton = {},
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
