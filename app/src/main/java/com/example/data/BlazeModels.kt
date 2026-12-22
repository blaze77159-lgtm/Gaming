package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val OWNER_ADMIN_EMAIL = "blaze77159@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class UserRole(val value: String) {
    PLAYER("PLAYER"),
    OWNER_ADMIN("OWNER_ADMIN");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.value == raw } ?: PLAYER
    }
}

@Keep
@IgnoreExtraProperties
data class BlazeUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val blazeId: String = "",
    val username: String = "",
    val bio: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val status: String = "ACTIVE",
    val favoriteGames: List<String> = emptyList(),
    val activitySharingEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PublicPlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val blazeId: String = "",
    val username: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val status: String = "ACTIVE",
    val favoriteGames: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    val presence: String = "ONLINE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoleRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "PLAYER",
    val assignedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GameItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "ACTION",
    val tagline: String = "",
    val coverKey: String = "ARENA",
    val enabled: Boolean = true,
    val featured: Boolean = false,
    val statsProviderStatus: String = "UNAVAILABLE",
    val currencyName: String = "Credits",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlayerGameProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ownerName: String = "",
    val gameId: String = "",
    val gameTitle: String = "",
    val gameUid: String = "",
    val nickname: String = "",
    val rank: String = "Unranked",
    val level: Long = 1L,
    val kdRatio: Double = 0.0,
    val winRate: Double = 0.0,
    val matches: Long = 0L,
    val kills: Long = 0L,
    val headshotRate: Double = 0.0,
    val dataSource: String = "SELF_REPORTED",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Friendship(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val requesterId: String = "",
    val requesterName: String = "",
    val recipientId: String = "",
    val recipientName: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Community(
    @DocumentId val id: String = "",
    val name: String = "",
    val gameId: String = "",
    val gameTitle: String = "",
    val description: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val visibility: String = "PUBLIC",
    val memberCount: Long = 1L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChannelMessage(
    @DocumentId val id: String = "",
    val channelId: String = "global",
    val channelType: String = "GLOBAL",
    val senderId: String = "",
    val senderName: String = "",
    val senderBlazeId: String = "",
    val body: String = "",
    val attachmentUrl: String = "",
    val visibility: String = "PUBLIC",
    val fireUids: List<String> = emptyList(),
    val ggUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DmThread(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DmMessage(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CallRoom(
    @DocumentId val id: String = "",
    val hostUserId: String = "",
    val hostName: String = "",
    val roomTitle: String = "",
    val callType: String = "VOICE_GROUP",
    val gameId: String = "general",
    val visibility: String = "PUBLIC",
    val status: String = "ACTIVE",
    val participantUids: List<String> = emptyList(),
    val mutedUids: List<String> = emptyList(),
    val cameraOffUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ActivityEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventType: String = "APP_OPEN",
    val targetId: String = "app",
    val targetLabel: String = "BLAZE GAMING",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TopUpOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameId: String = "",
    val gameTitle: String = "",
    val playerGameUid: String = "",
    val packageId: String = "",
    val packageLabel: String = "",
    val amountUnits: Long = 0L,
    val priceInr: Double = 0.0,
    val paymentMethod: String = "PROVIDER_PENDING",
    val status: String = "PENDING_PAYMENT",
    val providerTxId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
    @DocumentId val id: String = "",
    val orderId: String = "",
    val userId: String = "",
    val provider: String = "",
    val providerTxId: String = "",
    val grossInr: Double = 0.0,
    val commissionInr: Double = 0.0,
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetType: String = "SUPPORT",
    val targetId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlatformNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val kind: String = "ANNOUNCEMENT",
    val audience: String = "ALL",
    val targetUserId: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val heroTitle: String = "Play Together. Connect Everywhere.",
    val heroSubtitle: String = "Find squads, join voice rooms, track profiles, and top up safely.",
    val announcement: String = "Welcome to BLAZE GAMING — Made by Blaze.",
    val maintenanceMode: Boolean = false,
    val topUpEnabled: Boolean = true,
    val featuredGameIds: List<String> = listOf("free_fire", "bgmi", "valorant", "cod_mobile"),
    val updatedBy: String = "system",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
