package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Friend
import com.example.data.model.FriendRequest
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    friends: List<Friend>,
    friendRequests: List<FriendRequest>,
    onAddFriend: (sohniId: String, name: String) -> Unit,
    onAcceptRequest: (FriendRequest) -> Unit,
    onRejectRequest: (FriendRequest) -> Unit,
    onChatWithFriend: (sohniId: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = SohniTeal
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("My Friends (${friends.size})") },
                icon = { Icon(Icons.Default.People, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Requests (${friendRequests.filter { it.status == "pending" }.size})") },
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) }
            )
        }

        when (selectedTab) {
            0 -> FriendsListTab(friends = friends, onChat = onChatWithFriend, onAddClick = { showAddDialog = true })
            1 -> FriendRequestsTab(requests = friendRequests, onAccept = onAcceptRequest, onReject = onRejectRequest)
        }
    }

    if (showAddDialog) {
        AddFriendDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { sohniId, name ->
                onAddFriend(sohniId, name)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun FriendsListTab(
    friends: List<Friend>,
    onChat: (String) -> Unit,
    onAddClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (friends.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.GroupOff, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No friends added yet", style = MaterialTheme.typography.titleMedium)
                    Text("Add friends by entering their permanent 14-digit Sohni ID or scanning their QR code.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onAddClick, colors = ButtonDefaults.buttonColors(containerColor = SohniTeal)) {
                        Text("Add Friend by Sohni ID")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                item {
                    Button(
                        onClick = onAddClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SohniTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Friend by 14-Digit Sohni ID")
                    }
                }

                items(friends, key = { it.friendshipUuid }) { friend ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChat(friend.sohniId) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(SohniTeal),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(friend.displayName.take(1).uppercase(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PureWhite))
                                }
                                if (friend.isOnline) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(SkyCyan)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(friend.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp))
                                Text("ID: ${friend.sohniId}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = SohniTeal)
                                Text(friend.bio, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MutedSlate, maxLines = 1)
                            }

                            IconButton(onClick = { onChat(friend.sohniId) }) {
                                Icon(Icons.Default.Chat, contentDescription = "Chat", tint = SohniTeal)
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(start = 72.dp))
                }
            }
        }
    }
}

@Composable
fun FriendRequestsTab(
    requests: List<FriendRequest>,
    onAccept: (FriendRequest) -> Unit,
    onReject: (FriendRequest) -> Unit
) {
    val pending = requests.filter { it.status == "pending" }

    if (pending.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No pending friend requests", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(pending, key = { it.requestUuid }) { req ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SohniTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(req.senderName.take(1).uppercase(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PureWhite))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(req.senderName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("Sohni ID: ${req.senderSohniId}", style = MaterialTheme.typography.bodySmall.copy(color = SohniTeal))
                            }
                            Text(req.timestamp, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }

                        if (req.message.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "\"${req.message}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onReject(req) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAccent)
                            ) {
                                Text("Reject")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onAccept(req) },
                                colors = ButtonDefaults.buttonColors(containerColor = SohniTeal)
                            ) {
                                Text("Accept Friend")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddFriendDialog(
    onDismiss: () -> Unit,
    onAdd: (sohniId: String, name: String) -> Unit
) {
    var idInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Friend by Sohni ID") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Every Sohni user has a permanent unique 14-digit ID (e.g., 11111111111111 or 78678678678678).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )

                OutlinedTextField(
                    value = idInput,
                    onValueChange = {
                        if (it.length <= 14) idInput = it
                    },
                    label = { Text("14-Digit Sohni ID") },
                    placeholder = { Text("45839274615829") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name (Optional)") },
                    placeholder = { Text("Friend's name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg.isNotEmpty()) {
                    Text(errorMsg, color = CoralAccent, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (idInput.length < 10) {
                        errorMsg = "Please enter a valid Sohni ID (at least 10-14 digits)."
                    } else {
                        onAdd(idInput, nameInput)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SohniTeal)
            ) {
                Text("Add Friend")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
