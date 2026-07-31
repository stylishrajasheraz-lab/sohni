package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SohniDatabase
import com.example.data.model.*
import com.example.data.repository.SohniRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppThemeSetting { SYSTEM, LIGHT, DARK }

class SohniViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SohniDatabase.getDatabase(application)
    private val repository = SohniRepository(database.sohniDao())

    // Theme state
    private val _themeSetting = MutableStateFlow(AppThemeSetting.SYSTEM)
    val themeSetting: StateFlow<AppThemeSetting> = _themeSetting.asStateFlow()

    // Auth State
    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Database Flows
    val userProfile: StateFlow<UserProfile?> = repository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val conversations: StateFlow<List<Conversation>> = repository.conversations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val devices: StateFlow<List<Device>> = repository.devices.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val loginRequests: StateFlow<List<LoginRequest>> = repository.loginRequests.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val friends: StateFlow<List<Friend>> = repository.friends.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val friendRequests: StateFlow<List<FriendRequest>> = repository.friendRequests.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val premiumIds: StateFlow<List<PremiumId>> = repository.premiumIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val callLogs: StateFlow<List<CallLog>> = repository.callLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notifications: StateFlow<List<AppNotification>> = repository.notifications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val auditLogs: StateFlow<List<AuditLog>> = repository.auditLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current active chat
    private val _activeConversationId = MutableStateFlow<String?>("conv_1")
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    val currentMessages: StateFlow<List<Message>> = _activeConversationId.flatMapLatest { convId ->
        if (convId != null) repository.getMessagesForConversation(convId) else flowOf(emptyList())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current Active Call state
    private val _activeCall = MutableStateFlow<CallLog?>(null)
    val activeCall: StateFlow<CallLog?> = _activeCall.asStateFlow()

    private val _isCallActive = MutableStateFlow(false)
    val isCallActive: StateFlow<Boolean> = _isCallActive.asStateFlow()

    private val _isIncomingCall = MutableStateFlow(false)
    val isIncomingCall: StateFlow<Boolean> = _isIncomingCall.asStateFlow()

    // Privacy toggles
    private val _lastSeenEnabled = MutableStateFlow(true)
    val lastSeenEnabled: StateFlow<Boolean> = _lastSeenEnabled.asStateFlow()

    private val _readReceiptsEnabled = MutableStateFlow(true)
    val readReceiptsEnabled: StateFlow<Boolean> = _readReceiptsEnabled.asStateFlow()

    private val _singleDeviceEnforced = MutableStateFlow(true)
    val singleDeviceEnforced: StateFlow<Boolean> = _singleDeviceEnforced.asStateFlow()

    fun setThemeSetting(setting: AppThemeSetting) {
        _themeSetting.value = setting
    }

    fun setActiveConversation(conversationId: String) {
        _activeConversationId.value = conversationId
    }

    fun sendMessage(text: String, payloadType: String = "text", mediaUrl: String = "", mediaDuration: String = "", replyToUuid: String? = null, replyToText: String? = null) {
        val convId = _activeConversationId.value ?: return
        if (text.isBlank() && mediaUrl.isBlank() && payloadType == "text") return

        val message = Message(
            messageUuid = "msg_${System.currentTimeMillis()}",
            conversationUuid = convId,
            senderUuid = "user_main_001",
            senderName = userProfile.value?.displayName ?: "Muhammad Ali",
            payloadType = payloadType,
            content = text,
            mediaUrl = mediaUrl,
            mediaDuration = mediaDuration,
            replyToMessageUuid = replyToUuid,
            replyToContent = replyToText,
            status = "sent",
            sentAt = "Just now",
            timestampMs = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.sendMessage(message)
        }
    }

    fun addReaction(messageUuid: String, reaction: String) {
        val msg = currentMessages.value.find { it.messageUuid == messageUuid } ?: return
        viewModelScope.launch {
            repository.updateMessage(msg.copy(reaction = if (msg.reaction == reaction) "" else reaction))
        }
    }

    fun deleteMessage(messageUuid: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageUuid)
        }
    }

    fun approveLogin(requestUuid: String) {
        viewModelScope.launch {
            repository.approveLoginRequest(requestUuid)
        }
    }

    fun denyLogin(requestUuid: String) {
        viewModelScope.launch {
            repository.denyLoginRequest(requestUuid)
        }
    }

    fun addFriend(sohniId: String, name: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.addFriendBySohniId(sohniId, name)
            onResult(success)
        }
    }

    fun acceptFriendRequest(request: FriendRequest) {
        viewModelScope.launch {
            repository.acceptFriendRequest(request)
        }
    }

    fun rejectFriendRequest(request: FriendRequest) {
        viewModelScope.launch {
            repository.rejectFriendRequest(request)
        }
    }

    fun createGroup(groupName: String) {
        viewModelScope.launch {
            repository.createGroup(groupName)
        }
    }

    fun buyPremiumId(sohniId: String) {
        viewModelScope.launch {
            repository.reservePremiumId(sohniId)
        }
    }

    fun startCall(contactName: String, contactSohniId: String, callType: String) {
        val call = CallLog(
            callUuid = "call_${System.currentTimeMillis()}",
            contactName = contactName,
            contactAvatar = "",
            contactSohniId = contactSohniId,
            callType = callType,
            direction = "outgoing",
            durationText = "Connected 00:01",
            timestamp = "Just now"
        )
        _activeCall.value = call
        _isCallActive.value = true
        _isIncomingCall.value = false

        viewModelScope.launch {
            repository.dao.insertCallLog(call)
        }
    }

    fun simulateIncomingCall(contactName: String, contactSohniId: String, callType: String) {
        val call = CallLog(
            callUuid = "call_${System.currentTimeMillis()}",
            contactName = contactName,
            contactAvatar = "",
            contactSohniId = contactSohniId,
            callType = callType,
            direction = "incoming",
            durationText = "Ringing...",
            timestamp = "Just now"
        )
        _activeCall.value = call
        _isIncomingCall.value = true
        _isCallActive.value = false
    }

    fun acceptIncomingCall() {
        _isIncomingCall.value = false
        _isCallActive.value = true
    }

    fun endCall() {
        _isCallActive.value = false
        _isIncomingCall.value = false
        _activeCall.value = null
    }

    fun updateProfile(name: String, bio: String) {
        val current = userProfile.value ?: return
        viewModelScope.launch {
            repository.updateUserProfile(current.copy(displayName = name, bio = bio))
        }
    }

    fun toggleLastSeen(enabled: Boolean) {
        _lastSeenEnabled.value = enabled
    }

    fun toggleReadReceipts(enabled: Boolean) {
        _readReceiptsEnabled.value = enabled
    }

    fun toggleSingleDeviceEnforcement(enabled: Boolean) {
        _singleDeviceEnforced.value = enabled
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun login() {
        _isLoggedIn.value = true
    }

    fun logout() {
        _isLoggedIn.value = false
    }
}
