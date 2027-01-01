package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.data.ChatMessageEntity
import com.example.firebase.CloudFriendRequest
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudUserProfile
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

private data class DirectoryPlayer(
    val uid: String,
    val displayName: String,
    val role: String,
    val customTag: String,
    val level: Int,
    val wins: Int,
    val kills: Int,
    val bossKills: Int,
    val rankedMmr: Int,
    val selectedSharkId: String,
    val selectedSkinId: String,
    val selectedTrailId: String,
    val selectedDecorId: String,
    val selectedRankTitleId: String = "",
    val bannerUnlocked: Boolean,
    val bannerBase64: String,
    val maskedEmail: String,
    val country: String,
    val isOnline: Boolean
) {
    fun toAccountEntity(): AccountEntity = AccountEntity(
        id = -(uid.hashCode().and(0x3FFFF) + 100),
        username = uid.take(16),
        displayName = displayName,
        passwordSalt = "",
        passwordHash = "",
        role = role,
        customTag = customTag,
        level = level,
        wins = wins,
        kills = kills,
        bossKills = bossKills,
        rankedMmr = rankedMmr,
        selectedSharkId = selectedSharkId,
        selectedSkinId = selectedSkinId,
        selectedTrailId = selectedTrailId,
        selectedDecorId = selectedDecorId,
        selectedRankTitleId = selectedRankTitleId,
        bannerUnlocked = bannerUnlocked,
        bannerBase64 = bannerBase64,
        maskedEmail = maskedEmail,
        country = country,
        status = if (isOnline) "ONLINE" else "OFFLINE"
    )
}

