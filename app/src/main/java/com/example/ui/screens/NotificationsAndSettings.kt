package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppNotification
import com.example.ui.AppThemeSetting
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notifications Hub", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark all read", color = SohniTeal)
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("You're all caught up!", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.notificationUuid }) { notif ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (!notif.isRead) SohniTeal.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNotificationClick(notif) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (notif.category) {
                                            "login_approval" -> SunburstOrange
                                            "security" -> CoralAccent
                                            "friend" -> SohniTeal
                                            else -> SkyCyan
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (notif.category) {
                                        "login_approval" -> Icons.Default.PhonelinkLock
                                        "security" -> Icons.Default.Security
                                        "friend" -> Icons.Default.PersonAdd
                                        else -> Icons.Default.Notifications
                                    },
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(notif.timestamp, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    currentTheme: AppThemeSetting,
    onThemeChange: (AppThemeSetting) -> Unit,
    lastSeenEnabled: Boolean,
    onToggleLastSeen: (Boolean) -> Unit,
    readReceiptsEnabled: Boolean,
    onToggleReadReceipts: (Boolean) -> Unit,
    onNavigateSecurity: () -> Unit
) {
    val context = LocalContext.current
    var isCacheCleared by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Privacy Section
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Privacy Controls", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = SohniTeal))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show Last Seen & Online Status", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text("Allow friends to see when you are active on Sohni.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    Switch(
                        checked = lastSeenEnabled,
                        onCheckedChange = onToggleLastSeen,
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = SohniTeal)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Send Read Receipts", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text("Show double ticks when you have read incoming messages.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    Switch(
                        checked = readReceiptsEnabled,
                        onCheckedChange = onToggleReadReceipts,
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = SohniTeal)
                    )
                }
            }
        }

        // Appearance Section
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Appearance & Theme", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = SohniTeal))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    FilterChip(
                        selected = currentTheme == AppThemeSetting.SYSTEM,
                        onClick = { onThemeChange(AppThemeSetting.SYSTEM) },
                        label = { Text("System Default") }
                    )
                    FilterChip(
                        selected = currentTheme == AppThemeSetting.LIGHT,
                        onClick = { onThemeChange(AppThemeSetting.LIGHT) },
                        label = { Text("Light") }
                    )
                    FilterChip(
                        selected = currentTheme == AppThemeSetting.DARK,
                        onClick = { onThemeChange(AppThemeSetting.DARK) },
                        label = { Text("Dark Mode") }
                    )
                }
            }
        }

        // Storage & Cache Cleaner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Storage & Local Cache", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = SohniTeal))
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Cached Media Files", style = MaterialTheme.typography.bodyMedium)
                    Text(if (isCacheCleared) "0 MB" else "48.2 MB", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Encrypted Database Size", style = MaterialTheme.typography.bodyMedium)
                    Text("1.8 MB", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = {
                        isCacheCleared = true
                        Toast.makeText(context, "Local cache cleared successfully!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null, tint = SohniTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Temporary Cache", color = SohniTeal)
                }
            }
        }

        // Security Shortcut
        Card(
            colors = CardDefaults.cardColors(containerColor = SohniTeal.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateSecurity() }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = SohniTeal)
                    Column {
                        Text("Security Center & Devices", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Manage active sessions and Zero Trust policies", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SohniTeal)
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
