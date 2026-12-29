package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.SettingsEntity
import com.example.data.ShopCosmetic
import com.example.game.SharkRenderer.drawShark
import com.example.game.rememberSharkSprites
import com.example.ui.components.BackPillButton
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GlossyMenuButton
import com.example.ui.components.formatNumber
import com.example.ui.components.isPrivilegedRole
import com.example.ui.theme.GlassPanelBg
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkGoldDark
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ShopScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    initialTab: String = "SHARKS",
    statusMessage: String?,
    onBuyShark: (String, Boolean) -> Unit,
    onEquipShark: (String) -> Unit,
    onUpgradeShark: (String, String) -> Unit,
    onBuyCosmetic: (ShopCosmetic, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    var tab by remember { mutableStateOf(initialTab) }
    var selectedSharkId by remember { mutableStateOf(account.selectedSharkId) }
    val sharkSprites = rememberSharkSprites()
    val unlockedSharks = remember(account.unlockedSharksCsv) {
        account.unlockedSharksCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    val upgradesMap = remember(account.sharkUpgradesCsv) {
        GameCatalog.parseUpgrades(account.sharkUpgradesCsv)
    }

    val listState = rememberLazyListState()
    val centerScroll = rememberScrollState()
    val rightScroll = rememberScrollState()
    val scope = rememberCoroutineScope()

    val infinite = rememberInfiniteTransition(label = "shop_swim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    val isStaff = isPrivilegedRole(account.role)
    val visibleSharks = remember(isStaff) {
        GameCatalog.sharks.filter { !it.staffOnly || isStaff }
    }
    val selectedShark = GameCatalog.sharkById(selectedSharkId).let { s ->
        if (s.staffOnly && !isStaff) GameCatalog.sharks.first() else s
    }
    val isUnlocked = unlockedSharks.contains(selectedShark.id)
    val isEquipped = account.selectedSharkId == selectedShark.id
    val isOmega = selectedShark.isOmega
    val isGod = selectedShark.isGod
    val isMegaGod = selectedShark.isMegaGod
    val isCreatorBoss = selectedShark.isCreatorBoss
    val (dmgLv, hpLv, spdLv) = upgradesMap[selectedShark.id] ?: Triple(1, 1, 1)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_shop_shark),
            contentDescription = "Shop background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Color(0xC202192E)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // TOP HEADER: Back + Title + Scrollable Tabs + Currencies
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                    Text(
                        if (lang == "EN") "SHOP" else "TIENDA",
                        color = Color.White, fontFamily = SharkDisplayFont, fontSize = 22.sp
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "SHARKS" to (if (lang == "EN") "SHARKS (${visibleSharks.size})" else "TIBURONES (${visibleSharks.size})"),
                        "SKIN" to "SKINS",
                        "TRAIL" to (if (lang == "EN") "TRAILS" else "ESTELAS"),
                        "DECOR" to "DECORS",
                        "BOOSTER" to (if (lang == "EN") "BOOSTS" else "EXTRAS")
                    ).forEach { (id, label) ->
                        val active = tab == id
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (active) SharkCyan else GlassPanelBg)
                                .border(1.5.dp, if (active) Color.White else GlassPanelBorder, RoundedCornerShape(18.dp))
                                .clickable { tab = id }
                                .padding(horizontal = 12.dp)
                                .testTag("shop_tab_$id"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                color = if (active) Color(0xFF011627) else TextPrimary,
                                fontFamily = SharkHeadingFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurrencyPill(value = account.coins, isGems = false)
                    CurrencyPill(value = account.gems, isGems = true)
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = statusMessage,
                    color = SharkGold,
                    fontFamily = SharkHeadingFont,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCC04233E))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            if (tab == "SHARKS") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // LEFT: All 16 sharks with visible scrollbar track + thumb AND quick Up/Down buttons!
                    Column(modifier = Modifier.width(220.dp).fillMaxHeight()) {
                        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("shop_sharks_list"),
                                contentPadding = PaddingValues(bottom = 14.dp, end = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(visibleSharks, key = { it.id }) { shark ->
                                    val selected = shark.id == selectedShark.id
                                    val owned = unlockedSharks.contains(shark.id)
                                    val omega = shark.isOmega
                                    val god = shark.isGod
                                    val megaGod = shark.isMegaGod
                                    val bossOnly = shark.isCreatorBoss
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(82.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (selected) Brush.verticalGradient(listOf(Color(0xFF0A4F7A), Color(0xFF042744)))
                                                else if (bossOnly) Brush.verticalGradient(listOf(Color(0xEE660018), Color(0xEE1A0006)))
                                                else if (megaGod) Brush.verticalGradient(listOf(Color(0xEE36095E), Color(0xEE0D052E)))
                                                else if (god) Brush.verticalGradient(listOf(Color(0xDD4A0E6B), Color(0xDD1A0526)))
                                                else if (omega) Brush.verticalGradient(listOf(Color(0xCC2E1042), Color(0xCC0A192E)))
                                                else Brush.verticalGradient(listOf(GlassPanelBg, Color(0xCC031426)))
                                            )
                                            .border(
                                                width = if (selected) 2.5.dp else if (bossOnly || megaGod || god) 1.9.dp else 1.2.dp,
                                                color = if (selected) SharkCyan else if (bossOnly) Color(0xFFFF1744) else if (megaGod) Color(0xFF00FFFF) else if (god) Color(0xFFFFEA00) else if (omega) SharkGold else GlassPanelBorder,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { selectedSharkId = shark.id }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                            .testTag("shark_card_${shark.id}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Canvas(modifier = Modifier.size(72.dp, 50.dp)) {
                                                drawShark(
                                                    spec = shark,
                                                    sprites = sharkSprites,
                                                    center = Offset(size.width * 0.5f, size.height * 0.52f),
                                                    scale = if (bossOnly || megaGod) 0.19f else if (god) 0.22f else 0.27f,
                                                    swimPhase = if (selected || bossOnly || megaGod) phase else 0f
                                                )
                                            }
                                            Spacer(Modifier.width(4.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    (if (bossOnly) "☠ " else if (megaGod) "👑 " else if (god) "⚡ " else if (omega) "★ " else "") +
                                                        (if (lang == "EN") shark.nameEn else shark.nameEs),
                                                    color = if (bossOnly) Color(0xFFFF8A80) else if (megaGod) Color(0xFF84FFFF) else if (god) Color(0xFFFFEA00) else if (omega) SharkGold else Color.White,
                                                    fontFamily = SharkHeadingFont,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 2
                                                )
                                                Text(
                                                    if (owned) (if (lang == "EN") "OWNED" else "TUYO")
                                                    else if (bossOnly) "SOLO STAFF/GM"
                                                    else "🪙 ${formatNumber(shark.priceCoins)}",
                                                    color = if (owned) SharkEmerald else if (bossOnly) Color(0xFFFFD600) else SharkGold,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (!owned && !bossOnly && (omega || god)) {
                                                    Text("💎 ${formatNumber(shark.priceGems)}", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            if (owned) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Owned", tint = SharkEmerald, modifier = Modifier.size(15.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Crisp Visible Vertical Scrollbar Track & Thumb!
                            val totalItems = visibleSharks.size.coerceAtLeast(1)
                            val firstIdx = listState.firstVisibleItemIndex.toFloat()
                            val thumbFraction = (firstIdx / (totalItems - 3).coerceAtLeast(1)).coerceIn(0f, 1f)
                            Canvas(
                                modifier = Modifier
                                    .width(8.dp)
                                    .fillMaxHeight()
                                    .padding(vertical = 4.dp)
                            ) {
                                drawRoundRect(Color(0x55FFFFFF), cornerRadius = CornerRadius(4f, 4f))
                                val thumbH = (size.height * 0.24f).coerceAtLeast(28f)
                                val thumbY = (size.height - thumbH) * thumbFraction
                                drawRoundRect(
                                    color = SharkCyan,
                                    topLeft = Offset(0f, thumbY),
                                    size = Size(size.width, thumbH),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                            }
                        }

                        // Direct Scroll Up / Down Buttons under the list so scrolling is unmistakable!
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xCC063256))
                                    .border(1.dp, SharkCyan, RoundedCornerShape(8.dp))
                                    .clickable {
                                        scope.launch {
                                            val target = (listState.firstVisibleItemIndex - 3).coerceAtLeast(0)
                                            listState.animateScrollToItem(target)
                                        }
                                    }
                                    .testTag("shop_scroll_up")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = SharkCyan, modifier = Modifier.size(16.dp))
                                    Text(if (lang == "EN") "UP" else "SUBIR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xCC063256))
                                    .border(1.dp, SharkCyan, RoundedCornerShape(8.dp))
                                    .clickable {
                                        scope.launch {
                                            val target = (listState.firstVisibleItemIndex + 3).coerceAtMost(visibleSharks.lastIndex)
                                            listState.animateScrollToItem(target)
                                        }
                                    }
                                    .testTag("shop_scroll_down")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = SharkCyan, modifier = Modifier.size(16.dp))
                                    Text(if (lang == "EN") "DOWN" else "BAJAR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // CENTER: Vertically Scrollable Showcase + Visible Scrollbar Indicator
                    Row(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isCreatorBoss) Brush.verticalGradient(listOf(Color(0xAA6B0018), Color(0xCC120006)))
                                    else if (isMegaGod) Brush.verticalGradient(listOf(Color(0xAA3A0968), Color(0xCC060D28)))
                                    else if (isGod) Brush.verticalGradient(listOf(Color(0x994F0D73), Color(0xBB091224)))
                                    else if (isOmega) Brush.verticalGradient(listOf(Color(0x88361152), Color(0xAA021526)))
                                    else Brush.verticalGradient(listOf(Color(0x66063459), Color(0x99021526)))
                                )
                                .border(
                                    if (isCreatorBoss || isMegaGod || isGod) 2.2.dp else 1.8.dp,
                                    if (isCreatorBoss) Color(0xFFFF1744) else if (isMegaGod) Color(0xFF00FFFF) else if (isGod) Color(0xFFFFEA00) else if (isOmega) SharkGold else GlassPanelBorder,
                                    RoundedCornerShape(18.dp)
                                )
                                .verticalScroll(centerScroll)
                                .padding(14.dp)
                                .testTag("shop_center_scroll"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (isCreatorBoss) {
                                Text(
                                    if (lang == "EN") "☠ EXCLUSIVE BOSS • CREATOR / GM / STAFF ☠" else "☠ BOSS EXCLUSIVO • CREADOR / GM / STAFF ☠",
                                    color = Color(0xFFFFEA00),
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 10.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xCC7F0000))
                                        .border(1.2.dp, Color(0xFFFFEA00), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                            } else if (isMegaGod) {
                                Text(
                                    if (lang == "EN") "👑 MEGA GOD • EXTREME POWER 👑" else "👑 MEGA DIOS • PODER EXTREMO 👑",
                                    color = Color(0xFF84FFFF),
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xCC2A006B))
                                        .border(1.2.dp, Color(0xFF00FFFF), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                            } else if (isGod) {
                                Text(
                                    if (lang == "EN") "⚡ SUPREME GOD • OP POWERS ⚡" else "⚡ DIOS SUPREMO • PODERES ROTOS ⚡",
                                    color = Color(0xFFFFEA00),
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xAA5A008F))
                                        .border(1.dp, Color(0xFFFFEA00), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                            } else if (isOmega) {
                                Text(
                                    "★ OMEGA EVOLUTION ★",
                                    color = SharkGold,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SharkPurple.copy(alpha = 0.55f))
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                if (lang == "EN") selectedShark.nameEn.uppercase() else selectedShark.nameEs.uppercase(),
                                color = if (isGod) Color(0xFFFFF59D) else Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = 23.sp
                            )
                            Text(
                                if (lang == "EN") selectedShark.descEn else selectedShark.descEs,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            if (isGod) {
                                Text(
                                    if (lang == "EN") "Big in match • Small in lobby" else "Grande en juego • Pequeño en lobby",
                                    color = SharkCyan,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                val totalStars = if (isCreatorBoss) 8 else if (isMegaGod) 7 else if (isGod) 6 else 5
                                repeat(totalStars) { idx ->
                                    Text(
                                        if (isCreatorBoss) "☠" else if (isMegaGod) "👑" else if (isGod) "⚡" else "▲",
                                        color = if (idx < selectedShark.tier) (if (isCreatorBoss) Color(0xFFFF1744) else if (isMegaGod) Color(0xFF00FFFF) else if (isGod) Color(0xFFFFEA00) else SharkGold) else Color(0x55FFFFFF),
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(166.dp)
                            ) {
                                drawShark(
                                    spec = selectedShark,
                                    sprites = sharkSprites,
                                    skinId = account.selectedSkinId,
                                    decorId = account.selectedDecorId,
                                    center = Offset(size.width * 0.5f, size.height * 0.52f + sin(phase) * 7f),
                                    scale = (size.width / 295f).coerceIn(1.02f, 1.48f) * (if (isGod) 0.9f else 1f),
                                    swimPhase = phase * 2f,
                                    biteAmount = 0.16f + sin(phase * 2f).coerceAtLeast(0f) * 0.16f
                                )
                            }

                            Spacer(Modifier.height(6.dp))
                            StatBarRow(
                                label = if (lang == "EN") "DAMAGE" else "DAÑO",
                                icon = Icons.Rounded.Whatshot,
                                level = dmgLv,
                                value = (selectedShark.baseDamage * (1f + (dmgLv - 1) * 0.16f)).toInt(),
                                maxVal = if (isCreatorBoss) 18500 else if (isMegaGod) 10500 else if (isGod) 3200 else 900,
                                barColor = SharkRuby,
                                canUpgrade = isUnlocked && dmgLv < GameCatalog.MAX_UPGRADE_LEVEL,
                                onUpgrade = { onUpgradeShark(selectedShark.id, "DMG") }
                            )
                            Spacer(Modifier.height(5.dp))
                            StatBarRow(
                                label = if (lang == "EN") "SPEED" else "VELOCIDAD",
                                icon = Icons.Rounded.Speed,
                                level = spdLv,
                                value = (selectedShark.baseSpeed * (1f + (spdLv - 1) * 0.08f)).toInt(),
                                maxVal = if (isCreatorBoss) 580 else if (isMegaGod) 480 else if (isGod) 380 else 260,
                                barColor = SharkCyan,
                                canUpgrade = isUnlocked && spdLv < GameCatalog.MAX_UPGRADE_LEVEL,
                                onUpgrade = { onUpgradeShark(selectedShark.id, "SPD") }
                            )
                            Spacer(Modifier.height(5.dp))
                            StatBarRow(
                                label = if (lang == "EN") "HEALTH" else "VIDA",
                                icon = Icons.Rounded.Favorite,
                                level = hpLv,
                                value = (selectedShark.baseHealth * (1f + (hpLv - 1) * 0.18f)).toInt(),
                                maxVal = if (isCreatorBoss) 98000 else if (isMegaGod) 48000 else if (isGod) 14000 else 3200,
                                barColor = SharkEmerald,
                                canUpgrade = isUnlocked && hpLv < GameCatalog.MAX_UPGRADE_LEVEL,
                                onUpgrade = { onUpgradeShark(selectedShark.id, "HP") }
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x88031A30))
                                    .border(1.dp, SharkGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.FlashOn, contentDescription = null, tint = SharkGold, modifier = Modifier.size(16.dp))
                                Text(
                                    "${if (lang == "EN") "POWERS" else "PODERES"}: ${if (lang == "EN") selectedShark.primaryPower.nameEn else selectedShark.primaryPower.nameEs}  •  ${if (lang == "EN") selectedShark.secondaryPower.nameEn else selectedShark.secondaryPower.nameEs}",
                                    color = SharkGold, fontFamily = SharkHeadingFont, fontSize = 10.sp
                                )
                            }
                            Spacer(Modifier.height(22.dp))
                        }

                        // Visible scrollbar indicator for Center Showcase
                        if (centerScroll.maxValue > 0) {
                            Spacer(Modifier.width(4.dp))
                            Canvas(
                                modifier = Modifier
                                    .width(6.dp)
                                    .fillMaxHeight()
                                    .padding(vertical = 8.dp)
                            ) {
                                drawRoundRect(Color(0x44FFFFFF), cornerRadius = CornerRadius(3f, 3f))
                                val frac = (centerScroll.value.toFloat() / centerScroll.maxValue.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val thumbH = (size.height * 0.35f).coerceAtLeast(24f)
                                drawRoundRect(
                                    color = if (isOmega) SharkGold else SharkCyan,
                                    topLeft = Offset(0f, (size.height - thumbH) * frac),
                                    size = Size(size.width, thumbH),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                            }
                        }
                    }

                    // RIGHT: Vertically Scrollable Action Column
                    Column(
                        modifier = Modifier
                            .width(178.dp)
                            .fillMaxHeight()
                            .verticalScroll(rightScroll)
                            .padding(bottom = 14.dp)
                            .testTag("shop_actions_scroll"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!isUnlocked) {
                            if (isCreatorBoss) {
                                GlossyMenuButton(
                                    text = if (lang == "EN") "UNLOCK BOSS (FREE)" else "OBTENER BOSS GRATIS",
                                    icon = Icons.Rounded.Pets,
                                    topColor = Color(0xFFFF1744),
                                    bottomColor = Color(0xFF7F0000),
                                    height = 56.dp,
                                    fontSize = 12.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "btn_buy_shark_coins",
                                    onClick = { onBuyShark(selectedShark.id, false) }
                                )
                            } else {
                                GlossyMenuButton(
                                    text = "🪙 ${formatNumber(selectedShark.priceCoins)}",
                                    icon = Icons.Rounded.ShoppingCart,
                                    topColor = SharkGold,
                                    bottomColor = SharkGoldDark,
                                    height = 56.dp,
                                    fontSize = 14.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "btn_buy_shark_coins",
                                    onClick = { onBuyShark(selectedShark.id, false) }
                                )
                                GlossyMenuButton(
                                    text = "💎 ${formatNumber(selectedShark.priceGems)}",
                                    topColor = Color(0xFF29B6F6),
                                    bottomColor = Color(0xFF01579B),
                                    height = 48.dp,
                                    fontSize = 14.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "btn_buy_shark_gems",
                                    onClick = { onBuyShark(selectedShark.id, true) }
                                )
                            }
                        } else {
                            GlossyMenuButton(
                                text = if (lang == "EN") "UPGRADE DMG" else "MEJORAR DAÑO",
                                icon = Icons.Rounded.ArrowUpward,
                                topColor = SharkCyan,
                                bottomColor = SharkCyanDark,
                                height = 48.dp,
                                fontSize = 12.sp,
                                subtitle = if (dmgLv >= GameCatalog.MAX_UPGRADE_LEVEL) "MAX" else "Nv.$dmgLv/${GameCatalog.MAX_UPGRADE_LEVEL}",
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "btn_upg_dmg",
                                onClick = { onUpgradeShark(selectedShark.id, "DMG") }
                            )
                            GlossyMenuButton(
                                text = if (lang == "EN") "UPGRADE HP" else "MEJORAR VIDA",
                                icon = Icons.Rounded.ArrowUpward,
                                topColor = SharkCyan,
                                bottomColor = SharkCyanDark,
                                height = 48.dp,
                                fontSize = 12.sp,
                                subtitle = if (hpLv >= GameCatalog.MAX_UPGRADE_LEVEL) "MAX" else "Nv.$hpLv/${GameCatalog.MAX_UPGRADE_LEVEL}",
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "btn_upg_hp",
                                onClick = { onUpgradeShark(selectedShark.id, "HP") }
                            )
                            GlossyMenuButton(
                                text = if (lang == "EN") "UPGRADE SPD" else "MEJORAR VEL.",
                                icon = Icons.Rounded.ArrowUpward,
                                topColor = SharkCyan,
                                bottomColor = SharkCyanDark,
                                height = 48.dp,
                                fontSize = 12.sp,
                                subtitle = if (spdLv >= GameCatalog.MAX_UPGRADE_LEVEL) "MAX" else "Nv.$spdLv/${GameCatalog.MAX_UPGRADE_LEVEL}",
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "btn_upg_spd",
                                onClick = { onUpgradeShark(selectedShark.id, "SPD") }
                            )
                        }

                        GlossyMenuButton(
                            text = if (isEquipped) (if (lang == "EN") "EQUIPPED" else "EQUIPADO")
                            else (if (lang == "EN") "EQUIP" else "EQUIPAR"),
                            icon = Icons.Rounded.Pets,
                            topColor = if (isEquipped) Color(0xFF455A64) else SharkEmerald,
                            bottomColor = if (isEquipped) Color(0xFF263238) else SharkEmeraldDark,
                            height = 56.dp,
                            fontSize = 15.sp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "btn_equip_shark",
                            onClick = { if (isUnlocked) onEquipShark(selectedShark.id) }
                        )
                    }
                }
            } else {
                // Scrollable COSMETICS / BOOSTERS GRID
                val list = when (tab) {
                    "SKIN" -> GameCatalog.skins
                    "TRAIL" -> GameCatalog.trails
                    "DECOR" -> GameCatalog.decors
                    else -> GameCatalog.boosters
                }
                val unlockedSet = when (tab) {
                    "SKIN" -> account.unlockedSkinsCsv.split(",").toSet()
                    "TRAIL" -> account.unlockedTrailsCsv.split(",").toSet()
                    "DECOR" -> account.unlockedDecorsCsv.split(",").toSet()
                    else -> emptySet()
                }
                val equippedId = when (tab) {
                    "SKIN" -> account.selectedSkinId
                    "TRAIL" -> account.selectedTrailId
                    "DECOR" -> account.selectedDecorId
                    else -> ""
                }
                val boosterQty = GameCatalog.parseBoosters(account.activeBoostersCsv)
                val cosmeticListState = androidx.compose.runtime.key(tab) { rememberLazyListState() }

                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        LazyColumn(
                            state = cosmeticListState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("shop_cosmetics_list"),
                            contentPadding = PaddingValues(bottom = 16.dp, end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(list, key = { it.id }) { item ->
                        val owned = unlockedSet.contains(item.id)
                        val equipped = equippedId == item.id
                        val qty = boosterQty[item.id] ?: 0
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPanelBg)
                                .border(1.5.dp, if (equipped) SharkEmerald else GlassPanelBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                val rColor = if (item.rarity.isNotBlank()) com.example.game.TrailRenderer.rarityColor(item.rarity) else Color.White
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(item.colorPrimary, item.colorSecondary)))
                                        .border(if (item.rarity == "OP" || item.rarity == "MÍTICA") 2.6.dp else 2.dp, rColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (item.previewEmoji.isNotBlank()) {
                                        Text(item.previewEmoji, fontSize = 20.sp)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            (if (lang == "EN") item.nameEn else item.nameEs) + if (qty > 0) " (×$qty)" else "",
                                            color = Color.White, fontFamily = SharkDisplayFont, fontSize = 14.5.sp,
                                            maxLines = 1
                                        )
                                        if (item.rarity.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(rColor.copy(alpha = 0.2f))
                                                    .border(1.dp, rColor, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    item.rarity,
                                                    color = rColor,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        if (lang == "EN") item.descEn else item.descEs,
                                        color = TextSecondary, fontSize = 11.sp,
                                        maxLines = 2
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (tab == "BOOSTER") {
                                    GlossyMenuButton(
                                        text = "💎 ${formatNumber(item.priceGems)} ${if (lang == "EN") "GEMS" else "GEMAS"}",
                                        topColor = SharkCyan,
                                        bottomColor = SharkCyanDark,
                                        height = 42.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier.width(136.dp),
                                        testTag = "buy_booster_${item.id}",
                                        onClick = { onBuyCosmetic(item, true) }
                                    )
                                } else if (owned) {
                                    GlossyMenuButton(
                                        text = if (equipped) (if (lang == "EN") "EQUIPPED" else "EQUIPADO") else (if (lang == "EN") "EQUIP" else "EQUIPAR"),
                                        topColor = if (equipped) Color(0xFF455A64) else SharkEmerald,
                                        bottomColor = if (equipped) Color(0xFF263238) else SharkEmeraldDark,
                                        height = 42.dp, fontSize = 12.sp,
                                        modifier = Modifier.width(126.dp),
                                        onClick = { onBuyCosmetic(item, false) }
                                    )
                                } else {
                                    GlossyMenuButton(
                                        text = "🪙 ${formatNumber(item.priceCoins)}",
                                        topColor = SharkGold, bottomColor = SharkGoldDark,
                                        height = 42.dp, fontSize = 12.sp,
                                        modifier = Modifier.width(114.dp),
                                        onClick = { onBuyCosmetic(item, false) }
                                    )
                                    GlossyMenuButton(
                                        text = "💎 ${item.priceGems}",
                                        topColor = SharkCyan, bottomColor = SharkCyanDark,
                                        height = 42.dp, fontSize = 12.sp,
                                        modifier = Modifier.width(96.dp),
                                        onClick = { onBuyCosmetic(item, true) }
                                    )
                                }
                            }
                            }
                        }
                        }

                        // Visible Vertical Scrollbar Track & Thumb for SKINS / ESTELAS / DECORS / EXTRAS
                        val totalItems = list.size.coerceAtLeast(1)
                        val firstIdx = cosmeticListState.firstVisibleItemIndex.toFloat()
                        val maxScrollIndex = (totalItems - 3).coerceAtLeast(1)
                        val thumbFraction = (firstIdx / maxScrollIndex).coerceIn(0f, 1f)
                        Canvas(
                            modifier = Modifier
                                .width(10.dp)
                                .fillMaxHeight()
                                .padding(vertical = 4.dp)
                        ) {
                            drawRoundRect(Color(0x55FFFFFF), cornerRadius = CornerRadius(5f, 5f))
                            val thumbH = (size.height * (3f / totalItems).coerceIn(0.18f, 0.72f)).coerceAtLeast(28f)
                            val thumbY = (size.height - thumbH) * thumbFraction
                            drawRoundRect(
                                color = SharkCyan,
                                topLeft = Offset(0f, thumbY),
                                size = Size(size.width, thumbH),
                                cornerRadius = CornerRadius(5f, 5f)
                            )
                        }
                    }

                    // Quick SUBIR / BAJAR buttons under the list
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xCC063256))
                                .border(1.2.dp, SharkCyan, RoundedCornerShape(9.dp))
                                .clickable {
                                    scope.launch {
                                        val target = (cosmeticListState.firstVisibleItemIndex - 3).coerceAtLeast(0)
                                        cosmeticListState.animateScrollToItem(target)
                                    }
                                }
                                .testTag("shop_cosmetics_scroll_up")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = SharkCyan, modifier = Modifier.size(18.dp))
                                Text(if (lang == "EN") "SCROLL UP" else "SUBIR", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xCC063256))
                                .border(1.2.dp, SharkCyan, RoundedCornerShape(9.dp))
                                .clickable {
                                    scope.launch {
                                        val target = (cosmeticListState.firstVisibleItemIndex + 3).coerceAtMost(list.lastIndex.coerceAtLeast(0))
                                        cosmeticListState.animateScrollToItem(target)
                                    }
                                }
                                .testTag("shop_cosmetics_scroll_down")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = SharkCyan, modifier = Modifier.size(18.dp))
                                Text(if (lang == "EN") "SCROLL DOWN" else "BAJAR", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBarRow(
    label: String,
    icon: ImageVector,
    level: Int,
    value: Int,
    maxVal: Int,
    barColor: Color,
    canUpgrade: Boolean,
    onUpgrade: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, contentDescription = null, tint = barColor, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White, fontFamily = SharkHeadingFont, fontSize = 10.sp, modifier = Modifier.width(64.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(13.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF0A1D2F))
                .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(6.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value.toFloat() / maxVal).coerceIn(0.08f, 1f))
                    .height(13.dp)
                    .background(Brush.horizontalGradient(listOf(barColor.copy(alpha = 0.8f), barColor)))
            )
        }
        Spacer(Modifier.width(6.dp))
        Text("$value", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp, modifier = Modifier.width(42.dp))
        if (canUpgrade) {
            Text(
                "Nv.$level",
                color = SharkGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onUpgrade)
            )
        }
    }
}
