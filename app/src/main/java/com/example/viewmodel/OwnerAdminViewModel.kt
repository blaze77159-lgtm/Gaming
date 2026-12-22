package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityEvent
import com.example.data.AdminRepository
import com.example.data.BlazeUser
import com.example.data.GameItem
import com.example.data.ModerationReport
import com.example.data.TopUpOrder
import com.example.data.friendlyMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OwnerAdminViewModel(
    private val adminRepo: AdminRepository,
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val allUsers: StateFlow<List<BlazeUser>> = adminRepo.observeAllUsers()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allGames: StateFlow<List<GameItem>> = adminRepo.observeAllGames()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allOrders: StateFlow<List<TopUpOrder>> = adminRepo.observeAllOrders()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allReports: StateFlow<List<ModerationReport>> = adminRepo.observeAllReports()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activityEvents: StateFlow<List<ActivityEvent>> = adminRepo.observeActivityEvents()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun seedDefaultGames() {
        viewModelScope.launch {
            adminRepo.seedDefaultGames()
                .onSuccess { _statusBanner.value = "Seeded 12 official games to Firestore." }
                .onFailure { _statusBanner.value = it.friendlyMessage() }
        }
    }

    fun saveGame(
        id: String?,
        title: String,
        category: String,
        tagline: String,
        coverKey: String,
        currencyName: String,
        enabled: Boolean,
        featured: Boolean,
        providerStatus: String,
    ) {
        viewModelScope.launch {
            adminRepo.upsertGame(id, title, category, tagline, coverKey, currencyName, enabled, featured, providerStatus)
                .onSuccess { _statusBanner.value = "Game '$title' saved." }
                .onFailure { _statusBanner.value = it.friendlyMessage() }
        }
    }

    fun setUserStatus(targetUid: String, status: String) {
        viewModelScope.launch {
            adminRepo.setUserStatus(targetUid, status)
                .onSuccess { _statusBanner.value = "Account status updated to $status." }
                .onFailure { _statusBanner.value = it.friendlyMessage() }
        }
    }

    fun resolveReport(reportId: String, status: String, note: String) {
        viewModelScope.launch {
            adminRepo.updateReport(reportId, status, note)
                .onSuccess { _statusBanner.value = "Report marked $status." }
                .onFailure { _statusBanner.value = it.friendlyMessage() }
        }
    }

    fun reconcileOrder(order: TopUpOrder, status: String, providerTxId: String) {
        viewModelScope.launch {
            adminRepo.updateOrderStatus(order, status, providerTxId)
                .onSuccess { _statusBanner.value = "Order updated to $status." }
                .onFailure { _statusBanner.value = it.friendlyMessage() }
        }
    }

    fun sendAnnouncement(title: String, body: String, kind: String) {
        viewModelScope.launch {
            adminRepo.sendBroadcastNotification(title, body, kind)
                .onSuccess { _statusBanner.value = "Broadcast sent to all players." }
                .onFailure { _statusBanner.value = it.friendlyMessage() }
        }
    }

    fun saveSettings(
        heroTitle: String,
        heroSubtitle: String,
        announcement: String,
        maintenanceMode: Boolean,
        topUpEnabled: Boolean,
        featuredGameIds: List<String>,
    ) {
        viewModelScope.launch {
            adminRepo.saveAppSettings(heroTitle, heroSubtitle, announcement, maintenanceMode, topUpEnabled, featuredGameIds)
                .onSuccess { _statusBanner.value = "Platform settings updated." }
                .onFailure { _statusBanner.value = it.friendlyMessage() }
        }
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.safeCatch(defaultVal: T) = this.catch { error ->
        val firestoreErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreErr == null && error is CancellationException) throw error
        _statusBanner.value = (firestoreErr ?: error).friendlyMessage("Admin data error")
        emit(defaultVal)
    }
}
