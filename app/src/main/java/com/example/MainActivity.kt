package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.AppThemeSetting
import com.example.ui.SohniViewModel
import com.example.ui.components.SohniTopBar
import com.example.ui.screens.*
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SohniTeal
import com.example.ui.theme.SohniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: SohniViewModel = viewModel()

            val themeSetting by viewModel.themeSetting.collectAsStateWithLifecycle()
            val useDarkTheme = when (themeSetting) {
                AppThemeSetting.LIGHT -> false
                AppThemeSetting.DARK -> true
                AppThemeSetting.SYSTEM -> isSystemInDarkTheme()
            }

            SohniTheme(darkTheme = useDarkTheme) {
                SohniAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SohniAppContent(viewModel: SohniViewModel) {
    val navController = rememberNavController()

    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val currentMessages by viewModel.currentMessages.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()

    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val loginRequests by viewModel.loginRequests.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val friendRequests by viewModel.friendRequests.collectAsStateWithLifecycle()
    val premiumIds by viewModel.premiumIds.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()

    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val isCallActive by viewModel.isCallActive.collectAsStateWithLifecycle()
    val isIncomingCall by viewModel.isIncomingCall.collectAsStateWithLifecycle()

    val lastSeenEnabled by viewModel.lastSeenEnabled.collectAsStateWithLifecycle()
    val readReceiptsEnabled by viewModel.readReceiptsEnabled.collectAsStateWithLifecycle()
    val singleDeviceEnforced by viewModel.singleDeviceEnforced.collectAsStateWithLifecycle()
    val currentTheme by viewModel.themeSetting.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"

    // Active pending login approval request for popup
    val pendingLoginRequest = loginRequests.find { it.status == "pending" }

    var selectedDashboardTab by remember { mutableStateOf("chats") }

    val activeConv = conversations.find { it.conversationUuid == activeConversationId }
    val unreadNotifCount = notifications.count { !it.isRead }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isLoggedIn) {
            GoogleLoginScreen(
                onLoginClick = {
                    viewModel.login()
                }
            )
        } else {
            Scaffold(
                topBar = {
                    // Top Bar shown on main dashboard tabs
                    if (currentRoute == "dashboard") {
                        SohniTopBar(
                            title = "Sohni",
                            subtitle = userProfile?.displayName ?: "Pakistan's Secure Network",
                            unreadNotifCount = unreadNotifCount,
                            hasPendingLoginApproval = pendingLoginRequest != null,
                            onNotifClick = { navController.navigate("notifications") },
                            onSecurityClick = { navController.navigate("security") },
                            onSettingsClick = { navController.navigate("settings") },
                            onSearchClick = { /* Handled in tab */ }
                        )
                    }
                },
                bottomBar = {
                    if (currentRoute == "dashboard") {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            NavigationBarItem(
                                selected = selectedDashboardTab == "chats",
                                onClick = { selectedDashboardTab = "chats" },
                                icon = { Icon(if (selectedDashboardTab == "chats") Icons.Filled.Chat else Icons.Outlined.Chat, contentDescription = "Chats") },
                                label = { Text("Chats") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = SohniTeal, indicatorColor = SohniTeal.copy(alpha = 0.15f))
                            )

                            NavigationBarItem(
                                selected = selectedDashboardTab == "calls",
                                onClick = { selectedDashboardTab = "calls" },
                                icon = { Icon(if (selectedDashboardTab == "calls") Icons.Filled.Call else Icons.Outlined.Call, contentDescription = "Calls") },
                                label = { Text("Calls") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = SohniTeal, indicatorColor = SohniTeal.copy(alpha = 0.15f))
                            )

                            NavigationBarItem(
                                selected = selectedDashboardTab == "friends",
                                onClick = { selectedDashboardTab = "friends" },
                                icon = { Icon(if (selectedDashboardTab == "friends") Icons.Filled.People else Icons.Outlined.People, contentDescription = "Friends") },
                                label = { Text("Friends") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = SohniTeal, indicatorColor = SohniTeal.copy(alpha = 0.15f))
                            )

                            NavigationBarItem(
                                selected = selectedDashboardTab == "premium",
                                onClick = { selectedDashboardTab = "premium" },
                                icon = { Icon(if (selectedDashboardTab == "premium") Icons.Filled.Diamond else Icons.Outlined.Diamond, contentDescription = "Premium") },
                                label = { Text("Premium IDs") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = SohniTeal, indicatorColor = SohniTeal.copy(alpha = 0.15f))
                            )

                            NavigationBarItem(
                                selected = selectedDashboardTab == "profile",
                                onClick = { selectedDashboardTab = "profile" },
                                icon = { Icon(if (selectedDashboardTab == "profile") Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle, contentDescription = "Profile") },
                                label = { Text("Profile") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = SohniTeal, indicatorColor = SohniTeal.copy(alpha = 0.15f))
                            )
                        }
                    }
                }
            ) { paddingValues ->
                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    modifier = Modifier.padding(paddingValues)
                ) {
                    composable("splash") {
                        SplashScreen(
                            onSplashComplete = {
                                navController.navigate("dashboard") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("dashboard") {
                        when (selectedDashboardTab) {
                            "chats" -> ChatListScreen(
                                conversations = conversations,
                                onConversationClick = { convId ->
                                    viewModel.setActiveConversation(convId)
                                    navController.navigate("chat_detail")
                                },
                                onNewChatClick = { selectedDashboardTab = "friends" },
                                onNewGroupClick = { viewModel.createGroup("Sohni Privacy Group") }
                            )
                            "calls" -> CallHistoryScreen(
                                callLogs = callLogs,
                                onStartCall = { name, sohniId, type ->
                                    viewModel.startCall(name, sohniId, type)
                                }
                            )
                            "friends" -> FriendsScreen(
                                friends = friends,
                                friendRequests = friendRequests,
                                onAddFriend = { sohniId, name -> viewModel.addFriend(sohniId, name) { } },
                                onAcceptRequest = { req -> viewModel.acceptFriendRequest(req) },
                                onRejectRequest = { req -> viewModel.rejectFriendRequest(req) },
                                onChatWithFriend = { sohniId ->
                                    val conv = conversations.find { it.peerSohniId == sohniId }
                                    if (conv != null) {
                                        viewModel.setActiveConversation(conv.conversationUuid)
                                        navController.navigate("chat_detail")
                                    }
                                }
                            )
                            "premium" -> PremiumMarketplaceScreen(
                                premiumIds = premiumIds,
                                onBuy = { sohniId -> viewModel.buyPremiumId(sohniId) }
                            )
                            "profile" -> ProfileScreen(
                                userProfile = userProfile,
                                onUpdateProfile = { name, bio -> viewModel.updateProfile(name, bio) },
                                onLogout = { viewModel.logout() }
                            )
                        }
                    }

                    composable("chat_detail") {
                        ChatDetailScreen(
                            conversation = activeConv,
                            messages = currentMessages,
                            onBackClick = { navController.popBackStack() },
                            onVoiceCallClick = {
                                viewModel.startCall(activeConv?.title ?: "Contact", activeConv?.peerSohniId ?: "11111111111111", "audio")
                            },
                            onVideoCallClick = {
                                viewModel.startCall(activeConv?.title ?: "Contact", activeConv?.peerSohniId ?: "11111111111111", "video")
                            },
                            onSendMessage = { text, type, mediaUrl, mediaDur, replyId, replyText ->
                                viewModel.sendMessage(text, type, mediaUrl, mediaDur, replyId, replyText)
                            },
                            onReaction = { msgId, emoji ->
                                viewModel.addReaction(msgId, emoji)
                            },
                            onDeleteMessage = { msgId ->
                                viewModel.deleteMessage(msgId)
                            }
                        )
                    }

                    composable("security") {
                        SecurityDashboardScreen(
                            devices = devices,
                            loginRequests = loginRequests,
                            auditLogs = auditLogs,
                            singleDeviceEnforced = singleDeviceEnforced,
                            onToggleSingleDevice = { viewModel.toggleSingleDeviceEnforcement(it) },
                            onApproveRequest = { reqId -> viewModel.approveLogin(reqId) },
                            onDenyRequest = { reqId -> viewModel.denyLogin(reqId) },
                            onEmergencyLogout = { viewModel.logout() }
                        )
                    }

                    composable("notifications") {
                        NotificationsScreen(
                            notifications = notifications,
                            onMarkAllRead = { viewModel.markNotificationsRead() },
                            onNotificationClick = { notif ->
                                if (notif.category == "login_approval") {
                                    navController.navigate("security")
                                }
                            }
                        )
                    }

                    composable("settings") {
                        SettingsScreen(
                            currentTheme = currentTheme,
                            onThemeChange = { viewModel.setThemeSetting(it) },
                            lastSeenEnabled = lastSeenEnabled,
                            onToggleLastSeen = { viewModel.toggleLastSeen(it) },
                            readReceiptsEnabled = readReceiptsEnabled,
                            onToggleReadReceipts = { viewModel.toggleReadReceipts(it) },
                            onNavigateSecurity = { navController.navigate("security") }
                        )
                    }
                }
            }
        }

        // Signature Sohni Login Approval Protocol Popup Dialog
        if (pendingLoginRequest != null) {
            DeviceApprovalDialog(
                request = pendingLoginRequest,
                onApprove = { viewModel.approveLogin(pendingLoginRequest.requestUuid) },
                onDeny = { viewModel.denyLogin(pendingLoginRequest.requestUuid) }
            )
        }

        // Active Call Overlay Screen
        if (isCallActive && activeCall != null) {
            ActiveCallScreen(
                call = activeCall!!,
                onEndCall = { viewModel.endCall() }
            )
        }

        // Incoming Call Overlay Screen
        if (isIncomingCall && activeCall != null) {
            IncomingCallOverlay(
                call = activeCall!!,
                onAccept = { viewModel.acceptIncomingCall() },
                onDecline = { viewModel.endCall() }
            )
        }
    }
}
