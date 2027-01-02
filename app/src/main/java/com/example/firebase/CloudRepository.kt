package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.AccountEntity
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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Debes iniciar sesión con Google para usar funciones online.")
        }
        return uid
    }

    private fun isVerifiedCreator(): Boolean {
        val user = auth.currentUser ?: return false
        return isCreatorEmailAddress(user.email) && user.isEmailVerified
    }

    private fun safeCloudRole(): String = if (isVerifiedCreator()) "CREADOR" else "JUGADOR"

    private fun safeCloudTag(requestedTag: String): String {
        val clean = requestedTag.trim().removePrefix("@").take(30)
        return if (isVerifiedCreator()) {
            if (clean.isBlank() || clean.equals("SharkDev", ignoreCase = true)) "Creador" else clean
        } else {
            clean.ifBlank { "Jugador" }
        }
    }

    suspend fun fetchUserProfile(): Result<CloudUserProfile?> {
        val uid = auth.currentUser?.uid ?: return Result.success(null)
        val docPath = "users/$uid"
        return try {
            val snap = db.document(docPath).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(
                    CloudUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    fun observeMyUserProfile(): Flow<CloudUserProfile?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        CloudUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observePublicRooms(): Flow<List<CloudOnlineRoom>> = flow {
        val uid = requireUserId()
        val path = "rooms"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudOnlineRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeGlobalChat(): Flow<List<CloudChatMessage>> = flow {
        val uid = requireUserId()
        val path = "chat"
        emitAll(
            db.collection(path)
                .whereEqualTo("channel", "GLOBAL")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: 0L }.takeLast(80)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<CloudLeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudLeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.rankedMmr }.take(50)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRoomPlayers(roomId: String): Flow<List<CloudRoomPlayer>> = flow {
        val uid = requireUserId()
        val safeRoomId = sanitizeId(roomId)
        val path = "rooms/$safeRoomId/players"
        emitAll(
            db.collection("rooms").document(safeRoomId).collection("players")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudRoomPlayer::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAllCloudUsersForCreator(): Flow<List<CloudUserProfile>> = flow {
        val uid = requireUserId()
        if (!isVerifiedCreator()) {
            emit(emptyList())
            return@flow
        }
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun creatorUpdateCloudPlayer(
        targetUid: String,
        action: String,
        amount: Int,
        reason: String
    ): Result<String> {
        val safeUid = sanitizeId(targetUid)
        val userRef = db.collection("users").document(safeUid)
        val lbRef = db.collection("leaderboard").document(safeUid)
        return try {
            requireUserId()
            if (!isVerifiedCreator()) {
                return Result.failure(IllegalStateException("Solo el Creador verificado puede modificar jugadores en la nube."))
            }
            val snap = userRef.get().await()
            val cur = snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Usuario no encontrado en la nube."))
            val userUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            val lbUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            val selfUid = auth.currentUser?.uid
            val targetIsSelfCreator = safeUid == selfUid
            fun applyCloudRole(roleCode: String) {
                val spec = com.example.data.roleSpecOf(roleCode)
                userUpdates["role"] = spec.code; lbUpdates["role"] = spec.code
                userUpdates["customTag"] = spec.tagText; lbUpdates["customTag"] = spec.tagText
                fun appendCsv(current: String, id: String): String {
                    val s = current.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
                    s.add(id); return s.joinToString(",").take(990)
                }
                when (spec.code) {
                    "VIP" -> {
                        userUpdates["unlockedSkinsCsv"] = appendCsv(cur.unlockedSkinsCsv, "neon_ocean")
                        userUpdates["unlockedTrailsCsv"] = appendCsv(cur.unlockedTrailsCsv, "gold_trail")
                    }
                    "VIP_PLUS" -> {
                        userUpdates["unlockedSharksCsv"] = appendCsv(cur.unlockedSharksCsv, "prism_colossus_op")
                        userUpdates["unlockedSkinsCsv"] = appendCsv(cur.unlockedSkinsCsv, "obsidian")
                        userUpdates["unlockedTrailsCsv"] = appendCsv(cur.unlockedTrailsCsv, "galaxy_trail")
                    }
                }
            }
            fun appendCloudCsv(current: String, id: String): String {
                val s = current.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
                s.add(id.trim()); return s.joinToString(",").take(990)
            }
            when (action) {
                "SET_ROLE" -> {
                    val nextRole = com.example.data.normalizeRoleCode(reason)
                    if (targetIsSelfCreator && nextRole != "OWNER") {
                        return Result.failure(IllegalStateException("No puedes quitarte el rango OWNER a tu propia cuenta de Creador."))
                    }
                    applyCloudRole(nextRole)
                }
                "GIVE_OWNER" -> applyCloudRole("OWNER")
                "GIVE_CO_OWNER" -> if (!targetIsSelfCreator) applyCloudRole("CO_OWNER")
                "GIVE_ADMIN" -> if (!targetIsSelfCreator) applyCloudRole("ADMIN")
                "GIVE_HEAD_GM" -> if (!targetIsSelfCreator) applyCloudRole("HEAD_GM")
                "GIVE_GM" -> if (!targetIsSelfCreator) applyCloudRole("GM")
                "GIVE_SENIOR_STAFF" -> if (!targetIsSelfCreator) applyCloudRole("SENIOR_STAFF")
                "GIVE_STAFF", "GIVE_MOD" -> if (!targetIsSelfCreator) applyCloudRole("STAFF")
                "GIVE_HELPER" -> if (!targetIsSelfCreator) applyCloudRole("HELPER")
                "GIVE_VIP_PLUS" -> if (!targetIsSelfCreator) applyCloudRole("VIP_PLUS")
                "GIVE_VIP" -> if (!targetIsSelfCreator) applyCloudRole("VIP")
                "REMOVE_ROLE", "REMOVE_ADMIN", "REMOVE_STAFF", "REMOVE_GM", "REMOVE_VIP", "REMOVE_VIP_PLUS", "REMOVE_HELPER" -> {
                    if (targetIsSelfCreator) return Result.failure(IllegalStateException("No puedes quitarte el rango OWNER a tu propia cuenta de Creador."))
                    userUpdates["role"] = "JUGADOR"; lbUpdates["role"] = "JUGADOR"
                    userUpdates["customTag"] = "Jugador"; lbUpdates["customTag"] = "Jugador"
                }
                "SET_TAG" -> {
                    val tag = reason.trim().removePrefix("@").take(30)
                    if (tag.isBlank()) return Result.failure(IllegalArgumentException("Escribe un tag en Motivo/Tag."))
                    userUpdates["customTag"] = tag; lbUpdates["customTag"] = tag
                }
                "GIVE_MONEY" -> userUpdates["coins"] = (cur.coins + amount.coerceAtLeast(0).toLong()).coerceAtMost(999999999L)
                "TAKE_MONEY" -> userUpdates["coins"] = (cur.coins - amount.coerceAtLeast(0).toLong()).coerceAtLeast(0L)
                "GIVE_GEMS" -> userUpdates["gems"] = (cur.gems + amount.coerceAtLeast(0).toLong()).coerceAtMost(999999999L)
                "TAKE_GEMS" -> userUpdates["gems"] = (cur.gems - amount.coerceAtLeast(0).toLong()).coerceAtLeast(0L)
                "GIVE_XP" -> userUpdates["xp"] = (cur.xp + amount.coerceAtLeast(100).toLong()).coerceAtMost(999999999L)
                "GIVE_SHARK" -> userUpdates["unlockedSharksCsv"] = appendCloudCsv(cur.unlockedSharksCsv, reason.ifBlank { "leviathan_crystal" })
                "GIVE_SKIN" -> userUpdates["unlockedSkinsCsv"] = appendCloudCsv(cur.unlockedSkinsCsv, reason.ifBlank { "obsidian" })
                "GIVE_TRAIL" -> userUpdates["unlockedTrailsCsv"] = appendCloudCsv(cur.unlockedTrailsCsv, reason.ifBlank { "galaxy_trail" })
                "GIVE_LEVEL" -> {
                    val lv = (cur.level + amount.coerceAtLeast(1).toLong()).coerceAtMost(9999L)
                    userUpdates["level"] = lv; lbUpdates["level"] = lv
                }
                "TAKE_LEVEL" -> {
                    val lv = (cur.level - amount.coerceAtLeast(1).toLong()).coerceAtLeast(1L)
                    userUpdates["level"] = lv; lbUpdates["level"] = lv
                }
                "KICK" -> {
                    userUpdates["isKicked"] = true; userUpdates["status"] = "OFFLINE"; lbUpdates["status"] = "OFFLINE"
                }
                "SUSPEND" -> {
                    val msg = reason.ifBlank { "Suspendido temporalmente" }.take(200)
                    userUpdates["isKicked"] = true; userUpdates["banReason"] = msg; userUpdates["status"] = "OFFLINE"
                    lbUpdates["banReason"] = msg; lbUpdates["status"] = "OFFLINE"
                }
                "MUTE" -> {
                    val msg = reason.ifBlank { "Silenciado por Staff" }.take(200)
                    userUpdates["banReason"] = msg; lbUpdates["banReason"] = msg
                }
                "BAN" -> {
                    val msg = reason.ifBlank { "Sanción de Staff" }.take(200)
                    userUpdates["isBanned"] = true; userUpdates["banReason"] = msg; userUpdates["status"] = "OFFLINE"
                    lbUpdates["isBanned"] = true; lbUpdates["banReason"] = msg; lbUpdates["status"] = "OFFLINE"
                }
                "UNBAN" -> {
                    userUpdates["isBanned"] = false; userUpdates["isKicked"] = false; userUpdates["banReason"] = ""; userUpdates["status"] = "ONLINE"
                    lbUpdates["isBanned"] = false; lbUpdates["banReason"] = ""; lbUpdates["status"] = "ONLINE"
                }
                else -> return Result.failure(IllegalArgumentException("Acción desconocida."))
            }
            userRef.update(userUpdates).await()
            if (lbUpdates.size > 1) {
                runCatching { lbRef.update(lbUpdates).await() }
            }
            Result.success("Acción '$action' aplicada en la nube a ${cur.displayName.ifBlank { safeUid }}.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncProfileAndLeaderboard(account: AccountEntity, region: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val role = safeCloudRole()
            val tag = safeCloudTag(account.customTag)
            val display = if (isVerifiedCreator()) {
                "SharkDev"
            } else {
                account.displayName.ifBlank { account.username }.trim().take(40).ifBlank { "Tiburon" }
            }
            val masked = maskEmail(auth.currentUser?.email).ifBlank { account.maskedEmail }.take(80)
            val safeBanner64 = account.bannerBase64.takeIf { it.length <= 680000 }.orEmpty()
            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)
            docPath = userRef.path
            val existingUser = userRef.get().await()
            val existingLb = runCatching { lbRef.get().await() }.getOrNull()
            val existingUserBanner = existingUser.getString("bannerBase64").orEmpty()
            val existingLbBanner = existingLb?.getString("bannerBase64").orEmpty()
            val preservedBanner64 = safeBanner64
                .ifBlank { existingUserBanner }
                .ifBlank { existingLbBanner }
                .takeIf { it.length <= 680000 }
                .orEmpty()
            val preservedBannerUnlocked = account.bannerUnlocked ||
                (existingUser.getBoolean("bannerUnlocked") == true) ||
                (existingLb?.getBoolean("bannerUnlocked") == true) ||
                preservedBanner64.isNotBlank()
            val existingUserTag = existingUser.getString("customTag").orEmpty().trim().removePrefix("@")
            val existingLbTag = existingLb?.getString("customTag").orEmpty().trim().removePrefix("@")
            val isLocalDefaultTag = tag.isBlank() || tag.equals("Jugador", ignoreCase = true) || tag.equals("Player", ignoreCase = true)
            val effectiveTag = if (!isVerifiedCreator() && isLocalDefaultTag) {
                existingUserTag.takeIf { it.isNotBlank() && !it.equals("Jugador", ignoreCase = true) }
                    ?: existingLbTag.takeIf { it.isNotBlank() && !it.equals("Jugador", ignoreCase = true) }
                    ?: tag
            } else {
                tag
            }
            if (!existingUser.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to display,
                    "role" to role,
                    "customTag" to tag,
                    "maskedEmail" to masked,
                    "country" to account.country.trim().take(40),
                    "selectedRankTitleId" to account.selectedRankTitleId.trim().take(40),
                    "friendsCsv" to account.friendsCsv.take(2000),
                    "bannerBase64" to preservedBanner64,
                    "isBanned" to account.isBanned,
                    "isKicked" to account.isKicked,
                    "banReason" to account.banReason.take(200),
                    "status" to account.status.take(20).ifBlank { "ONLINE" },
                    "coins" to account.coins.coerceIn(0, 999999999).toLong(),
                    "gems" to account.gems.coerceIn(0, 999999999).toLong(),
                    "level" to account.level.coerceIn(1, 9999).toLong(),
                    "xp" to account.xp.coerceIn(0, 999999999).toLong(),
                    "rankedMmr" to account.rankedMmr.coerceIn(0, 999999).toLong(),
                    "wins" to account.wins.coerceIn(0, 9999999).toLong(),
                    "kills" to account.kills.coerceIn(0, 99999999).toLong(),
                    "bossKills" to account.bossKills.coerceIn(0, 9999999).toLong(),
                    "selectedSharkId" to account.selectedSharkId.take(40).ifBlank { "normal" },
                    "selectedSkinId" to account.selectedSkinId.take(40).ifBlank { "default" },
                    "selectedTrailId" to account.selectedTrailId.take(40).ifBlank { "bubbles" },
                    "selectedDecorId" to account.selectedDecorId.take(40).ifBlank { "none" },
                    "unlockedSharksCsv" to account.unlockedSharksCsv.take(1000),
                    "sharkUpgradesCsv" to account.sharkUpgradesCsv.take(2000),
                    "unlockedSkinsCsv" to account.unlockedSkinsCsv.take(1000),
                    "unlockedTrailsCsv" to account.unlockedTrailsCsv.take(1000),
                    "unlockedDecorsCsv" to account.unlockedDecorsCsv.take(1000),
                    "redeemedCodesCsv" to account.redeemedCodesCsv.take(2000),
                    "streakDay" to account.streakDay.coerceIn(0, 7).toLong(),
                    "lastStreakClaimAt" to account.lastStreakClaimAt.coerceAtLeast(0L),
                    "bannerUnlocked" to preservedBannerUnlocked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(createMap).await()
            } else {
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to display,
                    "customTag" to effectiveTag,
                    "maskedEmail" to masked,
                    "country" to account.country.trim().take(40),
                    "selectedRankTitleId" to account.selectedRankTitleId.trim().take(40),
                    "friendsCsv" to account.friendsCsv.take(2000),
                    "status" to account.status.take(20).ifBlank { "ONLINE" },
                    "coins" to account.coins.coerceIn(0, 999999999).toLong(),
                    "gems" to account.gems.coerceIn(0, 999999999).toLong(),
                    "level" to account.level.coerceIn(1, 9999).toLong(),
                    "xp" to account.xp.coerceIn(0, 999999999).toLong(),
                    "rankedMmr" to account.rankedMmr.coerceIn(0, 999999).toLong(),
                    "wins" to account.wins.coerceIn(0, 9999999).toLong(),
                    "kills" to account.kills.coerceIn(0, 99999999).toLong(),
                    "bossKills" to account.bossKills.coerceIn(0, 9999999).toLong(),
                    "selectedSharkId" to account.selectedSharkId.take(40).ifBlank { "normal" },
                    "selectedSkinId" to account.selectedSkinId.take(40).ifBlank { "default" },
                    "selectedTrailId" to account.selectedTrailId.take(40).ifBlank { "bubbles" },
                    "selectedDecorId" to account.selectedDecorId.take(40).ifBlank { "none" },
                    "unlockedSharksCsv" to account.unlockedSharksCsv.take(1000),
                    "sharkUpgradesCsv" to account.sharkUpgradesCsv.take(2000),
                    "unlockedSkinsCsv" to account.unlockedSkinsCsv.take(1000),
                    "unlockedTrailsCsv" to account.unlockedTrailsCsv.take(1000),
                    "unlockedDecorsCsv" to account.unlockedDecorsCsv.take(1000),
                    "redeemedCodesCsv" to account.redeemedCodesCsv.take(2000),
                    "streakDay" to account.streakDay.coerceIn(0, 7).toLong(),
                    "lastStreakClaimAt" to account.lastStreakClaimAt.coerceAtLeast(0L),
                    "bannerUnlocked" to preservedBannerUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (preservedBanner64.isNotBlank()) updateMap["bannerBase64"] = preservedBanner64
                if (isVerifiedCreator()) updateMap["role"] = "CREADOR"
                userRef.update(updateMap).await()
            }

            docPath = lbRef.path
            if (existingLb == null || !existingLb.exists()) {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to display,
                        "role" to role,
                        "customTag" to tag,
                        "maskedEmail" to masked,
                        "country" to account.country.trim().take(40),
                        "selectedRankTitleId" to account.selectedRankTitleId.trim().take(40),
                        "bannerUnlocked" to preservedBannerUnlocked,
                        "bannerBase64" to preservedBanner64,
                        "bossKills" to account.bossKills.coerceIn(0, 9999999).toLong(),
                        "selectedSkinId" to account.selectedSkinId.take(40).ifBlank { "default" },
                        "selectedTrailId" to account.selectedTrailId.take(40).ifBlank { "bubbles" },
                        "selectedDecorId" to account.selectedDecorId.take(40).ifBlank { "none" },
                        "isBanned" to account.isBanned,
                        "banReason" to account.banReason.take(200),
                        "status" to account.status.take(20).ifBlank { "ONLINE" },
                        "level" to account.level.coerceIn(1, 9999).toLong(),
                        "rankedMmr" to account.rankedMmr.coerceIn(0, 999999).toLong(),
                        "wins" to account.wins.coerceIn(0, 9999999).toLong(),
                        "kills" to account.kills.coerceIn(0, 99999999).toLong(),
                        "selectedSharkId" to account.selectedSharkId.take(40).ifBlank { "normal" },
                        "region" to region.take(40).ifBlank { "EU-Oeste" },
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val lbUpdate = mutableMapOf<String, Any>(
                    "displayName" to display,
                    "customTag" to effectiveTag,
                    "maskedEmail" to masked,
                    "country" to account.country.trim().take(40),
                    "selectedRankTitleId" to account.selectedRankTitleId.trim().take(40),
                    "bannerUnlocked" to preservedBannerUnlocked,
                    "bossKills" to account.bossKills.coerceIn(0, 9999999).toLong(),
                    "selectedSkinId" to account.selectedSkinId.take(40).ifBlank { "default" },
                    "selectedTrailId" to account.selectedTrailId.take(40).ifBlank { "bubbles" },
                    "selectedDecorId" to account.selectedDecorId.take(40).ifBlank { "none" },
                    "status" to account.status.take(20).ifBlank { "ONLINE" },
                    "level" to account.level.coerceIn(1, 9999).toLong(),
                    "rankedMmr" to account.rankedMmr.coerceIn(0, 999999).toLong(),
                    "wins" to account.wins.coerceIn(0, 9999999).toLong(),
                    "kills" to account.kills.coerceIn(0, 99999999).toLong(),
                    "selectedSharkId" to account.selectedSharkId.take(40).ifBlank { "normal" },
                    "region" to region.take(40).ifBlank { "EU-Oeste" },
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (preservedBanner64.isNotBlank()) lbUpdate["bannerBase64"] = preservedBanner64
                if (isVerifiedCreator()) lbUpdate["role"] = "CREADOR"
                lbRef.update(lbUpdate).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePresence(status: String): Result<Unit> {
        val safeStatus = when (status.uppercase()) {
            "ONLINE", "AFK", "OFFLINE" -> status.uppercase()
            else -> "OFFLINE"
        }
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            runCatching { db.collection("users").document(uid).update(payload).await() }
            runCatching { db.collection("leaderboard").document(uid).update(payload).await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOnlineRoom(
        name: String,
        region: String,
        biomeId: String,
        mode: String,
        maxPlayers: Int,
        isPrivate: Boolean,
        roomCode: String,
        hostName: String,
        matchType: String = "DEATHMATCH"
    ): Result<String> {
        var docPath = "rooms"
        return try {
            val uid = requireUserId()
            val roomId = "room_" + UUID.randomUUID().toString().replace("-", "").take(16)
            val docRef = db.collection("rooms").document(roomId)
            docPath = docRef.path
            val safeMode = if (mode in setOf("MULTIPLAYER", "RANKED", "SINGLE_PLAYER")) mode else "MULTIPLAYER"
            val safeMatchType = if (matchType == "SUPERVIVENCIA") "SUPERVIVENCIA" else "DEATHMATCH"
            val payload = mapOf(
                "hostUid" to uid,
                "hostName" to hostName.trim().take(40).ifBlank { "SharkPlayer" },
                "name" to name.trim().take(50).let { if (it.length < 2) "Sala Tiburón" else it },
                "region" to region.trim().take(40).ifBlank { "EU-Oeste" },
                "biomeId" to biomeId.trim().take(32).ifBlank { "coral" },
                "mode" to safeMode,
                "matchType" to safeMatchType,
                "maxPlayers" to maxPlayers.coerceIn(2, 64).toLong(),
                "currentPlayers" to 1L,
                "visibility" to if (isPrivate) "PRIVATE" else "PUBLIC",
                "roomCode" to if (isPrivate) roomCode.trim().take(20) else "",
                "status" to "WAITING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteOnlineRoom(roomId: String): Result<Unit> {
        val safeId = sanitizeId(roomId)
        val docPath = "rooms/$safeId"
        return try {
            requireUserId()
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendGlobalMessage(
        serverId: String,
        senderName: String,
        customTag: String,
        text: String,
        broadcast: Boolean = false
    ): Result<Unit> {
        val trimmed = text.trim().take(280)
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Mensaje vacío."))
        var docPath = "chat"
        return try {
            val uid = requireUserId()
            val msgId = "msg_" + UUID.randomUUID().toString().replace("-", "").take(16)
            val docRef = db.collection("chat").document(msgId)
            docPath = docRef.path
            val canBroadcast = broadcast && isVerifiedCreator()
            docRef.set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to senderName.trim().take(40).ifBlank { "SharkPlayer" },
                    "senderRole" to safeCloudRole(),
                    "customTag" to safeCloudTag(customTag),
                    "channel" to "GLOBAL",
                    "serverId" to serverId.trim().take(40).ifBlank { "eu_west" },
                    "text" to trimmed,
                    "broadcast" to canBroadcast,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertRoomPresence(
        roomId: String,
        roomVisibility: String,
        displayName: String,
        customTag: String,
        sharkId: String,
        x: Float,
        y: Float,
        angleRad: Float,
        hp: Int,
        maxHp: Int,
        score: Int
    ): Result<Unit> {
        val safeRoomId = sanitizeId(roomId)
        var docPath = "rooms/$safeRoomId/players"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("rooms").document(safeRoomId).collection("players").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            val safeVis = if (roomVisibility == "PRIVATE") "PRIVATE" else "PUBLIC"
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "playerUid" to uid,
                        "displayName" to displayName.trim().take(40).ifBlank { "Tiburon" },
                        "role" to safeCloudRole(),
                        "customTag" to safeCloudTag(customTag),
                        "sharkId" to sharkId.take(40).ifBlank { "normal" },
                        "roomVisibility" to safeVis,
                        "posX" to x.toDouble().coerceIn(-1000.0, 50000.0),
                        "posY" to y.toDouble().coerceIn(-2000.0, 20000.0),
                        "angleRad" to angleRad.toDouble().coerceIn(-20.0, 20.0),
                        "hp" to hp.coerceIn(0, 1000000).toLong(),
                        "maxHp" to maxHp.coerceIn(1, 1000000).toLong(),
                        "score" to score.coerceIn(0, 99999999).toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to displayName.trim().take(40).ifBlank { "Tiburon" },
                    "customTag" to safeCloudTag(customTag),
                    "sharkId" to sharkId.take(40).ifBlank { "normal" },
                    "roomVisibility" to safeVis,
                    "posX" to x.toDouble().coerceIn(-1000.0, 50000.0),
                    "posY" to y.toDouble().coerceIn(-2000.0, 20000.0),
                    "angleRad" to angleRad.toDouble().coerceIn(-20.0, 20.0),
                    "hp" to hp.coerceIn(0, 1000000).toLong(),
                    "maxHp" to maxHp.coerceIn(1, 1000000).toLong(),
                    "score" to score.coerceIn(0, 99999999).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isVerifiedCreator()) updates["role"] = "CREADOR"
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeRoomPresence(roomId: String): Result<Unit> {
        val safeRoomId = sanitizeId(roomId)
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val docPath = "rooms/$safeRoomId/players/$uid"
        return try {
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchLatestUpdate(): Result<CloudAppUpdate?> {
        val docPath = "appConfig/latest"
        return try {
            requireUserId()
            val snap = db.document(docPath).get().await()
            val update = if (snap.exists()) {
                snap.toObject(
                    CloudAppUpdate::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(update)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishAppUpdate(
        versionCode: Int,
        versionName: String,
        downloadUrl: String,
        notes: String
    ): Result<Unit> {
        val docPath = "appConfig/latest"
        return try {
            requireUserId()
            if (!isVerifiedCreator()) {
                return Result.failure(IllegalStateException("Solo el Creador puede publicar actualizaciones."))
            }
            db.document(docPath).set(
                mapOf(
                    "versionCode" to versionCode.coerceAtLeast(1).toLong(),
                    "versionName" to versionName.trim().take(30).ifBlank { "1.0" },
                    "downloadUrl" to downloadUrl.trim().take(500),
                    "notes" to notes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishPromoCode(
        code: String,
        type: String,
        value: Int,
        sharkId: String,
        maxUses: Int,
        durationLabel: String,
        description: String,
        createdBy: String
    ): Result<String> {
        val clean = code.trim()
        if (!clean.matches(Regex("^[a-zA-Z0-9_\\-]{3,32}$"))) {
            return Result.failure(IllegalArgumentException("Usa 3–32 letras, números, '-' o '_' sin espacios."))
        }
        val docPath = "promoCodes/$clean"
        return try {
            requireUserId()
            if (!isVerifiedCreator()) {
                return Result.failure(IllegalStateException("Solo el Creador verificado con Google puede publicar códigos Online. Usa modo Offline o inicia como Creador."))
            }
            val safeType = if (type in setOf("COINS", "GEMS", "XP", "SHARK", "VIP", "MOD", "ADMIN")) type else "COINS"
            db.document(docPath).set(
                mapOf(
                    "code" to clean,
                    "type" to safeType,
                    "value" to value.coerceIn(0, 10_000_000).toLong(),
                    "sharkId" to sharkId.trim().take(40),
                    "maxUses" to maxUses.coerceIn(1, 100_000).toLong(),
                    "usedCount" to 0L,
                    "durationLabel" to durationLabel.trim().take(20).ifBlank { "PERM" },
                    "description" to description.trim().take(200),
                    "createdBy" to createdBy.trim().take(40).ifBlank { "SharkDev" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun redeemOnlinePromoCode(rawCode: String): Result<CloudPromoCode> {
        val clean = rawCode.trim()
        if (!clean.matches(Regex("^[a-zA-Z0-9_\\-]{3,32}$"))) {
            return Result.failure(IllegalArgumentException("Código inexistente."))
        }
        val docPath = "promoCodes/$clean"
        return try {
            requireUserId()
            val ref = db.document(docPath)
            val redeemed = db.runTransaction { tx ->
                val snap = tx.get(ref)
                if (!snap.exists()) throw IllegalStateException("Código inexistente.")
                val item = snap.toObject(
                    CloudPromoCode::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: throw IllegalStateException("Código inválido.")
                if (item.usedCount >= item.maxUses) {
                    throw IllegalStateException("Este código alcanzó el límite de usos.")
                }
                tx.update(
                    ref,
                    mapOf(
                        "usedCount" to (item.usedCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                item
            }.await()
            Result.success(redeemed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- TWO-WAY FRIEND REQUESTS ---
    fun observeMyFriendRequests(): Flow<List<CloudFriendRequest>> = flow {
        val uid = requireUserId()
        val path = "friend_requests"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudFriendRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun sendFriendRequest(
        targetUid: String,
        targetName: String,
        senderAccount: AccountEntity
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeTarget = sanitizeId(targetUid)
        if (safeTarget.isBlank() || safeTarget == uid) {
            return Result.failure(IllegalArgumentException("No puedes agregarte a ti mismo."))
        }
        val reqId = listOf(uid, safeTarget).sorted().joinToString("_").take(128)
        val docPath = "friend_requests/$reqId"
        return try {
            val ref = db.document(docPath)
            val snap = ref.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(CloudFriendRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing?.status == "ACCEPTED") {
                    return Result.success("Ya son amigos.")
                }
                if (existing?.status == "PENDING" && existing.fromUid == uid) {
                    return Result.success("Espera confirmación · No amigos")
                }
                if (existing?.status == "PENDING" && existing.toUid == uid) {
                    ref.update(
                        mapOf(
                            "status" to "ACCEPTED",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    return Result.success("¡Solicitud aceptada! Ahora son amigos.")
                }
                // Re-open rejected request by deleting & recreating so rules stay strict
                ref.delete().await()
            }
            val senderRole = safeCloudRole()
            val senderTag = safeCloudTag(senderAccount.customTag)
            val senderName = if (isVerifiedCreator()) "SharkDev" else senderAccount.displayName.ifBlank { senderAccount.username }.trim().take(40).ifBlank { "Jugador" }
            ref.set(
                mapOf(
                    "fromUid" to uid,
                    "fromName" to senderName,
                    "fromTag" to senderTag,
                    "fromRole" to senderRole,
                    "fromSharkId" to senderAccount.selectedSharkId.take(40).ifBlank { "normal" },
                    "toUid" to safeTarget,
                    "toName" to targetName.trim().take(40).ifBlank { "Jugador" },
                    "memberUids" to listOf(uid, safeTarget),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success("Solicitud enviada · Espera confirmación (No amigos)")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun respondToFriendRequest(reqId: String, accept: Boolean): Result<String> {
        val safeId = sanitizeId(reqId)
        val docPath = "friend_requests/$safeId"
        return try {
            requireUserId()
            val newStatus = if (accept) "ACCEPTED" else "REJECTED"
            db.document(docPath).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(if (accept) "¡Ahora son amigos!" else "Solicitud rechazada.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelOrRemoveFriend(reqId: String): Result<Unit> {
        val safeId = sanitizeId(reqId)
        val docPath = "friend_requests/$safeId"
        return try {
            requireUserId()
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observePublicClans(): Flow<List<CloudClan>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "clans"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudClan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.rankingPoints }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    emit(emptyList())
                }
        )
    }

    suspend fun upsertCloudClan(
        clan: com.example.data.ClanInfo,
        bannerBase64: String = clan.bannerBase64,
        photoBase64: String = clan.photoBase64
    ): Result<Unit> {
        val safeId = sanitizeId(clan.id)
        val docPath = "clans/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.document(docPath)
            val existing = ref.get().await()
            val safeBanner = bannerBase64.takeIf { it.length <= 490000 }.orEmpty()
                .ifBlank { existing.getString("bannerBase64").orEmpty().takeIf { it.length <= 490000 }.orEmpty() }
            val safePhoto = photoBase64.takeIf { it.length <= 170000 }.orEmpty()
                .ifBlank { existing.getString("photoBase64").orEmpty().takeIf { it.length <= 170000 }.orEmpty() }
            val data = mutableMapOf<String, Any>(
                "clanId" to safeId,
                "name" to clan.name.trim().ifBlank { "Clan" }.take(40),
                "tag" to clan.tag.trim().take(12),
                "description" to clan.description.trim().take(200),
                "emblem" to clan.emblem.id,
                "themeId" to clan.themeId,
                "leaderUid" to (existing.getString("leaderUid")?.takeIf { it.isNotBlank() } ?: uid),
                "leaderName" to clan.leaderName.trim().ifBlank { "Líder" }.take(40),
                "level" to clan.level.coerceIn(1, 999).toLong(),
                "rankingPoints" to clan.rankingPoints.coerceIn(0, 999999).toLong(),
                "warsWon" to clan.warsWon.coerceIn(0, 999999).toLong(),
                "warsLost" to clan.warsLost.coerceIn(0, 999999).toLong(),
                "maxMembers" to clan.maxMembers.coerceIn(2, 50).toLong(),
                "memberCount" to clan.members.size.coerceIn(1, clan.maxMembers.coerceIn(2, 50)).toLong(),
                "createdDate" to clan.createdDate.take(30),
                "bannerBase64" to safeBanner,
                "photoBase64" to safePhoto,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                data["createdAt"] = existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
                ref.update(data).await()
            } else {
                data["createdAt"] = FieldValue.serverTimestamp()
                ref.set(data).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinCloudClan(clanId: String): Result<Unit> {
        val safeId = sanitizeId(clanId)
        val docPath = "clans/$safeId"
        return try {
            requireUserId()
            val ref = db.document(docPath)
            val snap = ref.get().await()
            if (!snap.exists()) return Result.success(Unit)
            val cur = snap.getLong("memberCount") ?: 1L
            val max = snap.getLong("maxMembers") ?: 20L
            if (cur >= max) return Result.failure(IllegalStateException("Este clan está lleno ($cur/$max)."))
            ref.update(
                mapOf(
                    "memberCount" to (cur + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun handleFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128).ifBlank { "default" }
}
