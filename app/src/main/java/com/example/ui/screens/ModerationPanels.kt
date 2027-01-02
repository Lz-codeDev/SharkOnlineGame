package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.rounded.Image
import java.io.File
import java.io.FileOutputStream
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GmEventProposal
import com.example.data.ModHistoryRecord
import com.example.data.PANEL_ACCENT_SWATCHES
import com.example.data.PANEL_BG_SWATCHES
import com.example.data.PanelThemeConfig
import com.example.data.RequirementItem
import com.example.data.SanctionRecord
import com.example.data.evaluateGmRequirements
import com.example.data.evaluateStaffRequirements
import com.example.data.isGmOrHigher
import com.example.data.isOwnerRole
import com.example.data.isStaffOrHigher
import com.example.data.canUseGodMode
import com.example.data.roleDisplayLabel
import com.example.data.staffTierOf
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudUserProfile
import com.example.ui.components.AnimatedRoleTagBadge
import com.example.ui.components.BackPillButton
import com.example.ui.components.GlossyMenuButton
import com.example.ui.components.formatNumber
import com.example.ui.theme.SharkAmber
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ModPlayerRow(
    val key: String,
    val cloudUid: String?,
    val acc: AccountEntity,
    val hasCloud: Boolean
)

@Composable
private fun buildModPlayerList(
    currentAccount: AccountEntity,
    accounts: List<AccountEntity>,
    cloudUsers: List<CloudUserProfile>,
    cloudLeaderboard: List<CloudLeaderboardEntry>
): List<ModPlayerRow> {
    return remember(currentAccount, accounts, cloudUsers, cloudLeaderboard) {
        val list = mutableListOf<ModPlayerRow>()
        val seen = mutableSetOf<String>()
        val selfName = currentAccount.displayName.ifBlank { currentAccount.username }.lowercase()

        cloudUsers.forEach { cu ->
            val uid = cu.userId.ifBlank { cu.id }
            if (uid.isBlank()) return@forEach
            val disp = cu.displayName.ifBlank { "Jugador" }
            val isSelf = disp.lowercase() == selfName
            val online = isSelf || com.example.firebase.isCloudPresenceOnline(cu.status, cu.updatedAt)
            seen.add(disp.lowercase())
            list.add(
                ModPlayerRow(
                    key = "cloud:$uid",
                    cloudUid = uid,
                    hasCloud = true,
                    acc = AccountEntity(
                        id = if (isSelf) currentAccount.id else -(uid.hashCode().and(0x3FFFF) + 200),
                        username = uid.take(12),
                        displayName = disp,
                        passwordSalt = "",
                        passwordHash = "",
                        role = if (isSelf) currentAccount.role else cu.role.ifBlank { "JUGADOR" },
                        customTag = if (isSelf) currentAccount.customTag else cu.customTag,
                        coins = if (isSelf) currentAccount.coins else cu.coins.toInt(),
                        gems = if (isSelf) currentAccount.gems else cu.gems.toInt(),
                        level = if (isSelf) currentAccount.level else cu.level.toInt().coerceAtLeast(1),
                        wins = if (isSelf) currentAccount.wins else cu.wins.toInt(),
                        kills = if (isSelf) currentAccount.kills else cu.kills.toInt(),
                        selectedSharkId = if (isSelf) currentAccount.selectedSharkId else cu.selectedSharkId.ifBlank { "normal" },
                        unlockedSharksCsv = if (isSelf) currentAccount.unlockedSharksCsv else cu.unlockedSharksCsv,
                        unlockedSkinsCsv = if (isSelf) currentAccount.unlockedSkinsCsv else cu.unlockedSkinsCsv,
                        unlockedMutationsCsv = if (isSelf) currentAccount.unlockedMutationsCsv else "none",
                        isBanned = cu.isBanned,
                        banReason = cu.banReason,
                        isKicked = cu.isKicked,
                        status = if (online) "ONLINE" else "OFFLINE"
                    )
                )
            )
        }
        cloudLeaderboard.forEach { lb ->
            val uid = lb.userId.ifBlank { lb.id }
            if (uid.isBlank() || list.any { it.cloudUid == uid }) return@forEach
            val disp = lb.displayName.ifBlank { "Jugador" }
            if (disp.lowercase() in seen) return@forEach
            val online = com.example.firebase.isCloudPresenceOnline(lb.status, lb.updatedAt)
            seen.add(disp.lowercase())
            list.add(
                ModPlayerRow(
                    key = "cloud:$uid",
                    cloudUid = uid,
                    hasCloud = true,
                    acc = AccountEntity(
                        id = -(uid.hashCode().and(0x3FFFF) + 200),
                        username = uid.take(12),
                        displayName = disp,
                        passwordSalt = "",
                        passwordHash = "",
                        role = lb.role.ifBlank { "JUGADOR" },
                        customTag = lb.customTag,
                        level = lb.level.toInt().coerceAtLeast(1),
                        wins = lb.wins.toInt(),
                        kills = lb.kills.toInt(),
                        selectedSharkId = lb.selectedSharkId.ifBlank { "normal" },
                        isBanned = lb.isBanned,
                        banReason = lb.banReason,
                        status = if (online) "ONLINE" else "OFFLINE"
                    )
                )
            )
        }
        accounts.forEach { a ->
            val n = a.displayName.ifBlank { a.username }.lowercase()
            if (n in seen) return@forEach
            seen.add(n)
            list.add(
                ModPlayerRow(
                    key = "local:${a.id}",
                    cloudUid = null,
                    hasCloud = false,
                    acc = a.copy(status = if (a.id == currentAccount.id) "ONLINE" else a.status)
                )
            )
        }
        list
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  SHARED PANEL CUSTOMIZER (used by GM, STAFF, and OWNER panels)
// ═══════════════════════════════════════════════════════════════════════════

private fun copyPanelBgToInternalStorage(context: Context, uri: Uri, roleTag: String): String? {
    return runCatching {
        val dir = File(context.filesDir, "panel_bgs").apply { mkdirs() }
        val safeRole = roleTag.lowercase().replace(Regex("[^a-z0-9_]"), "_")
        val dest = File(dir, "bg_${safeRole}_${System.currentTimeMillis()}.jpg")
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null
        val maxDim = 1280
        val scaled = if (decoded.width > maxDim || decoded.height > maxDim) {
            val ratio = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height)
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * ratio).toInt().coerceAtLeast(1),
                (decoded.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else decoded
        FileOutputStream(dest).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
        }
        if (scaled !== decoded) decoded.recycle()
        dest.absolutePath
    }.getOrNull()
}

@Composable
fun PanelBackgroundImage(
    bgImagePath: String,
    defaultResId: Int,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val customBitmap = remember(bgImagePath) {
        if (bgImagePath.isBlank()) null
        else runCatching {
            val file = File(bgImagePath)
            if (file.exists() && file.length() > 0L) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            else null
        }.getOrNull()
    }
    if (customBitmap != null) {
        Image(
            bitmap = customBitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = defaultResId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun PanelCustomizerCard(
    current: PanelThemeConfig,
    roleLabel: String,
    onApply: (PanelThemeConfig) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var title by remember(current) { mutableStateOf(current.titleText) }
    var bgHex by remember(current) { mutableLongStateOf(current.bgHex) }
    var accentHex by remember(current) { mutableLongStateOf(current.accentHex) }
    var buttonHex by remember(current) { mutableLongStateOf(current.buttonHex) }
    var animated by remember(current) { mutableStateOf(current.animatedBg) }
    var alpha by remember(current) { mutableFloatStateOf(current.opacity) }
    var bgImagePath by remember(current) { mutableStateOf(current.bgImagePath) }
    var bgPickError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = copyPanelBgToInternalStorage(context, uri, roleLabel)
            if (saved != null) {
                bgImagePath = saved
                bgPickError = null
                onApply(PanelThemeConfig(title, bgHex, accentHex, buttonHex, animated, alpha, saved))
            } else {
                bgPickError = "No se pudo cargar la imagen seleccionada."
            }
        }
    }

    val preview = PanelThemeConfig(title, bgHex, accentHex, buttonHex, animated, alpha, bgImagePath)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "PERSONALIZAR $roleLabel",
            color = preview.accentColor,
            fontFamily = SharkDisplayFont,
            fontSize = 14.sp
        )

        // Live preview header (shows custom phone background image if set!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, preview.accentColor, RoundedCornerShape(12.dp))
        ) {
            if (preview.bgImagePath.isNotBlank()) {
                PanelBackgroundImage(
                    bgImagePath = preview.bgImagePath,
                    defaultResId = R.drawable.bg_creator_shark,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(preview.bgColor.copy(alpha = if (preview.bgImagePath.isNotBlank()) (preview.opacity * 0.65f) else preview.opacity))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        preview.titleText.ifBlank { roleLabel },
                        color = preview.accentColor,
                        fontFamily = SharkDisplayFont,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(preview.buttonColor)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("BOTÓN", color = Color(0xFF04111E), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Custom Background Image Picker from phone gallery
        Text("Imagen de fondo (desde tu celular)", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlossyMenuButton(
                text = if (bgImagePath.isBlank()) "ELEGIR IMAGEN" else "CAMBIAR IMAGEN",
                icon = Icons.Rounded.Image,
                topColor = preview.accentColor.copy(alpha = 0.85f),
                bottomColor = preview.accentColor.copy(alpha = 0.45f),
                borderColor = Color.White.copy(alpha = 0.7f),
                height = 48.dp,
                fontSize = 10.5.sp,
                modifier = Modifier.weight(1f),
                testTag = "panel_theme_pick_bg_image",
                onClick = {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            if (bgImagePath.isNotBlank()) {
                GlossyMenuButton(
                    text = "QUITAR",
                    icon = Icons.Rounded.Close,
                    topColor = SharkRuby,
                    bottomColor = Color(0xFF5D0F18),
                    height = 48.dp,
                    fontSize = 10.sp,
                    testTag = "panel_theme_clear_bg_image",
                    onClick = {
                        bgImagePath = ""
                        onApply(PanelThemeConfig(title, bgHex, accentHex, buttonHex, animated, alpha, ""))
                    }
                )
            }
        }
        if (!bgPickError.isNullOrBlank()) {
            Text(bgPickError.orEmpty(), color = Color(0xFFFF8A80), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        }

        Text("Título del panel", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        ModInputBox(value = title, onValueChange = { title = it.take(26) }, placeholder = roleLabel)

        Text("Color de fondo", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PANEL_BG_SWATCHES.forEach { (name, hex) ->
                val sel = bgHex == hex
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(hex))
                        .border(if (sel) 2.2.dp else 1.dp, if (sel) SharkGold else Color(0x55FFFFFF), RoundedCornerShape(9.dp))
                        .clickable { bgHex = hex }
                        .padding(horizontal = 9.dp)
                ) {
                    Text(name, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Color de borde / acento", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PANEL_ACCENT_SWATCHES.forEach { (name, hex) ->
                val sel = accentHex == hex
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(hex).copy(alpha = 0.25f))
                        .border(if (sel) 2.2.dp else 1.dp, Color(hex), RoundedCornerShape(9.dp))
                        .clickable { accentHex = hex }
                        .padding(horizontal = 9.dp)
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color(hex)))
                    Text(name, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Color de botones", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PANEL_ACCENT_SWATCHES.forEach { (name, hex) ->
                val sel = buttonHex == hex
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(hex).copy(alpha = if (sel) 0.55f else 0.2f))
                        .border(if (sel) 2.2.dp else 1.dp, if (sel) Color.White else Color(hex), RoundedCornerShape(9.dp))
                        .clickable { buttonHex = hex }
                        .padding(horizontal = 9.dp)
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color(hex)))
                    Text(name, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Fondo animado", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = animated,
                onCheckedChange = { animated = it },
                colors = SwitchDefaults.colors(checkedThumbColor = preview.accentColor, checkedTrackColor = preview.accentColor.copy(alpha = 0.4f))
            )
        }

        Column {
            Text("Opacidad del panel: ${(alpha * 100).toInt()}%", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Slider(
                value = alpha,
                onValueChange = { alpha = it },
                valueRange = 0.5f..1f,
                colors = SliderDefaults.colors(thumbColor = preview.accentColor, activeTrackColor = preview.accentColor)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            GlossyMenuButton(
                text = "RESTABLECER",
                icon = Icons.Rounded.Refresh,
                topColor = Color(0xFF455A64),
                bottomColor = Color(0xFF263238),
                height = 48.dp,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f),
                testTag = "panel_theme_reset",
                onClick = onReset
            )
            GlossyMenuButton(
                text = "APLICAR",
                icon = Icons.Rounded.CheckCircle,
                topColor = preview.buttonColor,
                bottomColor = preview.buttonColor.copy(alpha = 0.55f),
                borderColor = Color.White,
                height = 48.dp,
                fontSize = 11.sp,
                modifier = Modifier.weight(1.2f),
                testTag = "panel_theme_apply",
                onClick = { onApply(preview) }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  GM PANEL (Low Rank — Cyan/Blue Theme matching mockup)
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun GmPanelScreen(
    currentAccount: AccountEntity,
    themeConfig: PanelThemeConfig,
    accounts: List<AccountEntity>,
    cloudUsers: List<CloudUserProfile>,
    cloudLeaderboard: List<CloudLeaderboardEntry>,
    gmEvents: List<GmEventProposal>,
    statusMessage: String?,
    statusIsError: Boolean,
    onExecuteAction: (targetId: Int, cloudUid: String?, action: String, amount: Int, reason: String, durationLabel: String) -> Unit,
    onProposeEvent: (title: String, rewardCoins: Int, maxWinners: Int) -> Unit,
    onUpdateTheme: (PanelThemeConfig) -> Unit,
    onResetTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val allowed = isGmOrHigher(currentAccount.role)
    val players = buildModPlayerList(currentAccount, accounts, cloudUsers, cloudLeaderboard)
    var selectedKey by remember(players) {
        mutableStateOf(players.firstOrNull { staffTierOf(it.acc.role).level == 0 }?.key ?: players.firstOrNull()?.key.orEmpty())
    }
    val selected = players.find { it.key == selectedKey } ?: players.firstOrNull()

    var tab by remember { mutableStateOf("ACCIONES") } // ACCIONES, EVENTOS, REQUISITOS, TEMA
    var search by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var muteDur by remember { mutableStateOf("10min") }
    var suspendDur by remember { mutableStateOf("1h") }
    var rewardAmt by remember { mutableStateOf("250") }
    var eventTitle by remember { mutableStateOf("Carrera") }
    var eventReward by remember { mutableStateOf("300") }
    var eventWinners by remember { mutableStateOf("3") }
    var inspectTarget by remember { mutableStateOf<AccountEntity?>(null) }

    val pulse by rememberInfiniteTransition(label = "gm_anim").animateFloat(
        initialValue = 0.65f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse), label = "gm_pulse"
    )

    val borderCol = if (themeConfig.animatedBg) themeConfig.accentColor.copy(alpha = pulse) else themeConfig.accentColor

    Box(modifier = Modifier.fillMaxSize()) {
        PanelBackgroundImage(
            bgImagePath = themeConfig.bgImagePath,
            defaultResId = R.drawable.bg_creator_shark,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            themeConfig.bgColor.copy(alpha = themeConfig.opacity),
                            Color(0xF0021020)
                        )
                    )
                )
        )

        if (!allowed) {
            AccessDeniedGate("PANEL GM", "Exclusivo para GM, Staff y Owner.", themeConfig.accentColor, onBack)
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    BackPillButton(text = "MENÚ", onClick = onBack)
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = themeConfig.accentColor, modifier = Modifier.size(22.dp))
                    Text(
                        themeConfig.titleText.ifBlank { "GM PANEL" },
                        color = themeConfig.accentColor,
                        fontFamily = SharkDisplayFont,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "• Rango bajo / Vigilante",
                        color = Color(0xFFB3E5FC),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!statusMessage.isNullOrBlank()) {
                    StatusBadge(statusMessage, statusIsError)
                }
                Spacer(Modifier.width(6.dp))
                AnimatedRoleTagBadge(role = currentAccount.role, customTag = currentAccount.customTag, compact = true)
            }

            // Tab Strip
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    "ACCIONES" to "ACCIONES GM",
                    "EVENTOS" to "MINI-EVENTOS",
                    "REQUISITOS" to "REQUISITOS GM",
                    "TEMA" to "PERSONALIZAR"
                ).forEach { (id, lbl) ->
                    val act = tab == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (act) themeConfig.buttonColor else themeConfig.bgColor.copy(alpha = 0.72f))
                            .border(1.4.dp, if (act) Color.White else borderCol.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                            .clickable { tab = id }
                            .testTag("gm_tab_$id"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, color = if (act) Color(0xFF021426) else Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }

            // Main content
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Player List Column
                Column(
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(themeConfig.bgColor.copy(alpha = themeConfig.opacity))
                        .border(1.6.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("JUGADORES (${players.size})", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                    ModInputBox(value = search, onValueChange = { search = it }, placeholder = "Buscar jugador...")
                    val filtered = players.filter {
                        search.isBlank() || it.acc.displayName.contains(search, true) || it.acc.role.contains(search, true)
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(filtered, key = { it.key }) { row ->
                            val isSel = row.key == selected?.key
                            ModPlayerListItem(row, isSel, themeConfig.accentColor) { selectedKey = row.key }
                        }
                    }
                }

                // Right Workspace Column
                Column(
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(themeConfig.bgColor.copy(alpha = themeConfig.opacity))
                        .border(1.6.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (tab) {
                        "ACCIONES" -> {
                            val t = selected?.acc
                            if (t == null) {
                                Text("Selecciona un jugador de la lista.", color = TextSecondary, fontSize = 12.sp)
                            } else {
                                val targetTier = staffTierOf(t.role)
                                val actorTier = staffTierOf(currentAccount.role)
                                val cannotSanctionTarget = targetTier.level >= actorTier.level && actorTier != com.example.data.StaffTier.OWNER
                                Column(
                                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${t.displayName.ifBlank { t.username }}  •  Nv.${t.level}", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 14.sp)
                                        AnimatedRoleTagBadge(role = t.role, customTag = t.customTag, compact = true)
                                    }
                                    if (cannotSanctionTarget) {
                                        Text(
                                            "⚠ No puedes sancionar a un rango igual o superior.",
                                            color = SharkRuby, fontSize = 10.sp, fontWeight = FontWeight.Bold
                                        )
                                    }

                                    ModInputBox(value = reason, onValueChange = { reason = it }, placeholder = "Motivo obligatorio para Kick / Sanción / Warn...")

                                    // Durations
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        DurationPicker("Mute:", listOf("10min", "30min", "1h"), muteDur, themeConfig.accentColor, { muteDur = it }, Modifier.weight(1f))
                                        DurationPicker("Susp:", listOf("1h", "6h", "12h", "24h"), suspendDur, SharkAmber, { suspendDur = it }, Modifier.weight(1.2f))
                                    }

                                    // Action Grid
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Sacar Spawn", Icons.Rounded.Place, themeConfig.buttonColor, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "SPAWN", 0, reason, "INSTANT")
                                        }
                                        ModActionBtn("Warn", Icons.Rounded.Warning, SharkAmber, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "WARN", 0, reason, "AVISO")
                                        }
                                        ModActionBtn("Mutear $muteDur", Icons.Rounded.VolumeOff, Color(0xFFBA68C8), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "MUTE", 0, reason, muteDur)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Kick (1/10m)", Icons.Rounded.Gavel, Color(0xFFFF7043), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "KICK", 0, reason, "EXPULSIÓN")
                                        }
                                        ModActionBtn("Sancionar $suspendDur", Icons.Rounded.Block, SharkRuby, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "SUSPEND", 0, reason, suspendDur)
                                        }
                                        ModActionBtn("Congelar 2m", Icons.Rounded.AcUnit, SharkCyan, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "FREEZE", 0, reason, "2min")
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Espectar", Icons.Rounded.Visibility, themeConfig.accentColor, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "SPECTATE", 0, reason, "LIVE")
                                        }
                                        ModActionBtn("TP Jugador", Icons.Rounded.Place, themeConfig.buttonColor, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "TP", 0, reason, "LIVE")
                                        }
                                        ModActionBtn("Revivir Bug", Icons.Rounded.Refresh, SharkEmerald, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "REVIVE", 0, reason, "BUG")
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Ver Inventario", Icons.Rounded.Inventory2, SharkGold, Modifier.weight(1f)) {
                                            inspectTarget = t
                                        }
                                        ModActionBtn("Banear", Icons.Rounded.Block, SharkRuby, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "BAN", 0, reason.ifBlank { "Sanción GM" }, "PERMANENTE")
                                        }
                                        if (canUseGodMode(currentAccount.role)) {
                                            ModActionBtn("Modo Dios", Icons.Rounded.Security, Color(0xFFFFAB40), Modifier.weight(1f)) {
                                                onExecuteAction(currentAccount.id, null, "GOD_MODE", 0, "HEAD GM Modo Dios", "LIVE")
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Dar XP", Icons.Rounded.CheckCircle, Color(0xFFCE93D8), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "GIVE_XP", 1500, "Premio XP GM", "XP")
                                        }
                                        ModActionBtn("Dar Tiburón", Icons.Rounded.Celebration, Color(0xFF64FFDA), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "GIVE_SHARK", 1, "leviathan_crystal", "SHARK")
                                        }
                                        ModActionBtn("Dar Skin/Estela", Icons.Rounded.Palette, Color(0xFF80D8FF), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "GIVE_SKIN", 1, "obsidian", "SKIN")
                                            onExecuteAction(t.id, selected?.cloudUid, "GIVE_TRAIL", 1, "galaxy_trail", "TRAIL")
                                        }
                                    }
                                    Text(
                                        "⛔ PROHIBIDO para GM / HEAD GM dar oro o gemas.",
                                        color = Color(0xFFFFAB91), fontSize = 8.5.sp, fontWeight = FontWeight.Bold
                                    )

                                    // Event Reward (max 500 coins, approved event required)
                                    val hasApproved = gmEvents.any { it.status == "APROBADO" || it.status == "ACTIVO" }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        ModInputBox(
                                            value = rewardAmt,
                                            onValueChange = { rewardAmt = it.filter(Char::isDigit).take(3) },
                                            placeholder = "Coins ≤500",
                                            numericOnly = true,
                                            modifier = Modifier.width(105.dp)
                                        )
                                        ModActionBtn(
                                            if (hasApproved) "Dar Premio Evento (≤500)" else "Requiere Evento Aprobado",
                                            Icons.Rounded.Celebration,
                                            if (hasApproved) SharkGold else Color.Gray,
                                            Modifier.weight(1f)
                                        ) {
                                            onExecuteAction(t.id, selected?.cloudUid, "EVENT_REWARD", rewardAmt.toIntOrNull() ?: 0, "Premio evento aprobado", "EVENTO")
                                        }
                                    }
                                }
                            }
                        }
                        "EVENTOS" -> {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("INICIAR MINI-EVENTO (APROBACIÓN STAFF/OWNER)", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("Carrera", "Escondite", "Caza").forEach { evName ->
                                        val act = eventTitle == evName
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (act) themeConfig.buttonColor else Color(0xFF062138))
                                                .clickable { eventTitle = evName },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(evName, color = if (act) Color(0xFF021426) else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ModInputBox(eventReward, { eventReward = it.filter(Char::isDigit).take(3) }, "Coins ≤500", numericOnly = true, modifier = Modifier.weight(1f))
                                    ModInputBox(eventWinners, { eventWinners = it.filter(Char::isDigit).take(1) }, "Ganad. ≤5", numericOnly = true, modifier = Modifier.weight(0.8f))
                                    GlossyMenuButton(
                                        text = "PROPONER",
                                        topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                                        height = 38.dp, fontSize = 10.sp, modifier = Modifier.weight(1f),
                                        onClick = { onProposeEvent(eventTitle, eventReward.toIntOrNull() ?: 250, eventWinners.toIntOrNull() ?: 3) }
                                    )
                                }
                                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    items(gmEvents, key = { it.id }) { ev ->
                                        val col = when (ev.status) {
                                            "APROBADO", "ACTIVO" -> SharkEmerald
                                            "RECHAZADO" -> SharkRuby
                                            else -> SharkAmber
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(Color(0xAA041C32))
                                                .border(1.dp, col, RoundedCornerShape(9.dp))
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(Modifier.weight(1f)) {
                                                Text("${ev.title} • ${ev.rewardCoins} coins • máx ${ev.maxWinners} gan.", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                                Text("Creado por ${ev.createdBy}", color = TextSecondary, fontSize = 8.5.sp)
                                            }
                                            Text(ev.status, color = col, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                        "REQUISITOS" -> {
                            RequirementsList(
                                title = "REQUISITOS PARA SER GM",
                                note = "Si falta algún requisito, se muestra aquí. Si abusa 2 veces, se quita el rango GM automáticamente.",
                                items = evaluateGmRequirements(currentAccount),
                                accent = themeConfig.accentColor
                            )
                        }
                        "TEMA" -> {
                            PanelCustomizerCard(
                                current = themeConfig,
                                roleLabel = "PANEL GM",
                                onApply = onUpdateTheme,
                                onReset = onResetTheme
                            )
                        }
                    }
                }
            }

            // Red Restrictions Footer (exact from GM spec)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xE03A080D))
                    .border(1.2.dp, SharkRuby, RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = SharkRuby, modifier = Modifier.size(14.dp))
                Text(
                    "GM NO PUEDE: Ban permanente • Sancionar +24h • Dar/quitar dinero • Subir/bajar nivel • Skins/mutaciones • Desbanear • Dar rangos • Sancionar GM/Staff/Owner • Ver Panel Creador • Ver historial de otros.",
                    color = Color(0xFFFFCDD2),
                    fontSize = 8.2.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        inspectTarget?.let { target ->
            InventoryReadOnlyModal(target) { inspectTarget = null }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  STAFF PANEL (High Rank — Purple/Gold Theme matching mockup)
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun StaffPanelScreen(
    currentAccount: AccountEntity,
    themeConfig: PanelThemeConfig,
    accounts: List<AccountEntity>,
    cloudUsers: List<CloudUserProfile>,
    cloudLeaderboard: List<CloudLeaderboardEntry>,
    gmEvents: List<GmEventProposal>,
    modHistory: List<ModHistoryRecord>,
    statusMessage: String?,
    statusIsError: Boolean,
    onExecuteAction: (targetId: Int, cloudUid: String?, action: String, amount: Int, reason: String, durationLabel: String) -> Unit,
    onApproveOrRejectEvent: (eventId: String, approve: Boolean) -> Unit,
    onUpdateTheme: (PanelThemeConfig) -> Unit,
    onResetTheme: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val allowed = isStaffOrHigher(currentAccount.role)
    val players = buildModPlayerList(currentAccount, accounts, cloudUsers, cloudLeaderboard)
    var selectedKey by remember(players) {
        mutableStateOf(players.firstOrNull { staffTierOf(it.acc.role).level <= 1 }?.key ?: players.firstOrNull()?.key.orEmpty())
    }
    val selected = players.find { it.key == selectedKey } ?: players.firstOrNull()

    var tab by remember { mutableStateOf("ACCIONES") } // ACCIONES, EVENTOS, HISTORIAL, REQUISITOS, TEMA
    var search by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var muteDur by remember { mutableStateOf("1h") }
    var suspendDur by remember { mutableStateOf("24h") }
    var inspectTarget by remember { mutableStateOf<AccountEntity?>(null) }

    val pulse by rememberInfiniteTransition(label = "staff_anim").animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse), label = "st_pulse"
    )
    val borderCol = if (themeConfig.animatedBg) themeConfig.accentColor.copy(alpha = pulse) else themeConfig.accentColor

    Box(modifier = Modifier.fillMaxSize()) {
        PanelBackgroundImage(
            bgImagePath = themeConfig.bgImagePath,
            defaultResId = R.drawable.bg_creator_shark,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            themeConfig.bgColor.copy(alpha = themeConfig.opacity),
                            Color(0xF210041F)
                        )
                    )
                )
        )

        if (!allowed) {
            AccessDeniedGate("PANEL STAFF", "Exclusivo para Helper, Staff, Admin, GM y Owner.", themeConfig.accentColor, onBack)
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    BackPillButton(text = "MENÚ", onClick = onBack)
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = themeConfig.accentColor, modifier = Modifier.size(22.dp))
                    Text(
                        themeConfig.titleText.ifBlank { "STAFF PANEL" },
                        color = themeConfig.accentColor,
                        fontFamily = SharkDisplayFont,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "• Rango alto / Moderación total",
                        color = Color(0xFFE1BEE7),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!statusMessage.isNullOrBlank()) {
                    StatusBadge(statusMessage, statusIsError)
                }
                Spacer(Modifier.width(6.dp))
                AnimatedRoleTagBadge(role = currentAccount.role, customTag = currentAccount.customTag, compact = true)
            }

            // Tab Strip
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    "ACCIONES" to "MODERACIÓN",
                    "EVENTOS" to "APROBAR GM",
                    "HISTORIAL" to "HISTORIAL",
                    "REQUISITOS" to "REQUISITOS",
                    "TEMA" to "PERSONALIZAR"
                ).forEach { (id, lbl) ->
                    val act = tab == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (act) themeConfig.buttonColor else themeConfig.bgColor.copy(alpha = 0.72f))
                            .border(1.4.dp, if (act) themeConfig.accentColor else borderCol.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                            .clickable { tab = id }
                            .testTag("staff_tab_$id"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Player List Column
                Column(
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(themeConfig.bgColor.copy(alpha = themeConfig.opacity))
                        .border(1.6.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("JUGADORES / GM (${players.size})", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 11.sp)
                    ModInputBox(value = search, onValueChange = { search = it }, placeholder = "Buscar...")
                    val filtered = players.filter {
                        search.isBlank() || it.acc.displayName.contains(search, true) || it.acc.role.contains(search, true)
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(filtered, key = { it.key }) { row ->
                            ModPlayerListItem(row, row.key == selected?.key, themeConfig.accentColor) { selectedKey = row.key }
                        }
                    }
                }

                // Right Workspace Column
                Column(
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(themeConfig.bgColor.copy(alpha = themeConfig.opacity))
                        .border(1.6.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (tab) {
                        "ACCIONES" -> {
                            val t = selected?.acc
                            if (t == null) {
                                Text("Selecciona un jugador o GM.", color = TextSecondary, fontSize = 12.sp)
                            } else {
                                val targetTier = staffTierOf(t.role)
                                val decodedBan = SanctionRecord.decode(t.banReason, "BAN")
                                val bannedByOwner = decodedBan?.actorRole?.equals("OWNER", ignoreCase = true) == true
                                val cannotSanction = targetTier.level >= com.example.data.StaffTier.STAFF.level && !isOwnerRole(currentAccount.role)
                                Column(
                                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${t.displayName.ifBlank { t.username }}  •  Nv.${t.level}", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 14.sp)
                                        AnimatedRoleTagBadge(role = t.role, customTag = t.customTag, compact = true)
                                    }
                                    if (cannotSanction) {
                                        Text("⚠ Staff no puede sancionar a Staff ni a Owner.", color = SharkRuby, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    ModInputBox(value = reason, onValueChange = { reason = it }, placeholder = "Motivo (mínimo 10 caracteres para BAN permanente)...")

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        DurationPicker("Mute:", listOf("10min", "1h", "6h", "24h"), muteDur, Color(0xFFCE93D8), { muteDur = it }, Modifier.weight(1f))
                                        DurationPicker("Susp:", listOf("1h", "24h", "3d", "7d"), suspendDur, SharkGold, { suspendDur = it }, Modifier.weight(1.2f))
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Warn", Icons.Rounded.Warning, SharkAmber, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "WARN", 0, reason, "AVISO")
                                        }
                                        ModActionBtn("Mutear $muteDur", Icons.Rounded.VolumeOff, Color(0xFFBA68C8), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "MUTE", 0, reason, muteDur)
                                        }
                                        ModActionBtn("Kick", Icons.Rounded.Gavel, Color(0xFFFF7043), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "KICK", 0, reason, "EXPULSIÓN")
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Sancionar $suspendDur", Icons.Rounded.Block, Color(0xFFFF5252), Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "SUSPEND", 0, reason, suspendDur)
                                        }
                                        ModActionBtn("Ban Permanente", Icons.Rounded.DeleteForever, SharkRuby, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "BAN", 0, reason, "PERMANENTE")
                                        }
                                        ModActionBtn(
                                            if (bannedByOwner && !isOwnerRole(currentAccount.role)) "Ban de Owner" else "Desbanear",
                                            Icons.Rounded.CheckCircle,
                                            if (bannedByOwner && !isOwnerRole(currentAccount.role)) Color.Gray else SharkEmerald,
                                            Modifier.weight(1f)
                                        ) {
                                            onExecuteAction(t.id, selected?.cloudUid, "UNBAN", 0, reason, "LIBERADO")
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Quitar Warn", Icons.Rounded.CheckCircle, SharkEmerald, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "CLEAR_WARN", 0, reason.ifBlank { "Warn removido por Staff" }, "OK")
                                        }
                                        ModActionBtn("Ver Inventario", Icons.Rounded.Inventory2, SharkGold, Modifier.weight(1f)) {
                                            inspectTarget = t
                                        }
                                        ModActionBtn("Congelar 2m", Icons.Rounded.AcUnit, SharkCyan, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "FREEZE", 0, reason, "2min")
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        ModActionBtn("Espectar", Icons.Rounded.Visibility, themeConfig.accentColor, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "SPECTATE", 0, reason, "LIVE")
                                        }
                                        ModActionBtn("TP", Icons.Rounded.Place, themeConfig.buttonColor, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "TP", 0, reason, "LIVE")
                                        }
                                        ModActionBtn("Revivir Bug", Icons.Rounded.Refresh, SharkEmerald, Modifier.weight(1f)) {
                                            onExecuteAction(t.id, selected?.cloudUid, "REVIVE", 0, reason, "BUG")
                                        }
                                    }
                                }
                            }
                        }
                        "EVENTOS" -> {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("APROBAR EVENTOS PROPUESTOS POR GM", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 12.sp)
                                if (gmEvents.isEmpty()) {
                                    Text("No hay eventos propuestos aún.", color = TextSecondary, fontSize = 11.sp)
                                } else {
                                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        items(gmEvents, key = { it.id }) { ev ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color(0xAA240F3D))
                                                    .border(1.dp, themeConfig.accentColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                                    .padding(8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(Modifier.weight(1f)) {
                                                    Text("${ev.title} • ${ev.rewardCoins} coins • máx ${ev.maxWinners} gan.", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Text("GM: ${ev.createdBy} • Estado: ${ev.status}", color = TextSecondary, fontSize = 9.sp)
                                                }
                                                if (ev.status == "PENDIENTE") {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .height(34.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(SharkEmerald)
                                                                .clickable { onApproveOrRejectEvent(ev.id, true) }
                                                                .padding(horizontal = 9.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text("APROBAR", color = Color(0xFF021A0E), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .height(34.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(SharkRuby)
                                                                .clickable { onApproveOrRejectEvent(ev.id, false) }
                                                                .padding(horizontal = 9.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text("NEGAR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "HISTORIAL" -> {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Rounded.History, contentDescription = null, tint = themeConfig.accentColor, modifier = Modifier.size(16.dp))
                                    Text("HISTORIAL GM / STAFF (SOLO LECTURA)", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 12.sp)
                                }
                                if (modHistory.isEmpty()) {
                                    Text("Sin acciones registradas aún.", color = TextSecondary, fontSize = 11.sp)
                                } else {
                                    val fmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
                                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        items(modHistory, key = { it.id }) { m ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xAA1D0C33))
                                                    .border(1.dp, themeConfig.buttonColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                                    .padding(7.dp)
                                            ) {
                                                Text(
                                                    "[${m.actorRole}] ${m.actorName} → ${m.action} → ${m.targetName} (${m.duration})",
                                                    color = themeConfig.accentColor, fontSize = 9.5.sp, fontWeight = FontWeight.Bold
                                                )
                                                Text("${m.reason} • ${fmt.format(Date(m.timestamp))}", color = Color.White, fontSize = 9.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "REQUISITOS" -> {
                            RequirementsList(
                                title = "REQUISITOS PARA SER STAFF",
                                note = "Si abusa 1 vez grave, se retira el rango Staff al instante.",
                                items = evaluateStaffRequirements(currentAccount),
                                accent = themeConfig.accentColor
                            )
                        }
                        "TEMA" -> {
                            PanelCustomizerCard(
                                current = themeConfig,
                                roleLabel = "PANEL STAFF",
                                onApply = onUpdateTheme,
                                onReset = onResetTheme
                            )
                        }
                    }
                }
            }

            // Red Restrictions Footer (exact from STAFF spec)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xE03A080D))
                    .border(1.2.dp, SharkRuby, RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = SharkRuby, modifier = Modifier.size(14.dp))
                Text(
                    "STAFF NO PUEDE: Dar/quitar dinero • Subir/bajar nivel • Dar items/skins/mutaciones • Dar rangos • Sancionar Staff/Owner • Desbanear ban de Owner • Ver Panel Creador • Borrar historial.",
                    color = Color(0xFFFFCDD2),
                    fontSize = 8.2.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        inspectTarget?.let { target ->
            InventoryReadOnlyModal(target) { inspectTarget = null }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  REUSABLE SMALL COMPONENTS
// ═══════════════════════════════════════════════════════════════════════════

@Composable
private fun AccessDeniedGate(title: String, msg: String, accent: Color, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(380.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xEE180820))
                .border(2.dp, SharkRuby, RoundedCornerShape(20.dp))
                .padding(22.dp)
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = SharkRuby, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, color = accent, fontFamily = SharkDisplayFont, fontSize = 18.sp)
            Text(msg, color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            BackPillButton(text = "VOLVER", onClick = onBack)
        }
    }
}

@Composable
private fun StatusBadge(text: String, isError: Boolean) {
    Text(
        text = text,
        color = if (isError) SharkRuby else SharkEmerald,
        fontFamily = SharkHeadingFont,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isError) Color(0xCC3B0A10) else Color(0xCC06281A))
            .border(1.dp, if (isError) SharkRuby else SharkEmerald, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun ModPlayerListItem(row: ModPlayerRow, selected: Boolean, accent: Color, onClick: () -> Unit) {
    val p = row.acc
    val dot = if (p.isBanned) SharkRuby else if (p.status == "ONLINE") SharkEmerald else Color.Gray
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else Color(0x88000000))
            .border(if (selected) 1.6.dp else 1.dp, if (selected) accent else Color(0x33FFFFFF), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 5.dp)
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    (if (row.hasCloud) "☁ " else "") + p.displayName.ifBlank { p.username },
                    color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                AnimatedRoleTagBadge(role = p.role, customTag = p.customTag, compact = true)
            }
            Text("Nv.${p.level} • ${roleDisplayLabel(p.role)}${if (p.isBanned) " • BAN" else ""}", color = TextSecondary, fontSize = 8.sp)
        }
    }
}

@Composable
private fun ModActionBtn(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(color.copy(alpha = 0.22f))
            .border(1.3.dp, color, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DurationPicker(
    title: String,
    options: List<String>,
    selected: String,
    accent: Color,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
    ) {
        Text(title, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        options.forEach { opt ->
            val act = selected == opt
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (act) accent else Color(0x88000000))
                    .border(1.dp, if (act) Color.White else accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .clickable { onSelect(opt) },
                contentAlignment = Alignment.Center
            ) {
                Text(opt, color = if (act) Color(0xFF021426) else Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun RequirementsList(title: String, note: String, items: List<RequirementItem>, accent: Color) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = accent, fontFamily = SharkDisplayFont, fontSize = 13.sp)
        Text(note, color = SharkGold, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (item.met) Color(0xAA062E1F) else Color(0xAA3A0C12))
                    .border(1.dp, if (item.met) SharkEmerald else SharkRuby, RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${if (item.met) "✓" else "✗"} ${item.label}",
                    color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                )
                Text(
                    if (item.met) item.detail else "FALTA: ${item.detail}",
                    color = if (item.met) SharkEmerald else Color(0xFFFF8A80),
                    fontSize = 9.sp, fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun InventoryReadOnlyModal(target: AccountEntity, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xD8010814)).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 340.dp, max = 460.dp)
                .fillMaxWidth(0.75f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xF507233B))
                .border(2.dp, SharkGold, RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("INVENTARIO (SOLO LECTURA) • ${target.displayName}", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = Color.White)
                }
            }
            Text("Rol: ${roleDisplayLabel(target.role)}  •  Nivel: ${target.level}  •  Wins: ${target.wins}", color = Color.White, fontSize = 11.sp)
            Text("Oro: ${formatNumber(target.coins)}  •  Gemas: ${formatNumber(target.gems)}", color = SharkCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Tiburón equipado: ${target.selectedSharkId}", color = TextPrimary, fontSize = 10.sp)
            Text("Tiburones: ${target.unlockedSharksCsv.ifBlank { "normal" }}", color = TextSecondary, fontSize = 9.5.sp)
            Text("Skins: ${target.unlockedSkinsCsv.ifBlank { "default" }}", color = TextSecondary, fontSize = 9.5.sp)
            Text("Mutaciones: ${target.unlockedMutationsCsv.ifBlank { "none" }}", color = TextSecondary, fontSize = 9.5.sp)
        }
    }
}

@Composable
private fun ModInputBox(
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
        textStyle = TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium),
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xDD02111F))
            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(placeholder, color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                inner()
            }
        }
    )
}
