package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundManager
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.SharkSpec
import com.example.data.SpecialPower
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class GameWorldState(
    val account: AccountEntity,
    val gameMode: GameMode,
    val startBiomeId: String,
    val graphicsQuality: String,
    val sensitivity: Float,
    private val sound: SoundManager,
    val roomMaxPlayers: Int = 8,
    val matchType: String = "DEATHMATCH",
    val isClanWar: Boolean = false,
    val clanWarDurationSec: Int = 120
) {
    // Arena bounds for Clan War matches (keeps both clans inside a focused battle zone)
    val arenaCenterX: Float = (GameCatalog.biomes.find { it.id == startBiomeId }?.startX ?: 1600f) + 600f
    val arenaHalfWidth: Float = 1650f
    val arenaMinX: Float = arenaCenterX - arenaHalfWidth
    val arenaMaxX: Float = arenaCenterX + arenaHalfWidth
    val sharkSpec: SharkSpec = GameCatalog.sharkById(account.selectedSharkId)
    val mutationSpec: MutationSpec = OceanEvolutionCatalog.mutationById(account.selectedMutationId)
    val isEndlessOcean: Boolean = startBiomeId == "endless_sea"
    val lockedBiome = GameCatalog.biomes.find { it.id == startBiomeId } ?: GameCatalog.biomes.first()
    private val upgrades = GameCatalog.parseUpgrades(account.sharkUpgradesCsv)[sharkSpec.id] ?: Triple(1, 1, 1)
    private val boosterMap = GameCatalog.parseBoosters(account.activeBoostersCsv)
    val hasMagnet = (boosterMap["prey_magnet"] ?: 0) > 0
    val hasDoubleCoins = (boosterMap["double_coins"] ?: 0) > 0
    val hasDoubleXp = (boosterMap["double_xp"] ?: 0) > 0
    val startShieldUsed = (boosterMap["start_shield"] ?: 0) > 0

    val damageStat: Float = sharkSpec.baseDamage * (1f + (upgrades.first - 1) * 0.16f + mutationSpec.damageBonusPct / 100f)
    val maxHp: Float = sharkSpec.baseHealth * (1f + (upgrades.second - 1) * 0.18f + mutationSpec.hpBonusPct / 100f)
    val maxSpeed: Float = (sharkSpec.baseSpeed * 7.2f + 160f) * (1f + (upgrades.third - 1) * 0.08f + mutationSpec.speedBonusPct / 100f)
    val oceanEnv = OceanEnvironmentEngine(GameCatalog.WORLD_WIDTH, GameCatalog.WORLD_HEIGHT, GameCatalog.SURFACE_Y)

    // Player physics
    var playerX: Float = (GameCatalog.biomes.find { it.id == startBiomeId }?.startX ?: 1600f) + 600f
    var playerY: Float = 380f
    var vx: Float = 120f
    var vy: Float = 0f
    var playerAngle: Float = 0f
    var playerTurnRate: Float = 0f
    var hp: Float = maxHp
    var swimPhase: Float = 0f
    var biteTimer: Float = 0f
    var shieldTimer: Float = if (startShieldUsed) 8f else 0f
    var dashTimer: Float = 0f
    var venomBuffTimer: Float = 0f
    var screenShake: Float = 0f
    private var wasInWater = true

    // Input state
    var joyX: Float = 0f
    var joyY: Float = 0f

    // Progress & rewards
    var coinsEarned: Int = 0
    var gemsEarned: Int = 0
    var xpEarned: Int = 0
    var kills: Int = 0
    var bossKills: Int = 0
    var timeLeft: Float = when {
        isClanWar -> clanWarDurationSec.coerceIn(60, 900).toFloat()
        gameMode == GameMode.SINGLE_PLAYER -> 999f
        else -> 90f
    }
    var worldTime: Float = 0f
    var respawnsCount: Int = 0
    var isGameOver: Boolean = false
    var isVictory: Boolean = false
    var mmrDelta: Int = 0

    // Cooldowns
    var power1Cd: Float = 0f
    var power2Cd: Float = 0f
    private var attackHitCd: Float = 0f
    private var venomTickAccum: Float = 0f
    private val isPurpleVenomShark: Boolean get() = sharkSpec.id == "hammer_purple_venom"

    // Entities
    val fauna = mutableListOf<FaunaEntity>()
    private val pendingFaunaRespawns = mutableListOf<FaunaEntity>()
    val rivals = mutableListOf<RivalShark>()
    val bosses = mutableListOf<LiveBoss>()
    val projectiles = mutableListOf<Projectile>()
    val particles = mutableListOf<Particle>()
    val floatTexts = mutableListOf<FloatingText>()
    val killFeed = mutableListOf<KillFeedEntry>()
    var nextKillFeedId = 1
    private var lastAttackerName: String = "Tiburón Rival"

    // Rare Gem Fish spawns every 5 minutes (300s) and grants exactly +10 gems
    var gemFishTimer: Float = 300f

    var staffConfig: StaffModeConfig = StaffModeConfig()
    val isOnlineMode: Boolean get() = gameMode != GameMode.SINGLE_PLAYER
    private val spawnedBossIdBase = 100

    private var nextId = 1
    private val maxParticles = when (graphicsQuality) {
        "BAJA" -> 50
        "MEDIA" -> 110
        else -> 180
    }

    init {
        populateFauna()
        populateRivals()
        populateBosses()
        oceanEnv.seedForBounds(lockedBiome.startX + 800f, isSingleBiome = !isEndlessOcean)
        if (sharkSpec.isAncientMegalodon) {
            oceanEnv.triggerMegalodonEntrance()
            sound.playRoar()
        }
        sound.setBiome(startBiomeId)
    }

    private fun spawnGemFish() {
        val sx = wrapX(playerX + 750f + Random.nextFloat() * 650f)
        val sy = 250f + Random.nextFloat() * 520f
        fauna.add(
            FaunaEntity(
                id = nextId++,
                kind = FaunaKind.GEM_FISH,
                x = sx,
                y = sy,
                vx = (if (Random.nextBoolean()) 1f else -1f) * 85f,
                vy = 0f,
                hp = 30f,
                maxHp = 30f,
                coinValue = 0,
                xpValue = 60,
                size = 28f,
                color = Color(0xFF00E5FF),
                phase = Random.nextFloat() * 6f
            )
        )
        spawnFloatText(playerX, playerY - 90f, "💎 ¡PEZ DE GEMAS EN EL MAPA! (+10)", Color(0xFF80FFFF))
        sound.playLevelUp()
    }

    private fun populateFauna() {
        val fishPalette = listOf(Color(0xFFFFD54F), Color(0xFFFF7043), Color(0xFF4FC3F7), Color(0xFF69F0AE), Color(0xFFFF80AB))
        val density = when (graphicsQuality) {
            "BAJA" -> 0.65f
            "MEDIA" -> 0.85f
            else -> 1f
        }
        repeat((95 * density).toInt()) {
            fauna.add(
                FaunaEntity(
                    id = nextId++,
                    kind = FaunaKind.FISH,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = 90f + Random.nextFloat() * 1400f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * (60f + Random.nextFloat() * 70f),
                    vy = 0f,
                    hp = 20f, maxHp = 20f,
                    coinValue = 45, xpValue = 28,
                    size = 16f + Random.nextFloat() * 14f,
                    color = fishPalette.random(),
                    phase = Random.nextFloat() * 6f
                )
            )
        }
        repeat((18 * density).toInt()) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.TURTLE,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = 280f + Random.nextFloat() * 800f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 35f, vy = 0f,
                    hp = 55f, maxHp = 55f, coinValue = 120, xpValue = 55,
                    size = 34f, color = Color(0xFF4CAF50), phase = Random.nextFloat() * 6f
                )
            )
        }
        repeat((20 * density).toInt()) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.CRAB,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = GameCatalog.WORLD_HEIGHT - 85f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 28f, vy = 0f,
                    hp = 35f, maxHp = 35f, coinValue = 90, xpValue = 45,
                    size = 24f, color = Color(0xFFE53935), phase = Random.nextFloat() * 6f
                )
            )
        }
        repeat(24) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.BIRD,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = -110f - Random.nextFloat() * 240f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * (80f + Random.nextFloat() * 60f), vy = 0f,
                    hp = 25f, maxHp = 25f, coinValue = 130, xpValue = 65,
                    size = 20f, color = Color(0xFFF5F5F5), phase = Random.nextFloat() * 6f
                )
            )
        }
        repeat(10) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.DOLPHIN,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = 140f + Random.nextFloat() * 260f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 140f, vy = 0f,
                    hp = 90f, maxHp = 90f, coinValue = 220, xpValue = 110,
                    size = 46f, color = Color(0xFF78909C), phase = Random.nextFloat() * 6f
                )
            )
        }
        repeat(6) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.WHALE,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = 950f + Random.nextFloat() * 600f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 42f, vy = 0f,
                    hp = 380f, maxHp = 380f, coinValue = 750, xpValue = 280,
                    size = 110f, color = Color(0xFF263238), phase = Random.nextFloat() * 6f
                )
            )
        }
        repeat(18) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.HUMAN,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = 26f + Random.nextFloat() * 90f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 32f, vy = 0f,
                    hp = 40f, maxHp = 40f, coinValue = 180, xpValue = 90,
                    size = 22f, color = Color(0xFFFFCC80), phase = Random.nextFloat() * 6f
                )
            )
        }
        repeat(14) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.DIVER,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = 260f + Random.nextFloat() * 700f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 45f, vy = 0f,
                    hp = 85f, maxHp = 85f, coinValue = 280, xpValue = 135,
                    size = 26f, color = Color(0xFFFFAB00), phase = Random.nextFloat() * 6f,
                    attackCooldown = 2.5f + Random.nextFloat() * 2f
                )
            )
        }
        repeat(9) {
            fauna.add(
                FaunaEntity(
                    id = nextId++, kind = FaunaKind.FISHERMAN_BOAT,
                    x = Random.nextFloat() * GameCatalog.WORLD_WIDTH,
                    y = -18f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 24f, vy = 0f,
                    hp = 180f, maxHp = 180f, coinValue = 420, xpValue = 180,
                    size = 90f, color = Color(0xFF795548), phase = Random.nextFloat() * 6f,
                    attackCooldown = 2.8f + Random.nextFloat() * 2f
                )
            )
        }
    }

    private fun populateRivals() {
        // ONLINE / RANKED rooms must show ONLY real synced players — zero AI bots!
        if (gameMode != GameMode.SINGLE_PLAYER) {
            return
        }
        val baseNames = listOf(
            "Bot_Marea", "Bot_Colmillo", "Bot_Abismo", "Bot_Coral", "Bot_Hielo",
            "Bot_Fuego", "Bot_Titan", "Bot_Onda", "Bot_Sombra", "Bot_Rayo",
            "Bot_Krak", "Bot_Levi", "Bot_Neptuno", "Bot_Oro", "Bot_Vortex",
            "Bot_Alpha", "Bot_Apex", "Bot_Furia"
        )
        val rivalCount = (roomMaxPlayers - 1).coerceIn(1, baseNames.size)
        val names = baseNames.take(rivalCount)
        val pool = GameCatalog.sharks.filterNot { it.isGod || it.staffOnly }.map { it.id }
        names.forEachIndexed { idx, name ->
            val sid = pool[(idx + 1) % pool.size]
            val spec = GameCatalog.sharkById(sid)
            val spawnX = wrapX(playerX + (idx + 1) * 1450f)
            val spawnY = 220f + Random.nextFloat() * 1050f
            rivals.add(
                RivalShark(
                    id = idx + 1000,
                    name = name,
                    sharkId = sid,
                    level = (account.level + (idx % 5) - 2).coerceAtLeast(1),
                    x = spawnX,
                    y = spawnY,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * 110f,
                    vy = 0f,
                    angle = if (Random.nextBoolean()) 0f else PI.toFloat(),
                    hp = spec.baseHealth * 0.85f,
                    maxHp = spec.baseHealth * 0.85f,
                    phase = Random.nextFloat() * 6f,
                    wanderX = wrapX(spawnX + (Random.nextFloat() - 0.5f) * 2600f),
                    wanderY = 120f + Random.nextFloat() * 1250f,
                    aiTimer = 1.5f + Random.nextFloat() * 4f,
                    aiMode = if (idx % 3 == 0) "HUNT_PREY" else "WANDER",
                    powerCooldown = 2.5f + Random.nextFloat() * 4.5f,
                    isRemotePlayer = false
                )
            )
        }
    }

    fun syncRemotePlayers(remotePlayers: List<com.example.firebase.CloudRoomPlayer>, selfUid: String?) {
        if (!isOnlineMode) return
        val others = remotePlayers.filter { it.playerUid.isNotBlank() && it.playerUid != selfUid }
        val activeUids = others.map { it.playerUid }.toSet()
        // Remove real players who left the room (keep any Staff-spawned enemies if manually spawned)
        rivals.removeAll { it.isRemotePlayer && it.remoteUid !in activeUids }
        others.forEach { rp ->
            val existing = rivals.find { it.isRemotePlayer && it.remoteUid == rp.playerUid }
            val rx = wrapX(rp.posX.toFloat())
            val ry = rp.posY.toFloat().coerceIn(GameCatalog.SKY_MIN_Y + 20f, GameCatalog.WORLD_HEIGHT - 80f)
            if (existing != null) {
                existing.x = rx
                existing.y = ry
                existing.angle = rp.angleRad.toFloat()
                existing.hp = rp.hp.toFloat().coerceAtLeast(1f)
                existing.role = rp.role
                existing.customTag = rp.customTag
            } else {
                val safeMaxHp = rp.maxHp.toFloat().coerceAtLeast(100f)
                rivals.add(
                    RivalShark(
                        id = 5000 + rp.playerUid.hashCode().and(0x7FFF),
                        name = rp.displayName.ifBlank { "Jugador" },
                        sharkId = rp.sharkId.ifBlank { "normal" },
                        level = 1,
                        x = rx,
                        y = ry,
                        vx = 0f,
                        vy = 0f,
                        angle = rp.angleRad.toFloat(),
                        hp = rp.hp.toFloat().coerceIn(1f, safeMaxHp),
                        maxHp = safeMaxHp,
                        isRemotePlayer = true,
                        remoteUid = rp.playerUid,
                        role = rp.role,
                        customTag = rp.customTag
                    )
                )
            }
        }
    }

    // --- STAFF / GM / CREADOR LIVE TOOLS ---
    fun spawnBossNow(bossLabel: String, count: Int) {
        val bossId = when {
            bossLabel.contains("Soberano", ignoreCase = true) || bossLabel.contains("Sovereign", ignoreCase = true) -> "boss_sovereign"
            bossLabel.contains("Kraken", ignoreCase = true) -> "boss_kraken"
            bossLabel.contains("Megalod", ignoreCase = true) -> "boss_megalodon"
            else -> "boss_lava_leviathan" // Tiburón Rey
        }
        val spec = GameCatalog.bossById(bossId)
        val clamped = count.coerceIn(1, 5)
        repeat(clamped) { i ->
            val ox = cos(playerAngle) * (260f + i * 110f)
            val oy = (Random.nextFloat() - 0.5f) * 140f
            bosses.add(
                LiveBoss(
                    bossId = bossId,
                    x = wrapX(playerX + ox),
                    y = (playerY + oy).coerceIn(180f, GameCatalog.WORLD_HEIGHT - 220f),
                    vx = 60f,
                    vy = 0f,
                    hp = spec.maxHp,
                    maxHp = spec.maxHp,
                    alive = true
                )
            )
        }
        sound.playRoar()
        screenShake = max(screenShake, 16f)
        spawnRing(playerX, playerY, Color(0xFFFF1744), 280f)
        spawnFloatText(playerX, playerY - 70f, "☠ ${clamped}× $bossLabel!", Color(0xFFFF5252))
    }

    fun spawnEnemiesNow(count: Int = 3) {
        val pool = GameCatalog.sharks.filterNot { it.isGod || it.staffOnly }.map { it.id }
        repeat(count.coerceIn(1, 8)) { idx ->
            val sid = pool.random()
            val spec = GameCatalog.sharkById(sid)
            val spawnX = wrapX(playerX + cos(playerAngle) * 280f + (Random.nextFloat() - 0.5f) * 320f)
            val spawnY = (playerY + (Random.nextFloat() - 0.5f) * 220f).coerceIn(140f, GameCatalog.WORLD_HEIGHT - 160f)
            rivals.add(
                RivalShark(
                    id = 8000 + nextId++,
                    name = "Enemigo_${idx + 1}",
                    sharkId = sid,
                    level = (account.level + idx).coerceAtLeast(1),
                    x = spawnX,
                    y = spawnY,
                    vx = -cos(playerAngle) * 90f,
                    vy = 0f,
                    angle = playerAngle + PI.toFloat(),
                    hp = spec.baseHealth * 0.9f,
                    maxHp = spec.baseHealth * 0.9f,
                    isRemotePlayer = false
                )
            )
        }
        spawnFloatText(playerX, playerY - 60f, "⚔ +$count ENEMIGOS", Color(0xFFFF9100))
        sound.playRoar()
    }

    fun spawnItemsNow(count: Int = 10) {
        val palette = listOf(Color(0xFFFFD54F), Color(0xFF00E676), Color(0xFF40C4FF), Color(0xFFFF80AB))
        repeat(count.coerceIn(1, 20)) {
            fauna.add(
                FaunaEntity(
                    id = nextId++,
                    kind = FaunaKind.FISH,
                    x = wrapX(playerX + cos(playerAngle) * 160f + (Random.nextFloat() - 0.5f) * 280f),
                    y = (playerY + (Random.nextFloat() - 0.5f) * 200f).coerceIn(80f, GameCatalog.WORLD_HEIGHT - 140f),
                    vx = (Random.nextFloat() - 0.5f) * 60f,
                    vy = 0f,
                    hp = 10f,
                    maxHp = 10f,
                    coinValue = 120,
                    xpValue = 60,
                    size = 22f,
                    color = palette.random(),
                    phase = Random.nextFloat() * 6f
                )
            )
        }
        spawnBurst(playerX + cos(playerAngle) * 120f, playerY, Color(0xFF00E676), 18, 220f, "SPARK")
        spawnFloatText(playerX, playerY - 60f, "🎁 +$count ITEMS", Color(0xFF69F0AE))
        sound.playCoin()
    }

    fun teleportRandom() {
        val biome = GameCatalog.biomes.random()
        playerX = wrapX((biome.startX + biome.endX) / 2f)
        playerY = 420f
        vx = 0f
        vy = 0f
        spawnRing(playerX, playerY, Color(0xFF00E5FF), 220f)
        spawnFloatText(playerX, playerY - 60f, "✦ ${biome.nameEs}", Color(0xFF40C4FF))
        sound.playSplash()
    }

    fun teleportToPlayer() {
        val target = rivals.firstOrNull { it.isRemotePlayer } ?: rivals.firstOrNull()
        if (target != null) {
            playerX = wrapX(target.x - 140f)
            playerY = target.y
            vx = 0f
            vy = 0f
            spawnRing(playerX, playerY, Color(0xFF00E5FF), 190f)
            spawnFloatText(playerX, playerY - 60f, "➔ ${target.name}", Color(0xFF00E5FF))
            sound.playSplash()
        } else {
            spawnFloatText(playerX, playerY - 60f, "Sin jugadores cerca", Color(0xFFFFD54F))
        }
    }

    fun bringPlayerHere() {
        val target = rivals.firstOrNull { it.isRemotePlayer } ?: rivals.firstOrNull()
        if (target != null) {
            target.x = wrapX(playerX + cos(playerAngle) * 160f)
            target.y = playerY
            spawnRing(target.x, target.y, Color(0xFFE040FB), 160f)
            spawnFloatText(playerX, playerY - 60f, "🧲 ${target.name} traído", Color(0xFFE040FB))
            sound.playPower("sonic_roar")
        } else {
            spawnFloatText(playerX, playerY - 60f, "Sin jugadores cerca", Color(0xFFFFD54F))
        }
    }

    fun healAll() {
        hp = maxHp
        rivals.forEach { it.hp = it.maxHp }
        spawnRing(playerX, playerY, Color(0xFF00E676), 240f)
        spawnFloatText(playerX, playerY - 60f, "💚 CURACIÓN TOTAL", Color(0xFF69F0AE))
        sound.playLevelUp()
    }

    fun revivePlayer() {
        isGameOver = false
        isVictory = false
        hp = maxHp
        shieldTimer = max(shieldTimer, 4f)
        spawnRing(playerX, playerY, Color(0xFFFF4081), 240f)
        spawnFloatText(playerX, playerY - 60f, "↺ REVIVIDO", Color(0xFFFF80AB))
        sound.playLevelUp()
    }

    fun clearMap() {
        val removedBots = rivals.count { !it.isRemotePlayer }
        rivals.removeAll { !it.isRemotePlayer }
        projectiles.clear()
        bosses.forEach {
            it.alive = false
            it.respawnTimer = 180f
        }
        spawnRing(playerX, playerY, Color(0xFFB388FF), 320f)
        spawnFloatText(playerX, playerY - 60f, "🧹 MAPA LIMPIO ($removedBots bots)", Color(0xFFE0B0FF))
        sound.playSplash()
    }

    private fun populateBosses() {
        GameCatalog.bosses.forEach { b ->
            bosses.add(
                LiveBoss(
                    bossId = b.id,
                    x = b.homeX,
                    y = b.homeY,
                    vx = 55f,
                    vy = 0f,
                    hp = b.maxHp,
                    maxHp = b.maxHp,
                    alive = true
                )
            )
        }
    }

    private fun effectiveCooldown(power: SpecialPower): Float =
        if (sharkSpec.isGod) power.cooldownSec * 0.45f else power.cooldownSec

    fun triggerBite() {
        if (isGameOver) return
        biteTimer = 0.35f
        sound.playBite()
        val lunge = if (sharkSpec.isGod) 260f else 140f
        vx += cos(playerAngle) * lunge
        vy += sin(playerAngle) * lunge
        val rangeMult = if (sharkSpec.isGod) 1.35f else 1f
        val dmgMult = if (sharkSpec.isGod) 1.85f else 1.2f
        val isVenomHit = sharkSpec.isGod || isPurpleVenomShark
        applyBiteDamage(range = 135f * sharkSpec.scale * rangeMult, mult = dmgMult, venom = isVenomHit)
        if (sharkSpec.isGod || isPurpleVenomShark) {
            if (sharkSpec.isGod) hp = min(maxHp, hp + maxHp * 0.04f)
            val fxColor = if (isPurpleVenomShark) Color(0xFFBB33FF) else sharkSpec.accentColor
            spawnRing(playerX + cos(playerAngle) * 75f, playerY + sin(playerAngle) * 75f, fxColor, 105f)
            if (isPurpleVenomShark) {
                spawnBurst(playerX + cos(playerAngle) * 75f, playerY + sin(playerAngle) * 75f, Color(0xFFEA80FC), 10, 175f, "NEON_DROP")
            }
        }
    }

    fun triggerJump() {
        if (isGameOver) return
        if (playerY > -40f) {
            vy = if (sharkSpec.isGod) -760f else -660f
            dashTimer = if (sharkSpec.isGod) 0.55f else 0.35f
            sound.playSplash()
            spawnBurst(playerX, 0f, if (sharkSpec.isGod) sharkSpec.accentColor else Color(0xFFE0F7FA), 18, 260f)
        }
    }

    fun triggerPower(slot: Int) {
        if (isGameOver) return
        val power = if (slot == 1) sharkSpec.primaryPower else sharkSpec.secondaryPower
        if (slot == 1 && power1Cd > 0f) return
        if (slot == 2 && power2Cd > 0f) return

        val cd = effectiveCooldown(power)
        if (slot == 1) power1Cd = cd else power2Cd = cd
        sound.playPower(power.id)
        val god = sharkSpec.isGod
        screenShake = max(screenShake, if (god) 18f else 8f)

        when (power) {
            SpecialPower.DASH -> {
                dashTimer = if (god) 1.25f else 0.65f
                val boost = if (god) 860f else 520f
                vx += cos(playerAngle) * boost
                vy += sin(playerAngle) * boost
                spawnRing(playerX, playerY, if (god) sharkSpec.accentColor else power.accent, if (god) 340f else 190f)
                spawnRing(playerX, playerY, Color.White, if (god) 220f else 115f)
                spawnBurst(playerX, playerY, if (god) sharkSpec.accentColor else power.accent, if (god) 34 else 22, if (god) 380f else 260f, "SPARK")
                if (god) {
                    applyAreaDamage(360f, damageStat * 2.4f, knockback = 520f)
                }
            }
            SpecialPower.SUPER_BITE -> {
                biteTimer = if (god) 0.72f else 0.55f
                dashTimer = if (god) 0.65f else 0.4f
                vx += cos(playerAngle) * (if (god) 540f else 320f)
                vy += sin(playerAngle) * (if (god) 540f else 320f)
                applyBiteDamage(range = (if (god) 360f else 200f) * sharkSpec.scale, mult = if (god) 4.4f else 2.6f, venom = god || isPurpleVenomShark)
                val fxColor = if (isPurpleVenomShark) Color(0xFFBB33FF) else if (god) sharkSpec.accentColor else power.accent
                val bx = playerX + cos(playerAngle) * 65f
                val by = playerY + sin(playerAngle) * 65f
                spawnRing(bx, by, fxColor, if (god) 265f else 145f)
                spawnRing(bx, by, Color.White, if (god) 150f else 88f)
                spawnBurst(bx, by, if (god) Color.White else fxColor, if (god) 26 else 18, 320f, "BOLT")
                if (god) {
                    hp = min(maxHp, hp + maxHp * 0.16f)
                    applyAreaDamage(380f, damageStat * 2.2f, knockback = 420f)
                }
            }
            SpecialPower.TAIL_SLAM -> {
                val r = if (god) 540f else 260f
                val fxColor = if (god) sharkSpec.accentColor else power.accent
                spawnRing(playerX, playerY, fxColor, if (god) 480f else 260f)
                spawnRing(playerX, playerY, Color.White, if (god) 340f else 170f)
                spawnRing(playerX, playerY, power.accent, if (god) 210f else 105f)
                spawnBurst(playerX, playerY, fxColor, if (god) 34 else 22, 360f, "SPARK")
                applyAreaDamage(r, damageStat * (if (god) 3.8f else 2.1f), knockback = if (god) 640f else 360f)
            }
            SpecialPower.SONIC_ROAR -> {
                val r = if (god) 680f else 340f
                val isAbyss = sharkSpec.id == "kraken_abyss_king"
                val ringOuter = if (isAbyss) Color(0xFFD500F9) else if (god) sharkSpec.accentColor else power.accent
                val ringMid = if (isAbyss) Color(0xFF00E5FF) else Color.White
                spawnRing(playerX, playerY, ringOuter, if (god) 580f else 350f)
                spawnRing(playerX, playerY, ringMid, if (god) 420f else 245f)
                spawnRing(playerX, playerY, Color.White, if (god) 260f else 150f)
                spawnBurst(playerX, playerY, ringMid, if (god) 32 else 24, 360f, "BOLT")
                if (isAbyss) spawnBurst(playerX, playerY, Color(0xFFAA00FF), 22, 290f, "NEON_DROP")
                applyAreaDamage(r, damageStat * (if (god) 3.5f else 1.9f), knockback = if (god) 680f else 420f, freeze = god)
            }
            SpecialPower.ICE_FREEZE -> {
                val r = if (god) 700f else 340f
                val fxOuter = if (god) sharkSpec.accentColor else Color(0xFF00E5FF)
                spawnRing(playerX, playerY, fxOuter, if (god) 600f else 370f)
                spawnRing(playerX, playerY, Color(0xFF80E5FF), if (god) 430f else 250f)
                spawnRing(playerX, playerY, Color(0xFFE0FFFF), if (god) 260f else 145f)
                spawnBurst(playerX, playerY, Color(0xFFE0FFFF), if (god) 46 else 30, if (god) 430f else 330f, "BOLT")
                spawnBurst(playerX, playerY, Color(0xFF00B8D4), 18, 280f, "SPARK")
                applyAreaDamage(r, damageStat * (if (god) 3.1f else 1.5f), freeze = true)
            }
            SpecialPower.FIRE_BREATH -> {
                val spread = if (god) -4..4 else -2..2
                val isDemon = sharkSpec.id == "demon_hell_shark"
                val fireMain = if (isDemon) Color(0xFFFF1744) else if (god) sharkSpec.accentColor else Color(0xFFFF6D00)
                spawnRing(playerX + cos(playerAngle) * 55f, playerY + sin(playerAngle) * 55f, fireMain, if (god) 290f else 185f)
                spawnRing(playerX + cos(playerAngle) * 55f, playerY + sin(playerAngle) * 55f, Color(0xFFFFD600), if (god) 180f else 110f)
                for (i in spread) {
                    val a = playerAngle + i * (if (god) 0.12f else 0.14f)
                    projectiles.add(
                        Projectile(
                            x = playerX + cos(a) * 75f,
                            y = playerY + sin(a) * 75f,
                            vx = cos(a) * (if (god) 860f else 660f),
                            vy = sin(a) * (if (god) 860f else 660f),
                            damage = damageStat * (if (god) 2.5f else 1.35f),
                            fromPlayer = true,
                            color = fireMain,
                            life = if (god) 1.65f else 1.15f,
                            radius = if (god) 14f else 11f
                        )
                    )
                }
                spawnBurst(playerX + cos(playerAngle) * 55f, playerY + sin(playerAngle) * 55f, Color(0xFFFFAB00), if (god) 34 else 22, if (god) 340f else 240f, "SPARK")
                if (isDemon) spawnBurst(playerX + cos(playerAngle) * 55f, playerY + sin(playerAngle) * 55f, Color(0xFFFF1744), 20, 300f, "NEON_DROP")
            }
            SpecialPower.VENOM_BITE -> {
                venomBuffTimer = if (god || isPurpleVenomShark) 12f else 6f
                biteTimer = 0.55f
                val vOuter = if (isPurpleVenomShark) Color(0xFFAA00FF) else power.accent
                val vInner = if (isPurpleVenomShark) Color(0xFFEA80FC) else Color(0xFFCCFF90)
                applyBiteDamage(range = (if (god || isPurpleVenomShark) 360f else 190f) * sharkSpec.scale, mult = if (god) 3.6f else 1.9f, venom = true)
                spawnRing(playerX, playerY, vOuter, if (god || isPurpleVenomShark) 440f else 210f)
                spawnRing(playerX, playerY, vInner, if (god || isPurpleVenomShark) 270f else 125f)
                if (god || isPurpleVenomShark) {
                    applyAreaDamage(480f, damageStat * (if (god) 2.4f else 1.35f), knockback = 360f)
                }
                spawnBurst(playerX, playerY, vOuter, if (god || isPurpleVenomShark) 34 else 22, if (god || isPurpleVenomShark) 320f else 230f, "NEON_DROP")
                spawnBurst(playerX, playerY, vInner, 18, 250f, "BOLT")
            }
            SpecialPower.SHIELD -> {
                shieldTimer = if (god) 12.5f else 6.5f
                hp = min(maxHp, hp + maxHp * (if (god) 0.55f else 0.2f))
                val fxColor = if (god) sharkSpec.accentColor else power.accent
                spawnRing(playerX, playerY, fxColor, if (god) 340f else 190f)
                spawnRing(playerX, playerY, Color(0xFFB3FFFF), if (god) 210f else 115f)
                spawnBurst(playerX, playerY, Color(0xFFB3FFFF), 22, 240f, "BOLT")
                if (god) {
                    applyAreaDamage(420f, damageStat * 2.2f, knockback = 480f)
                }
            }
        }
    }

    private fun applyBiteDamage(range: Float, mult: Float, venom: Boolean = false) {
        val dmg = damageStat * mult
        val biteX = playerX + cos(playerAngle) * 65f
        val biteY = playerY + sin(playerAngle) * 65f
        val iter = fauna.iterator()
        while (iter.hasNext()) {
            val f = iter.next()
            if (wrapDist(biteX, biteY, f.x, f.y) < range + f.size) {
                f.hp -= dmg
                spawnFloatText(f.x, f.y - 20f, "-${dmg.toInt()}", Color(0xFFFFE082))
                if (f.hp <= 0f) {
                    onKillFauna(f)
                    iter.remove()
                }
            }
        }
        flushFaunaRespawns()
        rivals.forEach { r ->
            if (wrapDist(biteX, biteY, r.x, r.y) < range + 55f) {
                r.hp -= dmg
                if (venom || venomBuffTimer > 0f || isPurpleVenomShark) {
                    r.venomTimer = if (isPurpleVenomShark) 7.5f else 4.5f
                    if (isPurpleVenomShark) spawnBurst(r.x, r.y, Color(0xFFBB33FF), 10, 160f, "NEON_DROP")
                }
                spawnFloatText(r.x, r.y - 34f, "-${dmg.toInt()}", if (isPurpleVenomShark) Color(0xFFEA80FC) else Color(0xFFFF5252))
                if (r.hp <= 0f) onKillRival(r)
            }
        }
        bosses.forEach { b ->
            if (b.alive && wrapDist(biteX, biteY, b.x, b.y) < range + 125f) {
                b.hp -= dmg
                if (venom || venomBuffTimer > 0f || isPurpleVenomShark) {
                    b.venomTimer = if (isPurpleVenomShark) 7.5f else 4.5f
                    if (isPurpleVenomShark) spawnBurst(b.x, b.y, Color(0xFFBB33FF), 12, 180f, "NEON_DROP")
                }
                spawnFloatText(b.x, b.y - 60f, "-${dmg.toInt()}", if (isPurpleVenomShark) Color(0xFFEA80FC) else Color(0xFFFFC933))
                if (b.hp <= 0f) onKillBoss(b)
            }
        }
    }

    private fun applyAreaDamage(radius: Float, dmg: Float, knockback: Float = 0f, freeze: Boolean = false) {
        val iter = fauna.iterator()
        while (iter.hasNext()) {
            val f = iter.next()
            if (wrapDist(playerX, playerY, f.x, f.y) < radius) {
                f.hp -= dmg
                if (f.hp <= 0f) {
                    onKillFauna(f)
                    iter.remove()
                }
            }
        }
        flushFaunaRespawns()
        rivals.forEach { r ->
            val d = wrapDist(playerX, playerY, r.x, r.y)
            if (d < radius) {
                r.hp -= dmg
                if (freeze) r.freezeTimer = if (sharkSpec.isGod) 8.0f else 4.0f
                if (venomBuffTimer > 0f || isPurpleVenomShark) {
                    r.venomTimer = if (isPurpleVenomShark) 7.5f else 4.5f
                }
                if (knockback > 0f && d > 1f) {
                    val ang = atan2(r.y - playerY, signedWrapDx(playerX, r.x))
                    r.vx += cos(ang) * knockback
                    r.vy += sin(ang) * knockback
                }
                spawnFloatText(r.x, r.y - 30f, "-${dmg.toInt()}", if (isPurpleVenomShark) Color(0xFFEA80FC) else Color(0xFF80E5FF))
                if (r.hp <= 0f) onKillRival(r)
            }
        }
        bosses.forEach { b ->
            if (b.alive && wrapDist(playerX, playerY, b.x, b.y) < radius + 80f) {
                b.hp -= dmg
                if (venomBuffTimer > 0f || isPurpleVenomShark) {
                    b.venomTimer = if (isPurpleVenomShark) 7.5f else 4.5f
                }
                spawnFloatText(b.x, b.y - 70f, "-${dmg.toInt()}", if (isPurpleVenomShark) Color(0xFFEA80FC) else Color(0xFFFFC933))
                if (b.hp <= 0f) onKillBoss(b)
            }
        }
    }

    private fun onKillFauna(f: FaunaEntity) {
        if (f.kind == FaunaKind.GEM_FISH) {
            gemsEarned += 10
            xpEarned += f.xpValue
            hp = min(maxHp, hp + 40f)
            gemFishTimer = 300f
            screenShake = max(screenShake, 12f)
            sound.playLevelUp()
            spawnRing(f.x, f.y, Color(0xFF00E5FF), 240f)
            spawnBurst(f.x, f.y, Color(0xFFFFEA00), 24, 280f, "STAR")
            spawnFloatText(f.x, f.y - 24f, "+10 💎 ¡PEZ DE GEMAS!", Color(0xFF80FFFF))
            return
        }
        val bonus = when {
            sharkSpec.isGod -> 1.25f
            sharkSpec.id == "golden" -> 1.15f
            else -> 1f
        }
        val gain = (f.coinValue * 0.08f * bonus).toInt().coerceIn(1, 8)
        val xpGain = (f.xpValue * 0.25f).toInt().coerceAtLeast(1)
        coinsEarned += gain
        xpEarned += xpGain
        hp = min(maxHp, hp + f.maxHp * 0.22f + 5f)
        sound.playEat()
        spawnBurst(f.x, f.y, f.color, 10, 170f)
        spawnFloatText(f.x, f.y - 10f, "+$gain", Color(0xFFFFD54F))
        // Queue respawn so we NEVER mutate fauna list while iterating it!
        pendingFaunaRespawns.add(
            f.copy(
                id = nextId++,
                x = wrapX(playerX + GameCatalog.WORLD_WIDTH * 0.35f + Random.nextFloat() * 4000f),
                hp = f.maxHp
            )
        )
    }

    private fun flushFaunaRespawns() {
        if (pendingFaunaRespawns.isNotEmpty()) {
            fauna.addAll(pendingFaunaRespawns)
            pendingFaunaRespawns.clear()
        }
    }

    private fun onKillRival(r: RivalShark) {
        kills++
        val botCoins = 6
        coinsEarned += botCoins
        // Regular bots drop 0 gems — gems are premium/rare events!
        xpEarned += 18
        hp = min(maxHp, hp + maxHp * 0.25f)
        screenShake = max(screenShake, 10f)
        sound.playCoin()
        spawnNeonBloodSplash(r.x, r.y, count = 20, big = false)
        spawnFloatText(r.x, r.y - 42f, "KO! +$botCoins 🪙", Color(0xFFFFD600))
        val myName = account.displayName.ifBlank { account.username }
        pushKillFeed(
            killer = myName,
            victim = r.name,
            isPlayerKiller = true,
            isPlayerVictim = false,
            coinBonus = botCoins
        )
        // Respawn rival
        r.x = wrapX(playerX + 1800f + Random.nextFloat() * 3500f)
        r.y = 280f + Random.nextFloat() * 900f
        r.hp = r.maxHp
        r.freezeTimer = 0f
        r.venomTimer = 0f
    }

    private fun onKillBoss(b: LiveBoss) {
        b.alive = false
        b.respawnTimer = 45f
        val spec = GameCatalog.bossById(b.bossId)
        val bossCoins = (spec.rewardCoins * 0.08f).toInt().coerceIn(25, 120)
        val bossXp = (spec.rewardXp * 0.25f).toInt().coerceAtLeast(45)
        bossKills++
        coinsEarned += bossCoins
        xpEarned += bossXp
        screenShake = 18f
        sound.playLevelUp()
        spawnRing(b.x, b.y, spec.secondaryColor, 340f)
        spawnNeonBloodSplash(b.x, b.y, count = 30, big = true)
        spawnBurst(b.x, b.y, spec.secondaryColor, 26, 340f, "SPARK")
        spawnFloatText(b.x, b.y - 60f, "BOSS +$bossCoins 🪙", Color(0xFFFFD600))
        val myName = account.displayName.ifBlank { account.username }
        pushKillFeed(
            killer = myName,
            victim = spec.nameEs,
            isPlayerKiller = true,
            isPlayerVictim = false,
            isBoss = true,
            coinBonus = bossCoins
        )
    }

    fun step(rawDt: Float) {
        if (isGameOver) return
        val dt = rawDt.coerceIn(0f, 0.045f)
        worldTime += dt

        // Cooldowns
        power1Cd = (power1Cd - dt).coerceAtLeast(0f)
        power2Cd = (power2Cd - dt).coerceAtLeast(0f)
        biteTimer = (biteTimer - dt).coerceAtLeast(0f)
        shieldTimer = (shieldTimer - dt).coerceAtLeast(0f)
        dashTimer = (dashTimer - dt).coerceAtLeast(0f)
        venomBuffTimer = (venomBuffTimer - dt).coerceAtLeast(0f)
        attackHitCd = (attackHitCd - dt).coerceAtLeast(0f)
        venomTickAccum += dt
        val doVenomTick = venomTickAccum >= 0.65f
        if (doVenomTick) venomTickAccum = 0f
        screenShake = (screenShake - dt * 28f).coerceAtLeast(0f)

        // Rare Gem Fish 5-minute countdown spawner
        val hasGemFish = fauna.any { it.kind == FaunaKind.GEM_FISH }
        if (!hasGemFish) {
            gemFishTimer = (gemFishTimer - dt).coerceAtLeast(0f)
            if (gemFishTimer <= 0f) {
                spawnGemFish()
            }
        }

        // Ranked / Multi timer
        if (gameMode != GameMode.SINGLE_PLAYER) {
            timeLeft -= dt
            if (timeLeft <= 0f) {
                finishMatch(victory = kills >= 2 || coinsEarned >= 600)
                return
            }
        }

        // Player movement physics (water vs air breach!)
        val inWater = playerY >= GameCatalog.SURFACE_Y
        if (inWater != wasInWater) {
            sound.playSplash()
            spawnBurst(playerX, 0f, Color(0xFFE0F7FA), 14, 210f)
            wasInWater = inWater
        }

        val speedMult = (if (dashTimer > 0f) 1.75f else 1f) * (if (staffConfig.flyMode) 1.45f else 1f) * sensitivity.coerceIn(0.6f, 1.8f)
        val prevPlayerAngle = playerAngle
        if (inWater || staffConfig.flyMode) {
            val mag = hypot(joyX, joyY)
            if (mag > 0.08f) {
                val tx = (joyX / max(1f, mag)) * maxSpeed * speedMult
                val ty = (joyY / max(1f, mag)) * maxSpeed * speedMult
                vx += (tx - vx) * min(1f, dt * 6.5f)
                vy += (ty - vy) * min(1f, dt * 6.5f)
            } else {
                // Smooth ocean drift
                vx *= (1f - dt * 2.2f).coerceAtLeast(0f)
                vy *= (1f - dt * 2.6f).coerceAtLeast(0f)
            }
            // Auto gentle forward cruise if velocity tiny
            if (hypot(vx, vy) > 25f) {
                val targetAngle = atan2(vy, vx)
                playerAngle = lerpAngle(playerAngle, targetAngle, dt * 9f)
            }
        } else {
            // Above water gravity & majestic breach arc
            vy += 1280f * dt
            playerAngle = lerpAngle(playerAngle, atan2(vy, vx), dt * 6f)
        }
        var dAng = playerAngle - prevPlayerAngle
        while (dAng > PI.toFloat()) dAng -= (2f * PI.toFloat())
        while (dAng < -PI.toFloat()) dAng += (2f * PI.toFloat())
        val rawTurn = (dAng / dt.coerceAtLeast(0.008f)).coerceIn(-4f, 4f) / 3f
        playerTurnRate += (rawTurn - playerTurnRate) * min(1f, dt * 10f)

        if (isClanWar) {
            val nextX = playerX + vx * dt
            if (nextX < arenaMinX) {
                playerX = arenaMinX
                vx = kotlin.math.abs(vx) * 0.45f
            } else if (nextX > arenaMaxX) {
                playerX = arenaMaxX
                vx = -kotlin.math.abs(vx) * 0.45f
            } else {
                playerX = nextX
            }
        } else {
            playerX = wrapX(playerX + vx * dt)
        }
        playerY = (playerY + vy * dt).coerceIn(GameCatalog.SKY_MIN_Y, GameCatalog.WORLD_HEIGHT - 70f)

        // Dynamic Ocean Evolution environment step (weather, day/night, currents, whirlpools, volcanoes, caves, barrels, jellyfish)
        oceanEnv.step(
            dt = dt,
            time = worldTime,
            playerX = playerX,
            playerY = playerY,
            playerBiting = biteTimer > 0f || dashTimer > 0f,
            playerMutationId = mutationSpec.id,
            onForcePlayer = { fx, fy ->
                vx += fx * dt * 2.1f
                vy += fy * dt * 2.1f
            },
            onDamagePlayer = { dmg, label ->
                if (shieldTimer <= 0f && !staffConfig.godMode) {
                    hp = (hp - dmg).coerceAtLeast(0f)
                    if (label != "Lava") {
                        spawnFloatText(playerX, playerY - 46f, "$label -${dmg.toInt()}", Color(0xFFEA80FC))
                    }
                    if (hp <= 0f && !isGameOver) {
                        finishMatch(victory = false)
                    }
                }
            },
            onReward = { c, g, xp, label ->
                coinsEarned += c
                gemsEarned += g
                xpEarned += xp
                sound.playCoin()
                spawnFloatText(playerX, playerY - 56f, label, Color(0xFFFFD54F))
            },
            onTeleportPlayer = { nx, ny ->
                playerX = wrapX(nx)
                playerY = ny.coerceIn(GameCatalog.SURFACE_Y + 80f, GameCatalog.WORLD_HEIGHT - 140f)
                screenShake = 14f
                sound.playSplash()
                spawnBurst(playerX, playerY, Color(0xFFEA80FC), 22, 260f)
                spawnFloatText(playerX, playerY - 62f, "🌀 ¡TELETRANSPORTADO!", Color(0xFFEA80FC))
            },
            onHealPlayer = { amount ->
                if (hp < maxHp) {
                    hp = (hp + amount).coerceAtMost(maxHp)
                    spawnFloatText(playerX, playerY - 48f, "🫧 +${amount.toInt()} HP", Color(0xFF69F0AE))
                }
            },
            onTriggerHunterAlert = { beachX ->
                sound.playHit()
                screenShake = 9f
                // Spawn 2 armed Hunter Boats + 2 Divers near the beach!
                for (i in 0 until 2) {
                    val side = if (i == 0) -1f else 1f
                    fauna.add(
                        FaunaEntity(
                            id = nextId++,
                            kind = FaunaKind.FISHERMAN_BOAT,
                            x = wrapX(beachX + side * (260f + i * 110f)),
                            y = GameCatalog.SURFACE_Y + 8f,
                            vx = -side * 95f,
                            vy = 0f,
                            hp = 160f,
                            maxHp = 160f,
                            coinValue = 22,
                            xpValue = 35,
                            size = 44f,
                            color = Color(0xFFFF5252),
                            attackCooldown = 1.2f
                        )
                    )
                    fauna.add(
                        FaunaEntity(
                            id = nextId++,
                            kind = FaunaKind.DIVER,
                            x = wrapX(beachX + side * (160f + i * 90f)),
                            y = GameCatalog.SURFACE_Y + 115f + i * 65f,
                            vx = -side * 65f,
                            vy = 0f,
                            hp = 110f,
                            maxHp = 110f,
                            coinValue = 16,
                            xpValue = 28,
                            size = 30f,
                            color = Color(0xFF00E5FF),
                            attackCooldown = 1.4f
                        )
                    )
                }
            }
        )

        val currentSpeed = hypot(vx, vy)
        swimPhase += dt * (4.5f + currentSpeed * 0.022f)

        // Keep biome ambient audio locked to the selected biome or dynamically track in Endless Ocean
        sound.setBiome(if (isEndlessOcean) GameCatalog.biomeAt(playerX).id else lockedBiome.id)

        // Rich Trail particles matching equipped trail (Common, Rare, Legendary, Mythic, OP & Emoji!)
        val trailSpec = TrailRenderer.styleFor(account.selectedTrailId)
        val spawnChance = ((if (dashTimer > 0f) 0.92f else 0.56f) * trailSpec.intensity.coerceAtMost(1.55f)).coerceAtMost(0.98f)
        if (inWater && Random.nextFloat() < spawnChance) {
            val tailX = playerX - cos(playerAngle) * 76f * sharkSpec.scale
            val tailY = playerY - sin(playerAngle) * 76f * sharkSpec.scale
            val jitterX = tailX + (Random.nextFloat() - 0.5f) * 28f * sharkSpec.scale
            val jitterY = tailY + (Random.nextFloat() - 0.5f) * 22f * sharkSpec.scale
            val backVx = -cos(playerAngle) * (40f + Random.nextFloat() * 55f)
            val backVy = -sin(playerAngle) * (40f + Random.nextFloat() * 55f) - 22f
            val pickCol = when (Random.nextInt(3)) {
                0 -> trailSpec.primary
                1 -> trailSpec.secondary
                else -> trailSpec.tertiary
            }
            val sizeBoost = if (dashTimer > 0f) 1.35f else 1f
            when (trailSpec.kind) {
                "BUBBLE" -> addParticle(
                    Particle(jitterX, jitterY, backVx * 0.5f, backVy - 28f, (5.5f + Random.nextFloat() * 4f) * sizeBoost, pickCol, 0.78f, 0.78f, effectType = "BUBBLE_RING")
                )
                "FIRE" -> addParticle(
                    Particle(jitterX, jitterY, backVx, backVy - 20f, (7.5f + Random.nextFloat() * 5f) * sizeBoost, pickCol, 0.62f, 0.62f, effectType = "FLAME", angle = playerAngle + PI.toFloat())
                )
                "ICE" -> addParticle(
                    Particle(jitterX, jitterY, backVx * 0.7f, backVy, (6.5f + Random.nextFloat() * 4.5f) * sizeBoost, pickCol, 0.78f, 0.78f, effectType = "CRYSTAL", angle = Random.nextFloat() * 6.28f)
                )
                "TOXIC" -> addParticle(
                    Particle(jitterX, jitterY, backVx * 0.6f, backVy - 16f, (6.5f + Random.nextFloat() * 4f) * sizeBoost, pickCol, 0.72f, 0.72f, effectType = "NEON_DROP", angle = playerAngle + PI.toFloat())
                )
                "ELECTRIC" -> addParticle(
                    Particle(jitterX, jitterY, backVx * 1.15f, backVy, (7f + Random.nextFloat() * 4.5f) * sizeBoost, pickCol, 0.48f, 0.48f, effectType = "SPARK", angle = playerAngle + PI.toFloat() + (Random.nextFloat() - 0.5f) * 0.9f)
                )
                "GOLD" -> addParticle(
                    Particle(jitterX, jitterY, backVx * 0.65f, backVy - 12f, (6.5f + Random.nextFloat() * 4f) * sizeBoost, pickCol, 0.85f, 0.85f, effectType = "STAR", angle = Random.nextFloat() * 6.28f)
                )
                "SAKURA" -> addParticle(
                    Particle(jitterX, jitterY, backVx * 0.45f, backVy - 10f, (6f + Random.nextFloat() * 3.5f) * sizeBoost, pickCol, 1.05f, 1.05f, effectType = "PETAL", angle = Random.nextFloat() * 6.28f)
                )
                "CYBER" -> {
                    val fx = if (Random.nextBoolean()) "SPARK" else "CRYSTAL"
                    addParticle(Particle(jitterX, jitterY, backVx, backVy, (6.5f + Random.nextFloat() * 4.5f) * sizeBoost, pickCol, 0.62f, 0.62f, effectType = fx, angle = playerAngle + PI.toFloat()))
                }
                "VOID" -> addParticle(
                    Particle(jitterX, jitterY, backVx * 0.5f, backVy, (7.5f + Random.nextFloat() * 4.5f) * sizeBoost, trailSpec.secondary, 0.8f, 0.8f, effectType = "VOID_ORB")
                )
                "GALAXY" -> {
                    val fx = if (Random.nextFloat() < 0.65f) "STAR" else "NEON_DROP"
                    addParticle(Particle(jitterX, jitterY, backVx * 0.6f, backVy, (7f + Random.nextFloat() * 5f) * sizeBoost, pickCol, 0.9f, 0.9f, effectType = fx, angle = Random.nextFloat() * 6.28f))
                }
                "INFERNO_OP" -> {
                    addParticle(Particle(jitterX, jitterY, backVx * 1.1f, backVy - 18f, (9.5f + Random.nextFloat() * 5.5f) * sizeBoost, pickCol, 0.68f, 0.68f, effectType = "FLAME", angle = playerAngle + PI.toFloat()))
                    val ringChance = if (dashTimer > 0f) 0.35f else 0.14f
                    if (Random.nextFloat() < ringChance) {
                        spawnRing(tailX, tailY, trailSpec.primary, 95f * sharkSpec.scale)
                    }
                }
                "OMEGA_OP" -> {
                    val fx = if (Random.nextFloat() < 0.6f) "STAR" else "SPARK"
                    addParticle(Particle(jitterX, jitterY, backVx * 0.85f, backVy, (9f + Random.nextFloat() * 5.5f) * sizeBoost, pickCol, 0.85f, 0.85f, effectType = fx, angle = Random.nextFloat() * 6.28f))
                    val ringChance = if (dashTimer > 0f) 0.38f else 0.16f
                    if (Random.nextFloat() < ringChance) {
                        spawnRing(tailX, tailY, pickCol, 110f * sharkSpec.scale)
                    }
                }
                "EMOJI" -> {
                    val emChance = if (dashTimer > 0f) 0.72f else 0.42f
                    if (trailSpec.emojis.isNotEmpty() && Random.nextFloat() < emChance) {
                        val em = trailSpec.emojis.random()
                        addParticle(
                            Particle(jitterX, jitterY, backVx * 0.55f, backVy - 24f, (24f + Random.nextFloat() * 10f) * sizeBoost, pickCol, 0.98f, 0.98f, effectType = "EMOJI", emoji = em)
                        )
                    }
                    if (Random.nextFloat() < 0.45f) {
                        addParticle(Particle(jitterX, jitterY, backVx * 0.45f, backVy, 5.5f * sizeBoost, pickCol, 0.65f, 0.65f, effectType = "STAR", angle = Random.nextFloat() * 6.28f))
                    }
                }
            }
        }

        // Bite contact eating while swimming
        val iter = fauna.iterator()
        while (iter.hasNext()) {
            val f = iter.next()
            f.phase += dt * 4f
            // Prey magnet booster
            if (hasMagnet && f.kind == FaunaKind.FISH) {
                val dx = signedWrapDx(f.x, playerX)
                val dy = playerY - f.y
                val d = hypot(dx, dy)
                if (d < 340f && d > 10f) {
                    f.x = wrapX(f.x + dx / d * 240f * dt)
                    f.y += dy / d * 240f * dt
                }
            }
            // Prey flee AI & organic schooling motion when shark approaches
            if (f.kind == FaunaKind.FISH || f.kind == FaunaKind.TURTLE) {
                val dx = signedWrapDx(playerX, f.x)
                val dy = f.y - playerY
                val d = hypot(dx, dy)
                if (d < 230f && d > 12f) {
                    val fleeSpeed = if (f.kind == FaunaKind.FISH) 175f else 92f
                    f.vx += ((dx / d) * fleeSpeed - f.vx) * (dt * 3.8f).coerceAtMost(1f)
                    f.vy += ((dy / d) * fleeSpeed * 0.65f - f.vy) * (dt * 3.8f).coerceAtMost(1f)
                } else {
                    f.vy *= (1f - dt * 2.2f).coerceAtLeast(0f)
                }
                f.y = (f.y + f.vy * dt).coerceIn(GameCatalog.SURFACE_Y + 45f, GameCatalog.WORLD_HEIGHT - 70f)
            }
            f.x = wrapX(f.x + f.vx * dt)
            if (f.kind == FaunaKind.DOLPHIN) {
                f.y += sin(f.phase * 0.6f) * 35f * dt
            }
            // Hostile NPCs attack player (unless player is hidden inside a Bubble Sanctuary Zone!)
            if ((f.kind == FaunaKind.DIVER || f.kind == FaunaKind.FISHERMAN_BOAT) &&
                !oceanEnv.isHiddenInBubbles &&
                wrapDist(playerX, playerY, f.x, f.y) < 520f
            ) {
                f.attackCooldown -= dt
                if (f.attackCooldown <= 0f) {
                    f.attackCooldown = if (f.kind == FaunaKind.DIVER) 3.0f else 3.4f
                    val dx = signedWrapDx(f.x, playerX)
                    val dy = playerY - f.y
                    val ang = atan2(dy, dx)
                    projectiles.add(
                        Projectile(
                            x = f.x, y = f.y + if (f.kind == FaunaKind.FISHERMAN_BOAT) 12f else 0f,
                            vx = cos(ang) * 380f, vy = sin(ang) * 380f,
                            damage = if (f.kind == FaunaKind.DIVER) 11f else 15f,
                            fromPlayer = false,
                            color = if (f.kind == FaunaKind.DIVER) Color(0xFF00E5FF) else Color(0xFFFFD54F),
                            life = 2.0f
                        )
                    )
                }
            }
            // Direct collision bite
            if (wrapDist(playerX, playerY, f.x, f.y) < 62f * sharkSpec.scale + f.size * 0.6f) {
                if (f.hp <= damageStat * 1.1f) {
                    biteTimer = 0.25f
                    onKillFauna(f)
                    iter.remove()
                } else if (attackHitCd <= 0f) {
                    attackHitCd = 0.3f
                    biteTimer = 0.28f
                    f.hp -= damageStat
                    sound.playBite()
                    spawnFloatText(f.x, f.y - 20f, "-${damageStat.toInt()}", Color(0xFFFFE082))
                    if (f.hp <= 0f) {
                        onKillFauna(f)
                        iter.remove()
                    }
                }
            }
        }
        flushFaunaRespawns()

        // Rival AI Sharks — real remote players stay synced without bot AI hijacking!
        rivals.forEach { r ->
            if (r.isRemotePlayer) {
                r.phase += dt * 4.8f
                r.biteTimer = (r.biteTimer - dt).coerceAtLeast(0f)
                return@forEach
            }
            val rSpec = GameCatalog.sharkById(r.sharkId)
            r.phase += dt * (4.6f + if (r.dashTimer > 0f) 4.2f else 0f)
            r.biteTimer = (r.biteTimer - dt).coerceAtLeast(0f)
            r.dashTimer = (r.dashTimer - dt).coerceAtLeast(0f)
            r.shieldTimer = (r.shieldTimer - dt).coerceAtLeast(0f)
            r.activePowerTimer = (r.activePowerTimer - dt).coerceAtLeast(0f)
            r.powerCooldown = (r.powerCooldown - dt).coerceAtLeast(0f)
            r.aiTimer -= dt

            if (r.venomTimer > 0f) {
                r.venomTimer -= dt
                val isPurple = isPurpleVenomShark
                val venomPerSec = when {
                    isPurple -> (damageStat * 0.08f).coerceAtLeast(160f)
                    sharkSpec.isGod -> 95f
                    else -> 24f
                }
                r.hp -= venomPerSec * dt
                val vCol = if (isPurple) Color(0xFFCC44FF) else Color(0xFF76FF03)
                if (Random.nextFloat() < if (isPurple) 0.36f else 0.22f) {
                    addParticle(Particle(r.x + (Random.nextFloat() - 0.5f) * 44f, r.y + (Random.nextFloat() - 0.5f) * 28f, (Random.nextFloat() - 0.5f) * 24f, -55f, if (isPurple) 6.5f else 5f, vCol, 0.55f, 0.55f, effectType = "NEON_DROP"))
                }
                if (doVenomTick) {
                    val tickDmg = (venomPerSec * 0.65f).toInt()
                    spawnFloatText(r.x + (Random.nextFloat() - 0.5f) * 24f, r.y - 44f, "-$tickDmg 🧪", if (isPurple) Color(0xFFEA80FC) else Color(0xFFCCFF90))
                }
                if (r.hp <= 0f) {
                    onKillRival(r)
                    return@forEach
                }
            }
            if (r.freezeTimer > 0f) {
                r.freezeTimer -= dt
                return@forEach
            }

            // Pick a fresh autonomous behavior every few seconds so bots move freely across the whole ocean!
            val distToPlayer = wrapDist(r.x, r.y, playerX, playerY)
            if (r.aiTimer <= 0f) {
                val roll = Random.nextFloat()
                r.aiTimer = 3.2f + Random.nextFloat() * 4.8f
                r.speedMult = 0.78f + Random.nextFloat() * 0.62f
                r.aiMode = when {
                    r.hp < r.maxHp * 0.30f && distToPlayer < 750f && roll < 0.65f -> "FLEE"
                    distToPlayer < 560f && roll < 0.42f -> "CHASE_PLAYER"
                    roll < 0.72f -> "HUNT_PREY"
                    roll < 0.88f -> "FIGHT_RIVAL"
                    else -> "WANDER"
                }
                if (r.aiMode == "WANDER" || r.aiMode == "FLEE") {
                    val awayDir = if (r.aiMode == "FLEE") -kotlin.math.sign(signedWrapDx(playerX, r.x).takeIf { it != 0f } ?: 1f) else (if (Random.nextBoolean()) 1f else -1f)
                    r.wanderX = wrapX(r.x + awayDir * (650f + Random.nextFloat() * 1900f))
                    r.wanderY = 90f + Random.nextFloat() * 1350f
                }
            }

            // Determine steering target based on autonomous AI mode
            var targetX = r.wanderX
            var targetY = r.wanderY
            when (r.aiMode) {
                "CHASE_PLAYER" -> {
                    if (oceanEnv.isHiddenInBubbles || distToPlayer > 880f) {
                        r.aiMode = "WANDER"
                    } else {
                        targetX = playerX
                        targetY = playerY
                    }
                }
                "HUNT_PREY" -> {
                    val prey = fauna.firstOrNull { it.kind != FaunaKind.BIRD && wrapDist(r.x, r.y, it.x, it.y) < 520f }
                    if (prey != null) {
                        targetX = prey.x
                        targetY = prey.y
                    } else if (wrapDist(r.x, r.y, r.wanderX, r.wanderY) < 160f) {
                        r.wanderX = wrapX(r.x + (if (Random.nextBoolean()) 1f else -1f) * (700f + Random.nextFloat() * 1600f))
                        r.wanderY = 120f + Random.nextFloat() * 1280f
                    }
                }
                "FIGHT_RIVAL" -> {
                    val other = rivals.firstOrNull { it.id != r.id && wrapDist(r.x, r.y, it.x, it.y) < 620f }
                    if (other != null) {
                        targetX = other.x
                        targetY = other.y
                    } else {
                        r.aiMode = "WANDER"
                    }
                }
                else -> {
                    if (wrapDist(r.x, r.y, r.wanderX, r.wanderY) < 180f) {
                        r.wanderX = wrapX(r.x + (if (Random.nextBoolean()) 1f else -1f) * (700f + Random.nextFloat() * 2000f))
                        r.wanderY = 80f + Random.nextFloat() * 1400f
                    }
                }
            }

            // Swim physics (supports surface breaches / jumping out of water!)
            val rInWater = r.y >= GameCatalog.SURFACE_Y
            if (rInWater != r.wasInWater) {
                spawnBurst(r.x, 0f, Color(0xFFE0F7FA), 10, 175f, "DOT")
                r.wasInWater = rInWater
            }

            if (rInWater) {
                val dx = signedWrapDx(r.x, targetX)
                val dy = targetY - r.y
                val wobble = sin(r.phase * 0.45f) * 0.22f
                val targetAng = atan2(dy, dx) + wobble
                val baseSpeed = (120f + rSpec.baseSpeed * 1.4f) * r.speedMult * (if (r.dashTimer > 0f) 1.9f else 1f)
                r.angle = lerpAngle(r.angle, targetAng, dt * 3.8f)
                val tvx = cos(r.angle) * baseSpeed
                val tvy = sin(r.angle) * baseSpeed
                r.vx += (tvx - r.vx) * min(1f, dt * 5f)
                r.vy += (tvy - r.vy) * min(1f, dt * 5f)
                // Occasional playful breach jump when near surface!
                if (r.y < 140f && Random.nextFloat() < 0.008f) {
                    r.vy = -520f - Random.nextFloat() * 120f
                    r.dashTimer = 0.4f
                }
            } else {
                r.vy += 1180f * dt
                r.angle = lerpAngle(r.angle, atan2(r.vy, r.vx), dt * 5.5f)
            }

            r.x = wrapX(r.x + r.vx * dt)
            r.y = (r.y + r.vy * dt).coerceIn(GameCatalog.SKY_MIN_Y + 40f, GameCatalog.WORLD_HEIGHT - 120f)

            // Emit dynamic speed/power trail particles behind active bots!
            if (r.dashTimer > 0f || r.activePowerTimer > 0f) {
                if (Random.nextFloat() < 0.65f) {
                    val tx = r.x - cos(r.angle) * 62f * rSpec.scale
                    val ty = r.y - sin(r.angle) * 62f * rSpec.scale
                    addParticle(
                        Particle(
                            x = tx + (Random.nextFloat() - 0.5f) * 18f,
                            y = ty + (Random.nextFloat() - 0.5f) * 18f,
                            vx = -cos(r.angle) * 140f + (Random.nextFloat() - 0.5f) * 40f,
                            vy = -sin(r.angle) * 140f + (Random.nextFloat() - 0.5f) * 40f,
                            radius = if (r.dashTimer > 0f) 9f else 6f,
                            color = r.activePowerColor,
                            life = 0.42f,
                            maxLife = 0.42f,
                            effectType = "SPARK",
                            angle = r.angle
                        )
                    )
                }
            }

            // Bot autonomously triggers its shark's SPECIAL POWER with full animated effects!
            if (r.powerCooldown <= 0f && rInWater) {
                val shouldCast = distToPlayer < 880f || r.aiMode == "FIGHT_RIVAL" || (r.hp < r.maxHp * 0.55f) || Random.nextFloat() < 0.35f
                if (shouldCast) {
                    triggerRivalPower(r, rSpec, distToPlayer)
                } else {
                    r.powerCooldown = 2.0f
                }
            }

            // Bots can hunt and eat nearby fish autonomously!
            if (r.aiMode == "HUNT_PREY" && r.biteTimer <= 0f) {
                val fIter = fauna.iterator()
                var ate = false
                while (fIter.hasNext() && !ate) {
                    val f = fIter.next()
                    if (f.kind == FaunaKind.FISH && wrapDist(r.x, r.y, f.x, f.y) < 58f * rSpec.scale + f.size * 0.5f) {
                        r.biteTimer = 0.32f
                        r.hp = min(r.maxHp, r.hp + f.maxHp * 0.5f)
                        spawnBurst(f.x, f.y, f.color, 7, 140f, "DOT")
                        pendingFaunaRespawns.add(
                            f.copy(
                                id = nextId++,
                                x = wrapX(r.x + GameCatalog.WORLD_WIDTH * 0.35f + Random.nextFloat() * 3500f),
                                hp = f.maxHp
                            )
                        )
                        fIter.remove()
                        ate = true
                    }
                }
                flushFaunaRespawns()
            }

            // Player vs Rival collision bite exchange
            if (distToPlayer < 92f && attackHitCd <= 0f) {
                attackHitCd = 0.45f
                r.biteTimer = 0.3f
                val rDmg = if (dashTimer > 0f || biteTimer > 0f) damageStat * 1.15f else damageStat * 0.65f
                if (r.shieldTimer <= 0f) {
                    r.hp -= rDmg
                    if (isPurpleVenomShark || venomBuffTimer > 0f) {
                        r.venomTimer = if (isPurpleVenomShark) 7.5f else 4.5f
                    }
                    spawnFloatText(r.x, r.y - 30f, "-${rDmg.toInt()}", if (isPurpleVenomShark) Color(0xFFEA80FC) else Color(0xFFFF8A80))
                } else {
                    spawnBurst(r.x, r.y, Color(0xFF00E5FF), 8, 160f, "BOLT")
                }
                if (r.hp <= 0f) {
                    onKillRival(r)
                } else {
                    lastAttackerName = r.name
                    damagePlayer(14f + r.level * 0.6f)
                }
            }
        }

        // Bosses
        bosses.forEach { b ->
            if (!b.alive) {
                b.respawnTimer -= dt
                if (b.respawnTimer <= 0f) {
                    b.hp = b.maxHp
                    b.venomTimer = 0f
                    b.alive = true
                }
                return@forEach
            }
            if (b.venomTimer > 0f) {
                b.venomTimer -= dt
                val isPurple = isPurpleVenomShark
                val venomPerSec = when {
                    isPurple -> (damageStat * 0.08f).coerceAtLeast(160f)
                    sharkSpec.isGod -> 95f
                    else -> 28f
                }
                b.hp -= venomPerSec * dt
                val vCol = if (isPurple) Color(0xFFCC44FF) else Color(0xFF76FF03)
                if (Random.nextFloat() < if (isPurple) 0.4f else 0.25f) {
                    addParticle(Particle(b.x + (Random.nextFloat() - 0.5f) * 90f, b.y + (Random.nextFloat() - 0.5f) * 55f, (Random.nextFloat() - 0.5f) * 30f, -65f, 7.5f, vCol, 0.6f, 0.6f, effectType = "NEON_DROP"))
                }
                if (doVenomTick) {
                    val tickDmg = (venomPerSec * 0.65f).toInt()
                    spawnFloatText(b.x + (Random.nextFloat() - 0.5f) * 40f, b.y - 82f, "-$tickDmg 🧪", if (isPurple) Color(0xFFEA80FC) else Color(0xFFCCFF90))
                }
                if (b.hp <= 0f) {
                    onKillBoss(b)
                    return@forEach
                }
            }
            b.phase += dt * 1.4f
            val spec = GameCatalog.bossById(b.bossId)
            val dx = signedWrapDx(b.x, playerX)
            val dy = playerY - b.y
            val dist = hypot(dx, dy)
            if (dist < 900f) {
                val ang = atan2(dy, dx)
                b.x = wrapX(b.x + cos(ang) * 95f * dt)
                b.y = (b.y + sin(ang) * 75f * dt).coerceIn(180f, GameCatalog.WORLD_HEIGHT - 180f)
                b.attackTimer -= dt
                if (b.attackTimer <= 0f) {
                    b.attackTimer = 2.6f
                    for (k in -1..1) {
                        val a = ang + k * 0.25f
                        projectiles.add(
                            Projectile(
                                x = b.x, y = b.y,
                                vx = cos(a) * 420f, vy = sin(a) * 420f,
                                damage = spec.damage * 0.7f,
                                fromPlayer = false,
                                color = spec.secondaryColor,
                                life = 2.4f
                            )
                        )
                    }
                    sound.playRoar()
                }
            } else {
                // Gentle patrol around home
                b.x = wrapX(spec.homeX + sin(b.phase * 0.35f) * 280f)
                b.y = spec.homeY + cos(b.phase * 0.5f) * 90f
            }
        }

        // Projectiles
        val pIter = projectiles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x = wrapX(p.x + p.vx * dt)
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) {
                pIter.remove()
                continue
            }
            if (p.fromPlayer) {
                var hit = false
                rivals.forEach { r ->
                    if (!hit && wrapDist(p.x, p.y, r.x, r.y) < 62f) {
                        r.hp -= p.damage
                        if (isPurpleVenomShark || venomBuffTimer > 0f) r.venomTimer = if (isPurpleVenomShark) 7.5f else 4.5f
                        spawnBurst(p.x, p.y, p.color, 8, 150f)
                        if (r.hp <= 0f) onKillRival(r)
                        hit = true
                    }
                }
                bosses.forEach { b ->
                    if (!hit && b.alive && wrapDist(p.x, p.y, b.x, b.y) < 110f) {
                        b.hp -= p.damage
                        if (isPurpleVenomShark || venomBuffTimer > 0f) b.venomTimer = if (isPurpleVenomShark) 7.5f else 4.5f
                        spawnBurst(p.x, p.y, p.color, 10, 180f)
                        if (b.hp <= 0f) onKillBoss(b)
                        hit = true
                    }
                }
                if (hit) pIter.remove()
            } else {
                var hit = false
                if (wrapDist(p.x, p.y, playerX, playerY) < 46f * sharkSpec.scale) {
                    lastAttackerName = p.ownerRivalId?.let { ownerId ->
                        rivals.find { it.id == ownerId }?.name
                    } ?: "Cazador"
                    damagePlayer(p.damage)
                    spawnBurst(p.x, p.y, p.color, 10, 190f, "SPARK")
                    hit = true
                }
                if (!hit && p.ownerRivalId != null) {
                    rivals.forEach { other ->
                        if (!hit && other.id != p.ownerRivalId && wrapDist(p.x, p.y, other.x, other.y) < 58f) {
                            if (other.shieldTimer <= 0f) {
                                other.hp -= p.damage * 0.7f
                                if (other.hp <= 0f) {
                                    val killerRival = rivals.find { it.id == p.ownerRivalId }
                                    if (killerRival != null) {
                                        killerRival.kills++
                                        pushKillFeed(
                                            killer = killerRival.name,
                                            victim = other.name,
                                            isPlayerKiller = false,
                                            isPlayerVictim = false
                                        )
                                    }
                                    spawnNeonBloodSplash(other.x, other.y, count = 18, big = false)
                                    other.hp = other.maxHp
                                    other.x = wrapX(playerX + 1600f + Random.nextFloat() * 3200f)
                                    other.y = 220f + Random.nextFloat() * 1100f
                                }
                            }
                            spawnBurst(p.x, p.y, p.color, 8, 170f, "SPARK")
                            hit = true
                        }
                    }
                }
                if (hit) pIter.remove()
            }
        }

        // Particles, Floating Texts & Kill Feed decay
        val partIter = particles.iterator()
        while (partIter.hasNext()) {
            val pt = partIter.next()
            pt.x = wrapX(pt.x + pt.vx * dt)
            pt.y += pt.vy * dt
            pt.life -= dt
            if (pt.life <= 0f) partIter.remove()
        }
        val ftIter = floatTexts.iterator()
        while (ftIter.hasNext()) {
            val ft = ftIter.next()
            ft.y -= 58f * dt
            ft.life -= dt
            if (ft.life <= 0f) ftIter.remove()
        }
        val kfIter = killFeed.iterator()
        while (kfIter.hasNext()) {
            val entry = kfIter.next()
            entry.life -= dt
            if (entry.life <= 0f) kfIter.remove()
        }
    }

    private fun damagePlayer(amount: Float) {
        if (staffConfig.noDamage || staffConfig.godMode) {
            spawnBurst(playerX, playerY, Color(0xFFFFD700), 6, 110f, "SPARK")
            return
        }
        if (shieldTimer > 0f) {
            spawnBurst(playerX, playerY, Color(0xFF00E5FF), 8, 130f)
            return
        }
        hp -= amount
        screenShake = max(screenShake, 10f)
        sound.playHit()
        spawnFloatText(playerX, playerY - 40f, "-${amount.toInt()}", Color(0xFFFF3B47))
        if (hp <= 0f) {
            hp = 0f
            spawnNeonBloodSplash(playerX, playerY, count = 26, big = true)
            pushKillFeed(
                killer = lastAttackerName,
                victim = account.displayName.ifBlank { account.username },
                isPlayerKiller = false,
                isPlayerVictim = true
            )
            if (matchType == "DEATHMATCH" && isOnlineMode && timeLeft > 3f) {
                // Deathmatch: respawn multiple times with brief shield until timer ends
                respawnsCount++
                hp = maxHp
                shieldTimer = 3.2f
                val spawnBiome = GameCatalog.biomes.find { it.id == startBiomeId } ?: GameCatalog.biomes.first()
                playerX = wrapX(spawnBiome.startX + 400f + Random.nextFloat() * 800f)
                playerY = 380f
                vx = 120f
                vy = 0f
                floatTexts.add(FloatingText(playerX, playerY - 60f, "¡REAPARICIÓN #$respawnsCount!", Color(0xFF00E5FF), 1.6f))
            } else {
                finishMatch(victory = false)
            }
        }
    }

    fun finishMatch(victory: Boolean) {
        if (isGameOver) return
        isGameOver = true
        isVictory = victory
        mmrDelta = when (gameMode) {
            GameMode.RANKED -> if (victory) (18 + kills.coerceAtMost(10) * 2 + bossKills * 5) else ((kills / 3) - 6).coerceAtLeast(-8)
            GameMode.MULTIPLAYER -> if (victory) (12 + kills.coerceAtMost(8)) else kills.coerceAtMost(6)
            GameMode.SINGLE_PLAYER -> if (victory) (8 + kills.coerceAtMost(6)) else (kills / 2).coerceAtMost(4)
        }
        if (victory) {
            coinsEarned += if (gameMode == GameMode.RANKED) 30 else 18
            xpEarned += 35
        }
        sound.playLevelUp()
    }

    fun consumedBoosters(): List<String> = buildList {
        if (hasDoubleCoins) add("double_coins")
        if (hasDoubleXp) add("double_xp")
        if (startShieldUsed) add("start_shield")
        if (hasMagnet) add("prey_magnet")
    }

    fun toHudSnapshot(): HudSnapshot {
        val biome = lockedBiome
        val nearBoss = bosses.firstOrNull { it.alive && wrapDist(playerX, playerY, it.x, it.y) < 1200f }
        val nearBossSpec = nearBoss?.let { GameCatalog.bossById(it.bossId) }
        val activeBiome = if (isEndlessOcean) GameCatalog.biomeAt(playerX) else lockedBiome
        val board = (rivals.map { it.name to it.kills } + (account.username to kills))
            .sortedByDescending { it.second }
            .take(4)

        val radarRange = 2200f
        val radarBlips = ArrayList<RadarBlip>(48)
        val worldMapBlips = ArrayList<WorldMapBlip>(48)
        val ySpan = (GameCatalog.WORLD_HEIGHT - GameCatalog.SKY_MIN_Y).coerceAtLeast(1f)

        // Real remote online players (electric cyan-violet) vs AI bots (crimson red)
        rivals.forEach { r ->
            val dx = signedWrapDx(playerX, r.x)
            val dy = r.y - playerY
            val dist = hypot(dx, dy)
            val kind = if (r.isRemotePlayer) "PLAYER" else "ENEMY"
            if (dist <= radarRange) {
                radarBlips.add(RadarBlip(dx / radarRange, dy / radarRange, kind, if (r.isRemotePlayer) r.name else ""))
            } else if (r.isRemotePlayer || (dist <= radarRange * 2.4f && radarBlips.size < 20)) {
                radarBlips.add(RadarBlip((dx / dist.coerceAtLeast(1f)) * 0.90f, (dy / dist.coerceAtLeast(1f)) * 0.90f, kind, if (r.isRemotePlayer) r.name else ""))
            }
            worldMapBlips.add(
                WorldMapBlip(
                    xRatio = (wrapX(r.x) / GameCatalog.WORLD_WIDTH).coerceIn(0f, 1f),
                    yRatio = ((r.y - GameCatalog.SKY_MIN_Y) / ySpan).coerceIn(0f, 1f),
                    kind = kind,
                    name = r.name,
                    hpRatio = (r.hp / r.maxHp).coerceIn(0f, 1f)
                )
            )
        }
        // Alive Bosses (pulsing gold-orange, always visible on full world map & edge-pinned on radar!)
        bosses.forEach { b ->
            if (!b.alive) return@forEach
            val bSpec = GameCatalog.bossById(b.bossId)
            val dx = signedWrapDx(playerX, b.x)
            val dy = b.y - playerY
            val dist = hypot(dx, dy)
            if (dist <= radarRange * 2.6f) {
                val scale = dist.coerceAtLeast(1f)
                val nx = if (dist > radarRange) (dx / scale) * 0.92f else dx / radarRange
                val ny = if (dist > radarRange) (dy / scale) * 0.92f else dy / radarRange
                radarBlips.add(RadarBlip(nx.coerceIn(-0.92f, 0.92f), ny.coerceIn(-0.92f, 0.92f), "BOSS", bSpec.nameEs))
            }
            worldMapBlips.add(
                WorldMapBlip(
                    xRatio = (wrapX(b.x) / GameCatalog.WORLD_WIDTH).coerceIn(0f, 1f),
                    yRatio = ((b.y - GameCatalog.SKY_MIN_Y) / ySpan).coerceIn(0f, 1f),
                    kind = "BOSS",
                    name = bSpec.nameEs,
                    hpRatio = (b.hp / b.maxHp).coerceIn(0f, 1f)
                )
            )
        }
        // Unlooted Secret Treasure Caves (golden diamond)
        oceanEnv.caves.forEach { cave ->
            if (cave.looted) return@forEach
            val dx = signedWrapDx(playerX, cave.x)
            val dy = cave.y - playerY
            val dist = hypot(dx, dy)
            if (dist <= radarRange * 1.1f) {
                radarBlips.add(RadarBlip((dx / radarRange).coerceIn(-0.90f, 0.90f), (dy / radarRange).coerceIn(-0.90f, 0.90f), "CAVE"))
            }
            worldMapBlips.add(
                WorldMapBlip(
                    xRatio = (wrapX(cave.x) / GameCatalog.WORLD_WIDTH).coerceIn(0f, 1f),
                    yRatio = ((cave.y - GameCatalog.SKY_MIN_Y) / ySpan).coerceIn(0f, 1f),
                    kind = "CAVE",
                    name = "Cueva Tesoro"
                )
            )
        }
        // Collectible Mission Relics (glowing aqua/magenta/gold star markers!)
        oceanEnv.missionRelics.forEach { rel ->
            if (rel.collected) return@forEach
            val dx = signedWrapDx(playerX, rel.x)
            val dy = rel.y - playerY
            val dist = hypot(dx, dy)
            val relName = when (rel.kind) {
                0 -> "Perla Dorada"
                1 -> "Reliquia Atlante"
                else -> "Núcleo Abisal"
            }
            if (dist <= radarRange * 1.4f) {
                radarBlips.add(RadarBlip((dx / radarRange).coerceIn(-0.92f, 0.92f), (dy / radarRange).coerceIn(-0.92f, 0.92f), "RELIC", relName))
            }
            worldMapBlips.add(
                WorldMapBlip(
                    xRatio = (wrapX(rel.x) / GameCatalog.WORLD_WIDTH).coerceIn(0f, 1f),
                    yRatio = ((rel.y - GameCatalog.SKY_MIN_Y) / ySpan).coerceIn(0f, 1f),
                    kind = "RELIC",
                    name = relName
                )
            )
        }
        // Nearby food/prey (emerald green)
        var preyAdded = 0
        for (f in fauna) {
            if (preyAdded >= 20) break
            if (f.kind == FaunaKind.BIRD) continue
            val dx = signedWrapDx(playerX, f.x)
            val dy = f.y - playerY
            val dist = hypot(dx, dy)
            if (dist <= radarRange) {
                radarBlips.add(RadarBlip(dx / radarRange, dy / radarRange, "PREY"))
                preyAdded++
            }
        }

        return HudSnapshot(
            hp = hp,
            maxHp = maxHp,
            coinsEarned = coinsEarned,
            gemsEarned = gemsEarned,
            xpEarned = xpEarned,
            kills = kills,
            bossKills = bossKills,
            biomeNameEs = activeBiome.nameEs,
            biomeNameEn = activeBiome.nameEn,
            biomeId = activeBiome.id,
            power1Cooldown = power1Cd,
            power1Max = effectiveCooldown(sharkSpec.primaryPower),
            power2Cooldown = power2Cd,
            power2Max = effectiveCooldown(sharkSpec.secondaryPower),
            activeBossNameEs = nearBossSpec?.nameEs,
            activeBossNameEn = nearBossSpec?.nameEn,
            activeBossHpRatio = if (nearBoss != null) (nearBoss.hp / nearBoss.maxHp).coerceIn(0f, 1f) else 0f,
            timeLeftSec = timeLeft.coerceAtLeast(0f),
            gameMode = gameMode,
            leaderboard = board,
            isGameOver = isGameOver,
            isVictory = isVictory,
            mmrDelta = mmrDelta,
            playerXRatio = playerX / GameCatalog.WORLD_WIDTH,
            playerYRatio = ((playerY - GameCatalog.SKY_MIN_Y) / ySpan).coerceIn(0f, 1f),
            playerAngleRad = playerAngle,
            weatherIcon = oceanEnv.weather.icon,
            weatherLabel = oceanEnv.weather.labelEs,
            timeIcon = oceanEnv.timeOfDay.icon,
            timeLabel = oceanEnv.timeOfDay.labelEs,
            activeEventBanner = oceanEnv.activeEventBanner,
            barrelsBroken = oceanEnv.barrelsBrokenCount,
            cavesLooted = oceanEnv.cavesLootedCount,
            killFeed = killFeed.toList(),
            radarBlips = radarBlips,
            worldMapBlips = worldMapBlips,
            isOnlineMode = isOnlineMode,
            realPlayerCount = 1 + rivals.count { it.isRemotePlayer },
            gemFishTimerSec = gemFishTimer,
            gemFishActive = fauna.any { it.kind == FaunaKind.GEM_FISH }
        )
    }

    fun wrapX(x: Float): Float = ((x % GameCatalog.WORLD_WIDTH) + GameCatalog.WORLD_WIDTH) % GameCatalog.WORLD_WIDTH

    fun signedWrapDx(fromX: Float, toX: Float): Float {
        var dx = toX - fromX
        if (dx > GameCatalog.WORLD_WIDTH / 2f) dx -= GameCatalog.WORLD_WIDTH
        if (dx < -GameCatalog.WORLD_WIDTH / 2f) dx += GameCatalog.WORLD_WIDTH
        return dx
    }

    private fun wrapDist(ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = signedWrapDx(ax, bx)
        val dy = by - ay
        return hypot(dx, dy)
    }

    private fun lerpAngle(a: Float, b: Float, t: Float): Float {
        var diff = b - a
        while (diff > PI) diff -= (2 * PI).toFloat()
        while (diff < -PI) diff += (2 * PI).toFloat()
        return a + diff * t.coerceIn(0f, 1f)
    }

    private fun triggerRivalPower(r: RivalShark, spec: SharkSpec, distToPlayer: Float) {
        val power = if (Random.nextBoolean()) spec.primaryPower else spec.secondaryPower
        r.powerCooldown = 4.2f + Random.nextFloat() * 4.2f
        r.activePowerTimer = 1.4f
        r.activePowerColor = power.accent

        val visible = distToPlayer < 1200f
        if (visible) {
            sound.playPower(power.id)
        }
        val dxToPlayer = signedWrapDx(r.x, playerX)
        val dyToPlayer = playerY - r.y
        val aimAngle = if (distToPlayer < 750f) atan2(dyToPlayer, dxToPlayer) else r.angle

        when (power) {
            SpecialPower.DASH -> {
                r.dashTimer = 0.85f
                r.vx += cos(r.angle) * 440f
                r.vy += sin(r.angle) * 440f
                if (visible) {
                    spawnRing(r.x, r.y, power.accent, 145f)
                    spawnBurst(r.x, r.y, power.accent, 16, 260f, "SPARK")
                    spawnFloatText(r.x, r.y - 54f, "⚡ DASH", power.accent)
                }
            }
            SpecialPower.SUPER_BITE -> {
                r.biteTimer = 0.55f
                r.dashTimer = 0.4f
                r.vx += cos(aimAngle) * 320f
                r.vy += sin(aimAngle) * 320f
                if (visible) {
                    spawnRing(r.x + cos(aimAngle) * 52f, r.y + sin(aimAngle) * 52f, power.accent, 130f)
                    spawnBurst(r.x + cos(aimAngle) * 52f, r.y + sin(aimAngle) * 52f, Color.White, 14, 240f, "BOLT")
                }
                if (distToPlayer < 165f) damagePlayer(18f + r.level * 0.5f)
            }
            SpecialPower.TAIL_SLAM -> {
                if (visible) {
                    spawnRing(r.x, r.y, power.accent, 230f)
                    spawnRing(r.x, r.y, Color.White, 140f)
                    spawnBurst(r.x, r.y, power.accent, 20, 290f, "SPARK")
                }
                if (distToPlayer < 220f) damagePlayer(16f + r.level * 0.5f)
            }
            SpecialPower.SONIC_ROAR -> {
                if (visible) {
                    spawnRing(r.x, r.y, power.accent, 290f)
                    spawnRing(r.x, r.y, Color.White, 190f)
                    spawnBurst(r.x, r.y, power.accent, 18, 280f, "BOLT")
                    spawnFloatText(r.x, r.y - 54f, "🔊 ROAR", power.accent)
                }
                if (distToPlayer < 260f) {
                    damagePlayer(14f)
                    vx += cos(aimAngle) * 260f
                    vy += sin(aimAngle) * 260f
                }
            }
            SpecialPower.ICE_FREEZE -> {
                if (visible) {
                    spawnRing(r.x, r.y, Color(0xFF80E5FF), 270f)
                    spawnRing(r.x, r.y, Color.White, 175f)
                    spawnBurst(r.x, r.y, Color(0xFFE0FFFF), 24, 300f, "BOLT")
                    spawnFloatText(r.x, r.y - 54f, "❄ ICE", Color(0xFF80E5FF))
                }
                if (distToPlayer < 250f) damagePlayer(12f)
            }
            SpecialPower.FIRE_BREATH -> {
                for (i in -1..1) {
                    val a = aimAngle + i * 0.16f
                    projectiles.add(
                        Projectile(
                            x = r.x + cos(a) * 65f,
                            y = r.y + sin(a) * 65f,
                            vx = cos(a) * 520f,
                            vy = sin(a) * 520f,
                            damage = 14f + r.level * 0.4f,
                            fromPlayer = false,
                            color = Color(0xFFFF6D00),
                            life = 1.45f,
                            radius = 11f,
                            ownerRivalId = r.id
                        )
                    )
                }
                if (visible) {
                    spawnBurst(r.x + cos(aimAngle) * 55f, r.y + sin(aimAngle) * 55f, Color(0xFFFFAB00), 16, 220f, "SPARK")
                }
            }
            SpecialPower.VENOM_BITE -> {
                r.biteTimer = 0.48f
                if (visible) {
                    spawnRing(r.x, r.y, Color(0xFF76FF03), 185f)
                    spawnBurst(r.x, r.y, Color(0xFF76FF03), 18, 240f, "BOLT")
                }
                if (distToPlayer < 175f) damagePlayer(15f)
            }
            SpecialPower.SHIELD -> {
                r.shieldTimer = 4.6f
                r.hp = min(r.maxHp, r.hp + r.maxHp * 0.22f)
                if (visible) {
                    spawnRing(r.x, r.y, Color(0xFF00E5FF), 155f)
                    spawnBurst(r.x, r.y, Color(0xFFB3FFFF), 14, 190f, "BOLT")
                    spawnFloatText(r.x, r.y - 54f, "🛡 SHIELD", Color(0xFF00E5FF))
                }
            }
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int, speed: Float, effectType: String = "DOT") {
        repeat(count) {
            val a = Random.nextFloat() * (2 * PI).toFloat()
            val s = speed * (0.35f + Random.nextFloat() * 0.65f)
            addParticle(
                Particle(
                    x = x, y = y,
                    vx = cos(a) * s, vy = sin(a) * s,
                    radius = (if (effectType == "SPARK") 7f else 5f) + Random.nextFloat() * 4.5f,
                    color = color,
                    life = if (effectType == "SPARK") 0.48f else 0.58f,
                    maxLife = if (effectType == "SPARK") 0.48f else 0.58f,
                    effectType = effectType,
                    angle = a
                )
            )
        }
    }

    private fun spawnRing(x: Float, y: Float, color: Color, radius: Float) {
        addParticle(Particle(x, y, 0f, 0f, radius, color, 0.52f, 0.52f, isRing = true, effectType = "RING"))
    }

    private fun spawnFloatText(x: Float, y: Float, text: String, color: Color) {
        if (floatTexts.size > 24) floatTexts.removeAt(0)
        floatTexts.add(FloatingText(x, y, text, color, 0.95f))
    }

    private fun spawnNeonBloodSplash(x: Float, y: Float, count: Int = 22, big: Boolean = false) {
        val neonPalette = listOf(
            Color(0xFFFF1744),
            Color(0xFFFF2BD6),
            Color(0xFFFF5E7E),
            Color(0xFFD500F9)
        )
        spawnRing(x, y, Color(0xFFFF1744), if (big) 240f else 155f)
        spawnRing(x, y, Color(0xFFFF2BD6), if (big) 170f else 105f)
        repeat(count) {
            val a = Random.nextFloat() * (2 * PI).toFloat()
            val s = (if (big) 360f else 260f) * (0.35f + Random.nextFloat() * 0.7f)
            addParticle(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(a) * s,
                    vy = sin(a) * s,
                    radius = (if (big) 9f else 6.5f) + Random.nextFloat() * 5.5f,
                    color = neonPalette.random(),
                    life = 0.65f + Random.nextFloat() * 0.25f,
                    maxLife = 0.9f,
                    effectType = "NEON_DROP",
                    angle = a
                )
            )
        }
    }

    private fun pushKillFeed(
        killer: String,
        victim: String,
        isPlayerKiller: Boolean,
        isPlayerVictim: Boolean,
        isBoss: Boolean = false,
        coinBonus: Int = 0
    ) {
        if (killFeed.size >= 4) killFeed.removeAt(0)
        killFeed.add(
            KillFeedEntry(
                id = nextKillFeedId++,
                killer = killer.take(16),
                victim = victim.take(16),
                isPlayerKiller = isPlayerKiller,
                isPlayerVictim = isPlayerVictim,
                isBoss = isBoss,
                coinBonus = coinBonus
            )
        )
    }

    private fun addParticle(p: Particle) {
        if (particles.size >= maxParticles) particles.removeAt(0)
        particles.add(p)
    }
}
