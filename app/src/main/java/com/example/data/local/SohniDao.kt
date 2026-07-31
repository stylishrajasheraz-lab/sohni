package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SohniDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE uuid = 'user_main_001'")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserProfile(userProfile: UserProfile)

    // Conversations
    @Query("SELECT * FROM conversations ORDER BY isPinned DESC, conversationUuid DESC")
    fun getAllConversations(): Flow<List<Conversation>>

    @Query("SELECT * FROM conversations WHERE conversationUuid = :id")
    suspend fun getConversationById(id: String): Conversation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: Conversation)

    @Update
    suspend fun updateConversation(conversation: Conversation)

    @Query("DELETE FROM conversations WHERE conversationUuid = :id")
    suspend fun deleteConversation(id: String)

    // Messages
    @Query("SELECT * FROM messages WHERE conversationUuid = :conversationId ORDER BY timestampMs ASC")
    fun getMessagesForConversation(conversationId: String): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Update
    suspend fun updateMessage(message: Message)

    @Query("DELETE FROM messages WHERE messageUuid = :messageId")
    suspend fun deleteMessage(messageId: String)

    // Devices
    @Query("SELECT * FROM devices ORDER BY isActiveSession DESC")
    fun getAllDevices(): Flow<List<Device>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: Device)

    @Update
    suspend fun updateDevice(device: Device)

    @Query("DELETE FROM devices WHERE deviceUuid = :id")
    suspend fun deleteDevice(id: String)

    // Login Requests
    @Query("SELECT * FROM login_requests ORDER BY timestamp DESC")
    fun getLoginRequests(): Flow<List<LoginRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoginRequest(request: LoginRequest)

    @Update
    suspend fun updateLoginRequest(request: LoginRequest)

    // Friends
    @Query("SELECT * FROM friends WHERE status = 'accepted'")
    fun getAllFriends(): Flow<List<Friend>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend)

    @Query("DELETE FROM friends WHERE friendshipUuid = :id")
    suspend fun deleteFriend(id: String)

    // Friend Requests
    @Query("SELECT * FROM friend_requests ORDER BY timestamp DESC")
    fun getFriendRequests(): Flow<List<FriendRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriendRequest(request: FriendRequest)

    @Update
    suspend fun updateFriendRequest(request: FriendRequest)

    // Premium IDs
    @Query("SELECT * FROM premium_ids")
    fun getPremiumIds(): Flow<List<PremiumId>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPremiumIds(list: List<PremiumId>)

    @Update
    suspend fun updatePremiumId(premiumId: PremiumId)

    // Call Logs
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun getCallLogs(): Flow<List<CallLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLog)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotifications(): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)

    @Query("UPDATE notifications SET isRead = 1 WHERE notificationUuid = :id")
    suspend fun markNotificationAsRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(auditLog: AuditLog)
}
