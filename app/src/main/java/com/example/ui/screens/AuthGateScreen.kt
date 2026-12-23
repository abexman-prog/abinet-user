package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AbigramContact
import com.example.ui.components.AbigramWordmark
import com.example.ui.theme.AbigramThemeExtras

@Composable
fun AuthGateScreen(
  defaultEmail: String,
  defaultDisplayName: String,
  hasExistingPassword: Boolean,
  onSignInLocal: (email: String, displayName: String, password: String, isCreateAccount: Boolean) -> String?,
  onOpenGoogleSignIn: () -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var isCreateAccount by remember { mutableStateOf(true) }
  var email by remember(defaultEmail) { mutableStateOf(defaultEmail.ifBlank { "abinet0998@gmail.com" }) }
  var displayName by remember(defaultDisplayName) { mutableStateOf(defaultDisplayName.ifBlank { "abinet" }) }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AbigramWordmark(fontSizeSp = 32)
      Spacer(Modifier.height(6.dp))
      Text(
        text = "Social Feed, Shorts & Messages",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(Modifier.height(24.dp))

      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.large),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          // Segmented toggle
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(12.dp))
                .padding(4.dp),
          ) {
            listOf(true to "Create account", false to "Log in").forEach { (createMode, label) ->
              val selected = isCreateAccount == createMode
              Surface(
                onClick = {
                  isCreateAccount = createMode
                  errorText = null
                },
                shape = RoundedCornerShape(9.dp),
                color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f).height(48.dp).testTag(if (createMode) "auth_tab_create" else "auth_tab_login"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (selected) MaterialTheme.colorScheme.onSurface
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          Spacer(Modifier.height(16.dp))

          OutlinedButton(
            onClick = onOpenGoogleSignIn,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_google_button"),
          ) {
            Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Continue with Google")
          }

          Spacer(Modifier.height(14.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = AbigramThemeExtras.colors.border)
            Text(
              text = "  or email  ",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = AbigramThemeExtras.colors.border)
          }

          Spacer(Modifier.height(14.dp))

          OutlinedTextField(
            value = email,
            onValueChange = {
              email = it
              errorText = null
            },
            label = { Text("Email address") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
          )

          if (isCreateAccount) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = displayName,
              onValueChange = {
                displayName = it
                errorText = null
              },
              label = { Text("Display name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
            )
          }

          Spacer(Modifier.height(12.dp))

          OutlinedTextField(
            value = password,
            onValueChange = {
              password = it
              errorText = null
            },
            label = {
              Text(
                when {
                  isCreateAccount -> "App Password (optional, min 4 chars)"
                  hasExistingPassword -> "App Password"
                  else -> "App Password (if set)"
                }
              )
            },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription = if (passwordVisible) "Hide password" else "Show password",
                )
              }
            },
            visualTransformation =
              if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
          )

          if (!errorText.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
              text = errorText.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }

          Spacer(Modifier.height(16.dp))

          Button(
            onClick = {
              errorText = onSignInLocal(email, displayName, password, isCreateAccount)
            },
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_submit_button"),
          ) {
            Text(
              text = if (isCreateAccount) "Create account" else "Log in",
              fontWeight = FontWeight.SemiBold,
            )
          }

          Spacer(Modifier.height(12.dp))
          Text(
            text =
              "Local prototype: your account, posts, messages, and SHA-256 app password stay on this device only. No remote server is connected.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      Spacer(Modifier.height(20.dp))

      // Creator contact footer
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = AbigramThemeExtras.colors.sidebar),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, AbigramThemeExtras.colors.border, MaterialTheme.shapes.medium),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "Built by ${AbigramContact.NAME} (${AbigramContact.USERNAME})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(
              onClick = { openExternal(context, AbigramContact.TELEGRAM_URL, onNotify) },
              modifier = Modifier.testTag("auth_contact_telegram"),
            ) {
              Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(AbigramContact.TELEGRAM_HANDLE)
            }
            TextButton(
              onClick = { openExternal(context, AbigramContact.PHONE_URI, onNotify) },
              modifier = Modifier.testTag("auth_contact_phone"),
            ) {
              Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(AbigramContact.PHONE_DISPLAY)
            }
            Spacer(Modifier.weight(1f))
            IconButton(
              onClick = {
                copyText(context, "Abigram Phone", AbigramContact.PHONE_DISPLAY)
                onNotify("Copied ${AbigramContact.PHONE_DISPLAY}")
              }
            ) {
              Icon(
                Icons.Filled.ContentCopy,
                contentDescription = "Copy phone number",
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

internal fun openExternal(context: Context, uriString: String, onNotify: (String) -> Unit) {
  runCatching {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriString)))
  }.onFailure {
    onNotify("No app available to open $uriString")
  }
}

internal fun copyText(context: Context, label: String, value: String) {
  val cm = context.getSystemService(ClipboardManager::class.java)
  cm?.setPrimaryClip(ClipData.newPlainText(label, value))
}
