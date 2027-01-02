package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.North
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.GameRoomEntity
import com.example.data.SettingsEntity
import com.example.firebase.CloudRoomPlayer
import com.example.game.BiomeRenderer.drawBiomeSkyAndHorizon
import com.example.game.BiomeRenderer.drawBiomeWaterAndStructures
import com.example.game.ColorFilterHelper
import com.example.game.FaunaRenderer.drawFauna
import com.example.game.GameWorldState
import com.example.game.HudSnapshot
import com.example.game.OceanEffectConfig
import com.example.game.OceanEvolutionRenderer.drawAtmosphereBack
import com.example.game.OceanEvolutionRenderer.drawAtmosphereFront
import com.example.game.OceanEvolutionRenderer.drawEnvironmentEvents
import com.example.game.OceanEvolutionRenderer.drawSharkShadow
import com.example.game.SharkRenderer.drawBoss
import com.example.game.SharkRenderer.drawShark
import com.example.game.StaffModeConfig
import com.example.game.TrailRenderer.drawTrailParticle
import com.example.game.TrailRenderer.drawTrailWake
import com.example.game.rememberSharkSprites
import com.example.ui.components.StaffModeModal
import com.example.ui.components.formatRoleTagText
import com.example.ui.components.isPrivilegedRole
import com.example.ui.components.roleTagStyle
import com.example.ui.theme.AbyssVoid
import com.example.ui.theme.GlassPanelBg
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    gameMode: GameMode,
    startBiomeId: String,
    activeRoom: GameRoomEntity? = null,
    soundManager: SoundManager,
    staffConfig: StaffModeConfig = StaffModeConfig(),
    onSaveStaffConfig: (StaffModeConfig) -> Unit = {},
    onSaveSettings: (SettingsEntity) -> Unit = {},
    remotePlayers: List<CloudRoomPlayer> = emptyList(),
    selfUid: String? = null,
    onSyncPresence: (Float, Float, Float, Int, Int, Int) -> Unit = { _, _, _, _, _, _ -> },
    onLeavePresence: () -> Unit = {},
    onMatchFinished: (
        coins: Int, gems: Int, xp: Int, kills: Int, bossKills: Int, mmrDelta: Int, won: Boolean,
        consumed: List<String>, barrelsBroken: Int, cavesLooted: Int, newDiscoveries: Set<String>
    ) -> Unit,
    onExit: () -> Unit,
    activeClanWar: com.example.data.ClanWarState? = null,
    clanWarResult: com.example.data.ClanWarResult? = null,
    onUpdateClanWarLiveKills: (Int, Int) -> Unit = { _, _ -> },
    onClanWarRoundFinished: (Boolean, Int, Int) -> Unit = { _, _, _ -> },
    onClanWarRematch: () -> Unit = {},
    onClanWarResultClose: () -> Unit = {}
) {
    val effectiveStartBiomeId = activeClanWar?.settings?.mapBiomeId?.takeIf { it.isNotBlank() }
        ?: activeRoom?.biomeId?.takeIf { it.isNotBlank() }
        ?: startBiomeId
    val world = remember(account.id, gameMode, effectiveStartBiomeId, activeRoom?.id, activeRoom?.matchType, activeClanWar?.roundNumber, activeClanWar?.settings?.matchTimeSec) {
        GameWorldState(
            account = account,
            gameMode = gameMode,
            startBiomeId = effectiveStartBiomeId,
            graphicsQuality = settings.graphicsQuality,
            sensitivity = settings.sensitivity,
            sound = soundManager,
            roomMaxPlayers = activeClanWar?.settings?.maxPerClan?.times(2) ?: activeRoom?.maxPlayers ?: 8,
            matchType = activeRoom?.matchType ?: "DEATHMATCH",
            isClanWar = activeClanWar != null,
            clanWarDurationSec = activeClanWar?.settings?.matchTimeSec ?: 120
        )
    }
    val isStaff = isPrivilegedRole(account.role)
    var showStaffModal by remember { mutableStateOf(false) }

    LaunchedEffect(staffConfig, world) {
        world.staffConfig = staffConfig
    }
    LaunchedEffect(remotePlayers, selfUid, world) {
        world.syncRemotePlayers(remotePlayers, selfUid)
    }

    val sharkSprites = rememberSharkSprites()
    var tick by remember { mutableIntStateOf(0) }
    var hud by remember { mutableStateOf(world.toHudSnapshot()) }
    var rewardSaved by remember { mutableStateOf(false) }
    var joyKnob by remember { mutableStateOf(Offset.Zero) }
    var showFullMap by remember { mutableStateOf(false) }
    val lang = settings.language

    LaunchedEffect(
        settings.enableWeatherEffects,
        settings.enableVolumetricRays,
        settings.enableEnvParticles,
        settings.enableEnvEvents,
        settings.enableDayNightCycle,
        settings.graphicsQuality,
        world
    ) {
        world.oceanEnv.config = OceanEffectConfig(
            enableWeather = settings.enableWeatherEffects,
            enableVolumetricRays = settings.enableVolumetricRays,
            enableParticles = settings.enableEnvParticles,
            enableEvents = settings.enableEnvEvents,
            enableDayNight = settings.enableDayNightCycle,
            graphicsQuality = settings.graphicsQuality
        )
    }

    BackHandler {
        if (!rewardSaved && (world.coinsEarned > 0 || world.kills > 0 || world.oceanEnv.barrelsBrokenCount > 0 || world.oceanEnv.cavesLootedCount > 0)) {
            rewardSaved = true
            onMatchFinished(
                world.coinsEarned, world.gemsEarned, world.xpEarned,
                world.kills, world.bossKills, world.mmrDelta, world.isVictory, world.consumedBoosters(),
                world.oceanEnv.barrelsBrokenCount, world.oceanEnv.cavesLootedCount, world.oceanEnv.discoveredIds.toSet()
            )
        }
        onLeavePresence()
        onExit()
    }

    LaunchedEffect(world) {
        if (world.isOnlineMode) {
            onSyncPresence(
                world.playerX,
                world.playerY,
                world.playerAngle,
                world.hp.toInt(),
                world.maxHp.toInt(),
                world.kills * 100 + world.coinsEarned
            )
        }
        var lastNanos = 0L
        var hudAccum = 0f
        var syncAccum = 0f
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                lastNanos = nanos
                world.step(dt)
                tick++
                hudAccum += dt
                if (hudAccum >= 0.08f || world.isGameOver) {
                    hudAccum = 0f
                    hud = world.toHudSnapshot()
                    if (activeClanWar != null && !world.isGameOver) {
                        // Real player combat only — zero fake bot rival kills!
                        onUpdateClanWarLiveKills(world.kills, world.respawnsCount)
                    }
                }
                syncAccum += dt
                if (syncAccum >= 0.35f && world.isOnlineMode && !world.isGameOver) {
                    syncAccum = 0f
                    onSyncPresence(
                        world.playerX,
                        world.playerY,
                        world.playerAngle,
                        world.hp.toInt(),
                        world.maxHp.toInt(),
                        world.kills * 100 + world.coinsEarned
                    )
                }
            }
        }
    }

    LaunchedEffect(hud.isGameOver) {
        if (hud.isGameOver && !rewardSaved) {
            rewardSaved = true
            onMatchFinished(
                world.coinsEarned, world.gemsEarned, world.xpEarned,
                world.kills, world.bossKills, world.mmrDelta, world.isVictory, world.consumedBoosters(),
                world.oceanEnv.barrelsBrokenCount, world.oceanEnv.cavesLootedCount, world.oceanEnv.discoveredIds.toSet()
            )
            if (activeClanWar != null) {
                val rivalKills = world.respawnsCount
                val wonRound = hud.isVictory || world.kills >= rivalKills
                onClanWarRoundFinished(wonRound, world.kills, rivalKills)
            }
        }
    }

    val worldColorPaint = remember(settings.colorSaturation, settings.colorVibrance) {
        if (ColorFilterHelper.isNeutral(settings.colorSaturation, settings.colorVibrance)) null
        else ColorFilterHelper.buildPaint(settings.colorSaturation, settings.colorVibrance)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssVoid)
    ) {
        // FULL-BLEED 2D HD OCEAN CANVAS
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(settings.controlMode) {
                    if (settings.controlMode == "TOUCH") {
                        detectDragGestures(
                            onDragEnd = { world.joyX = 0f; world.joyY = 0f },
                            onDragCancel = { world.joyX = 0f; world.joyY = 0f },
                            onDrag = { change, _ ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = (change.position.x - cx) / 160f
                                val dy = (change.position.y - cy) / 160f
                                val mag = hypot(dx, dy).coerceAtLeast(1f)
                                world.joyX = dx / mag
                                world.joyY = dy / mag
                            }
                        )
                    } else {
                        detectTapGestures { world.triggerBite() }
                    }
                }
        ) {
            if (size.width <= 1f || size.height <= 1f) return@Canvas
            val activePaint = worldColorPaint
            if (activePaint != null) {
                drawContext.canvas.saveLayer(Rect(0f, 0f, size.width, size.height), activePaint)
            }
            // Read tick so Compose redraws every frame
            val frameTick = tick
            val shakeX = if (world.screenShake > 0f) (Random.nextFloat() - 0.5f) * world.screenShake * 1.4f else 0f
            val shakeY = if (world.screenShake > 0f) (Random.nextFloat() - 0.5f) * world.screenShake * 1.4f else 0f
            val camX = world.playerX - size.width * 0.45f + shakeX
            val minCamY = GameCatalog.SKY_MIN_Y - 120f
            val maxCamY = (GameCatalog.WORLD_HEIGHT - size.height).coerceAtLeast(minCamY)
            val camY = (world.playerY - size.height * 0.5f).coerceIn(minCamY, maxCamY) + shakeY

            val effectiveBiomeId = activeRoom?.biomeId?.takeIf { it.isNotBlank() } ?: startBiomeId
            val biome = if (effectiveBiomeId == "endless_sea") {
                GameCatalog.biomeAt(world.playerX)
            } else {
                GameCatalog.biomes.find { it.id == effectiveBiomeId } ?: GameCatalog.biomes.first()
            }
            val surfaceScreenY = GameCatalog.SURFACE_Y - camY

            // Seamless procedural biome sky, ocean water gradient, and seabed terrain (no mirrored photo backdrop!)
            drawBiomeSkyAndHorizon(
                biome = biome,
                world = world,
                camX = camX,
                surfaceScreenY = surfaceScreenY,
                graphicsQuality = settings.graphicsQuality
            )
            drawBiomeWaterAndStructures(
                biome = biome,
                world = world,
                camX = camX,
                camY = camY,
                surfaceScreenY = surfaceScreenY,
                graphicsQuality = settings.graphicsQuality
            )
            // Glowing Neon Arena Boundary Walls for Clan War matches
            if (world.isClanWar) {
                val leftWallX = world.arenaMinX - camX
                val rightWallX = world.arenaMaxX - camX
                listOf(leftWallX to Color(0xFF00E5FF), rightWallX to Color(0xFFD500F9)).forEach { (wx, wallColor) ->
                    if (wx >= -140f && wx <= size.width + 140f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, wallColor.copy(alpha = 0.28f), wallColor.copy(alpha = 0.72f), wallColor.copy(alpha = 0.28f), Color.Transparent),
                                startX = wx - 42f,
                                endX = wx + 42f
                            ),
                            topLeft = Offset(wx - 42f, 0f),
                            size = Size(84f, size.height)
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(wx, 0f),
                            end = Offset(wx, size.height),
                            strokeWidth = 3.2f
                        )
                        drawLine(
                            color = wallColor,
                            start = Offset(wx, 0f),
                            end = Offset(wx, size.height),
                            strokeWidth = 9f,
                            alpha = 0.55f
                        )
                    }
                }
            }

            // Ocean Evolution: dynamic sky, clouds, day/night tint, volumetric rays, refraction, waves & swaying kelp
            drawAtmosphereBack(
                env = world.oceanEnv,
                camX = camX,
                camY = camY,
                surfaceScreenY = surfaceScreenY,
                time = world.worldTime,
                zoom = 1f
            )

            // Ocean Evolution: marine currents, whirlpools, erupting volcanoes, secret caves, bubble geysers, destructibles & jellyfish
            drawEnvironmentEvents(
                env = world.oceanEnv,
                camX = camX,
                camY = camY,
                zoom = 1f,
                time = world.worldTime
            )

            // Fauna & Hostile NPCs
            world.fauna.forEach { f ->
                val dx = world.signedWrapDx(camX + size.width / 2f, f.x)
                val sx = dx + size.width / 2f
                val sy = f.y - camY
                if (sx in -200f..(size.width + 200f) && sy in -180f..(size.height + 180f)) {
                    drawFauna(f = f, sx = sx, sy = sy, worldTime = world.worldTime)
                } else if (f.kind == com.example.game.FaunaKind.GEM_FISH) {
                    // Glowing golden-cyan directional arrow guiding players to the rare Gem Fish (+10 gems)!
                    val dy = sy - size.height / 2f
                    val ang = atan2(dy, dx)
                    val ax = (size.width / 2f + cos(ang) * (size.width * 0.43f)).coerceIn(58f, size.width - 58f)
                    val ay = (size.height / 2f + sin(ang) * (size.height * 0.4f)).coerceIn(106f, size.height - 128f)
                    drawCircle(Color(0xDD04253B), 20f, Offset(ax, ay))
                    drawCircle(Color(0xFFFFEA00), 20f, Offset(ax, ay), style = Stroke(width = 2.6f))
                    drawCircle(Color(0xFF00E5FF), 8f, Offset(ax + cos(ang) * 7f, ay + sin(ang) * 7f))
                }
            }

            // Bosses
            world.bosses.forEach { b ->
                if (!b.alive) return@forEach
                val dx = world.signedWrapDx(camX + size.width / 2f, b.x)
                val sx = dx + size.width / 2f
                val sy = b.y - camY
                if (sx in -260f..(size.width + 260f) && sy in -260f..(size.height + 260f)) {
                    drawBoss(
                        spec = GameCatalog.bossById(b.bossId),
                        sprites = sharkSprites,
                        center = Offset(sx, sy),
                        phase = b.phase,
                        scale = 1.0f,
                        hpRatio = (b.hp / b.maxHp).coerceIn(0f, 1f)
                    )
                }
            }

            // Rival AI Sharks
            world.rivals.forEach { r ->
                val dx = world.signedWrapDx(camX + size.width / 2f, r.x)
                val sx = dx + size.width / 2f
                val sy = r.y - camY
                if (sx in -200f..(size.width + 200f) && sy in -180f..(size.height + 180f)) {
                    val spec = GameCatalog.sharkById(r.sharkId)
                    val flipY = cos(r.angle) < 0f
                    // Pulsing elemental aura & speed lines when a bot casts a power or dashes!
                    if (r.activePowerTimer > 0f || r.dashTimer > 0f) {
                        val pulse = 0.86f + sin(world.worldTime * 11f + r.id) * 0.14f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(r.activePowerColor.copy(alpha = 0.42f), r.activePowerColor.copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(sx, sy),
                                radius = 112f * spec.scale * pulse
                            ),
                            radius = 112f * spec.scale * pulse,
                            center = Offset(sx, sy)
                        )
                        if (r.dashTimer > 0f) {
                            for (s in -1..1) {
                                val perpX = -sin(r.angle) * s * 22f
                                val perpY = cos(r.angle) * s * 22f
                                val tailEndX = sx - cos(r.angle) * 120f + perpX
                                val tailEndY = sy - sin(r.angle) * 120f + perpY
                                drawLine(
                                    color = r.activePowerColor.copy(alpha = 0.72f),
                                    start = Offset(sx + perpX, sy + perpY),
                                    end = Offset(tailEndX, tailEndY),
                                    strokeWidth = 4f
                                )
                            }
                        }
                    }
                    drawSharkShadow(Offset(sx, sy), spec.scale * 0.85f, 0.24f)
                    drawShark(
                        spec = spec,
                        sprites = sharkSprites,
                        center = Offset(sx, sy),
                        angleRad = r.angle,
                        scale = spec.scale * 0.85f,
                        flipY = flipY,
                        swimPhase = r.phase,
                        biteAmount = (r.biteTimer / 0.3f).coerceIn(0f, 1f),
                        shieldActive = r.shieldTimer > 0f,
                        frozen = r.freezeTimer > 0f,
                        venomized = r.venomTimer > 0f
                    )
                    // HP bar & name (plus glowing @tag for real online players!)
                    val bw = if (r.isRemotePlayer) 88f else 72f
                    val hpRatio = (r.hp / r.maxHp).coerceIn(0f, 1f)
                    drawRoundRect(Color(0xAA000000), Offset(sx - bw / 2f, sy - 62f), Size(bw, 8f), CornerRadius(4f, 4f))
                    drawRoundRect(if (r.isRemotePlayer) SharkEmerald else SharkRuby, Offset(sx - bw / 2f, sy - 62f), Size(bw * hpRatio, 8f), CornerRadius(4f, 4f))
                    if (r.isRemotePlayer) {
                        val rStyle = roleTagStyle(r.role, r.customTag)
                        val rTag = formatRoleTagText(r.role, r.customTag)
                        val pillW = (rTag.length * 11.5f + 24f).coerceAtLeast(88f)
                        val pillY = sy - 98f
                        drawRoundRect(
                            color = rStyle.darkBg.copy(alpha = 0.9f),
                            topLeft = Offset(sx - pillW / 2f, pillY - 12f),
                            size = Size(pillW, 22f),
                            cornerRadius = CornerRadius(11f, 11f)
                        )
                        drawRoundRect(
                            color = rStyle.primary,
                            topLeft = Offset(sx - pillW / 2f, pillY - 12f),
                            size = Size(pillW, 22f),
                            cornerRadius = CornerRadius(11f, 11f),
                            style = Stroke(width = 1.8f)
                        )
                        drawContext.canvas.nativeCanvas.drawText(
                            rTag,
                            sx,
                            pillY + 5f,
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.rgb(
                                    (rStyle.highlight.red * 255).toInt(),
                                    (rStyle.highlight.green * 255).toInt(),
                                    (rStyle.highlight.blue * 255).toInt()
                                )
                                textSize = 15f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                            }
                        )
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        if (r.isRemotePlayer) "● ${r.name}" else r.name,
                        sx,
                        sy - 68f,
                        android.graphics.Paint().apply {
                            color = if (r.isRemotePlayer) android.graphics.Color.rgb(120, 255, 220) else android.graphics.Color.WHITE
                            textSize = if (r.isRemotePlayer) 23f else 22f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                            setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
                        }
                    )
                } else if (r.isRemotePlayer) {
                    // Off-screen directional indicator arrow for real online players so players can always locate each other
                    val dy = sy - size.height / 2f
                    val distPx = hypot(dx, dy)
                    val ang = atan2(dy, dx)
                    val marginX = 56f
                    val marginYTop = 104f
                    val marginYBot = 128f
                    val ax = (size.width / 2f + cos(ang) * (size.width * 0.44f))
                        .coerceIn(marginX, size.width - marginX)
                    val ay = (size.height / 2f + sin(ang) * (size.height * 0.42f))
                        .coerceIn(marginYTop, size.height - marginYBot)
                    drawCircle(Color(0xCC032238), 18f, Offset(ax, ay))
                    drawCircle(SharkCyan, 18f, Offset(ax, ay), style = Stroke(width = 2.4f))
                    val tip = Offset(ax + cos(ang) * 12f, ay + sin(ang) * 12f)
                    val left = Offset(ax + cos(ang + 2.35f) * 8.5f, ay + sin(ang + 2.35f) * 8.5f)
                    val right = Offset(ax + cos(ang - 2.35f) * 8.5f, ay + sin(ang - 2.35f) * 8.5f)
                    val arrowPath = Path().apply {
                        moveTo(tip.x, tip.y)
                        lineTo(left.x, left.y)
                        lineTo(right.x, right.y)
                        close()
                    }
                    drawPath(arrowPath, color = SharkEmerald)
                    val distMeters = (distPx / 28f).toInt().coerceAtLeast(1)
                    drawContext.canvas.nativeCanvas.drawText(
                        "${r.name.take(10)} ${distMeters}m",
                        ax,
                        ay + 34f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.rgb(120, 255, 220)
                            textSize = 17f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                            setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
                        }
                    )
                }
            }

            // Player Shark!
            val px = world.playerX - camX
            val py = world.playerY - camY
            val pFlip = cos(world.playerAngle) < 0f
            val inGameScale = if (world.sharkSpec.isGod) world.sharkSpec.scale * 1.14f else world.sharkSpec.scale * 0.92f
            val tagStyle = roleTagStyle(account.role, account.customTag)
            val roleTier = com.example.data.staffTierOf(account.role)
            val isCreatorRole = roleTier.level >= com.example.data.StaffTier.CO_OWNER.level
            // Animated colored aura ring around player shark matching their role tag!
            if (roleTier.level >= com.example.data.StaffTier.VIP.level) {
                val pulse = 0.85f + sin(world.worldTime * (if (isCreatorRole) 5.5f else 3.2f)) * 0.15f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tagStyle.primary.copy(alpha = if (isCreatorRole) 0.36f else 0.22f), Color.Transparent),
                        center = Offset(px, py),
                        radius = 128f * inGameScale * pulse
                    ),
                    radius = 128f * inGameScale * pulse,
                    center = Offset(px, py)
                )
            }
            val trailTailDist = 76f * inGameScale
            drawTrailWake(
                trailId = account.selectedTrailId,
                tailPos = Offset(
                    px - cos(world.playerAngle) * trailTailDist,
                    py - sin(world.playerAngle) * trailTailDist
                ),
                swimAngleRad = world.playerAngle,
                timeSec = world.worldTime,
                scale = inGameScale.coerceIn(0.65f, 1.45f),
                isLobby = false
            )
            drawSharkShadow(Offset(px, py), inGameScale, 0.30f)
            drawShark(
                spec = world.sharkSpec,
                sprites = sharkSprites,
                skinId = account.selectedSkinId,
                decorId = account.selectedDecorId,
                center = Offset(px, py),
                angleRad = world.playerAngle,
                scale = inGameScale,
                flipY = pFlip,
                swimPhase = world.swimPhase,
                biteAmount = (world.biteTimer / 0.35f).coerceIn(0f, 1f),
                shieldActive = world.shieldTimer > 0f,
                ghostAlpha = if (world.oceanEnv.isHiddenInBubbles) 0.42f else 1f,
                mutationId = account.selectedMutationId,
                turnVelocity = if (pFlip) -world.playerTurnRate else world.playerTurnRate
            )
            // Animated Role @Tag Pill drawn right above the player shark inside the game!
            val tagText = formatRoleTagText(account.role, account.customTag)
            val tagY = py - (74f * inGameScale).coerceAtLeast(66f)
            val tagW = (tagText.length * 14f + 34f).coerceAtLeast(116f)
            val tagH = 30f
            val shimmerX = px - tagW / 2f + ((world.worldTime * (if (isCreatorRole) 140f else 80f)) % tagW)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(tagStyle.darkBg, tagStyle.secondary.copy(alpha = 0.8f), tagStyle.highlight.copy(alpha = 0.5f), tagStyle.darkBg),
                    startX = shimmerX - 60f,
                    endX = shimmerX + 60f
                ),
                topLeft = Offset(px - tagW / 2f, tagY - tagH / 2f),
                size = Size(tagW, tagH),
                cornerRadius = CornerRadius(15f, 15f)
            )
            drawRoundRect(
                color = if (isCreatorRole) tagStyle.highlight else tagStyle.primary,
                topLeft = Offset(px - tagW / 2f, tagY - tagH / 2f),
                size = Size(tagW, tagH),
                cornerRadius = CornerRadius(15f, 15f),
                style = Stroke(width = if (isCreatorRole) 3f else 2f)
            )
            drawContext.canvas.nativeCanvas.drawText(
                if (isCreatorRole) "★ $tagText" else tagText,
                px,
                tagY + 8f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.rgb(
                        (tagStyle.highlight.red * 255).toInt(),
                        (tagStyle.highlight.green * 255).toInt(),
                        (tagStyle.highlight.blue * 255).toInt()
                    )
                    textSize = 21f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    setShadowLayer(6f, 0f, 1f, android.graphics.Color.BLACK)
                }
            )

            // Glowing Elemental Comet Projectiles
            world.projectiles.forEach { p ->
                val dx = world.signedWrapDx(camX + size.width / 2f, p.x)
                val sx = dx + size.width / 2f
                val sy = p.y - camY
                if (sx in -80f..(size.width + 80f)) {
                    val speed = hypot(p.vx, p.vy).coerceAtLeast(1f)
                    val nx = p.vx / speed
                    val ny = p.vy / speed
                    val tailX = sx - nx * 42f
                    val tailY = sy - ny * 42f
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, p.color.copy(alpha = 0.72f), Color.White),
                            start = Offset(tailX, tailY),
                            end = Offset(sx, sy)
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(sx, sy),
                        strokeWidth = p.radius * 1.45f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, p.color, Color.Transparent),
                            center = Offset(sx, sy),
                            radius = p.radius * 2.4f
                        ),
                        radius = p.radius * 2.4f,
                        center = Offset(sx, sy)
                    )
                    drawCircle(Color.White, p.radius * 0.58f, Offset(sx, sy))
                }
            }

            // Particles, Sparks, Energy Bolts & Double Concentric Shockwave Rings
            world.particles.forEach { pt ->
                val dx = world.signedWrapDx(camX + size.width / 2f, pt.x)
                val sx = dx + size.width / 2f
                val sy = pt.y - camY
                val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                when (pt.effectType) {
                    "RING" -> {
                        val expand = 1f - alpha * 0.82f
                        val rOuter = pt.radius * expand
                        val rInner = rOuter * 0.72f
                        drawCircle(
                            pt.color.copy(alpha = alpha * 0.75f),
                            rOuter,
                            Offset(sx, sy),
                            style = Stroke(width = (10f * alpha).coerceAtLeast(1.5f))
                        )
                        drawCircle(
                            Color.White.copy(alpha = alpha * 0.65f),
                            rInner,
                            Offset(sx, sy),
                            style = Stroke(width = (4f * alpha).coerceAtLeast(1f))
                        )
                    }
                    "SPARK" -> {
                        val len = pt.radius * 2.6f * (0.4f + alpha * 0.6f)
                        val ex = sx - cos(pt.angle) * len
                        val ey = sy - sin(pt.angle) * len
                        drawLine(
                            color = pt.color.copy(alpha = alpha),
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = (pt.radius * 0.75f * alpha).coerceAtLeast(1.5f)
                        )
                        drawCircle(Color.White.copy(alpha = alpha * 0.9f), (pt.radius * 0.35f * alpha).coerceAtLeast(1f), Offset(sx, sy))
                    }
                    "BOLT" -> {
                        val r = pt.radius * (0.6f + alpha * 0.9f)
                        val diamond = Path().apply {
                            moveTo(sx, sy - r)
                            lineTo(sx + r * 0.55f, sy)
                            lineTo(sx, sy + r)
                            lineTo(sx - r * 0.55f, sy)
                            close()
                        }
                        drawPath(diamond, color = pt.color.copy(alpha = alpha * 0.9f))
                        drawCircle(Color.White.copy(alpha = alpha * 0.85f), r * 0.35f, Offset(sx, sy))
                    }
                    "NEON_DROP" -> {
                        val r = (pt.radius * (0.45f + alpha * 0.75f)).coerceAtLeast(2f)
                        val tailLen = r * 2.2f
                        val ex = sx - cos(pt.angle) * tailLen
                        val ey = sy - sin(pt.angle) * tailLen
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(pt.color.copy(alpha = alpha * 0.65f), Color.Transparent),
                                center = Offset(sx, sy),
                                radius = r * 2.4f
                            ),
                            radius = r * 2.4f,
                            center = Offset(sx, sy)
                        )
                        drawLine(
                            color = pt.color.copy(alpha = alpha * 0.85f),
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = r * 1.1f
                        )
                        drawCircle(pt.color.copy(alpha = alpha), r, Offset(sx, sy))
                        drawCircle(Color.White.copy(alpha = alpha * 0.7f), r * 0.36f, Offset(sx, sy))
                    }
                    "BUBBLE_RING", "FLAME", "CRYSTAL", "STAR", "PETAL", "VOID_ORB", "EMOJI" -> {
                        drawTrailParticle(pt, sx, sy, alpha)
                    }
                    else -> {
                        drawCircle(pt.color.copy(alpha = alpha), pt.radius * alpha, Offset(sx, sy))
                    }
                }
            }

            // Floating Combat / Coin Numbers
            world.floatTexts.forEach { ft ->
                val dx = world.signedWrapDx(camX + size.width / 2f, ft.x)
                val sx = dx + size.width / 2f
                val sy = ft.y - camY
                drawContext.canvas.nativeCanvas.drawText(
                    ft.text,
                    sx,
                    sy,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(
                            ((ft.life).coerceIn(0f, 1f) * 255).toInt(),
                            (ft.color.red * 255).toInt(),
                            (ft.color.green * 255).toInt(),
                            (ft.color.blue * 255).toInt()
                        )
                        textSize = 30f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                        setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
                    }
                )
            }
            // Ocean Evolution: foreground marine dust, micro-bubbles, fog, rain, lightning & Megalodón entrance
            drawAtmosphereFront(
                env = world.oceanEnv,
                surfaceScreenY = surfaceScreenY,
                time = world.worldTime
            )

            // Whirlpool teleport violet vortex flash
            val wpFlash = world.oceanEnv.whirlpoolFlash.coerceIn(0f, 1f)
            if (wpFlash > 0.02f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x00E040FB), Color(0xFF7C4DFF).copy(alpha = wpFlash * 0.65f)),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.maxDimension * 0.7f
                    ),
                    size = size
                )
            }

            if (activePaint != null) {
                drawContext.canvas.restore()
            }
            @Suppress("UNUSED_EXPRESSION") frameTick
        }

        // TOP HUD BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Exit + Staff (if privileged) + HP + Biome
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (!rewardSaved) {
                            rewardSaved = true
                            onMatchFinished(
                                world.coinsEarned, world.gemsEarned, world.xpEarned,
                                world.kills, world.bossKills, world.mmrDelta, world.isVictory, world.consumedBoosters(),
                                world.oceanEnv.barrelsBrokenCount, world.oceanEnv.cavesLootedCount, world.oceanEnv.discoveredIds.toSet()
                            )
                        }
                        onLeavePresence()
                        onExit()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GlassPanelBg)
                        .border(1.5.dp, GlassPanelBorder, CircleShape)
                        .testTag("game_exit_button")
                ) {
                    Icon(Icons.Rounded.ExitToApp, contentDescription = "Exit", tint = TextPrimary)
                }
                if (isStaff) {
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xDD4B0A18), Color(0xDD8C152B))))
                            .border(1.5.dp, if (staffConfig.isAnyActive) Color(0xFF00FFB7) else Color(0xFFFF4064), RoundedCornerShape(14.dp))
                            .clickable { showStaffModal = true }
                            .padding(horizontal = 11.dp)
                            .testTag("game_staff_button")
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = "Staff Menu", tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                        Text(
                            "STAFF",
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 11.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (staffConfig.isAnyActive) SharkEmerald else Color(0xFF78909C))
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                val activePreset = ColorFilterHelper.activePresetLabel(settings.colorSaturation)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPanelBg)
                        .border(
                            1.4.dp,
                            if (activePreset == "ULTRA") Color(0xFFFF6D3B)
                            else if (activePreset == "HD VIVO") SharkGold
                            else GlassPanelBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            val next = ColorFilterHelper.nextPreset(settings.colorSaturation)
                            soundManager.playClick()
                            onSaveSettings(
                                settings.copy(
                                    colorSaturation = next.saturation,
                                    colorVibrance = next.vibrance
                                )
                            )
                        }
                        .padding(horizontal = 9.dp)
                        .testTag("btn_live_hd_color")
                ) {
                    Text(
                        "🎨 $activePreset",
                        color = if (activePreset == "ULTRA") Color(0xFFFFAB91)
                        else if (activePreset == "HD VIVO") SharkGold
                        else Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 10.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPanelBg)
                        .border(1.dp, GlassPanelBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            (if (isStaff && staffConfig.isAnyActive) "🛡 " else "") +
                                (if (world.sharkSpec.isGod) "⚡ " else "") +
                                (if (lang == "EN") world.sharkSpec.nameEn else world.sharkSpec.nameEs),
                            color = if (world.sharkSpec.isGod) SharkGold else TextPrimary,
                            fontFamily = SharkDisplayFont,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (lang == "EN") hud.biomeNameEn else hud.biomeNameEs,
                            color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 11.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        val gfSec = hud.gemFishTimerSec.toInt().coerceAtLeast(0)
                        val gfMm = gfSec / 60
                        val gfSs = gfSec % 60
                        Text(
                            if (hud.gemFishActive) "💎 ¡PEZ ACTIVO!"
                            else "💎 ${"%d:%02d".format(gfMm, gfSs)}",
                            color = if (hud.gemFishActive) Color(0xFFFFEA00) else Color(0xFF80FFFF),
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (hud.gemFishActive) Color(0xCC4A3200) else Color(0x9902263A))
                                .border(1.dp, if (hud.gemFishActive) Color(0xFFFFEA00) else SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    val ratio = (hud.hp / hud.maxHp).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .width(170.dp)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0A1926))
                            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(6.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(12.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        if (ratio > 0.35f) listOf(SharkEmerald, Color(0xFF76FF03))
                                        else listOf(SharkRuby, Color(0xFFFF8A80))
                                    )
                                )
                        )
                    }
                }
            }

            // Center: Live Clan War Scoreboard OR Ranked Timer + Boss Health Bar
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (activeClanWar != null) {
                    com.example.ui.components.ClanWarLiveHud(
                        war = activeClanWar,
                        timeLeftSec = hud.timeLeftSec,
                        lang = lang
                    )
                } else if (gameMode != GameMode.SINGLE_PLAYER || activeRoom != null) {
                    val mins = (hud.timeLeftSec / 60).toInt()
                    val secs = (hud.timeLeftSec % 60).toInt()
                    Box(
                        modifier = Modifier
                            .widthIn(max = 310.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPanelBg)
                            .border(1.5.dp, SharkGold, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        val mapLabel = (if (lang == "EN") hud.biomeNameEn else hud.biomeNameEs).substringBefore(" ").uppercase()
                        val roomLabel = activeRoom?.let { "${it.name.take(18)} ($mapLabel • ${it.maxPlayers}J) • " } ?: "$mapLabel • "
                        val modeLabel = if (gameMode == GameMode.RANKED) "RANKED" else "ONLINE"
                        val typeShort = if ((activeRoom?.matchType ?: "DEATHMATCH") == "SUPERVIVENCIA") "SUP" else "DM"
                        Text(
                            if (hud.isOnlineMode) "$roomLabel$modeLabel·$typeShort • ${hud.realPlayerCount}J  %d:%02d".format(mins, secs)
                            else "${roomLabel}BOTS",
                            color = SharkGold,
                            fontFamily = SharkDisplayFont,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (hud.activeBossNameEs != null) {
                    Spacer(Modifier.height(6.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC2A0810))
                            .border(1.5.dp, SharkRuby, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text(
                            "☠ ${if (lang == "EN") hud.activeBossNameEn else hud.activeBossNameEs}",
                            color = Color(0xFFFFD54F), fontFamily = SharkDisplayFont, fontSize = 12.sp
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(200.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFF1A0408))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(hud.activeBossHpRatio)
                                    .height(10.dp)
                                    .background(Brush.horizontalGradient(listOf(SharkRuby, Color(0xFFFF9100))))
                            )
                        }
                    }
                }
            }

            // Right: Coins, Kills & Animated Kill Feed
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPanelBg)
                            .border(1.dp, GlassPanelBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("🪙 +${hud.coinsEarned}", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                        Text("⚔ ${hud.kills} KO  •  +${hud.xpEarned} XP", color = TextSecondary, fontSize = 10.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    // Compact biome bar across the 8 biomes
                    Box(
                        modifier = Modifier
                            .width(92.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC021222))
                            .border(1.dp, SharkCyan, RoundedCornerShape(8.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            GameCatalog.biomes.forEachIndexed { idx, b ->
                                val segW = size.width / GameCatalog.biomes.size
                                drawRect(b.waterTop.copy(alpha = 0.55f), Offset(idx * segW, 0f), Size(segW, size.height))
                            }
                            drawCircle(
                                SharkGold,
                                4.5f,
                                Offset(hud.playerXRatio * size.width, hud.playerYRatio * size.height)
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Ocean Survival & Alert Pills (Bubble Stealth, Turbo Current, Hunter Alert) + Event Banner
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 60.dp)
        ) {
            if (world.oceanEnv.hunterAlertTimer > 0f) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xEE8E0000), Color(0xEED50000))))
                        .border(1.8.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .testTag("ocean_hunter_alert")
                ) {
                    Text(
                        if (lang == "EN") "⚠️ HUNTERS INCOMING! ${world.oceanEnv.hunterAlertTimer.toInt()}s"
                        else "⚠️ ¡ALERTA DE CAZADORES! ${world.oceanEnv.hunterAlertTimer.toInt()}s",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 11.sp
                    )
                }
            }
            if (world.oceanEnv.isHiddenInBubbles || world.oceanEnv.inTurboCurrent) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (world.oceanEnv.isHiddenInBubbles) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xDD003B46))
                                .border(1.2.dp, SharkEmerald, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                if (lang == "EN") "🫧 HIDDEN • HEALING" else "🫧 ESCONDIDO • RECUPERANDO",
                                color = SharkEmerald,
                                fontFamily = SharkHeadingFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (world.oceanEnv.inTurboCurrent) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xDD002F5D))
                                .border(1.2.dp, SharkCyan, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                if (lang == "EN") "💨 TURBO CURRENT!" else "💨 ¡CORRIENTE TURBO!",
                                color = SharkCyan,
                                fontFamily = SharkHeadingFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            hud.activeEventBanner?.let { eventText ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xEE042842), Color(0xEE0A3E63))))
                        .border(1.5.dp, SharkGold, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("ocean_event_banner")
                ) {
                    Text(eventText, color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 14.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xAA021526))
                .border(1.dp, Color(0x5529D4FF), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("ocean_weather_pill")
        ) {
            Text("${hud.timeIcon} ${hud.timeLabel}", color = Color(0xFFE0F7FA), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("•", color = Color(0x55FFFFFF), fontSize = 10.sp)
            Text("${hud.weatherIcon} ${hud.weatherLabel}", color = SharkCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            if (hud.barrelsBroken > 0 || hud.cavesLooted > 0) {
                Text("•", color = Color(0x55FFFFFF), fontSize = 10.sp)
                Text("🪵${hud.barrelsBroken} 🗝️${hud.cavesLooted}", color = SharkGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // STANDALONE KILL FEED OVERLAY (never squeezed by top Row, never wraps vertically behind radar!)
        if (hud.killFeed.isNotEmpty()) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 66.dp, end = 12.dp)
                    .widthIn(max = 285.dp)
                    .testTag("kill_feed_container")
            ) {
                hud.killFeed.takeLast(3).forEach { entry ->
                    val fade = (entry.life / 0.7f).coerceIn(0f, 1f)
                    val borderColor = when {
                        entry.isPlayerKiller && entry.isBoss -> SharkGold
                        entry.isPlayerKiller -> SharkEmerald
                        entry.isPlayerVictim -> SharkRuby
                        else -> Color(0x88FF2BD6)
                    }
                    val bgColor = when {
                        entry.isPlayerKiller -> Color(0xE006261E)
                        entry.isPlayerVictim -> Color(0xE0320814)
                        else -> Color(0xD807182B)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor.copy(alpha = bgColor.alpha * fade))
                            .border(1.2.dp, borderColor.copy(alpha = fade), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            entry.killer,
                            color = (if (entry.isPlayerKiller) SharkGold else SharkCyan).copy(alpha = fade),
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (lang == "EN") "KO'd" else "mató a",
                            color = Color(0xFFD6E4F0).copy(alpha = fade),
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            entry.victim,
                            color = (if (entry.isPlayerVictim) SharkRuby else Color(0xFFFF8A80)).copy(alpha = fade),
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (entry.isBoss) "👑" else "⚔️",
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        if (entry.coinBonus > 0 && entry.isPlayerKiller) {
                            Text(
                                "+${entry.coinBonus}",
                                color = SharkGold.copy(alpha = fade),
                                fontFamily = SharkDisplayFont,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // CIRCULAR RADAR MINIMAP (tap to open Full-Ocean Tactical Map!)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(end = 18.dp, bottom = 106.dp)
                .clickable { showFullMap = true }
                .testTag("radar_minimap")
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xDD042842), Color(0xEE010E1B))
                        )
                    )
                    .border(2.dp, SharkCyan.copy(alpha = 0.88f), CircleShape)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = center
                    val maxR = size.minDimension / 2f - 3.dp.toPx()

                    // Concentric sonar rings
                    drawCircle(Color(0x3329D4FF), maxR * 0.35f, c, style = Stroke(width = 1.dp.toPx()))
                    drawCircle(Color(0x3329D4FF), maxR * 0.68f, c, style = Stroke(width = 1.dp.toPx()))
                    drawLine(Color(0x2829D4FF), Offset(c.x - maxR, c.y), Offset(c.x + maxR, c.y), strokeWidth = 1.dp.toPx())
                    drawLine(Color(0x2829D4FF), Offset(c.x, c.y - maxR), Offset(c.x, c.y + maxR), strokeWidth = 1.dp.toPx())

                    // Rotating radar sweep line
                    val sweepAngle = (world.worldTime * 2.2f) % (2f * PI.toFloat())
                    val sx = c.x + cos(sweepAngle) * maxR
                    val sy = c.y + sin(sweepAngle) * maxR
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0x0029D4FF), Color(0xAA29D4FF)),
                            start = c,
                            end = Offset(sx, sy)
                        ),
                        start = c,
                        end = Offset(sx, sy),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Distinct color-coded blips:
                    // YOU = bright blue arrow | REAL PLAYERS = cyan-violet pulsing | BOSS = gold/orange | BOT = red | PREY = green | CAVE = yellow diamond
                    val pulse = 0.8f + sin(world.worldTime * 7f) * 0.2f
                    hud.radarBlips.forEach { blip ->
                        val bx = c.x + (blip.dxRatio.coerceIn(-0.92f, 0.92f)) * maxR
                        val by = c.y + (blip.dyRatio.coerceIn(-0.92f, 0.92f)) * maxR
                        when (blip.kind) {
                            "PREY" -> drawCircle(Color(0xFF00E676), 2.1.dp.toPx(), Offset(bx, by))
                            "PLAYER" -> {
                                drawCircle(Color(0x88E040FB), 6.2.dp.toPx() * pulse, Offset(bx, by))
                                drawCircle(Color(0xFF00FFFF), 3.6.dp.toPx(), Offset(bx, by))
                                drawCircle(Color.White, 1.4.dp.toPx(), Offset(bx, by))
                            }
                            "BOSS" -> {
                                drawCircle(Color(0x88FF6D00), 7.0.dp.toPx() * pulse, Offset(bx, by))
                                drawCircle(Color(0xFFFFD600), 4.2.dp.toPx(), Offset(bx, by))
                                drawCircle(Color(0xFFFF1744), 2.0.dp.toPx(), Offset(bx, by))
                            }
                            "CAVE" -> {
                                val d = 3.6.dp.toPx()
                                val diamond = Path().apply {
                                    moveTo(bx, by - d)
                                    lineTo(bx + d, by)
                                    lineTo(bx, by + d)
                                    lineTo(bx - d, by)
                                    close()
                                }
                                drawPath(diamond, color = Color(0xFFFFEA00))
                            }
                            "RELIC" -> {
                                val d = 3.8.dp.toPx() * pulse
                                drawCircle(Color(0x6600E5FF), d * 1.45f, Offset(bx, by))
                                drawCircle(Color(0xFFE040FB), d * 0.72f, Offset(bx, by))
                                drawCircle(Color.White, 1.3.dp.toPx(), Offset(bx, by))
                            }
                            else -> {
                                drawCircle(Color(0x44FF3B5C), 4.2.dp.toPx(), Offset(bx, by))
                                drawCircle(Color(0xFFFF3B5C), 2.7.dp.toPx(), Offset(bx, by))
                            }
                        }
                    }

                    // Player dot in bright blue/cyan with heading triangle at center
                    val heading = hud.playerAngleRad
                    val tip = Offset(c.x + cos(heading) * 7.dp.toPx(), c.y + sin(heading) * 7.dp.toPx())
                    val left = Offset(c.x + cos(heading + 2.4f) * 4.2.dp.toPx(), c.y + sin(heading + 2.4f) * 4.2.dp.toPx())
                    val right = Offset(c.x + cos(heading - 2.4f) * 4.2.dp.toPx(), c.y + sin(heading - 2.4f) * 4.2.dp.toPx())
                    val arrow = Path().apply {
                        moveTo(tip.x, tip.y)
                        lineTo(left.x, left.y)
                        lineTo(right.x, right.y)
                        close()
                    }
                    drawCircle(Color(0x5529D4FF), 6.5.dp.toPx() * pulse, c)
                    drawPath(arrow, color = Color(0xFF29D4FF))
                    drawCircle(Color(0xFF1A73E8), 3.2.dp.toPx(), c)
                }
                Icon(
                    imageVector = Icons.Rounded.Map,
                    contentDescription = if (lang == "EN") "Open world map" else "Abrir mapa mundial",
                    tint = Color(0xCCFFFFFF),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(14.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC021222))
                    .border(0.8.dp, Color(0x5529D4FF), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF29D4FF)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFE040FB)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFFD600)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFF3B5C)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF00E676)))
            }
        }

        // BOTTOM CONTROLS: Virtual Joystick + Power/Bite/Jump Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Virtual Joystick
            if (settings.controlMode == "JOYSTICK") {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(Color(0x55041D35))
                        .border(2.dp, GlassPanelBorder, CircleShape)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = { joyKnob = Offset.Zero; world.joyX = 0f; world.joyY = 0f },
                                onDragCancel = { joyKnob = Offset.Zero; world.joyX = 0f; world.joyY = 0f },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val maxR = 46f
                                    val next = joyKnob + dragAmount
                                    val dist = hypot(next.x, next.y)
                                    joyKnob = if (dist > maxR) Offset(next.x / dist * maxR, next.y / dist * maxR) else next
                                    world.joyX = joyKnob.x / maxR
                                    world.joyY = joyKnob.y / maxR
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(listOf(SharkCyan, Color(0xFF005B8F))),
                            radius = 24.dp.toPx(),
                            center = center + joyKnob
                        )
                        drawCircle(Color.White.copy(alpha = 0.7f), 24.dp.toPx(), center + joyKnob, style = Stroke(width = 2.dp.toPx()))
                    }
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }

            // Action Buttons Cluster (Jump, Power 1, Power 2, Bite)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                ActionCircleButton(
                    label = if (lang == "EN") "JUMP" else "SALTAR",
                    color = Color(0xFF00B8D4),
                    cooldownRatio = 0f,
                    testTag = "btn_jump",
                    sizeDp = 56,
                    onClick = { world.triggerJump() }
                ) {
                    Icon(Icons.Rounded.North, contentDescription = "Jump", tint = Color.White, modifier = Modifier.size(24.dp))
                }

                ActionCircleButton(
                    label = (if (lang == "EN") world.sharkSpec.primaryPower.nameEn else world.sharkSpec.primaryPower.nameEs).take(7).uppercase(),
                    color = world.sharkSpec.primaryPower.accent,
                    cooldownRatio = (hud.power1Cooldown / hud.power1Max).coerceIn(0f, 1f),
                    testTag = "btn_power_1",
                    sizeDp = 64,
                    onClick = { world.triggerPower(1) }
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = "Power 1", tint = Color.White, modifier = Modifier.size(28.dp))
                }

                ActionCircleButton(
                    label = (if (lang == "EN") world.sharkSpec.secondaryPower.nameEn else world.sharkSpec.secondaryPower.nameEs).take(7).uppercase(),
                    color = world.sharkSpec.secondaryPower.accent,
                    cooldownRatio = (hud.power2Cooldown / hud.power2Max).coerceIn(0f, 1f),
                    testTag = "btn_power_2",
                    sizeDp = 60,
                    onClick = { world.triggerPower(2) }
                ) {
                    Icon(Icons.Rounded.FlashOn, contentDescription = "Power 2", tint = Color.White, modifier = Modifier.size(26.dp))
                }

                ActionCircleButton(
                    label = if (lang == "EN") "BITE" else "MORDER",
                    color = SharkRuby,
                    cooldownRatio = 0f,
                    testTag = "btn_bite",
                    sizeDp = 74,
                    onClick = { world.triggerBite() }
                ) {
                    Icon(Icons.Rounded.Pets, contentDescription = "Bite", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }

        // MATCH SUMMARY OVERLAY
        if (hud.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB010B17)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(380.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF0A3256), Color(0xFF041729))))
                        .border(2.5.dp, if (hud.isVictory) SharkGold else SharkRuby, RoundedCornerShape(22.dp))
                        .padding(24.dp)
                ) {
                    Text(
                        text = if (hud.isVictory) {
                            if (lang == "EN") "VICTORY!" else "¡VICTORIA!"
                        } else {
                            if (lang == "EN") "DEFEATED" else "DERROTADO"
                        },
                        color = if (hud.isVictory) SharkGold else SharkRuby,
                        fontFamily = SharkDisplayFont,
                        fontSize = 30.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("🪙 +${hud.coinsEarned}   💎 +${hud.gemsEarned}   ⭐ +${hud.xpEarned} XP", color = TextPrimary, fontFamily = SharkHeadingFont, fontSize = 15.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("⚔ KO: ${hud.kills}   ☠ Bosses: ${hud.bossKills}", color = TextSecondary, fontSize = 13.sp)
                    if (hud.mmrDelta != 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Ranked MMR: ${if (hud.mmrDelta > 0) "+" else ""}${hud.mmrDelta}",
                            color = if (hud.mmrDelta > 0) SharkEmerald else SharkRuby,
                            fontFamily = SharkDisplayFont,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            onLeavePresence()
                            onExit()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SharkEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_back_menu")
                    ) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (activeClanWar != null) {
                                if (lang == "EN") "BACK TO CLAN WAR" else "VOLVER A GUERRA VS"
                            } else {
                                if (lang == "EN") "RETURN TO MENU" else "VOLVER AL MENÚ"
                            },
                            fontFamily = SharkDisplayFont,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // SPECTACULAR CLAN WAR SERIES FINAL RESULTS OVERLAY
        if (clanWarResult != null) {
            com.example.ui.components.ClanWarResultsOverlay(
                result = clanWarResult,
                lang = lang,
                onRematch = onClanWarRematch,
                onClose = onClanWarResultClose
            )
        }

        // STAFF / GM / CREADOR LIVE MENU OVERLAY (strictly privileged roles)
        if (showStaffModal && isStaff) {
            StaffModeModal(
                config = staffConfig,
                lang = lang,
                inGame = true,
                onSaveConfig = { updated ->
                    onSaveStaffConfig(updated)
                    world.staffConfig = updated
                },
                onSpawnBoss = { label, count ->
                    world.spawnBossNow(label, count)
                },
                onToolAction = { tool ->
                    when (tool) {
                        "SPAWN_ENEMIES" -> world.spawnEnemiesNow()
                        "SPAWN_ITEMS" -> world.spawnItemsNow()
                        "TP_RANDOM" -> world.teleportRandom()
                        "TP_PLAYER" -> world.teleportToPlayer()
                        "BRING_PLAYER" -> world.bringPlayerHere()
                        "HEAL_ALL" -> world.healAll()
                        "REVIVE" -> world.revivePlayer()
                        "CLEAR_MAP" -> world.clearMap()
                    }
                },
                onDismiss = { showStaffModal = false }
            )
        }

        if (showFullMap) {
            FullOceanMapOverlay(
                hud = hud,
                worldTime = world.worldTime,
                isEndless = world.isEndlessOcean,
                lang = lang,
                onDismiss = { showFullMap = false }
            )
        }
    }
}

@Composable
private fun FullOceanMapOverlay(
    hud: HudSnapshot,
    worldTime: Float,
    isEndless: Boolean,
    lang: String,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8010A14))
            .clickable { onDismiss() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xF005213B), Color(0xF5020F1E))))
                .border(2.dp, Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFFE040FB), Color(0xFFFFD600))), RoundedCornerShape(20.dp))
                .clickable(enabled = false) {}
                .padding(14.dp)
                .testTag("full_ocean_map_modal"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEndless) {
                            if (lang == "EN") "ENDLESS OCEAN • TACTICAL MAP" else "MAR SIN FIN • MAPA TÁCTICO"
                        } else {
                            if (lang == "EN") "OCEAN TACTICAL MAP" else "MAPA TÁCTICO DEL OCÉANO"
                        },
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "${if (lang == "EN") hud.biomeNameEn else hud.biomeNameEs} • ${hud.realPlayerCount} ${if (lang == "EN") "REAL ONLINE" else "JUGADORES REALES"}",
                        color = Color(0xFF84FFFF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0x66D50000))
                        .border(1.5.dp, Color(0xFFFF5252), CircleShape)
                        .testTag("btn_close_full_map")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = if (lang == "EN") "Close" else "Cerrar", tint = Color.White)
                }
            }

            // Full horizontal ocean strip showing all 12 biomes, players, bosses, caves & bots
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, Color(0x8829D4FF), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height
                val biomeCount = GameCatalog.biomes.size.coerceAtLeast(1)
                val segW = w / biomeCount
                val surfaceLineY = h * ((GameCatalog.SURFACE_Y - GameCatalog.SKY_MIN_Y) / (GameCatalog.WORLD_HEIGHT - GameCatalog.SKY_MIN_Y))

                // Draw distinct vertical ocean strip for each biome
                GameCatalog.biomes.forEachIndexed { idx, b ->
                    val bx = idx * segW
                    drawRect(
                        brush = Brush.verticalGradient(listOf(b.skyBottom.copy(alpha = 0.7f), b.waterTop, b.waterMid, b.waterBottom)),
                        topLeft = Offset(bx, 0f),
                        size = Size(segW + 1f, h)
                    )
                    drawLine(Color(0x33FFFFFF), Offset(bx, 0f), Offset(bx, h), strokeWidth = 1f)
                    drawContext.canvas.nativeCanvas.drawText(
                        (if (lang == "EN") b.nameEn else b.nameEs).take(9),
                        bx + segW * 0.5f,
                        h - 8f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.argb(200, 225, 245, 254)
                            textSize = 15f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                            setShadowLayer(3f, 0f, 1f, android.graphics.Color.BLACK)
                        }
                    )
                }
                // Ocean surface line
                drawLine(Color(0xCCFFFFFF), Offset(0f, surfaceLineY), Offset(w, surfaceLineY), strokeWidth = 2f)

                val pulse = 0.8f + sin(worldTime * 6f) * 0.22f
                // Render blips in order: CAVE -> RELIC -> ENEMY -> PLAYER -> BOSS
                val order = listOf("CAVE", "RELIC", "ENEMY", "PLAYER", "BOSS")
                order.forEach { targetKind ->
                    hud.worldMapBlips.filter { it.kind == targetKind }.forEach { blip ->
                        val mx = (blip.xRatio * w).coerceIn(8f, w - 8f)
                        val my = (blip.yRatio * h).coerceIn(10f, h - 24f)
                        when (targetKind) {
                            "CAVE" -> {
                                val d = 5.5f
                                val p = Path().apply {
                                    moveTo(mx, my - d); lineTo(mx + d, my); lineTo(mx, my + d); lineTo(mx - d, my); close()
                                }
                                drawPath(p, Color(0xFFFFEA00))
                            }
                            "RELIC" -> {
                                val rc = when {
                                    blip.name.contains("Perla") -> Color(0xFFFFD600)
                                    blip.name.contains("Atlante") -> Color(0xFF00E5FF)
                                    else -> Color(0xFFE040FB)
                                }
                                drawCircle(rc.copy(alpha = 0.45f), 8.5f * pulse, Offset(mx, my))
                                drawCircle(rc, 4.4f, Offset(mx, my))
                                drawCircle(Color.White, 1.8f, Offset(mx, my))
                            }
                            "ENEMY" -> {
                                drawCircle(Color(0xFFFF3B5C), 4.2f, Offset(mx, my))
                            }
                            "PLAYER" -> {
                                drawCircle(Color(0x88E040FB), 13f * pulse, Offset(mx, my))
                                drawCircle(Color(0xFF00FFFF), 6.5f, Offset(mx, my))
                                drawCircle(Color.White, 2.5f, Offset(mx, my))
                                drawContext.canvas.nativeCanvas.drawText(
                                    blip.name.take(10),
                                    mx,
                                    my - 11f,
                                    android.graphics.Paint().apply {
                                        color = android.graphics.Color.rgb(120, 255, 255)
                                        textSize = 17f
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        isFakeBoldText = true
                                        setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
                                    }
                                )
                            }
                            "BOSS" -> {
                                drawCircle(Color(0x99FF6D00), 15f * pulse, Offset(mx, my))
                                drawCircle(Color(0xFFFFD600), 7.8f, Offset(mx, my))
                                drawCircle(Color(0xFFFF1744), 3.4f, Offset(mx, my))
                                drawRect(Color(0xCC000000), Offset(mx - 16f, my + 9f), Size(32f, 4f))
                                drawRect(Color(0xFFFFD600), Offset(mx - 16f, my + 9f), Size(32f * blip.hpRatio, 4f))
                                drawContext.canvas.nativeCanvas.drawText(
                                    blip.name.take(12),
                                    mx,
                                    my - 12f,
                                    android.graphics.Paint().apply {
                                        color = android.graphics.Color.rgb(255, 224, 102)
                                        textSize = 17f
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        isFakeBoldText = true
                                        setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
                                    }
                                )
                            }
                        }
                    }
                }

                // Local player arrow ("TÚ")
                val px = (hud.playerXRatio * w).coerceIn(10f, w - 10f)
                val py = (hud.playerYRatio * h).coerceIn(10f, h - 24f)
                val ang = hud.playerAngleRad
                drawCircle(Color(0x6629D4FF), 14f * pulse, Offset(px, py))
                val arrow = Path().apply {
                    moveTo(px + cos(ang) * 11f, py + sin(ang) * 11f)
                    lineTo(px + cos(ang + 2.35f) * 7f, py + sin(ang + 2.35f) * 7f)
                    lineTo(px + cos(ang - 2.35f) * 7f, py + sin(ang - 2.35f) * 7f)
                    close()
                }
                drawPath(arrow, Color(0xFF29D4FF))
                drawCircle(Color.White, 2.5f, Offset(px, py))
                drawContext.canvas.nativeCanvas.drawText(
                    if (lang == "EN") "YOU" else "TÚ",
                    px,
                    py - 12f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 18f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                        setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
                    }
                )
            }

            // Color Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MapLegendChip(Color(0xFF29D4FF), if (lang == "EN") "YOU" else "TÚ")
                MapLegendChip(Color(0xFF00FFFF), if (lang == "EN") "REAL PLAYER" else "JUGADOR REAL", Color(0xFFE040FB))
                MapLegendChip(Color(0xFFFFD600), "BOSS", Color(0xFFFF6D00))
                MapLegendChip(Color(0xFFFF3B5C), if (lang == "EN") "BOT AI" else "BOT IA")
                MapLegendChip(Color(0xFFFFEA00), if (lang == "EN") "CAVE" else "CUEVA")
                MapLegendChip(Color(0xFF00E5FF), if (lang == "EN") "RELIC" else "RELIQUIA", Color(0xFFE040FB))
                MapLegendChip(Color(0xFF00E676), if (lang == "EN") "PREY" else "PRESA")
            }
        }
    }
}

@Composable
private fun MapLegendChip(dotColor: Color, label: String, ringColor: Color = dotColor) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x99021222))
            .border(1.dp, ringColor.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
                .border(1.5.dp, ringColor, CircleShape)
        )
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ActionCircleButton(
    label: String,
    color: Color,
    cooldownRatio: Float,
    testTag: String,
    sizeDp: Int,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            color.copy(alpha = if (cooldownRatio > 0f) 0.4f else 0.95f),
                            color.copy(alpha = 0.45f)
                        )
                    )
                )
                .border(2.dp, Color.White.copy(alpha = if (cooldownRatio > 0f) 0.35f else 0.9f), CircleShape)
                .clickable(enabled = cooldownRatio <= 0f, onClick = onClick)
                .testTag(testTag)
        ) {
            iconContent()
            if (cooldownRatio > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x99000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${(cooldownRatio * 5f).toInt() + 1}",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 15.sp
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(label, color = Color.White, fontFamily = SharkHeadingFont, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
