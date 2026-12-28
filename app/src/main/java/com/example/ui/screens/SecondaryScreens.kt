package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Send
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(GameCatalog.biomes) { b ->
                    val boss = GameCatalog.bossById(b.bossId)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(b.waterTop.copy(alpha = 0.65f), Color(0xCC031A30))))
                            .border(1.5.dp, b.ambientAccent.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(if (lang == "EN") b.nameEn else b.nameEs, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 16.sp)
                            Text(
                                "☠ ${if (lang == "EN") boss.nameEn else boss.nameEs}  •  🪙 +${formatNumber(boss.rewardCoins)}",
                                color = SharkGold, fontSize = 11.sp, fontWeight = FontWeight.Bold
                            )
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
    onCreateRoom: (name: String, region: String, biomeId: String, mode: String, maxPlayers: Int, isPrivate: Boolean, roomCode: String) -> Unit,
    onJoinRoom: (GameRoomEntity) -> Unit,
    onDeleteRoom: (Int) -> Unit,
    onSelectServer: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    var roomName by remember { mutableStateOf("Sala ${account.displayName.ifBlank { account.username }}") }
    var selectedRegion by remember { mutableStateOf(GameCatalog.serverById(settings.activeServerId).name) }
    var selectedBiome by remember { mutableStateOf("coral") }
    var selectedMode by remember { mutableStateOf("MULTIPLAYER") }
    var maxPlayers by remember { mutableFloatStateOf(12f) }
    var isPrivate by remember { mutableStateOf(false) }
    var roomCode by remember { mutableStateOf("SHK-${(100..999).random()}") }
    val isStaff = account.role == "CREADOR" || account.role == "STAFF" || account.role == "MOD"

    OceanBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                    Text(
                        if (lang == "EN") "SERVERS & CUSTOM ROOMS" else "SERVIDORES Y SALAS PERSONALIZADAS",
                        color = Color.White, fontFamily = SharkDisplayFont, fontSize = 18.sp
                    )
                }
                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        statusMessage,
                        color = SharkGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xCC062840))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                if (isCloudConnected) {
                    if (lang == "EN") "Firebase Online connected — shared rooms sync live across devices (☁)."
                    else "Firebase Online conectado — las salas con ☁ se sincronizan en vivo entre móviles."
                } else {
                    if (lang == "EN") "Offline mode — sign in with Google (Switch ID) to sync online rooms."
                    else "Modo local — inicia sesión con Google (Cambiar ID) para ver y crear salas online."
                },
                color = if (isCloudConnected) SharkEmerald else SharkGold.copy(alpha = 0.9f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT: CREATE & CUSTOMIZE ROOM PANEL
                Column(
                    modifier = Modifier
                        .width(292.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xD8041B2E))
                        .border(1.6.dp, SharkCyan, RoundedCornerShape(16.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        if (lang == "EN") "CREATE CUSTOM ROOM" else "CREAR SALA PERSONALIZADA",
                        color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = roomName,
                        onValueChange = { roomName = it },
                        label = { Text(if (lang == "EN") "Room Name" else "Nombre de sala", color = TextSecondary, fontSize = 10.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = SharkCyan, unfocusedBorderColor = GlassPanelBorder,
                            focusedContainerColor = Color(0xCC021222), unfocusedContainerColor = Color(0xCC021222)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("room_name_input")
                    )

                    // Region Chips
                    Text(if (lang == "EN") "Region" else "Región", color = TextSecondary, fontSize = 10.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    ) {
                        GameCatalog.servers.forEach { s ->
                            val active = selectedRegion == s.name
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) SharkCyan else Color(0xFF07233B))
                                    .clickable {
                                        selectedRegion = s.name
                                        onSelectServer(s.id)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(s.name, color = if (active) Color(0xFF011627) else Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Max Players Slider (2..32!)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (lang == "EN") "Max Players:" else "Cantidad de Jugadores:", color = TextSecondary, fontSize = 10.sp)
                        Text("${maxPlayers.toInt()} / 32", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                    }
                    Slider(
                        value = maxPlayers,
                        onValueChange = { maxPlayers = it },
                        valueRange = 2f..32f,
                        steps = 29,
                        colors = SliderDefaults.colors(thumbColor = SharkGold, activeTrackColor = SharkGold),
                        modifier = Modifier.height(26.dp).testTag("room_players_slider")
                    )

                    // Quick player count presets
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(2, 6, 12, 20, 32).forEach { qty ->
                            val active = maxPlayers.toInt() == qty
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (active) SharkGold else Color(0xFF07233B))
                                    .clickable { maxPlayers = qty.toFloat() }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$qty", color = if (active) Color(0xFF011627) else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Mode Selector
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("MULTIPLAYER" to "ONLINE", "RANKED" to "RANKED", "SINGLE_PLAYER" to "BOTS").forEach { (id, label) ->
                            val active = selectedMode == id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) SharkEmerald else Color(0xFF07233B))
                                    .clickable { selectedMode = id }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (active) Color(0xFF011627) else Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Map / Biome Picker
                    Text(if (lang == "EN") "Map / Biome" else "Mapa / Bioma", color = TextSecondary, fontSize = 10.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    ) {
                        GameCatalog.biomes.forEach { b ->
                            val active = selectedBiome == b.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) b.ambientAccent else Color(0xFF07233B))
                                    .clickable { selectedBiome = b.id }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    (if (lang == "EN") b.nameEn else b.nameEs).split(" ").first(),
                                    color = if (active) Color(0xFF011627) else Color.White,
                                    fontSize = 9.5.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Public vs Private Toggle
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!isPrivate) SharkCyan else Color(0xFF07233B))
                                .clickable { isPrivate = false }
                                .padding(vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = if (!isPrivate) Color(0xFF011627) else Color.White, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == "EN") "PUBLIC" else "PÚBLICA", color = if (!isPrivate) Color(0xFF011627) else Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isPrivate) SharkRuby else Color(0xFF07233B))
                                .clickable { isPrivate = true }
                                .padding(vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == "EN") "PRIVATE" else "PRIVADA", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isPrivate) {
                        OutlinedTextField(
                            value = roomCode,
                            onValueChange = { roomCode = it.uppercase().take(8) },
                            label = { Text(if (lang == "EN") "Room Code" else "Código de sala", color = TextSecondary, fontSize = 9.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = SharkGold, unfocusedTextColor = SharkGold,
                                focusedBorderColor = SharkRuby, unfocusedBorderColor = GlassPanelBorder,
                                focusedContainerColor = Color(0xCC021222), unfocusedContainerColor = Color(0xCC021222)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    GlossyMenuButton(
                        text = if (lang == "EN") "+ CREATE ROOM" else "+ CREAR SALA",
                        icon = Icons.Rounded.Add,
                        topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                        height = 44.dp, fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "btn_create_room",
                        onClick = {
                            onCreateRoom(
                                roomName, selectedRegion, selectedBiome, selectedMode,
                                maxPlayers.toInt(), isPrivate, roomCode
                            )
                        }
                    )
                }

                // RIGHT: ACTIVE ROOMS LIST
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${if (lang == "EN") "ACTIVE ROOMS" else "SALAS ACTIVAS"} (${rooms.size})",
                        color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        items(rooms, key = { it.id }) { room ->
                            val biome = GameCatalog.biomes.find { it.id == room.biomeId } ?: GameCatalog.biomes.first()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xDD083254), GlassPanelBg)))
                                    .border(1.4.dp, if (room.isPrivate) SharkRuby else GlassPanelBorder, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("room_card_${room.id}")
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            if (room.isPrivate) Icons.Rounded.Lock else Icons.Rounded.Public,
                                            contentDescription = null,
                                            tint = if (room.isPrivate) SharkRuby else SharkEmerald,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(room.name, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 14.sp, maxLines = 1)
                                    }
                                    Text(
                                        "${room.region} • ${if (lang == "EN") biome.nameEn else biome.nameEs} • ${room.mode.replace("_", " ")}",
                                        color = SharkCyan, fontSize = 10.sp
                                    )
                                    Text(
                                        "👥 ${room.currentPlayers}/${room.maxPlayers} ${if (lang == "EN") "players" else "jug."} • Host: ${room.hostName}" +
                                            if (room.isPrivate && room.roomCode.isNotBlank()) " • [${room.roomCode}]" else "",
                                        color = TextSecondary, fontSize = 9.5.sp
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isStaff || room.hostName == account.displayName.ifBlank { account.username }) {
                                        IconButton(onClick = { onDeleteRoom(room.id) }, modifier = Modifier.size(40.dp)) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete room", tint = SharkRuby, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    GlossyMenuButton(
                                        text = if (lang == "EN") "JOIN" else "ENTRAR",
                                        icon = Icons.Rounded.PlayArrow,
                                        topColor = SharkCyan, bottomColor = SharkCyanDark,
                                        height = 40.dp, fontSize = 11.sp,
                                        testTag = "btn_join_room_${room.id}",
                                        onClick = { onJoinRoom(room) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RankedScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    accounts: List<AccountEntity>,
    onPlayRanked: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    val current = GameCatalog.leagueForMmr(account.rankedMmr)
    val next = GameCatalog.nextLeagueForMmr(account.rankedMmr)
    val top = accounts.sortedByDescending { it.rankedMmr }.take(6)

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
                // Right: Player card + Top Ranking
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPanelBg)
                        .border(1.5.dp, current.color, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text("${account.username} — ${if (lang == "EN") current.nameEn else current.nameEs}", color = current.color, fontFamily = SharkDisplayFont, fontSize = 16.sp)
                    Text(
                        "${account.rankedMmr} MMR  •  ${account.wins} Wins  •  ${account.kills} KO" + (next?.let { "  •  Meta: ${it.minMmr}" } ?: ""),
                        color = TextSecondary, fontSize = 11.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("TOP GLOBAL", color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    top.forEachIndexed { idx, p ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("#${idx + 1} ${p.username}", color = Color.White, fontSize = 12.sp)
                            Text("${p.rankedMmr} MMR", color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 12.sp)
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (m.isBroadcast) {
                                    Text("📢", fontSize = 12.sp)
                                }
                                AnimatedRoleTagBadge(role = m.senderRole, customTag = "", compact = true)
                                Text(
                                    m.senderName,
                                    color = if (m.isBroadcast) SharkGold else Color.White,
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
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(GlassPanelBg).border(1.5.dp, GlassPanelBorder, RoundedCornerShape(16.dp)).padding(14.dp),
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
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(GlassPanelBg).border(1.5.dp, GlassPanelBorder, RoundedCornerShape(16.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(if (lang == "EN") "Graphics Quality" else "Calidad Gráfica", color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ALTA", "MEDIA", "BAJA").forEach { q ->
                            val act = settings.graphicsQuality == q
                            Box(
                                modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (act) SharkCyan else Color(0xFF06253E)).clickable { onSaveSettings(settings.copy(graphicsQuality = q)) },
                                contentAlignment = Alignment.Center
                            ) { Text(q, color = if (act) Color(0xFF021426) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Text(if (lang == "EN") "Controls" else "Controles", color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("JOYSTICK" to "JOYSTICK", "TOUCH" to (if (lang == "EN") "TOUCH" else "TOQUE")).forEach { (id, label) ->
                            val act = settings.controlMode == id
                            Box(
                                modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(10.dp))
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
                                modifier = Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(10.dp))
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
