package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClanColorThemes
import com.example.data.ClanEmblem
import com.example.data.ClanInfo
import com.example.data.ClanJoinRequest
import com.example.data.ClanMember
import com.example.data.ClanPrivacy
import com.example.data.ClanRole
import com.example.data.ClanRoomConfig
import com.example.data.ClanRoomMode
import com.example.data.clanThemeById
import com.example.ui.components.AmbientBubblesOverlay
import com.example.ui.components.ClanEmblemShield
import com.example.ui.components.ClanNeonButton
import com.example.ui.components.LocalCustomImageView
import com.example.ui.components.copyCustomMediaToInternalStorage
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ClanScreen(
    lang: String,
    playerName: String,
    myClan: ClanInfo?,
    availableClans: List<ClanInfo> = emptyList(),
    joinRequests: List<ClanJoinRequest>,
    clanRooms: List<ClanRoomConfig>,
    statusMessage: String?,
    onCreateClan: (name: String, desc: String, emblem: ClanEmblem, themeId: String, bannerUri: String, photoUri: String) -> Unit,
    onJoinClan: (ClanInfo) -> Unit = {},
    onUpdateClan: (name: String, desc: String, emblem: ClanEmblem, themeId: String, bannerUri: String, photoUri: String) -> Unit,
    onUpdateClanMedia: (bannerUri: String?, photoUri: String?) -> Unit = { _, _ -> },
    onInviteMember: (name: String) -> Unit,
    onChangeRole: (memberId: String, newRole: ClanRole) -> Unit,
    onKickMember: (memberId: String) -> Unit,
    onRespondRequest: (reqId: String, accept: Boolean) -> Unit,
    onRespondAllRequests: (accept: Boolean) -> Unit,
    onCreateClanRoom: (ClanRoomConfig) -> Unit,
    onOpenClanWarLobby: () -> Unit,
    onSendWarChallenge: () -> Unit = onOpenClanWarLobby,
    incomingChallenges: List<com.example.data.ClanWarChallenge> = emptyList(),
    onAcceptChallenge: (com.example.data.ClanWarChallenge) -> Unit = {},
    onRejectChallenge: (String) -> Unit = {},
    onBack: () -> Unit
) {
    var noClanMode by remember { mutableStateOf("CREATE") } // CREATE | SEARCH
    var showMembersModal by remember { mutableStateOf(false) }
    var showRequestsModal by remember { mutableStateOf(false) }
    var showInviteModal by remember { mutableStateOf(false) }
    var showEditModal by remember { mutableStateOf(false) }
    var showRoomCreatorModal by remember { mutableStateOf(false) }
    var pendingKickMember by remember { mutableStateOf<ClanMember?>(null) }

    BackHandler {
        when {
            pendingKickMember != null -> pendingKickMember = null
            showRequestsModal -> showRequestsModal = false
            showMembersModal -> showMembersModal = false
            showInviteModal -> showInviteModal = false
            showEditModal -> showEditModal = false
            showRoomCreatorModal -> showRoomCreatorModal = false
            else -> onBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val bubbleTime by rememberInfiniteTransition(label = "clan_bubbles").animateFloat(
            initialValue = 0f,
            targetValue = 60f,
            animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
            label = "clan_bubble_t"
        )
        com.example.ui.components.OceanClanBackdrop(isArena = false, timeSec = bubbleTime)
        AmbientBubblesOverlay(timeSec = bubbleTime)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA062142))
                            .border(1.5.dp, SharkCyan, CircleShape)
                            .testTag("clan_back_button")
                    ) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF00D4FF), Color(0xFF0057A8))))
                                .border(1.5.dp, Color(0xFFB3F2FF), RoundedCornerShape(10.dp))
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                text = if (myClan == null) {
                                    if (noClanMode == "SEARCH") {
                                        if (lang == "EN") "SEARCH CLAN" else "BUSCAR CLAN"
                                    } else {
                                        if (lang == "EN") "CREATE CLAN" else "CREAR CLAN"
                                    }
                                } else {
                                    if (lang == "EN") "MY CLAN" else "MI CLAN"
                                },
                                color = Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = 20.sp
                            )
                            Text(
                                text = if (myClan == null) {
                                    if (noClanMode == "SEARCH") {
                                        if (lang == "EN") "FIND A CLAN BY NAME & JOIN" else "ENCUENTRA UN CLAN POR NOMBRE Y ÚNETE"
                                    } else {
                                        if (lang == "EN") "FOUND YOUR ALLIANCE IN SHARK ONLINE" else "FUNDA TU PROPIA ALIANZA EN SHARK ONLINE"
                                    }
                                } else {
                                    if (lang == "EN") "COMMAND CENTER • REAL PLAYERS" else "CENTRO DE MANDO • JUGADORES REALES"
                                },
                                color = Color(0xFF8BEFFF),
                                fontFamily = SharkHeadingFont,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (myClan == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        val isCreate = noClanMode == "CREATE"
                        ClanNeonButton(
                            text = if (lang == "EN") "CREATE CLAN" else "CREAR CLAN",
                            icon = Icons.Rounded.Add,
                            topColor = if (isCreate) Color(0xFF00E676) else Color(0xFF103A5C),
                            bottomColor = if (isCreate) Color(0xFF008F44) else Color(0xFF071E33),
                            borderColor = if (isCreate) Color(0xFFB3FFD8) else Color(0x557BE8FF),
                            height = 40.dp,
                            fontSize = 10.5.sp,
                            testTag = "clan_tab_create",
                            onClick = { noClanMode = "CREATE" }
                        )
                        ClanNeonButton(
                            text = if (lang == "EN") "SEARCH CLAN" else "BUSCAR CLAN",
                            icon = Icons.Rounded.Search,
                            topColor = if (!isCreate) Color(0xFF00D4FF) else Color(0xFF103A5C),
                            bottomColor = if (!isCreate) Color(0xFF0057A8) else Color(0xFF071E33),
                            borderColor = if (!isCreate) Color(0xFFC2F5FF) else Color(0x557BE8FF),
                            height = 40.dp,
                            fontSize = 10.5.sp,
                            testTag = "clan_tab_search",
                            onClick = { noClanMode = "SEARCH" }
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ClanNeonButton(
                            text = if (lang == "EN") "REQUESTS (${joinRequests.size})" else "SOLICITUDES (${joinRequests.size})",
                            icon = Icons.Rounded.PersonAdd,
                            topColor = if (joinRequests.isNotEmpty()) Color(0xFF00D4FF) else Color(0xFF155E88),
                            bottomColor = if (joinRequests.isNotEmpty()) Color(0xFF006BA8) else Color(0xFF0B2F4D),
                            borderColor = Color(0xFF7BE8FF),
                            height = 40.dp,
                            fontSize = 10.5.sp,
                            testTag = "clan_requests_btn",
                            onClick = { showRequestsModal = true }
                        )
                        ClanNeonButton(
                            text = if (lang == "EN") "CLAN WAR" else "GUERRA DE CLANES",
                            icon = Icons.Rounded.Shield,
                            topColor = Color(0xFFD53BFF),
                            bottomColor = Color(0xFF6A00C2),
                            borderColor = Color(0xFFF5B8FF),
                            height = 40.dp,
                            fontSize = 10.5.sp,
                            testTag = "clan_war_entry_btn",
                            onClick = onOpenClanWarLobby
                        )
                    }
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    statusMessage,
                    color = SharkEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // LIVE INCOMING CLAN WAR CHALLENGE BANNER ("@clan Quiere luchar contigo. Acepta / rechaza")
            incomingChallenges.firstOrNull()?.let { chal ->
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xEE082E63), Color(0xEE380E6B), Color(0xEE59086B))))
                        .border(2.dp, Brush.horizontalGradient(listOf(SharkCyan, SharkGold, Color(0xFFFF40FF))), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClanEmblemShield(
                        emblem = ClanEmblem.fromId(chal.fromEmblemId),
                        primary = clanThemeById(chal.fromThemeId).primary,
                        secondary = clanThemeById(chal.fromThemeId).secondary,
                        size = 38.dp
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            "⚔ @${chal.fromClanName} Quiere luchar contigo",
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Meta: ${chal.targetWins} vic. • Tiempo: ${chal.matchTimeSec / 60}:%02d • Líder: ${chal.fromLeaderName}".format(chal.matchTimeSec % 60),
                            color = Color(0xFFD6F6FF),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ClanNeonButton(
                        text = if (lang == "EN") "ACCEPT" else "ACEPTAR",
                        icon = Icons.Rounded.Check,
                        topColor = Color(0xFF00F07A),
                        bottomColor = Color(0xFF008F44),
                        borderColor = Color(0xFFC2FFE0),
                        height = 38.dp,
                        fontSize = 10.5.sp,
                        testTag = "clan_challenge_accept",
                        onClick = { onAcceptChallenge(chal) }
                    )
                    ClanNeonButton(
                        text = if (lang == "EN") "DECLINE" else "RECHAZAR",
                        icon = Icons.Rounded.Close,
                        topColor = Color(0xFFFF3B6B),
                        bottomColor = Color(0xFF9E0028),
                        borderColor = Color(0xFFFFB8C9),
                        height = 38.dp,
                        fontSize = 10.5.sp,
                        testTag = "clan_challenge_reject",
                        onClick = { onRejectChallenge(chal.id) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (myClan == null) {
                if (noClanMode == "SEARCH") {
                    SearchClanPanel(
                        lang = lang,
                        clans = availableClans,
                        onJoinClan = onJoinClan,
                        onSwitchToCreate = { noClanMode = "CREATE" }
                    )
                } else {
                    CreateClanPanel(
                        lang = lang,
                        onCreate = onCreateClan
                    )
                }
            } else {
                MyClanHub(
                    lang = lang,
                    clan = myClan,
                    clanRooms = clanRooms,
                    onEdit = { showEditModal = true },
                    onUpdateClanMedia = onUpdateClanMedia,
                    onInvite = { showInviteModal = true },
                    onManageMembers = { showMembersModal = true },
                    onOpenRoomCreator = { showRoomCreatorModal = true },
                    onOpenClanWar = onSendWarChallenge
                )
            }
        }

        // MODALS
        if (myClan != null && showMembersModal) {
            ClanMembersModal(
                lang = lang,
                clan = myClan,
                joinRequestCount = joinRequests.size,
                onChangeRole = onChangeRole,
                onRequestKick = { pendingKickMember = it },
                onOpenRequests = {
                    showMembersModal = false
                    showRequestsModal = true
                },
                onDismiss = { showMembersModal = false }
            )
        }

        if (showRequestsModal) {
            JoinRequestsModal(
                lang = lang,
                requests = joinRequests,
                onRespond = onRespondRequest,
                onRespondAll = onRespondAllRequests,
                onDismiss = { showRequestsModal = false }
            )
        }

        if (showInviteModal && myClan != null) {
            InviteFriendModal(
                lang = lang,
                clanName = myClan.name,
                onInvite = {
                    onInviteMember(it)
                    showInviteModal = false
                },
                onDismiss = { showInviteModal = false }
            )
        }

        if (showEditModal && myClan != null) {
            EditClanModal(
                lang = lang,
                clan = myClan,
                onSave = { name, desc, emblem, themeId, bannerUri, photoUri ->
                    onUpdateClan(name, desc, emblem, themeId, bannerUri, photoUri)
                    showEditModal = false
                },
                onDismiss = { showEditModal = false }
            )
        }

        if (showRoomCreatorModal && myClan != null) {
            ClanRoomCreatorModal(
                lang = lang,
                clanName = myClan.name,
                onCreateRoom = {
                    onCreateClanRoom(it)
                    showRoomCreatorModal = false
                },
                onDismiss = { showRoomCreatorModal = false }
            )
        }

        pendingKickMember?.let { victim ->
            KickConfirmDialog(
                lang = lang,
                member = victim,
                onCancel = { pendingKickMember = null },
                onConfirm = {
                    onKickMember(victim.id)
                    pendingKickMember = null
                }
            )
        }
    }
}

@Composable
private fun CreateClanPanel(
    lang: String,
    onCreate: (String, String, ClanEmblem, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var emblem by remember { mutableStateOf(ClanEmblem.CROWN) }
    var themeId by remember { mutableStateOf("electric_blue") }
    var bannerUri by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf("") }
    val theme = clanThemeById(themeId)

    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            copyCustomMediaToInternalStorage(context, uri, "clan_media", "clan_banner")?.let { bannerUri = it }
        }
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            copyCustomMediaToInternalStorage(context, uri, "clan_media", "clan_photo")?.let { photoUri = it }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(Color(0xC206244F), Color(0xCC04142E), Color(0xD8150838))))
            .border(
                2.5.dp,
                Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFF536DFE), Color(0xFFAA4DFF), Color(0xFF00F0FF))),
                RoundedCornerShape(20.dp)
            )
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Live Banner Pennant Preview (with custom banner background + custom photo, FREE!)
        Box(
            modifier = Modifier
                .width(196.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0A244A), Color(0xFF041026))))
                .border(1.5.dp, theme.primary.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
        ) {
            if (bannerUri.isNotBlank()) {
                LocalCustomImageView(path = bannerUri, modifier = Modifier.fillMaxSize(), alpha = 0.85f)
                Box(Modifier.fillMaxSize().background(Color(0x55041026)))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize().padding(10.dp)
            ) {
                ClanEmblemShield(
                    emblem = emblem,
                    primary = theme.primary,
                    secondary = theme.secondary,
                    size = 92.dp,
                    isBannerPennant = true,
                    photoUri = photoUri
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    name.ifBlank { "LosShark" },
                    color = Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC06284A))
                            .border(1.dp, SharkCyan, RoundedCornerShape(8.dp))
                            .clickable { bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                            .padding(horizontal = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (lang == "EN") "Banner" else "Banner", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC2C1154))
                            .border(1.dp, SharkPurple, RoundedCornerShape(8.dp))
                            .clickable { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                            .padding(horizontal = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (lang == "EN") "Photo" else "Foto", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF006B3C), Color(0xFF00A859))))
                        .border(1.2.dp, Color(0xFF7CFFB8), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (lang == "EN") "★ 100% FREE!" else "★ ¡100% GRATIS!",
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Form Fields
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (lang == "EN") "Clan Name" else "Nombre del Clan:",
                color = SharkCyan,
                fontFamily = SharkHeadingFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 20) name = it },
                singleLine = true,
                placeholder = { Text(if (lang == "EN") "e.g. LosShark..." else "Ingresa un nombre (ej. LosShark)...", color = TextSecondary, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = SharkCyan,
                    unfocusedBorderColor = Color(0xFF2B5B84),
                    focusedContainerColor = Color(0xFF061A36),
                    unfocusedContainerColor = Color(0xFF061A36)
                ),
                modifier = Modifier.fillMaxWidth().testTag("clan_name_input")
            )
            Text(
                if (lang == "EN") "Description (Optional)" else "Descripción (Opcional):",
                color = SharkCyan,
                fontFamily = SharkHeadingFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { if (it.length <= 80) desc = it },
                singleLine = true,
                placeholder = { Text(if (lang == "EN") "Describe your clan..." else "Unidos por el mar, fuertes en la batalla.", color = TextSecondary, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = SharkCyan,
                    unfocusedBorderColor = Color(0xFF2B5B84),
                    focusedContainerColor = Color(0xFF061A36),
                    unfocusedContainerColor = Color(0xFF061A36)
                ),
                modifier = Modifier.fillMaxWidth().testTag("clan_desc_input")
            )

            Text(
                if (lang == "EN") "Banner Emblem & Theme:" else "Personalización del Banner:",
                color = SharkCyan,
                fontFamily = SharkHeadingFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ClanEmblem.entries.forEach { e ->
                    val selected = emblem == e
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0xFF0C2E5C) else Color(0xFF06162E))
                            .border(if (selected) 2.2.dp else 1.dp, if (selected) SharkGold else Color(0xFF2C5A82), RoundedCornerShape(10.dp))
                            .clickable { emblem = e },
                        contentAlignment = Alignment.Center
                    ) {
                        ClanEmblemShield(e, theme.primary, theme.secondary, size = 38.dp)
                    }
                }
                Spacer(Modifier.width(4.dp))
                ClanColorThemes.forEach { t ->
                    val selected = themeId == t.id
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { themeId = t.id },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color.White.copy(alpha = 0.85f), t.primary, t.secondary),
                                        center = androidx.compose.ui.geometry.Offset(11f, 10f)
                                    )
                                )
                                .border(if (selected) 3.dp else 1.5.dp, if (selected) Color.White else t.primary.copy(alpha = 0.6f), CircleShape)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ClanNeonButton(
                    text = if (lang == "EN") "USE LOSSHARK" else "USAR LOSSHARK",
                    topColor = Color(0xFF1F6FEB),
                    bottomColor = Color(0xFF0D3C8A),
                    borderColor = SharkCyan,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(0.9f),
                    onClick = {
                        name = "LosShark"
                        desc = "Unidos por el mar, fuertes en la batalla."
                    }
                )
                ClanNeonButton(
                    text = if (lang == "EN") "CREATE CLAN" else "✓ CREAR CLAN",
                    topColor = Color(0xFF00E676),
                    bottomColor = Color(0xFF008A42),
                    borderColor = Color(0xFFB9FFD6),
                    modifier = Modifier.weight(1.2f),
                    testTag = "clan_create_submit",
                    onClick = {
                        val finalName = name.trim().ifBlank { "LosShark" }
                        val finalDesc = desc.trim().ifBlank { "Unidos por el mar, fuertes en la batalla." }
                        onCreate(finalName, finalDesc, emblem, themeId, bannerUri, photoUri)
                    }
                )
            }
        }
    }
}

