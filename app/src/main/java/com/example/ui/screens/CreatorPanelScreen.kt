package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.example.R
import com.example.data.AccountEntity
import com.example.data.ChatMessageEntity
import com.example.data.GameCatalog
import com.example.data.PromoCodeEntity
import com.example.data.ReportEntity
import com.example.data.SettingsEntity
import androidx.compose.material.icons.rounded.CardGiftcard
import com.example.ui.components.AnimatedRoleTagBadge
import com.example.ui.components.BackPillButton
import com.example.ui.components.GlossyMenuButton
import com.example.ui.components.formatNumber
import com.example.ui.theme.GlassPanelBorder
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
import kotlin.random.Random

@Composable
fun CreatorPanelScreen(
    currentAccount: AccountEntity,
    settings: SettingsEntity,
    accounts: List<AccountEntity>,
    promoCodes: List<PromoCodeEntity>,
    reports: List<ReportEntity>,
    staffMessages: List<ChatMessageEntity>,
    statusMessage: String?,
    statusIsError: Boolean = false,
    isCloudConnected: Boolean = false,
    onCreateCode: (code: String, type: String, value: Int, sharkId: String, maxUses: Int, duration: String, desc: String, onlineMode: Boolean) -> Unit,
    onDeleteCode: (String) -> Unit,
    onStaffAction: (targetId: Int, action: String, amount: Int, reason: String) -> Unit,
    onResolveReport: (Int) -> Unit,
    onBroadcastGlobal: (String) -> Unit,
    onPublishUpdate: (versionCode: Int, versionName: String, downloadUrl: String, notes: String) -> Unit = { _, _, _, _ -> },
    onOpenCodes: () -> Unit,
    onOpenAuth: () -> Unit,
    cloudUsers: List<com.example.firebase.CloudUserProfile> = emptyList(),
    cloudLeaderboard: List<com.example.firebase.CloudLeaderboardEntry> = emptyList(),
    onCloudStaffAction: (targetUid: String, action: String, amount: Int, reason: String) -> Unit = { _, _, _, _ -> },
    onViewProfile: (account: AccountEntity, friendKey: String, maskedEmail: String?) -> Unit = { _, _, _ -> },
    themeConfig: com.example.data.PanelThemeConfig = com.example.data.defaultPanelTheme("OWNER"),
    gemPromoActive: Boolean = false,
    purchases: List<com.example.data.StorePurchaseRecord> = emptyList(),
    gmEvents: List<com.example.data.GmEventProposal> = emptyList(),
    modHistory: List<com.example.data.ModHistoryRecord> = emptyList(),
    onUpdateTheme: (com.example.data.PanelThemeConfig) -> Unit = {},
    onResetTheme: () -> Unit = {},
    onToggleGemPromo24h: (Boolean) -> Unit = {},
    onRefundPurchase: (String) -> Unit = {},
    onApproveOrRejectEvent: (String, Boolean) -> Unit = { _, _ -> },
    onClearModHistory: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    val isStaff = com.example.data.isOwnerRole(currentAccount.role)
    val server = GameCatalog.serverById(settings.activeServerId)
    var localActionFeedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        PanelBackgroundImage(
            bgImagePath = themeConfig.bgImagePath,
            defaultResId = R.drawable.bg_creator_shark,
            contentDescription = "Creator Panel Background",
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            themeConfig.bgColor.copy(alpha = themeConfig.opacity),
                            Color(0xEE021322)
                        )
                    )
                )
        )

        if (!isStaff) {
            // PRIVATE ACCESS GATE
            Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(420.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xEE082E4C), Color(0xEE031424))))
                        .border(2.dp, SharkRuby, RoundedCornerShape(22.dp))
                        .padding(24.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = SharkRuby, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (lang == "EN") "CREATOR & STAFF PANEL" else "PANEL PRIVADO DE CREADOR",
                        color = Color.White, fontFamily = SharkDisplayFont, fontSize = 20.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (lang == "EN") "Private access for Creator and Staff accounts only."
                        else "Acceso privado exclusivo para el Creador y Staff.",
                        color = TextSecondary, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                        GlossyMenuButton(
                            text = if (lang == "EN") "SIGN IN" else "INICIAR SESIÓN",
                            topColor = SharkCyan, bottomColor = SharkCyanDark,
                            height = 48.dp, fontSize = 13.sp,
                            onClick = onOpenAuth
                        )
                    }
                }
            }
            return@Box
        }

        // State for Creator 3-Column Dashboard (inline CREAR CÓDIGO restored!)
        val clipboard = LocalClipboardManager.current
        var codeInput by remember { mutableStateOf("") }
        var codeType by remember { mutableStateOf("COINS") }
        var codeValue by remember { mutableStateOf("50000") }
        var codeUses by remember { mutableStateOf("100") }
        var codeDuration by remember { mutableStateOf("7D") }
        var codeDesc by remember { mutableStateOf("") }
        var codeOnlineMode by remember { mutableStateOf(isCloudConnected) }
        var copiedNotice by remember { mutableStateOf(false) }

        var centerTab by remember { mutableStateOf("PLAYERS") } // PLAYERS, SERVERS, REPORTS, BROADCAST
        var searchQuery by remember { mutableStateOf("") }
        var playerListOnlineOnly by remember(isCloudConnected) { mutableStateOf(isCloudConnected) }

        val knownNpcBots = remember {
            setOf(
                "xx_destructor_xx", "shadowjaws", "lareinadelmar",
                "marina_22", "elpaco", "alexshark", "tiburonking",
                "sharkonline", "abismal_99", "neptuno_pro"
            )
        }

        // Merge real Cloud Firestore users + Leaderboard entries with live heartbeat presence
        val unifiedPlayers = remember(accounts, cloudUsers, cloudLeaderboard, currentAccount, playerListOnlineOnly) {
            data class Merged(val key: String, val cloudUid: String?, val acc: AccountEntity, val hasCloud: Boolean)
            val list = mutableListOf<Merged>()
            val seenNames = mutableSetOf<String>()
            val selfNameLower = currentAccount.displayName.ifBlank { currentAccount.username }.lowercase()
            val selfIsCreator = currentAccount.role.equals("CREADOR", ignoreCase = true)

            cloudUsers.forEach { cu ->
                val uid = cu.userId.ifBlank { cu.id }
                if (uid.isBlank()) return@forEach
                val disp = cu.displayName.ifBlank { "Jugador" }
                if (disp.lowercase() in knownNpcBots) return@forEach
                val isSelf = disp.lowercase() == selfNameLower ||
                    (selfIsCreator && cu.role.equals("CREADOR", ignoreCase = true))
                val realOnline = isSelf || com.example.firebase.isCloudPresenceOnline(cu.status, cu.updatedAt)
                val realStatus = if (realOnline) "ONLINE" else "OFFLINE"
                seenNames.add(disp.lowercase())
                list.add(
                    Merged(
                        key = "cloud:$uid",
                        cloudUid = uid,
                        hasCloud = true,
                        acc = AccountEntity(
                            id = if (isSelf) currentAccount.id else -(uid.hashCode().and(0x3FFFF) + 100),
                            username = uid.take(12),
                            displayName = disp,
                            passwordSalt = "",
                            passwordHash = "",
                            role = if (isSelf) currentAccount.role.ifBlank { cu.role.ifBlank { "JUGADOR" } } else cu.role.ifBlank { "JUGADOR" },
                            customTag = cu.customTag.ifBlank { if (isSelf) currentAccount.customTag else "" },
                            coins = if (isSelf) currentAccount.coins else cu.coins.toInt(),
                            gems = if (isSelf) currentAccount.gems else cu.gems.toInt(),
                            level = if (isSelf) currentAccount.level.coerceAtLeast(1) else cu.level.toInt().coerceAtLeast(1),
                            xp = maxOf(cu.xp.toInt(), if (isSelf) currentAccount.xp else 0),
                            rankedMmr = maxOf(cu.rankedMmr.toInt(), if (isSelf) currentAccount.rankedMmr else 0),
                            wins = maxOf(cu.wins.toInt(), if (isSelf) currentAccount.wins else 0),
                            kills = maxOf(cu.kills.toInt(), if (isSelf) currentAccount.kills else 0),
                            bossKills = maxOf(cu.bossKills.toInt(), if (isSelf) currentAccount.bossKills else 0),
                            selectedSharkId = (if (isSelf) currentAccount.selectedSharkId else cu.selectedSharkId).ifBlank { "normal" },
                            selectedSkinId = (if (isSelf) currentAccount.selectedSkinId else cu.selectedSkinId).ifBlank { "default" },
                            selectedTrailId = (if (isSelf) currentAccount.selectedTrailId else cu.selectedTrailId).ifBlank { "bubbles" },
                            selectedDecorId = (if (isSelf) currentAccount.selectedDecorId else cu.selectedDecorId).ifBlank { "none" },
                            selectedRankTitleId = if (isSelf) currentAccount.selectedRankTitleId.ifBlank { cu.selectedRankTitleId } else cu.selectedRankTitleId,
                            bannerUnlocked = cu.bannerUnlocked || (isSelf && currentAccount.bannerUnlocked),
                            bannerUri = if (isSelf) currentAccount.bannerUri else "",
                            bannerBase64 = if (isSelf) currentAccount.bannerBase64.ifBlank { cu.bannerBase64 } else cu.bannerBase64,
                            maskedEmail = if (isSelf) currentAccount.maskedEmail.ifBlank { cu.maskedEmail } else cu.maskedEmail,
                            country = if (isSelf) currentAccount.country.ifBlank { cu.country } else cu.country,
                            isBanned = cu.isBanned,
                            banReason = cu.banReason,
                            isKicked = cu.isKicked,
                            status = realStatus
                        )
                    )
                )
            }
            cloudLeaderboard.forEach { lb ->
                val uid = lb.userId.ifBlank { lb.id }
                if (uid.isBlank() || list.any { it.cloudUid == uid }) return@forEach
                val disp = lb.displayName.ifBlank { "Jugador" }
                if (disp.lowercase() in knownNpcBots) return@forEach
                val isSelf = disp.lowercase() == selfNameLower ||
                    (selfIsCreator && lb.role.equals("CREADOR", ignoreCase = true))
                val realOnline = isSelf || com.example.firebase.isCloudPresenceOnline(lb.status, lb.updatedAt)
                val realStatus = if (realOnline) "ONLINE" else "OFFLINE"
                seenNames.add(disp.lowercase())
                list.add(
                    Merged(
                        key = "cloud:$uid",
                        cloudUid = uid,
                        hasCloud = true,
                        acc = AccountEntity(
                            id = if (isSelf) currentAccount.id else -(uid.hashCode().and(0x3FFFF) + 100),
                            username = uid.take(12),
                            displayName = disp,
                            passwordSalt = "",
                            passwordHash = "",
                            role = if (isSelf) currentAccount.role.ifBlank { lb.role.ifBlank { "JUGADOR" } } else lb.role.ifBlank { "JUGADOR" },
                            customTag = lb.customTag.ifBlank { if (isSelf) currentAccount.customTag else "" },
                            coins = if (isSelf) currentAccount.coins else 0,
                            gems = if (isSelf) currentAccount.gems else 0,
                            level = if (isSelf) currentAccount.level.coerceAtLeast(1) else lb.level.toInt().coerceAtLeast(1),
                            xp = if (isSelf) currentAccount.xp else 0,
                            rankedMmr = maxOf(lb.rankedMmr.toInt(), if (isSelf) currentAccount.rankedMmr else 0),
                            wins = maxOf(lb.wins.toInt(), if (isSelf) currentAccount.wins else 0),
                            kills = maxOf(lb.kills.toInt(), if (isSelf) currentAccount.kills else 0),
                            bossKills = maxOf(lb.bossKills.toInt(), if (isSelf) currentAccount.bossKills else 0),
                            selectedSharkId = (if (isSelf) currentAccount.selectedSharkId else lb.selectedSharkId).ifBlank { "normal" },
                            selectedSkinId = (if (isSelf) currentAccount.selectedSkinId else lb.selectedSkinId).ifBlank { "default" },
                            selectedTrailId = (if (isSelf) currentAccount.selectedTrailId else lb.selectedTrailId).ifBlank { "bubbles" },
                            selectedDecorId = (if (isSelf) currentAccount.selectedDecorId else lb.selectedDecorId).ifBlank { "none" },
                            selectedRankTitleId = if (isSelf) currentAccount.selectedRankTitleId.ifBlank { lb.selectedRankTitleId } else lb.selectedRankTitleId,
                            bannerUnlocked = lb.bannerUnlocked || (isSelf && currentAccount.bannerUnlocked),
                            bannerUri = if (isSelf) currentAccount.bannerUri else "",
                            bannerBase64 = if (isSelf) currentAccount.bannerBase64.ifBlank { lb.bannerBase64 } else lb.bannerBase64,
                            maskedEmail = if (isSelf) currentAccount.maskedEmail.ifBlank { lb.maskedEmail } else lb.maskedEmail,
                            country = if (isSelf) currentAccount.country.ifBlank { lb.country } else lb.country,
                            isBanned = lb.isBanned,
                            banReason = lb.banReason,
                            status = realStatus
                        )
                    )
                )
            }
            if (selfNameLower !in seenNames) {
                list.add(
                    Merged(
                        key = "local:${currentAccount.id}",
                        cloudUid = null,
                        acc = currentAccount.copy(status = "ONLINE"),
                        hasCloud = false
                    )
                )
                seenNames.add(selfNameLower)
            }
            if (!playerListOnlineOnly) {
                accounts.forEach { a ->
                    val keyName = a.displayName.ifBlank { a.username }.lowercase()
                    if (keyName in seenNames) return@forEach
                    list.add(Merged(key = "local:${a.id}", cloudUid = null, acc = a.copy(status = if (a.id == currentAccount.id) "ONLINE" else "OFFLINE"), hasCloud = false))
                }
            }
            if (playerListOnlineOnly) {
                list.filter { it.acc.status == "ONLINE" && !it.acc.isBanned }
            } else {
                list
            }
        }

        var selectedPlayerKey by remember(unifiedPlayers) {
            mutableStateOf(
                unifiedPlayers.firstOrNull { it.hasCloud && it.acc.role != "CREADOR" }?.key
                    ?: unifiedPlayers.firstOrNull { it.acc.role != "CREADOR" }?.key
                    ?: unifiedPlayers.firstOrNull()?.key
                    ?: ""
            )
        }
        val selectedEntry = unifiedPlayers.find { it.key == selectedPlayerKey } ?: unifiedPlayers.firstOrNull()
        val selectedPlayer = selectedEntry?.acc

        var selectedAction by remember { mutableStateOf("GIVE_MONEY") }
        var isGiveMode by remember { mutableStateOf(true) }
        var targetType by remember { mutableStateOf("MONEY") } // MONEY, GEMS, STAFF, GM, VIP, LEVEL, TAG
        var moneyAmount by remember { mutableStateOf("10000") }
        var levelAmount by remember { mutableStateOf("5") }
        var reasonText by remember { mutableStateOf("") }
        var broadcastText by remember { mutableStateOf("") }
        var updVersionCode by remember { mutableStateOf("2") }
        var updVersionName by remember { mutableStateOf("1.1") }
        var updUrl by remember { mutableStateOf("") }
        var updNotes by remember { mutableStateOf("Nuevas mejoras, tiburones y correcciones.") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // TOP HEADER BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    BackPillButton(text = if (lang == "EN") "MENU" else "MENÚ", onClick = onBack)
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = themeConfig.accentColor, modifier = Modifier.size(20.dp))
                    Text(
                        themeConfig.titleText.ifBlank { if (lang == "EN") "CREATOR PANEL" else "PANEL CREADOR" },
                        color = themeConfig.accentColor,
                        fontFamily = SharkDisplayFont,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    val activeMsg = localActionFeedback?.first ?: statusMessage
                    val activeIsErr = localActionFeedback?.second ?: statusIsError
                    if (!activeMsg.isNullOrBlank()) {
                        Text(
                            activeMsg,
                            color = if (activeIsErr) SharkRuby else SharkEmerald,
                            fontFamily = SharkHeadingFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (activeIsErr) Color(0xCC3B0A10) else Color(0xCC06281A))
                                .border(1.dp, if (activeIsErr) SharkRuby else SharkEmerald, RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    // 24h +50% Gems Promo Toggle (OWNER only)
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (gemPromoActive) Color(0xFF7B1FA2) else Color(0xCC052338))
                            .border(1.2.dp, if (gemPromoActive) SharkGold else themeConfig.accentColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .clickable {
                                onToggleGemPromo24h(!gemPromoActive)
                                localActionFeedback = (if (!gemPromoActive) "Oferta 24h +50% Gemas ACTIVADA" else "Oferta +50% Gemas desactivada") to false
                            }
                            .padding(horizontal = 8.dp)
                            .testTag("owner_toggle_gem_promo"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (gemPromoActive) "🔥 +50% GEM ON" else "+50% GEM 24H",
                            color = if (gemPromoActive) SharkGold else Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xCC052338))
                            .border(1.dp, SharkEmerald, RoundedCornerShape(10.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(SharkEmerald))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "${server.name} | ${unifiedPlayers.count { it.acc.status == "ONLINE" }} ONLINE",
                            color = Color.White,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                    GlossyMenuButton(
                        text = if (lang == "EN") "REDEEM" else "CANJEAR",
                        icon = Icons.Rounded.CardGiftcard,
                        topColor = SharkAmber,
                        bottomColor = Color(0xFFB34700),
                        borderColor = SharkGold,
                        height = 34.dp,
                        fontSize = 10.5.sp,
                        testTag = "creator_open_codes",
                        onClick = onOpenCodes
                    )
                    AnimatedRoleTagBadge(
                        role = currentAccount.role,
                        customTag = currentAccount.customTag,
                        compact = true
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // 3-COLUMN DASHBOARD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // LEFT COLUMN: Inline CREAR CÓDIGO (neon-cyan glowing glass card)
                val createCodeScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(0.98f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xE005233B), Color(0xEC021426))))
                        .border(1.8.dp, Brush.verticalGradient(listOf(SharkCyan, Color(0x880098D4), SharkCyan.copy(alpha = 0.7f))), RoundedCornerShape(14.dp))
                        .verticalScrollbar(createCodeScroll, thumbColor = SharkCyan)
                        .verticalScroll(createCodeScroll)
                        .padding(start = 9.dp, end = 12.dp, top = 7.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (lang == "EN") "CREATE CODE" else "CREAR CÓDIGO",
                            color = Color.White, fontFamily = SharkDisplayFont, fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf(true to "ONLINE", false to "OFFLINE").forEach { (isOn, lbl) ->
                                val act = codeOnlineMode == isOn
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (act) (if (isOn) SharkEmerald else SharkCyan) else Color(0xFF061E31))
                                        .border(1.dp, if (act) Color.White else Color(0x4438C8FF), RoundedCornerShape(6.dp))
                                        .clickable { codeOnlineMode = isOn }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(lbl, color = if (act) Color(0xFF021426) else TextPrimary, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Free custom text code input + random dice button
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        CompactField(
                            value = codeInput,
                            onValueChange = { codeInput = it; copiedNotice = false },
                            placeholder = if (lang == "EN") "Type any code..." else "Escribe cualquier código...",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                codeInput = "SHARK-${Random.nextInt(1000, 9999)}"
                                copiedNotice = false
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0A3A5E))
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = "Random", tint = SharkCyan, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Code Type Pills
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("COINS", "GEMS", "XP", "SHARK", "VIP", "MOD", "ADMIN").forEach { t ->
                            val active = codeType == t
                            val label = when (t) {
                                "COINS" -> if (lang == "EN") "COIN" else "ORO"
                                "GEMS" -> if (lang == "EN") "GEM" else "GEMA"
                                "XP" -> "XP"
                                "SHARK" -> if (lang == "EN") "SHK" else "TIB."
                                "VIP" -> "VIP"
                                "MOD" -> "MOD"
                                else -> "ADM"
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(25.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) SharkCyan else Color(0xFF08263E))
                                    .border(1.dp, if (active) Color.White else Color(0x4438C8FF), RoundedCornerShape(6.dp))
                                    .clickable {
                                        codeType = t
                                        if (t == "GEMS" && (codeValue.toIntOrNull() ?: 0) > 5000) codeValue = "100"
                                        if (t == "COINS" && (codeValue.toIntOrNull() ?: 0) < 500) codeValue = "50000"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = if (active) Color(0xFF021426) else TextPrimary,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Numeric VALOR (Coins/Gems/XP) & USOS
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                when (codeType) {
                                    "GEMS" -> if (lang == "EN") "GEMS" else "GEMAS"
                                    "COINS" -> if (lang == "EN") "COINS" else "MONEDAS"
                                    "XP" -> "XP"
                                    else -> if (lang == "EN") "VALUE" else "VALOR"
                                },
                                color = if (codeType == "GEMS") SharkCyan else SharkGold,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            CompactField(
                                value = codeValue,
                                onValueChange = { codeValue = it.filter { c -> c.isDigit() } },
                                placeholder = "0",
                                numericOnly = true
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(if (lang == "EN") "USES" else "USOS", color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            CompactField(
                                value = codeUses,
                                onValueChange = { codeUses = it.filter { c -> c.isDigit() } },
                                placeholder = "100",
                                numericOnly = true
                            )
                        }
                    }

                    // Quick number presets for Coins / Gems / XP
                    if (codeType == "COINS" || codeType == "GEMS" || codeType == "XP") {
                        val presets = when (codeType) {
                            "GEMS" -> listOf("50", "100", "500", "1000")
                            "XP" -> listOf("500", "2500", "5000", "10000")
                            else -> listOf("1000", "5000", "25000", "100000")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            presets.forEach { preset ->
                                val active = codeValue == preset
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(21.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (active) SharkGold else Color(0xFF06253E))
                                        .clickable { codeValue = preset },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        preset,
                                        color = if (active) Color(0xFF021426) else SharkGold,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Duration chips
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("24H", "7D", "30D", "PERM").forEach { d ->
                            val active = codeDuration == d
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) Color(0xFF0F4C75) else Color(0xFF061E31))
                                    .border(1.dp, if (active) SharkCyan else Color(0x3338C8FF), RoundedCornerShape(6.dp))
                                    .clickable { codeDuration = d },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(d, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    CompactField(codeDesc, { codeDesc = it }, if (lang == "EN") "Description (optional)" else "Descripción (opcional)")

                    // Preview
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF06253E))
                            .border(1.dp, if (codeOnlineMode) SharkEmerald else SharkCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            if (copiedNotice) "✓ COPIADO: ${codeInput.trim()}" else codeInput.ifBlank { "SIN CÓDIGO" },
                            color = if (copiedNotice) SharkEmerald else Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                        Text(
                            "$codeType • ${codeValue.ifBlank { "0" }} • ${codeUses.ifBlank { "1" }} usos • $codeDuration • ${if (codeOnlineMode) "ONLINE" else "OFFLINE"}",
                            color = SharkCyan,
                            fontSize = 8.sp,
                            maxLines = 1
                        )
                    }

                    // Bottom Action Row: CREAR CÓDIGO (auto-copies!) + COPIAR button
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        GlossyMenuButton(
                            text = if (lang == "EN") "CREATE CODE" else "CREAR CÓDIGO",
                            icon = Icons.Rounded.Add,
                            topColor = if (codeOnlineMode) SharkEmerald else SharkCyan,
                            bottomColor = if (codeOnlineMode) SharkEmeraldDark else SharkCyanDark,
                            borderColor = SharkGold,
                            height = 38.dp,
                            fontSize = 10.5.sp,
                            modifier = Modifier.weight(1f),
                            testTag = "creator_create_code",
                            onClick = {
                                val finalCode = codeInput.trim().ifBlank { "SHARK-${Random.nextInt(1000, 9999)}" }
                                codeInput = finalCode
                                onCreateCode(
                                    finalCode,
                                    codeType,
                                    codeValue.toIntOrNull() ?: 0,
                                    if (codeType == "SHARK") "golden" else "",
                                    codeUses.toIntOrNull() ?: 100,
                                    codeDuration,
                                    codeDesc,
                                    codeOnlineMode
                                )
                                clipboard.setText(AnnotatedString(finalCode))
                                copiedNotice = true
                            }
                        )
                        IconButton(
                            onClick = {
                                if (codeInput.isNotBlank()) {
                                    clipboard.setText(AnnotatedString(codeInput.trim()))
                                    copiedNotice = true
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0A3A5E))
                                .border(1.dp, SharkGold, RoundedCornerShape(8.dp))
                                .testTag("creator_copy_code")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy code", tint = SharkGold, modifier = Modifier.size(17.dp))
                        }
                    }

                    Text(
                        "${promoCodes.size} ${if (lang == "EN") "active codes" else "códigos activos"}",
                        color = TextSecondary,
                        fontSize = 8.5.sp
                    )
                }

                // CENTER COLUMN: PLAYERS / SERVERS / REPORTS / STAFF GLOBAL CHAT (neon-cyan glass)
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xE005233B), Color(0xEC021426))))
                        .border(1.8.dp, Brush.verticalGradient(listOf(SharkCyan, Color(0x880098D4), SharkCyan.copy(alpha = 0.7f))), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        listOf(
                            "PLAYERS" to (if (lang == "EN") "PLAYERS" else "JUG."),
                            "SERVERS" to "SERV.",
                            "REPORTS" to "REP.",
                            "BROADCAST" to "CHAT",
                            "UPDATE" to "UPD",
                            "PURCHASES" to "COMPRAS",
                            "EVENTS" to "EVENTOS",
                            "HISTORY" to "HIST.",
                            "THEME" to "TEMA"
                        ).forEach { (id, label) ->
                            val active = centerTab == id
                            Box(
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (active) themeConfig.accentColor else Color(0xFF07233B))
                                    .clickable { centerTab = id }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = if (active) Color(0xFF021426) else Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    when (centerTab) {
                        "PLAYERS" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CompactField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = if (playerListOnlineOnly) "Buscar jugador real..." else "Buscar (offline)...",
                                    modifier = Modifier.weight(1f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    listOf(true to "ON", false to "OFF").forEach { (isOn, lbl) ->
                                        val act = playerListOnlineOnly == isOn
                                        Box(
                                            modifier = Modifier
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(if (act) (if (isOn) SharkEmerald else SharkCyan) else Color(0xFF061E31))
                                                .border(1.dp, if (act) Color.White else Color(0x4438C8FF), RoundedCornerShape(7.dp))
                                                .clickable { playerListOnlineOnly = isOn }
                                                .padding(horizontal = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(lbl, color = if (act) Color(0xFF021426) else TextPrimary, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            val q = searchQuery.trim()
                            val filtered = unifiedPlayers.filter { entry ->
                                if (q.isBlank()) true
                                else entry.acc.displayName.contains(q, ignoreCase = true) ||
                                    entry.acc.username.contains(q, ignoreCase = true) ||
                                    entry.acc.customTag.contains(q, ignoreCase = true) ||
                                    entry.acc.role.contains(q, ignoreCase = true) ||
                                    entry.acc.maskedEmail.contains(q, ignoreCase = true) ||
                                    (entry.cloudUid?.contains(q, ignoreCase = true) == true)
                            }
                            if (filtered.isEmpty()) {
                                Column(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Group,
                                        contentDescription = null,
                                        tint = SharkCyan.copy(alpha = 0.65f),
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        if (q.isBlank()) {
                                            if (lang == "EN") "No players in list" else "No hay jugadores en la lista"
                                        } else {
                                            if (lang == "EN") "No real player found for '$q'." else "No se encontró '$q'."
                                        },
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (playerListOnlineOnly) {
                                        Text(
                                            "Bots ocultos en modo ONLINE",
                                            color = SharkCyan.copy(alpha = 0.72f),
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            } else {
                            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                items(filtered, key = { it.key }) { entry ->
                                    val p = entry.acc
                                    val sel = entry.key == selectedEntry?.key
                                    val dotColor = when {
                                        p.isBanned -> SharkRuby
                                        p.status == "ONLINE" -> SharkEmerald
                                        p.status == "AFK" -> SharkAmber
                                        else -> Color.Gray
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) Color(0xFF0A4B75) else Color(0xFF062138))
                                            .border(if (sel) 1.6.dp else 1.dp, if (sel) SharkCyan else Color(0x3338C8FF), RoundedCornerShape(10.dp))
                                            .clickable { selectedPlayerKey = entry.key }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        // Circular glowing avatar
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(com.example.ui.components.roleTagStyle(p.role).primary.copy(alpha = 0.55f), Color(0xFF03192D))
                                                    )
                                                )
                                                .border(1.2.dp, com.example.ui.components.roleTagStyle(p.role).primary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                p.displayName.ifBlank { p.username }.take(1).uppercase(),
                                                color = Color.White,
                                                fontFamily = SharkDisplayFont,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    (if (entry.hasCloud) "☁ " else "") + p.displayName.ifBlank { p.username },
                                                    color = Color.White, fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                AnimatedRoleTagBadge(role = p.role, customTag = p.customTag, compact = true)
                                            }
                                            Text(
                                                "Nv.${p.level} • 🪙${formatNumber(p.coins)} • 💎${formatNumber(p.gems)}",
                                                color = TextSecondary, fontSize = 8.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (p.isBanned) "BAN" else p.status, color = dotColor, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            }
                        }
                        "SERVERS" -> {
                            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(GameCatalog.servers) { s ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF06253E))
                                            .border(1.dp, GlassPanelBorder, RoundedCornerShape(10.dp))
                                            .padding(10.dp)
                                    ) {
                                        Column {
                                            Text(s.name, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                                            Text("${s.playersCount}/${s.capacity} • ${s.modeTag}", color = TextSecondary, fontSize = 10.sp)
                                        }
                                        Text("${s.pingMs} ms", color = SharkEmerald, fontFamily = SharkHeadingFont, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        "REPORTS" -> {
                            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(reports, key = { it.id }) { rep ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF06253E))
                                            .border(1.dp, if (rep.status == "ABIERTO") SharkRuby else SharkEmerald, RoundedCornerShape(10.dp))
                                            .padding(8.dp)
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text("[${rep.category}] ${rep.targetName}", color = SharkGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text(rep.description, color = Color.White, fontSize = 10.sp)
                                            Text("${rep.reporterName} • ${rep.status}", color = TextSecondary, fontSize = 8.5.sp)
                                        }
                                        if (rep.status == "ABIERTO") {
                                            IconButton(onClick = { onResolveReport(rep.id) }) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Resolve", tint = SharkEmerald)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "BROADCAST" -> {
                            Text(
                                if (lang == "EN") "GLOBAL BROADCAST (ALL SERVERS)" else "CHAT GLOBAL STAFF (TODOS LOS SERVIDORES)",
                                color = SharkGold, fontSize = 9.5.sp, fontWeight = FontWeight.Bold
                            )
                            LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(staffMessages, key = { it.id }) { msg ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (msg.isBroadcast) Color(0xFF361D04) else Color(0xFF062238))
                                            .padding(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            AnimatedRoleTagBadge(role = msg.senderRole, compact = true)
                                            Text(msg.senderName, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text(msg.text, color = Color.White, fontSize = 10.sp)
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                CompactField(broadcastText, { broadcastText = it }, if (lang == "EN") "Global staff message..." else "Mensaje global...", Modifier.weight(1f))
                                IconButton(
                                    onClick = {
                                        if (broadcastText.isNotBlank()) {
                                            onBroadcastGlobal(broadcastText)
                                            broadcastText = ""
                                        }
                                    },
                                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(SharkGold)
                                ) {
                                    Icon(Icons.Rounded.Campaign, contentDescription = "Broadcast", tint = Color(0xFF011322), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        "UPDATE" -> {
                            val updateScroll = rememberScrollState()
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScrollbar(updateScroll, thumbColor = SharkCyan)
                                    .verticalScroll(updateScroll)
                                    .padding(end = 6.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    if (lang == "EN") "PUBLISH GAME UPDATE ALERT" else "PUBLICAR AVISO DE ACTUALIZACIÓN",
                                    color = SharkGold, fontSize = 10.sp, fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Column(Modifier.weight(0.8f)) {
                                        Text("CODE (ej: 2)", color = TextSecondary, fontSize = 8.5.sp)
                                        CompactField(updVersionCode, { updVersionCode = it.filter { c -> c.isDigit() } }, "2", numericOnly = true)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text("VERSIÓN", color = TextSecondary, fontSize = 8.5.sp)
                                        CompactField(updVersionName, { updVersionName = it }, "1.1")
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("ENLACE APK / GITHUB RELEASES", color = TextSecondary, fontSize = 8.5.sp)
                                CompactField(updUrl, { updUrl = it }, "https://github.com/.../releases")
                                Spacer(Modifier.height(4.dp))
                                Text("NOVEDADES", color = TextSecondary, fontSize = 8.5.sp)
                                CompactField(updNotes, { updNotes = it }, "Novedades de la versión...")
                                Spacer(Modifier.height(10.dp))
                                GlossyMenuButton(
                                    text = if (lang == "EN") "PUBLISH UPDATE" else "ENVIAR ACTUALIZACIÓN",
                                    icon = Icons.Rounded.Campaign,
                                    topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                                    height = 40.dp, fontSize = 11.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "creator_publish_update",
                                    onClick = {
                                        onPublishUpdate(
                                            updVersionCode.toIntOrNull() ?: 2,
                                            updVersionName.ifBlank { "1.1" },
                                            updUrl,
                                            updNotes
                                        )
                                    }
                                )
                            }
                        }
                        "PURCHASES" -> {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("HISTORIAL DE COMPRAS (${purchases.size})", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                                if (purchases.isEmpty()) {
                                    Text("Sin compras registradas todavía.", color = TextSecondary, fontSize = 10.sp)
                                } else {
                                    val fmt = remember { java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()) }
                                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        items(purchases, key = { it.txId }) { r ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF06253E))
                                                    .border(1.dp, if (r.status == "REFUNDED") SharkRuby else SharkEmerald.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                                    .padding(7.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(
                                                        "${r.buyerName} • ${formatNumber(r.deliveredAmount)} ${if (r.kind == com.example.data.CurrencyPackKind.GEMS) "Gemas" else "Coins"} (\$${String.format(java.util.Locale.US, "%.2f", r.priceUsd)})",
                                                        color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold
                                                    )
                                                    Text("${r.txId} • ${r.methodLabel} • ${fmt.format(java.util.Date(r.timestamp))}", color = TextSecondary, fontSize = 8.sp, maxLines = 1)
                                                }
                                                if (r.status == "COMPLETED") {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(SharkRuby)
                                                            .clickable {
                                                                onRefundPurchase(r.txId)
                                                                localActionFeedback = "Reembolso aplicado: ${r.txId}" to false
                                                            }
                                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("REVERTIR", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                                    }
                                                } else {
                                                    Text("REVERTIDO", color = SharkRuby, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "EVENTS" -> {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("APROBAR EVENTOS GM", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                                if (gmEvents.isEmpty()) {
                                    Text("No hay eventos propuestos.", color = TextSecondary, fontSize = 10.sp)
                                } else {
                                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        items(gmEvents, key = { it.id }) { ev ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF06253E))
                                                    .border(1.dp, themeConfig.accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                                    .padding(7.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(Modifier.weight(1f)) {
                                                    Text("${ev.title} • ${ev.rewardCoins} coins • ${ev.maxWinners} gan.", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                                    Text("GM: ${ev.createdBy} • ${ev.status}", color = TextSecondary, fontSize = 8.sp)
                                                }
                                                if (ev.status == "PENDIENTE") {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Box(
                                                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(SharkEmerald).clickable { onApproveOrRejectEvent(ev.id, true) }.padding(horizontal = 7.dp, vertical = 4.dp)
                                                        ) { Text("OK", color = Color(0xFF021426), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold) }
                                                        Box(
                                                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(SharkRuby).clickable { onApproveOrRejectEvent(ev.id, false) }.padding(horizontal = 7.dp, vertical = 4.dp)
                                                        ) { Text("NO", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold) }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "HISTORY" -> {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("LOGS AUDITORÍA (${modHistory.size})", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                                    Text(
                                        "BORRAR",
                                        color = SharkRuby,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF3A0C12)).clickable {
                                            onClearModHistory()
                                            localActionFeedback = "Historial limpiado (OWNER)" to false
                                        }.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                val fmt = remember { java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()) }
                                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    items(modHistory, key = { it.id }) { m ->
                                        Column(
                                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF06253E)).padding(6.dp)
                                        ) {
                                            Text("[${m.actorRole}] ${m.actorName} → ${m.action} → ${m.targetName}", color = SharkGold, fontSize = 8.8.sp, fontWeight = FontWeight.Bold)
                                            Text("${m.reason} • ${fmt.format(java.util.Date(m.timestamp))}", color = Color.White, fontSize = 8.sp)
                                        }
                                    }
                                }
                            }
                        }
                        "THEME" -> {
                            PanelCustomizerCard(
                                current = themeConfig,
                                roleLabel = "PANEL OWNER",
                                onApply = {
                                    onUpdateTheme(it)
                                    localActionFeedback = "Tema aplicado" to false
                                },
                                onReset = {
                                    onResetTheme()
                                    localActionFeedback = "Tema restablecido" to false
                                }
                            )
                        }
                    }
                }

                // RIGHT COLUMN: SELECTED PLAYER ACTIONS (matching Menu_Creador_9171ac48.jpg!)
                val playerActionsScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xD8041B2E))
                        .border(1.4.dp, GlassPanelBorder, RoundedCornerShape(14.dp))
                        .verticalScrollbar(playerActionsScroll, thumbColor = SharkGold)
                        .verticalScroll(playerActionsScroll)
                        .padding(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (selectedPlayer != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF082E4C))
                                .border(1.dp, SharkCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    (if (selectedEntry?.hasCloud == true) "☁ " else "") + selectedPlayer.displayName.ifBlank { selectedPlayer.username },
                                    color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 12.5.sp, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(4.dp))
                                AnimatedRoleTagBadge(role = selectedPlayer.role, customTag = selectedPlayer.customTag, compact = true)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Nv.${selectedPlayer.level} • 🪙${formatNumber(selectedPlayer.coins)} • 💎${formatNumber(selectedPlayer.gems)}",
                                    color = TextSecondary, fontSize = 8.5.sp, maxLines = 1, modifier = Modifier.weight(1f)
                                )
                                Text(
                                    if (lang == "EN") "VIEW" else "VER PERFIL",
                                    color = SharkCyan,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF052036))
                                        .border(1.dp, SharkCyan.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                        .clickable {
                                            val fKey = selectedEntry?.cloudUid ?: selectedPlayer.username
                                            onViewProfile(selectedPlayer, fKey, selectedPlayer.maskedEmail)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Quick role pills matching Menu_Creador_718c9ee2.jpg
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { StaffActionRow("Staff", SharkCyan, selectedAction == "GIVE_ADMIN") { selectedAction = "GIVE_ADMIN"; targetType = "STAFF"; isGiveMode = true } }
                            Box(Modifier.weight(1f)) { StaffActionRow("GM", Color(0xFF00FFB7), selectedAction == "GIVE_GM") { selectedAction = "GIVE_GM"; targetType = "GM"; isGiveMode = true } }
                            Box(Modifier.weight(1f)) { StaffActionRow("VIP", Color(0xFFE040FB), selectedAction == "GIVE_VIP") { selectedAction = "GIVE_VIP"; targetType = "VIP"; isGiveMode = true } }
                            Box(Modifier.weight(1f)) { StaffActionRow("Jugador", Color(0xFF90CAF9), selectedAction == "REMOVE_ADMIN") { selectedAction = "REMOVE_ADMIN"; isGiveMode = false } }
                        }

                        // Big glowing + DAR / - QUITAR toggle buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (isGiveMode) Brush.verticalGradient(listOf(Color(0xFF2CE36A), Color(0xFF009B3E)))
                                        else Brush.verticalGradient(listOf(Color(0xFF0A3321), Color(0xFF051C12)))
                                    )
                                    .border(1.4.dp, if (isGiveMode) Color(0xFFA7FFD0) else Color(0x552CE36A), RoundedCornerShape(9.dp))
                                    .clickable {
                                        isGiveMode = true
                                        selectedAction = when (targetType) {
                                            "GEMS" -> "GIVE_GEMS"
                                            "LEVEL" -> "GIVE_LEVEL"
                                            "STAFF" -> "GIVE_ADMIN"
                                            "GM" -> "GIVE_GM"
                                            "VIP" -> "GIVE_VIP"
                                            "TAG" -> "SET_TAG"
                                            else -> "GIVE_MONEY"
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+ DAR", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (!isGiveMode) Brush.verticalGradient(listOf(Color(0xFFFF4052), Color(0xFFA80D1B)))
                                        else Brush.verticalGradient(listOf(Color(0xFF3A0C12), Color(0xFF1F060A)))
                                    )
                                    .border(1.4.dp, if (!isGiveMode) Color(0xFFFF9EAA) else Color(0x55FF4052), RoundedCornerShape(9.dp))
                                    .clickable {
                                        isGiveMode = false
                                        selectedAction = when (targetType) {
                                            "GEMS" -> "TAKE_GEMS"
                                            "LEVEL" -> "TAKE_LEVEL"
                                            "STAFF", "GM", "VIP" -> "REMOVE_ADMIN"
                                            else -> "TAKE_MONEY"
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("- QUITAR", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                            }
                        }

                        // Target Type chips
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                "MONEY" to "Dinero",
                                "GEMS" to "Gemas",
                                "STAFF" to "Staff",
                                "GM" to "GM",
                                "VIP" to "VIP",
                                "LEVEL" to "Nivel"
                            ).forEach { (id, lbl) ->
                                val act = targetType == id
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (act) SharkGold.copy(alpha = 0.3f) else Color(0xFF062138))
                                        .border(1.dp, if (act) SharkGold else Color(0x4438C8FF), RoundedCornerShape(6.dp))
                                        .clickable {
                                            targetType = id
                                            selectedAction = when (id) {
                                                "MONEY" -> if (isGiveMode) "GIVE_MONEY" else "TAKE_MONEY"
                                                "GEMS" -> if (isGiveMode) "GIVE_GEMS" else "TAKE_GEMS"
                                                "LEVEL" -> if (isGiveMode) "GIVE_LEVEL" else "TAKE_LEVEL"
                                                "STAFF" -> if (isGiveMode) "GIVE_ADMIN" else "REMOVE_ADMIN"
                                                "GM" -> if (isGiveMode) "GIVE_GM" else "REMOVE_ADMIN"
                                                "VIP" -> if (isGiveMode) "GIVE_VIP" else "REMOVE_ADMIN"
                                                else -> "SET_TAG"
                                            }
                                        }
                                        .padding(vertical = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(lbl, color = if (act) SharkGold else TextPrimary, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }

                        // Amount field + TAG shortcut
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            val amountState = if (targetType == "LEVEL") levelAmount else moneyAmount
                            CompactField(
                                value = amountState,
                                onValueChange = {
                                    val digits = it.filter { c -> c.isDigit() }
                                    if (targetType == "LEVEL") levelAmount = digits else moneyAmount = digits
                                },
                                placeholder = if (targetType == "LEVEL") "5" else "10000",
                                modifier = Modifier.weight(1f),
                                numericOnly = true
                            )
                            Box(Modifier.width(66.dp)) {
                                StaffActionRow("TAG @", SharkGold, selectedAction == "SET_TAG") {
                                    selectedAction = "SET_TAG"
                                    targetType = "TAG"
                                }
                            }
                        }

                        // SANCTIONS 2x2 COLORFUL GRID
                        Text(
                            if (lang == "EN") "Sanctions" else "Sanciones",
                            color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { StaffActionRow("Kickear", Color(0xFFFFB300), selectedAction == "KICK") { selectedAction = "KICK" } }
                            Box(Modifier.weight(1f)) { StaffActionRow("Suspender", Color(0xFFFF7043), selectedAction == "SUSPEND") { selectedAction = "SUSPEND" } }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) {
                                StaffActionRow(
                                    if (selectedPlayer.isBanned) "Desbanear" else "Bannear",
                                    SharkRuby,
                                    selectedAction == "BAN" || selectedAction == "UNBAN"
                                ) { selectedAction = if (selectedPlayer.isBanned) "UNBAN" else "BAN" }
                            }
                            Box(Modifier.weight(1f)) { StaffActionRow("Silenciar", Color(0xFFBA68C8), selectedAction == "MUTE") { selectedAction = "MUTE" } }
                        }

                        CompactField(
                            reasonText, { reasonText = it },
                            if (selectedAction == "SET_TAG") "Nuevo @tag (ej: GM)"
                            else if (lang == "EN") "Reason / Tag (optional)" else "Motivo / Tag (opcional)"
                        )

                        GlossyMenuButton(
                            text = if (lang == "EN") "CONFIRM ACTION" else "CONFIRMAR ACCIÓN",
                            icon = Icons.Rounded.CheckCircle,
                            topColor = themeConfig.buttonColor, bottomColor = themeConfig.buttonColor.copy(alpha = 0.6f),
                            borderColor = Color(0xFFA8FFD0),
                            height = 42.dp, fontSize = 11.5.sp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "creator_confirm_action",
                            onClick = {
                                val needsMoney = selectedAction in setOf("GIVE_MONEY", "TAKE_MONEY", "GIVE_GEMS", "TAKE_GEMS")
                                val needsLevel = selectedAction in setOf("GIVE_LEVEL", "TAKE_LEVEL")
                                val parsedAmt = when {
                                    needsMoney -> moneyAmount.trim().toLongOrNull()
                                    needsLevel -> levelAmount.trim().toLongOrNull()
                                    else -> 0L
                                }
                                if ((needsMoney || needsLevel) && (parsedAmt == null || parsedAmt <= 0L || parsedAmt > 999_999_999L)) {
                                    val err = "Error: ingresa una cantidad válida positiva (sin negativos ni vacío)."
                                    localActionFeedback = err to true
                                    android.util.Log.e("OwnerPanel", "Invalid amount for $selectedAction: '${if (needsLevel) levelAmount else moneyAmount}'")
                                    return@GlossyMenuButton
                                }
                                if (needsLevel && (parsedAmt ?: 0L) > 500L) {
                                    localActionFeedback = "Error: cambio de nivel máximo por acción es 500." to true
                                    return@GlossyMenuButton
                                }
                                val amt = (parsedAmt ?: 0L).toInt()
                                val cloudUid = selectedEntry?.cloudUid
                                android.util.Log.i("OwnerPanel", "OWNER executing $selectedAction amt=$amt target=${selectedPlayer.displayName} uid=${cloudUid ?: "local:${selectedPlayer.id}"} reason='$reasonText'")
                                if (!cloudUid.isNullOrBlank()) {
                                    onCloudStaffAction(cloudUid, selectedAction, amt, reasonText)
                                } else {
                                    onStaffAction(selectedPlayer.id, selectedAction, amt, reasonText)
                                }
                                localActionFeedback = "Acción completada: $selectedAction ($amt) → ${selectedPlayer.displayName}" to false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffActionRow(label: String, accent: Color, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) accent.copy(alpha = 0.28f) else Color(0xFF062138))
            .border(1.4.dp, if (active) accent else accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(label, color = if (active) Color.White else accent, fontFamily = SharkHeadingFont, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CompactField(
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
            .background(Color(0xFF02111F))
            .border(1.dp, Color(0x6638C8FF), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                innerTextField()
            }
        }
    )
}

private fun Modifier.verticalScrollbar(
    scrollState: ScrollState,
    thumbColor: Color = SharkCyan,
    trackColor: Color = Color(0x33FFFFFF)
): Modifier = drawWithContent {
    drawContent()
    val maxScroll = scrollState.maxValue
    if (maxScroll > 0) {
        val barWidth = 4.dp.toPx()
        val endMargin = 3.dp.toPx()
        val verticalMargin = 8.dp.toPx()
        val trackHeight = (size.height - verticalMargin * 2f).coerceAtLeast(0f)
        val totalContentHeight = trackHeight + maxScroll
        val thumbHeight = (trackHeight * (trackHeight / totalContentHeight)).coerceAtLeast(28.dp.toPx()).coerceAtMost(trackHeight)
        val scrollFraction = (scrollState.value.toFloat() / maxScroll.toFloat()).coerceIn(0f, 1f)
        val thumbOffsetY = verticalMargin + (trackHeight - thumbHeight) * scrollFraction
        val x = size.width - barWidth - endMargin
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(x, verticalMargin),
            size = Size(barWidth, trackHeight),
            cornerRadius = corner
        )
        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(x, thumbOffsetY),
            size = Size(barWidth, thumbHeight),
            cornerRadius = corner
        )
    }
}

