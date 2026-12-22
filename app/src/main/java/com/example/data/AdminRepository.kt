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

/**
 * Admin-only repository. Instantiated and subscribed EXCLUSIVELY when the user's
 * server-verified role is OWNER_ADMIN. Every operation is independently enforced
 * in firestore.rules by isOwnerAdmin() checking email_verified == true / /roles/{uid}.
 */
class AdminRepository(private val db: FirebaseFirestore) {
    private val auth = Firebase.auth

    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Admin session required.")

    fun observeAllUsers(): Flow<List<BlazeUser>> =
        db.collection("users").snapshots()
            .map { snap ->
                snap.toObjects(BlazeUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err -> handleAdminErr(err, OperationType.LIST, "users") }

    fun observeAllGames(): Flow<List<GameItem>> =
        db.collection("games").snapshots()
            .map { snap ->
                snap.toObjects(GameItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.title.lowercase() }
            }
            .catch { err -> handleAdminErr(err, OperationType.LIST, "games") }

    fun observeAllOrders(): Flow<List<TopUpOrder>> =
        db.collection("topup_orders").snapshots()
            .map { snap ->
                snap.toObjects(TopUpOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err -> handleAdminErr(err, OperationType.LIST, "topup_orders") }

    fun observeAllReports(): Flow<List<ModerationReport>> =
        db.collection("reports").snapshots()
            .map { snap ->
                snap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err -> handleAdminErr(err, OperationType.LIST, "reports") }

    fun observeActivityEvents(): Flow<List<ActivityEvent>> =
        db.collection("activity_events").snapshots()
            .map { snap ->
                snap.toObjects(ActivityEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err -> handleAdminErr(err, OperationType.LIST, "activity_events") }

    suspend fun seedDefaultGames(): Result<Unit> =
        try {
            requireUid()
            val batch = db.batch()
            BlazeCatalog.defaultGames.forEach { game ->
                val ref = db.collection("games").document(game.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to game.title,
                        "category" to game.category,
                        "tagline" to game.tagline,
                        "coverKey" to game.coverKey,
                        "enabled" to game.enabled,
                        "featured" to game.featured,
                        "statsProviderStatus" to game.statsProviderStatus,
                        "currencyName" to game.currencyName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "games/seed")
            Result.failure(e)
        }

    suspend fun upsertGame(
        id: String?,
        title: String,
        category: String,
        tagline: String,
        coverKey: String,
        currencyName: String,
        enabled: Boolean,
        featured: Boolean,
        providerStatus: String,
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.length !in 2..60) return Result.failure(IllegalArgumentException("Game title must be 2–60 chars."))
        return try {
            requireUid()
            val safeId = (id?.takeIf { it.isNotBlank() } ?: cleanTitle.lowercase().replace(Regex("[^a-z0-9]+"), "_")).take(60)
            val ref = db.collection("games").document(safeId)
            if (ref.get().await().exists()) {
                ref.update(
                    mapOf(
                        "title" to cleanTitle,
                        "category" to category,
                        "tagline" to tagline.trim().take(160).ifBlank { cleanTitle },
                        "coverKey" to coverKey,
                        "currencyName" to currencyName.trim().take(40).ifBlank { "Credits" },
                        "enabled" to enabled,
                        "featured" to featured,
                        "statsProviderStatus" to providerStatus,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "title" to cleanTitle,
                        "category" to category,
                        "tagline" to tagline.trim().take(160).ifBlank { cleanTitle },
                        "coverKey" to coverKey,
                        "currencyName" to currencyName.trim().take(40).ifBlank { "Credits" },
                        "enabled" to enabled,
                        "featured" to featured,
                        "statsProviderStatus" to providerStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "games")
            Result.failure(e)
        }
    }

    suspend fun setUserStatus(targetUid: String, status: String): Result<Unit> =
        try {
            requireUid()
            db.collection("users").document(targetUid).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            db.collection("public_players").document(targetUid).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
            Result.failure(e)
        }

    suspend fun updateReport(reportId: String, status: String, adminNote: String): Result<Unit> =
        try {
            requireUid()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to status,
                    "adminNote" to adminNote.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
            Result.failure(e)
        }

    suspend fun updateOrderStatus(order: TopUpOrder, status: String, providerTxId: String): Result<Unit> =
        try {
            requireUid()
            val txId = providerTxId.trim().take(120)
            val payload = mutableMapOf<String, Any>(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (txId.isNotBlank()) payload["providerTxId"] = txId
            db.collection("topup_orders").document(order.id).update(payload).await()

            if (txId.isNotBlank() && status in listOf("VERIFIED", "FULFILLED", "FAILED")) {
                val safeDocId = txId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
                db.collection("payment_transactions").document(safeDocId).set(
                    mapOf(
                        "orderId" to order.id,
                        "userId" to order.userId,
                        "provider" to "AUTHORIZED_RESELLER",
                        "providerTxId" to txId,
                        "grossInr" to order.priceInr,
                        "commissionInr" to (order.priceInr * 0.05),
                        "status" to if (status == "FAILED") "FAILED" else "RECONCILED",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "topup_orders/${order.id}")
            Result.failure(e)
        }

    suspend fun sendBroadcastNotification(title: String, body: String, kind: String): Result<Unit> {
        if (title.trim().length < 2 || body.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid title and message."))
        }
        return try {
            val uid = requireUid()
            db.collection("notifications").document().set(
                mapOf(
                    "title" to title.trim().take(80),
                    "body" to body.trim().take(400),
                    "kind" to kind,
                    "audience" to "ALL",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(
        heroTitle: String,
        heroSubtitle: String,
        announcement: String,
        maintenanceMode: Boolean,
        topUpEnabled: Boolean,
        featuredGameIds: List<String>,
    ): Result<Unit> =
        try {
            val uid = requireUid()
            db.collection("app_settings").document("platform").set(
                mapOf(
                    "heroTitle" to heroTitle.trim().take(80).ifBlank { "Play Together. Connect Everywhere." },
                    "heroSubtitle" to heroSubtitle.trim().take(180).ifBlank { "BLAZE GAMING hub" },
                    "announcement" to announcement.trim().take(240),
                    "maintenanceMode" to maintenanceMode,
                    "topUpEnabled" to topUpEnabled,
                    "featuredGameIds" to featuredGameIds.take(20),
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_settings/platform")
            Result.failure(e)
        }

    private fun handleAdminErr(error: Throwable, op: OperationType, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        handleFirestoreError(firestoreError ?: error, op, path)
        throw error
    }
}
