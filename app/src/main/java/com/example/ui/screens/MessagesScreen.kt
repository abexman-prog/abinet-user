package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AbigramContact
import com.example.data.model.AccountProfile
import com.example.data.model.ChatMessage
import com.example.data.model.PersonThread
import com.example.data.model.formatCount
import com.example.ui.components.AvatarView
import com.example.ui.theme.AbigramThemeExtras

@Composable
fun MessagesScreen(
  account: AccountProfile,
  threads: List<PersonThread>,
  activeChatUsername: String,
  messages: List<ChatMessage>,
  onSelectChat: (String) -> Unit,
  onToggleFollow: (PersonThread) -> Unit,
  onSendMessage: (String) -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val activeThread =
    threads.firstOrNull { it.username == activeChatUsername } ?: threads.firstOrNull()
  val previewText = messages.lastOrNull()?.text ?: "No messages yet"

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 780.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Column(
          modifier = Modifier.width(300.dp).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          PrototypeNoticeBanner()
          ThreadsListCard(
            threads = threads,
            activeChatUsername = activeChatUsername,
            previewText = previewText,
            onSelectChat = onSelectChat,
          )
          DirectContactCard(
            onTelegram = { openExternal(context, AbigramContact.TELEGRAM_URL, onNotify) },
            onPhone = { openExternal(context, AbigramContact.PHONE_URI, onNotify) },
            onCopyPhone = {
              copyText(context, "Abigram Phone", AbigramContact.PHONE_DISPLAY)
              onNotify("Copied ${AbigramContact.PHONE_DISPLAY}")
            },
          )
        }

        ChatConversationPane(
          thread = activeThread,
          account = account,
          messages = messages,
          onToggleFollow = { activeThread?.let(onToggleFollow) },
          onSendMessage = onSendMessage,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    } else {
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        PrototypeNoticeBanner()

        // Compact direct contact strip
        DirectContactCompactStrip(
          onTelegram = { openExternal(context, AbigramContact.TELEGRAM_URL, onNotify) },
          onPhone = { openExternal(context, AbigramContact.PHONE_URI, onNotify) },
          onCopyPhone = {
            copyText(context, "Abigram Phone", AbigramContact.PHONE_DISPLAY)
            onNotify("Copied ${AbigramContact.PHONE_DISPLAY}")
          },
        )

        ChatConversationPane(
          thread = activeThread,
          account = account,
          messages = messages,
          onToggleFollow = { activeThread?.let(onToggleFollow) },
          onSendMessage = onSendMessage,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun PrototypeNoticeBanner() {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.secondaryContainer,
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.medium),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        Icons.Filled.Info,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(10.dp))
      Text(
        text = "Local prototype — messages stay on this device. Use Telegram or Phone below to reach Abinet directly.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@Composable
private fun ThreadsListCard(
  threads: List<PersonThread>,
  activeChatUsername: String,
  previewText: String,
  onSelectChat: (String) -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = "Chats",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
      )
      Spacer(Modifier.height(6.dp))
      threads.forEach { thread ->
        val selected = thread.username == activeChatUsername
        Surface(
          shape = MaterialTheme.shapes.medium,
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
          modifier =
            Modifier.fillMaxWidth()
              .clickable { onSelectChat(thread.username) }
              .testTag("chat_thread_${thread.username}"),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AvatarView(
              initials = thread.initials,
              avatarKey = null,
              customAvatarPath = null,
              size = 42.dp,
              isFounder = thread.username == "abigram",
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${thread.name} (@${thread.username})",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = previewText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DirectContactCard(
  onTelegram: () -> Unit,
  onPhone: () -> Unit,
  onCopyPhone: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("Direct contact", style = MaterialTheme.typography.titleSmall)
      Text(
        text = "${AbigramContact.NAME} · ${AbigramContact.USERNAME}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedButton(
        onClick = onTelegram,
        modifier = Modifier.fillMaxWidth().testTag("messages_direct_telegram"),
      ) {
        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Telegram ${AbigramContact.TELEGRAM_HANDLE}")
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        OutlinedButton(
          onClick = onPhone,
          modifier = Modifier.weight(1f).testTag("messages_direct_phone"),
        ) {
          Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(AbigramContact.PHONE_DISPLAY, maxLines = 1)
        }
        IconButton(onClick = onCopyPhone) {
          Icon(Icons.Filled.ContentCopy, contentDescription = "Copy phone number")
        }
      }
    }
  }
}

@Composable
private fun DirectContactCompactStrip(
  onTelegram: () -> Unit,
  onPhone: () -> Unit,
  onCopyPhone: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedButton(
      onClick = onTelegram,
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
      modifier = Modifier.weight(1f).testTag("messages_direct_telegram_compact"),
    ) {
      Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(6.dp))
      Text(AbigramContact.TELEGRAM_HANDLE, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    OutlinedButton(
      onClick = onPhone,
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
      modifier = Modifier.weight(1f).testTag("messages_direct_phone_compact"),
    ) {
      Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(6.dp))
      Text(AbigramContact.PHONE_DISPLAY, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    IconButton(onClick = onCopyPhone) {
      Icon(Icons.Filled.ContentCopy, contentDescription = "Copy phone number", modifier = Modifier.size(18.dp))
    }
  }
}

@Composable
private fun ChatConversationPane(
  thread: PersonThread?,
  account: AccountProfile,
  messages: List<ChatMessage>,
  onToggleFollow: () -> Unit,
  onSendMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var draft by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier.border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AvatarView(
          initials = thread?.initials ?: "A",
          avatarKey = null,
          customAvatarPath = null,
          size = 40.dp,
          isFounder = thread?.username == "abigram",
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = thread?.name ?: "Abigram",
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text =
              "@${thread?.username ?: "abigram"} · " +
                (thread?.let { "${formatCount(it.followersCount)} followers" } ?: "Founder"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (thread != null) {
          OutlinedButton(
            onClick = onToggleFollow,
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            modifier = Modifier.testTag("messages_header_follow_button"),
          ) {
            Text(
              text = if (thread.following) "Following" else "Follow",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }
      HorizontalDivider(color = AbigramThemeExtras.colors.border)

      // Message bubbles
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(messages, key = { it.id }) { msg ->
          val isMine = msg.senderUsername == account.username
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
          ) {
            Column(
              horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
              modifier = Modifier.widthIn(max = 320.dp),
            ) {
              Surface(
                shape =
                  RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isMine) 18.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 18.dp,
                  ),
                color =
                  if (isMine) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.secondary,
              ) {
                Text(
                  text = msg.text,
                  style = MaterialTheme.typography.bodyMedium,
                  color =
                    if (isMine) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSecondary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
              }
              Spacer(Modifier.height(2.dp))
              Text(
                text = msg.timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      HorizontalDivider(color = AbigramThemeExtras.colors.border)

      // Compose bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = { Text("Write a message...") },
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier.weight(1f).testTag("messages_input"),
        )
        FilledIconButton(
          onClick = {
            if (draft.isNotBlank()) {
              onSendMessage(draft)
              draft = ""
            }
          },
          modifier = Modifier.size(48.dp).testTag("messages_send_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
        }
      }
    }
  }
}
