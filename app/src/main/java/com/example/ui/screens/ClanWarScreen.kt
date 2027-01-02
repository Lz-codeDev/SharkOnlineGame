package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClanInfo
import com.example.data.ClanMember
import com.example.data.ClanRole
import com.example.data.ClanRoomMode
import com.example.data.ClanWarSettings
import com.example.data.ClanWarState
import com.example.data.GameCatalog
import com.example.data.clanThemeById
import com.example.ui.components.AmbientBubblesOverlay
import com.example.ui.components.ClanEmblemShield
import com.example.ui.components.ClanNeonButton
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * PARTIDA DE CLAN (GUERRA DE CLANES) VS Lobby matching the 2nd reference mockup.
 */
@Composable
fun ClanWarScreen(
    lang: String,
    war: ClanWarState,
    onUpdateSettings: (ClanWarSettings) -> Unit,
    onSendWarChat: (String) -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit
) {
    var showConfigModal by remember { mutableStateOf(false) }
    var showChatDrawer by remember { mutableStateOf(false) }
    val themeA = clanThemeById(war.clanA.themeId)
    val themeB = clanThemeById(war.clanB.themeId)
    val selectedBiome = GameCatalog.biomes.firstOrNull { it.id == war.settings.mapBiomeId } ?: GameCatalog.biomes.first()

    val vsPulse by rememberInfiniteTransition(label = "vs_pulse").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "vs_scale"
    )

    BackHandler {
        when {
            showConfigModal -> showConfigModal = false
            showChatDrawer -> showChatDrawer = false
            else -> onBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val bubbleTime by rememberInfiniteTransition(label = "cw_bubbles").animateFloat(
            initialValue = 0f,
            targetValue = 60f,
            animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
            label = "cw_bubble_t"
        )
        com.example.ui.components.OceanClanBackdrop(isArena = true, timeSec = bubbleTime)
        AmbientBubblesOverlay(timeSec = bubbleTime)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Back | PARTIDA DE CLAN title | Configuración
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ClanNeonButton(
                    text = if (lang == "EN") "Back" else "Volver",
                    icon = Icons.Rounded.ArrowBack,
                    topColor = Color(0xFF1A5B94),
                    bottomColor = Color(0xFF0B2545),
                    borderColor = SharkCyan,
                    height = 42.dp,
                    fontSize = 11.sp,
                    testTag = "clan_war_back",
                    onClick = onBack
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("👑", fontSize = 18.sp)
                        Text(
                            if (lang == "EN") "CLAN WAR" else "PARTIDA DE CLAN",
                            color = Color(0xFFFFE082),
                            fontFamily = SharkDisplayFont,
                            fontSize = 20.sp
                        )
                    }
                    Text(
                        if (lang == "EN") "Two clans clash in an epic underwater battle"
                        else "Los clanes se enfrentan en una batalla épica",
                        color = Color(0xFFD6F4FF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                ClanNeonButton(
                    text = if (lang == "EN") "Config" else "Configuración",
                    icon = Icons.Rounded.Settings,
                    topColor = Color(0xFF1E5B96),
                    bottomColor = Color(0xFF0B2444),
                    borderColor = SharkCyan,
                    height = 42.dp,
                    fontSize = 11.sp,
                    testTag = "clan_war_config_btn",
                    onClick = { showConfigModal = true }
                )
            }

            // Main VS Arena
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Team A Panel (Electric Blue)
                ClanRosterPanel(
                    clan = war.clanA,
                    maxSlots = war.settings.maxPerClan,
                    accent = themeA.primary,
                    secondary = themeA.secondary,
                    lang = lang,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )

                // Center VS + Live Scoreboard matching Sala_Clan mockup
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.width(164.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0x8800F0FF), Color(0x55D500FF), Color.Transparent)
                                    )
                                )
                        )
                        Text(
                            "VS",
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 48.sp,
                            modifier = Modifier.scale(vsPulse)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xE00A2250), Color(0xEE081230))))
                            .border(
                                2.2.dp,
                                Brush.horizontalGradient(listOf(Color(0xFF00F0FF), SharkGold, Color(0xFFD500FF))),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(vertical = 8.dp, horizontal = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x5500D4FF))
                                .padding(horizontal = 8.dp, vertical = 1.dp)
                        ) {
                            Text(
                                if (lang == "EN") "SCOREBOARD" else "Marcador",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("${war.scoreA}", color = Color(0xFF33E8FF), fontFamily = SharkDisplayFont, fontSize = 32.sp)
                            Text("-", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 24.sp)
                            Text("${war.scoreB}", color = Color(0xFFE070FF), fontFamily = SharkDisplayFont, fontSize = 32.sp)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            if (lang == "EN") "🏆 First to ${war.settings.targetWins} wins takes the war."
                            else "🏆 Primer clan en llegar a ${war.settings.targetWins} victorias gana la partida.",
                            color = SharkGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Team B Panel (Neon Purple)
                ClanRosterPanel(
                    clan = war.clanB,
                    maxSlots = war.settings.maxPerClan,
                    accent = themeB.primary,
                    secondary = themeB.secondary,
                    lang = lang,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }

            // Bottom Info Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoPill(
                    icon = "🏆",
                    label = if (lang == "EN") "Victory System" else "Sistema de Victoria",
                    value = "${war.settings.targetWins} ${if (lang == "EN") "Wins" else "Victorias"}",
                    borderColor = SharkGold,
                    modifier = Modifier.weight(1f)
                )
                val mapThumbRes = when (selectedBiome.id) {
                    "beach" -> com.example.R.drawable.img_biome_beach
                    "coral" -> com.example.R.drawable.img_biome_coral
                    "city" -> com.example.R.drawable.img_biome_city
                    "sunken" -> com.example.R.drawable.img_biome_sunken
                    "arctic" -> com.example.R.drawable.img_biome_arctic
                    "volcano" -> com.example.R.drawable.img_biome_volcano
                    "islands" -> com.example.R.drawable.img_biome_islands
                    "atlantis" -> com.example.R.drawable.img_biome_atlantis
                    "abyss_trench" -> com.example.R.drawable.img_biome_abyss_trench
                    else -> com.example.R.drawable.img_biome_ocean
                }
                InfoPill(
                    icon = "🗺",
                    label = if (lang == "EN") "Map" else "Mapa",
                    value = if (lang == "EN") selectedBiome.nameEn else selectedBiome.nameEs,
                    borderColor = SharkCyan,
                    thumbRes = mapThumbRes,
                    modifier = Modifier.weight(1.2f)
                )
                InfoPill(
                    icon = "⏱",
                    label = if (lang == "EN") "Match Time" else "Tiempo por Partida",
                    value = "%d:%02d".format(war.settings.matchTimeSec / 60, war.settings.matchTimeSec % 60),
                    borderColor = Color(0xFF00F0FF),
                    modifier = Modifier.weight(1f)
                )
                InfoPill(
                    icon = "⚔",
                    label = if (lang == "EN") "Mode" else "Modo",
                    value = if (lang == "EN") war.settings.mode.labelEn else war.settings.mode.labelEs,
                    borderColor = SharkPurple,
                    modifier = Modifier.weight(1.1f)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Bottom Controls: Chat del Clan | ¡A JUGAR! | Salir de la Sala
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ClanNeonButton(
                    text = if (lang == "EN") "Clan Chat" else "Chat del Clan",
                    icon = Icons.Rounded.Chat,
                    topColor = Color(0xFF0A4F88),
                    bottomColor = Color(0xFF042240),
                    borderColor = SharkCyan,
                    height = 44.dp,
                    fontSize = 11.sp,
                    testTag = "clan_war_chat_btn",
                    onClick = { showChatDrawer = true }
                )
                ClanNeonButton(
                    text = if (lang == "EN") "PLAY WAR!" else "¡A JUGAR!",
                    icon = Icons.Rounded.SportsMma,
                    topColor = Color(0xFFE03BFF),
                    bottomColor = Color(0xFF5D00D4),
                    borderColor = Color(0xFFFFD6FF),
                    height = 48.dp,
                    fontSize = 15.5.sp,
                    modifier = Modifier.width(230.dp),
                    testTag = "clan_war_play_btn",
                    onClick = onStartMatch
                )
                ClanNeonButton(
                    text = if (lang == "EN") "Leave Room" else "Salir de la Sala",
                    icon = Icons.Rounded.ExitToApp,
                    topColor = Color(0xFF9E1F3A),
                    bottomColor = Color(0xFF420A18),
                    borderColor = Color(0xFFFF9DB5),
                    height = 44.dp,
                    fontSize = 11.sp,
                    onClick = onBack
                )
            }
        }

        if (showConfigModal) {
            WarConfigModal(
                lang = lang,
                settings = war.settings,
                onSave = {
                    onUpdateSettings(it)
                    showConfigModal = false
                },
                onDismiss = { showConfigModal = false }
            )
        }

        if (showChatDrawer) {
            WarChatModal(
                lang = lang,
                war = war,
                onSend = onSendWarChat,
                onDismiss = { showChatDrawer = false }
            )
        }
    }
}

