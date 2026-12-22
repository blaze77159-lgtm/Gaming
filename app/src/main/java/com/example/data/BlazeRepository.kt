package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class BlazeRepository(private val db: FirebaseFirestore) {
    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun generateBlazeId(uid: String): String {
        val hash = abs(uid.hashCode() % 90000) + 10000
        return "BLZ-$hash"
    }

    /**
     * Ensures user profile, PII-free public player directory doc, and authoritative role record exist.
     * OWNER_ADMIN is assigned ONLY when Firebase Auth verifies blaze77159@gmail.com (email_verified == true).
     * Firestore rules enforce this server-side and reject any client self-escalation.
     */
    suspend fun ensureUserBootstrap(): Result<UserRole> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val userRef = db.collection("users").document(uid)
        val publicRef = db.collection("public_players").document(uid)
        val roleRef = db.collection("roles").document(uid)

        return try {
            val existingRoleSnap = roleRef.get().await()
            val resolvedRole = if (existingRoleSnap.exists()) {
                UserRole.fromRaw(existingRoleSnap.getString("role"))
            } else {
                val isVerifiedOwner = user.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
                val roleValue = if (isVerifiedOwner) UserRole.OWNER_ADMIN else UserRole.PLAYER
                val assignedBy = if (isVerifiedOwner) "verified_owner_bootstrap" else "self_register"
                roleRef.set(
                    mapOf(
                        "userId" to uid,
                        "role" to roleValue.value,
                        "assignedBy" to assignedBy,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                roleValue
            }

            val existingUserSnap = userRef.get().await()
            val displayName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: "BlazePlayer").take(30).let { if (it.length < 2) "Player" else it }
            val blazeId = generateBlazeId(uid)
            val safeAvatar = user.photoUrl?.toString()?.takeIf { it.startsWith("https://") }?.take(500)

            if (!existingUserSnap.exists()) {
                val privatePayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "blazeId" to blazeId,
                    "username" to displayName,
                    "bio" to "Ready to squad up on BLAZE GAMING.",
                    "status" to "ACTIVE",
                    "favoriteGames" to listOf("free_fire", "bgmi", "valorant"),
                    "activitySharingEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                user.email?.take(160)?.let { privatePayload["email"] = it }
                safeAvatar?.let { privatePayload["avatarUrl"] = it }
                userRef.set(privatePayload).await()
            }

            val publicSnap = publicRef.get().await()
            if (!publicSnap.exists()) {
                val publicPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "blazeId" to (existingUserSnap.getString("blazeId") ?: blazeId),
                    "username" to (existingUserSnap.getString("username") ?: displayName),
                    "bio" to (existingUserSnap.getString("bio") ?: "Ready to squad up on BLAZE GAMING."),
                    "status" to (existingUserSnap.getString("status") ?: "ACTIVE"),
                    "favoriteGames" to listOf("free_fire", "bgmi", "valorant"),
                    "visibility" to "PUBLIC",
                    "presence" to "ONLINE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                safeAvatar?.let { publicPayload["avatarUrl"] = it }
                publicRef.set(publicPayload).await()
            }

            Result.success(resolvedRole)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "bootstrap/$uid")
            Result.failure(e)
        }
    }

    fun observeCurrentUser(userId: String): Flow<BlazeUser?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { it.toObject(BlazeUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                logAndRethrowStreamError(error, OperationType.GET, "users/$userId", userId)
            }

    fun observePublicPlayers(): Flow<List<PublicPlayer>> =
        db.collection("public_players")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(PublicPlayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.username.lowercase() }
            }
            .catch { error ->
                logAndRethrowStreamError(error, OperationType.LIST, "public_players", auth.currentUser?.uid)
            }

    fun observeEnabledGames(): Flow<List<GameItem>> =
        db.collection("games")
            .whereEqualTo("enabled", true)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(GameItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) BlazeCatalog.defaultGames else list.sortedByDescending { it.featured }
            }
            .catch { error ->
                val firestoreErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && error is CancellationException) throw error
                handleFirestoreError(firestoreErr ?: error, OperationType.LIST, "games")
                emit(BlazeCatalog.defaultGames)
            }

    fun observeAppSettings(): Flow<AppSettings> =
        db.collection("app_settings").document("platform")
            .snapshots()
            .map { snap ->
                snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AppSettings()
            }
            .catch { error ->
                val firestoreErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && error is CancellationException) throw error
                emit(AppSettings())
            }

    fun observePublicGameProfiles(): Flow<List<PlayerGameProfile>> =
        db.collection("player_profiles")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(PlayerGameProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.kdRatio }
            }
            .catch { error ->
                logAndRethrowStreamError(error, OperationType.LIST, "player_profiles", auth.currentUser?.uid)
            }

    fun observeMyGameProfiles(userId: String): Flow<List<PlayerGameProfile>> =
        db.collection("player_profiles")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(PlayerGameProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logAndRethrowStreamError(error, OperationType.LIST, "player_profiles?user=$userId", userId)
            }

    fun observeMyOrders(userId: String): Flow<List<TopUpOrder>> =
        db.collection("topup_orders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(TopUpOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logAndRethrowStreamError(error, OperationType.LIST, "topup_orders", userId)
            }

    fun observeNotifications(userId: String): Flow<List<PlatformNotification>> =
        db.collection("notifications")
            .whereEqualTo("audience", "ALL")
            .snapshots()
            .map { snap ->
                snap.toObjects(PlatformNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logAndRethrowStreamError(error, OperationType.LIST, "notifications", userId)
            }

    fun observeMyReports(userId: String): Flow<List<ModerationReport>> =
        db.collection("reports")
            .whereEqualTo("reporterId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logAndRethrowStreamError(error, OperationType.LIST, "reports", userId)
            }

    suspend fun updateProfile(
        username: String,
        bio: String,
        favoriteGames: List<String>,
        activitySharingEnabled: Boolean,
    ): Result<Unit> {
        val cleanName = username.trim()
        val cleanBio = bio.trim()
        if (cleanName.length !in 2..32) return Result.failure(IllegalArgumentException("Username must be 2–32 characters."))
        if (cleanBio.length > 220) return Result.failure(IllegalArgumentException("Bio must be under 220 characters."))
        val safeGames = favoriteGames.distinct().take(15)

        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "username" to cleanName,
                    "bio" to cleanBio,
                    "favoriteGames" to safeGames,
                    "activitySharingEnabled" to activitySharingEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("public_players").document(uid).update(
                mapOf(
                    "username" to cleanName,
                    "bio" to cleanBio,
                    "favoriteGames" to safeGames,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/profile")
            Result.failure(e)
        }
    }

    suspend fun toggleFavoriteGame(gameId: String, currentFavorites: List<String>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val updated = if (currentFavorites.contains(gameId)) {
                currentFavorites - gameId
            } else {
                (currentFavorites + gameId).distinct().take(15)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "favoriteGames" to updated,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("public_players").document(uid).update(
                mapOf(
                    "favoriteGames" to updated,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/favoriteGames")
            Result.failure(e)
        }
    }

    suspend fun saveGameProfile(
        ownerName: String,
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
        isDemoPreview: Boolean,
    ): Result<Unit> {
        val uidClean = gameUid.trim()
        val nickClean = nickname.trim()
        if (uidClean.length !in 3..40) return Result.failure(IllegalArgumentException("Game UID must be 3–40 characters."))
        if (nickClean.length !in 2..40) return Result.failure(IllegalArgumentException("Nickname must be 2–40 characters."))

        return try {
            val uid = requireUserId()
            val docId = "${uid}_${game.id}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val docRef = db.collection("player_profiles").document(docId)
            val exists = docRef.get().await().exists()
            val dataSource = if (isDemoPreview) "DEMO_PREVIEW" else "SELF_REPORTED"

            if (exists) {
                docRef.update(
                    mapOf(
                        "ownerName" to ownerName.take(40).ifBlank { "Player" },
                        "gameUid" to uidClean,
                        "nickname" to nickClean,
                        "rank" to rank.trim().take(40).ifBlank { "Unranked" },
                        "level" to level.coerceIn(0L, 5000L),
                        "kdRatio" to kdRatio.coerceIn(0.0, 100.0),
                        "winRate" to winRate.coerceIn(0.0, 100.0),
                        "matches" to matches.coerceIn(0L, 1_000_000L),
                        "kills" to kills.coerceIn(0L, 5_000_000L),
                        "headshotRate" to headshotRate.coerceIn(0.0, 100.0),
                        "dataSource" to dataSource,
                        "visibility" to "PUBLIC",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "ownerName" to ownerName.take(40).ifBlank { "Player" },
                        "gameId" to game.id,
                        "gameTitle" to game.title.take(60),
                        "gameUid" to uidClean,
                        "nickname" to nickClean,
                        "rank" to rank.trim().take(40).ifBlank { "Unranked" },
                        "level" to level.coerceIn(0L, 5000L),
                        "kdRatio" to kdRatio.coerceIn(0.0, 100.0),
                        "winRate" to winRate.coerceIn(0.0, 100.0),
                        "matches" to matches.coerceIn(0L, 1_000_000L),
                        "kills" to kills.coerceIn(0L, 5_000_000L),
                        "headshotRate" to headshotRate.coerceIn(0.0, 100.0),
                        "dataSource" to dataSource,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "player_profiles")
            Result.failure(e)
        }
    }

    suspend fun placeTopUpOrder(
        game: GameItem,
        playerGameUid: String,
        pkg: TopUpPackage,
        paymentMethod: String,
    ): Result<String> {
        val cleanUid = playerGameUid.trim()
        if (cleanUid.length !in 3..40) {
            return Result.failure(IllegalArgumentException("Enter a valid Player UID (3–40 characters)."))
        }
        if (cleanUid.contains("pass", ignoreCase = true) || cleanUid.contains("@")) {
            return Result.failure(IllegalArgumentException("Never enter email or passwords. Enter only your public Player UID."))
        }
        return try {
            val uid = requireUserId()
            val ref = db.collection("topup_orders").document()
            ref.set(
                mapOf(
                    "userId" to uid,
                    "gameId" to game.id,
                    "gameTitle" to game.title.take(60),
                    "playerGameUid" to cleanUid,
                    "packageId" to pkg.id,
                    "packageLabel" to pkg.label.take(80),
                    "amountUnits" to pkg.units,
                    "priceInr" to pkg.priceInr,
                    "paymentMethod" to paymentMethod.take(24),
                    "status" to "PENDING_PAYMENT",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "topup_orders")
            Result.failure(e)
        }
    }

    suspend fun cancelPendingOrder(orderId: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("topup_orders").document(orderId).update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "topup_orders/$orderId")
            Result.failure(e)
        }

    suspend fun submitReport(
        reporterName: String,
        targetType: String,
        targetId: String,
        reason: String,
        details: String,
    ): Result<Unit> {
        if (reason.trim().length < 3 || details.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Please provide a brief reason and details."))
        }
        return try {
            val uid = requireUserId()
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "reporterName" to reporterName.take(40).ifBlank { "Player" },
                    "targetType" to targetType,
                    "targetId" to targetId.trim().take(128).ifBlank { "general" },
                    "reason" to reason.trim().take(80),
                    "details" to details.trim().take(500),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }
    }

    suspend fun logActivityEvent(
        activitySharingEnabled: Boolean,
        eventType: String,
        targetId: String,
        targetLabel: String,
    ): Result<Unit> {
        if (!activitySharingEnabled) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            db.collection("activity_events").document().set(
                mapOf(
                    "userId" to uid,
                    "eventType" to eventType,
                    "targetId" to targetId.take(128).ifBlank { "app" },
                    "targetLabel" to targetLabel.take(80).ifBlank { "BLAZE GAMING" },
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "activity_events")
            Result.failure(e)
        }
    }

    internal fun logAndRethrowStreamError(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String?,
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        if (expectedUid == null || auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(firestoreError ?: error, op, path)
        }
        throw error
    }
}
