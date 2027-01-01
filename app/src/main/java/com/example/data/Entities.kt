package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "accounts",
    indices = [Index(value = ["username"], unique = true)]
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val displayName: String = "",
    val passwordSalt: String,
    val passwordHash: String,
    val role: String = "JUGADOR", // CREADOR, STAFF, MOD, VIP, JUGADOR
    val customTag: String = "",
    val coins: Int = 5000,
    val gems: Int = 80,
    val level: Int = 1,
    val xp: Int = 0,
    val rankedMmr: Int = 0,
    val wins: Int = 0,
    val kills: Int = 0,
    val bossKills: Int = 0,
    val selectedSharkId: String = "normal",
    val selectedSkinId: String = "default",
    val selectedTrailId: String = "bubbles",
    val selectedDecorId: String = "none",
    val unlockedSharksCsv: String = "normal",
    val sharkUpgradesCsv: String = "normal:1:1:1",
    val unlockedSkinsCsv: String = "default",
    val unlockedTrailsCsv: String = "bubbles",
    val unlockedDecorsCsv: String = "none",
    val activeBoostersCsv: String = "",
    val redeemedCodesCsv: String = "",
    val bannerUri: String = "",
    val bannerBase64: String = "",
    val bannerUnlocked: Boolean = false,
    val maskedEmail: String = "",
    val country: String = "",
    val selectedRankTitleId: String = "",
    val ownedRankTitlesCsv: String = "recluta",
    val friendsCsv: String = "",
    val streakDay: Int = 0,
    val lastStreakClaimAt: Long = 0L,
    val isBanned: Boolean = false,
    val banReason: String = "",
    val isKicked: Boolean = false,
    val status: String = "ONLINE", // ONLINE, AFK, OFFLINE
    val lastSeenAt: Long = System.currentTimeMillis(),
    val selectedMutationId: String = "none",
    val unlockedMutationsCsv: String = "none",
    val oceanDiscoveriesCsv: String = "",
    val barrelsBroken: Int = 0,
    val cavesLooted: Int = 0,
    val ancientMegalodonBadge: Boolean = false
)

@Entity(tableName = "promo_codes")
data class PromoCodeEntity(
    @PrimaryKey val code: String,
    val type: String, // COINS, GEMS, SHARK, XP, VIP, ADMIN
    val value: Int,
    val sharkId: String = "",
    val maxUses: Int = 100,
    val usedCount: Int = 0,
    val durationLabel: String = "7D",
    val description: String = "",
    val createdBy: String = "SharkDev",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channel: String, // GLOBAL, STAFF, TEAM
    val serverId: String,
    val senderName: String,
    val senderRole: String,
    val text: String,
    val isBroadcast: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reporterName: String,
    val targetName: String,
    val category: String, // BUG, HACK, TOXIC
    val description: String,
    val status: String = "ABIERTO", // ABIERTO, RESUELTO
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.85f,
    val graphicsQuality: String = "ALTA", // ALTA, MEDIA, BAJA
    val controlMode: String = "JOYSTICK", // JOYSTICK, TOUCH
    val sensitivity: Float = 1.0f,
    val language: String = "ES", // ES, EN
    val activeServerId: String = "eu_west",
    val colorSaturation: Float = 1.28f,
    val colorVibrance: Float = 1.08f,
    val enableWeatherEffects: Boolean = true,
    val enableVolumetricRays: Boolean = true,
    val enableEnvParticles: Boolean = true,
    val enableEnvEvents: Boolean = true,
    val enableDayNightCycle: Boolean = true
)

@Entity(tableName = "mod_logs")
data class ModLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actorName: String,
    val action: String,
    val targetName: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_rooms")
data class GameRoomEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val region: String = "EU-Oeste",
    val biomeId: String = "coral",
    val mode: String = "MULTIPLAYER", // MULTIPLAYER, RANKED, SINGLE_PLAYER
    val matchType: String = "DEATHMATCH", // DEATHMATCH, SUPERVIVENCIA
    val cloudRoomId: String = "",
    val maxPlayers: Int = 12,
    val currentPlayers: Int = 1,
    val isPrivate: Boolean = false,
    val roomCode: String = "",
    val hostName: String = "SharkOnline",
    val createdAt: Long = System.currentTimeMillis()
)
