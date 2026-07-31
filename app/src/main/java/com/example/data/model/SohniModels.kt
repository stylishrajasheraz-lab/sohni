package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val uuid: String = "user_main_001",
    val sohniId: String = "45839274615829",
    val displayName: String = "Muhammad Ali",
    val email: String = "m.ali@sohni.pk",
    val avatarUrl: String = "",
    val bio: String = "Security researcher & privacy advocate. Communicating via Sohni.",
    val isVerified: Boolean = true,
    val isPremium: Boolean = true,
    val premiumCategory: String = "Diamond",
    val memberSince: String = "July 2026",
    val lastSeen: String = "Online",
    val isOnline: Boolean = true
)

@Entity(tableName = "devices")
data class Device(
    @PrimaryKey val deviceUuid: String,
    val userUuid: String = "user_main_001",
    val deviceName: String,
    val manufacturer: String,
    val model: String,
    val location: String,
    val ipAddress: String,
    val isTrusted: Boolean,
    val isActiveSession: Boolean,
    val registeredAt: String,
    val lastActive: String
)

@Entity(tableName = "login_requests")
data class LoginRequest(
    @PrimaryKey val requestUuid: String,
    val requestingDevice: String,
    val currentDevice: String,
    val location: String,
    val ipAddress: String,
    val status: String, // "pending", "approved", "denied", "expired"
    val timestamp: String,
    val expiresAt: Long
)

@Entity(tableName = "friends")
data class Friend(
    @PrimaryKey val friendshipUuid: String,
    val sohniId: String,
    val displayName: String,
    val avatarUrl: String,
    val bio: String,
    val isOnline: Boolean,
    val status: String = "accepted"
)

@Entity(tableName = "friend_requests")
data class FriendRequest(
    @PrimaryKey val requestUuid: String,
    val senderSohniId: String,
    val senderName: String,
    val senderAvatar: String,
    val message: String,
    val status: String, // "pending", "accepted", "rejected"
    val timestamp: String
)

@Entity(tableName = "conversations")
data class Conversation(
    @PrimaryKey val conversationUuid: String,
    val title: String,
    val type: String, // "private", "group"
    val peerSohniId: String = "",
    val avatarUrl: String = "",
    val lastMessage: String = "",
    val lastMessageTime: String = "",
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isOnline: Boolean = false
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val messageUuid: String,
    val conversationUuid: String,
    val senderUuid: String,
    val senderName: String,
    val payloadType: String, // "text", "image", "audio", "video", "file", "location", "system"
    val content: String,
    val mediaUrl: String = "",
    val mediaDuration: String = "",
    val replyToMessageUuid: String? = null,
    val replyToContent: String? = null,
    val status: String, // "sent", "delivered", "seen", "failed", "queued"
    val sentAt: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val isEdited: Boolean = false,
    val isDeleted: Boolean = false,
    val reaction: String = ""
)

@Entity(tableName = "premium_ids")
data class PremiumId(
    @PrimaryKey val sohniId: String,
    val category: String, // "Diamond", "Gold", "Limited", "Special"
    val pricePKR: String,
    val isAvailable: Boolean,
    val ownerSohniId: String? = null
)

@Entity(tableName = "call_logs")
data class CallLog(
    @PrimaryKey val callUuid: String,
    val contactName: String,
    val contactAvatar: String,
    val contactSohniId: String,
    val callType: String, // "audio", "video"
    val direction: String, // "incoming", "outgoing", "missed"
    val durationText: String,
    val timestamp: String
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey val notificationUuid: String,
    val title: String,
    val body: String,
    val category: String, // "message", "call", "friend", "security", "login_approval"
    val isRead: Boolean = false,
    val timestamp: String,
    val actionRoute: String = ""
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey val logUuid: String,
    val action: String,
    val metadata: String,
    val ipAddress: String,
    val timestamp: String
)
