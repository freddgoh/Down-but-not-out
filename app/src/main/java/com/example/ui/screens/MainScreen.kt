package com.example.ui.screens

import com.example.ui.theme.KejuLogo
import com.example.ui.theme.KejuIcon
import com.example.ui.theme.MouseMascot
import com.example.ui.theme.MousePose
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.clip
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    var showClientNameDialog by remember { mutableStateOf(false) }
    var tempClientName by remember { mutableStateOf(viewModel.activeClientName) }
    var tempClientUsername by remember { mutableStateOf(viewModel.activeClientUsername) }
    var tempClientPhone by remember { mutableStateOf(viewModel.activeClientPhone) }

    // Intercept back actions
    BackHandler(enabled = viewModel.currentScreen != Screen.Landing) {
        if (viewModel.currentScreen == Screen.Home || viewModel.currentScreen == Screen.HirerMenu) {
            viewModel.navigateTo(Screen.Landing)
        } else if (viewModel.currentScreen is Screen.ProfileDetail) {
            if (viewModel.isWorkerMode) {
                viewModel.navigateTo(Screen.Landing)
            } else {
                viewModel.navigateTo(Screen.Home)
            }
        } else if (viewModel.currentScreen == Screen.RegisterWorker) {
            viewModel.navigateTo(Screen.Landing)
        } else if (viewModel.currentScreen == Screen.ClientReviewHub) {
            viewModel.navigateTo(Screen.Home)
        } else {
            viewModel.navigateTo(Screen.Landing)
        }
    }

    com.example.ui.theme.SpaceBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
            if (viewModel.currentScreen == Screen.Home || viewModel.currentScreen == Screen.Landing) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KejuLogo(
                                logoSize = 65.dp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Direct Helping Hand Marketplace",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                            )
                        }
                    },
                    navigationIcon = {
                        if (viewModel.currentScreen == Screen.Home) {
                            IconButton(
                                onClick = { viewModel.navigateTo(Screen.Landing) },
                                modifier = Modifier.testTag("top_bar_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back to Landing"
                                )
                            }
                        }
                    },
                    actions = {
                        // Switch user client persona dialog trigger
                        if (!viewModel.isWorkerMode && viewModel.currentScreen == Screen.Home) {
                            IconButton(
                                onClick = {
                                    tempClientName = viewModel.activeClientName
                                    tempClientUsername = viewModel.activeClientUsername
                                    tempClientPhone = viewModel.activeClientPhone
                                    showClientNameDialog = true
                                },
                                modifier = Modifier.testTag("switch_client_dialog_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Active Client Profile Settings",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Mode Switch Toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .clickable { viewModel.toggleUserMode() }
                                .testTag("mode_toggle_switch_button")
                        ) {
                            Icon(
                                imageVector = if (viewModel.isWorkerMode) Icons.Default.BusinessCenter else Icons.Default.Group,
                                contentDescription = "Mode Icon",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (viewModel.isWorkerMode) "Worker" else "Client",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Swap Mode",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.statusBarsPadding()
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = viewModel.currentScreen,
                    transitionSpec = {
                        fadeIn().togetherWith(fadeOut())
                    },
                    label = "ScreenTransition"
                ) { targetScreen ->
                    when (targetScreen) {
                        is Screen.Landing -> {
                            LandingScreen(
                                viewModel = viewModel,
                                onNavigateToRegister = { viewModel.navigateTo(Screen.RegisterWorker) },
                                onNavigateToHirerMenu = { viewModel.navigateTo(Screen.HirerMenu) },
                                onNavigateToHome = { viewModel.navigateTo(Screen.Home) }
                            )
                        }

                        is Screen.HirerMenu -> {
                            HirerMenuScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateTo(Screen.Landing) },
                                onNavigateToHome = { viewModel.navigateTo(Screen.Home) }
                            )
                        }

                        is Screen.Home -> {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToDetail = { id -> viewModel.navigateTo(Screen.ProfileDetail(id)) },
                                onNavigateToRegister = { viewModel.navigateTo(Screen.RegisterWorker) },
                                onNavigateToClientReviews = { viewModel.navigateTo(Screen.ClientReviewHub) }
                            )
                        }

                        is Screen.ProfileDetail -> {
                            ProfileDetailScreen(
                                viewModel = viewModel,
                                workerId = targetScreen.workerId,
                                onBack = {
                                    if (viewModel.isWorkerMode) {
                                        viewModel.navigateTo(Screen.Landing)
                                    } else {
                                        viewModel.navigateTo(Screen.Home)
                                    }
                                },
                                onNavigateToChat = { id, client, worker, senderIsWorker ->
                                    viewModel.navigateTo(Screen.Chat(id, client, worker, senderIsWorker))
                                }
                            )
                        }

                        is Screen.Chat -> {
                            ChatScreen(
                                viewModel = viewModel,
                                workerId = targetScreen.workerId,
                                clientName = targetScreen.clientName,
                                workerName = targetScreen.workerName,
                                senderIsWorker = targetScreen.senderIsWorker,
                                onBack = { viewModel.navigateTo(Screen.ProfileDetail(targetScreen.workerId)) }
                            )
                        }

                        is Screen.RegisterWorker -> {
                            RegisterWorkerScreen(
                                viewModel = viewModel,
                                onBack = {
                                    if (viewModel.isWorkerMode) {
                                        viewModel.navigateTo(Screen.Landing)
                                    } else {
                                        viewModel.navigateTo(Screen.Home)
                                    }
                                }
                            )
                        }

                        is Screen.ClientReviewHub -> {
                            ClientReviewHubScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateTo(Screen.Home) }
                            )
                        }
                    }
                }

                // Cute Interactive Mouse Mascot Overlay (Bottom-Right on all pages)
                val currentScreen = viewModel.currentScreen
                val (pose, speechText) = remember(currentScreen) {
                    when (currentScreen) {
                        is Screen.Landing -> Pair(MousePose.HUNGRY, "Welcome to KEJU! Need an extra helping hand?")
                        is Screen.HirerMenu -> Pair(MousePose.SEARCHING, "Choose a helper category below!")
                        is Screen.Home -> Pair(MousePose.SEARCHING, "Check out these top local workers!")
                        is Screen.ProfileDetail -> Pair(MousePose.WORKING, "I am ready to help with my tools!")
                        is Screen.RegisterWorker -> Pair(MousePose.WORKING, "Register your skills & start earning!")
                        is Screen.Chat -> Pair(MousePose.CHATTING, "Chat directly to coordinate the job!")
                        is Screen.ClientReviewHub -> Pair(MousePose.CELEBRATING, "Yay! Reviews build great trust!")
                    }
                }

                var showSpeech by remember { mutableStateOf(true) }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 16.dp, end = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .clickable { showSpeech = !showSpeech }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showSpeech) {
                        Text(
                            text = speechText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.widthIn(max = 140.dp)
                        )
                    }
                    MouseMascot(
                        pose = pose,
                        mascotSize = 48.dp
                    )
                }
            }
        }
    } }

    // Interactive switch client dialog
    if (showClientNameDialog) {
        AlertDialog(
            onDismissRequest = { showClientNameDialog = false },
            title = { Text("Active Client Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Customize your client profile settings for live testing. This enables distinct private message histories and custom reviews.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tempClientName,
                        onValueChange = { tempClientName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_persona_name_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = tempClientUsername,
                        onValueChange = { tempClientUsername = it.trim().lowercase() },
                        label = { Text("Username") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_persona_username_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = tempClientPhone,
                        onValueChange = { tempClientPhone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_persona_phone_input"),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempClientName.isNotBlank() && tempClientUsername.isNotBlank() && tempClientPhone.isNotBlank()) {
                            viewModel.registerClient(tempClientName, tempClientUsername, tempClientPhone)
                        }
                        showClientNameDialog = false
                    },
                    modifier = Modifier.testTag("confirm_client_persona_button")
                ) {
                    Text("Save Active Profile")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClientNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
