package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CallLog
import com.example.ui.theme.*

@Composable
fun CallHistoryScreen(
    callLogs: List<CallLog>,
    onStartCall: (name: String, sohniId: String, type: String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = SohniTeal)
                Text(
                    text = "Calls use WebRTC DTLS-SRTP peer-to-peer media encryption. Signaling passes through Sohni server.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (callLogs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No recent call history", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(callLogs, key = { it.callUuid }) { call ->
                    CallLogItem(
                        call = call,
                        onCallBack = { onStartCall(call.contactName, call.contactSohniId, call.callType) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(start = 72.dp))
                }
            }
        }
    }
}

@Composable
fun CallLogItem(
    call: CallLog,
    onCallBack: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCallBack() },
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SohniTeal),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = call.contactName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PureWhite)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = call.contactName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val (icon, tint) = when (call.direction) {
                        "incoming" -> Icons.Default.CallReceived to SohniTeal
                        "outgoing" -> Icons.Default.CallMade to SkyCyan
                        else -> Icons.Default.CallMissed to CoralAccent
                    }
                    Icon(icon, contentDescription = call.direction, tint = tint, modifier = Modifier.size(14.dp))
                    Text(
                        text = "${call.timestamp} • ${call.durationText}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MutedSlate
                    )
                }
            }

            IconButton(onClick = onCallBack) {
                Icon(
                    imageVector = if (call.callType == "video") Icons.Default.Videocam else Icons.Default.Call,
                    contentDescription = "Call back",
                    tint = SohniTeal
                )
            }
        }
    }
}

@Composable
fun IncomingCallOverlay(
    call: CallLog,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightSlate.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(SohniTeal),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = call.contactName.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineLarge.copy(color = PureWhite, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = call.contactName,
                style = MaterialTheme.typography.headlineMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Sohni ID: ${call.contactSohniId}",
                style = MaterialTheme.typography.bodyMedium.copy(color = CloudWhite.copy(alpha = 0.8f))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = SkyCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Incoming Encrypted ${call.callType.replaceFirstChar { it.uppercase() }} Call...",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SkyCyan, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(80.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Decline Button
                FloatingActionButton(
                    onClick = onDecline,
                    containerColor = CoralAccent,
                    contentColor = PureWhite,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "Decline", modifier = Modifier.size(28.dp))
                }

                // Accept Button
                FloatingActionButton(
                    onClick = onAccept,
                    containerColor = SohniTeal,
                    contentColor = PureWhite,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Accept", modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
fun ActiveCallScreen(
    call: CallLog,
    onEndCall: () -> Unit
) {
    var isMuted by remember { mutableStateOf(false) }
    var isSpeaker by remember { mutableStateOf(true) }
    var isVideoOn by remember { mutableStateOf(call.callType == "video") }
    var isFrontCamera by remember { mutableStateOf(true) }

    // Pulsing animation for audio waveform
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(1000), repeatMode = RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightSlate)
    ) {
        if (isVideoOn) {
            // Simulated Video stream background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1E293B)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = SohniTeal, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Live WebRTC Encrypted Stream (${call.contactName})", color = CloudWhite, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Floating Local Preview Box
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 16.dp)
                    .width(110.dp)
                    .height(150.dp),
                shape = RoundedCornerShape(12.dp),
                color = MidnightSlate,
                border = androidx.compose.foundation.BorderStroke(2.dp, SohniTeal)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Self View", color = CloudWhite, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            // Audio Call View
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(SohniTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = call.contactName.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineLarge.copy(color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 48.sp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(call.contactName, style = MaterialTheme.typography.headlineMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Text("04:12 • E2EE Direct P2P (DTLS-SRTP)", style = MaterialTheme.typography.bodySmall.copy(color = SkyCyan))
            }
        }

        // Top Status
        Surface(
            color = Color.Black.copy(alpha = 0.4f),
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding( horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = SohniTeal, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Quality: Excellent", color = PureWhite, style = MaterialTheme.typography.bodySmall)
                }
                Text("Sohni WebRTC v1.0", color = CloudWhite.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            }
        }

        // Bottom Controls
        Surface(
            color = Color.Black.copy(alpha = 0.6f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { isMuted = !isMuted }) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute",
                        tint = if (isMuted) CoralAccent else PureWhite
                    )
                }

                IconButton(onClick = { isSpeaker = !isSpeaker }) {
                    Icon(
                        imageVector = if (isSpeaker) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                        contentDescription = "Speaker",
                        tint = if (isSpeaker) SkyCyan else PureWhite
                    )
                }

                if (call.callType == "video") {
                    IconButton(onClick = { isVideoOn = !isVideoOn }) {
                        Icon(
                            imageVector = if (isVideoOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = "Video On/Off",
                            tint = PureWhite
                        )
                    }

                    IconButton(onClick = { isFrontCamera = !isFrontCamera }) {
                        Icon(Icons.Default.Cameraswitch, contentDescription = "Switch Camera", tint = PureWhite)
                    }
                }

                FloatingActionButton(
                    onClick = onEndCall,
                    containerColor = CoralAccent,
                    contentColor = PureWhite,
                    modifier = Modifier.size(54.dp)
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End Call")
                }
            }
        }
    }
}
