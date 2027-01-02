package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

fun maskEmail(email: String?): String {
    val clean = email?.trim().orEmpty()
    val atIdx = clean.indexOf('@')
    if (atIdx <= 0) return ""
    val local = clean.substring(0, atIdx)
    val domain = clean.substring(atIdx)
    val visibleCount = if (local.length <= 4) 1 else 4
    val visibleSuffix = local.takeLast(visibleCount)
    val starCount = (local.length - visibleCount).coerceIn(4, 8)
    return "*".repeat(starCount) + visibleSuffix + domain
}

const val ONLINE_HEARTBEAT_STALE_MS: Long = 90_000L

fun isCloudPresenceOnline(status: String, updatedAt: Timestamp?): Boolean {
    if (!status.equals("ONLINE", ignoreCase = true)) return false
    val lastMs = updatedAt?.toDate()?.time ?: return false
    val ageMs = System.currentTimeMillis() - lastMs
    return ageMs in -60_000L..ONLINE_HEARTBEAT_STALE_MS
}

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = "JUGADOR",
    val customTag: String = "Jugador",
    val maskedEmail: String = "",
    val country: String = "",
    val selectedRankTitleId: String = "",
    val friendsCsv: String = "",
    val bannerBase64: String = "",
    val isBanned: Boolean = false,
    val isKicked: Boolean = false,
    val banReason: String = "",
    val status: String = "ONLINE",
    val coins: Long = 1000L,
    val gems: Long = 0L,
    val level: Long = 1L,
    val xp: Long = 0L,
    val rankedMmr: Long = 0L,
    val wins: Long = 0L,
    val kills: Long = 0L,
    val bossKills: Long = 0L,
    val selectedSharkId: String = "normal",
    val selectedSkinId: String = "default",
    val selectedTrailId: String = "bubbles",
    val selectedDecorId: String = "none",
    val unlockedSharksCsv: String = "normal",
    val sharkUpgradesCsv: String = "normal:1:1:1",
    val unlockedSkinsCsv: String = "default",
    val unlockedTrailsCsv: String = "bubbles",
    val unlockedDecorsCsv: String = "none",
    val redeemedCodesCsv: String = "",
    val streakDay: Long = 0L,
    val lastStreakClaimAt: Long = 0L,
    val bannerUnlocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = "JUGADOR",
    val customTag: String = "Jugador",
    val maskedEmail: String = "",
    val country: String = "",
    val selectedRankTitleId: String = "",
    val bannerUnlocked: Boolean = false,
    val bannerBase64: String = "",
    val bossKills: Long = 0L,
    val selectedSkinId: String = "default",
    val selectedTrailId: String = "bubbles",
    val selectedDecorId: String = "none",
    val isBanned: Boolean = false,
    val banReason: String = "",
    val status: String = "ONLINE",
    val level: Long = 1L,
    val rankedMmr: Long = 100L,
    val wins: Long = 0L,
    val kills: Long = 0L,
    val selectedSharkId: String = "normal",
    val region: String = "EU-Oeste",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudOnlineRoom(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val name: String = "",
    val region: String = "EU-Oeste",
    val biomeId: String = "coral",
    val mode: String = "MULTIPLAYER",
    val matchType: String = "DEATHMATCH",
    val maxPlayers: Long = 12L,
    val currentPlayers: Long = 1L,
    val visibility: String = "PUBLIC",
    val roomCode: String = "",
    val status: String = "WAITING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudRoomPlayer(
    @DocumentId val id: String = "",
    val playerUid: String = "",
    val displayName: String = "",
    val role: String = "JUGADOR",
    val customTag: String = "Jugador",
    val sharkId: String = "normal",
    val roomVisibility: String = "PUBLIC",
    val posX: Double = 0.0,
    val posY: Double = 0.0,
    val angleRad: Double = 0.0,
    val hp: Long = 100L,
    val maxHp: Long = 100L,
    val score: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChatMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "JUGADOR",
    val customTag: String = "Jugador",
    val channel: String = "GLOBAL",
    val serverId: String = "eu_west",
    val text: String = "",
    val broadcast: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAppUpdate(
    @DocumentId val id: String = "",
    val versionCode: Long = 1L,
    val versionName: String = "1.0",
    val downloadUrl: String = "",
    val notes: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPromoCode(
    @DocumentId val id: String = "",
    val code: String = "",
    val type: String = "COINS",
    val value: Long = 0L,
    val sharkId: String = "",
    val maxUses: Long = 100L,
    val usedCount: Long = 0L,
    val durationLabel: String = "PERM",
    val description: String = "",
    val createdBy: String = "SharkDev",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFriendRequest(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromTag: String = "Jugador",
    val fromRole: String = "JUGADOR",
    val fromSharkId: String = "normal",
    val toUid: String = "",
    val toName: String = "",
    val memberUids: List<String> = emptyList(),
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudClan(
    @DocumentId val id: String = "",
    val clanId: String = "",
    val name: String = "",
    val tag: String = "",
    val description: String = "",
    val emblem: String = "crown",
    val themeId: String = "electric_blue",
    val leaderUid: String = "",
    val leaderName: String = "",
    val level: Long = 1L,
    val rankingPoints: Long = 1200L,
    val warsWon: Long = 0L,
    val warsLost: Long = 0L,
    val maxMembers: Long = 20L,
    val memberCount: Long = 1L,
    val createdDate: String = "",
    val bannerBase64: String = "",
    val photoBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

