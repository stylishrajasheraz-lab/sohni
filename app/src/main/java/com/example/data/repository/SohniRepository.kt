package com.example.data.repository

import com.example.data.local.SohniDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class SohniRepository(val dao: SohniDao) {

    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val conversations: Flow<List<Conversation>> = dao.getAllConversations()
    val devices: Flow<List<Device>> = dao.getAllDevices()
    val loginRequests: Flow<List<LoginRequest>> = dao.getLoginRequests()
    val friends: Flow<List<Friend>> = dao.getAllFriends()
    val friendRequests: Flow<List<FriendRequest>> = dao.getFriendRequests()
    val premiumIds: Flow<List<PremiumId>> = dao.getPremiumIds()
    val callLogs: Flow<List<CallLog>> = dao.getCallLogs()
    val notifications: Flow<List<AppNotification>> = dao.getNotifications()
    val auditLogs: Flow<List<AuditLog>> = dao.getAuditLogs()

    suspend fun updateUserProfile(userProfile: UserProfile) {
        dao.insertOrUpdateUserProfile(userProfile)
    }

    fun getMessagesForConversation(conversationId: String): Flow<List<Message>> {
        return dao.getMessagesForConversation(conversationId)
    }

    suspend fun sendMessage(message: Message) {
        dao.insertMessage(message)
        // Also update conversation last message
        val conv = dao.getConversationById(message.conversationUuid)
        if (conv != null) {
            val updated = conv.copy(
                lastMessage = if (message.payloadType == "text") message.content else "Sent ${message.payloadType}",
                lastMessageTime = message.sentAt
            )
            dao.updateConversation(updated)
        }
    }

    suspend fun deleteMessage(messageId: String) {
        dao.deleteMessage(messageId)
    }

    suspend fun updateMessage(message: Message) {
        dao.updateMessage(message)
    }

    suspend fun approveLoginRequest(requestUuid: String) {
        val reqs = dao.getLoginRequests() // update status
        val req = LoginRequest(
            requestUuid = requestUuid,
            requestingDevice = "Google Pixel 9 Pro",
            currentDevice = "Samsung S25 Ultra",
            location = "Islamabad, Pakistan",
            ipAddress = "202.141.229.8",
            status = "approved",
            timestamp = "Just now",
            expiresAt = System.currentTimeMillis()
        )
        dao.updateLoginRequest(req)

        // Log in audit
        dao.insertAuditLog(
            AuditLog(
                logUuid = "audit_${System.currentTimeMillis()}",
                action = "Login Approved",
                metadata = "Approved Google Pixel 9 Pro login request from Islamabad",
                ipAddress = "202.141.229.8",
                timestamp = "Just now"
            )
        )
    }

    suspend fun denyLoginRequest(requestUuid: String) {
        val req = LoginRequest(
            requestUuid = requestUuid,
            requestingDevice = "Google Pixel 9 Pro",
            currentDevice = "Samsung S25 Ultra",
            location = "Islamabad, Pakistan",
            ipAddress = "202.141.229.8",
            status = "denied",
            timestamp = "Just now",
            expiresAt = System.currentTimeMillis()
        )
        dao.updateLoginRequest(req)

        dao.insertAuditLog(
            AuditLog(
                logUuid = "audit_${System.currentTimeMillis()}",
                action = "Login Denied",
                metadata = "Denied unauthorized login attempt for Google Pixel 9 Pro",
                ipAddress = "202.141.229.8",
                timestamp = "Just now"
            )
        )
    }

    suspend fun addFriendBySohniId(sohniId: String, name: String): Boolean {
        val friend = Friend(
            friendshipUuid = "fr_${System.currentTimeMillis()}",
            sohniId = sohniId,
            displayName = if (name.isNotBlank()) name else "User $sohniId",
            avatarUrl = "",
            bio = "Connected via 14-digit Sohni ID",
            isOnline = true,
            status = "accepted"
        )
        dao.insertFriend(friend)

        // Create a conversation as well
        val conversation = Conversation(
            conversationUuid = "conv_${System.currentTimeMillis()}",
            title = friend.displayName,
            type = "private",
            peerSohniId = sohniId,
            lastMessage = "Connected as friend on Sohni",
            lastMessageTime = "Just now",
            unreadCount = 0,
            isOnline = true
        )
        dao.insertConversation(conversation)
        return true
    }

    suspend fun acceptFriendRequest(request: FriendRequest) {
        dao.updateFriendRequest(request.copy(status = "accepted"))
        addFriendBySohniId(request.senderSohniId, request.senderName)
    }

    suspend fun rejectFriendRequest(request: FriendRequest) {
        dao.updateFriendRequest(request.copy(status = "rejected"))
    }

    suspend fun createGroup(groupName: String) {
        val conversation = Conversation(
            conversationUuid = "conv_grp_${System.currentTimeMillis()}",
            title = groupName,
            type = "group",
            lastMessage = "Group created",
            lastMessageTime = "Just now",
            unreadCount = 0
        )
        dao.insertConversation(conversation)
    }

    suspend fun reservePremiumId(sohniId: String) {
        val list = listOf(
            PremiumId(sohniId, "Custom", "50,000 PKR", false, "45839274615829")
        )
        dao.insertPremiumIds(list)
    }

    suspend fun markAllNotificationsAsRead() {
        dao.markAllNotificationsAsRead()
    }
}
