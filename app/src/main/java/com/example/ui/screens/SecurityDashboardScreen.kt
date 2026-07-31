package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import com.example.data.model.AuditLog
import com.example.data.model.Device
import com.example.data.model.LoginRequest
import com.example.ui.theme.*

@Composable
fun SecurityDashboardScreen(
    devices: List<Device>,
    loginRequests: List<LoginRequest>,
    auditLogs: List<AuditLog>,
    singleDeviceEnforced: Boolean,
    onToggleSingleDevice: (Boolean) -> Unit,
    onApproveRequest: (String) -> Unit,
    onDenyRequest: (String) -> Unit,
    onEmergencyLogout: () -> Unit
) {
    val context = LocalContext.current
    var showDeviceApprovalDialog by remember { mutableStateOf<LoginRequest?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Zero Trust Architecture Header
        Surface(
            color = SohniTeal,
            contentColor = PureWhite,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(28.dp))
                    Text(
                        text = "Zero Trust Security Center",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Sohni uses Zero Trust & Defense in Depth. Every socket & API request is verified. Only 1 active device session is permitted at a time.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                    color = CloudWhite.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pending Login Approval Alerts (Signature Feature!)
        val pendingRequests = loginRequests.filter { it.status == "pending" }
        if (pendingRequests.isNotEmpty()) {
            Text(
                text = "⚠️ Login Approval Requests",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = SunburstOrange)
            )
            Spacer(modifier = Modifier.height(8.dp))

            pendingRequests.forEach { req ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SunburstOrange.copy(alpha = 0.12f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, SunburstOrange),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "New Device Attempt: ${req.requestingDevice}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            )
                            Badge(containerColor = SunburstOrange) { Text("Pending") }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Location: ${req.location} • IP: ${req.ipAddress}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onDenyRequest(req.requestUuid) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAccent)
                            ) {
                                Text("Deny")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onApproveRequest(req.requestUuid) },
                                colors = ButtonDefaults.buttonColors(containerColor = SohniTeal)
                            ) {
                                Text("Approve Login")
                            }
                        }
                    }
                }
            }
        }

        // Active Device & Registered Devices
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Registered & Active Devices",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))

                devices.forEach { dev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (dev.isActiveSession) SohniTeal.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (dev.deviceName.contains("MacBook")) Icons.Default.Laptop else Icons.Default.Smartphone,
                                contentDescription = null,
                                tint = if (dev.isActiveSession) SohniTeal else MutedSlate
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(dev.deviceName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp))
                                if (dev.isActiveSession) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(SohniTeal)
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text("ACTIVE NOW", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = PureWhite)
                                    }
                                }
                            }
                            Text("Location: ${dev.location} • IP: ${dev.ipAddress}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MutedSlate)
                            Text("Registered: ${dev.registeredAt}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = MutedSlate)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security Policy Switch
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enforce Single Active Device", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Automatically revoke older session keys when new device logs in.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    Switch(
                        checked = singleDeviceEnforced,
                        onCheckedChange = onToggleSingleDevice,
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = SohniTeal)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Audit Logs Preview
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Security Audit Logs", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(12.dp))

                auditLogs.take(5).forEach { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = SohniTeal, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.action, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp))
                            Text(log.metadata, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MutedSlate)
                        }
                        Text(log.timestamp, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = MutedSlate)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                onEmergencyLogout()
                Toast.makeText(context, "All active sessions revoked!", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = CoralAccent),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Emergency Logout (Revoke All Sessions)")
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
