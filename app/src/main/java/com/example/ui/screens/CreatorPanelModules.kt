package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.data.CodeClaimRecord
import com.example.data.CreatorEventRecord
import com.example.data.GameCatalog
import com.example.data.GmEventProposal
import com.example.data.ModHistoryRecord
import com.example.data.PromoCodeEntity
import com.example.data.ReportEntity
import com.example.game.sharkDrawableRes
import com.example.ui.components.AnimatedRoleTagBadge
import com.example.ui.components.GlossyMenuButton
import com.example.ui.components.formatNumber
import com.example.ui.theme.SharkAmber
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.data.GAME_ROLES
import com.example.data.GameRoleSpec
import com.example.data.isStrictOwnerRole
import com.example.data.normalizeRoleCode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

internal data class CreatorMergedPlayer(
    val key: String,
    val cloudUid: String?,
    val acc: AccountEntity,
    val hasCloud: Boolean
)

@Composable
internal fun CreatorInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    numericOnly: Boolean = false
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        cursorBrush = SolidColor(SharkCyan),
        keyboardOptions = if (numericOnly) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        textStyle = TextStyle(color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Medium),
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF031426))
            .border(1.dp, Color(0x6638C8FF), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(placeholder, color = TextSecondary, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                inner()
            }
        }
    )
}

