package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class WeatherType(val labelEs: String, val labelEn: String, val icon: String) {
    CLEAR("Despejado", "Clear", "☀️"),
    FOG("Neblina", "Fog", "🌫️"),
    RAIN("Lluvia", "Rain", "🌧️"),
    STORM("Tormenta", "Storm", "⛈️")
}

enum class TimeOfDayPhase(val labelEs: String, val labelEn: String, val icon: String) {
    DAWN("Amanecer", "Dawn", "🌅"),
    DAY("Día", "Day", "☀️"),
    DUSK("Atardecer", "Dusk", "🌇"),
    NIGHT("Noche", "Night", "🌙")
}

data class MarineCurrent(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val dirX: Float,
    val dirY: Float,
    val strength: Float
)

data class Whirlpool(
    val id: Int,
    val x: Float,
    val y: Float,
    val radius: Float,
    val strength: Float,
    var phase: Float = 0f
)

data class UnderwaterVolcano(
    val id: Int,
    val x: Float,
    val y: Float,
    val baseWidth: Float,
    var eruptTimer: Float,
    var erupting: Boolean = false,
    var plumeHeight: Float = 0f
)

data class SecretCave(
    val id: Int,
    val x: Float,
    val y: Float,
    val radius: Float,
    var looted: Boolean = false,
    var respawnTimer: Float = 0f
)

data class UnderwaterRuin(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val kind: Int, // 0 = grand aqueduct arch, 1 = fluted temple colonnade, 2 = sunken dome sanctuary, 3 = glowing rune obelisk
    val seed: Float
)

data class BubbleGeyser(
    val id: Int,
    val x: Float,
    val y: Float,
    val height: Float,
    val width: Float,
    var phase: Float = 0f
)

data class DestructibleProp(
    val id: Int,
    val x: Float,
    val y: Float,
    val radius: Float,
    val kind: Int, // 0 = barrel, 1 = supply crate, 2 = coral urn
    var hp: Float,
    val maxHp: Float,
    var alive: Boolean = true,
    var respawnTimer: Float = 0f,
    var hitFlash: Float = 0f,
    val bobOffset: Float = 0f
)

data class JellyfishHazard(
    val id: Int,
    var x: Float,
    var y: Float,
    val anchorX: Float,
    val anchorY: Float,
    val radius: Float,
    val color: Color,
    var phase: Float,
    var stingCooldown: Float = 0f
)

data class MissionRelic(
    val id: Int,
    val x: Float,
    val y: Float,
    val kind: Int, // 0 = Perla Dorada, 1 = Reliquia Atlante, 2 = Núcleo Abisal
    var collected: Boolean = false,
    var respawnTimer: Float = 0f,
    val bobPhase: Float = 0f
)

data class BeachZone(
    val id: Int,
    val x: Float,
    val width: Float,
    val umbrellaColor: Color,
    val seed: Float
)

data class BeachPerson(
    val id: Int,
    val beachId: Int,
    var x: Float,
    val homeX: Float,
    val minX: Float,
    val maxX: Float,
    val shirtColor: Color,
    val skinColor: Color,
    var fleeing: Boolean = false,
    var fleeDir: Float = 1f,
    var phase: Float = 0f,
    var alive: Boolean = true,
    var respawnTimer: Float = 0f
)

data class SwayingPlant(
    val x: Float,
    val height: Float,
    val blades: Int,
    val kind: Int, // 0 = kelp, 1 = coral fan, 2 = glowing anemone
    val color: Color,
    val phaseOffset: Float
)

data class AmbientDust(
    var x: Float,
    var y: Float,
    val size: Float,
    val speedX: Float,
    val speedY: Float,
    val alpha: Float,
    val isBubble: Boolean
)

data class RainDrop(
    var x: Float,
    var y: Float,
    val len: Float,
    val speed: Float
)

data class OceanDebris(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color
)

data class OceanEffectConfig(
    val enableWeather: Boolean = true,
    val enableVolumetricRays: Boolean = true,
    val enableParticles: Boolean = true,
    val enableEvents: Boolean = true,
    val enableDayNight: Boolean = true,
    val graphicsQuality: String = "ALTA" // ALTA, MEDIA, BAJA
)

