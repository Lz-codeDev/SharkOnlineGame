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
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.SettingsEntity
import com.example.game.SharkRenderer.drawShark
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
    onOpenAuth: () -> Unit,
    onUpdateDisplayName: (String) -> Unit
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
    var draftName by remember(account.displayName, account.username) {
        mutableStateOf(account.displayName.ifBlank { account.username })
    }

    val activeShark = GameCatalog.sharkById(account.selectedSharkId)
    val server = GameCatalog.serverById(settings.activeServerId)
    val league = GameCatalog.leagueForMmr(account.rankedMmr)
    val xpNeeded = GameCatalog.xpForLevel(account.level)
    val xpProgress = (account.xp.toFloat() / xpNeeded).coerceIn(0f, 1f)
    val isStaff = account.role == "CREADOR" || account.role == "STAFF" || account.role == "MOD"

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
                drawShark(
                    spec = activeShark,
                    sprites = sharkSprites,
                    skinId = account.selectedSkinId,
                    decorId = account.selectedDecorId,
                    center = Offset(size.width * 0.48f, size.height * 0.64f + bob),
                    angleRad = sin(animTime * 0.9f) * 0.05f,
                    scale = (size.minDimension / 245f).coerceIn(0.85f, 1.55f) * lobbyScaleFactor,
                    swimPhase = animTime * 3.8f,
                    biteAmount = 0.12f + (sin(animTime * 2.2f) * 0.08f).coerceAtLeast(0f)
                )
            }
        }

        // MAIN HUD OVERLAY
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
                    IconButton(
                        onClick = onOpenChat,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GlassPanelBg)
                            .border(1.5.dp, GlassPanelBorder, CircleShape)
                            .testTag("btn_chat")
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = "Chat", tint = SharkCyan)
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
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = "Account",
                            tint = if (isStaff) SharkGold else SharkCyan,
                            modifier = Modifier.size(18.dp)
                        )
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
                // Hero Logo Title + Equipped Shark tag (positioned cleanly in upper-left away from shark)
                Column(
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
                }

                // Right Stack of Glossy Buttons matching Menu_8e305452.jpg
                Column(
                    modifier = Modifier.width(208.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    GlossyMenuButton(
                        text = if (lang == "EN") "SHOP" else "TIENDA",
                        icon = Icons.Rounded.ShoppingCart,
                        topColor = SharkPurple,
                        bottomColor = SharkPurpleDark,
                        height = 44.dp,
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_shop",
                        onClick = onOpenShop
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "PLAY" else "JUGAR",
                        icon = Icons.Rounded.PlayArrow,
                        topColor = SharkEmerald,
                        bottomColor = SharkEmeraldDark,
                        borderColor = Color(0xFFA5FFBD),
                        height = 50.dp,
                        fontSize = 19.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_play",
                        onClick = { showModeDialog = true }
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "MAPS" else "MAPAS",
                        icon = Icons.Rounded.Map,
                        topColor = SharkCyan,
                        bottomColor = SharkCyanDark,
                        height = 44.dp,
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_maps",
                        onClick = onOpenMaps
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "SERVERS" else "SERVIDORES",
                        icon = Icons.Rounded.Dns,
                        topColor = Color(0xFF00B8D4),
                        bottomColor = Color(0xFF005C73),
                        subtitle = server.name,
                        height = 42.dp,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_servers",
                        onClick = onOpenServers
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "RANKED" else "RANGOS",
                        icon = Icons.Rounded.EmojiEvents,
                        topColor = SharkGold,
                        bottomColor = SharkGoldDark,
                        height = 44.dp,
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_ranked",
                        onClick = onOpenRanked
                    )
                }
            }

            // BOTTOM BAR: Level/XP Bar left + Creator Panel + Codes right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Level & XP Progress Bar (matching bottom-left of Menu_8e305452.jpg!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPanelBg)
                        .border(1.5.dp, GlassPanelBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .clickable(onClick = onOpenSharks)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(SharkCyan, SharkCyanDark)))
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${account.level}", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 17.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "${if (lang == "EN") "LEVEL" else "NIVEL"} ${account.level}   •   ${account.xp} / $xpNeeded XP",
                            color = TextPrimary, fontFamily = SharkHeadingFont, fontSize = 11.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(190.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFF0A1D2F))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpProgress)
                                    .height(10.dp)
                                    .background(Brush.horizontalGradient(listOf(SharkCyan, Color(0xFF76FF03))))
                            )
                        }
                    }
                }

                // Bottom-Right: Creator/Mod Panel (ONLY visible to Creator/Staff/MOD!) + CANJEAR Button (visible to ALL roles!)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isStaff) {
                        GlossyMenuButton(
                            text = if (account.role == "MOD") "MOD PANEL" else if (lang == "EN") "CREATOR" else "CREADOR",
                            icon = Icons.Rounded.AdminPanelSettings,
                            topColor = if (account.role == "MOD") Color(0xFF00C853) else SharkRuby,
                            bottomColor = if (account.role == "MOD") Color(0xFF00642A) else Color(0xFF8C0D18),
                            borderColor = SharkGold,
                            height = 46.dp,
                            fontSize = 12.sp,
                            testTag = "menu_creator",
                            onClick = onOpenCreatorPanel
                        )
                    }
                    GlossyMenuButton(
                        text = if (lang == "EN") "REDEEM" else "CANJEAR",
                        icon = Icons.Rounded.CardGiftcard,
                        topColor = SharkAmber,
                        bottomColor = Color(0xFFB34700),
                        borderColor = SharkGold,
                        height = 46.dp,
                        fontSize = 13.sp,
                        testTag = "menu_codes",
                        onClick = onOpenCodes
                    )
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
                        text = if (lang == "EN") "SINGLE PLAYER (VS BOTS)" else "UN JUGADOR (VS BOTS)",
                        topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                        modifier = Modifier.fillMaxWidth(), height = 50.dp, testTag = "mode_single",
                        onClick = { showModeDialog = false; onPlay(GameMode.SINGLE_PLAYER) }
                    )
                    Spacer(Modifier.height(10.dp))
                    GlossyMenuButton(
                        text = if (lang == "EN") "MULTIPLAYER (${server.name})" else "MULTIJUGADOR (${server.name})",
                        topColor = SharkCyan, bottomColor = SharkCyanDark,
                        modifier = Modifier.fillMaxWidth(), height = 50.dp, testTag = "mode_multi",
                        onClick = { showModeDialog = false; onPlay(GameMode.MULTIPLAYER) }
                    )
                    Spacer(Modifier.height(10.dp))
                    GlossyMenuButton(
                        text = if (lang == "EN") "RANKED MODE • ${league.nameEn.uppercase()}" else "MODO RANKED • ${league.nameEs.uppercase()}",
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
        // PROFILE / RENAME MODAL
        if (showProfileDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB010B17))
                    .clickable { showProfileDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(380.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF0A3256), Color(0xFF041729))))
                        .border(2.dp, SharkCyan, RoundedCornerShape(22.dp))
                        .clickable(enabled = false) {}
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        if (lang == "EN") "MY PROFILE" else "MI PERFIL",
                        color = Color.White, fontFamily = SharkDisplayFont, fontSize = 20.sp
                    )
                    Text("ID: ${account.username}", color = SharkCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        label = { Text(if (lang == "EN") "Display Name" else "Nombre visible", color = TextSecondary, fontSize = 11.sp) },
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
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        GlossyMenuButton(
                            text = if (lang == "EN") "SAVE NAME" else "GUARDAR",
                            topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                            modifier = Modifier.weight(1f), height = 44.dp, fontSize = 13.sp,
                            testTag = "profile_save_name",
                            onClick = {
                                onUpdateDisplayName(draftName)
                                showProfileDialog = false
                            }
                        )
                        GlossyMenuButton(
                            text = if (lang == "EN") "SWITCH ID" else "CAMBIAR ID",
                            topColor = SharkCyan, bottomColor = SharkCyanDark,
                            modifier = Modifier.weight(1f), height = 44.dp, fontSize = 12.sp,
                            testTag = "profile_switch_account",
                            onClick = {
                                showProfileDialog = false
                                onOpenAuth()
                            }
                        )
                    }
                }
            }
        }
    }
}
