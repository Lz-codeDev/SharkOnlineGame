package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.ChatMessageEntity
import com.example.data.CodeClaimRecord
import com.example.data.CreatorEventRecord
import com.example.data.CurrencyPackKind
import com.example.data.GameCatalog
import com.example.data.GmEventProposal
import com.example.data.GovernancePrefs
import com.example.data.ModHistoryRecord
import com.example.data.PanelThemeConfig
import com.example.data.PromoCodeEntity
import com.example.data.ReportEntity
import com.example.data.SettingsEntity
import com.example.data.StorePurchaseRecord
import com.example.data.defaultPanelTheme
import com.example.data.isOwnerRole
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudUserProfile
import com.example.firebase.isCloudPresenceOnline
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
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class CreatorNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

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
    cloudUsers: List<CloudUserProfile> = emptyList(),
    cloudLeaderboard: List<CloudLeaderboardEntry> = emptyList(),
    onCloudStaffAction: (targetUid: String, action: String, amount: Int, reason: String) -> Unit = { _, _, _, _ -> },
    onViewProfile: (account: AccountEntity, friendKey: String, maskedEmail: String?) -> Unit = { _, _, _ -> },
    themeConfig: PanelThemeConfig = defaultPanelTheme("OWNER"),
    gemPromoActive: Boolean = false,
    purchases: List<StorePurchaseRecord> = emptyList(),
    gmEvents: List<GmEventProposal> = emptyList(),
    modHistory: List<ModHistoryRecord> = emptyList(),
    onUpdateTheme: (PanelThemeConfig) -> Unit = {},
    onResetTheme: () -> Unit = {},
    onToggleGemPromo24h: (Boolean) -> Unit = {},
    onRefundPurchase: (String) -> Unit = {},
    onApproveOrRejectEvent: (String, Boolean) -> Unit = { _, _ -> },
    onClearModHistory: () -> Unit = {},
    coOwnerCurrencyAllowed: Boolean = false,
    onToggleCoOwnerCurrency: (Boolean) -> Unit = {},
    selfUid: String? = null,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isOwner = isOwnerRole(currentAccount.role)
    val server = GameCatalog.serverById(settings.activeServerId)
    val govPrefs = remember(context) { GovernancePrefs(context) }

    var localActionFeedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var activeTab by remember { mutableStateOf("PLAYERS") } // PLAYERS, REWARDS, EVENTS, STATS, REPORTS, CODES, SERVER
    var rewardTargetKey by remember { mutableStateOf("") }

    var creatorEvents by remember { mutableStateOf(govPrefs.loadCreatorEvents()) }
    var codeClaims by remember { mutableStateOf(govPrefs.loadCodeClaims()) }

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
                            Color(0xEE021120)
                        )
                    )
                )
        )

        if (!isOwner) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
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
                        if (lang == "EN") "CREATOR PANEL" else "PANEL PRIVADO DE CREADOR",
                        color = Color.White, fontFamily = SharkDisplayFont, fontSize = 20.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (lang == "EN") "Private access for the Creator (OWNER) only."
                        else "Acceso privado exclusivo para el Creador (OWNER).",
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

        val knownNpcBots = remember {
            setOf(
                "xx_destructor_xx", "shadowjaws", "lareinadelmar",
                "marina_22", "elpaco", "alexshark", "tiburonking",
                "sharkonline", "abismal_99", "neptuno_pro"
            )
        }

        // Merge Cloud Firestore users + Leaderboard + local accounts
        val unifiedPlayers = remember(accounts, cloudUsers, cloudLeaderboard, currentAccount, selfUid) {
            val list = mutableListOf<CreatorMergedPlayer>()
            val seenNames = mutableSetOf<String>()
            val selfNameLower = currentAccount.displayName.ifBlank { currentAccount.username }.lowercase()

            cloudUsers.forEach { cu ->
                val uid = cu.userId.ifBlank { cu.id }
                if (uid.isBlank()) return@forEach
                val disp = cu.displayName.ifBlank { "Jugador" }
                if (disp.lowercase() in knownNpcBots) return@forEach
                val isSelf = if (!selfUid.isNullOrBlank()) {
                    uid == selfUid
                } else {
                    disp.equals(selfNameLower, ignoreCase = true)
                }
                val realOnline = isSelf || isCloudPresenceOnline(cu.status, cu.updatedAt)
                val realStatus = if (realOnline) "ONLINE" else "OFFLINE"
                seenNames.add(disp.lowercase())
                list.add(
                    CreatorMergedPlayer(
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
                val isSelf = if (!selfUid.isNullOrBlank()) {
                    uid == selfUid
                } else {
                    disp.equals(selfNameLower, ignoreCase = true)
                }
                val realOnline = isSelf || isCloudPresenceOnline(lb.status, lb.updatedAt)
                val realStatus = if (realOnline) "ONLINE" else "OFFLINE"
                seenNames.add(disp.lowercase())
                list.add(
                    CreatorMergedPlayer(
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
                    CreatorMergedPlayer(
                        key = "local:${currentAccount.id}",
                        cloudUid = null,
                        acc = currentAccount.copy(status = "ONLINE"),
                        hasCloud = false
                    )
                )
                seenNames.add(selfNameLower)
            }
            accounts.forEach { a ->
                val keyName = a.displayName.ifBlank { a.username }.lowercase()
                if (keyName in seenNames) return@forEach
                seenNames.add(keyName)
                list.add(
                    CreatorMergedPlayer(
                        key = "local:${a.id}",
                        cloudUid = null,
                        acc = a.copy(status = if (a.id == currentAccount.id) "ONLINE" else "OFFLINE"),
                        hasCloud = false
                    )
                )
            }
            list
        }

        val pendingReportsCount = remember(reports) {
            reports.count { it.status.equals("ABIERTO", true) || it.status.equals("PENDIENTE", true) }
        }
        val onlineCount = remember(unifiedPlayers) {
            unifiedPlayers.count { it.acc.status == "ONLINE" && !it.acc.isBanned }
        }

        val navItems = remember(pendingReportsCount, lang) {
            listOf(
                CreatorNavItem("PLAYERS", if (lang == "EN") "PLAYERS" else "JUGADORES", Icons.Rounded.Group, SharkCyan),
                CreatorNavItem("ROLES", "ROLES", Icons.Rounded.VerifiedUser, Color(0xFFFFD54F)),
                CreatorNavItem("REWARDS", if (lang == "EN") "REWARDS" else "PREMIOS", Icons.Rounded.CardGiftcard, Color(0xFFB388FF)),
                CreatorNavItem("EVENTS", if (lang == "EN") "EVENTS" else "EVENTOS", Icons.Rounded.EmojiEvents, SharkGold),
                CreatorNavItem("STATS", "STATS", Icons.Rounded.BarChart, Color(0xFF00E5FF)),
                CreatorNavItem(
                    "REPORTS",
                    if (pendingReportsCount > 0) "REPORTES ($pendingReportsCount)" else "REPORTES",
                    Icons.Rounded.Flag,
                    SharkRuby
                ),
                CreatorNavItem("CODES", if (lang == "EN") "CODES" else "CÓDIGOS", Icons.Rounded.ConfirmationNumber, SharkEmerald),
                CreatorNavItem("SERVER", if (lang == "EN") "SERVER" else "SERVIDOR", Icons.Rounded.Dns, SharkAmber)
            )
        }

        val executeAction: (CreatorMergedPlayer, String, Int, String) -> Unit = { entry, action, amount, reason ->
            val p = entry.acc
            val cloudUid = entry.cloudUid
            android.util.Log.i("OwnerPanel", "OWNER executing $action amt=$amount target=${p.displayName} uid=${cloudUid ?: "local:${p.id}"} reason='$reason'")
            if (!cloudUid.isNullOrBlank()) {
                onCloudStaffAction(cloudUid, action, amount, reason)
            } else {
                onStaffAction(p.id, action, amount, reason)
            }
            localActionFeedback = "Acción completada: $action${if (amount > 0) " ($amount)" else ""} → ${p.displayName}" to false
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // ── TOP HEADER BAR ──────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    BackPillButton(text = if (lang == "EN") "MENU" else "MENÚ", onClick = onBack)
                    Icon(
                        Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = themeConfig.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            themeConfig.titleText.ifBlank { if (lang == "EN") "CREATOR PANEL" else "PANEL CREADOR" },
                            color = themeConfig.accentColor,
                            fontFamily = SharkDisplayFont,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${server.name} • $onlineCount ONLINE • ${if (isCloudConnected) "☁ CLOUD" else "LOCAL"}",
                            color = SharkEmerald,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val activeMsg = localActionFeedback?.first ?: statusMessage
                    val activeIsErr = localActionFeedback?.second ?: statusIsError
                    if (!activeMsg.isNullOrBlank()) {
                        Text(
                            activeMsg,
                            color = if (activeIsErr) SharkRuby else SharkEmerald,
                            fontFamily = SharkHeadingFont,
                            fontSize = 8.5.sp,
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
                    // +50% Gems 24h promo toggle
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (gemPromoActive) Color(0xFF7B1FA2) else Color(0xCC052338))
                            .border(
                                1.2.dp,
                                if (gemPromoActive) SharkGold else themeConfig.accentColor.copy(alpha = 0.55f),
                                RoundedCornerShape(9.dp)
                            )
                            .clickable {
                                onToggleGemPromo24h(!gemPromoActive)
                                localActionFeedback = (if (!gemPromoActive) "Oferta 24h +50% Gemas ACTIVADA" else "Oferta +50% Gemas desactivada") to false
                            }
                            .padding(horizontal = 8.dp)
                            .testTag("owner_toggle_gem_promo"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (gemPromoActive) "+50% GEM ON" else "+50% GEM 24H",
                            color = if (gemPromoActive) SharkGold else Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    GlossyMenuButton(
                        text = if (lang == "EN") "REDEEM" else "CANJEAR",
                        icon = Icons.Rounded.CardGiftcard,
                        topColor = SharkAmber,
                        bottomColor = Color(0xFFB34700),
                        borderColor = SharkGold,
                        height = 32.dp,
                        fontSize = 10.sp,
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

            // ── FUTURISTIC HORIZONTAL MODULE NAV BAR ───────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xD803172B))
                    .border(1.2.dp, themeConfig.accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val selected = activeTab == item.id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) {
                                    Brush.horizontalGradient(listOf(item.accent.copy(alpha = 0.35f), Color(0xFF0A3254)))
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0x99051F36), Color(0x9904182A)))
                                }
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) item.accent else Color(0x3338C8FF),
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { activeTab = item.id }
                            .padding(horizontal = 10.dp)
                            .testTag("creator_tab_${item.id.lowercase()}")
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            tint = if (selected) item.accent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            item.label,
                            color = if (selected) Color.White else TextSecondary,
                            fontFamily = SharkHeadingFont,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // ── ACTIVE MODULE CONTENT ──────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeTab) {
                    "PLAYERS" -> {
                        CreatorPlayersTableTab(
                            players = unifiedPlayers,
                            onViewProfile = { entry ->
                                onViewProfile(
                                    entry.acc,
                                    entry.cloudUid ?: "local:${entry.acc.id}",
                                    entry.acc.maskedEmail.ifBlank { null }
                                )
                            },
                            onSelectForRewards = { entry ->
                                rewardTargetKey = entry.key
                                activeTab = "REWARDS"
                            },
                            onFeedback = { msg, isErr -> localActionFeedback = msg to isErr }
                        )
                    }
                    "ROLES" -> {
                        CreatorRolesTab(
                            players = unifiedPlayers,
                            actorRole = currentAccount.role,
                            actorUid = selfUid,
                            actorUsername = currentAccount.username,
                            coOwnerCurrencyAllowed = coOwnerCurrencyAllowed,
                            initialSelectedKey = rewardTargetKey,
                            onToggleCoOwnerCurrency = onToggleCoOwnerCurrency,
                            onExecuteAction = executeAction,
                            onFeedback = { msg, isErr -> localActionFeedback = msg to isErr }
                        )
                    }
                    "REWARDS" -> {
                        CreatorRewardsTab(
                            players = unifiedPlayers,
                            initialSelectedKey = rewardTargetKey,
                            onExecuteAction = executeAction,
                            onViewProfile = { entry ->
                                onViewProfile(
                                    entry.acc,
                                    entry.cloudUid ?: "local:${entry.acc.id}",
                                    entry.acc.maskedEmail.ifBlank { null }
                                )
                            },
                            onFeedback = { msg, isErr -> localActionFeedback = msg to isErr }
                        )
                    }
                    "EVENTS" -> {
                        CreatorEventsTab(
                            events = creatorEvents,
                            gmEvents = gmEvents,
                            onToggleEvent = { eventId ->
                                val updated = creatorEvents.map {
                                    if (it.id == eventId) it.copy(isActive = !it.isActive) else it
                                }
                                creatorEvents = updated
                                govPrefs.saveCreatorEvents(updated)
                                val ev = updated.find { it.id == eventId }
                                if (ev != null) {
                                    localActionFeedback = "Evento '${ev.title}': ${if (ev.isActive) "ACTIVADO" else "FINALIZADO"}" to false
                                }
                            },
                            onCreateCustomEvent = { newEvent ->
                                val updated = listOf(newEvent) + creatorEvents
                                creatorEvents = updated
                                govPrefs.saveCreatorEvents(updated)
                                localActionFeedback = "Evento creado: ${newEvent.title}" to false
                            },
                            onApproveOrRejectGmEvent = { id, approve ->
                                onApproveOrRejectEvent(id, approve)
                                localActionFeedback = (if (approve) "Evento GM aprobado" else "Evento GM rechazado") to false
                            },
                            onFeedback = { msg, isErr -> localActionFeedback = msg to isErr }
                        )
                    }
                    "STATS" -> {
                        CreatorStatsTab(
                            players = unifiedPlayers,
                            pendingReportsCount = pendingReportsCount,
                            modHistory = modHistory,
                            onGoToReports = { activeTab = "REPORTS" },
                            onExportLogs = {
                                val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                                val text = buildString {
                                    appendLine("SHARK ONLINE — LOGS DE AUDITORÍA (${modHistory.size})")
                                    modHistory.take(40).forEach { m ->
                                        appendLine("[${fmt.format(Date(m.timestamp))}] ${m.actorRole} ${m.actorName} -> ${m.action} -> ${m.targetName} (${m.reason})")
                                    }
                                }
                                clipboard.setText(AnnotatedString(text))
                                localActionFeedback = "Logs copiados al portapapeles (${modHistory.size})" to false
                            }
                        )
                    }
                    "REPORTS" -> {
                        CreatorReportsTab(
                            reports = reports,
                            onResolve = { reportId ->
                                onResolveReport(reportId)
                                localActionFeedback = "Reporte #$reportId resuelto" to false
                            },
                            onQuickSanction = { targetName, action, reason ->
                                val match = unifiedPlayers.firstOrNull {
                                    it.acc.displayName.equals(targetName, true) ||
                                        it.acc.username.equals(targetName, true)
                                }
                                if (match != null) {
                                    executeAction(match, action, 0, reason)
                                } else {
                                    localActionFeedback = "Jugador '$targetName' no encontrado en la lista activa" to true
                                }
                            },
                            onFeedback = { msg, isErr -> localActionFeedback = msg to isErr }
                        )
                    }
                    "CODES" -> {
                        CreatorCodesTab(
                            promoCodes = promoCodes,
                            claimHistory = codeClaims,
                            isCloudConnected = isCloudConnected,
                            onCreateCode = { code, type, value, sharkId, maxUses, duration, desc, onlineMode ->
                                onCreateCode(code, type, value, sharkId, maxUses, duration, desc, onlineMode)
                                val record = CodeClaimRecord(
                                    id = "clm_${System.currentTimeMillis()}",
                                    code = code,
                                    playerName = "Creado por ${currentAccount.displayName.ifBlank { currentAccount.username }}",
                                    coins = if (type == "COINS") value else 0,
                                    gems = if (type == "GEMS") value else 0,
                                    vipLabel = if (type == "VIP") "VIP" else type,
                                    timestamp = System.currentTimeMillis(),
                                    verified = onlineMode
                                )
                                govPrefs.appendCodeClaim(record)
                                codeClaims = govPrefs.loadCodeClaims()
                            },
                            onDeleteCode = { code ->
                                onDeleteCode(code)
                                localActionFeedback = "Código eliminado: $code" to false
                            },
                            onFeedback = { msg, isErr -> localActionFeedback = msg to isErr }
                        )
                    }
                    "SERVER" -> {
                        CreatorServerExtrasTab(
                            lang = lang,
                            staffMessages = staffMessages,
                            purchases = purchases,
                            modHistory = modHistory,
                            themeConfig = themeConfig,
                            onBroadcastGlobal = onBroadcastGlobal,
                            onPublishUpdate = onPublishUpdate,
                            onRefundPurchase = { txId ->
                                onRefundPurchase(txId)
                                localActionFeedback = "Reembolso aplicado: $txId" to false
                            },
                            onClearModHistory = {
                                onClearModHistory()
                                localActionFeedback = "Historial limpiado (OWNER)" to false
                            },
                            onUpdateTheme = {
                                onUpdateTheme(it)
                                localActionFeedback = "Tema aplicado" to false
                            },
                            onResetTheme = {
                                onResetTheme()
                                localActionFeedback = "Tema restablecido" to false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatorServerExtrasTab(
    lang: String,
    staffMessages: List<ChatMessageEntity>,
    purchases: List<StorePurchaseRecord>,
    modHistory: List<ModHistoryRecord>,
    themeConfig: PanelThemeConfig,
    onBroadcastGlobal: (String) -> Unit,
    onPublishUpdate: (versionCode: Int, versionName: String, downloadUrl: String, notes: String) -> Unit,
    onRefundPurchase: (String) -> Unit,
    onClearModHistory: () -> Unit,
    onUpdateTheme: (PanelThemeConfig) -> Unit,
    onResetTheme: () -> Unit
) {
    var broadcastText by remember { mutableStateOf("") }
    var updVersionCode by remember { mutableStateOf("2") }
    var updVersionName by remember { mutableStateOf("1.1") }
    var updUrl by remember { mutableStateOf("") }
    var updNotes by remember { mutableStateOf("Nuevas mejoras, criaturas y correcciones.") }
    var subTab by remember { mutableStateOf("BROADCAST") } // BROADCAST, SERVERS, UPDATE, PURCHASES, HISTORY, THEME

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf(
                "BROADCAST" to "CHAT GLOBAL",
                "SERVERS" to "SERVIDORES",
                "UPDATE" to "ACTUALIZACIÓN",
                "PURCHASES" to "COMPRAS (${purchases.size})",
                "HISTORY" to "AUDITORÍA (${modHistory.size})",
                "THEME" to "TEMA"
            ).forEach { (id, label) ->
                val act = subTab == id
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (act) themeConfig.accentColor else Color(0xCC062138))
                        .border(1.dp, if (act) Color.White else Color(0x4438C8FF), RoundedCornerShape(8.dp))
                        .clickable { subTab = id }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (act) Color(0xFF021426) else Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(Color(0xE005233B), Color(0xEC021426))))
                .border(1.4.dp, GlassPanelBorder, RoundedCornerShape(14.dp))
                .padding(10.dp)
        ) {
            when (subTab) {
                "SERVERS" -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                    .padding(7.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    AnimatedRoleTagBadge(role = msg.senderRole, compact = true)
                                    Text(msg.senderName, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(msg.text, color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        CreatorInputField(
                            value = broadcastText,
                            onValueChange = { broadcastText = it },
                            placeholder = if (lang == "EN") "Global staff message..." else "Mensaje global...",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (broadcastText.isNotBlank()) {
                                    onBroadcastGlobal(broadcastText)
                                    broadcastText = ""
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(SharkGold)
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = "Broadcast", tint = Color(0xFF011322), modifier = Modifier.size(20.dp))
                        }
                    }
                }
                "UPDATE" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            if (lang == "EN") "PUBLISH GAME UPDATE ALERT" else "PUBLICAR AVISO DE ACTUALIZACIÓN",
                            color = SharkGold, fontSize = 10.5.sp, fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(0.7f)) {
                                Text("CODE (ej: 2)", color = TextSecondary, fontSize = 8.5.sp)
                                CreatorInputField(updVersionCode, { updVersionCode = it.filter { c -> c.isDigit() } }, "2", numericOnly = true)
                            }
                            Column(Modifier.weight(1f)) {
                                Text("VERSIÓN", color = TextSecondary, fontSize = 8.5.sp)
                                CreatorInputField(updVersionName, { updVersionName = it }, "1.1")
                            }
                        }
                        Text("ENLACE APK / GITHUB RELEASES", color = TextSecondary, fontSize = 8.5.sp)
                        CreatorInputField(updUrl, { updUrl = it }, "https://github.com/.../releases")
                        Text("NOVEDADES", color = TextSecondary, fontSize = 8.5.sp)
                        CreatorInputField(updNotes, { updNotes = it }, "Novedades de la versión...")
                        Spacer(Modifier.height(4.dp))
                        GlossyMenuButton(
                            text = if (lang == "EN") "PUBLISH UPDATE" else "ENVIAR ACTUALIZACIÓN",
                            icon = Icons.Rounded.Campaign,
                            topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                            height = 42.dp, fontSize = 11.sp,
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
                            val fmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
                            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(purchases, key = { it.txId }) { r ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF06253E))
                                            .border(1.dp, if (r.status == "REFUNDED") SharkRuby else SharkEmerald.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                "${r.buyerName} • ${formatNumber(r.deliveredAmount)} ${if (r.kind == CurrencyPackKind.GEMS) "Gemas" else "Coins"} ($${String.format(Locale.US, "%.2f", r.priceUsd)})",
                                                color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold
                                            )
                                            Text("${r.txId} • ${r.methodLabel} • ${fmt.format(Date(r.timestamp))}", color = TextSecondary, fontSize = 8.sp, maxLines = 1)
                                        }
                                        if (r.status == "COMPLETED") {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(SharkRuby)
                                                    .clickable { onRefundPurchase(r.txId) }
                                                    .padding(horizontal = 8.dp, vertical = 5.dp)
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
                "HISTORY" -> {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("LOGS AUDITORÍA (${modHistory.size})", color = themeConfig.accentColor, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                            Text(
                                "BORRAR",
                                color = SharkRuby,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF3A0C12))
                                    .clickable { onClearModHistory() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        val fmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(modHistory, key = { it.id }) { m ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF06253E))
                                        .padding(7.dp)
                                ) {
                                    Text("[${m.actorRole}] ${m.actorName} → ${m.action} → ${m.targetName}", color = SharkGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Text("${m.reason} • ${fmt.format(Date(m.timestamp))}", color = Color.White, fontSize = 8.2.sp)
                                }
                            }
                        }
                    }
                }
                "THEME" -> {
                    PanelCustomizerCard(
                        current = themeConfig,
                        roleLabel = "PANEL OWNER",
                        onApply = onUpdateTheme,
                        onReset = onResetTheme
                    )
                }
            }
        }
    }
}
