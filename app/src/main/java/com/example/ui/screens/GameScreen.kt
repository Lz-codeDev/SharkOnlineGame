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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.FlashOn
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.GameRoomEntity
import com.example.data.SettingsEntity
import com.example.firebase.CloudRoomPlayer
import com.example.game.FaunaRenderer.drawFauna
import com.example.game.GameWorldState
import com.example.game.HudSnapshot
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
    remotePlayers: List<CloudRoomPlayer> = emptyList(),
    selfUid: String? = null,
    onSyncPresence: (Float, Float, Float, Int, Int, Int) -> Unit = { _, _, _, _, _, _ -> },
    onLeavePresence: () -> Unit = {},
    onMatchFinished: (coins: Int, gems: Int, xp: Int, kills: Int, bossKills: Int, mmrDelta: Int, won: Boolean, consumed: List<String>) -> Unit,
    onExit: () -> Unit
) {
    val world = remember(account.id, gameMode, startBiomeId, activeRoom?.id) {
        GameWorldState(
            account = account,
            gameMode = gameMode,
            startBiomeId = startBiomeId,
            graphicsQuality = settings.graphicsQuality,
            sensitivity = settings.sensitivity,
            sound = soundManager,
            roomMaxPlayers = activeRoom?.maxPlayers ?: 8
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
    val lang = settings.language

    BackHandler {
        if (!rewardSaved && (world.coinsEarned > 0 || world.kills > 0)) {
            rewardSaved = true
            onMatchFinished(
                world.coinsEarned, world.gemsEarned, world.xpEarned,
                world.kills, world.bossKills, world.mmrDelta, world.isVictory, world.consumedBoosters()
            )
        }
        onLeavePresence()
        onExit()
    }

    LaunchedEffect(world) {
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
                world.kills, world.bossKills, world.mmrDelta, world.isVictory, world.consumedBoosters()
            )
        }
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
            // Read tick so Compose redraws every frame
            val frameTick = tick
            val shakeX = if (world.screenShake > 0f) (Random.nextFloat() - 0.5f) * world.screenShake * 1.4f else 0f
            val shakeY = if (world.screenShake > 0f) (Random.nextFloat() - 0.5f) * world.screenShake * 1.4f else 0f
            val camX = world.playerX - size.width * 0.45f + shakeX
            val minCamY = GameCatalog.SKY_MIN_Y - 120f
            val maxCamY = (GameCatalog.WORLD_HEIGHT - size.height).coerceAtLeast(minCamY)
            val camY = (world.playerY - size.height * 0.5f).coerceIn(minCamY, maxCamY) + shakeY

            val biome = GameCatalog.biomeAt(world.playerX)
            val surfaceScreenY = GameCatalog.SURFACE_Y - camY

            // Sky above water
            if (surfaceScreenY > 0f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(biome.skyTop, biome.skyBottom),
                        startY = 0f,
                        endY = surfaceScreenY
                    ),
                    size = Size(size.width, surfaceScreenY)
                )
                // Sun / Aurora / Volcanic glow
                val sunX = size.width * 0.72f
                val sunY = (surfaceScreenY * 0.35f).coerceAtLeast(40f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.85f), biome.ambientAccent.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(sunX, sunY),
                        radius = 160f
                    ),
                    radius = 160f,
                    center = Offset(sunX, sunY)
                )
                // Soft parallax clouds
                for (c in 0..4) {
                    val cx = (((c * 380f - camX * 0.15f) % (size.width + 260f)) + (size.width + 260f)) % (size.width + 260f) - 130f
                    val cy = (surfaceScreenY * 0.24f + (c % 2) * 34f).coerceAtLeast(24f)
                    drawOval(Color.White.copy(alpha = 0.55f), Offset(cx, cy), Size(140f, 34f))
                    drawOval(Color.White.copy(alpha = 0.65f), Offset(cx + 28f, cy - 12f), Size(85f, 30f))
                }
                // Biome surface landmarks (city skyline, islands, icebergs, volcano!)
                for (lm in 0..7) {
                    val worldLmX = lm * 1600f + 420f
                    val dx = world.signedWrapDx(camX + size.width / 2f, worldLmX)
                    val sx = dx + size.width / 2f
                    if (sx in -500f..(size.width + 500f)) {
                        val lmBiome = GameCatalog.biomeAt(worldLmX)
                        when (lmBiome.id) {
                            "city" -> {
                                // Buildings + bridge towers
                                for (b in 0..5) {
                                    val bh = 70f + (b % 3) * 45f
                                    drawRect(Color(0xFF1F364A), Offset(sx + b * 48f - 120f, surfaceScreenY - bh), Size(38f, bh))
                                    for (wy in 12..(bh.toInt() - 16) step 18) {
                                        drawRect(Color(0xFFFFE082).copy(alpha = 0.65f), Offset(sx + b * 48f - 110f, surfaceScreenY - bh + wy), Size(16f, 8f))
                                    }
                                }
                                // Suspension bridge cable
                                drawLine(Color(0xFF90A4AE), Offset(sx - 260f, surfaceScreenY - 12f), Offset(sx + 260f, surfaceScreenY - 12f), strokeWidth = 10f)
                            }
                            "volcano" -> {
                                val peak = Path().apply {
                                    moveTo(sx - 220f, surfaceScreenY)
                                    lineTo(sx - 38f, surfaceScreenY - 185f)
                                    lineTo(sx + 38f, surfaceScreenY - 185f)
                                    lineTo(sx + 220f, surfaceScreenY)
                                    close()
                                }
                                drawPath(peak, color = Color(0xFF2B1310))
                                drawOval(Color(0xFFFF5722), Offset(sx - 36f, surfaceScreenY - 194f), Size(72f, 20f))
                            }
                            "arctic" -> {
                                val berg = Path().apply {
                                    moveTo(sx - 160f, surfaceScreenY)
                                    lineTo(sx - 40f, surfaceScreenY - 120f)
                                    lineTo(sx + 20f, surfaceScreenY - 82f)
                                    lineTo(sx + 130f, surfaceScreenY)
                                    close()
                                }
                                drawPath(berg, color = Color(0xFFD6F7FF))
                            }
                            else -> {
                                // Tropical island + palm trees
                                drawOval(Color(0xFFD7B56D), Offset(sx - 140f, surfaceScreenY - 26f), Size(280f, 54f))
                                drawLine(Color(0xFF6D4C41), Offset(sx, surfaceScreenY - 20f), Offset(sx - 16f, surfaceScreenY - 96f), strokeWidth = 10f)
                                for (leaf in -2..2) {
                                    drawLine(Color(0xFF2E7D32), Offset(sx - 16f, surfaceScreenY - 96f), Offset(sx - 16f + leaf * 28f, surfaceScreenY - 82f + abs(leaf) * 10f), strokeWidth = 8f)
                                }
                            }
                        }
                    }
                }
            }

            // Deep Ocean Water Body
            val waterStart = surfaceScreenY.coerceAtLeast(0f)
            if (waterStart < size.height) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(biome.waterTop, biome.waterMid, biome.waterBottom),
                        startY = surfaceScreenY,
                        endY = GameCatalog.WORLD_HEIGHT - camY
                    ),
                    topLeft = Offset(0f, waterStart),
                    size = Size(size.width, size.height - waterStart)
                )
                // Sun God Rays piercing underwater
                if (settings.graphicsQuality != "BAJA") {
                    for (r in 0..5) {
                        val rx = (((r * 290f - camX * 0.25f) % (size.width + 200f)) + (size.width + 200f)) % (size.width + 200f) - 100f
                        val sway = sin(world.worldTime * 0.8f + r) * 28f
                        val ray = Path().apply {
                            moveTo(rx, waterStart)
                            lineTo(rx + 64f, waterStart)
                            lineTo(rx + 210f + sway, size.height)
                            lineTo(rx + 55f + sway, size.height)
                            close()
                        }
                        drawPath(ray, color = Color.White.copy(alpha = 0.06f))
                    }
                }
            }

            // Seabed + Corals + Sunken Ruins
            val floorY = GameCatalog.WORLD_HEIGHT - 55f - camY
            if (floorY < size.height + 120f) {
                drawRect(biome.sandColor, Offset(0f, floorY), Size(size.width, size.height - floorY + 120f))
                for (i in 0..24) {
                    val wx = i * 540f
                    val dx = world.signedWrapDx(camX + size.width / 2f, wx)
                    val sx = dx + size.width / 2f
                    if (sx in -150f..(size.width + 150f)) {
                        val bColor = if (i % 3 == 0) Color(0xFFFF6E7F) else if (i % 3 == 1) Color(0xFFAB47BC) else Color(0xFF26A69A)
                        drawOval(bColor.copy(alpha = 0.78f), Offset(sx - 28f, floorY - 52f - (i % 3) * 14f), Size(56f, 68f))
                        // Swaying kelp
                        val sway = sin(world.worldTime * 2f + i) * 14f
                        drawLine(Color(0xFF2E7D32), Offset(sx + 58f, floorY + 6f), Offset(sx + 58f + sway, floorY - 96f), strokeWidth = 7f)
                    }
                }
            }

            // Fauna & Hostile NPCs
            world.fauna.forEach { f ->
                val dx = world.signedWrapDx(camX + size.width / 2f, f.x)
                val sx = dx + size.width / 2f
                val sy = f.y - camY
                if (sx in -200f..(size.width + 200f) && sy in -180f..(size.height + 180f)) {
                    drawFauna(f = f, sx = sx, sy = sy, worldTime = world.worldTime)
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
                    // HP bar & name above rival
                    val bw = 72f
                    val hpRatio = (r.hp / r.maxHp).coerceIn(0f, 1f)
                    drawRoundRect(Color(0x99000000), Offset(sx - bw / 2f, sy - 62f), Size(bw, 8f), CornerRadius(4f, 4f))
                    drawRoundRect(SharkRuby, Offset(sx - bw / 2f, sy - 62f), Size(bw * hpRatio, 8f), CornerRadius(4f, 4f))
                    drawContext.canvas.nativeCanvas.drawText(
                        r.name,
                        sx,
                        sy - 68f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.WHITE
                            textSize = 22f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                            setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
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
            val isCreatorRole = account.role.equals("CREADOR", ignoreCase = true)
            // Animated golden/colored aura ring around player shark matching their role tag!
            if (isCreatorRole || account.role == "STAFF" || account.role == "MOD" || account.role == "VIP") {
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
                shieldActive = world.shieldTimer > 0f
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

            // Animated Water Surface Wave Line on top
            if (surfaceScreenY in -40f..(size.height + 40f)) {
                val wavePath = Path()
                wavePath.moveTo(0f, surfaceScreenY)
                var x = 0f
                while (x <= size.width + 24f) {
                    val wy = surfaceScreenY + sin((x + camX * 0.6f) * 0.028f + world.worldTime * 3.8f) * 7f
                    wavePath.lineTo(x, wy)
                    x += 24f
                }
                drawPath(wavePath, color = Color(0xCCFFFFFF), style = Stroke(width = 5f))
                drawPath(wavePath, color = Color(0x6680FFFF), style = Stroke(width = 12f))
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
                                world.kills, world.bossKills, world.mmrDelta, world.isVictory, world.consumedBoosters()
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
                Spacer(Modifier.width(10.dp))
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

            // Center: Boss Health Bar OR Ranked Timer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (gameMode != GameMode.SINGLE_PLAYER || activeRoom != null) {
                    val mins = (hud.timeLeftSec / 60).toInt()
                    val secs = (hud.timeLeftSec % 60).toInt()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPanelBg)
                            .border(1.5.dp, SharkGold, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        val roomLabel = activeRoom?.let { "${it.name} (${it.maxPlayers}J) • " } ?: ""
                        val modeLabel = if (gameMode == GameMode.RANKED) "RANKED" else "ONLINE"
                        Text(
                            if (hud.isOnlineMode) "$roomLabel$modeLabel • ${hud.realPlayerCount} REALES  %d:%02d".format(mins, secs)
                            else "$roomLabel BOTS",
                            color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 12.sp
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

                // Kill Feed (Top-right animated battle log)
                if (hud.killFeed.isNotEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("kill_feed_container")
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
                                entry.isPlayerKiller -> Color(0xDD06261E)
                                entry.isPlayerVictim -> Color(0xDD320814)
                                else -> Color(0xCC07182B)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bgColor.copy(alpha = bgColor.alpha * fade))
                                    .border(1.2.dp, borderColor.copy(alpha = fade), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    entry.killer,
                                    color = (if (entry.isPlayerKiller) SharkGold else SharkCyan).copy(alpha = fade),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (lang == "EN") "KO'd" else "mató a",
                                    color = Color(0xFFD6E4F0).copy(alpha = fade),
                                    fontSize = 9.5.sp
                                )
                                Text(
                                    entry.victim,
                                    color = (if (entry.isPlayerVictim) SharkRuby else Color(0xFFFF8A80)).copy(alpha = fade),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (entry.isBoss) "👑" else "⚔️",
                                    fontSize = 10.sp
                                )
                                if (entry.coinBonus > 0 && entry.isPlayerKiller) {
                                    Text(
                                        "+${entry.coinBonus}",
                                        color = SharkGold.copy(alpha = fade),
                                        fontFamily = SharkDisplayFont,
                                        fontSize = 9.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // CIRCULAR RADAR MINIMAP (bottom-right above action buttons)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(end = 18.dp, bottom = 106.dp)
                .testTag("radar_minimap")
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xDD042842), Color(0xEE010E1B))
                        )
                    )
                    .border(2.dp, SharkCyan.copy(alpha = 0.85f), CircleShape)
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

                    // Blips: food/prey = green, enemies = red, bosses = pulsing big red/gold
                    val pulse = 0.8f + sin(world.worldTime * 7f) * 0.2f
                    hud.radarBlips.forEach { blip ->
                        val bx = c.x + (blip.dxRatio.coerceIn(-0.92f, 0.92f)) * maxR
                        val by = c.y + (blip.dyRatio.coerceIn(-0.92f, 0.92f)) * maxR
                        when (blip.kind) {
                            "PREY" -> drawCircle(Color(0xFF22E58B), 2.3.dp.toPx(), Offset(bx, by))
                            "BOSS" -> {
                                drawCircle(Color(0x66FF9100), 6.dp.toPx() * pulse, Offset(bx, by))
                                drawCircle(Color(0xFFFF1744), 3.8.dp.toPx(), Offset(bx, by))
                            }
                            else -> {
                                drawCircle(Color(0x44FF3B5C), 4.6.dp.toPx(), Offset(bx, by))
                                drawCircle(Color(0xFFFF3B5C), 2.9.dp.toPx(), Offset(bx, by))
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
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xAA021222))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF1A73E8)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFF3B5C)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF22E58B)))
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
                        Text(if (lang == "EN") "RETURN TO MENU" else "VOLVER AL MENÚ", fontFamily = SharkDisplayFont, color = Color.White)
                    }
                }
            }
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
