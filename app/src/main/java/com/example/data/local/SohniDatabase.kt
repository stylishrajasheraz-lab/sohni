package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfile::class,
        Device::class,
        LoginRequest::class,
        Friend::class,
        FriendRequest::class,
        Conversation::class,
        Message::class,
        PremiumId::class,
        CallLog::class,
        AppNotification::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SohniDatabase : RoomDatabase() {
    abstract fun sohniDao(): SohniDao

    companion object {
        @Volatile
        private var INSTANCE: SohniDatabase? = null

        fun getDatabase(context: Context): SohniDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SohniDatabase::class.java,
                    "sohni_database"
                )
                .addCallback(SohniDatabaseCallback(context.applicationContext))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class SohniDatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    populateInitialData(getDatabase(context).sohniDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: SohniDao) {
            // Initial User Profile
            dao.insertOrUpdateUserProfile(
                UserProfile(
                    uuid = "user_main_001",
                    sohniId = "45839274615829",
                    displayName = "Muhammad Ali",
                    email = "m.ali@sohni.pk",
                    bio = "Security researcher & privacy advocate. Verified Sohni account.",
                    isVerified = true,
                    isPremium = true,
                    premiumCategory = "Diamond",
                    memberSince = "July 2026",
                    lastSeen = "Online",
                    isOnline = true
                )
            )

            // Devices
            dao.insertDevice(
                Device(
                    deviceUuid = "dev_001",
                    deviceName = "Samsung S25 Ultra",
                    manufacturer = "Samsung",
                    model = "SM-S928B",
                    location = "Lahore, Pakistan",
                    ipAddress = "182.185.12.94",
                    isTrusted = true,
                    isActiveSession = true,
                    registeredAt = "2026-07-28 10:15",
                    lastActive = "Just now"
                )
            )
            dao.insertDevice(
                Device(
                    deviceUuid = "dev_002",
                    deviceName = "MacBook Pro M3",
                    manufacturer = "Apple",
                    model = "Mac15,6",
                    location = "Karachi, Pakistan",
                    ipAddress = "111.68.102.14",
                    isTrusted = true,
                    isActiveSession = false,
                    registeredAt = "2026-07-15 14:20",
                    lastActive = "Yesterday 18:30"
                )
            )

            // Pending Login Approval Request (Signature feature!)
            dao.insertLoginRequest(
                LoginRequest(
                    requestUuid = "req_9981",
                    requestingDevice = "Google Pixel 9 Pro",
                    currentDevice = "Samsung S25 Ultra",
                    location = "Islamabad, Pakistan",
                    ipAddress = "202.141.229.8",
                    status = "pending",
                    timestamp = "2 mins ago",
                    expiresAt = System.currentTimeMillis() + 60000
                )
            )

            // Initial Friends
            val friend1 = Friend(
                friendshipUuid = "fr_1",
                sohniId = "11111111111111",
                displayName = "Fatima Khan",
                avatarUrl = "",
                bio = "Cybersecurity engineer. Encrypted chats only.",
                isOnline = true
            )
            val friend2 = Friend(
                friendshipUuid = "fr_2",
                sohniId = "78678678678678",
                displayName = "Zaid Ahmed",
                avatarUrl = "",
                bio = "Building Pakistan's tech future 🚀",
                isOnline = false
            )
            val friend3 = Friend(
                friendshipUuid = "fr_3",
                sohniId = "12345678901234",
                displayName = "Ayesha Malik",
                avatarUrl = "",
                bio = "UI/UX Designer & privacy enthusiast",
                isOnline = true
            )
            dao.insertFriend(friend1)
            dao.insertFriend(friend2)
            dao.insertFriend(friend3)

            // Friend Requests
            dao.insertFriendRequest(
                FriendRequest(
                    requestUuid = "freq_101",
                    senderSohniId = "99998888777766",
                    senderName = "Usman Tariq",
                    senderAvatar = "",
                    message = "Hey Ali! Would love to connect on Sohni.",
                    status = "pending",
                    timestamp = "10 mins ago"
                )
            )

            // Initial Conversations
            dao.insertConversation(
                Conversation(
                    conversationUuid = "conv_1",
                    title = "Fatima Khan",
                    type = "private",
                    peerSohniId = "11111111111111",
                    lastMessage = "Did you verify the X25519 handshake for E2EE?",
                    lastMessageTime = "10:42 AM",
                    unreadCount = 2,
                    isPinned = true,
                    isMuted = false,
                    isOnline = true
                )
            )
            dao.insertConversation(
                Conversation(
                    conversationUuid = "conv_2",
                    title = "Sohni Security Core (Group)",
                    type = "group",
                    lastMessage = "Zaid: Server node 04 has been upgraded.",
                    lastMessageTime = "09:15 AM",
                    unreadCount = 0,
                    isPinned = false,
                    isMuted = false,
                    isOnline = true
                )
            )
            dao.insertConversation(
                Conversation(
                    conversationUuid = "conv_3",
                    title = "Ayesha Malik",
                    type = "private",
                    peerSohniId = "12345678901234",
                    lastMessage = "Sent voice note (0:18)",
                    lastMessageTime = "Yesterday",
                    unreadCount = 0,
                    isPinned = false,
                    isMuted = true,
                    isOnline = true
                )
            )

            // Initial Messages for conv_1
            dao.insertMessage(
                Message(
                    messageUuid = "msg_101",
                    conversationUuid = "conv_1",
                    senderUuid = "user_fatima",
                    senderName = "Fatima Khan",
                    payloadType = "text",
                    content = "Salam Ali! Welcome to Sohni.",
                    status = "seen",
                    sentAt = "10:35 AM",
                    timestampMs = System.currentTimeMillis() - 600000
                )
            )
            dao.insertMessage(
                Message(
                    messageUuid = "msg_102",
                    conversationUuid = "conv_1",
                    senderUuid = "user_main_001",
                    senderName = "Muhammad Ali",
                    payloadType = "text",
                    content = "Walaikum Assalam Fatima! The zero-trust login approval architecture is working smoothly.",
                    status = "seen",
                    sentAt = "10:38 AM",
                    timestampMs = System.currentTimeMillis() - 400000
                )
            )
            dao.insertMessage(
                Message(
                    messageUuid = "msg_103",
                    conversationUuid = "conv_1",
                    senderUuid = "user_fatima",
                    senderName = "Fatima Khan",
                    payloadType = "text",
                    content = "Did you verify the X25519 handshake for E2EE?",
                    status = "delivered",
                    sentAt = "10:42 AM",
                    timestampMs = System.currentTimeMillis() - 200000,
                    reaction = "❤️"
                )
            )

            // Premium IDs
            dao.insertPremiumIds(
                listOf(
                    PremiumId("11111111111111", "Diamond", "50,000 PKR", false, "11111111111111"),
                    PremiumId("22222222222222", "Diamond", "50,000 PKR", true),
                    PremiumId("78678678678678", "Diamond", "75,000 PKR", false, "78678678678678"),
                    PremiumId("12345678901234", "Gold", "25,000 PKR", false, "12345678901234"),
                    PremiumId("12121212121212", "Gold", "25,000 PKR", true),
                    PremiumId("99999999999999", "Diamond", "100,000 PKR", true),
                    PremiumId("55555555555555", "Limited", "30,000 PKR", true),
                    PremiumId("90000000000009", "Special", "15,000 PKR", true)
                )
            )

            // Call Logs
            dao.insertCallLog(
                CallLog(
                    callUuid = "call_01",
                    contactName = "Fatima Khan",
                    contactAvatar = "",
                    contactSohniId = "11111111111111",
                    callType = "video",
                    direction = "incoming",
                    durationText = "12 mins 40 secs",
                    timestamp = "Today, 09:20 AM"
                )
            )
            dao.insertCallLog(
                CallLog(
                    callUuid = "call_02",
                    contactName = "Zaid Ahmed",
                    contactAvatar = "",
                    contactSohniId = "78678678678678",
                    callType = "audio",
                    direction = "missed",
                    durationText = "Missed call",
                    timestamp = "Yesterday, 11:15 PM"
                )
            )
            dao.insertCallLog(
                CallLog(
                    callUuid = "call_03",
                    contactName = "Ayesha Malik",
                    contactAvatar = "",
                    contactSohniId = "12345678901234",
                    callType = "audio",
                    direction = "outgoing",
                    durationText = "05 mins 12 secs",
                    timestamp = "28 July, 16:45"
                )
            )

            // Notifications
            dao.insertNotification(
                AppNotification(
                    notificationUuid = "notif_1",
                    title = "New Login Request Detected",
                    body = "Google Pixel 9 Pro in Islamabad is asking for device approval.",
                    category = "login_approval",
                    isRead = false,
                    timestamp = "2 mins ago"
                )
            )
            dao.insertNotification(
                AppNotification(
                    notificationUuid = "notif_2",
                    title = "Friend Request Received",
                    body = "Usman Tariq sent you a friend request on Sohni.",
                    category = "friend",
                    isRead = false,
                    timestamp = "10 mins ago"
                )
            )
            dao.insertNotification(
                AppNotification(
                    notificationUuid = "notif_3",
                    title = "End-to-End Encryption Keys Rotated",
                    body = "Your local session security keys were successfully rotated.",
                    category = "security",
                    isRead = true,
                    timestamp = "Yesterday"
                )
            )

            // Audit Logs
            dao.insertAuditLog(
                AuditLog(
                    logUuid = "audit_01",
                    action = "Login Approved",
                    metadata = "Approved Samsung S25 Ultra (Primary Active Device)",
                    ipAddress = "182.185.12.94",
                    timestamp = "2026-07-28 10:15"
                )
            )
            dao.insertAuditLog(
                AuditLog(
                    logUuid = "audit_02",
                    action = "Device Registered",
                    metadata = "Registered MacBook Pro M3 as trusted secondary device",
                    ipAddress = "111.68.102.14",
                    timestamp = "2026-07-15 14:20"
                )
            )
        }
    }
}