private fun formatRelativeTime(ts: Long): String {
    val diffMin = ((System.currentTimeMillis() - ts).coerceAtLeast(0L) / 60_000L)
    return when {
        diffMin < 1 -> "Hace un momento"
        diffMin < 60 -> "Hace $diffMin min"
        diffMin < 1440 -> "Hace ${diffMin / 60} h"
        else -> "Hace ${diffMin / 1440} d"
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  1. PANEL JUGADORES TAB (Table layout matching Panel_Jugadores_05bbae68.png)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
internal fun CreatorPlayersTableTab(
    players: List<CreatorMergedPlayer>,
    onViewProfile: (CreatorMergedPlayer) -> Unit,
    onSelectForRewards: (CreatorMergedPlayer) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("EN LÍNEA") } // TODOS, EN LÍNEA, OFFLINE, BANEADOS
    val clipboard = LocalClipboardManager.current

    val filtered = remember(players, query, statusFilter) {
        players.filter { entry ->
            val p = entry.acc
            val matchStatus = when (statusFilter) {
                "EN LÍNEA" -> p.status == "ONLINE" && !p.isBanned
                "OFFLINE" -> p.status != "ONLINE" && !p.isBanned
                "BANEADOS" -> p.isBanned
                else -> true
            }
            val q = query.trim()
            val matchQuery = q.isBlank() ||
                p.displayName.contains(q, true) ||
                p.username.contains(q, true) ||
                p.role.contains(q, true)
            matchStatus && matchQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Search + Status Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC04182D))
                    .border(1.2.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp)
            ) {
                Icon(Icons.Rounded.Search, null, tint = SharkCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    cursorBrush = SolidColor(SharkCyan),
                    textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) Text("Buscar jugador...", color = TextSecondary, fontSize = 10.sp)
                            inner()
                        }
                    }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("EN LÍNEA", "TODOS", "OFFLINE", "BANEADOS").forEach { f ->
                    val active = statusFilter == f
                    val dot = when (f) {
                        "EN LÍNEA" -> SharkEmerald
                        "BANEADOS" -> SharkRuby
                        else -> SharkCyan
                    }
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) dot.copy(alpha = 0.25f) else Color(0xCC04182D))
                            .border(1.2.dp, if (active) dot else Color(0x4438C8FF), RoundedCornerShape(10.dp))
                            .clickable { statusFilter = f }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(f, color = if (active) Color.White else TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Scrollable Table Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xD8041A32))
                .border(1.4.dp, SharkCyan.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A3256))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(24.dp))
                Text("JUGADOR", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1.4f))
                Text("NIVEL", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(48.dp))
                Text("RANGO", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(0.85f))
                Text("ESTADO", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(0.8f))
                Text("ACCIÓN", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(126.dp))
            }

            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                itemsIndexed(filtered, key = { _, e -> e.key }) { idx, entry ->
                    val p = entry.acc
                    val dot = when {
                        p.isBanned -> SharkRuby
                        p.status == "ONLINE" -> SharkEmerald
                        else -> Color.Gray
                    }
                    val stText = when {
                        p.isBanned -> "Baneado"
                        p.status == "ONLINE" -> "En línea"
                        else -> "Desconectado"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (idx % 2 == 0) Color(0x55082644) else Color.Transparent)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${idx + 1}", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp, modifier = Modifier.width(24.dp))
                        Row(Modifier.weight(1.4f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF0A3A5E)).border(1.dp, SharkCyan, CircleShape)
                            ) {
                                Image(painterResource(sharkDrawableRes(p.selectedSharkId)), p.displayName, Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit)
                            }
                            Text(p.displayName.ifBlank { p.username }, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Box(
                            modifier = Modifier.width(48.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0E3C66))
                                    .border(1.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text("${p.level}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Box(Modifier.weight(0.85f)) {
                            AnimatedRoleTagBadge(role = p.role, customTag = p.customTag, compact = true)
                        }
                        Row(Modifier.weight(0.8f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
                            Text(stText, color = dot, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Row(Modifier.width(126.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF00B0FF), Color(0xFF00E5FF))))
                                    .clickable { onViewProfile(entry) }
                                    .padding(horizontal = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Rounded.Visibility, null, tint = Color(0xFF021426), modifier = Modifier.size(12.dp))
                                    Text("PERFIL", color = Color(0xFF021426), fontSize = 7.8.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(SharkGold.copy(alpha = 0.25f))
                                    .border(1.dp, SharkGold, RoundedCornerShape(7.dp))
                                    .clickable { onSelectForRewards(entry) }
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("PREM.", color = SharkGold, fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }

        // Footer Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC06223E))
                    .border(1.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(Icons.Rounded.Group, null, tint = SharkCyan, modifier = Modifier.size(16.dp))
                Text("Total de jugadores: ${players.size}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            GlossyMenuButton(
                text = "INVITAR JUGADOR",
                icon = Icons.Rounded.PersonAdd,
                topColor = Color(0xFF00D4FF),
                bottomColor = SharkCyanDark,
                height = 38.dp,
                fontSize = 10.sp,
                onClick = {
                    clipboard.setText(AnnotatedString("¡Únete a mi sala en SHARK ONLINE!"))
                    onFeedback("Invitación copiada al portapapeles", false)
                }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  2. PREMIOS TAB (Matching Premios_5674ef7b.png — 3x3 actions + online list)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
internal fun CreatorRewardsTab(
    players: List<CreatorMergedPlayer>,
    initialSelectedKey: String,
    onExecuteAction: (CreatorMergedPlayer, String, Int, String) -> Unit,
    onViewProfile: (CreatorMergedPlayer) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedKey by remember(initialSelectedKey) { mutableStateOf(initialSelectedKey.ifBlank { players.firstOrNull()?.key.orEmpty() }) }
    var amountText by remember { mutableStateOf("10000") }
    var reasonText by remember { mutableStateOf("") }

    val selected = players.firstOrNull { it.key == selectedKey } ?: players.firstOrNull()
    val filtered = remember(players, query) {
        val q = query.trim()
        if (q.isBlank()) players else players.filter { it.acc.displayName.contains(q, true) || it.acc.username.contains(q, true) }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Search Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CreatorInputField(query, { query = it }, "Buscar jugador...", Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SharkCyan)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Search, null, tint = Color(0xFF021426), modifier = Modifier.size(18.dp))
            }
        }

        if (selected != null) {
            val p = selected.acc
            val xpNeed = GameCatalog.xpForLevel(p.level).coerceAtLeast(1)
            val xpFrac = (p.xp.toFloat() / xpNeed).coerceIn(0f, 1f)

            // Selected Player Hero Card + 3x3 Quick Action Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xDD072748), Color(0xDD031426))))
                    .border(1.5.dp, SharkCyan, RoundedCornerShape(14.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF082E50))
                            .border(2.dp, SharkCyan, CircleShape)
                    ) {
                        Image(painterResource(sharkDrawableRes(p.selectedSharkId)), p.displayName, Modifier.fillMaxSize().padding(4.dp), contentScale = ContentScale.Fit)
                    }
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(p.displayName.ifBlank { p.username }, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 13.5.sp, maxLines = 1)
                            Icon(Icons.Rounded.Verified, null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                        }
                        AnimatedRoleTagBadge(role = p.role, customTag = p.customTag, compact = true)
                        Text("Nivel ${p.level}", color = TextSecondary, fontSize = 9.sp)
                    }
                    // ORO / GEMA / XP Readout
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RewardStatPill("ORO", formatNumber(p.coins), SharkGold)
                        RewardStatPill("GEMA", formatNumber(p.gems), SharkCyan)
                        RewardStatPill("XP", formatNumber(p.xp), Color(0xFFD57BFF))
                    }
                }
                // XP bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF071526))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(xpFrac.coerceAtLeast(0.06f))
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF7C4DFF), SharkCyan)))
                    )
                }

                // Amount & Reason Row
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CreatorInputField(amountText, { amountText = it.filter { c -> c.isDigit() } }, "Cantidad (ej: 10000)", Modifier.weight(0.9f), numericOnly = true)
                    CreatorInputField(reasonText, { reasonText = it }, "Motivo (opcional)", Modifier.weight(1.2f))
                }

                // 3x3 Quick Action Grid matching Premios_5674ef7b.png
                val safeAmt = amountText.toLongOrNull()?.coerceIn(1L, 999_999_999L)?.toInt() ?: 0
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    RewardActionTile(Modifier.weight(1f), "DAR ORO", Icons.Rounded.MonetizationOn, SharkGold) {
                        if (safeAmt <= 0) onFeedback("Ingresa una cantidad válida > 0", true)
                        else onExecuteAction(selected, "GIVE_MONEY", safeAmt, reasonText)
                    }
                    RewardActionTile(Modifier.weight(1f), "DAR GEMA", Icons.Rounded.Diamond, SharkCyan) {
                        if (safeAmt <= 0) onFeedback("Ingresa una cantidad válida > 0", true)
                        else onExecuteAction(selected, "GIVE_GEMS", safeAmt, reasonText)
                    }
                    RewardActionTile(Modifier.weight(1f), "DAR TIBURÓN", Icons.Rounded.AutoAwesome, Color(0xFF64FFDA)) {
                        onExecuteAction(selected, "GIVE_SHARK", 1, reasonText.ifBlank { "leviathan_crystal" })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    RewardActionTile(Modifier.weight(1f), "DAR XP", Icons.Rounded.AutoAwesome, Color(0xFFCE93D8)) {
                        val xp = amountText.toIntOrNull()?.coerceIn(100, 999_999) ?: 2500
                        onExecuteAction(selected, "GIVE_XP", xp, reasonText.ifBlank { "XP Creador" })
                    }
                    RewardActionTile(Modifier.weight(1f), "DAR SKIN", Icons.Rounded.VerifiedUser, Color(0xFF80D8FF)) {
                        onExecuteAction(selected, "GIVE_SKIN", 1, reasonText.ifBlank { "obsidian" })
                    }
                    RewardActionTile(Modifier.weight(1f), "DAR ESTELA", Icons.Rounded.Bolt, Color(0xFFE040FB)) {
                        onExecuteAction(selected, "GIVE_TRAIL", 1, reasonText.ifBlank { "galaxy_trail" })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    RewardActionTile(Modifier.weight(1f), "DAR NIVEL", Icons.Rounded.Bolt, Color(0xFFD57BFF)) {
                        val lv = amountText.toIntOrNull()?.coerceIn(1, 50) ?: 1
                        onExecuteAction(selected, "GIVE_LEVEL", lv, reasonText)
                    }
                    RewardActionTile(Modifier.weight(1f), "QUITAR ORO", Icons.Rounded.CardGiftcard, Color(0xFFFFB74D)) {
                        if (safeAmt <= 0) onFeedback("Ingresa una cantidad válida > 0", true)
                        else onExecuteAction(selected, "TAKE_MONEY", safeAmt, reasonText)
                    }
                    RewardActionTile(Modifier.weight(1f), if (p.isBanned) "DESBANEAR" else "BANEAR", Icons.Rounded.Block, SharkRuby) {
                        onExecuteAction(selected, if (p.isBanned) "UNBAN" else "BAN", 0, reasonText.ifBlank { "Sanción Creador" })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    RewardActionTile(Modifier.weight(1f), "VER PERFIL", Icons.Rounded.Visibility, Color(0xFF40C4FF)) {
                        onViewProfile(selected)
                    }
                    RewardActionTile(Modifier.weight(1f), "EXPULSAR", Icons.Rounded.Logout, SharkAmber) {
                        onExecuteAction(selected, "KICK", 0, reasonText.ifBlank { "Expulsado por Creador" })
                    }
                    RewardActionTile(Modifier.weight(1f), "SILENCIAR", Icons.AutoMirrored.Rounded.VolumeOff, Color(0xFFBA68C8)) {
                        onExecuteAction(selected, "MUTE", 0, reasonText.ifBlank { "Silenciado por Creador" })
                    }
                }
            }
        }

        // JUGADORES ONLINE list
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xD8041A32))
                .border(1.2.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("JUGADORES ONLINE", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.5.sp)
                Text("${filtered.count { it.acc.status == "ONLINE" }} ●", color = SharkEmerald, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
            }
            filtered.take(15).forEach { entry ->
                val active = entry.key == selected?.key
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (active) Color(0xFF0B4470) else Color(0x7706203A))
                        .border(1.dp, if (active) SharkCyan else Color(0x3338C8FF), RoundedCornerShape(9.dp))
                        .clickable { selectedKey = entry.key }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(entry.acc.displayName.ifBlank { entry.acc.username }, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Nv.${entry.acc.level} • ${if (entry.acc.status == "ONLINE") "En línea" else "Offline"}", color = if (entry.acc.status == "ONLINE") SharkEmerald else TextSecondary, fontSize = 9.sp)
                    Text("›", color = SharkCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RewardStatPill(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = accent, fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold)
        Text(value, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
    }
}

@Composable
private fun RewardActionTile(modifier: Modifier, label: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xDD062240))
            .border(1.2.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp)
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(15.dp))
        Text(label, color = Color.White, fontSize = 8.2.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  3. EVENTOS TAB (Matching Eventos_6052b38c.png + GM Approvals)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
internal fun CreatorEventsTab(
    events: List<CreatorEventRecord>,
    gmEvents: List<GmEventProposal>,
    onToggleEvent: (String) -> Unit,
    onCreateCustomEvent: (CreatorEventRecord) -> Unit,
    onApproveOrRejectGmEvent: (String, Boolean) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    var category by remember { mutableStateOf("Todos") }
    var search by remember { mutableStateOf("") }
    var selectedId by remember(events) { mutableStateOf(events.firstOrNull()?.id.orEmpty()) }
    var showCreate by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newReward by remember { mutableStateOf("10,000 monedas + 50 gemas") }
    var newCategory by remember { mutableStateOf("Especiales") }

    val filtered = remember(events, category, search) {
        events.filter { ev ->
            (category == "Todos" || ev.category.equals(category, true)) &&
                (search.isBlank() || ev.title.contains(search, true))
        }
    }
    val selected = filtered.firstOrNull { it.id == selectedId } ?: filtered.firstOrNull()

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        // Left category strip
        Column(
            modifier = Modifier
                .width(120.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Todos", "PVP", "Especiales", "Recompensas", "Temporales", "Globales").forEach { cat ->
                val active = category == cat
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) Brush.horizontalGradient(listOf(Color(0xFF0099FF), Color(0xFF00E5FF))) else SolidColor(Color(0xCC06203A)))
                        .border(1.dp, if (active) Color.White else Color(0x3338C8FF), RoundedCornerShape(8.dp))
                        .clickable { category = cat }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(cat, color = if (active) Color(0xFF021426) else Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(SharkEmerald.copy(alpha = 0.25f))
                    .border(1.2.dp, SharkEmerald, RoundedCornerShape(9.dp))
                    .clickable { showCreate = !showCreate }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("+ Crear Evento", color = Color(0xFFB9F6CA), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
        }

        // Center scrollable event list
        Column(modifier = Modifier.weight(1.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            CreatorInputField(search, { search = it }, "Buscar evento...")
            if (showCreate) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xEE072542))
                        .border(1.2.dp, SharkEmerald, RoundedCornerShape(10.dp))
                        .padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CreatorInputField(newTitle, { newTitle = it }, "Nombre del evento")
                    CreatorInputField(newReward, { newReward = it }, "Recompensa")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("PVP", "Especiales", "Globales").forEach { c ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (newCategory == c) SharkCyan else Color(0xFF0A2A48))
                                    .clickable { newCategory = c },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(c, color = if (newCategory == c) Color(0xFF021426) else Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    GlossyMenuButton(
                        text = "PUBLICAR EVENTO",
                        topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                        height = 34.dp, fontSize = 9.5.sp,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val t = newTitle.trim().ifBlank { "Evento Especial" }
                            onCreateCustomEvent(
                                CreatorEventRecord(
                                    id = "ev_${System.currentTimeMillis()}",
                                    title = t,
                                    category = newCategory,
                                    description = "Evento personalizado creado por el Creador.",
                                    rewardLabel = newReward.ifBlank { "10,000 monedas" },
                                    timerLabel = "Termina en: 24h",
                                    maxPlayersLabel = "Ilimitados",
                                    isActive = true
                                )
                            )
                            newTitle = ""
                            showCreate = false
                            onFeedback("Evento '$t' publicado", false)
                        }
                    )
                }
            }
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                items(filtered, key = { it.id }) { ev ->
                    val sel = ev.id == selected?.id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) Color(0xFF0B416C) else Color(0xCC051E36))
                            .border(1.2.dp, if (sel) SharkCyan else Color(0x4438C8FF), RoundedCornerShape(10.dp))
                            .clickable { selectedId = ev.id }
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(ev.title, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp, maxLines = 1)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (ev.isActive) Color(0xFF0F4C28) else Color(0xFF1F2F4C))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(if (ev.isActive) "Activo" else "Próximo", color = if (ev.isActive) SharkEmerald else SharkCyan, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Text(ev.description, color = TextSecondary, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(ev.timerLabel, color = SharkGold, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Ver ›", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                if (gmEvents.isNotEmpty()) {
                    item {
                        Text("PROPUESTAS GM", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 9.5.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    items(gmEvents, key = { "gm_${it.id}" }) { ge ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF08223C))
                                .padding(7.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${ge.title} • ${ge.rewardCoins} coins", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text("GM: ${ge.createdBy} • ${ge.status}", color = TextSecondary, fontSize = 7.5.sp)
                            }
                            if (ge.status == "PENDIENTE") {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(SharkEmerald).clickable { onApproveOrRejectGmEvent(ge.id, true) }.padding(horizontal = 7.dp, vertical = 4.dp)) {
                                        Text("OK", color = Color(0xFF021426), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(SharkRuby).clickable { onApproveOrRejectGmEvent(ge.id, false) }.padding(horizontal = 7.dp, vertical = 4.dp)) {
                                        Text("NO", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right detail card
        Column(
            modifier = Modifier
                .width(196.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(Color(0xDD0A2C50), Color(0xDD041529))))
                .border(1.4.dp, SharkCyan, RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Información del Evento", color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 10.sp)
            if (selected != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0E4A7A), Color(0xFF4A148C))))
                ) {
                    Icon(Icons.Rounded.EmojiEvents, null, tint = SharkGold, modifier = Modifier.size(34.dp))
                }
                Text(selected.title, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 12.sp)
                Text(selected.description, color = TextSecondary, fontSize = 8.5.sp)
                Text("⏱ ${selected.timerLabel}", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                Text("🏆 ${selected.rewardLabel}", color = SharkGold, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                Text("👥 ${selected.maxPlayersLabel}", color = Color.White, fontSize = 8.5.sp)
                GlossyMenuButton(
                    text = if (selected.isActive) "PAUSAR EVENTO" else "ACTIVAR EVENTO",
                    topColor = if (selected.isActive) SharkAmber else SharkEmerald,
                    bottomColor = if (selected.isActive) Color(0xFFB34700) else SharkEmeraldDark,
                    height = 38.dp, fontSize = 9.5.sp,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onToggleEvent(selected.id)
                        onFeedback("Estado actualizado: ${selected.title}", false)
                    }
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  4. STATS & LOGS TAB (Matching Stats_28640402.png)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
internal fun CreatorStatsTab(
    players: List<CreatorMergedPlayer>,
    pendingReportsCount: Int,
    modHistory: List<ModHistoryRecord>,
    onGoToReports: () -> Unit,
    onExportLogs: () -> Unit
) {
    val totalCoins = remember(players) { players.sumOf { it.acc.coins.toLong() } }
    val topKiller = remember(players) { players.maxByOrNull { it.acc.kills }?.acc }
    val topShark = remember(players) {
        val grouped = players.groupingBy { it.acc.selectedSharkId }.eachCount()
        val bestId = grouped.maxByOrNull { it.value }?.key ?: "megalodon"
        GameCatalog.sharkById(bestId).nameEs
    }
    val fmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Left 2x2 Summary KPIs
            Column(Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Resumen", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A2E50))
                            .border(1.dp, SharkCyan, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("● Últimas 24h", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    StatsKpiCard(Modifier.weight(1f), "JUGADORES", "${players.size}", "▲ ${players.count { it.acc.status == "ONLINE" }} online", SharkCyan, Icons.Rounded.Group)
                    StatsKpiCard(Modifier.weight(1f), "MONEDAS", formatNumber(totalCoins.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()), "▲ Economía activa", SharkGold, Icons.Rounded.MonetizationOn)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    StatsKpiCard(Modifier.weight(1f), "TOP KILLER", topKiller?.displayName ?: "—", "${topKiller?.kills ?: 0} kills 🏆", Color(0xFFFF5252), Icons.Rounded.Whatshot)
                    StatsKpiCard(Modifier.weight(1f), "TIBURÓN TOP", topShark, "Más equipado", Color(0xFF64FFDA), Icons.Rounded.AutoAwesome)
                }
            }

            // Right LOGS timeline
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .height(178.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xD8041A32))
                    .border(1.2.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("LOGS (${modHistory.size})", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.5.sp)
                    Text("Auditoria", color = SharkCyan, fontSize = 8.5.sp)
                }
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (modHistory.isEmpty()) {
                        Text("Sin acciones registradas aún.", color = TextSecondary, fontSize = 9.sp)
                    } else {
                        modHistory.take(15).forEach { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(Color(0xFF072340))
                                    .padding(horizontal = 7.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("${m.actorName} • ${m.action}", color = SharkGold, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("${m.targetName} (${m.reason})", color = Color.White, fontSize = 7.8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(fmt.format(Date(m.timestamp)), color = SharkCyan, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            GlossyMenuButton(
                text = "VER REPORTES ($pendingReportsCount)",
                icon = Icons.Rounded.Flag,
                topColor = Color(0xFF7B1FA2),
                bottomColor = Color(0xFF3A006B),
                borderColor = SharkRuby,
                height = 40.dp, fontSize = 10.sp,
                modifier = Modifier.weight(1f),
                onClick = onGoToReports
            )
            GlossyMenuButton(
                text = "EXPORTAR LOGS",
                icon = Icons.Rounded.Download,
                topColor = SharkCyan,
                bottomColor = SharkCyanDark,
                height = 40.dp, fontSize = 10.sp,
                modifier = Modifier.weight(1f),
                onClick = onExportLogs
            )
        }
    }
}

@Composable
private fun StatsKpiCard(modifier: Modifier, label: String, value: String, sub: String, accent: Color, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xD8051E38))
            .border(1.2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = 0.18f))
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(label, color = TextSecondary, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(value, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, color = SharkEmerald, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  5. REPORTES TAB (Matching Reportes_af3b93de.png)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
internal fun CreatorReportsTab(
    reports: List<ReportEntity>,
    onResolve: (Int) -> Unit,
    onQuickSanction: (targetName: String, action: String, reason: String) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    var filter by remember { mutableStateOf("PENDIENTES") } // PENDIENTES, RESUELTOS, TODOS
    val pendingCount = remember(reports) { reports.count { it.status == "ABIERTO" } }
    val filtered = remember(reports, filter) {
        when (filter) {
            "PENDIENTES" -> reports.filter { it.status == "ABIERTO" }
            "RESUELTOS" -> reports.filter { it.status != "ABIERTO" }
            else -> reports
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Pending Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xEE182046), Color(0xEE052E56))))
                .border(1.4.dp, if (pendingCount > 0) SharkRuby else SharkEmerald, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(SharkRuby.copy(alpha = 0.25f)).border(1.dp, SharkRuby, RoundedCornerShape(9.dp))
                ) {
                    Icon(Icons.Rounded.Flag, null, tint = SharkRuby, modifier = Modifier.size(19.dp))
                }
                Column {
                    Text("$pendingCount reportes pendientes", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 12.5.sp)
                    Text("Requieren revisión", color = TextSecondary, fontSize = 8.5.sp)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (pendingCount > 0) Color(0xFF5A0B18) else Color(0xFF0A3A20))
                    .border(1.dp, if (pendingCount > 0) SharkRuby else SharkEmerald, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    if (pendingCount > 0) "● $pendingCount PENDIENTES" else "✓ AL DÍA",
                    color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Filter Pills
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("PENDIENTES", "RESUELTOS", "TODOS").forEach { f ->
                val act = filter == f
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (act) SharkCyan else Color(0xFF07233B))
                        .border(1.dp, if (act) Color.White else Color(0x4438C8FF), RoundedCornerShape(8.dp))
                        .clickable { filter = f }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(f, color = if (act) Color(0xFF021426) else Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Scrollable Reports List
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (filtered.isEmpty()) {
                item {
                    Text("No hay reportes en esta vista.", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.padding(12.dp))
                }
            }
            items(filtered, key = { it.id }) { rep ->
                val isOpen = rep.status == "ABIERTO"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xD8041A32))
                        .border(1.4.dp, if (isOpen) SharkRuby.copy(alpha = 0.85f) else SharkEmerald.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                if (rep.category.contains("bug", true)) Icons.Rounded.BugReport else Icons.Rounded.Warning,
                                null, tint = if (isOpen) SharkAmber else SharkEmerald, modifier = Modifier.size(16.dp)
                            )
                            Text("Reporte #${rep.id}", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp)
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(if (isOpen) Color(0xFF5A1E08) else Color(0xFF0B3F22)).padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(if (isOpen) "PENDIENTE" else "RESUELTO", color = if (isOpen) SharkAmber else SharkEmerald, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Text(rep.category, color = SharkCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "${rep.reporterName} → ${rep.targetName}: \"${rep.description}\"",
                        color = Color.White, fontSize = 9.5.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        ReportBtn(Modifier.weight(1f), "VER PRUEBA", SharkCyan) {
                            onFeedback("Evidencia de #${rep.id}: ${rep.description}", false)
                        }
                        ReportBtn(Modifier.weight(1f), "SILENCIAR", Color(0xFFBA68C8)) {
                            onQuickSanction(rep.targetName, "MUTE", rep.description)
                        }
                        ReportBtn(Modifier.weight(1f), "BANEAR", SharkRuby) {
                            onQuickSanction(rep.targetName, "BAN", rep.description)
                        }
                        if (isOpen) {
                            ReportBtn(Modifier.weight(1f), "RESOLVER", SharkEmerald) {
                                onResolve(rep.id)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportBtn(modifier: Modifier, label: String, accent: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(accent.copy(alpha = 0.2f))
            .border(1.dp, accent, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
    ) {
        Text(label, color = Color.White, fontSize = 7.8.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  6. CÓDIGOS TAB (Matching Codigos_a93a03c7.jpeg — FULL SCROLL!)
//     Generador + Códigos Creados + Historial de Reclamos
// ═══════════════════════════════════════════════════════════════════════════
@Composable
internal fun CreatorCodesTab(
    promoCodes: List<PromoCodeEntity>,
    claimHistory: List<CodeClaimRecord>,
    isCloudConnected: Boolean,
    onCreateCode: (code: String, type: String, value: Int, sharkId: String, maxUses: Int, duration: String, desc: String, onlineMode: Boolean) -> Unit,
    onDeleteCode: (String) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var codeInput by remember { mutableStateOf("SHARK-${Random.nextInt(1000, 9999)}") }
    var goldInput by remember { mutableStateOf("50000") }
    var gemsInput by remember { mutableStateOf("1000") }
    var vipInput by remember { mutableStateOf("") }
    var usesInput by remember { mutableStateOf("100") }
    var descInput by remember { mutableStateOf("") }
    var activeType by remember { mutableStateOf("COINS") } // COINS, GEMS, VIP
    var generatedCode by remember { mutableStateOf(codeInput) }
    var copiedNotice by remember { mutableStateOf(false) }

    val fullScroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(fullScroll)
            .padding(end = 4.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. GENERADOR DE CÓDIGOS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(Color(0xE0072848), Color(0xEC031426))))
                .border(1.6.dp, SharkCyan, RoundedCornerShape(14.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.ConfirmationNumber, null, tint = SharkCyan, modifier = Modifier.size(16.dp))
                Text("GENERADOR DE CÓDIGOS", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1.3f)) {
                    Text("CREAR CÓDIGO", color = SharkCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        CreatorInputField(codeInput, { codeInput = it; generatedCode = it; copiedNotice = false }, "SHARKVOL-2354", Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                val next = "SHARK-${Random.nextInt(1000, 9999)}"
                                codeInput = next
                                generatedCode = next
                                copiedNotice = false
                            },
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF0A3A5E))
                        ) {
                            Icon(Icons.Rounded.Casino, "Random", tint = SharkCyan, modifier = Modifier.size(17.dp))
                        }
                    }
                }
                Column(Modifier.weight(0.9f)) {
                    Text("🪙 ORO", color = SharkGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    CreatorInputField(goldInput, { goldInput = it.filter { c -> c.isDigit() }; activeType = "COINS" }, "50000", numericOnly = true)
                }
                Column(Modifier.weight(0.75f)) {
                    Text("💎 GEMAS", color = SharkCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    CreatorInputField(gemsInput, { gemsInput = it.filter { c -> c.isDigit() }; activeType = "GEMS" }, "1000", numericOnly = true)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(0.95f)) {
                    Text("👑 VIP", color = SharkGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    CreatorInputField(vipInput, { vipInput = it; if (it.isNotBlank()) activeType = "VIP" }, "vipshark-opcional")
                }
                Column(Modifier.weight(0.65f)) {
                    Text("👥 USOS", color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    CreatorInputField(usesInput, { usesInput = it.filter { c -> c.isDigit() } }, "1 - 100", numericOnly = true)
                }
                Column(Modifier.weight(1.35f)) {
                    Text("DESCRIPCIÓN", color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    CreatorInputField(descInput, { descInput = it }, "Código especial de creador - opcional")
                }
            }

            // Reward type selector for real backend creation
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Tipo principal:", color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                listOf("COINS" to "ORO", "GEMS" to "GEMAS", "VIP" to "VIP").forEach { (id, lbl) ->
                    val act = activeType == id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (act) SharkCyan else Color(0xFF07233B))
                            .clickable { activeType = id }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(lbl, color = if (act) Color(0xFF021426) else Color.White, fontSize = 7.8.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                GlossyMenuButton(
                    text = "CREAR CÓDIGO",
                    icon = Icons.Rounded.CardGiftcard,
                    topColor = Color(0xFF00C2FF),
                    bottomColor = SharkCyanDark,
                    borderColor = Color(0xFF9DE6FF),
                    height = 42.dp, fontSize = 11.sp,
                    modifier = Modifier.weight(1f),
                    testTag = "creator_create_code",
                    onClick = {
                        val finalCode = codeInput.trim().ifBlank { "SHARK-${Random.nextInt(1000, 9999)}" }
                        generatedCode = finalCode
                        val rewardVal = when (activeType) {
                            "GEMS" -> gemsInput.toIntOrNull()?.coerceAtLeast(1) ?: 100
                            "COINS" -> goldInput.toIntOrNull()?.coerceAtLeast(100) ?: 50000
                            else -> 1
                        }
                        onCreateCode(
                            finalCode,
                            activeType,
                            rewardVal,
                            "",
                            usesInput.toIntOrNull()?.coerceAtLeast(1) ?: 100,
                            "30D",
                            descInput.ifBlank { if (vipInput.isNotBlank()) "VIP:$vipInput" else "Código de Creador" },
                            isCloudConnected
                        )
                        clipboard.setText(AnnotatedString(finalCode))
                        copiedNotice = true
                        onFeedback("Código '$finalCode' creado y copiado", false)
                    }
                )

                // CÓDIGO GENERADO + COPIAR
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1.05f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF06253E))
                        .border(1.2.dp, if (copiedNotice) SharkEmerald else SharkGold, RoundedCornerShape(10.dp))
                        .padding(start = 10.dp, end = 4.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(if (copiedNotice) "✓ COPIADO" else "CÓDIGO GENERADO", color = if (copiedNotice) SharkEmerald else SharkCyan, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                        Text(generatedCode.ifBlank { "—" }, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.5.sp, maxLines = 1)
                    }
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFB300), Color(0xFFFF8F00))))
                            .clickable {
                                if (generatedCode.isNotBlank()) {
                                    clipboard.setText(AnnotatedString(generatedCode))
                                    copiedNotice = true
                                    onFeedback("Copiado: $generatedCode", false)
                                }
                            }
                            .padding(horizontal = 9.dp)
                            .testTag("creator_copy_code"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.ContentCopy, null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Text("COPIAR", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // 2. CÓDIGOS CREADOS (Scrollable container!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xD8041A32))
                .border(1.2.dp, SharkCyan.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("CÓDIGOS CREADOS", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.5.sp)
                Text("${promoCodes.size}", color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 10.sp)
            }
            if (promoCodes.isEmpty()) {
                Text("No has creado códigos todavía.", color = TextSecondary, fontSize = 9.sp)
            } else {
                promoCodes.forEach { pc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF072340))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(pc.code, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp, modifier = Modifier.weight(1.0f), maxLines = 1)
                        Text(
                            when (pc.type) {
                                "GEMS" -> "💎 ${formatNumber(pc.value)} Gemas"
                                "COINS" -> "🪙 ${formatNumber(pc.value)} Oro"
                                else -> "👑 ${pc.type}"
                            },
                            color = if (pc.type == "GEMS") SharkCyan else SharkGold,
                            fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1.0f)
                        )
                        Text("${pc.usedCount}/${pc.maxUses}", color = TextSecondary, fontSize = 8.5.sp, modifier = Modifier.width(56.dp))
                        Text("Activo", color = SharkEmerald, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(46.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0D3D66))
                                    .border(1.dp, SharkCyan, RoundedCornerShape(6.dp))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(pc.code))
                                        onFeedback("Copiado: ${pc.code}", false)
                                    }
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Text("COPIAR", color = Color.White, fontSize = 7.8.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF4A101C))
                                    .clickable { onDeleteCode(pc.code) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, "Borrar", tint = SharkRuby, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }
        }

        // 3. HISTORIAL DE RECLAMOS (Scrollable container!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xD8041A32))
                .border(1.2.dp, SharkGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("HISTORIAL DE RECLAMOS", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.5.sp)
                Text("${claimHistory.size}", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 10.sp)
            }
            if (claimHistory.isEmpty()) {
                Text("Sin reclamos registrados todavía.", color = TextSecondary, fontSize = 9.sp)
            } else {
                claimHistory.forEach { clm ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF072340))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Column(Modifier.weight(1.6f)) {
                            Text(clm.playerName, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(
                                "Reclamó: 🪙${formatNumber(clm.coins)} Oro • 💎${formatNumber(clm.gems)} Gemas • ${clm.vipLabel}",
                                color = SharkCyan, fontSize = 8.2.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(formatRelativeTime(clm.timestamp), color = TextSecondary, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0B3F22))
                                .border(1.dp, SharkEmerald, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text("VERIFICADO", color = SharkEmerald, fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  ROLES TAB — DAR / QUITAR OWNER, CO-OWNER, ADMIN, HEAD GM, GM,
//              SENIOR STAFF, STAFF/MOD, HELPER, VIP+, VIP
// ═══════════════════════════════════════════════════════════════════════════
@Composable
internal fun CreatorRolesTab(
    players: List<CreatorMergedPlayer>,
    actorRole: String,
    actorUid: String? = null,
    actorUsername: String = "",
    coOwnerCurrencyAllowed: Boolean,
    initialSelectedKey: String = "",
    onToggleCoOwnerCurrency: (Boolean) -> Unit,
    onExecuteAction: (CreatorMergedPlayer, String, Int, String) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedKey by remember(initialSelectedKey, players) {
        mutableStateOf(
            initialSelectedKey.ifBlank { players.firstOrNull()?.key.orEmpty() }
        )
    }
    val selected = players.firstOrNull { it.key == selectedKey } ?: players.firstOrNull()
    val filtered = remember(players, query) {
        val q = query.trim()
        if (q.isBlank()) players else players.filter {
            it.acc.displayName.contains(q, true) ||
                it.acc.username.contains(q, true) ||
                it.acc.role.contains(q, true)
        }
    }
    val actorIsStrictOwner = isStrictOwnerRole(actorRole)

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Top Header + Co-Owner Gold/Gems Toggle + Color Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xE0260A10), Color(0xE0051F38))))
                .border(1.3.dp, Color(0xFFFFD54F).copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "GESTIÓN DE RANGOS: DAR / QUITAR GM, STAFF Y VIP",
                    color = Color(0xFFFFD54F),
                    fontFamily = SharkDisplayFont,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    RoleLegendChip("OWNER", Color(0xFFFFD54F), Color(0xFFE53935))
                    RoleLegendChip("ADMIN", Color(0xFFFF3B30), Color(0xFFB71C1C))
                    RoleLegendChip("GM", Color(0xFFFF9100), Color(0xFFEF6C00))
                    RoleLegendChip("STAFF", Color(0xFF448AFF), Color(0xFF1565C0))
                    RoleLegendChip("HELPER", Color(0xFF00E676), Color(0xFF1B5E20))
                    RoleLegendChip("VIP", Color(0xFFE040FB), Color(0xFF7B1FA2))
                }
            }
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xAA041524))
                    .border(1.dp, if (coOwnerCurrencyAllowed) SharkEmerald else Color(0x55FFD54F), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Column {
                    Text("CO-OWNER: Oro/Gemas", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        if (coOwnerCurrencyAllowed) "AUTORIZADO" else "BLOQUEADO",
                        color = if (coOwnerCurrencyAllowed) SharkEmerald else SharkRuby,
                        fontSize = 7.sp, fontWeight = FontWeight.Bold
                    )
                }
                Switch(
                    checked = coOwnerCurrencyAllowed,
                    enabled = actorIsStrictOwner,
                    onCheckedChange = {
                        onToggleCoOwnerCurrency(it)
                        onFeedback(
                            if (it) "CO-OWNER ahora puede dar oro y gemas" else "CO-OWNER ya no puede dar oro ni gemas",
                            false
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SharkEmerald,
                        checkedTrackColor = SharkEmerald.copy(alpha = 0.35f)
                    )
                )
            }
        }

        // Main 2-column content
        Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Left: Player Selector List
            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xD8041A32))
                    .border(1.2.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("JUGADORES (${filtered.size})", color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 10.sp)
                CreatorInputField(query, { query = it }, "Buscar por nombre o rol...")
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(filtered, key = { it.key }) { entry ->
                        val p = entry.acc
                        val active = entry.key == selected?.key
                        val dotCol = when {
                            p.isBanned -> SharkRuby
                            p.status == "ONLINE" -> SharkEmerald
                            else -> Color.Gray
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) Color(0xFF0C3F6A) else Color(0x88062038))
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) SharkCyan else Color(0x3338C8FF),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .clickable { selectedKey = entry.key }
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(dotCol))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    p.displayName.ifBlank { p.username },
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                AnimatedRoleTagBadge(role = p.role, customTag = p.customTag, compact = true)
                            }
                            Text("›", color = SharkCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Right: Selected Player + 10 Role Cards
            Column(
                modifier = Modifier
                    .weight(1.55f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xD8041A32))
                    .border(1.2.dp, Color(0xFFFFD54F).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (selected == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Selecciona un jugador para dar o quitar roles.", color = TextSecondary, fontSize = 11.sp)
                    }
                } else {
                    val p = selected.acc
                    val currentCode = normalizeRoleCode(p.role)
                    val targetIsOwner = (!actorUid.isNullOrBlank() && selected.cloudUid == actorUid) ||
                        (selected.cloudUid.isNullOrBlank() && actorUsername.isNotBlank() && p.username.equals(actorUsername, ignoreCase = true)) ||
                        (selected.cloudUid.isNullOrBlank() && p.username.equals("SharkDev", ignoreCase = true))

                    // Target Header + Quick Quitar Rol button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xEE082C4C), Color(0xEE180D2B))))
                            .border(1.2.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF0A3A5E)).border(1.5.dp, SharkCyan, CircleShape)
                        ) {
                            Image(painterResource(sharkDrawableRes(p.selectedSharkId)), p.displayName, Modifier.fillMaxSize().padding(3.dp), contentScale = ContentScale.Fit)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(p.displayName.ifBlank { p.username }, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 12.sp, maxLines = 1)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("Rol actual:", color = TextSecondary, fontSize = 8.5.sp)
                                AnimatedRoleTagBadge(role = p.role, customTag = p.customTag, compact = true)
                            }
                        }
                        if (currentCode != "JUGADOR") {
                            Box(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (targetIsOwner) Color(0xFF3E2723) else Color(0xFF8E1420))
                                    .border(1.2.dp, if (targetIsOwner) Color.Gray else SharkRuby, RoundedCornerShape(8.dp))
                                    .clickable(enabled = !targetIsOwner) {
                                        onExecuteAction(selected, "REMOVE_ROLE", 0, "JUGADOR")
                                        onFeedback("Rol quitado → ${p.displayName} ahora es JUGADOR", false)
                                    }
                                    .padding(horizontal = 10.dp)
                                    .testTag("creator_remove_role_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (targetIsOwner) "OWNER PROTEGIDO" else "QUITAR ROL",
                                    color = Color.White,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Scrollable 2-column grid of all 10 roles
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        GAME_ROLES.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pair.forEach { roleSpec ->
                                    val isCurrent = currentCode == roleSpec.code
                                    val blockedByHierarchy = !actorIsStrictOwner && roleSpec.code == "OWNER"
                                    val cannotDemoteOwner = targetIsOwner && roleSpec.code != "OWNER"
                                    RoleAssignCard(
                                        spec = roleSpec,
                                        isAssigned = isCurrent,
                                        enabled = !blockedByHierarchy && !cannotDemoteOwner,
                                        modifier = Modifier.weight(1f),
                                        onAssign = {
                                            if (isCurrent) {
                                                if (targetIsOwner) {
                                                    onFeedback("No puedes quitar el rol al OWNER", true)
                                                } else {
                                                    onExecuteAction(selected, "REMOVE_ROLE", 0, "JUGADOR")
                                                    onFeedback("Rol ${roleSpec.label} quitado a ${p.displayName}", false)
                                                }
                                            } else {
                                                onExecuteAction(selected, "SET_ROLE", 0, roleSpec.code)
                                                onFeedback("${roleSpec.label} asignado a ${p.displayName}", false)
                                            }
                                        }
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleLegendChip(label: String, primary: Color, secondary: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(secondary.copy(alpha = 0.35f))
            .border(0.8.dp, primary.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(primary))
        Text(label, color = primary, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun RoleAssignCard(
    spec: GameRoleSpec,
    isAssigned: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onAssign: () -> Unit
) {
    val bgBrush = Brush.verticalGradient(
        listOf(
            spec.secondaryColor.copy(alpha = if (isAssigned) 0.55f else 0.28f),
            Color(0xEE041426)
        )
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgBrush)
            .border(
                width = if (isAssigned) 2.dp else 1.2.dp,
                color = if (isAssigned) Color.White else spec.primaryColor.copy(alpha = if (enabled) 0.85f else 0.35f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(spec.primaryColor))
                Text(
                    spec.label,
                    color = spec.primaryColor,
                    fontFamily = SharkDisplayFont,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when {
                            !enabled -> Color(0xFF263238)
                            isAssigned -> Color(0xFF8E1420)
                            else -> spec.primaryColor
                        }
                    )
                    .clickable(enabled = enabled, onClick = onAssign)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
                    .testTag("role_btn_${spec.code.lowercase()}")
            ) {
                Text(
                    when {
                        !enabled -> "BLOQ."
                        isAssigned -> "QUITAR"
                        else -> "DAR"
                    },
                    color = if (isAssigned || !enabled) Color.White else Color(0xFF02111F),
                    fontSize = 7.8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Text(
            spec.shortSummary,
            color = Color(0xFFE1F5FE),
            fontSize = 7.3.sp,
            lineHeight = 9.5.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        if (spec.restrictionsNote.isNotBlank()) {
            Text(
                "⚠ ${spec.restrictionsNote}",
                color = Color(0xFFFFAB91),
                fontSize = 6.9.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