@Composable
fun FriendsChatPanel(
    account: AccountEntity,
    lang: String,
    selfUid: String?,
    cloudFriendRequests: List<CloudFriendRequest>,
    cloudUsers: List<CloudUserProfile>,
    cloudLeaderboard: List<CloudLeaderboardEntry>,
    globalChat: List<ChatMessageEntity>,
    localAccounts: List<AccountEntity> = emptyList(),
    initialTab: String = "AMIGOS",
    statusMessage: String? = null,
    onSendFriendRequest: (friendKey: String, friendName: String) -> Unit,
    onRespondFriendRequest: (reqId: String, accept: Boolean) -> Unit,
    onCancelOrRemoveFriend: (reqId: String, friendKey: String, friendName: String) -> Unit,
    onSendChat: (text: String) -> Unit,
    onInviteFriend: () -> Unit,
    onViewProfile: (account: AccountEntity, friendKey: String, maskedEmail: String?) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }
    var copiedCode by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val myCode = remember(selfUid, account.username) {
        val raw = (selfUid ?: account.username).ifBlank { "SHARK" }
        val digits = (abs(raw.hashCode()) % 9000 + 1000)
        "SHARK-$digits"
    }

    // Build real cloud player directory (includes own account & Creator so search always finds SharkDev!)
    val directory = remember(cloudUsers, cloudLeaderboard, localAccounts, selfUid, account) {
        val map = linkedMapOf<String, DirectoryPlayer>()
        cloudUsers.forEach { cu ->
            val uid = cu.userId.ifBlank { cu.id }
            if (uid.isBlank()) return@forEach
            map[uid] = DirectoryPlayer(
                uid = uid,
                displayName = cu.displayName.ifBlank { "Jugador" },
                role = cu.role.ifBlank { "JUGADOR" },
                customTag = cu.customTag,
                level = cu.level.toInt().coerceAtLeast(1),
                wins = cu.wins.toInt(),
                kills = cu.kills.toInt(),
                bossKills = cu.bossKills.toInt(),
                rankedMmr = cu.rankedMmr.toInt(),
                selectedSharkId = cu.selectedSharkId.ifBlank { "normal" },
                selectedSkinId = cu.selectedSkinId.ifBlank { "default" },
                selectedTrailId = cu.selectedTrailId.ifBlank { "bubbles" },
                selectedDecorId = cu.selectedDecorId.ifBlank { "none" },
                selectedRankTitleId = cu.selectedRankTitleId,
                bannerUnlocked = cu.bannerUnlocked,
                bannerBase64 = cu.bannerBase64,
                maskedEmail = cu.maskedEmail,
                country = cu.country,
                isOnline = com.example.firebase.isCloudPresenceOnline(cu.status, cu.updatedAt)
            )
        }
        cloudLeaderboard.forEach { lb ->
            val uid = lb.userId.ifBlank { lb.id }
            if (uid.isBlank() || map.containsKey(uid)) return@forEach
            map[uid] = DirectoryPlayer(
                uid = uid,
                displayName = lb.displayName.ifBlank { "Jugador" },
                role = lb.role.ifBlank { "JUGADOR" },
                customTag = lb.customTag,
                level = lb.level.toInt().coerceAtLeast(1),
                wins = lb.wins.toInt(),
                kills = lb.kills.toInt(),
                bossKills = lb.bossKills.toInt(),
                rankedMmr = lb.rankedMmr.toInt(),
                selectedSharkId = lb.selectedSharkId.ifBlank { "normal" },
                selectedSkinId = lb.selectedSkinId.ifBlank { "default" },
                selectedTrailId = lb.selectedTrailId.ifBlank { "bubbles" },
                selectedDecorId = lb.selectedDecorId.ifBlank { "none" },
                selectedRankTitleId = lb.selectedRankTitleId,
                bannerUnlocked = lb.bannerUnlocked,
                bannerBase64 = lb.bannerBase64,
                maskedEmail = lb.maskedEmail,
                country = lb.country,
                isOnline = com.example.firebase.isCloudPresenceOnline(lb.status, lb.updatedAt)
            )
        }
        // Ensure real Creator account (SharkDev) is always findable even for non-Creator players
        localAccounts.filter {
            it.role.equals("CREADOR", ignoreCase = true) ||
                it.username.equals("SharkDev", ignoreCase = true) ||
                it.displayName.equals("SharkDev", ignoreCase = true)
        }.forEach { creator ->
            val alreadyIn = map.values.any {
                it.role.equals("CREADOR", ignoreCase = true) ||
                    it.displayName.equals(creator.displayName.ifBlank { creator.username }, ignoreCase = true)
            }
            if (!alreadyIn) {
                map[creator.username] = DirectoryPlayer(
                    uid = creator.username,
                    displayName = creator.displayName.ifBlank { creator.username },
                    role = creator.role.ifBlank { "CREADOR" },
                    customTag = creator.customTag.ifBlank { "Creador" },
                    level = creator.level.coerceAtLeast(1),
                    wins = creator.wins,
                    kills = creator.kills,
                    bossKills = creator.bossKills,
                    rankedMmr = creator.rankedMmr,
                    selectedSharkId = creator.selectedSharkId.ifBlank { "cyber" },
                    selectedSkinId = creator.selectedSkinId.ifBlank { "default" },
                    selectedTrailId = creator.selectedTrailId.ifBlank { "bubbles" },
                    selectedDecorId = creator.selectedDecorId.ifBlank { "none" },
                    selectedRankTitleId = creator.selectedRankTitleId,
                    bannerUnlocked = creator.bannerUnlocked,
                    bannerBase64 = creator.bannerBase64,
                    maskedEmail = creator.maskedEmail,
                    country = creator.country,
                    isOnline = false
                )
            }
        }
        // Always ensure current account (especially Creator SharkDev) is discoverable in search!
        val selfKey = selfUid?.takeIf { it.isNotBlank() } ?: account.username
        if (!map.containsKey(selfKey)) {
            map[selfKey] = DirectoryPlayer(
                uid = selfKey,
                displayName = account.displayName.ifBlank { account.username },
                role = account.role,
                customTag = account.customTag,
                level = account.level.coerceAtLeast(1),
                wins = account.wins,
                kills = account.kills,
                bossKills = account.bossKills,
                rankedMmr = account.rankedMmr,
                selectedSharkId = account.selectedSharkId.ifBlank { "normal" },
                selectedSkinId = account.selectedSkinId.ifBlank { "default" },
                selectedTrailId = account.selectedTrailId.ifBlank { "bubbles" },
                selectedDecorId = account.selectedDecorId.ifBlank { "none" },
                selectedRankTitleId = account.selectedRankTitleId,
                bannerUnlocked = account.bannerUnlocked,
                bannerBase64 = account.bannerBase64,
                maskedEmail = account.maskedEmail,
                country = account.country,
                isOnline = true
            )
        }
        map.values.toList()
    }

    val incoming = remember(cloudFriendRequests, selfUid) {
        cloudFriendRequests.filter { it.status == "PENDING" && !selfUid.isNullOrBlank() && it.toUid == selfUid }
    }
    val outgoing = remember(cloudFriendRequests, selfUid) {
        cloudFriendRequests.filter { it.status == "PENDING" && !selfUid.isNullOrBlank() && it.fromUid == selfUid }
    }
    val acceptedRequests = remember(cloudFriendRequests, selfUid) {
        cloudFriendRequests.filter { it.status == "ACCEPTED" }
    }
    val searchResults = remember(directory, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) emptyList()
        else directory.filter {
            it.displayName.contains(q, ignoreCase = true) ||
                it.uid.contains(q, ignoreCase = true) ||
                it.customTag.contains(q, ignoreCase = true) ||
                it.role.contains(q, ignoreCase = true) ||
                it.maskedEmail.contains(q, ignoreCase = true)
        }.take(10)
    }

    Column(
        modifier = modifier
            .width(268.dp)
            .heightIn(min = 260.dp, max = 330.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xEB072947), Color(0xF0031526))
                )
            )
            .border(
                1.6.dp,
                Brush.verticalGradient(listOf(SharkCyan, Color(0x990088CC), Color(0xAA1CE5FF))),
                RoundedCornerShape(16.dp)
            )
            .padding(10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    if (activeTab == "CHAT") Icons.Rounded.Chat else Icons.Rounded.Group,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    if (activeTab == "CHAT") "CHAT" else if (lang == "EN") "FRIENDS" else "AMIGOS",
                    color = Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 15.sp
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("friends_panel_close")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFFB3E5FC), modifier = Modifier.size(18.dp))
            }
        }

        // Tabs: CHAT | AMIGOS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xCC021322))
                .border(1.dp, Color(0x4438C8FF), RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("CHAT" to "CHAT", "AMIGOS" to (if (lang == "EN") "FRIENDS" else "AMIGOS")).forEach { (id, label) ->
                val selected = activeTab == id
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) Brush.horizontalGradient(listOf(Color(0xFF1CC8FF), Color(0xFF0088D4)))
                            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .clickable { activeTab = id }
                        .testTag("friends_tab_$id"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            if (id == "CHAT") Icons.Rounded.Chat else Icons.Rounded.Group,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(label, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp)
                        if (id == "AMIGOS" && incoming.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SharkEmerald)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${incoming.size}", color = Color(0xFF01160A), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        if (activeTab == "AMIGOS") {
            // Search real players bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xCC02111E))
                    .border(1.dp, Color(0x5538C8FF), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF81B9DA), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    cursorBrush = SolidColor(SharkCyan),
                    textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                    modifier = Modifier.weight(1f).testTag("friends_search_input"),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    if (lang == "EN") "SEARCH PLAYER" else "BUSCAR JUGADOR",
                                    color = Color(0xFF7EA9C4),
                                    fontSize = 10.sp,
                                    fontFamily = SharkHeadingFont
                                )
                            }
                            inner()
                        }
                    }
                )
            }

            Spacer(Modifier.height(6.dp))

            if (!statusMessage.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC063322))
                        .border(1.dp, SharkEmerald.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusMessage,
                        color = Color(0xFFB9F6CA),
                        fontSize = 8.8.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val rawLocalFriendEntries = remember(account.friendsCsv) {
                account.friendsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            }
            val localPendingKeys = remember(rawLocalFriendEntries) {
                rawLocalFriendEntries
                    .filter { it.startsWith("pending:", ignoreCase = true) }
                    .map { it.substringAfter(":").trim() }
                    .filter { it.isNotBlank() }
            }
            val localAcceptedKeys = remember(rawLocalFriendEntries) {
                rawLocalFriendEntries.filter { !it.startsWith("pending:", ignoreCase = true) }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Search results (real Firebase Cloud players)
                if (searchQuery.isNotBlank()) {
                    if (searchResults.isEmpty()) {
                        item {
                            Text(
                                if (lang == "EN") "No real online players found." else "No se encontraron jugadores reales.",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    } else {
                        items(searchResults, key = { "sr_${it.uid}" }) { p ->
                            val req = cloudFriendRequests.firstOrNull {
                                (it.fromUid == p.uid || it.toUid == p.uid) && it.status != "REJECTED"
                            }
                            val isLocalAccepted = localAcceptedKeys.any {
                                it.equals(p.uid, ignoreCase = true) || it.equals(p.displayName, ignoreCase = true)
                            }
                            val isLocalPending = localPendingKeys.any {
                                it.equals(p.uid, ignoreCase = true) || it.equals(p.displayName, ignoreCase = true)
                            }
                            val status = when {
                                req?.status == "ACCEPTED" || isLocalAccepted -> FriendRelationStatus.ACCEPTED
                                (req?.status == "PENDING" && req.fromUid == selfUid) || isLocalPending -> FriendRelationStatus.PENDING_OUT
                                req?.status == "PENDING" && req.toUid == selfUid -> FriendRelationStatus.PENDING_IN
                                else -> FriendRelationStatus.NONE
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xCC062845))
                                    .border(1.dp, SharkCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        onViewProfile(p.toAccountEntity(), p.uid, p.maskedEmail.takeIf { it.isNotBlank() })
                                    }
                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0B3F6B))
                                        .border(1.2.dp, if (p.isOnline) SharkEmerald else Color.Gray, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(p.displayName.take(1).uppercase(), color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.sp)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(p.displayName, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        when (status) {
                                            FriendRelationStatus.ACCEPTED -> if (lang == "EN") "FRIENDS" else "AMIGOS"
                                            FriendRelationStatus.PENDING_OUT -> "Espera confirmación · \"No amigos\""
                                            FriendRelationStatus.PENDING_IN -> "Te envió solicitud"
                                            FriendRelationStatus.NONE -> "Nv.${p.level} • ${if (p.isOnline) "EN LÍNEA" else "OFFLINE"}"
                                        },
                                        color = when (status) {
                                            FriendRelationStatus.ACCEPTED -> SharkEmerald
                                            FriendRelationStatus.PENDING_OUT -> SharkGold
                                            FriendRelationStatus.PENDING_IN -> SharkCyan
                                            FriendRelationStatus.NONE -> TextSecondary
                                        },
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val isSelfRow = (!selfUid.isNullOrBlank() && p.uid == selfUid) || p.uid == account.username
                                if (isSelfRow) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(Color(0x55FFD54F))
                                            .border(1.dp, SharkGold, RoundedCornerShape(7.dp))
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                    ) {
                                        Text(if (lang == "EN") "YOU" else "TÚ", color = SharkGold, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                } else if (status == FriendRelationStatus.NONE) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(SharkEmerald)
                                            .clickable { onSendFriendRequest(p.uid, p.displayName) }
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = Color(0xFF011B0C), modifier = Modifier.size(11.dp))
                                            Text("AGREGAR", color = Color(0xFF011B0C), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // ACCEPTED FRIENDS
                    if (acceptedRequests.isNotEmpty()) {
                        items(acceptedRequests, key = { "fr_${it.id}" }) { req ->
                            val friendUid = if (req.fromUid == selfUid) req.toUid else req.fromUid
                            val friendName = if (req.fromUid == selfUid) req.toName.ifBlank { "Amigo" } else req.fromName.ifBlank { "Amigo" }
                            val info = directory.firstOrNull { it.uid == friendUid }
                            val isOnline = info?.isOnline == true
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xAA052440))
                                    .border(1.dp, Color(0x3338C8FF), RoundedCornerShape(10.dp))
                                    .clickable {
                                        val acc = info?.toAccountEntity() ?: AccountEntity(
                                            id = -1, username = friendUid.take(16), displayName = friendName,
                                            passwordSalt = "", passwordHash = "", role = req.fromRole
                                        )
                                        onViewProfile(acc, friendUid, info?.maskedEmail?.takeIf { it.isNotBlank() })
                                    }
                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Box(Modifier.size(30.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color(0xFF0B3F6B))
                                            .border(1.2.dp, if (isOnline) SharkCyan else Color.Gray, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(friendName.take(1).uppercase(), color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.sp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(if (isOnline) SharkEmerald else Color.Gray)
                                            .border(1.dp, Color(0xFF031526), CircleShape)
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(friendName, color = if (isOnline) Color.White else Color(0xFFB0C8D9), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (isOnline) "EN LÍNEA" else "DESCONECTADO",
                                        color = if (isOnline) SharkEmerald else Color(0xFF7B9AB0),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (isOnline) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF39E878), Color(0xFF00B84D))))
                                            .clickable(onClick = onInviteFriend)
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                    ) {
                                        Text("INVITAR", color = Color(0xFF011B0C), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                    // LOCAL FRIENDS & LOCAL PENDING (for non-email / offline accounts)
                    val cloudFriendKeys = acceptedRequests.flatMap { listOf(it.fromUid.lowercase(), it.toUid.lowercase(), it.fromName.lowercase(), it.toName.lowercase()) }.toSet()
                    val cloudOutgoingKeys = outgoing.flatMap { listOf(it.toUid.lowercase(), it.toName.lowercase()) }.toSet()
                    val extraLocalFriends = localAcceptedKeys.filter { it.lowercase() !in cloudFriendKeys }
                    val extraLocalPending = localPendingKeys.filter {
                        it.lowercase() !in cloudFriendKeys && it.lowercase() !in cloudOutgoingKeys
                    }
                    if (extraLocalFriends.isNotEmpty()) {
                        items(extraLocalFriends, key = { "lf_$it" }) { fKey ->
                            val info = directory.firstOrNull {
                                it.uid.equals(fKey, ignoreCase = true) || it.displayName.equals(fKey, ignoreCase = true)
                            }
                            val fName = info?.displayName ?: fKey.removePrefix("local:")
                            val isOnline = info?.isOnline == true
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xAA052440))
                                    .border(1.dp, Color(0x4438C8FF), RoundedCornerShape(10.dp))
                                    .clickable {
                                        val acc = info?.toAccountEntity() ?: AccountEntity(
                                            id = -1, username = fName.take(16), displayName = fName,
                                            passwordSalt = "", passwordHash = "", role = "JUGADOR"
                                        )
                                        onViewProfile(acc, info?.uid ?: fKey, info?.maskedEmail?.takeIf { it.isNotBlank() })
                                    }
                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0B3F6B))
                                        .border(1.2.dp, if (isOnline) SharkEmerald else Color.Gray, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(fName.take(1).uppercase(), color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.sp)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(fName, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (isOnline) "EN LÍNEA" else "DESCONECTADO",
                                        color = if (isOnline) SharkEmerald else Color(0xFF7B9AB0),
                                        fontSize = 7.8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x883A0B14))
                                        .border(1.dp, SharkRuby, RoundedCornerShape(6.dp))
                                        .clickable { onCancelOrRemoveFriend("", fKey, fName) }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text("×", color = Color(0xFFFF8A80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (extraLocalPending.isNotEmpty() && outgoing.isEmpty()) {
                        item {
                            Text(
                                if (lang == "EN") "SENT REQUESTS" else "ENVIADAS",
                                color = SharkGold,
                                fontFamily = SharkDisplayFont,
                                fontSize = 9.5.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    if (extraLocalPending.isNotEmpty()) {
                        items(extraLocalPending, key = { "lp_$it" }) { fKey ->
                            val info = directory.firstOrNull {
                                it.uid.equals(fKey, ignoreCase = true) || it.displayName.equals(fKey, ignoreCase = true)
                            }
                            val fName = info?.displayName ?: fKey.removePrefix("local:")
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x99302404))
                                    .border(1.dp, SharkGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        val acc = info?.toAccountEntity() ?: AccountEntity(
                                            id = -1, username = fName.take(16), displayName = fName,
                                            passwordSalt = "", passwordHash = "", role = "JUGADOR"
                                        )
                                        onViewProfile(acc, info?.uid ?: fKey, info?.maskedEmail?.takeIf { it.isNotBlank() })
                                    }
                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(fName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("⏳ Espera confirmación · \"No amigos\"", color = SharkGold, fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x883A0B14))
                                        .border(1.dp, SharkRuby, RoundedCornerShape(6.dp))
                                        .clickable { onCancelOrRemoveFriend("", "pending:$fKey", fName) }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text("×", color = Color(0xFFFF8A80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (extraLocalFriends.isEmpty() && extraLocalPending.isEmpty() && acceptedRequests.isEmpty() && incoming.isEmpty() && outgoing.isEmpty()) {
                        item {
                            Text(
                                if (lang == "EN") "Search real players above to add friends." else "Busca jugadores reales arriba para agregar amigos.",
                                color = TextSecondary,
                                fontSize = 9.5.sp,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            )
                        }
                    }

                    // INCOMING REQUESTS ("SOLICITUDES")
                    if (incoming.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (lang == "EN") "REQUESTS" else "SOLICITUDES",
                                    color = SharkCyan,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 10.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SharkCyan)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text("${incoming.size}", color = Color(0xFF011524), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        items(incoming, key = { "in_${it.id}" }) { req ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xCC062845))
                                    .border(1.dp, SharkCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(req.fromName.ifBlank { "Jugador" }, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("No amigos · Quiere agregarte", color = TextSecondary, fontSize = 7.5.sp, maxLines = 1)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SharkEmerald)
                                        .clickable { onRespondFriendRequest(req.id, true) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text("ACEPTAR", color = Color(0xFF011B0C), fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SharkRuby)
                                        .clickable { onRespondFriendRequest(req.id, false) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text("RECHAZAR", color = Color.White, fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    // OUTGOING PENDING ("ENVIADAS" -> "Espera confirmación · No amigos")
                    if (outgoing.isNotEmpty()) {
                        item {
                            Text(
                                if (lang == "EN") "SENT REQUESTS" else "ENVIADAS",
                                color = SharkGold,
                                fontFamily = SharkDisplayFont,
                                fontSize = 9.5.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(outgoing, key = { "out_${it.id}" }) { req ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x99302404))
                                    .border(1.dp, SharkGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(req.toName.ifBlank { "Jugador" }, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("⏳ Espera confirmación · \"No amigos\"", color = SharkGold, fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x883A0B14))
                                        .border(1.dp, SharkRuby, RoundedCornerShape(6.dp))
                                        .clickable { onCancelOrRemoveFriend(req.id, req.toUid, req.toName) }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text("×", color = Color(0xFFFF8A80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Footer: TU CÓDIGO: SHARK-XXXX + COPIAR
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xCC021526))
                    .border(1.dp, Color(0x5538C8FF), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Text(
                    if (copiedCode) "✓ COPIADO: $myCode" else "TU CÓDIGO: $myCode",
                    color = if (copiedCode) SharkEmerald else Color(0xFFD6EEFF),
                    fontSize = 8.8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF0A4B75))
                        .border(1.dp, SharkCyan, RoundedCornerShape(7.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(myCode))
                            copiedCode = true
                        }
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(11.dp))
                    Text("COPIAR", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        } else {
            // LIVE CHAT TAB
            val listState = rememberLazyListState()
            val recent = remember(globalChat) { globalChat.takeLast(40) }
            LaunchedEffect(recent.size) {
                if (recent.isNotEmpty()) listState.animateScrollToItem(recent.lastIndex)
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(recent, key = { "${it.id}_${it.timestamp}" }) { msg ->
                    val cleanSender = msg.senderName.replace(" ☁", "").trim()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (msg.isBroadcast) Color(0xCC3B2002) else Color(0x9906243E))
                            .border(
                                1.dp,
                                if (msg.isBroadcast) SharkGold.copy(alpha = 0.5f) else Color(0x2238C8FF),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                if (cleanSender.isBlank()) return@clickable
                                val dirMatch = directory.firstOrNull {
                                    it.displayName.equals(cleanSender, ignoreCase = true) ||
                                        it.uid.equals(cleanSender, ignoreCase = true) ||
                                        (msg.senderRole.equals("CREADOR", ignoreCase = true) && it.role.equals("CREADOR", ignoreCase = true))
                                }
                                val localMatch = localAccounts.firstOrNull {
                                    it.displayName.equals(cleanSender, ignoreCase = true) ||
                                        it.username.equals(cleanSender, ignoreCase = true)
                                }
                                when {
                                    dirMatch != null -> onViewProfile(
                                        dirMatch.toAccountEntity(),
                                        dirMatch.uid,
                                        dirMatch.maskedEmail.takeIf { it.isNotBlank() }
                                    )
                                    localMatch != null -> onViewProfile(
                                        localMatch,
                                        localMatch.username,
                                        localMatch.maskedEmail.takeIf { it.isNotBlank() }
                                    )
                                    else -> onViewProfile(
                                        AccountEntity(
                                            id = -1,
                                            username = cleanSender.take(18),
                                            displayName = cleanSender,
                                            passwordSalt = "",
                                            passwordHash = "",
                                            role = msg.senderRole.ifBlank { "JUGADOR" }
                                        ),
                                        cleanSender,
                                        null
                                    )
                                }
                            }
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            AnimatedRoleTagBadge(role = msg.senderRole, compact = true)
                            Text(msg.senderName, color = if (msg.isBroadcast) SharkGold else SharkCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(msg.text, color = TextPrimary, fontSize = 9.8.sp, lineHeight = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                BasicTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    singleLine = true,
                    cursorBrush = SolidColor(SharkCyan),
                    textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xCC02111E))
                        .border(1.dp, SharkCyan.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                        .padding(horizontal = 9.dp)
                        .testTag("friends_chat_input"),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (chatInput.isEmpty()) {
                                Text("Escribe un mensaje...", color = TextSecondary, fontSize = 9.5.sp)
                            }
                            inner()
                        }
                    }
                )
                IconButton(
                    onClick = {
                        val txt = chatInput.trim()
                        if (txt.isNotEmpty()) {
                            onSendChat(txt)
                            chatInput = ""
                        }
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(SharkCyan)
                        .testTag("friends_chat_send")
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Color(0xFF011627), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