@Composable
private fun MyClanHub(
    lang: String,
    clan: ClanInfo,
    clanRooms: List<ClanRoomConfig>,
    onEdit: () -> Unit,
    onUpdateClanMedia: (String?, String?) -> Unit,
    onInvite: () -> Unit,
    onManageMembers: () -> Unit,
    onOpenRoomCreator: () -> Unit,
    onOpenClanWar: () -> Unit
) {
    val context = LocalContext.current
    val theme = clanThemeById(clan.themeId)
    val xpProgress = (clan.xp.toFloat() / clan.xpToNext.coerceAtLeast(1)).coerceIn(0f, 1f)
    val onlineCount = clan.members.count { it.isOnline }

    val hubBannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            copyCustomMediaToInternalStorage(context, uri, "clan_media", "clan_banner")?.let {
                onUpdateClanMedia(it, null)
            }
        }
    }
    val hubPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            copyCustomMediaToInternalStorage(context, uri, "clan_media", "clan_photo")?.let {
                onUpdateClanMedia(null, it)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xA8052A5C), Color(0xBB041636), Color(0xCE17093B))
                )
            )
            .border(
                2.5.dp,
                Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFF536DFE), Color(0xFFD54DFF), Color(0xFF00F0FF))),
                RoundedCornerShape(20.dp)
            )
    ) {
        if (clan.bannerUri.isNotBlank()) {
            LocalCustomImageView(path = clan.bannerUri, modifier = Modifier.fillMaxSize(), alpha = 0.85f)
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x45041024),
                            0.65f to Color(0x88041024),
                            1f to Color(0xCC020918)
                        )
                    )
            )
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Free custom Banner & Photo quick bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCC281054))
                        .border(1.2.dp, Color(0xFFD57BFF), RoundedCornerShape(10.dp))
                        .clickable { hubPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        .padding(horizontal = 10.dp)
                        .testTag("clan_photo_free_btn")
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = Color(0xFFE0AAFF), modifier = Modifier.size(14.dp))
                    Text(
                        if (lang == "EN") "PHOTO • FREE" else "FOTO • GRATIS",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCC06284A))
                        .border(1.2.dp, SharkCyan, RoundedCornerShape(10.dp))
                        .clickable { hubBannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        .padding(horizontal = 10.dp)
                        .testTag("clan_banner_free_btn")
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                    Text(
                        if (lang == "EN") "BANNER • FREE" else "BANNER • GRATIS",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Upper clan identity card
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.clickable {
                        hubPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    ClanEmblemShield(
                        emblem = clan.emblem,
                        primary = theme.primary,
                        secondary = theme.secondary,
                        size = 106.dp,
                        showTopCrown = true,
                        photoUri = clan.photoUri
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            clan.name.uppercase(),
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 24.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "[${clan.tag}]",
                            color = theme.primary,
                            fontFamily = SharkDisplayFont,
                            fontSize = 14.sp
                        )
                        IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit clan", tint = SharkCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        if (lang == "EN") "Level ${clan.level}  •  MMR ${clan.rankingPoints}  •  ${clan.warsWon}W / ${clan.warsLost}L"
                        else "Nivel ${clan.level}  •  MMR ${clan.rankingPoints}  •  ${clan.warsWon}V / ${clan.warsLost}D",
                        color = SharkGold,
                    fontFamily = SharkHeadingFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF040D1A))
                        .border(1.dp, theme.primary.copy(alpha = 0.6f), RoundedCornerShape(7.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(xpProgress.coerceAtLeast(0.06f))
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(theme.primary, SharkEmerald)))
                    )
                    Text(
                        "${clan.xp} / ${clan.xpToNext} XP",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                Text(
                    clan.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x66020B18))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            // Right stats box with bright cyan neon bevel
            Column(
                modifier = Modifier
                    .width(200.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xCC062854), Color(0xDD03142E))))
                    .border(
                        1.8.dp,
                        Brush.verticalGradient(listOf(Color(0xFF00F0FF), Color(0xFF7C4DFF))),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("👥 ${if (lang == "EN") "Members" else "Miembros"}: ${clan.members.size}/${clan.maxMembers}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x3300E5FF)))
                Text("🟢 ${if (lang == "EN") "Online" else "En línea"}: $onlineCount", color = SharkEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x3300E5FF)))
                Text("👑 ${if (lang == "EN") "Leader" else "Líder"}: ${clan.leaderName}", color = SharkGold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x3300E5FF)))
                Text("📅 ${if (lang == "EN") "Created" else "Creado"}: ${clan.createdDate}", color = Color(0xFFB3E5FC), fontSize = 11.sp)
                if (clanRooms.isNotEmpty()) {
                    Text("🚪 Salas activas: ${clanRooms.size}", color = SharkCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Bottom 5 action buttons row matching Panel_Clan mockup exactly
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClanNeonButton(
                text = if (lang == "EN") "Invite" else "Invitar Amigos",
                icon = Icons.Rounded.PersonAdd,
                topColor = Color(0xFF9D4EDD),
                bottomColor = Color(0xFF5A189A),
                borderColor = Color(0xFFE0AAFF),
                height = 44.dp,
                fontSize = 10.sp,
                modifier = Modifier.weight(1f),
                testTag = "clan_invite_btn",
                onClick = onInvite
            )
            ClanNeonButton(
                text = if (lang == "EN") "Members" else "Gestionar Miembros",
                icon = Icons.Rounded.Group,
                topColor = Color(0xFF00C2E8),
                bottomColor = Color(0xFF00609E),
                borderColor = Color(0xFF9BF0FF),
                height = 44.dp,
                fontSize = 10.sp,
                modifier = Modifier.weight(1.12f),
                testTag = "clan_members_btn",
                onClick = onManageMembers
            )
            ClanNeonButton(
                text = if (lang == "EN") "Settings" else "Ajustes del Clan",
                icon = Icons.Rounded.Settings,
                topColor = Color(0xFF15E86A),
                bottomColor = Color(0xFF00873E),
                borderColor = Color(0xFFB5FFCF),
                height = 44.dp,
                fontSize = 10.sp,
                modifier = Modifier.weight(1f),
                testTag = "clan_settings_btn",
                onClick = onEdit
            )
            ClanNeonButton(
                text = if (lang == "EN") "Clan Room" else "Sala de Clan",
                icon = Icons.Rounded.MeetingRoom,
                topColor = Color(0xFF2196F3),
                bottomColor = Color(0xFF0D47A1),
                borderColor = Color(0xFF90D8FF),
                height = 44.dp,
                fontSize = 10.sp,
                modifier = Modifier.weight(1f),
                testTag = "clan_room_btn",
                onClick = onOpenRoomCreator
            )
            ClanNeonButton(
                text = if (lang == "EN") "CLAN WAR" else "GUERRA VS",
                icon = Icons.Rounded.Star,
                topColor = Color(0xFFE91EFF),
                bottomColor = Color(0xFF6A00F4),
                borderColor = Color(0xFFFFC4FF),
                height = 44.dp,
                fontSize = 10.5.sp,
                modifier = Modifier.weight(1f),
                testTag = "clan_war_hub_btn",
                onClick = onOpenClanWar
            )
        }
        }
    }
}

