package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BlazeCatalog
import com.example.data.BlazeRepository
import com.example.data.BlazeUser
import com.example.data.CallRoom
import com.example.data.ChannelMessage
import com.example.data.Community
import com.example.data.DmMessage
import com.example.data.DmThread
import com.example.data.Friendship
import com.example.data.GameItem
import com.example.data.ModerationReport
import com.example.data.PlatformNotification
import com.example.data.PlayerGameProfile
import com.example.data.PublicPlayer
import com.example.data.SocialRepository
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.UserRole
import com.example.data.AppSettings
import com.example.data.friendlyMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class BlazePlayerViewModel(
    private val blazeRepo: BlazeRepository,
    private val socialRepo: SocialRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _userRole = MutableStateFlow(UserRole.PLAYER)
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _activeChannelId = MutableStateFlow("global")
    val activeChannelId: StateFlow<String> = _activeChannelId.asStateFlow()

    private val _activeChannelType = MutableStateFlow("GLOBAL")
    val activeChannelType: StateFlow<String> = _activeChannelType.asStateFlow()

    private val _activeDmThread = MutableStateFlow<DmThread?>(null)
    val activeDmThread: StateFlow<DmThread?> = _activeDmThread.asStateFlow()

    private val _activeCallRoomId = MutableStateFlow<String?>(null)
    val activeCallRoomId: StateFlow<String?> = _activeCallRoomId.asStateFlow()

    private val _bootstrapping = MutableStateFlow(true)
    val bootstrapping: StateFlow<Boolean> = _bootstrapping.asStateFlow()

    val currentUser: StateFlow<BlazeUser?> = blazeRepo.observeCurrentUser(currentUserId)
        .safeCatch(null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val games: StateFlow<List<GameItem>> = blazeRepo.observeEnabledGames()
        .safeCatch(BlazeCatalog.defaultGames)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BlazeCatalog.defaultGames)

    val appSettings: StateFlow<AppSettings> = blazeRepo.observeAppSettings()
        .safeCatch(AppSettings())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val publicPlayers: StateFlow<List<PublicPlayer>> = blazeRepo.observePublicPlayers()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val publicGameProfiles: StateFlow<List<PlayerGameProfile>> = blazeRepo.observePublicGameProfiles()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myGameProfiles: StateFlow<List<PlayerGameProfile>> = blazeRepo.observeMyGameProfiles(currentUserId)
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val communities: StateFlow<List<Community>> = socialRepo.observeCommunities()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val channelMessages: StateFlow<List<ChannelMessage>> = _activeChannelId
        .flatMapLatest { channelId ->
            socialRepo.observeChannelMessages(channelId).safeCatch(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val friendships: StateFlow<List<Friendship>> = socialRepo.observeFriendships(currentUserId)
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dmThreads: StateFlow<List<DmThread>> = socialRepo.observeDmThreads(currentUserId)
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dmMessages: StateFlow<List<DmMessage>> = _activeDmThread
        .flatMapLatest { thread ->
            if (thread == null) flowOf(emptyList())
            else socialRepo.observeDmMessages(thread.id, currentUserId).safeCatch(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val callRooms: StateFlow<List<CallRoom>> = socialRepo.observeCallRooms()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myOrders: StateFlow<List<TopUpOrder>> = blazeRepo.observeMyOrders(currentUserId)
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<PlatformNotification>> = blazeRepo.observeNotifications(currentUserId)
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myReports: StateFlow<List<ModerationReport>> = blazeRepo.observeMyReports(currentUserId)
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            blazeRepo.ensureUserBootstrap()
                .onSuccess { role ->
                    _userRole.value = role
                    blazeRepo.logActivityEvent(true, "APP_OPEN", "app", "BLAZE GAMING")
                }
                .onFailure { err ->
                    _bannerMessage.value = err.friendlyMessage("Could not initialize profile.")
                }
            _bootstrapping.value = false
        }
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun selectChannel(channelId: String, channelType: String, label: String = channelId) {
        _activeChannelId.value = channelId
        _activeChannelType.value = channelType
        logEvent("GAME_SELECTED", channelId, label)
    }

    fun openDmThread(thread: DmThread?) {
        _activeDmThread.value = thread
    }

    fun openCallRoom(callId: String?) {
        _activeCallRoomId.value = callId
    }

    fun logEvent(eventType: String, targetId: String, targetLabel: String) {
        val enabled = currentUser.value?.activitySharingEnabled ?: true
        viewModelScope.launch {
            blazeRepo.logActivityEvent(enabled, eventType, targetId, targetLabel)
        }
    }

    fun toggleFavoriteGame(gameId: String) {
        val favs = currentUser.value?.favoriteGames ?: emptyList()
        viewModelScope.launch {
            blazeRepo.toggleFavoriteGame(gameId, favs)
                .onSuccess { _bannerMessage.value = "Updated favorite games." }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun updateProfile(username: String, bio: String, favoriteGames: List<String>, sharing: Boolean) {
        viewModelScope.launch {
            blazeRepo.updateProfile(username, bio, favoriteGames, sharing)
                .onSuccess { _bannerMessage.value = "Profile saved." }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun saveGameProfile(
        game: GameItem,
        gameUid: String,
        nickname: String,
        rank: String,
        level: Long,
        kdRatio: Double,
        winRate: Double,
        matches: Long,
        kills: Long,
        headshotRate: Double,
    ) {
        val owner = currentUser.value?.username ?: "Player"
        val isDemo = game.statsProviderStatus == "DEMO_PREVIEW"
        viewModelScope.launch {
            blazeRepo.saveGameProfile(owner, game, gameUid, nickname, rank, level, kdRatio, winRate, matches, kills, headshotRate, isDemo)
                .onSuccess { _bannerMessage.value = "${game.title} profile saved." }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun sendChannelMessage(body: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            socialRepo.sendChannelMessage(
                channelId = _activeChannelId.value,
                channelType = _activeChannelType.value,
                senderName = user.username,
                senderBlazeId = user.blazeId,
                body = body,
            ).onSuccess {
                logEvent("CHAT_SENT", _activeChannelId.value, _activeChannelType.value)
            }.onFailure {
                _bannerMessage.value = it.friendlyMessage()
            }
        }
    }

    fun toggleReaction(msg: ChannelMessage, reaction: String) {
        viewModelScope.launch {
            socialRepo.toggleReaction(msg, reaction)
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun createCommunity(name: String, game: GameItem, description: String) {
        val creator = currentUser.value?.username ?: "Player"
        viewModelScope.launch {
            socialRepo.createCommunity(name, game, description, creator)
                .onSuccess {
                    _bannerMessage.value = "Community '$name' created."
                    logEvent("COMMUNITY_JOINED", game.id, name)
                }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun toggleJoinCommunity(community: Community) {
        viewModelScope.launch {
            socialRepo.toggleJoinCommunity(community)
                .onSuccess { logEvent("COMMUNITY_JOINED", community.id, community.name) }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun sendFriendRequest(target: PublicPlayer) {
        val name = currentUser.value?.username ?: "Player"
        viewModelScope.launch {
            socialRepo.sendFriendRequest(name, target)
                .onSuccess { _bannerMessage.value = "Friend request sent to ${target.username}." }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun respondFriendship(friendshipId: String, status: String) {
        viewModelScope.launch {
            socialRepo.updateFriendshipStatus(friendshipId, status)
                .onSuccess { _bannerMessage.value = if (status == "ACCEPTED") "Friend added!" else "Updated status." }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun startDirectMessage(target: PublicPlayer, onReady: (DmThread) -> Unit = {}) {
        val myName = currentUser.value?.username ?: "Player"
        viewModelScope.launch {
            socialRepo.startOrGetDmThread(target, myName)
                .onSuccess { id ->
                    val existing = dmThreads.value.firstOrNull { it.id == id }
                        ?: DmThread(
                            id = id,
                            memberUids = listOf(currentUserId, target.userId).sorted(),
                            title = "$myName & ${target.username}",
                            lastMessage = "Direct chat opened",
                        )
                    _activeDmThread.value = existing
                    onReady(existing)
                }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun sendDm(body: String) {
        val thread = _activeDmThread.value ?: return
        val name = currentUser.value?.username ?: "Player"
        viewModelScope.launch {
            socialRepo.sendDmMessage(thread, name, body)
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun createCallRoom(title: String, callType: String, gameId: String) {
        val host = currentUser.value?.username ?: "Host"
        viewModelScope.launch {
            socialRepo.createCallRoom(host, title, callType, gameId)
                .onSuccess { id ->
                    _activeCallRoomId.value = id
                    logEvent("CALL_JOINED", id, title)
                }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun joinCallRoom(call: CallRoom) {
        viewModelScope.launch {
            socialRepo.updateCallParticipant(call, join = true)
                .onSuccess {
                    _activeCallRoomId.value = call.id
                    logEvent("CALL_JOINED", call.id, call.roomTitle)
                }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun toggleCallMute(call: CallRoom) {
        viewModelScope.launch {
            socialRepo.updateCallParticipant(call, toggleMute = true)
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun toggleCallCamera(call: CallRoom) {
        viewModelScope.launch {
            socialRepo.updateCallParticipant(call, toggleCamera = true)
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun leaveCallRoom(call: CallRoom, endRoom: Boolean = false) {
        viewModelScope.launch {
            socialRepo.updateCallParticipant(call, join = false, endCall = endRoom)
                .onSuccess { _activeCallRoomId.value = null }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun placeTopUpOrder(game: GameItem, playerGameUid: String, pkg: TopUpPackage, method: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            blazeRepo.placeTopUpOrder(game, playerGameUid, pkg, method)
                .onSuccess {
                    _bannerMessage.value = "Order recorded (Pending Payment Gateway)."
                    onDone()
                }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            blazeRepo.cancelPendingOrder(orderId)
                .onSuccess { _bannerMessage.value = "Order cancelled." }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    fun submitReport(targetType: String, targetId: String, reason: String, details: String) {
        val name = currentUser.value?.username ?: "Player"
        viewModelScope.launch {
            blazeRepo.submitReport(name, targetType, targetId, reason, details)
                .onSuccess { _bannerMessage.value = "Report submitted to moderation team." }
                .onFailure { _bannerMessage.value = it.friendlyMessage() }
        }
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.safeCatch(defaultVal: T) = this.catch { error ->
        val firestoreErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreErr == null && error is CancellationException) throw error
        emit(defaultVal)
    }
}
