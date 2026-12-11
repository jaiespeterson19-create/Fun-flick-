package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DmDirectorySheet
import com.example.ui.components.DmThreadSheet
import com.example.ui.components.TikTokBottomNav
import com.example.ui.screens.CreateVideoScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.TikTokTheme
import com.example.ui.viewmodel.BottomNavTab
import com.example.ui.viewmodel.TikTokViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TikTokTheme {
                TikTokMainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TikTokMainApp(
    viewModel: TikTokViewModel = viewModel()
) {
    val currentNavTab by viewModel.currentNavTab.collectAsStateWithLifecycle()
    val unreadInboxCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val isClearMode by viewModel.isClearMode.collectAsStateWithLifecycle()
    val activeLiveRoom by viewModel.activeLiveRoom.collectAsStateWithLifecycle()
    val showDmDirectory by viewModel.showDmDirectory.collectAsStateWithLifecycle()
    val activeDmTarget by viewModel.activeDmTarget.collectAsStateWithLifecycle()
    val activeDmMessages by viewModel.activeDmMessages.collectAsStateWithLifecycle()
    val allDirectMessages by viewModel.allDirectMessages.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()

    val dmDirectorySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dmThreadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val showBottomBar = currentNavTab != BottomNavTab.CREATE &&
        !(currentNavTab == BottomNavTab.HOME && (isClearMode || activeLiveRoom != null))

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        containerColor = Color.Black,
        bottomBar = {
            if (showBottomBar) {
                TikTokBottomNav(
                    selectedTab = currentNavTab,
                    unreadInboxCount = unreadInboxCount,
                    onTabSelected = { tab ->
                        viewModel.setNavTab(tab)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentNavTab) {
                BottomNavTab.HOME -> {
                    FeedScreen(
                        viewModel = viewModel,
                        onNavigateToSearch = {
                            viewModel.setNavTab(BottomNavTab.DISCOVER)
                        }
                    )
                }
                BottomNavTab.DISCOVER -> {
                    DiscoverScreen(
                        viewModel = viewModel,
                        onVideoSelected = { video ->
                            viewModel.jumpToVideoInFeed(video.id)
                        }
                    )
                }
                BottomNavTab.CREATE -> {
                    CreateVideoScreen(
                        viewModel = viewModel,
                        onCancel = {
                            viewModel.setNavTab(BottomNavTab.HOME)
                        }
                    )
                }
                BottomNavTab.INBOX -> {
                    InboxScreen(
                        viewModel = viewModel,
                        onNavigateToVideo = { videoId ->
                            viewModel.jumpToVideoInFeed(videoId)
                        }
                    )
                }
                BottomNavTab.PROFILE -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        onVideoSelected = { video ->
                            viewModel.jumpToVideoInFeed(video.id)
                        }
                    )
                }
            }
        }

        if (showDmDirectory) {
            DmDirectorySheet(
                creators = allVideos,
                allMessages = allDirectMessages,
                sheetState = dmDirectorySheetState,
                onSelectCreator = { target ->
                    viewModel.openDirectMessagesWith(
                        creatorId = target.creatorId,
                        creatorHandle = target.creatorHandle,
                        creatorName = target.creatorName
                    )
                },
                onDismiss = { viewModel.closeDmDirectory() }
            )
        }

        activeDmTarget?.let { target ->
            DmThreadSheet(
                target = target,
                messages = activeDmMessages,
                sheetState = dmThreadSheetState,
                onSendMessage = { text -> viewModel.sendDirectMessage(text) },
                onDismiss = { viewModel.closeDirectMessages() }
            )
        }
    }
}
