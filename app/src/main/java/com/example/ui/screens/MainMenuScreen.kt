package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Science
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.SettingsEntity
import com.example.game.SharkRenderer.drawShark
import com.example.game.TrailRenderer
import com.example.game.TrailRenderer.drawTrailWake
import com.example.game.rememberSharkSprites
import com.example.ui.components.AmbientBubblesOverlay
import com.example.ui.components.AnimatedRoleTagBadge
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GlossyMenuButton
import com.example.ui.theme.GlassPanelBg
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SharkAmber
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkGoldDark
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.SharkPurpleDark
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun MainMenuScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    onPlay: (GameMode) -> Unit,
    onOpenShop: () -> Unit,
    onOpenSharks: () -> Unit,
    onOpenMaps: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenRanked: () -> Unit,
    onOpenCodes: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCreatorPanel: () -> Unit,
    onOpenStaffPanel: () -> Unit = {},
    onOpenGmPanel: () -> Unit = {},
    onOpenAuth: () -> Unit,
    onOpenLab: () -> Unit = {},
    onOpenClan: () -> Unit = {},
    onUpdateDisplayName: (String) -> Unit,
    onUpdateCountry: (String) -> Unit = {},
    onSaveBanner: (String, String) -> Unit = { _, _ -> },
    profilePhotoUri: String = "",
    onSaveProfilePhoto: (String) -> Unit = {},
    onSelectOrBuyRankTitle: (String) -> Unit = {},
    onClaimStreak: () -> Unit = {},
    statusMessage: String? = null,
    connectedEmail: String? = null,
    onSignOut: () -> Unit = {},
    availableUpdate: com.example.firebase.CloudAppUpdate? = null,
    onDismissUpdate: () -> Unit = {},
    staffConfig: com.example.game.StaffModeConfig = com.example.game.StaffModeConfig(),
    onSaveStaffConfig: (com.example.game.StaffModeConfig) -> Unit = {},
    selfUid: String? = null,
    cloudFriendRequests: List<com.example.firebase.CloudFriendRequest> = emptyList(),
    cloudUsers: List<com.example.firebase.CloudUserProfile> = emptyList(),
    cloudLeaderboard: List<com.example.firebase.CloudLeaderboardEntry> = emptyList(),
    globalChat: List<com.example.data.ChatMessageEntity> = emptyList(),
    allAccounts: List<AccountEntity> = emptyList(),
    onSendFriendRequest: (friendKey: String, friendName: String) -> Unit = { _, _ -> },
    onRespondFriendRequest: (reqId: String, accept: Boolean) -> Unit = { _, _ -> },
    onCancelOrRemoveFriend: (reqId: String, friendKey: String, friendName: String) -> Unit = { _, _, _ -> },
    onSendChat: (String) -> Unit = {},
    onViewProfile: (account: AccountEntity, friendKey: String, maskedEmail: String?) -> Unit = { _, _, _ -> },
    myClan: com.example.data.ClanInfo? = null
) {
    val lang = settings.language
    val context = LocalContext.current
    val infinite = rememberInfiniteTransition(label = "menu_anim")
    val sharkSprites = rememberSharkSprites()
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (20f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(40000, easing = LinearEasing), RepeatMode.Restart),
        label = "time"
    )
    var showModeDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showLevelModal by remember { mutableStateOf(false) }
    var showStreakDialog by remember { mutableStateOf(false) }
    var showStaffModal by remember { mutableStateOf(false) }
    var showFriendsPanel by remember { mutableStateOf(false) }
    val pendingIncomingCount = remember(cloudFriendRequests, selfUid) {
        cloudFriendRequests.count { it.status == "PENDING" && !selfUid.isNullOrBlank() && it.toUid == selfUid }
    }
    val streakReady = (account.lastStreakClaimAt == 0L) ||
        (System.currentTimeMillis() >= account.lastStreakClaimAt + GameCatalog.STREAK_COOLDOWN_MS)

    val activeShark = GameCatalog.sharkById(account.selectedSharkId)
    val server = GameCatalog.serverById(settings.activeServerId)
    val league = GameCatalog.leagueForMmr(account.rankedMmr)
    val xpNeeded = GameCatalog.xpForLevel(account.level)
    val xpProgress = (account.xp.toFloat() / xpNeeded).coerceIn(0f, 1f)
    val isStaff = com.example.ui.components.isPrivilegedRole(account.role)
    val isCreator = com.example.data.isOwnerRole(account.role)
    val isStaffOnly = com.example.data.isStaffOrHigher(account.role) && !isCreator
    val isGmOnly = com.example.data.isGmOrHigher(account.role) && !isCreator

    val notifPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ -> }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            !com.example.updates.UpdateNotificationManager.hasPermission(context)
        ) {
            runCatching {
                notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // User's Shark Online Menu Background Artwork
        Image(
            painter = painterResource(id = R.drawable.bg_menu_shark),
            contentDescription = "Shark Online Menu Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle oceanic scrim so crisp live UI controls read cleanly over mockup artwork
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0x55011226),
                        0.52f to Color(0x66011226),
                        0.72f to Color(0xD802182E),
                        1f to Color(0xEE02162A)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x8801152A),
                        0.28f to Color.Transparent,
                        0.76f to Color(0x55010E1C),
                        1f to Color(0xCC010E1C)
                    )
                )
        )

        // Floating animated bubbles
        AmbientBubblesOverlay(timeSec = animTime)

        // Live animated equipped shark swimming softly in left-center hero space
        Box(
            modifier = Modifier
                .fillMaxWidth(0.62f)
                .fillMaxHeight(0.7f)
                .align(Alignment.CenterStart)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val bob = sin(animTime * 1.4f) * 14f
                // God sharks look compact/small in the lobby, massive inside the match!
                val lobbyScaleFactor = if (activeShark.isGod) 0.56f else (0.85f + activeShark.scale * 0.18f)
                val lobbyCenter = Offset(size.width * 0.48f, size.height * 0.64f + bob)
                val lobbyAngle = sin(animTime * 0.9f) * 0.05f
                val lobbyScale = (size.minDimension / 245f).coerceIn(0.85f, 1.55f) * lobbyScaleFactor
                val tailOffset = 78f * lobbyScale
                val tailPos = Offset(
                    lobbyCenter.x - kotlin.math.cos(lobbyAngle) * tailOffset,
                    lobbyCenter.y - kotlin.math.sin(lobbyAngle) * tailOffset
                )
                drawTrailWake(
                    trailId = account.selectedTrailId,
                    tailPos = tailPos,
                    swimAngleRad = lobbyAngle,
                    timeSec = animTime,
                    scale = lobbyScale.coerceIn(0.75f, 1.3f),
                    isLobby = true
                )
                drawShark(
                    spec = activeShark,
                    sprites = sharkSprites,
                    skinId = account.selectedSkinId,
                    decorId = account.selectedDecorId,
                    center = lobbyCenter,
                    angleRad = lobbyAngle,
                    scale = lobbyScale,
                    swimPhase = animTime * 3.8f,
                    biteAmount = 0.12f + (sin(animTime * 2.2f) * 0.08f).coerceAtLeast(0f),
                    mutationId = account.selectedMutationId
                )
            }
        }

        // MAIN HUD OVERLAY
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Utility Icons + Account Pill
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GlassPanelBg)
                            .border(1.5.dp, GlassPanelBorder, CircleShape)
                            .testTag("btn_settings")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextPrimary)
                    }
                    // Friends button with green incoming request count badge
                    Box(modifier = Modifier.size(48.dp)) {
                        IconButton(
                            onClick = { showFriendsPanel = !showFriendsPanel },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (showFriendsPanel) Color(0xFF0A4B75) else GlassPanelBg)
                                .border(1.5.dp, if (showFriendsPanel) SharkCyan else GlassPanelBorder, CircleShape)
                                .testTag("btn_friends")
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = "Amigos", tint = Color.White)
                        }
                        if (pendingIncomingCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(19.dp)
                                    .clip(CircleShape)
                                    .background(SharkEmerald)
                                    .border(1.5.dp, Color(0xFF021426), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$pendingIncomingCount",
                                    color = Color(0xFF011B0C),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    // Compact neon CLAN button (matching Settings & Friends circular icon style)
                    IconButton(
                        onClick = onOpenClan,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xCC1B2259), Color(0xCC071636))))
                            .border(
                                1.6.dp,
                                Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFB44CFF))),
                                CircleShape
                            )
                            .testTag("menu_clan")
                    ) {
                        com.example.ui.components.ClanLogoButtonIcon(
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    // Discord Community Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF5865F2))
                            .border(1.5.dp, Color(0xFFB6BEFF), RoundedCornerShape(24.dp))
                            .clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/duGkKZcfm"))
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp)
                            .testTag("btn_discord")
                    ) {
                        Icon(Icons.Rounded.Forum, contentDescription = "Join Discord", tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("DISCORD", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.sp)
                    }
                    // Account pill (single clean @TAG aligned side-by-side with display name)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GlassPanelBg)
                            .border(1.5.dp, if (isStaff) SharkGold else GlassPanelBorder, RoundedCornerShape(24.dp))
                            .clickable { showProfileDialog = true }
                            .padding(horizontal = 12.dp)
                            .testTag("btn_account")
                    ) {
                        if (profilePhotoUri.isNotBlank() && java.io.File(profilePhotoUri).exists()) {
                            com.example.ui.components.LocalCustomImageView(
                                path = profilePhotoUri,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .border(1.2.dp, if (isStaff) SharkGold else SharkCyan, CircleShape)
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = "Account",
                                tint = if (isStaff) SharkGold else SharkCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            account.displayName.ifBlank { account.username },
                            color = TextPrimary,
                            fontFamily = SharkHeadingFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        AnimatedRoleTagBadge(role = account.role, customTag = account.customTag, compact = true)
                    }
                }

                // Right Currencies + Creator Panel badge
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyPill(value = account.coins, isGems = false, onAddClick = onOpenShop)
                    CurrencyPill(value = account.gems, isGems = true, onAddClick = onOpenShop)
                }
            }

            // MIDDLE ROW: Title on left + Iconic Vertical Action Stack on right (matching Menu_8e305452.jpg!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hero Logo Title + Equipped Shark tag OR Floating Friends/Chat Panel
                if (showFriendsPanel) {
                    com.example.ui.components.FriendsChatPanel(
                        account = account,
                        lang = lang,
                        selfUid = selfUid,
                        cloudFriendRequests = cloudFriendRequests,
                        cloudUsers = cloudUsers,
                        cloudLeaderboard = cloudLeaderboard,
                        globalChat = globalChat,
                        localAccounts = allAccounts,
                        statusMessage = statusMessage,
                        onSendFriendRequest = onSendFriendRequest,
                        onRespondFriendRequest = onRespondFriendRequest,
                        onCancelOrRemoveFriend = onCancelOrRemoveFriend,
                        onSendChat = onSendChat,
                        onInviteFriend = {
                            showFriendsPanel = false
                            onOpenServers()
                        },
                        onViewProfile = onViewProfile,
                        onClose = { showFriendsPanel = false },
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(start = 2.dp, top = 4.dp, bottom = 4.dp)
                    )
                } else Column(
                    modifier = Modifier
                        .align(Alignment.Top)
                        .padding(start = 10.dp, top = 8.dp),
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        text = "SHARK",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 48.sp,
                        lineHeight = 44.sp
                    )
                    Text(
                        text = "ONLINE",
                        color = SharkCyan,
                        fontFamily = SharkDisplayFont,
                        fontSize = 26.sp,
                        letterSpacing = 4.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = (if (activeShark.isGod) "⚡ DIOS " else "") + "${if (lang == "EN") activeShark.nameEn else activeShark.nameEs}  •  ${if (lang == "EN") league.nameEn else league.nameEs}",
                        color = if (activeShark.isGod) Color(0xFFFFEA00) else SharkGold,
                        fontFamily = SharkHeadingFont,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (activeShark.isGod) Color(0xCC3B0A59) else GlassPanelBg)
                            .border(1.dp, if (activeShark.isGod) Color(0xFFFFEA00) else SharkGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                    val activeTrail = GameCatalog.trails.find { it.id == account.selectedTrailId } ?: GameCatalog.trails.first()
                    val tColor = TrailRenderer.rarityColor(activeTrail.rarity)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${activeTrail.previewEmoji} ${if (lang == "EN") "TRAIL" else "ESTELA"}: ${if (lang == "EN") activeTrail.nameEn else activeTrail.nameEs} (${activeTrail.rarity})",
                        color = tColor,
                        fontFamily = SharkHeadingFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xBB03192C))
                            .border(1.dp, tColor.copy(alpha = 0.7f), RoundedCornerShape(9.dp))
                            .clickable(onClick = onOpenShop)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(5.dp))
                    // Prominent 7-Day Streak quick access chip (works offline & online!)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (streakReady) Color(0xDD0A4D2E) else Color(0xBB052642))
                            .border(1.4.dp, if (streakReady) SharkGold else SharkCyan.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .clickable { showStreakDialog = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("hero_streak_chip")
                    ) {
                        Icon(
                            Icons.Rounded.CardGiftcard,
                            contentDescription = "7-Day Streak",
                            tint = if (streakReady) SharkGold else SharkCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (streakReady) {
                                if (lang == "EN") "7D STREAK • READY!" else "RACHA 7D • ¡LISTA!"
                            } else {
                                if (lang == "EN") "7D STREAK • DAY ${account.streakDay}/7" else "RACHA 7D • DÍA ${account.streakDay}/7"
                            },
                            color = if (streakReady) SharkGold else Color.White,
                            fontFamily = SharkHeadingFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right Compact 2x3 Glossy Action Grid — all 6 buttons including LABORATORIO always fit with 48dp targets
                Column(
                    modifier = Modifier.width(304.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlossyMenuButton(
                            text = if (lang == "EN") "SHOP" else "TIENDA",
                            icon = Icons.Rounded.ShoppingCart,
                            topColor = SharkPurple,
                            bottomColor = SharkPurpleDark,
                            height = 48.dp,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_shop",
                            onClick = onOpenShop
                        )
                        GlossyMenuButton(
                            text = if (lang == "EN") "PLAY" else "JUGAR",
                            icon = Icons.Rounded.PlayArrow,
                            topColor = SharkEmerald,
                            bottomColor = SharkEmeraldDark,
                            borderColor = Color(0xFFA5FFBD),
                            height = 48.dp,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1.18f),
                            testTag = "menu_play",
                            onClick = { showModeDialog = true }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlossyMenuButton(
                            text = if (lang == "EN") "MAPS" else "MAPAS",
                            icon = Icons.Rounded.Map,
                            topColor = SharkCyan,
                            bottomColor = SharkCyanDark,
                            height = 48.dp,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_maps",
                            onClick = onOpenMaps
                        )
                        GlossyMenuButton(
                            text = if (lang == "EN") "SERVERS" else "SERVIDORES",
                            icon = Icons.Rounded.Dns,
                            topColor = Color(0xFF00B8D4),
                            bottomColor = Color(0xFF005C73),
                            height = 48.dp,
                            fontSize = 11.5.sp,
                            modifier = Modifier.weight(1.18f),
                            testTag = "menu_servers",
                            onClick = onOpenServers
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlossyMenuButton(
                            text = if (lang == "EN") "RANKED" else "RANGOS",
                            icon = Icons.Rounded.EmojiEvents,
                            topColor = SharkGold,
                            bottomColor = SharkGoldDark,
                            height = 48.dp,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_ranked",
                            onClick = onOpenRanked
                        )
                        GlossyMenuButton(
                            text = if (lang == "EN") "LAB" else "LABORATORIO",
                            icon = Icons.Rounded.Science,
                            topColor = Color(0xFF00B8D4),
                            bottomColor = Color(0xFF004D73),
                            borderColor = Color(0xFF84FFFF),
                            height = 48.dp,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1.18f),
                            testTag = "menu_lab",
                            onClick = onOpenLab
                        )
                    }
                }
            }

            // BOTTOM BAR: Level/XP Bar left + Creator Panel + Codes right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Level & XP Progress Bar (compact so all right-side buttons always fit!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPanelBg)
                        .border(1.5.dp, GlassPanelBorder, RoundedCornerShape(16.dp))
                        .clickable { showLevelModal = true }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("menu_level_badge")
                ) {
                    com.example.ui.components.FlameLevelBadge(
                        level = account.level,
                        isCreator = account.role.equals("CREADOR", ignoreCase = true),
                        size = 38.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "${if (lang == "EN") "LV" else "NV"} ${account.level} • ${account.xp}/$xpNeeded XP",
                            color = TextPrimary, fontFamily = SharkHeadingFont, fontSize = 10.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(126.dp)
                                .height(9.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFF0A1D2F))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpProgress)
                                    .height(9.dp)
                                    .background(Brush.horizontalGradient(listOf(SharkCyan, Color(0xFF76FF03))))
                            )
                        }
                    }
                }

                // Bottom-Right: For Staff/GM/Creador show CREADOR + MODO STAFF (ON/OFF) + compact CANJEAR
                Row(
                    modifier = Modifier.weight(1f).padding(start = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isStaff) {
                        when {
                            isCreator -> GlossyMenuButton(
                                text = if (lang == "EN") "CREATOR" else "CREADOR",
                                icon = Icons.Rounded.AdminPanelSettings,
                                topColor = Color(0xFFE5192B),
                                bottomColor = Color(0xFF6B0912),
                                borderColor = SharkGold,
                                height = 48.dp,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(0.95f),
                                testTag = "menu_creator",
                                onClick = onOpenCreatorPanel
                            )
                            isStaffOnly -> GlossyMenuButton(
                                text = "STAFF",
                                icon = Icons.Rounded.Shield,
                                topColor = Color(0xFF9C27B0),
                                bottomColor = Color(0xFF3E0A5E),
                                borderColor = SharkGold,
                                height = 48.dp,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(0.95f),
                                testTag = "menu_staff_panel",
                                onClick = onOpenStaffPanel
                            )
                            isGmOnly -> GlossyMenuButton(
                                text = "GM",
                                icon = Icons.Rounded.Shield,
                                topColor = Color(0xFF00B8D4),
                                bottomColor = Color(0xFF024E78),
                                borderColor = SharkCyan,
                                height = 48.dp,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(0.95f),
                                testTag = "menu_gm_panel",
                                onClick = onOpenGmPanel
                            )
                        }
                        // Glowing Crimson MODO STAFF button with ON/OFF badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .weight(1.35f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xF05E0B18), Color(0xF02B040B), Color(0xF05E0B18))
                                    )
                                )
                                .border(
                                    2.dp,
                                    Brush.horizontalGradient(listOf(Color(0xFFFF4D5E), Color(0xFFFFB2B8), Color(0xFFFF4D5E))),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { showStaffModal = true }
                                .padding(horizontal = 10.dp)
                                .testTag("menu_staff_mode")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.Shield,
                                    contentDescription = "Staff Mode",
                                    tint = Color(0xFFFF8A80),
                                    modifier = Modifier.size(19.dp)
                                )
                                Column {
                                    Text(
                                        if (lang == "EN") "STAFF MODE" else "MODO STAFF",
                                        color = Color.White,
                                        fontFamily = SharkDisplayFont,
                                        fontSize = 11.sp,
                                        lineHeight = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "Solo GM / Staff / Creador",
                                        color = Color(0xFFFFCDD2),
                                        fontSize = 7.sp,
                                        lineHeight = 8.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(Color(0xBB021222))
                                    .border(
                                        1.2.dp,
                                        if (staffConfig.isAnyActive) SharkEmerald else Color(0xAA90A4AE),
                                        RoundedCornerShape(7.dp)
                                    )
                                    .padding(horizontal = 5.dp, vertical = 2.5.dp)
                            ) {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (staffConfig.isAnyActive) SharkEmerald else Color(0xFF90A4AE))
                                )
                                Text(
                                    if (staffConfig.isAnyActive) "ON" else "OFF",
                                    color = if (staffConfig.isAnyActive) SharkEmerald else Color(0xFFECEFF1),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        GlossyMenuButton(
                            text = if (lang == "EN") "REDEEM" else "CANJEAR",
                            icon = Icons.Rounded.CardGiftcard,
                            topColor = Color(0xFF21C8FF),
                            bottomColor = Color(0xFF0085C7),
                            borderColor = Color(0xFFA8F1FF),
                            height = 46.dp,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(0.85f),
                            testTag = "menu_codes",
                            onClick = onOpenCodes
                        )
                    } else {
                        GlossyMenuButton(
                            text = if (lang == "EN") "REDEEM" else "CANJEAR",
                            icon = Icons.Rounded.CardGiftcard,
                            topColor = Color(0xFF21C8FF),
                            bottomColor = Color(0xFF0085C7),
                            borderColor = Color(0xFFA8F1FF),
                            height = 46.dp,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_codes",
                            onClick = onOpenCodes
                        )
                    }
                }
            }
        }

        // GAME MODE SELECTOR MODAL
        if (showModeDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB010B17))
                    .clickable { showModeDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(420.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF0A3256), Color(0xFF041729))))
                        .border(2.dp, SharkCyan, RoundedCornerShape(22.dp))
                        .clickable(enabled = false) {}
                        .padding(22.dp)
                ) {
                    Text(
                        if (lang == "EN") "SELECT GAME MODE" else "ELIGE MODO DE JUEGO",
                        color = Color.White, fontFamily = SharkDisplayFont, fontSize = 22.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    GlossyMenuButton(
                        text = if (lang == "EN") "OFFLINE (VS BOTS)" else "OFFLINE (VS BOTS)",
                        topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                        modifier = Modifier.fillMaxWidth(), height = 50.dp, testTag = "mode_single",
                        onClick = { showModeDialog = false; onPlay(GameMode.SINGLE_PLAYER) }
                    )
                    Spacer(Modifier.height(10.dp))
                    GlossyMenuButton(
                        text = if (lang == "EN") "ONLINE • ${server.name} (REAL PLAYERS)" else "ONLINE • ${server.name} (SOLO REALES)",
                        topColor = SharkCyan, bottomColor = SharkCyanDark,
                        modifier = Modifier.fillMaxWidth(), height = 50.dp, testTag = "mode_multi",
                        onClick = { showModeDialog = false; onPlay(GameMode.MULTIPLAYER) }
                    )
                    Spacer(Modifier.height(10.dp))
                    GlossyMenuButton(
                        text = if (lang == "EN") "RANKED ONLINE • ${league.nameEn.uppercase()}" else "RANKED ONLINE • ${league.nameEs.uppercase()}",
                        topColor = SharkGold, bottomColor = SharkGoldDark,
                        modifier = Modifier.fillMaxWidth(), height = 50.dp, testTag = "mode_ranked",
                        onClick = { showModeDialog = false; onPlay(GameMode.RANKED) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (lang == "EN") "Tap outside to close" else "Toca fuera para cerrar",
                        color = TextSecondary, fontSize = 11.sp
                    )
                }
            }
        }
        // PROFILE / RENAME / BANNER MODAL
        if (showProfileDialog) {
            com.example.ui.components.ProfileModal(
                account = account,
                lang = lang,
                connectedEmail = connectedEmail,
                feedbackMessage = statusMessage,
                onSaveDisplayName = onUpdateDisplayName,
                onSaveCountry = onUpdateCountry,
                onSaveBanner = onSaveBanner,
                profilePhotoUri = profilePhotoUri,
                onSaveProfilePhoto = onSaveProfilePhoto,
                onSelectOrBuyRankTitle = onSelectOrBuyRankTitle,
                onSwitchId = onOpenAuth,
                onSignOut = onSignOut,
                onOpenSharks = onOpenSharks,
                clan = myClan,
                onDismiss = { showProfileDialog = false }
            )
        }
        // 7-DAY STREAK REWARD MODAL
        if (showStreakDialog) {
            com.example.ui.components.StreakRewardModal(
                account = account,
                lang = lang,
                feedback = statusMessage,
                onClaim = onClaimStreak,
                onDismiss = { showStreakDialog = false }
            )
        }
        // IN-APP UPDATE AVAILABLE MODAL
        if (availableUpdate != null) {
            com.example.ui.components.UpdateAvailableModal(
                update = availableUpdate,
                lang = lang,
                onDismiss = onDismissUpdate
            )
        }
        // STAFF / GM / CREATOR MODE MODAL
        if (showStaffModal && isStaff) {
            com.example.ui.components.StaffModeModal(
                config = staffConfig,
                lang = lang,
                inGame = false,
                onSaveConfig = onSaveStaffConfig,
                onDismiss = { showStaffModal = false }
            )
        }
        // NEON LEVEL & XP PROGRESS MODAL
        if (showLevelModal) {
            com.example.ui.components.LevelProgressModal(
                account = account,
                lang = lang,
                onDismiss = { showLevelModal = false }
            )
        }
    }
}