@Composable
private fun ClanMembersModal(
    lang: String,
    clan: ClanInfo,
    joinRequestCount: Int,
    onChangeRole: (String, ClanRole) -> Unit,
    onRequestKick: (ClanMember) -> Unit,
    onOpenRequests: () -> Unit,
    onDismiss: () -> Unit
) {
    var filter by remember { mutableStateOf("ALL") } // ALL, LEADER, SUBLEADER, MEMBER
    var query by remember { mutableStateOf("") }

    val filtered = remember(clan.members, filter, query) {
        clan.members
            .sortedBy { it.role.order }
            .filter { m ->
                val matchesTab = when (filter) {
                    "LEADER" -> m.role == ClanRole.LEADER
                    "SUBLEADER" -> m.role == ClanRole.SUBLEADER
                    "MEMBER" -> m.role == ClanRole.MEMBER
                    else -> true
                }
                val matchesQuery = query.isBlank() || m.name.contains(query, ignoreCase = true)
                matchesTab && matchesQuery
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC010814))
            .clickable { onDismiss() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF07224A), Color(0xFF030E21))))
                .border(2.dp, SharkCyan, RoundedCornerShape(20.dp))
                .clickable(enabled = false) {}
                .padding(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Group, contentDescription = null, tint = SharkCyan)
                    Text(
                        if (lang == "EN") "CLAN MEMBERS" else "MIEMBROS DEL CLAN",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 18.sp
                    )
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(18.dp)) },
                    placeholder = { Text(if (lang == "EN") "Search..." else "Buscar miembro...", color = TextSecondary, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SharkCyan,
                        unfocusedBorderColor = Color(0xFF2B5B84),
                        focusedContainerColor = Color(0xFF041428),
                        unfocusedContainerColor = Color(0xFF041428)
                    ),
                    modifier = Modifier.width(200.dp)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Left filter tabs
                Column(modifier = Modifier.width(150.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val tabs = listOf(
                        "ALL" to "${if (lang == "EN") "All" else "Todos"} (${clan.members.size})",
                        "LEADER" to "${if (lang == "EN") "Leaders" else "Líderes"} (${clan.members.count { it.role == ClanRole.LEADER }})",
                        "SUBLEADER" to "${if (lang == "EN") "Subleaders" else "Sublíderes"} (${clan.members.count { it.role == ClanRole.SUBLEADER }})",
                        "MEMBER" to "${if (lang == "EN") "Members" else "Miembros"} (${clan.members.count { it.role == ClanRole.MEMBER }})"
                    )
                    tabs.forEach { (key, label) ->
                        val active = filter == key
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF3E3000) else Color(0xFF071A33))
                                .border(1.5.dp, if (active) SharkGold else Color(0xFF274A6B), RoundedCornerShape(10.dp))
                                .clickable { filter = key }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                label,
                                color = if (active) SharkGold else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Member list
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { m ->
                        var menuExpanded by remember { mutableStateOf(false) }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x99061C38))
                                .border(1.dp, Color(0x4429D4FF), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0B3560))
                                    .border(1.5.dp, if (m.role == ClanRole.LEADER) SharkGold else SharkCyan, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    m.name.take(1).uppercase(),
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.name, color = Color.White, fontFamily = SharkHeadingFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "${if (lang == "EN") m.role.labelEn else m.role.labelEs} • Nv.${m.level}",
                                    color = when (m.role) {
                                        ClanRole.LEADER -> SharkGold
                                        ClanRole.SUBLEADER -> SharkCyan
                                        ClanRole.MEMBER -> TextSecondary
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (m.isOnline) SharkEmerald else Color(0xFF607D8B))
                                )
                                Text(
                                    if (m.isOnline) (if (lang == "EN") "Online" else "En línea")
                                    else (if (lang == "EN") "Offline" else "Desconectado"),
                                    color = if (m.isOnline) SharkEmerald else TextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            if (m.role != ClanRole.LEADER) {
                                Box {
                                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Rounded.MoreVert, contentDescription = "Options", tint = SharkCyan)
                                    }
                                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                        DropdownMenuItem(
                                            text = { Text(if (m.role == ClanRole.SUBLEADER) "Bajar a Miembro" else "Ascender a Sublíder") },
                                            onClick = {
                                                menuExpanded = false
                                                onChangeRole(
                                                    m.id,
                                                    if (m.role == ClanRole.SUBLEADER) ClanRole.MEMBER else ClanRole.SUBLEADER
                                                )
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Expulsar del Clan", color = SharkRuby) },
                                            onClick = {
                                                menuExpanded = false
                                                onRequestKick(m)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClanNeonButton(
                    text = if (lang == "EN") "Accept Requests ($joinRequestCount)" else "Aceptar Solicitudes ($joinRequestCount)",
                    icon = Icons.Rounded.PersonAdd,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenRequests
                )
                ClanNeonButton(
                    text = if (lang == "EN") "Close" else "Cerrar",
                    topColor = SharkEmerald,
                    bottomColor = Color(0xFF007B3B),
                    borderColor = Color(0xFFA7FFD6),
                    modifier = Modifier.weight(0.7f),
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
private fun JoinRequestsModal(
    lang: String,
    requests: List<ClanJoinRequest>,
    onRespond: (String, Boolean) -> Unit,
    onRespondAll: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC010814))
            .clickable { onDismiss() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF08244D), Color(0xFF030F21))))
                .border(2.dp, SharkCyan, RoundedCornerShape(20.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (lang == "EN") "JOIN REQUESTS" else "SOLICITUDES DE INGRESO",
                    color = Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 18.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            if (requests.isEmpty()) {
                Text(
                    if (lang == "EN") "No pending requests." else "No hay solicitudes pendientes.",
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                requests.forEach { req ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x99051A36))
                            .border(1.dp, SharkCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${req.playerName} • Nv.${req.level}", color = Color.White, fontFamily = SharkHeadingFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(req.message, color = TextSecondary, fontSize = 11.sp)
                        }
                        IconButton(
                            onClick = { onRespond(req.id, true) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF00C853))
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Accept", tint = Color.White)
                        }
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = { onRespond(req.id, false) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFC62828))
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Reject", tint = Color.White)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClanNeonButton(
                        text = if (lang == "EN") "Accept All" else "✓ Aceptar Todas",
                        modifier = Modifier.weight(1f),
                        onClick = { onRespondAll(true) }
                    )
                    ClanNeonButton(
                        text = if (lang == "EN") "Reject All" else "✕ Rechazar Todas",
                        topColor = Color(0xFF3A4A5E),
                        bottomColor = Color(0xFF1F2B38),
                        borderColor = Color(0xFF7B93AB),
                        modifier = Modifier.weight(1f),
                        onClick = { onRespondAll(false) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KickConfirmDialog(
    lang: String,
    member: ClanMember,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD8010712))
            .clickable { onCancel() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0A244A), Color(0xFF040D1F))))
                .border(2.2.dp, Brush.horizontalGradient(listOf(SharkCyan, SharkRuby)), RoundedCornerShape(20.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Warning, contentDescription = null, tint = SharkRuby, modifier = Modifier.size(38.dp))
            Text(
                if (lang == "EN") "Kick this member?" else "¿Expulsar a este miembro?",
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 18.sp
            )
            Text(
                if (lang == "EN") "This action cannot be undone." else "Esta acción no se puede deshacer.",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Text(
                member.name,
                color = SharkCyan,
                fontFamily = SharkDisplayFont,
                fontSize = 16.sp
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClanNeonButton(
                    text = if (lang == "EN") "Cancel" else "✕ Cancelar",
                    topColor = Color(0xFFE53935),
                    bottomColor = Color(0xFF8E0000),
                    borderColor = Color(0xFFFF9E9E),
                    modifier = Modifier.weight(1f),
                    onClick = onCancel
                )
                ClanNeonButton(
                    text = if (lang == "EN") "Confirm" else "✓ Aceptar",
                    topColor = Color(0xFF00E676),
                    bottomColor = Color(0xFF007B34),
                    borderColor = Color(0xFFA7FFD6),
                    modifier = Modifier.weight(1f),
                    onClick = onConfirm
                )
            }
        }
    }
}

