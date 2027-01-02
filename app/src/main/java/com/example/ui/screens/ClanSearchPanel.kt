package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClanInfo
import com.example.data.clanThemeById
import com.example.ui.components.ClanEmblemShield
import com.example.ui.components.ClanNeonButton
import com.example.ui.components.LocalCustomImageView
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextSecondary
import java.io.File

private fun decodeClanBase64(b64: String): ImageBitmap? {
    val clean = b64.substringAfter("base64,").trim()
    if (clean.isBlank()) return null
    return runCatching {
        val bytes = runCatching { Base64.decode(clean, Base64.NO_WRAP) }
            .getOrElse { Base64.decode(clean, Base64.DEFAULT) }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

@Composable
internal fun SearchClanPanel(
    lang: String,
    clans: List<ClanInfo>,
    onJoinClan: (ClanInfo) -> Unit,
    onSwitchToCreate: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(clans, query) {
        val q = query.trim()
        if (q.isBlank()) clans else clans.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.tag.contains(q, ignoreCase = true) ||
                it.leaderName.contains(q, ignoreCase = true)
        }
    }
    var selectedId by remember(filtered) {
        mutableStateOf(filtered.firstOrNull()?.id.orEmpty())
    }
    val selectedClan = filtered.firstOrNull { it.id == selectedId } ?: filtered.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(Color(0xC206244F), Color(0xCC04142E), Color(0xD8150838))))
            .border(
                2.5.dp,
                Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFF536DFE), Color(0xFFAA4DFF), Color(0xFF00F0FF))),
                RoundedCornerShape(20.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { if (it.length <= 30) query = it },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = SharkCyan)
                },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar", tint = TextSecondary)
                        }
                    }
                },
                placeholder = {
                    Text(
                        if (lang == "EN") "Search clan by name or tag..." else "Buscar clan por nombre o tag...",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = SharkCyan,
                    unfocusedBorderColor = Color(0x6600D4FF),
                    focusedContainerColor = Color(0xAA03172C),
                    unfocusedContainerColor = Color(0x8803172C)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("clan_search_input")
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xAA062A4C))
                    .border(1.2.dp, SharkCyan.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    if (lang == "EN") "${filtered.size} FOUND" else "${filtered.size} CLANES",
                    color = SharkCyan,
                    fontFamily = SharkDisplayFont,
                    fontSize = 11.sp
                )
            }
        }

        if (filtered.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x88041529))
                    .border(1.2.dp, Color(0x4400D4FF), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(20.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(44.dp))
                    Text(
                        if (query.isBlank()) {
                            if (lang == "EN") "No clans available yet" else "Aún no hay clanes creados"
                        } else {
                            if (lang == "EN") "No clan matches \"$query\"" else "No se encontró el clan \"$query\""
                        },
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 16.sp
                    )
                    Text(
                        if (lang == "EN") "Try another name or found your own clan for free."
                        else "Prueba otro nombre o crea tu propio clan totalmente gratis.",
                        color = TextSecondary,
                        fontSize = 11.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    ClanNeonButton(
                        text = if (lang == "EN") "CREATE MY CLAN" else "CREAR MI CLAN",
                        icon = Icons.Rounded.Add,
                        topColor = Color(0xFF00E676),
                        bottomColor = Color(0xFF008F44),
                        borderColor = Color(0xFFB3FFD8),
                        height = 44.dp,
                        fontSize = 11.5.sp,
                        testTag = "clan_search_go_create",
                        onClick = onSwitchToCreate
                    )
                }
            }
        } else {
            // 2-Column List + Full Clan Profile & Banner Preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left: Matching Clans List
                LazyColumn(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { clan ->
                        val active = clan.id == selectedClan?.id
                        val cTheme = clanThemeById(clan.themeId)
                        val hasLocalPhoto = clan.photoUri.isNotBlank() && File(clan.photoUri).exists()
                        val cloudPhoto = remember(clan.photoBase64) {
                            if (hasLocalPhoto) null else decodeClanBase64(clan.photoBase64)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) Brush.horizontalGradient(listOf(cTheme.primary.copy(alpha = 0.28f), Color(0xDD072444)))
                                    else Brush.horizontalGradient(listOf(Color(0x9904182D), Color(0x99031325)))
                                )
                                .border(
                                    width = if (active) 1.8.dp else 1.dp,
                                    color = if (active) cTheme.primary else Color(0x4438C8FF),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedId = clan.id }
                                .padding(horizontal = 9.dp, vertical = 7.dp)
                                .testTag("clan_search_item_${clan.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF06213F))
                                    .border(1.5.dp, cTheme.primary, CircleShape)
                            ) {
                                when {
                                    hasLocalPhoto -> LocalCustomImageView(
                                        path = clan.photoUri,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                    cloudPhoto != null -> Image(
                                        bitmap = cloudPhoto,
                                        contentDescription = clan.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                    else -> ClanEmblemShield(
                                        emblem = clan.emblem,
                                        primary = cTheme.primary,
                                        secondary = cTheme.secondary,
                                        size = 34.dp
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        clan.name,
                                        color = Color.White,
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "[${clan.tag}]",
                                        color = cTheme.primary,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    "Nv.${clan.level} • ${clan.members.size}/${clan.maxMembers} • MMR ${clan.rankingPoints}",
                                    color = TextSecondary,
                                    fontSize = 9.5.sp,
                                    maxLines = 1
                                )
                            }
                            Text("›", color = cTheme.primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Right: Selected Clan Banner + Profile Photo + Description + Join Button
                selectedClan?.let { clan ->
                    ClanPreviewDetailCard(
                        lang = lang,
                        clan = clan,
                        onJoinClan = { onJoinClan(clan) },
                        modifier = Modifier
                            .weight(1.45f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun ClanPreviewDetailCard(
    lang: String,
    clan: ClanInfo,
    onJoinClan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = clanThemeById(clan.themeId)
    val hasLocalBanner = remember(clan.bannerUri) { clan.bannerUri.isNotBlank() && File(clan.bannerUri).exists() }
    val cloudBanner = remember(clan.bannerBase64, hasLocalBanner) {
        if (hasLocalBanner) null else decodeClanBase64(clan.bannerBase64)
    }
    val hasLocalPhoto = remember(clan.photoUri) { clan.photoUri.isNotBlank() && File(clan.photoUri).exists() }
    val cloudPhoto = remember(clan.photoBase64, hasLocalPhoto) {
        if (hasLocalPhoto) null else decodeClanBase64(clan.photoBase64)
    }
    val isFull = clan.members.size >= clan.maxMembers

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(theme.secondary.copy(alpha = 0.55f), Color(0xEE041229))))
            .border(1.8.dp, theme.primary.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
    ) {
        // Full-card Banner Background
        when {
            hasLocalBanner -> LocalCustomImageView(
                path = clan.bannerUri,
                modifier = Modifier.matchParentSize(),
                alpha = 0.88f
            )
            cloudBanner != null -> Image(
                bitmap = cloudBanner,
                contentDescription = "Banner de ${clan.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            else -> Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(theme.primary.copy(alpha = 0.30f), Color(0xFF061B3A), theme.secondary.copy(alpha = 0.45f))
                        )
                    )
            )
        }
        // Readability Scrim
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x33020A18),
                        0.42f to Color(0x88030F24),
                        1f to Color(0xE8020A18)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Hero: Profile Photo / Emblem + Name + Tag + Stats
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC06213F))
                        .border(2.2.dp, theme.primary, CircleShape)
                ) {
                    when {
                        hasLocalPhoto -> LocalCustomImageView(
                            path = clan.photoUri,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                        cloudPhoto != null -> Image(
                            bitmap = cloudPhoto,
                            contentDescription = clan.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                        else -> ClanEmblemShield(
                            emblem = clan.emblem,
                            primary = theme.primary,
                            secondary = theme.secondary,
                            size = 62.dp,
                            isBannerPennant = true
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            clan.name,
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 20.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(theme.primary.copy(alpha = 0.25f))
                                .border(1.dp, theme.primary, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                "[${clan.tag}]",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        if (lang == "EN") "Leader: ${clan.leaderName} • Created ${clan.createdDate}"
                        else "Líder: ${clan.leaderName} • Creado ${clan.createdDate}",
                        color = Color(0xFFD3F0FF),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ClanMiniStatPill(Icons.Rounded.Star, "NVL ${clan.level}", SharkGold)
                        ClanMiniStatPill(Icons.Rounded.Group, "${clan.members.size}/${clan.maxMembers}", SharkCyan)
                        ClanMiniStatPill(Icons.Rounded.EmojiEvents, "${clan.warsWon}V/${clan.warsLost}D", SharkPurple)
                    }
                }
            }

            // Description Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xBB041529))
                    .border(1.2.dp, theme.primary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    if (lang == "EN") "CLAN DESCRIPTION" else "DESCRIPCIÓN DEL CLAN",
                    color = theme.primary,
                    fontFamily = SharkDisplayFont,
                    fontSize = 10.sp
                )
                Text(
                    clan.description.ifBlank {
                        if (lang == "EN") "United by the ocean, strong in battle."
                        else "Unidos por el mar, fuertes en la batalla."
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.weight(1f))

            // Bottom Join Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "MMR ${clan.rankingPoints}",
                        color = SharkGold,
                        fontFamily = SharkDisplayFont,
                        fontSize = 14.sp
                    )
                    Text(
                        if (isFull) {
                            if (lang == "EN") "Clan is full" else "Cupos completos"
                        } else {
                            if (lang == "EN") "Open to join" else "Disponible para unirse"
                        },
                        color = if (isFull) SharkRuby else SharkEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                ClanNeonButton(
                    text = if (isFull) {
                        if (lang == "EN") "FULL" else "LLENO"
                    } else {
                        if (lang == "EN") "JOIN CLAN" else "UNIRSE AL CLAN"
                    },
                    icon = Icons.Rounded.Group,
                    topColor = if (isFull) Color(0xFF455A64) else Color(0xFF00F07A),
                    bottomColor = if (isFull) Color(0xFF263238) else Color(0xFF008F44),
                    borderColor = if (isFull) Color(0xFF90A4AE) else Color(0xFFC2FFE0),
                    height = 46.dp,
                    fontSize = 12.sp,
                    testTag = "join_clan_btn",
                    enabled = !isFull,
                    onClick = onJoinClan
                )
            }
        }
    }
}

@Composable
private fun ClanMiniStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xAA041529))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(12.dp))
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
    }
}
