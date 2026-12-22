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

class SocialRepository(private val db: FirebaseFirestore) {
    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google.")

    fun observeCommunities(): Flow<List<Community>> =
        db.collection("communities")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(Community::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.memberCount }
            }
            .catch { error ->
                handleStreamErr(error, OperationType.LIST, "communities")
            }

    fun observeChannelMessages(channelId: String): Flow<List<ChannelMessage>> =
        db.collection("channel_messages")
            .whereEqualTo("visibility", "PUBLIC")
            .whereEqualTo("channelId", channelId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ChannelMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }
            .catch { error ->
                handleStreamErr(error, OperationType.LIST, "channel_messages/$channelId")
            }

    fun observeFriendships(userId: String): Flow<List<Friendship>> =
        db.collection("friendships")
            .whereArrayContains("memberUids", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Friendship::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                handleStreamErr(error, OperationType.LIST, "friendships", userId)
            }

    fun observeDmThreads(userId: String): Flow<List<DmThread>> =
        db.collection("dm_threads")
            .whereArrayContains("memberUids", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(DmThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleStreamErr(error, OperationType.LIST, "dm_threads", userId)
            }

    fun observeDmMessages(threadId: String, userId: String): Flow<List<DmMessage>> =
        db.collection("dm_threads").document(threadId).collection("messages")
            .whereArrayContains("memberUids", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(DmMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }
            .catch { error ->
                handleStreamErr(error, OperationType.LIST, "dm_threads/$threadId/messages", userId)
            }

    fun observeCallRooms(): Flow<List<CallRoom>> =
        db.collection("calls")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(CallRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { it.status != "ENDED" }
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleStreamErr(error, OperationType.LIST, "calls")
            }

    suspend fun sendChannelMessage(
        channelId: String,
        channelType: String,
        senderName: String,
        senderBlazeId: String,
        body: String,
    ): Result<Unit> {
        val clean = body.trim()
        if (clean.isEmpty() || clean.length > 600) {
            return Result.failure(IllegalArgumentException("Message must be 1–600 characters."))
        }
        return try {
            val uid = requireUserId()
            db.collection("channel_messages").document().set(
                mapOf(
                    "channelId" to channelId.take(80),
                    "channelType" to channelType,
                    "senderId" to uid,
                    "senderName" to senderName.take(40).ifBlank { "Player" },
                    "senderBlazeId" to senderBlazeId.take(24).ifBlank { "BLZ-00000" },
                    "body" to clean,
                    "visibility" to "PUBLIC",
                    "fireUids" to emptyList<String>(),
                    "ggUids" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "channel_messages")
            Result.failure(e)
        }
    }

    suspend fun toggleReaction(msg: ChannelMessage, reaction: String): Result<Unit> =
        try {
            val uid = requireUserId()
            val fire = msg.fireUids.toMutableList()
            val gg = msg.ggUids.toMutableList()
            when (reaction) {
                "FIRE" -> if (fire.contains(uid)) fire.remove(uid) else if (fire.size < 50) fire.add(uid)
                "GG" -> if (gg.contains(uid)) gg.remove(uid) else if (gg.size < 50) gg.add(uid)
            }
            db.collection("channel_messages").document(msg.id).update(
                mapOf(
                    "fireUids" to fire,
                    "ggUids" to gg,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "channel_messages/${msg.id}")
            Result.failure(e)
        }

    suspend fun createCommunity(
        name: String,
        game: GameItem,
        description: String,
        creatorName: String,
    ): Result<Unit> {
        val cleanName = name.trim()
        val cleanDesc = description.trim()
        if (cleanName.length !in 3..60) return Result.failure(IllegalArgumentException("Name must be 3–60 characters."))
        if (cleanDesc.length !in 4..280) return Result.failure(IllegalArgumentException("Description must be 4–280 characters."))
        return try {
            val uid = requireUserId()
            db.collection("communities").document().set(
                mapOf(
                    "name" to cleanName,
                    "gameId" to game.id,
                    "gameTitle" to game.title.take(60),
                    "description" to cleanDesc,
                    "creatorId" to uid,
                    "creatorName" to creatorName.take(40).ifBlank { "Player" },
                    "visibility" to "PUBLIC",
                    "memberCount" to 1L,
                    "memberUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "communities")
            Result.failure(e)
        }
    }

    suspend fun toggleJoinCommunity(community: Community): Result<Unit> =
        try {
            val uid = requireUserId()
            val members = community.memberUids.toMutableList()
            val joined = members.contains(uid)
            val newCount = if (joined) {
                members.remove(uid)
                (community.memberCount - 1L).coerceAtLeast(1L)
            } else {
                if (members.size < 50) members.add(uid)
                community.memberCount + 1L
            }
            db.collection("communities").document(community.id).update(
                mapOf(
                    "memberUids" to members,
                    "memberCount" to newCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "communities/${community.id}")
            Result.failure(e)
        }

    suspend fun sendFriendRequest(
        requesterName: String,
        target: PublicPlayer,
    ): Result<Unit> =
        try {
            val uid = requireUserId()
            if (target.userId == uid) return Result.failure(IllegalArgumentException("Cannot add yourself."))
            val pair = listOf(uid, target.userId).sorted()
            val docId = "${pair[0]}_${pair[1]}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            db.collection("friendships").document(docId).set(
                mapOf(
                    "memberUids" to pair,
                    "requesterId" to uid,
                    "requesterName" to requesterName.take(40).ifBlank { "Player" },
                    "recipientId" to target.userId,
                    "recipientName" to target.username.take(40).ifBlank { "Player" },
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "friendships")
            Result.failure(e)
        }

    suspend fun updateFriendshipStatus(friendshipId: String, status: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("friendships").document(friendshipId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "friendships/$friendshipId")
            Result.failure(e)
        }

    suspend fun startOrGetDmThread(target: PublicPlayer, myName: String): Result<String> =
        try {
            val uid = requireUserId()
            val pair = listOf(uid, target.userId).sorted()
            val threadId = "dm_${pair[0]}_${pair[1]}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val ref = db.collection("dm_threads").document(threadId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "memberUids" to pair,
                        "title" to "${myName.take(30)} & ${target.username.take(30)}",
                        "lastMessage" to "Direct chat opened",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "dm_threads")
            Result.failure(e)
        }

    suspend fun sendDmMessage(thread: DmThread, senderName: String, body: String): Result<Unit> {
        val clean = body.trim()
        if (clean.isEmpty() || clean.length > 600) {
            return Result.failure(IllegalArgumentException("Message must be 1–600 characters."))
        }
        return try {
            val uid = requireUserId()
            val msgRef = db.collection("dm_threads").document(thread.id).collection("messages").document()
            msgRef.set(
                mapOf(
                    "threadId" to thread.id,
                    "memberUids" to thread.memberUids,
                    "senderId" to uid,
                    "senderName" to senderName.take(40).ifBlank { "Player" },
                    "body" to clean,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("dm_threads").document(thread.id).update(
                mapOf(
                    "lastMessage" to clean.take(280),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "dm_threads/${thread.id}/messages")
            Result.failure(e)
        }
    }

    suspend fun createCallRoom(
        hostName: String,
        roomTitle: String,
        callType: String,
        gameId: String,
    ): Result<String> {
        val clean = roomTitle.trim()
        if (clean.length !in 3..60) return Result.failure(IllegalArgumentException("Room title must be 3–60 characters."))
        return try {
            val uid = requireUserId()
            val ref = db.collection("calls").document()
            val isVideo = callType.startsWith("VIDEO")
            ref.set(
                mapOf(
                    "hostUserId" to uid,
                    "hostName" to hostName.take(40).ifBlank { "Host" },
                    "roomTitle" to clean,
                    "callType" to callType,
                    "gameId" to gameId.take(64).ifBlank { "general" },
                    "visibility" to "PUBLIC",
                    "status" to "ACTIVE",
                    "participantUids" to listOf(uid),
                    "mutedUids" to emptyList<String>(),
                    "cameraOffUids" to if (isVideo) emptyList() else listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "calls")
            Result.failure(e)
        }
    }

    suspend fun updateCallParticipant(
        call: CallRoom,
        join: Boolean? = null,
        toggleMute: Boolean = false,
        toggleCamera: Boolean = false,
        endCall: Boolean = false,
    ): Result<Unit> =
        try {
            val uid = requireUserId()
            val participants = call.participantUids.toMutableList()
            val muted = call.mutedUids.toMutableList()
            val camOff = call.cameraOffUids.toMutableList()

            when (join) {
                true -> if (!participants.contains(uid) && participants.size < 16) participants.add(uid)
                false -> {
                    participants.remove(uid)
                    muted.remove(uid)
                    camOff.remove(uid)
                }
                null -> Unit
            }
            if (toggleMute) {
                if (muted.contains(uid)) muted.remove(uid) else if (muted.size < 16) muted.add(uid)
            }
            if (toggleCamera) {
                if (camOff.contains(uid)) camOff.remove(uid) else if (camOff.size < 16) camOff.add(uid)
            }

            val payload = mutableMapOf<String, Any>(
                "participantUids" to participants,
                "mutedUids" to muted,
                "cameraOffUids" to camOff,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (endCall && call.hostUserId == uid) {
                payload["status"] = "ENDED"
            }
            db.collection("calls").document(call.id).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "calls/${call.id}")
            Result.failure(e)
        }

    private fun handleStreamErr(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String? = auth.currentUser?.uid,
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