@Composable
private fun InviteFriendModal(
    lang: String,
    clanName: String,
    onInvite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC010814))
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF08244D), Color(0xFF030E21))))
                .border(2.dp, SharkPurple, RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (lang == "EN") "INVITE TO $clanName" else "INVITAR A $clanName",
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 16.sp
            )
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 20) name = it },
                singleLine = true,
                placeholder = { Text(if (lang == "EN") "Player nickname..." else "Nombre del jugador...", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = SharkCyan,
                    unfocusedBorderColor = Color(0xFF2B5B84)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClanNeonButton(
                    text = if (lang == "EN") "Cancel" else "Cancelar",
                    topColor = Color(0xFF3A4A5E),
                    bottomColor = Color(0xFF1F2B38),
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss
                )
                ClanNeonButton(
                    text = if (lang == "EN") "Send Invite" else "Invitar",
                    topColor = SharkPurple,
                    bottomColor = Color(0xFF4A009E),
                    modifier = Modifier.weight(1f),
                    onClick = { if (name.isNotBlank()) onInvite(name.trim()) }
                )
            }
        }
    }
}

@Composable
private fun EditClanModal(
    lang: String,
    clan: ClanInfo,
    onSave: (String, String, ClanEmblem, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(clan.name) }
    var desc by remember { mutableStateOf(clan.description) }
    var emblem by remember { mutableStateOf(clan.emblem) }
    var themeId by remember { mutableStateOf(clan.themeId) }
    var bannerUri by remember { mutableStateOf(clan.bannerUri) }
    var photoUri by remember { mutableStateOf(clan.photoUri) }
    val theme = clanThemeById(themeId)

    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            copyCustomMediaToInternalStorage(context, uri, "clan_media", "clan_banner")?.let { bannerUri = it }
        }
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            copyCustomMediaToInternalStorage(context, uri, "clan_media", "clan_photo")?.let { photoUri = it }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC010814))
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF08244D), Color(0xFF030E21))))
                .border(2.dp, theme.primary, RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (lang == "EN") "CLAN SETTINGS" else "AJUSTES DEL CLAN",
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 18.sp
            )
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 20) name = it },
                singleLine = true,
                label = { Text(if (lang == "EN") "Name" else "Nombre", color = SharkCyan) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { if (it.length <= 80) desc = it },
                singleLine = true,
                label = { Text(if (lang == "EN") "Description" else "Descripción", color = SharkCyan) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ClanEmblem.entries.forEach { e ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (emblem == e) Color(0xFF0D305E) else Color(0xFF05152A))
                            .border(if (emblem == e) 2.dp else 1.dp, if (emblem == e) SharkGold else Color(0xFF28527A), RoundedCornerShape(10.dp))
                            .clickable { emblem = e },
                        contentAlignment = Alignment.Center
                    ) {
                        ClanEmblemShield(e, theme.primary, theme.secondary, size = 34.dp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClanColorThemes.forEach { t ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { themeId = t.id },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(t.primary)
                                .border(if (themeId == t.id) 2.5.dp else 0.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
            // FREE Banner & Photo Customization Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClanNeonButton(
                    text = if (lang == "EN") "Banner (FREE)" else "Banner (GRATIS)",
                    icon = Icons.Rounded.Image,
                    topColor = Color(0xFF0091EA),
                    bottomColor = Color(0xFF004B8D),
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f),
                    onClick = { bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                )
                ClanNeonButton(
                    text = if (lang == "EN") "Photo (FREE)" else "Foto (GRATIS)",
                    icon = Icons.Rounded.Image,
                    topColor = SharkPurple,
                    bottomColor = Color(0xFF4A009E),
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f),
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                )
            }
            if (bannerUri.isNotBlank() || photoUri.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (bannerUri.isNotBlank()) {
                        Text(
                            if (lang == "EN") "Reset banner" else "Quitar banner",
                            color = SharkRuby,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { bannerUri = "" }.padding(vertical = 4.dp)
                        )
                    }
                    if (photoUri.isNotBlank()) {
                        Text(
                            if (lang == "EN") "Reset photo" else "Quitar foto",
                            color = SharkRuby,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { photoUri = "" }.padding(vertical = 4.dp)
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClanNeonButton(text = if (lang == "EN") "Cancel" else "Cancelar", topColor = Color(0xFF3A4A5E), bottomColor = Color(0xFF1F2B38), modifier = Modifier.weight(1f), onClick = onDismiss)
                ClanNeonButton(
                    text = if (lang == "EN") "Save" else "Guardar",
                    topColor = SharkEmerald,
                    bottomColor = Color(0xFF007B34),
                    modifier = Modifier.weight(1f),
                    onClick = { onSave(name.trim().ifBlank { clan.name }, desc.trim(), emblem, themeId, bannerUri, photoUri) }
                )
            }
        }
    }
}

/**
 * SALA DE CLAN creator modal matching the 3rd reference mockup.
 */
@Composable
private fun ClanRoomCreatorModal(
    lang: String,
    clanName: String,
    onCreateRoom: (ClanRoomConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var roomName by remember { mutableStateOf("Arena $clanName") }
    var mode by remember { mutableStateOf(ClanRoomMode.TEAM_COMBAT) }
    var maxPlayers by remember { mutableIntStateOf(10) }
    var hasPassword by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var privacy by remember { mutableStateOf(ClanPrivacy.CLAN_ONLY) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD8010814))
            .clickable { onDismiss() }
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF08244D), Color(0xFF031024))))
                .border(2.2.dp, Brush.horizontalGradient(listOf(SharkCyan, SharkPurple)), RoundedCornerShape(22.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left: Settings
            Column(modifier = Modifier.weight(1.45f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (lang == "EN") "CLAN ROOM" else "SALA DE CLAN",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 20.sp
                    )
                    Text("${roomName.length}/30", color = SharkCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(
                    value = roomName,
                    onValueChange = { if (it.length <= 30) roomName = it },
                    singleLine = true,
                    placeholder = { Text(if (lang == "EN") "Room name..." else "Nombre de la sala...", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SharkCyan,
                        unfocusedBorderColor = Color(0xFF2B5B84),
                        focusedContainerColor = Color(0xFF051833),
                        unfocusedContainerColor = Color(0xFF051833)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // 3 Mode Cards
                Text(if (lang == "EN") "Game Mode:" else "Modo de Juego:", color = SharkCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ClanRoomMode.entries.forEach { m ->
                        val selected = mode == m
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color(0xFF0D3A6D) else Color(0xFF051730))
                                .border(if (selected) 2.dp else 1.dp, if (selected) SharkCyan else Color(0xFF2A547A), RoundedCornerShape(12.dp))
                                .clickable { mode = m }
                                .padding(horizontal = 6.dp)
                        ) {
                            Icon(
                                when (m) {
                                    ClanRoomMode.TEAM_COMBAT -> Icons.Rounded.SportsMma
                                    ClanRoomMode.CLAN_ONLY -> Icons.Rounded.Shield
                                    ClanRoomMode.SURVIVAL -> Icons.Rounded.Star
                                },
                                contentDescription = null,
                                tint = if (selected) SharkCyan else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                if (lang == "EN") m.labelEn else m.labelEs,
                                color = if (selected) Color.White else TextSecondary,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Max players + Password toggle
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (lang == "EN") "Max:" else "Máx:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (maxPlayers > 4) maxPlayers -= 2 }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = SharkCyan)
                        }
                        Text("$maxPlayers", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 15.sp)
                        IconButton(onClick = { if (maxPlayers < 20) maxPlayers += 2 }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = SharkCyan)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = if (hasPassword) SharkGold else TextSecondary, modifier = Modifier.size(16.dp))
                        Text(if (lang == "EN") "Password" else "Clave", color = Color.White, fontSize = 11.sp)
                        Switch(
                            checked = hasPassword,
                            onCheckedChange = { hasPassword = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = SharkCyan)
                        )
                    }
                }
                if (hasPassword) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { if (it.length <= 16) password = it },
                        singleLine = true,
                        placeholder = { Text(if (lang == "EN") "Optional password..." else "Contraseña opcional...", color = TextSecondary, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Privacy selector
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    ClanPrivacy.entries.forEach { p ->
                        val active = privacy == p
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF1F3C6E) else Color(0xFF06162E))
                                .border(1.5.dp, if (active) SharkPurple else Color(0xFF2B527A), RoundedCornerShape(10.dp))
                                .clickable { privacy = p },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (lang == "EN") p.labelEn else p.labelEs,
                                color = if (active) Color.White else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Right: Live Preview + Create Room button
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x99041328))
                    .border(1.2.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (lang == "EN") "ROOM PREVIEW" else "VISTA PREVIA", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                    Text(roomName.ifBlank { "Arena $clanName" }, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("🛡 $clanName", color = SharkCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("⚔ ${if (lang == "EN") mode.labelEn else mode.labelEs}", color = TextPrimary, fontSize = 11.sp)
                    Text("👥 1 / $maxPlayers ${if (lang == "EN") "players" else "jugadores"}", color = SharkEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("🔒 ${if (lang == "EN") privacy.labelEn else privacy.labelEs}${if (hasPassword) " • Con Clave" else ""}", color = TextSecondary, fontSize = 11.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ClanNeonButton(
                        text = if (lang == "EN") "CREATE ROOM" else "✓ CREAR SALA",
                        topColor = Color(0xFF00E676),
                        bottomColor = Color(0xFF00843B),
                        borderColor = Color(0xFFB9FFD6),
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "clan_room_create_submit",
                        onClick = {
                            onCreateRoom(
                                ClanRoomConfig(
                                    id = "croom_${System.currentTimeMillis()}",
                                    name = roomName.trim().ifBlank { "Arena $clanName" },
                                    mode = mode,
                                    maxPlayers = maxPlayers,
                                    privacy = privacy,
                                    hasPassword = hasPassword,
                                    password = if (hasPassword) password.trim() else "",
                                    clanName = clanName
                                )
                            )
                        }
                    )
                    ClanNeonButton(
                        text = if (lang == "EN") "Cancel" else "Cancelar",
                        topColor = Color(0xFF3A4A5E),
                        bottomColor = Color(0xFF1F2B38),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}
