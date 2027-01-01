package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.geometry.Rect
import com.example.game.ColorFilterHelper
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.ChatMessageEntity
import com.example.data.GameCatalog
import com.example.data.GameRoomEntity
import com.example.data.SettingsEntity
import com.example.ui.components.AnimatedRoleTagBadge
import com.example.ui.components.BackPillButton
import com.example.ui.components.GlossyMenuButton
import com.example.ui.components.formatNumber
import com.example.ui.theme.GlassPanelBg
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkGoldDark
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
private fun OceanBackdrop(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_ocean_clean),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Color(0xAA021528)))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            content()
        }
    }
}

@Composable
fun MapsScreen(
    settings: SettingsEntity,
    onSelectBiomeAndPlay: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    OceanBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                Text(
                    if (lang == "EN") "OPEN WORLD MAPS & BOSSES" else "MAPAS DE MUNDO ABIERTO Y JEFES",
                    color = Color.White, fontFamily = SharkDisplayFont, fontSize = 20.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
                items(GameCatalog.biomes) { b ->
                    val boss = GameCatalog.bossById(b.bossId)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        b.waterMid.copy(alpha = 0.85f),
                                        b.waterBottom.copy(alpha = 0.92f),
                                        Color(0xEE031628)
                                    )
                                )
                            )
                            .border(1.5.dp, b.ambientAccent.copy(alpha = 0.78f), RoundedCornerShape(16.dp))
                            .clickable { onSelectBiomeAndPlay(b.id) }
                            .padding(horizontal = 10.dp, vertical = 9.dp)
                    ) {
                        // Real photorealistic HD biome thumbnail
                        Image(
                            painter = painterResource(id = com.example.game.BiomeArt.drawableResForBiome(b.id)),
                            contentDescription = if (lang == "EN") b.nameEn else b.nameEs,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 108.dp, height = 62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.4.dp, b.ambientAccent.copy(alpha = 0.92f), RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    if (lang == "EN") b.nameEn else b.nameEs,
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (b.id == "endless_sea") {
                                    Text(
                                        if (lang == "EN") "INFINITE" else "SIN FIN",
                                        color = Color(0xFF001A26),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF00F0FF))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                } else if (b.id in setOf("atlantis", "abyss_trench", "void_sanctum")) {
                                    Text(
                                        if (lang == "EN") "NEW HD" else "NUEVO HD",
                                        color = Color.White,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFD500F9))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    if (b.id == "endless_sea") {
                                        if (lang == "EN") "ALL 12 BIOMES • ${boss.nameEn}" else "12 BIOMAS • ${boss.nameEs}"
                                    } else {
                                        "☠ ${if (lang == "EN") boss.nameEn else boss.nameEs}"
                                    },
                                    color = Color(0xFFFFD54F),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "🪙 +${formatNumber(boss.rewardCoins)}",
                                    color = SharkEmerald,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x66002E1C))
                                        .border(1.dp, SharkEmerald.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        GlossyMenuButton(
                            text = if (lang == "EN") "EXPLORE" else "EXPLORAR",
                            icon = Icons.Rounded.PlayArrow,
                            topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                            height = 42.dp, fontSize = 12.sp,
                            onClick = { onSelectBiomeAndPlay(b.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServersScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    rooms: List<GameRoomEntity>,
    statusMessage: String?,
    isCloudConnected: Boolean = false,
    staffConfig: com.example.game.StaffModeConfig = com.example.game.StaffModeConfig(),
    onSaveStaffConfig: (com.example.game.StaffModeConfig) -> Unit = {},
    onCreateRoom: (name: String, region: String, biomeId: String, mode: String, maxPlayers: Int, isPrivate: Boolean, roomCode: String, matchType: String) -> Unit,
    onJoinRoom: (GameRoomEntity) -> Unit,
    onDeleteRoom: (Int) -> Unit,
    onSelectServer: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    var roomName by remember { mutableStateOf("Sala ${account.displayName.ifBlank { account.username }}") }
    var selectedRegion by remember { mutableStateOf(GameCatalog.serverById(settings.activeServerId).name) }
    var selectedBiome by remember { mutableStateOf("beach") }
    var selectedMode by remember { mutableStateOf("MULTIPLAYER") }
    var selectedMatchType by remember { mutableStateOf("DEATHMATCH") }
    var maxPlayers by remember { mutableFloatStateOf(12f) }
    var isPrivate by remember { mutableStateOf(false) }
    var roomCode by remember { mutableStateOf("SHK-${(100..999).random()}") }
    var roomSearch by remember { mutableStateOf("") }
    var showStaffModal by remember { mutableStateOf(false) }
    val isStaff = com.example.ui.components.isPrivilegedRole(account.role)

    OceanBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header matching Nuevo_Servidor_ada70336.jpg
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                    Text(
                        if (lang == "EN") "SERVERS & CUSTOM ROOMS" else "SERVIDORES Y SALAS PERSONALIZADAS",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!statusMessage.isNullOrBlank()) {
                        Text(
                            statusMessage,
                            color = SharkGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xDD062840))
                                .border(1.dp, SharkGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (isStaff) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xDD5A0D18), Color(0xDD2B050B))))
                                .border(1.3.dp, Color(0xFFFF5252), RoundedCornerShape(10.dp))
                                .clickable { showStaffModal = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("servers_staff_mode_btn")
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = "Staff", tint = Color(0xFFFF8A80), modifier = Modifier.size(14.dp))
                            Text("STAFF", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp)
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (staffConfig.isAnyActive) SharkEmerald else Color.Gray)
                            )
                        }
                    }
                }
            }
            Text(
                if (isCloudConnected) {
                    if (lang == "EN") "Firebase Online connected — real players only in ONLINE rooms (☁)."
                    else "Firebase Online conectado — las salas con ☁ se sincronizan en vivo (solo jugadores reales en ONLINE)."
                } else {
                    if (lang == "EN") "Local mode — sign in with Google to sync online rooms."
                    else "Modo local — inicia sesión con Google para ver y crear salas online."
                },
                color = if (isCloudConnected) SharkEmerald else SharkGold.copy(alpha = 0.92f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp, bottom = 6.dp)
            )

            // Responsive 2-column layout (prevents room cards from ever wrapping vertically!)
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT: REDESIGNED SLEEK CREAR SALA PANEL (spacious, balanced, fits cleanly without clutter!)
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xF2062440), Color(0xF5031324))
                            )
                        )
                        .border(
                            1.5.dp,
                            Brush.verticalGradient(listOf(SharkCyan.copy(alpha = 0.9f), Color(0x881A78B8), SharkGold.copy(alpha = 0.45f))),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Header row + live summary badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (lang == "EN") "CREATE ROOM" else "CREAR SALA",
                                color = Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = 14.sp,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                "${if (selectedMode == "MULTIPLAYER") "ONLINE" else if (selectedMode == "RANKED") "RANKED" else "BOTS"} • ${maxPlayers.toInt()}",
                                color = SharkCyan,
                                fontFamily = SharkHeadingFont,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xAA032B49))
                                    .border(1.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        // Compact sleek Room Name input (36dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xCC02111F))
                                .border(1.2.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                            androidx.compose.foundation.text.BasicTextField(
                                value = roomName,
                                onValueChange = { roomName = it.take(36) },
                                singleLine = true,
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(SharkCyan),
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.weight(1f).testTag("room_name_input"),
                                decorationBox = { inner ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (roomName.isEmpty()) {
                                            Text(
                                                if (lang == "EN") "Room name..." else "Nombre de la sala...",
                                                color = Color(0xFF7CA7C4),
                                                fontSize = 11.sp
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                        }

                        // Region selector (clean compact pills, zero truncation!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GameCatalog.servers.forEach { s ->
                                val active = selectedRegion == s.name
                                val label = when {
                                    s.name.contains("OCE", ignoreCase = true) -> "OCE"
                                    s.name.contains("LATAM", ignoreCase = true) -> "LATAM"
                                    s.name.contains("ASIA", ignoreCase = true) -> "ASIA"
                                    s.name.contains("EU", ignoreCase = true) -> "EU"
                                    s.name.contains("NA", ignoreCase = true) -> "NA"
                                    else -> s.name.take(5).uppercase()
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (active) Brush.horizontalGradient(listOf(Color(0xFF28D8FF), Color(0xFF0090D4)))
                                            else Brush.horizontalGradient(listOf(Color(0xCC06223B), Color(0xCC04182C)))
                                        )
                                        .border(
                                            1.dp,
                                            if (active) Color(0xFFD8FAFF) else Color(0x4441A4D6),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            selectedRegion = s.name
                                            onSelectServer(s.id)
                                        }
                                ) {
                                    Text(
                                        label,
                                        color = if (active) Color(0xFF011627) else Color(0xFFDDF3FF),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Players count header + quick presets on one tight line + sleek slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "${maxPlayers.toInt()} ${if (lang == "EN") "PL." else "JUG."}",
                                color = SharkGold,
                                fontFamily = SharkDisplayFont,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(end = 3.dp)
                            )
                            listOf(4, 8, 12, 20, 32).forEach { qty ->
                                val active = maxPlayers.toInt() == qty
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(
                                            if (active) Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFD69A00)))
                                            else Brush.verticalGradient(listOf(Color(0xAA06223B), Color(0xAA04182C)))
                                        )
                                        .border(1.dp, if (active) Color(0xFFFFF6B3) else Color(0x4441A4D6), RoundedCornerShape(7.dp))
                                        .clickable { maxPlayers = qty.toFloat() }
                                ) {
                                    Text(
                                        "$qty",
                                        color = if (active) Color(0xFF1A1200) else Color(0xFFDDF3FF),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        NeonDottedPlayerSlider(
                            value = maxPlayers,
                            onValueChange = { maxPlayers = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .testTag("room_players_slider")
                        )

                        // Mode + Rules cleanly segmented (side by side rows)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("MULTIPLAYER" to "ONLINE", "RANKED" to "RANKED", "SINGLE_PLAYER" to "BOTS").forEach { (id, label) ->
                                val active = selectedMode == id
                                val bg = when {
                                    !active -> Brush.horizontalGradient(listOf(Color(0xCC06223B), Color(0xCC04182C)))
                                    id == "MULTIPLAYER" -> Brush.horizontalGradient(listOf(Color(0xFF28E06A), Color(0xFF00B84D)))
                                    id == "RANKED" -> Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFFD69A00)))
                                    else -> Brush.horizontalGradient(listOf(Color(0xFF42C5FF), Color(0xFF0088CC)))
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .border(1.dp, if (active) Color.White.copy(alpha = 0.85f) else Color(0x4441A4D6), RoundedCornerShape(8.dp))
                                        .clickable { selectedMode = id }
                                ) {
                                    Text(
                                        label,
                                        color = if (active) Color(0xFF011627) else Color(0xFFE0F4FF),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                Triple("DEATHMATCH", "⚔ DEATHMATCH", Color(0xFF9C27B0)),
                                Triple("SUPERVIVENCIA", "🛡 SUPERV.", Color(0xFF00C853)),
                                Triple("CLAN", "👑 CLAN", Color(0xFFFFAB00))
                            ).forEach { (id, label, tint) ->
                                val active = selectedMatchType == id
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(27.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) tint.copy(alpha = 0.88f) else Color(0xAA061F35))
                                        .border(1.dp, if (active) Color.White.copy(alpha = 0.9f) else tint.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .clickable { selectedMatchType = id }
                                        .testTag("submode_${id.lowercase()}")
                                ) {
                                    Text(
                                        label,
                                        color = if (active && id == "CLAN") Color(0xFF1A1200) else Color.White,
                                        fontSize = 8.4.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Compact biome swatch row with vibrant map colors
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        ) {
                            GameCatalog.biomes.forEach { b ->
                                val active = selectedBiome == b.id
                                val shortName = when (b.id) {
                                    "beach" -> if (lang == "EN") "BEACH" else "PLAYA"
                                    "coral" -> if (lang == "EN") "REEF" else "ARRECIFE"
                                    "city" -> if (lang == "EN") "CITY" else "CIUDAD"
                                    "sunken" -> if (lang == "EN") "SUNKEN" else "HUNDIDA"
                                    "ocean" -> if (lang == "EN") "OCEAN" else "OCÉANO"
                                    "arctic" -> if (lang == "EN") "POLE" else "POLO"
                                    "volcano" -> if (lang == "EN") "VOLCANO" else "VOLCÁN"
                                    "islands" -> if (lang == "EN") "ISLANDS" else "ISLAS"
                                    else -> b.nameEs.uppercase().take(7)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .height(27.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (active) Brush.horizontalGradient(listOf(b.waterTop, b.waterMid))
                                            else Brush.horizontalGradient(listOf(Color(0xCC06223A), Color(0xCC031526)))
                                        )
                                        .border(
                                            if (active) 1.5.dp else 1.dp,
                                            if (active) Color.White else b.ambientAccent.copy(alpha = 0.55f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedBiome = b.id }
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(b.ambientAccent)
                                    )
                                    Text(
                                        shortName,
                                        color = Color.White,
                                        fontSize = 8.8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Public / Private + inline code input
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (!isPrivate) SharkCyan else Color(0xBB06223A))
                                    .border(1.dp, if (!isPrivate) Color(0xFFBDF7FF) else Color(0x4441A4D6), RoundedCornerShape(8.dp))
                                    .clickable { isPrivate = false }
                            ) {
                                Text(
                                    if (lang == "EN") "🌐 PUBLIC" else "🌐 PÚBLICA",
                                    color = if (!isPrivate) Color(0xFF011627) else Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isPrivate) SharkRuby else Color(0xBB06223A))
                                    .border(1.dp, if (isPrivate) Color(0xFFFFA3B1) else Color(0x4441A4D6), RoundedCornerShape(8.dp))
                                    .clickable { isPrivate = true }
                            ) {
                                Text(
                                    if (lang == "EN") "🔒 PRIVATE" else "🔒 PRIVADA",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (isPrivate) {
                                androidx.compose.foundation.text.BasicTextField(
                                    value = roomCode,
                                    onValueChange = { roomCode = it.uppercase().take(8) },
                                    singleLine = true,
                                    cursorBrush = androidx.compose.ui.graphics.SolidColor(SharkGold),
                                    textStyle = androidx.compose.ui.text.TextStyle(color = SharkGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier
                                        .width(78.dp)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xCC02111F))
                                        .border(1.dp, SharkRuby, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 7.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Always-visible golden CREATE ROOM CTA button
                    GlossyMenuButton(
                        text = if (lang == "EN") "CREATE ROOM" else "CREAR SALA",
                        icon = Icons.Rounded.Add,
                        topColor = Color(0xFFFFE266),
                        bottomColor = Color(0xFFD69300),
                        borderColor = Color(0xFFFFF6B8),
                        height = 42.dp,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "btn_create_room",
                        onClick = {
                            onCreateRoom(
                                roomName, selectedRegion, selectedBiome, selectedMode,
                                maxPlayers.toInt(), isPrivate, if (isPrivate) roomCode else "", selectedMatchType
                            )
                        }
                    )
                }

                // RIGHT: ACTIVE ROOMS LIST (weight 0.58f — wide, clean horizontal cards + search bar!)
                val filteredRooms = remember(rooms, roomSearch) {
                    val q = roomSearch.trim()
                    if (q.isBlank()) rooms
                    else rooms.filter {
                        it.name.contains(q, ignoreCase = true) ||
                            it.region.contains(q, ignoreCase = true) ||
                            it.biomeId.contains(q, ignoreCase = true) ||
                            it.mode.contains(q, ignoreCase = true)
                    }
                }
                Column(modifier = Modifier.weight(0.54f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 2.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${if (lang == "EN") "ACTIVE ROOMS" else "SALAS ACTIVAS"} (${filteredRooms.size})",
                            color = SharkGold,
                            fontFamily = SharkHeadingFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .width(170.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xCC021526))
                                .border(1.dp, Color(0x6638C8FF), RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            androidx.compose.foundation.text.BasicTextField(
                                value = roomSearch,
                                onValueChange = { roomSearch = it },
                                singleLine = true,
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(SharkCyan),
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 10.5.sp),
                                modifier = Modifier.weight(1f).testTag("room_search_input"),
                                decorationBox = { inner ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (roomSearch.isEmpty()) {
                                            Text(
                                                if (lang == "EN") "Search room..." else "Buscar sala...",
                                                color = Color(0xFF7EA9C4),
                                                fontSize = 9.5.sp
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                        }
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x66021526))
                            .border(1.2.dp, Color(0x6638C8FF), RoundedCornerShape(16.dp))
                            .padding(8.dp)
                    ) {
                        items(filteredRooms, key = { it.id }) { room ->
                            val isCloudRoom = room.hostName.contains("☁")
                            val biomeSpec = GameCatalog.biomes.find { it.id == room.biomeId } ?: GameCatalog.biomes.first()
                            val biomeLabel = (if (lang == "EN") biomeSpec.nameEn else biomeSpec.nameEs).split(" ").first()
                            val modeTag = when (room.mode.uppercase()) {
                                "RANKED" -> "RANKED"
                                "SINGLE_PLAYER" -> "BOTS"
                                else -> "ONLINE"
                            }
                            val cardBorder = if (room.isPrivate) SharkRuby else Color(0x9934B8EB)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xE00A355B), Color(0xDA062440), Color(0xDD041A30))
                                        )
                                    )
                                    .border(1.3.dp, cardBorder, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("room_card_${room.id}")
                            ) {
                                // Left rounded square biome thumbnail with live green dot
                                Box(modifier = Modifier.size(46.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(biomeSpec.skyTop, biomeSpec.waterTop, biomeSpec.waterBottom)
                                                )
                                            )
                                            .border(1.2.dp, biomeSpec.ambientAccent.copy(alpha = 0.85f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (room.isPrivate) Icons.Rounded.Lock else Icons.Rounded.Groups,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.92f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .align(Alignment.TopStart)
                                            .clip(CircleShape)
                                            .background(if (room.mode == "SINGLE_PLAYER") SharkCyan else SharkEmerald)
                                            .border(1.2.dp, Color.White, CircleShape)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                // Center room info (clean horizontal text, never wraps vertically!)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            room.name,
                                            color = Color.White,
                                            fontFamily = SharkHeadingFont,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isCloudRoom) {
                                            Icon(
                                                Icons.Rounded.Cloud,
                                                contentDescription = "Online Synced",
                                                tint = Color(0xFFE0F7FF),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(if (room.isPrivate) SharkRuby.copy(alpha = 0.85f) else SharkEmerald.copy(alpha = 0.85f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = if (room.isPrivate) {
                                                    if (lang == "EN") "PRIVATE" else "PRIVADA"
                                                } else {
                                                    if (lang == "EN") "PUBLIC" else "PÚBLICA"
                                                },
                                                color = if (room.isPrivate) Color.White else Color(0xFF011B0C),
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    Text(
                                        "${room.region} • $biomeLabel • $modeTag" +
                                            if (room.isPrivate && room.roomCode.isNotBlank()) " [${room.roomCode}]" else "",
                                        color = Color(0xFFB3D9F2),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                // Right player count + optional delete + glowing cyan UNIRSE button
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = Color(0xFF9BE4FF),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            "${room.currentPlayers}/${room.maxPlayers}",
                                            color = Color(0xFFEAF7FF),
                                            fontFamily = SharkHeadingFont,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                    if (isStaff || room.hostName == account.displayName.ifBlank { account.username }) {
                                        IconButton(
                                            onClick = { onDeleteRoom(room.id) }
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete room", tint = SharkRuby, modifier = Modifier.size(17.dp))
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .height(36.dp)
                                            .shadow(6.dp, RoundedCornerShape(10.dp), ambientColor = SharkCyan, spotColor = SharkCyan)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color(0xFF42D6FF), Color(0xFF0B85C4))
                                                )
                                            )
                                            .border(1.2.dp, Color(0xFFC2F7FF), RoundedCornerShape(10.dp))
                                            .clickable { onJoinRoom(room) }
                                            .padding(horizontal = 12.dp)
                                            .testTag("btn_join_room_${room.id}")
                                    ) {
                                        Text(
                                            if (lang == "EN") "JOIN" else "UNIRSE",
                                            color = Color.White,
                                            fontFamily = SharkDisplayFont,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showStaffModal && isStaff) {
            com.example.ui.components.StaffModeModal(
                config = staffConfig,
                lang = lang,
                inGame = false,
                onSaveConfig = onSaveStaffConfig,
                onDismiss = { showStaffModal = false }
            )
        }
    }
}

@Composable
private fun NeonDottedPlayerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val minVal = 2f
    val maxVal = 32f
    val frac = ((value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    val pad = 10.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val ratio = ((pos.x - pad) / usable).coerceIn(0f, 1f)
                    onValueChange((minVal + ratio * (maxVal - minVal)).toInt().toFloat())
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = 10.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val ratio = ((change.position.x - pad) / usable).coerceIn(0f, 1f)
                    onValueChange((minVal + ratio * (maxVal - minVal)).toInt().toFloat())
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 8.dp.toPx()
            val trackH = 14.dp.toPx()
            val topY = (size.height - trackH) / 2f
            val totalW = (size.width - pad * 2f).coerceAtLeast(1f)
            val thumbX = pad + frac * totalW

            // Outer glowing track shell
            drawRoundRect(
                color = Color(0xCC061C2E),
                topLeft = Offset(pad, topY),
                size = Size(totalW, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
            )
            // Left filled golden bar
            val fillW = (thumbX - pad).coerceAtLeast(trackH / 2f)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFFFFCA28), Color(0xFFFFEB7A)),
                    startX = pad,
                    endX = thumbX
                ),
                topLeft = Offset(pad, topY + 1.dp.toPx()),
                size = Size(fillW, trackH - 2.dp.toPx()),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
            )
            // Gold border around track
            drawRoundRect(
                color = Color(0x99FFD54F),
                topLeft = Offset(pad, topY),
                size = Size(totalW, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
                style = Stroke(width = 1.dp.toPx())
            )
            // Dotted markers across the track (amber on left, cyan on right)
            val dots = 24
            for (i in 1 until dots) {
                val dx = pad + (i.toFloat() / dots) * totalW
                val dotColor = if (dx <= thumbX) Color(0x996B4700) else Color(0xDD29E2FF)
                drawCircle(dotColor, radius = 2.1.dp.toPx(), center = Offset(dx, center.y))
            }
            // Glowing vertical gold handle bar
            drawRoundRect(
                color = Color(0x55FFD54F),
                topLeft = Offset(thumbX - 6.dp.toPx(), center.y - 16.dp.toPx()),
                size = Size(12.dp.toPx(), 32.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFC107))),
                topLeft = Offset(thumbX - 2.6.dp.toPx(), center.y - 13.dp.toPx()),
                size = Size(5.2.dp.toPx(), 26.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }
    }
}

@Composable
fun RankedScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    accounts: List<AccountEntity>,
    cloudLeaderboard: List<com.example.firebase.CloudLeaderboardEntry> = emptyList(),
    onViewProfile: (account: AccountEntity, friendKey: String, maskedEmail: String?) -> Unit = { _, _, _ -> },
    onPlayRanked: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    val current = GameCatalog.leagueForMmr(account.rankedMmr)
    val next = GameCatalog.nextLeagueForMmr(account.rankedMmr)
    val top = remember(accounts, cloudLeaderboard) {
        val merged = linkedMapOf<String, Triple<AccountEntity, String, String?>>()
        cloudLeaderboard.forEach { ce ->
            val key = ce.userId.ifBlank { ce.displayName }
            val entity = AccountEntity(
                id = -1,
                username = ce.userId.ifBlank { ce.displayName }.take(18),
                displayName = ce.displayName.ifBlank { ce.userId.take(12) },
                passwordHash = "",
                passwordSalt = "",
                role = ce.role,
                customTag = ce.customTag,
                level = ce.level.toInt().coerceAtLeast(1),
                xp = 0,
                rankedMmr = ce.rankedMmr.toInt(),
                wins = ce.wins.toInt(),
                kills = ce.kills.toInt(),
                bossKills = ce.bossKills.toInt(),
                selectedSharkId = ce.selectedSharkId.ifBlank { "normal" },
                selectedSkinId = ce.selectedSkinId,
                selectedTrailId = ce.selectedTrailId,
                selectedDecorId = ce.selectedDecorId,
                bannerUnlocked = ce.bannerUnlocked,
                bannerBase64 = ce.bannerBase64,
                maskedEmail = ce.maskedEmail
            )
            merged[entity.displayName.lowercase()] = Triple(entity, key, ce.maskedEmail.takeIf { it.isNotBlank() })
        }
        accounts.forEach { acc ->
            val k = acc.displayName.ifBlank { acc.username }.lowercase()
            if (k !in merged) {
                merged[k] = Triple(acc, acc.username, acc.maskedEmail.takeIf { it.isNotBlank() })
            }
        }
        merged.values.sortedByDescending { it.first.rankedMmr }.take(10)
    }

    OceanBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                    Text(if (lang == "EN") "RANKED LEAGUES" else "LIGAS RANKED", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 22.sp)
                }
                GlossyMenuButton(
                    text = if (lang == "EN") "PLAY RANKED" else "JUGAR RANKED",
                    icon = Icons.Rounded.EmojiEvents,
                    topColor = SharkGold, bottomColor = SharkGoldDark,
                    height = 44.dp, fontSize = 13.sp,
                    onClick = onPlayRanked
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Left: Leagues ladder
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GameCatalog.leagues) { l ->
                        val isCur = l.id == current.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCur) l.color.copy(alpha = 0.25f) else GlassPanelBg)
                                .border(if (isCur) 2.dp else 1.dp, l.color, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(if (lang == "EN") l.nameEn else l.nameEs, color = l.color, fontFamily = SharkDisplayFont, fontSize = 14.sp)
                            Text("${l.minMmr}+ MMR • 🪙${formatNumber(l.rewardCoins)}", color = TextPrimary, fontSize = 11.sp)
                        }
                    }
                }
                // Right: Player card + Top Ranking (tap any player to view profile!)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPanelBg)
                        .border(1.5.dp, current.color, RoundedCornerShape(16.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text("${account.username} — ${if (lang == "EN") current.nameEn else current.nameEs}", color = current.color, fontFamily = SharkDisplayFont, fontSize = 16.sp)
                    Text(
                        "${account.rankedMmr} MMR  •  ${account.wins} Wins  •  ${account.kills} KO" + (next?.let { "  •  Meta: ${it.minMmr}" } ?: ""),
                        color = TextSecondary, fontSize = 11.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (lang == "EN") "TOP GLOBAL (tap to view profile)" else "TOP GLOBAL (toca para ver perfil)",
                        color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 11.5.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    val knownBots = remember {
                        setOf(
                            "xx_destructor_xx", "shadowjaws", "lareinadelmar",
                            "marina_22", "elpaco", "alexshark", "tiburonking",
                            "sharkonline", "abismal_99", "neptuno_pro"
                        )
                    }
                    top.forEachIndexed { idx, (p, fKey, mEmail) ->
                        val isBot = p.username.lowercase() in knownBots || p.displayName.lowercase() in knownBots
                        val rankSpec = if (!isBot) GameCatalog.resolvedRankTitle(p) else null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x6606243D))
                                .border(1.dp, GlassPanelBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .clickable { onViewProfile(p, fKey, mEmail) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                                Text("#${idx + 1}", color = if (idx < 3) SharkGold else TextSecondary, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                                Text(p.displayName.ifBlank { p.username }, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (isBot) {
                                    Text(
                                        "BOT",
                                        color = Color(0xFFB0BEC5),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(Color(0x88263238))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                } else if (rankSpec != null) {
                                    Text(
                                        if (lang == "EN") rankSpec.nameEn else rankSpec.nameEs,
                                        color = rankSpec.accentColor,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text("${p.rankedMmr} MMR", color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    globalMessages: List<ChatMessageEntity>,
    teamMessages: List<ChatMessageEntity>,
    isCloudConnected: Boolean = false,
    onSendChat: (channel: String, text: String, isBroadcast: Boolean) -> Unit,
    onSubmitReport: (target: String, category: String, desc: String) -> Unit,
    onViewSenderProfile: (senderName: String, senderRole: String) -> Unit = { _, _ -> },
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    val context = LocalContext.current
    var tab by remember { mutableStateOf("GLOBAL") }
    var draft by remember { mutableStateOf("") }
    var reportTarget by remember { mutableStateOf("") }
    var reportCategory by remember { mutableStateOf("BUG") }
    var reportDesc by remember { mutableStateOf("") }
    var reportSent by remember { mutableStateOf(false) }

    val isStaff = account.role == "CREADOR" || account.role == "STAFF"
    OceanBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF5865F2))
                            .border(1.2.dp, Color(0xFFB6BEFF), RoundedCornerShape(24.dp))
                            .clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/duGkKZcfm"))
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp)
                            .testTag("chat_btn_discord")
                    ) {
                        Icon(Icons.Rounded.Forum, contentDescription = "Join Discord", tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("DISCORD", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.sp)
                    }
                    if (isCloudConnected) {
                        Text(
                            "● ONLINE",
                            color = SharkEmerald,
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xCC06281E))
                                .border(1.dp, SharkEmerald.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("GLOBAL" to "GLOBAL", "TEAM" to (if (lang == "EN") "TEAM" else "EQUIPO"), "REPORT" to (if (lang == "EN") "REPORT" else "REPORTAR")).forEach { (id, label) ->
                        val active = tab == id
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (active) SharkCyan else GlassPanelBg)
                                .clickable { tab = id }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (active) Color(0xFF011627) else Color.White, fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            if (tab == "REPORT") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPanelBg)
                        .border(1.5.dp, GlassPanelBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BugReport, contentDescription = null, tint = SharkRuby)
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == "EN") "REPORT BUG OR HACK" else "REPORTAR BUG O HACK", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 16.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("BUG", "HACK", "TOXIC").forEach { cat ->
                            val act = reportCategory == cat
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(if (act) SharkRuby else Color(0xFF06253E))
                                    .clickable { reportCategory = cat }.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) { Text(cat, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    OutlinedTextField(
                        value = reportTarget, onValueChange = { reportTarget = it },
                        placeholder = { Text(if (lang == "EN") "Player or map" else "Jugador o mapa", color = TextSecondary) },
                        singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reportDesc, onValueChange = { reportDesc = it },
                        placeholder = { Text(if (lang == "EN") "Describe the issue..." else "Describe el problema...", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    GlossyMenuButton(
                        text = if (reportSent) (if (lang == "EN") "SENT!" else "¡ENVIADO!") else (if (lang == "EN") "SEND REPORT" else "ENVIAR REPORTE"),
                        topColor = SharkRuby, bottomColor = Color(0xFF8C0D18),
                        modifier = Modifier.width(220.dp), height = 44.dp,
                        onClick = {
                            if (reportDesc.isNotBlank()) {
                                onSubmitReport(reportTarget, reportCategory, reportDesc)
                                reportDesc = ""; reportTarget = ""; reportSent = true
                            }
                        }
                    )
                }
            } else {
                val msgs = if (tab == "GLOBAL") globalMessages else teamMessages
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(msgs, key = { it.id }) { m ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (m.isBroadcast) Color(0xCC3B1D00) else GlassPanelBg)
                                .border(1.dp, if (m.isBroadcast) SharkGold else GlassPanelBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val cleanSender = m.senderName.replace(" ☁", "").trim()
                                        if (cleanSender.isNotBlank()) onViewSenderProfile(cleanSender, m.senderRole)
                                    }
                                    .padding(vertical = 2.dp, horizontal = 2.dp)
                            ) {
                                if (m.isBroadcast) {
                                    Text("📢", fontSize = 12.sp)
                                }
                                AnimatedRoleTagBadge(role = m.senderRole, customTag = "", compact = true)
                                Text(
                                    m.senderName,
                                    color = if (m.isBroadcast) SharkGold else SharkCyan,
                                    fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(m.text, color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft, onValueChange = { draft = it },
                        placeholder = { Text(if (lang == "EN") "Write a message..." else "Escribe un mensaje...", color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedContainerColor = GlassPanelBg, unfocusedContainerColor = GlassPanelBg
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSendChat(tab, draft, isStaff && tab == "GLOBAL")
                                draft = ""
                            }
                        },
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(SharkCyan)
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Color(0xFF021322))
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: SettingsEntity,
    onSaveSettings: (SettingsEntity) -> Unit,
    onRestartMusic: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    OceanBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                Text(if (lang == "EN") "SETTINGS" else "CONFIGURACIONES", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 22.sp)
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPanelBg)
                        .border(1.5.dp, GlassPanelBorder, RoundedCornerShape(16.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${if (lang == "EN") "Music (Submerged Intent)" else "Música (Submerged Intent)"}: ${(settings.musicVolume * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
                    Slider(
                        value = settings.musicVolume,
                        onValueChange = { onSaveSettings(settings.copy(musicVolume = it)) },
                        colors = SliderDefaults.colors(thumbColor = SharkCyan, activeTrackColor = SharkCyan)
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "PLAY / TEST MUSIC" else "REPRODUCIR / PROBAR MÚSICA",
                        icon = Icons.Rounded.PlayArrow,
                        topColor = SharkCyan, bottomColor = SharkCyanDark,
                        height = 40.dp, fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "btn_test_music",
                        onClick = {
                            if (settings.musicVolume < 0.2f) {
                                onSaveSettings(settings.copy(musicVolume = 0.80f))
                            }
                            onRestartMusic()
                        }
                    )
                    Text("${if (lang == "EN") "Sound Effects" else "Efectos de Sonido"}: ${(settings.sfxVolume * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
                    Slider(
                        value = settings.sfxVolume,
                        onValueChange = { onSaveSettings(settings.copy(sfxVolume = it)) },
                        colors = SliderDefaults.colors(thumbColor = SharkGold, activeTrackColor = SharkGold)
                    )
                    Text("${if (lang == "EN") "Sensitivity" else "Sensibilidad"}: ${"%.1f".format(settings.sensitivity)}x", color = Color.White, fontSize = 13.sp)
                    Slider(
                        value = settings.sensitivity, valueRange = 0.6f..1.8f,
                        onValueChange = { onSaveSettings(settings.copy(sensitivity = it)) },
                        colors = SliderDefaults.colors(thumbColor = SharkEmerald, activeTrackColor = SharkEmerald)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPanelBg)
                        .border(1.5.dp, GlassPanelBorder, RoundedCornerShape(16.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (lang == "EN") "HD Color & Saturation" else "Color y Saturación HD", color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 13.sp)
                    val previewPaint = remember(settings.colorSaturation, settings.colorVibrance) {
                        ColorFilterHelper.buildPaint(settings.colorSaturation, settings.colorVibrance)
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(8.dp))
                    ) {
                        if (size.width <= 1f || size.height <= 1f) return@Canvas
                        drawIntoCanvas { canvas ->
                            val rect = Rect(0f, 0f, size.width, size.height)
                            canvas.saveLayer(rect, previewPaint)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF004E7C),
                                        Color(0xFF0088B8),
                                        Color(0xFFFF6D3B),
                                        Color(0xFFFFD54F),
                                        Color(0xFF28E05A),
                                        Color(0xFF7C4DFF)
                                    )
                                )
                            )
                            drawCircle(Color(0xFFFF8A50), radius = size.height * 0.30f, center = Offset(size.width * 0.28f, size.height * 0.52f))
                            drawCircle(Color(0xFF4FC3F7), radius = size.height * 0.26f, center = Offset(size.width * 0.62f, size.height * 0.52f))
                            canvas.restore()
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ColorFilterHelper.presets.forEach { preset ->
                            val active = kotlin.math.abs(settings.colorSaturation - preset.saturation) < 0.06f &&
                                kotlin.math.abs(settings.colorVibrance - preset.vibrance) < 0.04f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) SharkGold else Color(0xFF06253E))
                                    .border(1.dp, if (active) Color(0xFFFFF59D) else GlassPanelBorder, RoundedCornerShape(10.dp))
                                    .testTag("preset_${preset.label.lowercase().replace(" ", "_")}")
                                    .clickable {
                                        onSaveSettings(
                                            settings.copy(
                                                colorSaturation = preset.saturation,
                                                colorVibrance = preset.vibrance
                                            )
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(preset.label, color = if (active) Color(0xFF021426) else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("${if (lang == "EN") "Saturation" else "Saturación"}: ${(settings.colorSaturation * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
                    Slider(
                        value = settings.colorSaturation,
                        valueRange = 0.6f..2.0f,
                        onValueChange = { onSaveSettings(settings.copy(colorSaturation = it)) },
                        modifier = Modifier.testTag("slider_saturation"),
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFFF6D3B), activeTrackColor = Color(0xFFFF6D3B))
                    )
                    Text("${if (lang == "EN") "Color / Contrast" else "Contraste / Color"}: ${(settings.colorVibrance * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
                    Slider(
                        value = settings.colorVibrance,
                        valueRange = 0.85f..1.40f,
                        onValueChange = { onSaveSettings(settings.copy(colorVibrance = it)) },
                        modifier = Modifier.testTag("slider_vibrance"),
                        colors = SliderDefaults.colors(thumbColor = SharkCyan, activeTrackColor = SharkCyan)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(if (lang == "EN") "Graphics Quality" else "Calidad Gráfica", color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ALTA", "MEDIA", "BAJA").forEach { q ->
                            val act = settings.graphicsQuality == q
                            Box(
                                modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (act) SharkCyan else Color(0xFF06253E)).clickable { onSaveSettings(settings.copy(graphicsQuality = q)) },
                                contentAlignment = Alignment.Center
                            ) { Text(q, color = if (act) Color(0xFF021426) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Text(if (lang == "EN") "Ocean Evolution Effects" else "Efectos Ocean Evolution", color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 12.sp)
                    val toggleItems = listOf(
                        Triple(if (lang == "EN") "Weather" else "Clima", settings.enableWeatherEffects) { v: Boolean -> onSaveSettings(settings.copy(enableWeatherEffects = v)) },
                        Triple(if (lang == "EN") "God Rays" else "Rayos/Refr.", settings.enableVolumetricRays) { v: Boolean -> onSaveSettings(settings.copy(enableVolumetricRays = v)) },
                        Triple(if (lang == "EN") "Particles" else "Partículas", settings.enableEnvParticles) { v: Boolean -> onSaveSettings(settings.copy(enableEnvParticles = v)) },
                        Triple(if (lang == "EN") "Events" else "Eventos", settings.enableEnvEvents) { v: Boolean -> onSaveSettings(settings.copy(enableEnvEvents = v)) },
                        Triple(if (lang == "EN") "Day/Night" else "Día/Noche", settings.enableDayNightCycle) { v: Boolean -> onSaveSettings(settings.copy(enableDayNightCycle = v)) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        toggleItems.take(3).forEach { (label, enabled, onToggle) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (enabled) SharkEmerald.copy(alpha = 0.25f) else Color(0xFF06253E))
                                    .border(1.dp, if (enabled) SharkEmerald else GlassPanelBorder, RoundedCornerShape(10.dp))
                                    .clickable { onToggle(!enabled) }
                                    .testTag("toggle_ocean_${label.lowercase().replace("/", "_")}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${if (enabled) "✓ " else ""}$label", color = if (enabled) Color.White else Color(0xFF90A4AE), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        toggleItems.drop(3).forEach { (label, enabled, onToggle) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (enabled) SharkEmerald.copy(alpha = 0.25f) else Color(0xFF06253E))
                                    .border(1.dp, if (enabled) SharkEmerald else GlassPanelBorder, RoundedCornerShape(10.dp))
                                    .clickable { onToggle(!enabled) }
                                    .testTag("toggle_ocean_${label.lowercase().replace("/", "_")}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${if (enabled) "✓ " else ""}$label", color = if (enabled) Color.White else Color(0xFF90A4AE), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(if (lang == "EN") "Controls" else "Controles", color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("JOYSTICK" to "JOYSTICK", "TOUCH" to (if (lang == "EN") "TOUCH" else "TOQUE")).forEach { (id, label) ->
                            val act = settings.controlMode == id
                            Box(
                                modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (act) SharkEmerald else Color(0xFF06253E)).clickable { onSaveSettings(settings.copy(controlMode = id)) },
                                contentAlignment = Alignment.Center
                            ) { Text(label, color = if (act) Color(0xFF021426) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Text(if (lang == "EN") "Language / Idioma" else "Idioma / Language", color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ES" to "ESPAÑOL", "EN" to "ENGLISH").forEach { (code, label) ->
                            val act = settings.language == code
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (act) SharkGold else Color(0xFF06253E)).clickable { onSaveSettings(settings.copy(language = code)) }
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = if (act) Color(0xFF021426) else Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(label, color = if (act) Color(0xFF021426) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    settings: SettingsEntity,
    feedback: String?,
    isError: Boolean,
    connectedEmail: String? = null,
    onLogin: (String, String) -> Unit,
    onRegister: (username: String, displayName: String, password: String) -> Unit,
    onGoogleSignInSuccess: () -> Unit = {},
    onGoogleSignInError: (String) -> Unit = {},
    onGoogleSignOut: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_menu_shark),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Color(0xC2011326)))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(460.dp)
                    .verticalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xEE093860), Color(0xEE02162A))))
                    .border(2.2.dp, SharkCyan, RoundedCornerShape(22.dp))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SHARK", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 26.sp)
                    Text("ONLINE", color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 22.sp)
                }

                if (!connectedEmail.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC06281A))
                            .border(1.2.dp, SharkEmerald, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (lang == "EN") "GOOGLE CONNECTED" else "CORREO GOOGLE ACTIVO",
                                color = SharkEmerald,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                connectedEmail,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0A3A5E))
                                .border(1.2.dp, SharkCyan, RoundedCornerShape(10.dp))
                                .clickable { onGoogleSignOut() }
                                .padding(horizontal = 12.dp)
                                .testTag("btn_google_sign_out"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (lang == "EN") "SWITCH" else "CAMBIAR",
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Prominent Google Email / Online Sign-In Box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xCC062848))
                        .border(1.5.dp, SharkGold.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        if (lang == "EN") "ONLINE ACCOUNT (EMAIL)" else "CUENTA ONLINE CON CORREO",
                        color = SharkGold,
                        fontFamily = SharkHeadingFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    com.example.firebase.GoogleSignInButton(
                        text = if (lang == "EN") "CONTINUE WITH GOOGLE" else "ENTRAR CON GOOGLE",
                        onAuthSuccess = onGoogleSignInSuccess,
                        onAuthError = onGoogleSignInError,
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    )
                    Text(
                        if (lang == "EN") "Register your @gmail.com, Creator role & cloud save"
                        else "Registra tu @gmail.com, acceso Creador y nube",
                        color = Color(0xFFD6F3FF),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (!feedback.isNullOrBlank()) {
                    val isSignatureMismatch = isError && (
                        feedback.contains("28444") ||
                            feedback.contains("Firma del APK", ignoreCase = true)
                        )
                    val showGoogleFallback = isError && !isSignatureMismatch && (
                        feedback.contains("Google", ignoreCase = true) ||
                            feedback.contains("selector", ignoreCase = true) ||
                            feedback.contains("credencial", ignoreCase = true) ||
                            feedback.contains("cuenta", ignoreCase = true)
                        )
                    val authContext = LocalContext.current
                    var shaCopied by remember(feedback) { mutableStateOf(false) }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            feedback,
                            color = if (isError) SharkRuby else SharkEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isError) Color(0xCC3B0A0A) else Color(0xCC06281A))
                                .border(1.dp, if (isError) SharkRuby else SharkEmerald, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                        if (isSignatureMismatch) {
                            OutlinedButton(
                                onClick = {
                                    val sha1 = com.example.firebase.getAppSha1Fingerprint(authContext)
                                    if (!sha1.isNullOrBlank()) {
                                        val cm = authContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        cm.setPrimaryClip(android.content.ClipData.newPlainText("SHA-1", sha1))
                                        shaCopied = true
                                    }
                                },
                                border = BorderStroke(1.4.dp, SharkGold),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xCC2A1B05),
                                    contentColor = SharkGold
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_copy_sha1")
                            ) {
                                Text(
                                    if (shaCopied) (if (lang == "EN") "SHA-1 COPIED" else "SHA-1 COPIADO")
                                    else (if (lang == "EN") "COPY APK SHA-1" else "COPIAR SHA-1 DEL APK"),
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else if (showGoogleFallback) {
                            com.example.firebase.GoogleFallbackSignInButton(
                                text = if (lang == "EN") "TRY ALTERNATIVE GOOGLE PICKER" else "PROBAR SELECTOR ALTERNATIVO GOOGLE",
                                onAuthSuccess = onGoogleSignInSuccess,
                                onAuthError = onGoogleSignInError,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            )
                        }
                    }
                }

                // Clear mode toggle: INGRESAR vs CREAR CUENTA
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF031526))
                        .border(1.dp, GlassPanelBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (!isRegister) SharkEmerald else Color.Transparent)
                            .clickable { isRegister = false }
                            .testTag("auth_tab_login"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (lang == "EN") "SIGN IN" else "INGRESAR",
                            color = if (!isRegister) Color(0xFF011627) else TextSecondary,
                            fontFamily = SharkDisplayFont, fontSize = 13.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isRegister) SharkCyan else Color.Transparent)
                            .clickable { isRegister = true }
                            .testTag("auth_tab_register"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (lang == "EN") "CREATE ACCOUNT" else "CREAR CUENTA",
                            color = if (isRegister) Color(0xFF011627) else TextSecondary,
                            fontFamily = SharkDisplayFont, fontSize = 13.sp
                        )
                    }
                }

                Text(
                    if (lang == "EN") "No email required — ID and Password only"
                    else "Sin correo electrónico — solo ID y Clave",
                    color = SharkGold,
                    fontFamily = SharkHeadingFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                // Editable Display Name field on Create Account
                if (isRegister) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (lang == "EN") "DISPLAY NAME:" else "NOMBRE VISIBLE (MODIFICABLE):",
                            color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            placeholder = { Text(if (lang == "EN") "e.g. KingShark" else "ejemplo: TiburonSupremo", color = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SharkGold,
                                unfocusedBorderColor = GlassPanelBorder,
                                focusedContainerColor = Color(0xCC021222),
                                unfocusedContainerColor = Color(0xCC021222)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("auth_display_name")
                        )
                    }
                }

                // Explicit ID field
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (isRegister) "CREAR ID:" else "INGRESAR ID:",
                        color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = { Text("ejemplo: SharkOnline", color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SharkCyan,
                            unfocusedBorderColor = GlassPanelBorder,
                            focusedContainerColor = Color(0xCC021222),
                            unfocusedContainerColor = Color(0xCC021222)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_username")
                    )
                }

                // Explicit CLAVE field
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (isRegister) "CREAR CLAVE:" else "CLAVE:",
                        color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("ejemplo: SharkOnline2", color = TextSecondary) },
                        visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Text(
                                if (showPassword) "OCULTAR" else "VER",
                                color = SharkGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { showPassword = !showPassword }
                                    .padding(end = 10.dp)
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SharkCyan,
                            unfocusedBorderColor = GlassPanelBorder,
                            focusedContainerColor = Color(0xCC021222),
                            unfocusedContainerColor = Color(0xCC021222)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password")
                    )
                }

                // Submit action

                GlossyMenuButton(
                    text = if (isRegister) (if (lang == "EN") "CREATE & ENTER" else "CREAR Y ENTRAR")
                    else (if (lang == "EN") "ENTER GAME" else "ENTRAR AL JUEGO"),
                    topColor = if (isRegister) SharkCyan else SharkEmerald,
                    bottomColor = if (isRegister) SharkCyanDark else SharkEmeraldDark,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    fontSize = 16.sp,
                    testTag = "auth_submit",
                    onClick = {
                        if (isRegister) onRegister(username, displayName, password)
                        else onLogin(username, password)
                    }
                )

                // Only public player example chip (Creator credentials are NEVER shown publicly)
                Text(
                    "Ejemplo: ID SharkOnline / Clave SharkOnline2",
                    color = SharkCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x88042440))
                        .clickable { username = "SharkOnline"; password = "SharkOnline2"; isRegister = false }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Box(modifier = Modifier.align(Alignment.BottomStart)) {
                BackPillButton(text = if (lang == "EN") "PLAY / MENU" else "MENÚ / SIN CUENTA", onClick = onBack)
            }
        }
    }
}
