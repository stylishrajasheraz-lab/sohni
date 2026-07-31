package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Conversation
import com.example.data.model.Message
import com.example.ui.components.E2EEBanner
import com.example.ui.components.MessageBubbleItem
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatListScreen(
    conversations: List<Conversation>,
    onConversationClick: (String) -> Unit,
    onNewChatClick: () -> Unit,
    onNewGroupClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNewMenu by remember { mutableStateOf(false) }

    val filteredList = remember(conversations, searchQuery) {
        if (searchQuery.isBlank()) conversations
        else conversations.filter { it.title.contains(searchQuery, ignoreCase = true) || it.lastMessage.contains(searchQuery, ignoreCase = true) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search chats or 14-digit Sohni ID...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = SohniTeal
                )
            )

            // Empty state if no chats
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "No chats", tint = MutedSlate, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No conversations found", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Start a secure conversation or add a friend using Sohni ID.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onNewChatClick,
                            colors = ButtonDefaults.buttonColors(containerColor = SohniTeal)
                        ) {
                            Text("New Conversation")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredList, key = { it.conversationUuid }) { conv ->
                        ConversationItem(
                            conversation = conv,
                            onClick = { onConversationClick(conv.conversationUuid) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }

        // Floating Action Button for New Chat / New Group
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            FloatingActionButton(
                onClick = { showNewMenu = true },
                containerColor = SohniTeal,
                contentColor = PureWhite
            ) {
                Icon(Icons.Default.Chat, contentDescription = "New Chat")
            }

            DropdownMenu(
                expanded = showNewMenu,
                onDismissRequest = { showNewMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("New Chat (Add Sohni ID)") },
                    leadingIcon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = SohniTeal) },
                    onClick = {
                        showNewMenu = false
                        onNewChatClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("New Group Chat") },
                    leadingIcon = { Icon(Icons.Default.GroupAdd, contentDescription = null, tint = SohniTeal) },
                    onClick = {
                        showNewMenu = false
                        onNewGroupClick()
                    }
                )
            }
        }
    }
}

