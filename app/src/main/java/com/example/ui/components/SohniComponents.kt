package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Message
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SohniTopBar(
    title: String = "Sohni",
    subtitle: String? = "Pakistan's Secure Network",
    unreadNotifCount: Int = 1,
    hasPendingLoginApproval: Boolean = true,
    onNotifClick: () -> Unit,
    onSecurityClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = PureWhite,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Sohni Shield Logo",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SunburstOrange)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "E2EE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = PureWhite
                                )
                            }
                        }
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = CloudWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = PureWhite)
                    }

                    // Security Dashboard icon with active device approval pulse if present
                    Box {
                        IconButton(onClick = onSecurityClick) {
                            Icon(Icons.Default.Security, contentDescription = "Security Dashboard", tint = PureWhite)
                        }
                        if (hasPendingLoginApproval) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-6).dp, y = 6.dp)
                                    .clip(CircleShape)
                                    .background(SunburstOrange)
                            )
                        }
                    }

                    // Notification hub
                    Box {
                        IconButton(onClick = onNotifClick) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = PureWhite)
                        }
                        if (unreadNotifCount > 0) {
                            Badge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 6.dp),
                                containerColor = SunburstOrange,
                                contentColor = PureWhite
                            ) {
                                Text(unreadNotifCount.toString())
                            }
                        }
                    }

                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = PureWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun E2EEBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        color = SohniTeal.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SohniTeal.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Encrypted",
                tint = SohniTeal,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Messages & calls are end-to-end encrypted (X25519 / AES-256). No one outside this chat can read them.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun VoiceNotePlayer(
    durationText: String = "0:18",
    isPlaying: Boolean,
    onTogglePlay: () -> Unit
) {
    var playSpeed by remember { mutableStateOf("1x") }

    Surface(
        color = SohniTeal.copy(alpha = 0.12f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.width(220.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SohniTeal)
                    .clickable { onTogglePlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                // Waveform animation
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                ) {
                    val barWidth = 3.dp.toPx()
                    val gap = 2.dp.toPx()
                    val count = (size.width / (barWidth + gap)).toInt()
                    for (i in 0 until count) {
                        val heightFactor = if (isPlaying && (i % 2 == 0)) 0.9f else (0.3f + (i % 5) * 0.12f)
                        val barHeight = size.height * heightFactor
                        drawRoundRect(
                            color = if (i < count / 2) SohniTeal else SohniTeal.copy(alpha = 0.4f),
                            topLeft = androidx.compose.ui.geometry.Offset(i * (barWidth + gap), (size.height - barHeight) / 2),
                            size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = durationText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = MutedSlate
                    )
                    Text(
                        text = playSpeed,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = SohniTeal,
                        modifier = Modifier.clickable {
                            playSpeed = when (playSpeed) {
                                "1x" -> "1.5x"
                                "1.5x" -> "2x"
                                else -> "1x"
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MessageBubbleItem(
    message: Message,
    isOutgoing: Boolean,
    onLongClick: () -> Unit,
    onReactionSelect: (String) -> Unit
) {
    var showReactionMenu by remember { mutableStateOf(false) }

    val bubbleBg = if (isOutgoing) SohniTeal else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isOutgoing) PureWhite else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        contentAlignment = if (isOutgoing) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start
        ) {
            Surface(
                color = bubbleBg,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isOutgoing) 18.dp else 4.dp,
                    bottomEnd = if (isOutgoing) 4.dp else 18.dp
                ),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                showReactionMenu = true
                                onLongClick()
                            }
                        )
                    }
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {

                    // Reply header preview if present
                    if (message.replyToContent != null) {
                        Surface(
                            color = if (isOutgoing) PureWhite.copy(alpha = 0.2f) else SohniTeal.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                Text(
                                    text = "Replying to message",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = if (isOutgoing) PureWhite else SohniTeal
                                )
                                Text(
                                    text = message.replyToContent,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isOutgoing) CloudWhite else MutedSlate
                                )
                            }
                        }
                    }

                    // Message Content per PayloadType
                    when (message.payloadType) {
                        "audio" -> {
                            var isPlayingVoice by remember { mutableStateOf(false) }
                            VoiceNotePlayer(
                                durationText = if (message.mediaDuration.isNotBlank()) message.mediaDuration else "0:14",
                                isPlaying = isPlayingVoice,
                                onTogglePlay = { isPlayingVoice = !isPlayingVoice }
                            )
                        }
                        "image" -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CloudWhite.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Image, contentDescription = "Image attachment", tint = if (isOutgoing) PureWhite else SohniTeal, modifier = Modifier.size(32.dp))
                                    Text(
                                        text = "Encrypted Image Attachment",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                        color = if (isOutgoing) PureWhite else SohniTeal
                                    )
                                }
                            }
                            if (message.content.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = message.content, style = MaterialTheme.typography.bodyMedium, color = textColor)
                            }
                        }
                        "file" -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .background(PureWhite.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Icon(Icons.Default.InsertDriveFile, contentDescription = "File", tint = if (isOutgoing) PureWhite else SohniTeal)
                                Column {
                                    Text(text = message.content.ifBlank { "Encrypted Document.pdf" }, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp), color = textColor)
                                    Text(text = "2.4 MB • Verified Hash", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = if (isOutgoing) CloudWhite else MutedSlate)
                                }
                            }
                        }
                        else -> {
                            Text(
                                text = message.content,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 18.sp),
                                color = textColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Footer with Timestamp, Edited badge & Ticks
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (message.isEdited) {
                            Text(
                                text = "Edited",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                color = if (isOutgoing) CloudWhite.copy(alpha = 0.8f) else MutedSlate
                            )
                        }
                        Text(
                            text = message.sentAt,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = if (isOutgoing) CloudWhite.copy(alpha = 0.85f) else MutedSlate
                        )
                        if (isOutgoing) {
                            val icon = when (message.status) {
                                "seen" -> Icons.Default.DoneAll
                                "delivered" -> Icons.Default.DoneAll
                                else -> Icons.Default.Done
                            }
                            val tint = if (message.status == "seen") SkyCyan else CloudWhite
                            Icon(imageVector = icon, contentDescription = message.status, tint = tint, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Display reaction badge if present
            if (message.reaction.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.offset(y = (-8).dp)
                ) {
                    Text(
                        text = message.reaction,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Reactions Popup Menu
        if (showReactionMenu) {
            DropdownMenu(
                expanded = showReactionMenu,
                onDismissRequest = { showReactionMenu = false }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("👍", "❤️", "😂", "😮", "😢", "😡").forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 20.sp,
                            modifier = Modifier
                                .clickable {
                                    onReactionSelect(emoji)
                                    showReactionMenu = false
                                }
                                .padding(4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QRCodeView(sohniId: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Simulated QR Grid graphic
            Canvas(modifier = Modifier.size(180.dp)) {
                val cellSize = size.width / 10f
                for (row in 0 until 10) {
                    for (col in 0 until 10) {
                        // Position finder patterns in corners
                        val isFinder = (row < 3 && col < 3) || (row < 3 && col > 6) || (row > 6 && col < 3)
                        val isFilled = isFinder || ((row + col * 3 + sohniId.hashCode()) % 2 == 0)
                        if (isFilled) {
                            drawRect(
                                color = if (isFinder) Color(0xFF0B8B8C) else Color(0xFF0F172A),
                                topLeft = androidx.compose.ui.geometry.Offset(col * cellSize, row * cellSize),
                                size = androidx.compose.ui.geometry.Size(cellSize - 1.5f, cellSize - 1.5f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PERMANENT SOHNI ID",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
                color = MutedSlate
            )
            Text(
                text = sohniId,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = SohniTeal
            )
        }
    }
}