@Composable
private fun ClanRosterPanel(
    clan: ClanInfo,
    maxSlots: Int,
    accent: Color,
    secondary: Color,
    lang: String,
    modifier: Modifier = Modifier
) {
    val shownMembers = clan.members.sortedBy { it.role.order }.take(maxSlots)
    val emptySlots = (maxSlots - shownMembers.size).coerceAtLeast(0)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.22f), Color(0xCC04152E), Color(0xE0020B1F))
                )
            )
            .border(
                2.5.dp,
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.7f), accent, secondary)),
                RoundedCornerShape(18.dp)
            )
    ) {
        if (clan.bannerUri.isNotBlank()) {
            com.example.ui.components.LocalCustomImageView(
                path = clan.bannerUri,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.65f
            )
            Box(Modifier.fillMaxSize().background(Color(0x88031024)))
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClanEmblemShield(clan.emblem, accent, secondary, size = 38.dp, showTopCrown = true, photoUri = clan.photoUri)
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        clan.name,
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "(${shownMembers.size}/$maxSlots)",
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        Spacer(Modifier.height(4.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items(shownMembers, key = { it.id }) { m ->
                RosterRow(m, lang, accent)
            }
            items(emptySlots) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x5503142C))
                        .border(0.8.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        if (lang == "EN") "— Empty Slot (Waiting real player)" else "— Ranura Vacía (Esperando jugador real)",
                        color = Color(0xB3C5E2FF),
                        fontSize = 9.5.sp
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun RosterRow(m: ClanMember, lang: String, accent: Color) {
    val roleColor = when (m.role) {
        ClanRole.LEADER -> SharkGold
        ClanRole.SUBLEADER -> SharkCyan
        ClanRole.MEMBER -> Color(0xFFB8CDE0)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(31.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x88072042))
            .border(0.8.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp)
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (m.isOnline) SharkEmerald else Color(0xFF607D8B))
        )
        Spacer(Modifier.width(6.dp))
        Text(
            if (m.role == ClanRole.LEADER) "👑 ${m.name}" else m.name,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (lang == "EN") m.role.labelEn else m.role.labelEs,
            color = roleColor,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun InfoPill(
    icon: String,
    label: String,
    value: String,
    borderColor: Color,
    thumbRes: Int? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xD8051E42), Color(0xDD0A1030))))
            .border(1.5.dp, Brush.horizontalGradient(listOf(borderColor, borderColor.copy(alpha = 0.4f))), RoundedCornerShape(11.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        if (thumbRes != null) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = thumbRes),
                contentDescription = value,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp, 26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, borderColor.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
            )
        } else {
            Text(icon, fontSize = 15.sp)
        }
        Column {
            Text(label, color = Color(0xFFADE5FF), fontSize = 8.5.sp, maxLines = 1)
            Text(value, color = Color.White, fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WarConfigModal(
    lang: String,
    settings: ClanWarSettings,
    onSave: (ClanWarSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var targetWins by remember { mutableIntStateOf(settings.targetWins) }
    var isCustom by remember { mutableStateOf(settings.isCustomTarget) }
    var mapId by remember { mutableStateOf(settings.mapBiomeId) }
    var timeSec by remember { mutableIntStateOf(settings.matchTimeSec) }
    var maxPerClan by remember { mutableIntStateOf(settings.maxPerClan) }
    var mode by remember { mutableStateOf(settings.mode) }
    var allowSpec by remember { mutableStateOf(settings.allowSpectators) }
    var password by remember { mutableStateOf(settings.password) }
    var noBosses by remember { mutableStateOf(settings.noBosses) }
    var noOpPowers by remember { mutableStateOf(settings.noOpPowers) }
    var ffOff by remember { mutableStateOf(settings.friendlyFireOff) }
    var dmgBoost by remember { mutableStateOf(settings.damageBoost) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD8010814))
            .clickable { onDismiss() }
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0A244A), Color(0xFF041024))))
                .border(2.dp, Brush.horizontalGradient(listOf(SharkCyan, SharkPurple)), RoundedCornerShape(20.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SharkGold)
                    Text(
                        if (lang == "EN") "MATCH CONFIGURATION" else "CONFIGURACIÓN DE PARTIDA",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 18.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Victory Target Selector: 3, 5, 6, 10, Personalizado
                Text(if (lang == "EN") "Victory System (wins needed):" else "Sistema de Victorias (para ganar):", color = SharkGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(3, 5, 6, 10).forEach { w ->
                        val active = !isCustom && targetWins == w
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF423100) else Color(0xFF061A35))
                                .border(1.5.dp, if (active) SharkGold else Color(0xFF28527A), RoundedCornerShape(10.dp))
                                .clickable {
                                    isCustom = false
                                    targetWins = w
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$w", color = if (active) SharkGold else Color.White, fontFamily = SharkDisplayFont, fontSize = 14.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isCustom) Color(0xFF39125E) else Color(0xFF061A35))
                            .border(1.5.dp, if (isCustom) SharkPurple else Color(0xFF28527A), RoundedCornerShape(10.dp))
                            .clickable { isCustom = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (lang == "EN") "Custom" else "Personalizado", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (isCustom) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (lang == "EN") "Custom wins:" else "Victorias personalizadas:", color = TextSecondary, fontSize = 11.sp)
                        IconButton(onClick = { if (targetWins > 1) targetWins-- }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Less", tint = SharkCyan)
                        }
                        Text("$targetWins", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 18.sp)
                        IconButton(onClick = { if (targetWins < 25) targetWins++ }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = "More", tint = SharkCyan)
                        }
                    }
                }

                // Combat Map
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Map, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(16.dp))
                    Text(if (lang == "EN") "Combat Map:" else "Mapa de combate:", color = SharkCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    GameCatalog.biomes.take(4).forEach { b ->
                        val active = mapId == b.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF0C3A6D) else Color(0xFF051833))
                                .border(1.5.dp, if (active) SharkCyan else Color(0xFF28527A), RoundedCornerShape(10.dp))
                                .clickable { mapId = b.id }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                (if (lang == "EN") b.nameEn else b.nameEs).substringBefore(" "),
                                color = if (active) Color.White else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Match Time & Max per Clan
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                            Text(if (lang == "EN") "Time:" else "Tiempo:", color = SharkCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(60 to "1:00", 120 to "2:00", 180 to "3:00", 300 to "5:00").forEach { (sec, lbl) ->
                                val active = timeSec == sec
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Color(0xFF0E4B8A) else Color(0xFF061E3D))
                                        .border(1.4.dp, if (active) Color(0xFF00F0FF) else Color(0xFF2B608F), RoundedCornerShape(8.dp))
                                        .clickable { timeSec = sec },
                                    contentAlignment = Alignment.Center
                                ) { Text(lbl, color = if (active) Color.White else TextSecondary, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold) }
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (lang == "EN") "Max per clan:" else "Máx por clan:", color = SharkCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(3, 5, 6, 8).forEach { cnt ->
                                val active = maxPerClan == cnt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Color(0xFF39125E) else Color(0xFF051833))
                                        .border(1.dp, if (active) SharkPurple else Color(0xFF28527A), RoundedCornerShape(8.dp))
                                        .clickable { maxPerClan = cnt },
                                    contentAlignment = Alignment.Center
                                ) { Text("${cnt}v${cnt}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }

                // Mode selector
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    ClanRoomMode.entries.forEach { m ->
                        val active = mode == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF39125E) else Color(0xFF051833))
                                .border(1.2.dp, if (active) SharkPurple else Color(0xFF28527A), RoundedCornerShape(10.dp))
                                .clickable { mode = m },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (lang == "EN") m.labelEn else m.labelEs, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }

                // Toggles: Spectators + Combat Rules
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        RuleToggleRow(if (lang == "EN") "Allow Spectators" else "Permitir espectadores", allowSpec) { allowSpec = it }
                        RuleToggleRow(if (lang == "EN") "No Bosses" else "Sin Jefes (Bosses)", noBosses) { noBosses = it }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        RuleToggleRow(if (lang == "EN") "Friendly Fire Off" else "Sin fuego amigo", ffOff) { ffOff = it }
                        RuleToggleRow(if (lang == "EN") "Damage Boost +20%" else "Daño +20%", dmgBoost) { dmgBoost = it }
                    }
                }
                RuleToggleRow(if (lang == "EN") "No OP Powers" else "Sin poderes OP", noOpPowers) { noOpPowers = it }

                OutlinedTextField(
                    value = password,
                    onValueChange = { if (it.length <= 16) password = it },
                    singleLine = true,
                    label = { Text(if (lang == "EN") "Room password (optional)" else "Contraseña de sala (opcional)", color = SharkCyan) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClanNeonButton(text = if (lang == "EN") "Cancel" else "Cancelar", topColor = Color(0xFF3A4A5E), bottomColor = Color(0xFF1F2B38), modifier = Modifier.weight(1f), onClick = onDismiss)
                ClanNeonButton(
                    text = if (lang == "EN") "Save Config" else "✓ Guardar Configuración",
                    topColor = SharkEmerald,
                    bottomColor = Color(0xFF007B34),
                    modifier = Modifier.weight(1.2f),
                    testTag = "clan_war_config_save",
                    onClick = {
                        onSave(
                            ClanWarSettings(
                                targetWins = targetWins.coerceIn(1, 25),
                                isCustomTarget = isCustom,
                                mapBiomeId = mapId,
                                matchTimeSec = timeSec,
                                maxPerClan = maxPerClan,
                                mode = mode,
                                allowSpectators = allowSpec,
                                password = password.trim(),
                                noBosses = noBosses,
                                noOpPowers = noOpPowers,
                                friendlyFireOff = ffOff,
                                damageBoost = dmgBoost
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun RuleToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = SharkCyan)
        )
    }
}

@Composable
private fun WarChatModal(
    lang: String,
    war: ClanWarState,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8010814))
            .clickable { onDismiss() }
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF07234B), Color(0xFF030D1F))))
                .border(2.dp, SharkCyan, RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (lang == "EN") "CLAN WAR CHAT" else "CHAT DEL CLAN", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 16.sp)
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(war.chatMessages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x88041A36))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "${msg.sender} • ${msg.role.labelEs}",
                            color = if (msg.role == ClanRole.LEADER) SharkGold else SharkCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(msg.text, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 120) draft = it },
                    singleLine = true,
                    placeholder = { Text(if (lang == "EN") "Write to your clan..." else "Escribe a tu clan...", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft.trim())
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SharkCyan)
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Color(0xFF001424))
                }
            }
        }
    }
}
