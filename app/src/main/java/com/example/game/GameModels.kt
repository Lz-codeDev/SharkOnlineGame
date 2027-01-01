package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.GameMode

enum class FaunaKind {
    FISH, TURTLE, CRAB, BIRD, DOLPHIN, WHALE, HUMAN, DIVER, FISHERMAN_BOAT, GEM_FISH
}

data class FaunaEntity(
    val id: Int,
    val kind: FaunaKind,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var hp: Float,
    val maxHp: Float,
    val coinValue: Int,
    val xpValue: Int,
    val size: Float,
    val color: Color,
    var phase: Float = 0f,
    var attackCooldown: Float = 2f
)

data class RivalShark(
    val id: Int,
    val name: String,
    val sharkId: String,
    val level: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var angle: Float,
    var hp: Float,
    val maxHp: Float,
    var biteTimer: Float = 0f,
    var freezeTimer: Float = 0f,
    var venomTimer: Float = 0f,
    var phase: Float = 0f,
    var kills: Int = 0,
    var wanderX: Float = x,
    var wanderY: Float = y,
    var aiTimer: Float = 0f,
    var aiMode: String = "WANDER",
    var speedMult: Float = 1f,
    var powerCooldown: Float = 3.5f,
    var dashTimer: Float = 0f,
    var shieldTimer: Float = 0f,
    var activePowerTimer: Float = 0f,
    var activePowerColor: Color = Color(0xFF00E5FF),
    var wasInWater: Boolean = true,
    val isRemotePlayer: Boolean = false,
    val remoteUid: String = "",
    var role: String = "JUGADOR",
    var customTag: String = ""
)

data class StaffModeConfig(
    val noDamage: Boolean = false,
    val godMode: Boolean = false,
    val seeInvisible: Boolean = false,
    val flyMode: Boolean = false,
    val scope: String = "SOLO_YO" // SOLO_YO, STAFF, SERVIDOR
) {
    val isAnyActive: Boolean get() = noDamage || godMode || seeInvisible || flyMode
}

data class Projectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val damage: Float,
    val fromPlayer: Boolean,
    val color: Color,
    var life: Float = 2.5f,
    val radius: Float = 9f,
    val ownerRivalId: Int? = null
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float,
    val isRing: Boolean = false,
    val effectType: String = if (isRing) "RING" else "DOT",
    val angle: Float = 0f,
    val emoji: String = ""
)

data class FloatingText(
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float = 1.0f
)

data class LiveBoss(
    val bossId: String,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var hp: Float,
    val maxHp: Float,
    var phase: Float = 0f,
    var attackTimer: Float = 3f,
    var alive: Boolean = true,
    var respawnTimer: Float = 0f,
    var venomTimer: Float = 0f
)

data class KillFeedEntry(
    val id: Int,
    val killer: String,
    val victim: String,
    val isPlayerKiller: Boolean,
    val isPlayerVictim: Boolean,
    val isBoss: Boolean = false,
    val coinBonus: Int = 0,
    var life: Float = 4.5f,
    val maxLife: Float = 4.5f
)

data class RadarBlip(
    val dxRatio: Float,
    val dyRatio: Float,
    val kind: String, // "PREY", "ENEMY", "PLAYER", "BOSS", "CAVE"
    val label: String = ""
)

data class WorldMapBlip(
    val xRatio: Float, // 0..1 across full WORLD_WIDTH
    val yRatio: Float, // 0..1 top sky to ocean floor
    val kind: String,  // "PLAYER", "BOSS", "ENEMY", "CAVE"
    val name: String = "",
    val hpRatio: Float = 1f
)

data class HudSnapshot(
    val hp: Float = 100f,
    val maxHp: Float = 100f,
    val coinsEarned: Int = 0,
    val gemsEarned: Int = 0,
    val xpEarned: Int = 0,
    val kills: Int = 0,
    val bossKills: Int = 0,
    val biomeNameEs: String = "Arrecife de Coral",
    val biomeNameEn: String = "Coral Reef",
    val biomeId: String = "coral",
    val power1Cooldown: Float = 0f,
    val power1Max: Float = 3.5f,
    val power2Cooldown: Float = 0f,
    val power2Max: Float = 4.5f,
    val activeBossNameEs: String? = null,
    val activeBossNameEn: String? = null,
    val activeBossHpRatio: Float = 0f,
    val timeLeftSec: Float = 90f,
    val gameMode: GameMode = GameMode.SINGLE_PLAYER,
    val leaderboard: List<Pair<String, Int>> = emptyList(),
    val isGameOver: Boolean = false,
    val isVictory: Boolean = false,
    val mmrDelta: Int = 0,
    val playerXRatio: Float = 0.5f,
    val playerYRatio: Float = 0.3f,
    val playerAngleRad: Float = 0f,
    val killFeed: List<KillFeedEntry> = emptyList(),
    val radarBlips: List<RadarBlip> = emptyList(),
    val worldMapBlips: List<WorldMapBlip> = emptyList(),
    val isOnlineMode: Boolean = false,
    val realPlayerCount: Int = 1,
    val gemFishTimerSec: Float = 300f,
    val gemFishActive: Boolean = false,
    val weatherIcon: String = "☀️",
    val weatherLabel: String = "Despejado",
    val timeIcon: String = "☀️",
    val timeLabel: String = "Día",
    val activeEventBanner: String? = null,
    val barrelsBroken: Int = 0,
    val cavesLooted: Int = 0
)
