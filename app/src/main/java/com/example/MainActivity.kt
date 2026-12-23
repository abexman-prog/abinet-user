package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.data.model.ComposeKind
import com.example.ui.components.AbigramBottomBar
import com.example.ui.components.AbigramNavRail
import com.example.ui.components.AbigramTopBar
import com.example.ui.components.CommentsSheet
import com.example.ui.components.ComposeSheet
import com.example.ui.components.EditProfileSheet
import com.example.ui.components.FollowListSheet
import com.example.ui.components.GoogleQuickSignInDialog
import com.example.ui.components.SearchUsersSheet
import com.example.ui.components.StoryViewerDialog
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShortsScreen
import com.example.ui.theme.AbigramTheme
import com.example.ui.viewmodel.AbigramViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: AbigramViewModel = viewModel()
      AbigramApp(viewModel = viewModel)
    }
  }
}

@Composable
fun AbigramApp(viewModel: AbigramViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LaunchedEffect(Unit) {
    viewModel.toastFlow.collect { message ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  val showToast: (String) -> Unit = { msg ->
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(msg)
    }
  }

  AbigramTheme(
    themeMode = state.settings.themeMode,
    accentPreset = state.settings.accentPreset,
  ) {
    if (!state.isReady) {
      Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator()
      }
      return@AbigramTheme
    }

    // Back handler returns secondary tabs to Home
    BackHandler(enabled = state.auth.loggedIn && !state.auth.locked && state.currentTab != AppTab.HOME) {
      viewModel.selectTab(AppTab.HOME)
    }

    when {
      !state.auth.loggedIn -> {
        Scaffold(
          snackbarHost = { SnackbarHost(snackbarHostState) },
          contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
          AuthGateScreen(
            defaultEmail = state.auth.email,
            defaultDisplayName = state.account.displayName,
            hasExistingPassword = !state.auth.passwordHash.isNullOrBlank(),
            onSignInLocal = viewModel::signInLocal,
            onOpenGoogleSignIn = viewModel::openGoogleDialog,
            onNotify = showToast,
            modifier = Modifier.padding(innerPadding),
          )
        }
        if (state.showGoogleSheet) {
          GoogleQuickSignInDialog(
            onDismiss = viewModel::closeGoogleDialog,
            onSelectAccount = viewModel::signInGoogleMock,
          )
        }
      }

      state.auth.locked && !state.auth.passwordHash.isNullOrBlank() -> {
        Scaffold(
          snackbarHost = { SnackbarHost(snackbarHostState) },
          contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
          LockScreen(
            account = state.account,
            onUnlock = viewModel::unlockWithPassword,
            onLogOut = viewModel::logOut,
            modifier = Modifier.padding(innerPadding),
          )
        }
      }

      else -> {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useNavRail = maxWidth >= 840.dp

          Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
              AbigramTopBar(
                currentTab = state.currentTab,
                hasPassword = !state.auth.passwordHash.isNullOrBlank(),
                onLogoClick = { viewModel.selectTab(AppTab.HOME) },
                onSearchClick = viewModel::openSearchSheet,
                onCreateClick = {
                  viewModel.openCompose(
                    if (state.currentTab == AppTab.SHORTS) ComposeKind.SHORT else ComposeKind.POST
                  )
                },
                onOpenSettingsSection = viewModel::openSettings,
                onLockApp = viewModel::lockAppNow,
                onLogOut = viewModel::logOut,
              )
            },
            bottomBar = {
              if (!useNavRail) {
                AbigramBottomBar(
                  currentTab = state.currentTab,
                  onSelectTab = viewModel::selectTab,
                  onCreateClick = {
                    viewModel.openCompose(
                      if (state.currentTab == AppTab.SHORTS) ComposeKind.SHORT else ComposeKind.POST
                    )
                  },
                )
              }
            },
          ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
              if (useNavRail) {
                AbigramNavRail(
                  currentTab = state.currentTab,
                  onSelectTab = viewModel::selectTab,
                  onCreateClick = {
                    viewModel.openCompose(
                      if (state.currentTab == AppTab.SHORTS) ComposeKind.SHORT else ComposeKind.POST
                    )
                  },
                )
              }

              Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                when (state.currentTab) {
                  AppTab.HOME -> {
                    HomeScreen(
                      account = state.account,
                      posts = state.filteredPosts,
                      stories = state.stories,
                      threads = state.threads,
                      hashtags = state.allHashtags,
                      activeHashtag = state.activeHashtag,
                      onSelectHashtag = viewModel::selectHashtag,
                      onToggleLike = viewModel::togglePostLike,
                      onToggleSaved = viewModel::togglePostSaved,
                      onAddPostToStory = viewModel::addPostToStory,
                      onAddNewStory = { viewModel.openCompose(ComposeKind.STORY) },
                      onOpenStory = viewModel::openStoryAt,
                      onToggleFollow = viewModel::toggleFollow,
                      onOpenComments = { post ->
                        viewModel.openComments(post.id, "post", post.caption)
                      },
                      onDeletePost = viewModel::deletePost,
                      onWatchShorts = { viewModel.selectTab(AppTab.SHORTS) },
                      onNotify = showToast,
                    )
                  }

                  AppTab.SHORTS -> {
                    ShortsScreen(
                      account = state.account,
                      shorts = state.shorts,
                      activeIndex = state.activeShortIndex,
                      threads = state.threads,
                      onSelectIndex = viewModel::selectShortIndex,
                      onNext = viewModel::nextShort,
                      onPrevious = viewModel::previousShort,
                      onRecordView = viewModel::recordShortView,
                      onToggleLike = viewModel::toggleShortLike,
                      onToggleSaved = viewModel::toggleShortSaved,
                      onToggleFavorite = viewModel::toggleShortFavorite,
                      onAddShortToStory = viewModel::addShortToStory,
                      onOpenComments = { item ->
                        viewModel.openComments(item.id, "short", item.caption)
                      },
                      onToggleFollow = viewModel::toggleFollow,
                      onNewShort = { viewModel.openCompose(ComposeKind.SHORT) },
                      onNotify = showToast,
                    )
                  }

                  AppTab.MESSAGES -> {
                    MessagesScreen(
                      account = state.account,
                      threads = state.threads,
                      activeChatUsername = state.activeChatUsername,
                      messages = state.activeThreadMessages,
                      onSelectChat = viewModel::selectChat,
                      onToggleFollow = viewModel::toggleFollow,
                      onSendMessage = viewModel::sendMessage,
                      onNotify = showToast,
                    )
                  }

                  AppTab.PROFILE -> {
                    ProfileScreen(
                      account = state.account,
                      email = state.auth.email,
                      posts = state.posts,
                      shorts = state.shorts,
                      stories = state.stories,
                      followersCount = state.followersList.size,
                      followingCount = state.followingList.size,
                      activeTab = state.profileTab,
                      onSelectTab = viewModel::selectProfileTab,
                      onEditProfile = viewModel::openEditProfile,
                      onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                      onOpenFollowSheet = viewModel::openFollowSheet,
                      onAddNewStory = { viewModel.openCompose(ComposeKind.STORY) },
                      onOpenStory = viewModel::openStoryAt,
                      onAddPostToStory = viewModel::addPostToStory,
                      onAddShortToStory = viewModel::addShortToStory,
                      onOpenShort = viewModel::openShortById,
                      onOpenFeed = { viewModel.selectTab(AppTab.HOME) },
                    )
                  }

                  AppTab.SETTINGS -> {
                    SettingsScreen(
                      settings = state.settings,
                      auth = state.auth,
                      deviceInfo = state.deviceInfo,
                      selectedSection = state.settingsSection,
                      onSelectSection = viewModel::selectSettingsSection,
                      onThemeModeChange = viewModel::setThemeMode,
                      onAccentChange = viewModel::setAccentPreset,
                      onNotificationsChange = viewModel::updateNotifications,
                      onTestAlert = viewModel::sendTestAlert,
                      onRefreshDevice = viewModel::refreshDeviceInfo,
                      onSetPassword = viewModel::setAppPassword,
                      onRemovePassword = viewModel::removeAppPassword,
                      onLockAppNow = viewModel::lockAppNow,
                      onAutoLockChange = viewModel::setAutoLock,
                      onVisibilityChange = viewModel::setVisibility,
                      onMessageRequestsChange = viewModel::setMessageRequests,
                      onLogOut = viewModel::logOut,
                      onResetAllData = viewModel::resetAllData,
                      onNotify = showToast,
                    )
                  }
                }
              }
            }
          }

          if (state.showComposeSheet) {
            ComposeSheet(
              defaultKind = state.composeDefaultKind,
              onDismiss = viewModel::closeCompose,
              onPublishPost = viewModel::createPost,
              onPublishShort = viewModel::createShort,
              onPublishStory = viewModel::createStory,
            )
          }

          if (state.showEditProfileSheet) {
            EditProfileSheet(
              account = state.account,
              onDismiss = viewModel::closeEditProfile,
              onSave = viewModel::updateProfile,
            )
          }

          state.commentsTarget?.let { target ->
            val comments =
              if (target.type == "post") {
                state.posts.firstOrNull { it.id == target.id }?.comments.orEmpty()
              } else {
                state.shorts.firstOrNull { it.id == target.id }?.comments.orEmpty()
              }
            CommentsSheet(
              title = target.title,
              comments = comments,
              currentUsername = state.account.username,
              onAddComment = { text -> viewModel.addComment(target.id, target.type, text) },
              onDeleteComment = viewModel::deleteComment,
              onDismiss = viewModel::closeComments,
            )
          }

          state.followSheetTab?.let { initialTab ->
            FollowListSheet(
              initialTab = initialTab,
              followers = state.followersList,
              following = state.followingList,
              onToggleFollow = viewModel::toggleFollow,
              onDismiss = viewModel::closeFollowSheet,
            )
          }

          if (state.showSearchSheet) {
            SearchUsersSheet(
              users = state.allUsers,
              onToggleFollow = viewModel::toggleFollow,
              onOpenMessage = viewModel::openChatWith,
              onOpenProfile = {
                viewModel.closeSearchSheet()
                viewModel.selectTab(AppTab.PROFILE)
              },
              onDismiss = viewModel::closeSearchSheet,
            )
          }

          state.activeStoryIndex?.let { storyIndex ->
            StoryViewerDialog(
              stories = state.stories,
              activeIndex = storyIndex,
              account = state.account,
              onNext = viewModel::nextStory,
              onPrevious = viewModel::previousStory,
              onToggleLike = viewModel::toggleStoryLike,
              onDelete = viewModel::deleteStory,
              onDismiss = viewModel::closeStoryViewer,
            )
          }
        }
      }
    }
  }
}