@Composable
fun ConversationItem(
    conversation: Conversation,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (conversation.type == "group") SunburstOrange.copy(alpha = 0.85f)
                            else SohniTeal
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = conversation.title.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                }

                if (conversation.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(SkyCyan)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Info Column
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = conversation.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (conversation.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (conversation.isPinned) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.PushPin, contentDescription = "Pinned", tint = SunburstOrange, modifier = Modifier.size(14.dp))
                        }
                    }

                    Text(
                        text = conversation.lastMessageTime,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = if (conversation.unreadCount > 0) SohniTeal else MutedSlate
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = conversation.lastMessage,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (conversation.isMuted) {
                            Icon(Icons.Default.VolumeOff, contentDescription = "Muted", tint = MutedSlate, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        if (conversation.unreadCount > 0) {
                            Badge(
                                containerColor = SunburstOrange,
                                contentColor = PureWhite
                            ) {
                                Text(conversation.unreadCount.toString())
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    conversation: Conversation?,
    messages: List<Message>,
    onBackClick: () -> Unit,
    onVoiceCallClick: () -> Unit,
    onVideoCallClick: () -> Unit,
    onSendMessage: (text: String, type: String, mediaUrl: String, mediaDuration: String, replyToId: String?, replyToText: String?) -> Unit,
    onReaction: (String, String) -> Unit,
    onDeleteMessage: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var selectedReplyMessage by remember { mutableStateOf<Message?>(null) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceTimerSeconds by remember { mutableIntStateOf(0) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Auto-scroll to bottom on new message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Live Voice note recording timer simulation
    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceTimerSeconds = 0
            while (isRecordingVoice) {
                delay(1000)
                voiceTimerSeconds++
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SohniTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = conversation?.title?.take(1)?.uppercase() ?: "S",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PureWhite)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = conversation?.title ?: "Secure Chat",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (conversation?.isOnline == true) SkyCyan else MutedSlate)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (conversation?.isOnline == true) "Online • E2EE Verified" else "Last seen recently",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onVoiceCallClick) {
                        Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = SohniTeal)
                    }
                    IconButton(onClick = onVideoCallClick) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = SohniTeal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // E2EE Banner
            E2EEBanner()

            // Message List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(messages, key = { it.messageUuid }) { msg ->
                    val isOutgoing = msg.senderUuid == "user_main_001"
                    MessageBubbleItem(
                        message = msg,
                        isOutgoing = isOutgoing,
                        onLongClick = {
                            selectedReplyMessage = msg
                        },
                        onReactionSelect = { emoji ->
                            onReaction(msg.messageUuid, emoji)
                        }
                    )
                }
            }

            // Reply Banner if replying
            if (selectedReplyMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Replying to ${selectedReplyMessage?.senderName}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = SohniTeal)
                            )
                            Text(
                                text = selectedReplyMessage?.content ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { selectedReplyMessage = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel reply")
                        }
                    }
                }
            }

            // Live Voice Recording Bar or Standard Input
            if (isRecordingVoice) {
                Surface(
                    color = CoralAccent.copy(alpha = 0.15f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(CoralAccent)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Recording: 0:${if (voiceTimerSeconds < 10) "0$voiceTimerSeconds" else voiceTimerSeconds}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = CoralAccent)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = { isRecordingVoice = false }) {
                                Text("Cancel", color = CoralAccent)
                            }
                            Button(
                                onClick = {
                                    isRecordingVoice = false
                                    onSendMessage("Voice note (0:${if (voiceTimerSeconds < 10) "0$voiceTimerSeconds" else voiceTimerSeconds})", "audio", "voice_rec.aac", "0:${if (voiceTimerSeconds < 10) "0$voiceTimerSeconds" else voiceTimerSeconds}", selectedReplyMessage?.messageUuid, selectedReplyMessage?.content)
                                    selectedReplyMessage = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SohniTeal)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send voice note")
                            }
                        }
                    }
                }
            } else {
                // Bottom Input Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showAttachmentSheet = true }) {
                            Icon(Icons.Default.AttachFile, contentDescription = "Attachments", tint = SohniTeal)
                        }

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Type encrypted message...") },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                focusedBorderColor = SohniTeal
                            )
                        )

                        if (inputText.isBlank()) {
                            // Mic button to record voice note
                            IconButton(onClick = { isRecordingVoice = true }) {
                                Icon(Icons.Default.Mic, contentDescription = "Record Voice Note", tint = SunburstOrange)
                            }
                        } else {
                            IconButton(onClick = {
                                val text = inputText
                                inputText = ""
                                onSendMessage(text, "text", "", "", selectedReplyMessage?.messageUuid, selectedReplyMessage?.content)
                                selectedReplyMessage = null
                            }) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(SohniTeal),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = PureWhite, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Attachment Menu Bottom Sheet
    if (showAttachmentSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachmentSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Share Encrypted File",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AttachmentOption(icon = Icons.Default.CameraAlt, label = "Camera", color = SohniTeal) {
                        showAttachmentSheet = false
                        onSendMessage("Shared photo from camera", "image", "photo.jpg", "", null, null)
                    }
                    AttachmentOption(icon = Icons.Default.PhotoLibrary, label = "Gallery", color = SunburstOrange) {
                        showAttachmentSheet = false
                        onSendMessage("Shared image asset", "image", "gallery.jpg", "", null, null)
                    }
                    AttachmentOption(icon = Icons.Default.InsertDriveFile, label = "Document", color = SkyCyan) {
                        showAttachmentSheet = false
                        onSendMessage("Security_Report.pdf", "file", "report.pdf", "", null, null)
                    }
                    AttachmentOption(icon = Icons.Default.LocationOn, label = "Location", color = CoralAccent) {
                        showAttachmentSheet = false
                        onSendMessage("Location: Islamabad, Pakistan (33.6844, 73.0479)", "text", "", "", null, null)
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}