class OceanEnvironmentEngine(
    private val worldWidth: Float,
    private val worldHeight: Float,
    private val surfaceY: Float
) {
    private val rng = Random(4207)

    // Dynamic day-night cycle (0f..1f: 0..0.25 dawn, 0.25..0.55 day, 0.55..0.78 dusk, 0.78..1.0 night)
    var dayProgress: Float = 0.34f
        private set
    val timeOfDay: TimeOfDayPhase
        get() = when {
            dayProgress < 0.22f -> TimeOfDayPhase.DAWN
            dayProgress < 0.56f -> TimeOfDayPhase.DAY
            dayProgress < 0.78f -> TimeOfDayPhase.DUSK
            else -> TimeOfDayPhase.NIGHT
        }

    var weather: WeatherType = WeatherType.CLEAR
        private set
    private var weatherTimer: Float = 38f
    var weatherIntensity: Float = 0f // smoothly lerped 0..1
        private set
    var lightningFlash: Float = 0f
        private set
    private var lightningTimer: Float = 6f

    // Event state & player feedback
    var activeEventBanner: String? = null
        private set
    private var bannerTimer: Float = 0f
    var megalodonEntranceFlash: Float = 0f
        private set
    var barrelsBrokenCount: Int = 0
        private set
    var cavesLootedCount: Int = 0
        private set
    val discoveredIds: MutableSet<String> = mutableSetOf()
    private val matchSeed: Long = (System.currentTimeMillis() / 1000L) % 1_000_000L
    private var relicPickupSeq: Int = 0

    // Interactive ocean survival & stealth state
    var isHiddenInBubbles: Boolean = false
        private set
    var inTurboCurrent: Boolean = false
        private set
    var whirlpoolTeleportCooldown: Float = 0f
        private set
    var whirlpoolFlash: Float = 0f
        private set
    var hunterAlertTimer: Float = 0f
        private set
    private var hunterSpawnCooldown: Float = 0f
    private var currentBannerCooldown: Float = 0f
    private var bubbleHealTick: Float = 0f

    // World interactive features
    val currents = mutableListOf<MarineCurrent>()
    val whirlpools = mutableListOf<Whirlpool>()
    val volcanoes = mutableListOf<UnderwaterVolcano>()
    val caves = mutableListOf<SecretCave>()
    val ruins = mutableListOf<UnderwaterRuin>()
    val geysers = mutableListOf<BubbleGeyser>()
    val props = mutableListOf<DestructibleProp>()
    val jellyfish = mutableListOf<JellyfishHazard>()
    val plants = mutableListOf<SwayingPlant>()
    val missionRelics = mutableListOf<MissionRelic>()
    val beaches = mutableListOf<BeachZone>()
    val beachPeople = mutableListOf<BeachPerson>()
    val debris = mutableListOf<OceanDebris>()
    val rainDrops = mutableListOf<RainDrop>()
    val dust = mutableListOf<AmbientDust>()

    var config: OceanEffectConfig = OceanEffectConfig()
    private var seeded = false
    private var lastBiomeOffset = 0f

    fun triggerMegalodonEntrance() {
        megalodonEntranceFlash = 1.0f
        postBanner("🔱 ¡MEGALODÓN ANTIGUO HA EMERGIDO!", 3.8f)
    }

    fun postBanner(text: String, duration: Float = 2.6f) {
        activeEventBanner = text
        bannerTimer = duration
    }

    fun seedForBounds(centerX: Float = worldWidth * 0.5f, isSingleBiome: Boolean = false) {
        if (seeded && kotlin.math.abs(lastBiomeOffset - centerX) < 120f) return
        seeded = true
        lastBiomeOffset = centerX
        currents.clear()
        whirlpools.clear()
        volcanoes.clear()
        caves.clear()
        ruins.clear()
        geysers.clear()
        props.clear()
        jellyfish.clear()
        plants.clear()
        missionRelics.clear()
        beaches.clear()
        beachPeople.clear()
        rainDrops.clear()
        dust.clear()

        val minX = if (isSingleBiome) (centerX - 800f).coerceAtLeast(120f) else 180f
        val maxX = if (isSingleBiome) (centerX + 800f).coerceAtMost(worldWidth - 120f) else worldWidth - 180f
        val span = (maxX - minX).coerceAtLeast(900f)

        // Turbo Marine Currents (super fast push to escape or ambush!)
        val currCount = if (isSingleBiome) 2 else 11
        for (i in 0 until currCount) {
            val cx = minX + span * (i + 0.5f) / currCount
            val cy = surfaceY + 180f + (i % 3) * 180f
            val dirX = if (i % 2 == 0) 1f else -1f
            currents.add(MarineCurrent(i, cx, cy, 380f, 134f, dirX, if (i % 3 == 0) -0.14f else 0.06f, 540f))
        }

        // Teleporting Whirlpools (at least 2 so single-biome maps also teleport across the map!)
        val wpCount = if (isSingleBiome) 2 else 6
        for (i in 0 until wpCount) {
            val wx = minX + span * (0.16f + i * (0.68f / (wpCount - 1).coerceAtLeast(1)))
            val wy = surfaceY + 260f + (i % 2) * 210f
            whirlpools.add(Whirlpool(i, wx, wy, 155f, 290f, phase = i * 1.4f))
        }

        // Submarine volcanoes along seafloor
        val vCount = if (isSingleBiome) 1 else 7
        for (i in 0 until vCount) {
            val vx = minX + span * (0.10f + i * (0.82f / vCount.coerceAtLeast(1)))
            volcanoes.add(
                UnderwaterVolcano(
                    id = i,
                    x = vx,
                    y = worldHeight - 36f,
                    baseWidth = 195f,
                    eruptTimer = 4f + i * 5f,
                    erupting = i % 3 == 0
                )
            )
        }

        // Sculpted HD underwater ruins (aqueduct arches, fluted colonnades, sunken domes, rune obelisks)
        val ruinCount = if (isSingleBiome) 4 else 28
        for (i in 0 until ruinCount) {
            val rx = minX + span * (0.08f + i * (0.86f / ruinCount.coerceAtLeast(1))) + (rng.nextFloat() - 0.5f) * 60f
            val kind = i % 4
            val rw = when (kind) {
                0 -> 280f + rng.nextFloat() * 60f
                1 -> 240f + rng.nextFloat() * 50f
                2 -> 210f + rng.nextFloat() * 40f
                else -> 68f
            }
            val rh = when (kind) {
                0 -> 210f + rng.nextFloat() * 45f
                1 -> 195f + rng.nextFloat() * 40f
                2 -> 175f + rng.nextFloat() * 35f
                else -> 220f + rng.nextFloat() * 60f
            }
            ruins.add(UnderwaterRuin(i, rx, worldHeight - 24f, rw, rh, kind, rng.nextFloat() * 10f))
        }

        // Secret treasure caves along deep seafloor
        val caveCount = if (isSingleBiome) 2 else 10
        for (i in 0 until caveCount) {
            val cx = minX + span * (0.12f + i * (0.78f / caveCount.coerceAtLeast(1)))
            caves.add(SecretCave(i, cx, worldHeight - 86f, 102f))
        }

        // Bubble refuge zones (tall shimmering columns to rise, recover HP & hide from enemies!)
        val gCount = if (isSingleBiome) 3 else 12
        for (i in 0 until gCount) {
            val gx = minX + span * (0.10f + i * (0.80f / gCount.coerceAtLeast(1)))
            geysers.add(BubbleGeyser(i, gx, worldHeight - 24f, 620f + (i % 3) * 120f, 88f, i * 0.9f))
        }

        // Sunny shoreline beaches with umbrellas, palm trees & fleeing people
        val beachCount = if (isSingleBiome) 2 else 7
        val umbrellaPalette = listOf(Color(0xFFFF5252), Color(0xFF00E5FF), Color(0xFFFFD600), Color(0xFFEA80FC))
        val shirtPalette = listOf(Color(0xFFFF7043), Color(0xFF29B6F6), Color(0xFFFFEE58), Color(0xFF66BB6A), Color(0xFFEC407A))
        val skinPalette = listOf(Color(0xFFFFDBAC), Color(0xFFF1C27D), Color(0xFFE0AC69), Color(0xFFC68642))
        var personSeq = 0
        for (i in 0 until beachCount) {
            val bw = 340f
            val bx = minX + span * (0.18f + i * (0.64f / (beachCount - 1).coerceAtLeast(1)))
            beaches.add(BeachZone(i, bx, bw, umbrellaPalette[i % umbrellaPalette.size], rng.nextFloat() * 6.28f))
            for (p in 0 until 4) {
                val px = bx - bw * 0.36f + p * (bw * 0.24f)
                beachPeople.add(
                    BeachPerson(
                        id = personSeq++,
                        beachId = i,
                        x = px,
                        homeX = px,
                        minX = bx - bw * 0.44f,
                        maxX = bx + bw * 0.44f,
                        shirtColor = shirtPalette[(i + p) % shirtPalette.size],
                        skinColor = skinPalette[(i * 2 + p) % skinPalette.size],
                        phase = rng.nextFloat() * 6.28f
                    )
                )
            }
        }

        // Destructible barrels, supply crates & coral urns
        val propCount = if (isSingleBiome) 8 else 24
        for (i in 0 until propCount) {
            val px = minX + rng.nextFloat() * span
            val kind = i % 3
            val py = if (kind == 0) surfaceY + 42f + rng.nextFloat() * 140f else surfaceY + 280f + rng.nextFloat() * (worldHeight - surfaceY - 360f)
            val maxHp = if (kind == 1) 48f else 32f
            props.add(DestructibleProp(i, px, py, if (kind == 1) 28f else 24f, kind, maxHp, maxHp, bobOffset = rng.nextFloat() * 6.28f))
        }

        // Bioluminescent Jellyfish hazards
        val jCount = if (isSingleBiome) 5 else 16
        val jColors = listOf(Color(0xFFEA80FC), Color(0xFF80D8FF), Color(0xFFFF80AB), Color(0xFF69F0AE))
        for (i in 0 until jCount) {
            val jx = minX + rng.nextFloat() * span
            val jy = surfaceY + 150f + rng.nextFloat() * (worldHeight - surfaceY - 260f)
            jellyfish.add(
                JellyfishHazard(
                    id = i,
                    x = jx,
                    y = jy,
                    anchorX = jx,
                    anchorY = jy,
                    radius = 22f + rng.nextFloat() * 8f,
                    color = jColors[i % jColors.size],
                    phase = rng.nextFloat() * 6.28f
                )
            )
        }

        // Swaying kelp, coral fans & glowing anemones
        val plantCount = if (isSingleBiome) 26 else 72
        val plantPalette = listOf(
            Color(0xFF1F9D55),
            Color(0xFF0E7490),
            Color(0xFFFF5C8A),
            Color(0xFF7C4DFF),
            Color(0xFF00E5FF)
        )
        for (i in 0 until plantCount) {
            val fx = minX + (span * i / plantCount.coerceAtLeast(1)) + (rng.nextFloat() - 0.5f) * 40f
            val kind = i % 3
            plants.add(
                SwayingPlant(
                    x = fx,
                    height = if (kind == 0) 95f + rng.nextFloat() * 110f else 48f + rng.nextFloat() * 44f,
                    blades = if (kind == 0) 3 + (i % 3) else 4,
                    kind = kind,
                    color = if (kind == 0) Color(0xFF1B8A5A) else plantPalette[i % plantPalette.size],
                    phaseOffset = rng.nextFloat() * 6.28f
                )
            )
        }

        // Collectible Mission Relics across every map (Golden Pearls, Atlantean Relics, Void Cores)
        val relicCount = if (isSingleBiome) 9 else 30
        for (i in 0 until relicCount) {
            val rx = minX + span * (0.06f + i * (0.88f / relicCount.coerceAtLeast(1))) + (rng.nextFloat() - 0.5f) * 35f
            val ry = surfaceY + 135f + rng.nextFloat() * (worldHeight - surfaceY - 230f)
            missionRelics.add(
                MissionRelic(
                    id = i,
                    x = rx.coerceIn(minX, maxX),
                    y = ry,
                    kind = i % 3,
                    bobPhase = rng.nextFloat() * 6.28f
                )
            )
        }

        // Rain drops (screen-space normalized 0..1)
        for (i in 0 until 68) {
            rainDrops.add(
                RainDrop(
                    x = rng.nextFloat(),
                    y = rng.nextFloat(),
                    len = 0.03f + rng.nextFloat() * 0.04f,
                    speed = 1.2f + rng.nextFloat() * 0.7f
                )
            )
        }

        // Floating marine dust / plankton / micro-bubbles (screen-space normalized 0..1)
        for (i in 0 until 64) {
            val isBubble = i % 4 == 0
            dust.add(
                AmbientDust(
                    x = rng.nextFloat(),
                    y = rng.nextFloat(),
                    size = if (isBubble) 2.2f + rng.nextFloat() * 3.8f else 1.1f + rng.nextFloat() * 2.2f,
                    speedX = (rng.nextFloat() - 0.5f) * 0.025f,
                    speedY = if (isBubble) -0.05f - rng.nextFloat() * 0.04f else -0.006f + rng.nextFloat() * 0.012f,
                    alpha = if (isBubble) 0.35f + rng.nextFloat() * 0.35f else 0.16f + rng.nextFloat() * 0.25f,
                    isBubble = isBubble
                )
            )
        }
    }

    fun step(
        dt: Float,
        time: Float,
        playerX: Float,
        playerY: Float,
        playerBiting: Boolean,
        playerMutationId: String,
        onForcePlayer: (fx: Float, fy: Float) -> Unit,
        onDamagePlayer: (dmg: Float, label: String) -> Unit,
        onReward: (coins: Int, gems: Int, xp: Int, label: String) -> Unit,
        onTeleportPlayer: (nx: Float, ny: Float) -> Unit = { _, _ -> },
        onHealPlayer: (amount: Float) -> Unit = {},
        onTriggerHunterAlert: (beachX: Float) -> Unit = {}
    ) {
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) activeEventBanner = null
        }
        if (megalodonEntranceFlash > 0f) {
            megalodonEntranceFlash = (megalodonEntranceFlash - dt * 0.45f).coerceAtLeast(0f)
        }
        whirlpoolTeleportCooldown = (whirlpoolTeleportCooldown - dt).coerceAtLeast(0f)
        whirlpoolFlash = (whirlpoolFlash - dt * 1.9f).coerceAtLeast(0f)
        hunterAlertTimer = (hunterAlertTimer - dt).coerceAtLeast(0f)
        hunterSpawnCooldown = (hunterSpawnCooldown - dt).coerceAtLeast(0f)
        currentBannerCooldown = (currentBannerCooldown - dt).coerceAtLeast(0f)

        // Day-night cycle (full cycle ~180 seconds)
        if (config.enableDayNight) {
            dayProgress = (dayProgress + dt / 180f) % 1f
        } else {
            dayProgress = 0.36f
        }

        // Weather cycle
        if (config.enableWeather) {
            weatherTimer -= dt
            if (weatherTimer <= 0f) {
                weather = when (weather) {
                    WeatherType.CLEAR -> if (rng.nextFloat() < 0.45f) WeatherType.FOG else WeatherType.RAIN
                    WeatherType.FOG -> WeatherType.CLEAR
                    WeatherType.RAIN -> if (rng.nextFloat() < 0.55f) WeatherType.STORM else WeatherType.CLEAR
                    WeatherType.STORM -> WeatherType.CLEAR
                }
                weatherTimer = when (weather) {
                    WeatherType.CLEAR -> 36f + rng.nextFloat() * 18f
                    WeatherType.FOG -> 20f + rng.nextFloat() * 10f
                    WeatherType.RAIN -> 22f + rng.nextFloat() * 10f
                    WeatherType.STORM -> 18f + rng.nextFloat() * 8f
                }
                if (weather == WeatherType.STORM) {
                    postBanner("⛈️ ¡Tormenta eléctrica en el océano!", 3.2f)
                    if (discoveredIds.add("disc_storm_witness")) {
                        onReward(0, 0, 40, "¡Descubrimiento: Tormenta!")
                    }
                }
            }
            val targetIntensity = when (weather) {
                WeatherType.CLEAR -> 0f
                WeatherType.FOG -> 0.45f
                WeatherType.RAIN -> 0.72f
                WeatherType.STORM -> 1f
            }
            weatherIntensity += (targetIntensity - weatherIntensity) * (dt * 0.8f).coerceAtMost(1f)
            if (weather == WeatherType.STORM) {
                lightningTimer -= dt
                if (lightningTimer <= 0f) {
                    lightningFlash = 0.92f
                    lightningTimer = 3.5f + rng.nextFloat() * 5.0f
                }
            }
            lightningFlash = (lightningFlash - dt * 2.4f).coerceAtLeast(0f)

            val rainLimit = if (config.graphicsQuality == "BAJA") 20 else if (config.graphicsQuality == "MEDIA") 40 else rainDrops.size
            for (i in 0 until rainLimit) {
                val r = rainDrops[i]
                r.y += r.speed * dt
                r.x -= 0.14f * dt
                if (r.y > 1.05f || r.x < -0.05f) {
                    r.y = -0.05f
                    r.x = rng.nextFloat() * 1.15f
                }
            }
        } else {
            weather = WeatherType.CLEAR
            weatherIntensity = 0f
            lightningFlash = 0f
        }

        // Ambient particles
        if (config.enableParticles) {
            val dustLimit = if (config.graphicsQuality == "BAJA") 18 else if (config.graphicsQuality == "MEDIA") 38 else dust.size
            for (i in 0 until dustLimit) {
                val p = dust[i]
                p.x += (p.speedX + sin(time * 0.8f + i) * 0.008f) * dt
                p.y += p.speedY * dt
                if (p.y < -0.04f) { p.y = 1.04f; p.x = rng.nextFloat() }
                if (p.y > 1.04f) { p.y = -0.04f; p.x = rng.nextFloat() }
                if (p.x < -0.04f) p.x = 1.04f
                if (p.x > 1.04f) p.x = -0.04f
            }
        }

        // Update debris particles
        val debrisIt = debris.iterator()
        while (debrisIt.hasNext()) {
            val d = debrisIt.next()
            d.x += d.vx * dt
            d.y += d.vy * dt
            d.vx *= 0.96f
            d.vy *= 0.96f
            d.life -= dt
            if (d.life <= 0f) debrisIt.remove()
        }

        if (!config.enableEvents) return

        val cryoResist = if (playerMutationId == "mut_cryo_frost") 0.55f else 1f
        inTurboCurrent = false
        isHiddenInBubbles = false

        // 1. Turbo Marine Currents (super fast boost for escaping or ambushing!)
        for (c in currents) {
            if (kotlin.math.abs(playerX - c.x) < c.width * 0.52f && kotlin.math.abs(playerY - c.y) < c.height * 0.55f) {
                inTurboCurrent = true
                onForcePlayer(c.dirX * c.strength * (if (cryoResist < 1f) 1.15f else 1f), c.dirY * c.strength)
                if (currentBannerCooldown <= 0f) {
                    currentBannerCooldown = 4.2f
                    postBanner("💨 ¡CORRIENTE TURBO! Máxima velocidad", 1.8f)
                }
                if (discoveredIds.add("disc_current_ride")) {
                    postBanner("🌊 ¡Corriente Turbo descubierta!", 2.6f)
                    onReward(10, 0, 20, "🌊 Corriente")
                }
            }
        }

        // 2. Teleporting Whirlpools (pull you in and swallow you to another spot on the map!)
        for (wp in whirlpools) {
            wp.phase += dt * 3.8f
            val dx = wp.x - playerX
            val dy = wp.y - playerY
            val dist = hypot(dx, dy)
            if (dist < wp.radius && dist > 6f) {
                val pull = (1f - dist / wp.radius) * wp.strength * cryoResist
                val tx = -dy / dist
                val ty = dx / dist
                onForcePlayer((dx / dist) * pull * 1.15f + tx * pull * 1.05f, (dy / dist) * pull * 0.95f + ty * pull * 0.55f)
                if (discoveredIds.add("disc_whirlpool")) {
                    postBanner("🌀 ¡Remolino Portal descubierto!", 2.8f)
                    onReward(15, 0, 30, "🌀 Remolino")
                }
                if (dist < 44f && whirlpoolTeleportCooldown <= 0f) {
                    whirlpoolTeleportCooldown = 3.8f
                    whirlpoolFlash = 1.0f
                    val others = whirlpools.filter { it.id != wp.id }
                    val dest = if (others.isNotEmpty()) others[rng.nextInt(others.size)] else null
                    val destX = dest?.x ?: ((playerX + worldWidth * 0.35f) % worldWidth)
                    val destY = ((dest?.y ?: (surfaceY + 280f)) - 90f).coerceIn(surfaceY + 90f, worldHeight - 160f)
                    spawnBurst(wp.x, wp.y, Color(0xFF80D8FF), 16)
                    spawnBurst(destX, destY, Color(0xFFD500F9), 18)
                    postBanner("🌀 ¡El remolino te tragó y teletransportó!", 2.6f)
                    onTeleportPlayer(destX, destY)
                    break
                }
            }
        }

        // 3. Bubble Sanctuary Zones (rise smoothly, recover HP & hide from enemies/hunters!)
        for (g in geysers) {
            g.phase += dt * 4.2f
            if (kotlin.math.abs(playerX - g.x) < g.width * 0.72f && playerY > g.y - g.height && playerY < g.y) {
                isHiddenInBubbles = true
                onForcePlayer(sin(time * 5f + g.id) * 20f, -210f)
                bubbleHealTick += dt
                if (bubbleHealTick >= 0.45f) {
                    bubbleHealTick = 0f
                    onHealPlayer(5.5f)
                }
                if (discoveredIds.add("disc_geyser")) {
                    postBanner("🫧 ¡Zona de Burbujas Refugio descubierta!", 2.5f)
                    onReward(10, 0, 15, "🫧 Refugio")
                }
            }
        }

        // 4. Beach shoreline people flee when shark approaches & trigger Hunter Alert if too close!
        for (beach in beaches) {
            val distX = kotlin.math.abs(playerX - beach.x)
            val nearSurface = playerY < surfaceY + 240f
            val panicRange = distX < beach.width * 0.85f && nearSurface
            val alertRange = distX < beach.width * 0.56f && playerY < surfaceY + 125f

            if (alertRange && hunterSpawnCooldown <= 0f) {
                hunterAlertTimer = 18f
                hunterSpawnCooldown = 14f
                postBanner("⚠️ ¡ALERTA EN LA PLAYA! CAZADORES EN CAMINO", 3.6f)
                onTriggerHunterAlert(beach.x)
            }

            for (person in beachPeople) {
                if (person.beachId != beach.id) continue
                if (!person.alive) {
                    person.respawnTimer -= dt
                    if (person.respawnTimer <= 0f) person.alive = true
                    continue
                }
                if (panicRange) {
                    person.fleeing = true
                    person.fleeDir = if (person.x >= playerX) 1f else -1f
                    person.x = (person.x + person.fleeDir * 145f * dt).coerceIn(person.minX, person.maxX)
                    person.phase += dt * 14f
                } else {
                    person.fleeing = false
                    person.phase += dt * 3.0f
                    val drift = person.homeX - person.x
                    if (kotlin.math.abs(drift) > 4f) {
                        person.x += drift * (dt * 0.8f).coerceAtMost(1f)
                    }
                }
            }
        }

        // Submarine volcanoes erupt periodically
        for (v in volcanoes) {
            v.eruptTimer -= dt
            if (v.eruptTimer <= 0f) {
                v.erupting = !v.erupting
                v.eruptTimer = if (v.erupting) 5.5f + rng.nextFloat() * 2.5f else 9f + rng.nextFloat() * 5f
                if (v.erupting && kotlin.math.abs(playerX - v.x) < 760f) {
                    postBanner("🌋 ¡Volcán submarino en erupción!", 2.6f)
                }
            }
            val targetPlume = if (v.erupting) 320f else 55f
            v.plumeHeight += (targetPlume - v.plumeHeight) * (dt * 2.2f).coerceAtMost(1f)
            if (v.erupting && kotlin.math.abs(playerX - v.x) < 62f && playerY > v.y - v.plumeHeight && playerY < v.y) {
                onDamagePlayer(18f * dt, "Lava")
                onForcePlayer(0f, -150f)
                if (discoveredIds.add("disc_volcano")) {
                    onReward(20, 0, 35, "🌋 Volcán")
                }
            } else if (v.erupting && kotlin.math.abs(playerX - v.x) < 260f && discoveredIds.add("disc_volcano")) {
                postBanner("🌋 ¡Erupción Submarina descubierta!", 2.6f)
                onReward(20, 0, 35, "🌋 Volcán")
            }
        }

        // Secret caves grant treasure chests
        for (cave in caves) {
            if (cave.looted) {
                cave.respawnTimer -= dt
                if (cave.respawnTimer <= 0f) cave.looted = false
                continue
            }
            val d = hypot(playerX - cave.x, playerY - cave.y)
            if (d < cave.radius * 0.92f) {
                cave.looted = true
                cave.respawnTimer = 42f
                cavesLootedCount++
                spawnBurst(cave.x, cave.y - 12f, Color(0xFFFFD54F), 14)
                postBanner("🗝️ ¡Tesoro de Cueva Secreta! +28 Oro", 2.8f)
                discoveredIds.add("disc_cave_coral")
                onReward(28, 0, 40, "🗝️ +28")
            }
        }

        // Destructible barrels / supply crates / urns
        for (p in props) {
            if (p.hitFlash > 0f) p.hitFlash = (p.hitFlash - dt * 4f).coerceAtLeast(0f)
            if (!p.alive) {
                p.respawnTimer -= dt
                if (p.respawnTimer <= 0f) {
                    p.alive = true
                    p.hp = p.maxHp
                }
                continue
            }
            val d = hypot(playerX - p.x, playerY - p.y)
            if (d < p.radius + (if (playerBiting) 68f else 44f)) {
                val dmg = if (playerBiting) 60f else 18f * dt * 8f
                p.hp -= dmg
                p.hitFlash = 1f
                if (p.hp <= 0f) {
                    p.alive = false
                    p.respawnTimer = 28f
                    barrelsBrokenCount++
                    val burstColor = if (p.kind == 1) Color(0xFFFFCA28) else Color(0xFFBCAAA4)
                    spawnBurst(p.x, p.y, burstColor, 10)
                    val coinGain = if (p.kind == 1) 10 else 6
                    onReward(coinGain, 0, 14, "🪵 +$coinGain")
                    if (discoveredIds.add("disc_barrels")) {
                        postBanner("🪵 ¡Barril saqueado! Descubre 8 para el Megalodón", 2.5f)
                    }
                }
            }
        }

        // Jellyfish drift & sting
        for (j in jellyfish) {
            j.phase += dt * 1.9f
            j.x = j.anchorX + sin(j.phase * 0.65f + j.id) * 44f
            j.y = j.anchorY + cos(j.phase * 0.9f) * 30f
            if (j.stingCooldown > 0f) j.stingCooldown -= dt
            val d = hypot(playerX - j.x, playerY - j.y)
            if (d < j.radius + 32f && j.stingCooldown <= 0f) {
                j.stingCooldown = 1.6f
                onDamagePlayer(9f, "⚡")
                spawnBurst(j.x, j.y, j.color, 6)
                if (discoveredIds.add("disc_jelly_field")) {
                    postBanner("🪼 ¡Medusa Bioluminiscente descubierta!", 2.5f)
                }
            }
        }

        // Collectible Mission Relics (swim through to collect & progress 3 Lab Mission Sharks!)
        for (rel in missionRelics) {
            if (rel.collected) {
                rel.respawnTimer -= dt
                if (rel.respawnTimer <= 0f) rel.collected = false
                continue
            }
            val d = hypot(playerX - rel.x, playerY - rel.y)
            if (d < 82f) {
                rel.collected = true
                rel.respawnTimer = 46f
                val key: String
                val name: String
                val color: Color
                val gemGain: Int
                when (rel.kind) {
                    0 -> { key = "gold"; name = "Perla Dorada"; color = Color(0xFFFFD600); gemGain = 2 }
                    1 -> { key = "atlantis"; name = "Reliquia Atlante"; color = Color(0xFF00E5FF); gemGain = 2 }
                    else -> { key = "void"; name = "Núcleo Abisal"; color = Color(0xFFE040FB); gemGain = 3 }
                }
                val token = "rel_${key}_${matchSeed}_${rel.id}_r${relicPickupSeq++}"
                discoveredIds.add(token)
                spawnBurst(rel.x, rel.y, color, 16)
                postBanner("✨ ¡$name recolectada! +$gemGain💎 (Misión Lab)", 2.8f)
                onReward(12, gemGain, 45, "✨ $name +$gemGain💎")
            }
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
        val cap = if (config.graphicsQuality == "BAJA") (count / 2).coerceAtLeast(4) else count
        for (i in 0 until cap) {
            if (debris.size >= 70) break
            val ang = rng.nextFloat() * 2f * PI.toFloat()
            val spd = 70f + rng.nextFloat() * 145f
            debris.add(
                OceanDebris(
                    x = x,
                    y = y,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd - 20f,
                    life = 0.55f + rng.nextFloat() * 0.35f,
                    maxLife = 0.9f,
                    size = 4f + rng.nextFloat() * 5f,
                    color = color
                )
            )
        }
    }
}
