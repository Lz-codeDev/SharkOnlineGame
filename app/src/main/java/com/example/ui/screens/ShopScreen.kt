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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Phishing
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.SettingsEntity
import com.example.data.ShopCosmetic
import com.example.game.SharkRenderer.drawShark
import com.example.game.TrailRenderer
import com.example.game.rememberSharkSprites
import com.example.ui.components.AmbientBubblesOverlay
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
    onOpenLab: () -> Unit = {},
    firstPurchaseAvailable: Boolean = true,
    gemPromoActive: Boolean = false,
    gemPromoEndsAtMs: Long = 0L,
    spentTodayUsd: Double = 0.0,
    myPurchases: List<com.example.data.StorePurchaseRecord> = emptyList(),
    onPurchaseCurrencyPack: (com.example.data.CurrencyPackage, com.example.data.PaymentMethod) -> Unit = { _, _ -> },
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

    val infinite = rememberInfiniteTransition(label = "shop_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    val isStaff = isPrivilegedRole(account.role)
    val visibleSharks = remember(isStaff) {
        GameCatalog.sharks
            .filter { !it.staffOnly || isStaff }
            .sortedWith(
                compareBy(
                    { shopCategoryOrder(it) },
                    { it.challengeOnly },
                    { it.baseDamage },
                    { it.priceGems },
                    { it.priceCoins }
                )
            )
    }
    var activeTierChip by remember { mutableStateOf(-1) } // -1 = jump off / all visible in strict order
    val selectedIndex = visibleSharks.indexOfFirst { it.id == selectedSharkId }.coerceAtLeast(0)
    val selectedShark = visibleSharks.getOrElse(selectedIndex) { GameCatalog.sharks.first() }
    val isUnlocked = unlockedSharks.contains(selectedShark.id)
    val isEquipped = account.selectedSharkId == selectedShark.id
    val isOmega = selectedShark.isOmega
    val isGod = selectedShark.isGod
    val isMegaGod = selectedShark.isMegaGod
    val isCreatorBoss = selectedShark.isCreatorBoss
    val isInfected = selectedShark.isInfected
    val isDemon = selectedShark.isDemon
    val isOpLegendary = selectedShark.isOpLegendary
    val isPrehistoric = selectedShark.isPrehistoric
    val (dmgLv, hpLv, spdLv) = upgradesMap[selectedShark.id] ?: Triple(1, 1, 1)

    val accentColor = when {
        isCreatorBoss -> Color(0xFFFF2E55)
        isMegaGod -> Color(0xFF00F0FF)
        isGod -> Color(0xFFFFEA00)
        isPrehistoric -> Color(0xFF64FFDA)
        isOpLegendary -> Color(0xFFE040FB)
        isDemon -> Color(0xFFFF3D00)
        isInfected -> Color(0xFF00E676)
        isOmega -> Color(0xFFFFC107)
        else -> Color(0xFF00D4FF)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Clean atmospheric deep-ocean backdrop (avoids baked-in mockup text)
        Image(
            painter = painterResource(id = R.drawable.img_biome_coral),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xCC064673),
                        0.32f to Color(0xDD032645),
                        0.72f to Color(0xEA021830),
                        1f to Color(0xF5010E1E)
                    )
                )
        )
        // Underwater top sun rays
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rayBrush = Brush.linearGradient(
                colors = listOf(Color(0x286CE5FF), Color(0x006CE5FF)),
                start = Offset(size.width * 0.45f, 0f),
                end = Offset(size.width * 0.3f, size.height * 0.72f)
            )
            listOf(0.16f, 0.36f, 0.54f, 0.78f).forEachIndexed { idx, xFrac ->
                val drift = sin(phase + idx * 1.1f) * 18f
                val path = Path().apply {
                    moveTo(size.width * xFrac + drift, 0f)
                    lineTo(size.width * (xFrac + 0.08f) + drift, 0f)
                    lineTo(size.width * (xFrac - 0.06f) + drift, size.height * 0.78f)
                    lineTo(size.width * (xFrac - 0.14f) + drift, size.height * 0.78f)
                    close()
                }
                drawPath(path, brush = rayBrush)
            }
        }
        AmbientBubblesOverlay(timeSec = phase * 3f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            // ── TOP BAR: Circular Back + TIENDA wave header + Glass Category Tabs + Currencies ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Circular glossy cyan Back button (48.dp touch target)
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFF1976D2), Color(0xFF042244))
                                )
                            )
                            .border(
                                2.dp,
                                Brush.verticalGradient(listOf(Color(0xFF9DF0FF), Color(0xFF0091EA))),
                                CircleShape
                            )
                            .testTag("btn_back_shop")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (lang == "EN") "Back" else "Volver",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Cart icon + TIENDA title with cyan wave swoosh
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = Color(0xFF7BE8FF),
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = if (lang == "EN") "SHOP" else "TIENDA",
                                color = Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = 21.sp,
                                lineHeight = 20.sp,
                                letterSpacing = 1.sp
                            )
                            Canvas(modifier = Modifier.width(84.dp).height(6.dp)) {
                                val p = Path().apply {
                                    moveTo(0f, size.height * 0.7f)
                                    quadraticTo(size.width * 0.35f, 0f, size.width * 0.72f, size.height * 0.65f)
                                    quadraticTo(size.width * 0.9f, size.height, size.width, size.height * 0.4f)
                                }
                                drawPath(
                                    path = p,
                                    brush = Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF2979FF), Color.Transparent)),
                                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }
                }

                // Neon Glass Category Tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        Triple("SHARKS", if (lang == "EN") "SHARKS" else "TIBURONES", Icons.Rounded.Phishing),
                        Triple("SKIN", "SKINS", Icons.Rounded.TheaterComedy),
                        Triple("TRAIL", if (lang == "EN") "TRAILS" else "ESTELAS", Icons.Rounded.AutoAwesome),
                        Triple("DECOR", if (lang == "EN") "DECORS" else "DECORACIONES", Icons.Rounded.Park),
                        Triple("BOOSTER", if (lang == "EN") "EXTRAS" else "EXTRAS", Icons.Rounded.CardGiftcard),
                        Triple("STORE", if (lang == "EN") "TOP UP" else "RECARGAR", Icons.Rounded.ShoppingCart)
                    )
                    tabs.forEach { (id, label, icon) ->
                        val active = tab == id
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(46.dp)
                                .shadow(if (active) 10.dp else 0.dp, RoundedCornerShape(12.dp), ambientColor = Color(0xFF00E5FF), spotColor = Color(0xFF00E5FF))
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) Brush.verticalGradient(listOf(Color(0xFF17C8FF), Color(0xFF0268A8)))
                                    else Brush.verticalGradient(listOf(Color(0xCC0A2E4D), Color(0xDD04182D)))
                                )
                                .border(
                                    width = if (active) 2.dp else 1.2.dp,
                                    color = if (active) Color(0xFFB5F8FF) else Color(0x6640C4FF),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { tab = id }
                                .padding(horizontal = 11.dp, vertical = 4.dp)
                                .testTag("shop_tab_$id"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (active) Color.White else Color(0xFFBAE6FD),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = label,
                                    color = if (active) Color.White else Color(0xFFD9F2FF),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Right currency pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    CurrencyPill(value = account.coins, isGems = false)
                    CurrencyPill(value = account.gems, isGems = true)
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = statusMessage,
                    color = SharkGold,
                    fontFamily = SharkHeadingFont,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xD804233E))
                        .border(1.dp, SharkGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 2.dp)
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
                    // ── LEFT COLUMN: Rarity Order Chips + Shark Cards + ANTERIOR / SIGUIENTE ──
                    Column(modifier = Modifier.width(232.dp).fillMaxHeight()) {
                        // Quick-jump chips in exact order: NORMALES → RAROS → LEGENDARIOS → TÓXICOS → DEMONIOS → DIOSES → MEGA DIOSES
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SHOP_TIER_META.forEach { meta ->
                                val targetIdx = visibleSharks.indexOfFirst { shopCategoryOrder(it) == meta.order }
                                if (targetIdx >= 0) {
                                    val isCurrent = shopCategoryOrder(selectedShark) == meta.order || activeTierChip == meta.order
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isCurrent) meta.color.copy(alpha = 0.90f)
                                                else Color(0xCC06203B)
                                            )
                                            .border(
                                                1.dp,
                                                if (isCurrent) Color.White else meta.color.copy(alpha = 0.65f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                activeTierChip = meta.order
                                                selectedSharkId = visibleSharks[targetIdx].id
                                                scope.launch { listState.animateScrollToItem(targetIdx) }
                                            }
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (lang == "EN") meta.shortEn else meta.shortEs,
                                            color = if (isCurrent && meta.order in setOf(0, 2, 3, 5, 6)) Color(0xFF041426) else Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("shop_sharks_list"),
                                contentPadding = PaddingValues(top = 2.dp, bottom = 10.dp, end = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                itemsIndexed(visibleSharks, key = { _, s -> s.id }) { idx, shark ->
                                    val selected = shark.id == selectedShark.id
                                    val owned = unlockedSharks.contains(shark.id)
                                    val equippedCard = account.selectedSharkId == shark.id
                                    val catOrder = shopCategoryOrder(shark)
                                    val prevCatOrder = if (idx > 0) shopCategoryOrder(visibleSharks[idx - 1]) else -99
                                    val showCategoryHeader = catOrder != prevCatOrder
                                    val catMeta = SHOP_TIER_META.firstOrNull { it.order == catOrder }
                                    val cardBadge = when {
                                        shark.isCreatorBoss -> "BOSS" to Color(0xFFFF1744)
                                        shark.challengeOnly -> (if (lang == "EN") "MISSION" else "MISIÓN") to Color(0xFF00B8D4)
                                        catOrder == 6 -> (if (lang == "EN") "MEGA GOD" else "MEGA DIOS") to Color(0xFF00E5FF)
                                        catOrder == 5 -> (if (lang == "EN") "GOD" else "DIOS") to Color(0xFFFFAB00)
                                        catOrder == 4 -> (if (lang == "EN") "DEMON" else "DEMONIO") to Color(0xFFFF3D00)
                                        catOrder == 3 -> (if (lang == "EN") "TOXIC" else "TÓXICO") to Color(0xFF00C853)
                                        shark.isPrehistoric -> (if (lang == "EN") "PREHISTORIC" else "PREHISTÓRICO") to Color(0xFF00BFA5)
                                        shark.isOpLegendary -> "OP" to Color(0xFFE040FB)
                                        catOrder == 2 -> (if (lang == "EN") "LEGEND" else "LEGEND.") to Color(0xFFFF9100)
                                        catOrder == 1 -> (if (lang == "EN") "RARE" else "RARO") to Color(0xFF2979FF)
                                        else -> (if (lang == "EN") "NORMAL" else "NORMAL") to Color(0xFF607D8B)
                                    }

                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        if (showCategoryHeader && catMeta != null) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = if (idx == 0) 0.dp else 6.dp, bottom = 3.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(catMeta.color.copy(alpha = 0.24f))
                                                        .border(1.dp, catMeta.color, RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (lang == "EN") catMeta.labelEn else catMeta.labelEs,
                                                        color = catMeta.color,
                                                        fontFamily = SharkDisplayFont,
                                                        fontSize = 8.5.sp
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(1.dp)
                                                        .background(catMeta.color.copy(alpha = 0.45f))
                                                )
                                            }
                                        }
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = if (cardBadge != null) 6.dp else 0.dp)
                                                .height(72.dp)
                                                .shadow(
                                                    elevation = if (selected) 10.dp else 0.dp,
                                                    shape = RoundedCornerShape(14.dp),
                                                    ambientColor = if (selected) accentColor else Color.Transparent,
                                                    spotColor = if (selected) accentColor else Color.Transparent
                                                )
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    when {
                                                        selected -> Brush.horizontalGradient(listOf(Color(0xEE0D5F8F), Color(0xEE053257)))
                                                        shark.isCreatorBoss -> Brush.horizontalGradient(listOf(Color(0xEE5C0619), Color(0xEE1F0208)))
                                                        shark.isMegaGod -> Brush.horizontalGradient(listOf(Color(0xEE2B0B5C), Color(0xEE0D062E)))
                                                        shark.isGod -> Brush.horizontalGradient(listOf(Color(0xDD40105F), Color(0xDD140729)))
                                                        shark.isPrehistoric -> Brush.horizontalGradient(listOf(Color(0xEE083B3A), Color(0xEE051A24)))
                                                        shark.isOpLegendary -> Brush.horizontalGradient(listOf(Color(0xDD3D0B66), Color(0xDD12052E)))
                                                        shark.isDemon -> Brush.horizontalGradient(listOf(Color(0xDD520A04), Color(0xDD1E0302)))
                                                        shark.isInfected -> Brush.horizontalGradient(listOf(Color(0xDD063B22), Color(0xDD031A10)))
                                                        else -> Brush.horizontalGradient(listOf(Color(0xCC062849), Color(0xDD03172C)))
                                                    }
                                                )
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.3.dp,
                                                    color = when {
                                                        selected -> Color(0xFF75F5FF)
                                                        shark.isCreatorBoss -> Color(0xFFFF2E55)
                                                        shark.isMegaGod -> Color(0xFF00E5FF)
                                                        shark.isGod -> Color(0xFFFFEA00)
                                                        shark.isPrehistoric -> Color(0xFF64FFDA)
                                                        shark.isOpLegendary -> Color(0xFFE040FB)
                                                        shark.isDemon -> Color(0xFFFF3D00)
                                                        shark.isInfected -> Color(0xFF00E676)
                                                        shark.isOmega -> SharkGold
                                                        else -> Color(0x7736A8E8)
                                                    },
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .clickable { selectedSharkId = shark.id }
                                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                                .testTag("shark_card_${shark.id}")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                // Existing shark model preview
                                                Canvas(modifier = Modifier.size(68.dp, 48.dp)) {
                                                    drawShark(
                                                        spec = shark,
                                                        sprites = sharkSprites,
                                                        center = Offset(size.width * 0.5f, size.height * 0.52f),
                                                        scale = if (shark.isCreatorBoss || shark.isMegaGod) 0.19f else if (shark.isGod) 0.22f else 0.27f,
                                                        swimPhase = if (selected || shark.isCreatorBoss || shark.isMegaGod) phase else 0f
                                                    )
                                                }
                                                Spacer(Modifier.width(5.dp))
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = if (lang == "EN") shark.nameEn else shark.nameEs,
                                                        color = when {
                                                            shark.isCreatorBoss -> Color(0xFFFF9EA8)
                                                            shark.isMegaGod -> Color(0xFF84FFFF)
                                                            shark.isGod -> Color(0xFFFFF176)
                                                            shark.isPrehistoric -> Color(0xFF64FFDA)
                                                            shark.isOpLegendary -> Color(0xFFEA80FC)
                                                            shark.isDemon -> Color(0xFFFF9E80)
                                                            shark.isInfected -> Color(0xFF69F0AE)
                                                            shark.challengeOnly -> Color(0xFF80F8FF)
                                                            shark.isOmega -> Color(0xFFFFE082)
                                                            else -> Color.White
                                                        },
                                                        fontFamily = SharkHeadingFont,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(end = if (cardBadge != null) 66.dp else 0.dp)
                                                    )
                                                    if (equippedCard) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Rounded.Check,
                                                                contentDescription = null,
                                                                tint = Color(0xFF4CFF77),
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Text(
                                                                text = if (lang == "EN") "EQUIPPED" else "EQUIPADO",
                                                                color = Color(0xFF4CFF77),
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.ExtraBold
                                                            )
                                                        }
                                                    } else if (owned) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Rounded.CheckCircle,
                                                                contentDescription = null,
                                                                tint = Color(0xFF69F0AE),
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                            Text(
                                                                text = if (lang == "EN") "OWNED" else "TUYO",
                                                                color = Color(0xFF69F0AE),
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    } else if (shark.isCreatorBoss) {
                                                        Text(
                                                            text = "SOLO STAFF / GM",
                                                            color = Color(0xFFFFD600),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                    } else if (shark.challengeOnly) {
                                                        Text(
                                                            text = if (lang == "EN") "🔱 LAB MISSION" else "🔱 MISIÓN LAB",
                                                            color = Color(0xFF80F8FF),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                    } else if (shark.priceCoins <= 0 && shark.priceGems > 0) {
                                                        Text(
                                                            text = "💎 ${formatNumber(shark.priceGems)} ${if (lang == "EN") "GEMS" else "GEMAS"}",
                                                            color = Color(0xFF6CE8FF),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                    } else {
                                                        Text(
                                                            text = "🪙 ${formatNumber(shark.priceCoins)}",
                                                            color = Color(0xFFFFD54F),
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                        Text(
                                                            text = "💎 ${formatNumber(shark.priceGems)}",
                                                            color = Color(0xFF6CE8FF),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Floating POPULAR / NUEVO / BOSS ribbon badge
                                        if (cardBadge != null) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(end = 8.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(cardBadge.second, cardBadge.second.copy(alpha = 0.85f))
                                                        )
                                                    )
                                                    .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = cardBadge.first,
                                                    color = Color.White,
                                                    fontSize = 7.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.5.sp
                                                )
                                            }
                                        }
                                        }
                                    }
                                }
                            }

                            // Thin Glowing Scrollbar
                            val totalItems = visibleSharks.size.coerceAtLeast(1)
                            val firstIdx = listState.firstVisibleItemIndex.toFloat()
                            val thumbFraction = (firstIdx / (totalItems - 3).coerceAtLeast(1)).coerceIn(0f, 1f)
                            Canvas(
                                modifier = Modifier
                                    .width(5.dp)
                                    .fillMaxHeight()
                                    .padding(vertical = 6.dp)
                            ) {
                                drawRoundRect(Color(0x33FFFFFF), cornerRadius = CornerRadius(3f, 3f))
                                val thumbH = (size.height * 0.25f).coerceAtLeast(24f)
                                drawRoundRect(
                                    color = Color(0xFF42E8FF),
                                    topLeft = Offset(0f, (size.height - thumbH) * thumbFraction),
                                    size = Size(size.width, thumbH),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                            }
                        }

                        // ANTERIOR / SIGUIENTE selector buttons (select prev/next shark & auto-scroll)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xEE0D446E), Color(0xEE051E36))))
                                    .border(1.4.dp, Color(0xFF56D8FF), RoundedCornerShape(10.dp))
                                    .clickable {
                                        val target = (selectedIndex - 1).coerceAtLeast(0)
                                        selectedSharkId = visibleSharks[target].id
                                        scope.launch { listState.animateScrollToItem(target) }
                                    }
                                    .testTag("shop_scroll_up")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous", tint = Color(0xFF8BEFFF), modifier = Modifier.size(18.dp))
                                    Text(
                                        if (lang == "EN") "PREV" else "ANTERIOR",
                                        color = Color.White,
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xEE0D446E), Color(0xEE051E36))))
                                    .border(1.4.dp, Color(0xFF56D8FF), RoundedCornerShape(10.dp))
                                    .clickable {
                                        val target = (selectedIndex + 1).coerceAtMost(visibleSharks.lastIndex)
                                        selectedSharkId = visibleSharks[target].id
                                        scope.launch { listState.animateScrollToItem(target) }
                                    }
                                    .testTag("shop_scroll_down")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Text(
                                        if (lang == "EN") "NEXT" else "SIGUIENTE",
                                        color = Color.White,
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next", tint = Color(0xFF8BEFFF), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // ── CENTER PEDESTAL: Arched Neon Title Plaque + Big Existing Shark Model + Glossy Stat Box ──
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        // Main glowing pedestal frame
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 12.dp)
                                .shadow(14.dp, RoundedCornerShape(20.dp), ambientColor = accentColor, spotColor = accentColor)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    when {
                                        isCreatorBoss -> Brush.verticalGradient(listOf(Color(0xCC5E061B), Color(0xDD170007)))
                                        isMegaGod -> Brush.verticalGradient(listOf(Color(0xCC2C0B63), Color(0xDD060C26)))
                                        isGod -> Brush.verticalGradient(listOf(Color(0xBB3F0F69), Color(0xDD081024)))
                                        isOpLegendary -> Brush.verticalGradient(listOf(Color(0xCC4A0A73), Color(0xDD0E0426)))
                                        isDemon -> Brush.verticalGradient(listOf(Color(0xCC590C05), Color(0xDD1A0302)))
                                        isInfected -> Brush.verticalGradient(listOf(Color(0xCC064026), Color(0xDD021A10)))
                                        else -> Brush.verticalGradient(listOf(Color(0xAA074B7D), Color(0xCC031E3A), Color(0xDD021327)))
                                    }
                                )
                                .border(
                                    width = 2.2.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(accentColor.copy(alpha = glowPulse), Color(0xFF0A66A6), accentColor.copy(alpha = 0.85f))
                                    ),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .verticalScroll(centerScroll)
                                .padding(start = 12.dp, end = 12.dp, top = 26.dp, bottom = 10.dp)
                                .testTag("shop_center_scroll"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Italic description ribbon pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xCC02192E))
                                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (lang == "EN") selectedShark.descEn else selectedShark.descEs,
                                    color = Color(0xFFE1F5FE),
                                    fontFamily = SharkHeadingFont,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 10.5.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            // Tier Stars row (5 golden stars, or special icons for God/MegaGod/Boss)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCreatorBoss || isMegaGod || isGod || isPrehistoric || isOpLegendary || isDemon || isInfected) {
                                    val badgeTxt = when {
                                        isCreatorBoss -> "☠ BOSS EXCLUSIVO • "
                                        isMegaGod -> "👑 MEGA DIOS • "
                                        isGod -> "⚡ DIOS SUPREMO • "
                                        isPrehistoric -> "🦕 PREHISTÓRICO • "
                                        isOpLegendary -> "💎 LEGENDARIO OP • "
                                        isDemon -> "🔥 DEMONIO • "
                                        else -> "☣ INFECTADO • "
                                    }
                                    Text(
                                        text = badgeTxt,
                                        color = accentColor,
                                        fontFamily = SharkDisplayFont,
                                        fontSize = 9.5.sp
                                    )
                                }
                                val totalStars = 5
                                val filledStars = selectedShark.tier.coerceIn(1, 5)
                                repeat(totalStars) { idx ->
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < filledStars) Color(0xFFFFD54F) else Color(0x668EA8BF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Big existing shark model showcase with caustic radial glow
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(142.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(accentColor.copy(alpha = 0.28f * glowPulse), Color.Transparent),
                                            center = Offset(size.width * 0.5f, size.height * 0.52f),
                                            radius = size.minDimension * 0.72f
                                        ),
                                        radius = size.minDimension * 0.72f,
                                        center = Offset(size.width * 0.5f, size.height * 0.52f)
                                    )
                                    // Decorative pedestal elliptical ring underneath shark
                                    drawOval(
                                        brush = Brush.radialGradient(
                                            listOf(accentColor.copy(alpha = 0.35f), Color.Transparent)
                                        ),
                                        topLeft = Offset(size.width * 0.16f, size.height * 0.78f),
                                        size = Size(size.width * 0.68f, size.height * 0.18f)
                                    )
                                    drawShark(
                                        spec = selectedShark,
                                        sprites = sharkSprites,
                                        skinId = account.selectedSkinId,
                                        decorId = account.selectedDecorId,
                                        center = Offset(size.width * 0.5f, size.height * 0.48f + sin(phase) * 6f),
                                        scale = (size.width / 275f).coerceIn(1.05f, 1.5f) * (if (isGod) 0.9f else 1f),
                                        swimPhase = phase * 2f,
                                        biteAmount = 0.14f + sin(phase * 2f).coerceAtLeast(0f) * 0.15f
                                    )
                                }
                            }

                            // Compact glossy rounded stat box matching reference
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xDD042847), Color(0xEE02162A))
                                        )
                                    )
                                    .border(
                                        1.5.dp,
                                        Brush.horizontalGradient(listOf(Color(0xFF00C8FF), Color(0xFF2979FF), Color(0xFF00C8FF))),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                val dmgVal = (selectedShark.baseDamage * (1f + (dmgLv - 1) * 0.16f)).toInt()
                                val spdVal = (selectedShark.baseSpeed * (1f + (spdLv - 1) * 0.08f)).toInt()
                                val hpVal = (selectedShark.baseHealth * (1f + (hpLv - 1) * 0.18f)).toInt()
                                GlossyStatRow(
                                    label = if (lang == "EN") "DAMAGE" else "DAÑO",
                                    icon = Icons.Rounded.Whatshot,
                                    value = dmgVal,
                                    maxVal = if (isCreatorBoss) 18500 else if (isMegaGod) 10500 else if (isGod) 3200 else 900,
                                    colorStart = Color(0xFFFF1744),
                                    colorEnd = Color(0xFFFF6E40),
                                    valueColor = Color(0xFFFF6D7E),
                                    level = dmgLv,
                                    canUpgrade = isUnlocked && dmgLv < GameCatalog.MAX_UPGRADE_LEVEL,
                                    onUpgrade = { onUpgradeShark(selectedShark.id, "DMG") }
                                )
                                GlossyStatRow(
                                    label = if (lang == "EN") "SPEED" else "VELOCIDAD",
                                    icon = Icons.Rounded.Bolt,
                                    value = spdVal,
                                    maxVal = if (isCreatorBoss) 580 else if (isMegaGod) 480 else if (isGod) 380 else 260,
                                    colorStart = Color(0xFF00B8D4),
                                    colorEnd = Color(0xFF53FFFF),
                                    valueColor = Color(0xFF5CE1FF),
                                    level = spdLv,
                                    canUpgrade = isUnlocked && spdLv < GameCatalog.MAX_UPGRADE_LEVEL,
                                    onUpgrade = { onUpgradeShark(selectedShark.id, "SPD") }
                                )
                                GlossyStatRow(
                                    label = if (lang == "EN") "HEALTH" else "VIDA",
                                    icon = Icons.Rounded.Favorite,
                                    value = hpVal,
                                    maxVal = if (isCreatorBoss) 98000 else if (isMegaGod) 48000 else if (isGod) 14000 else 3200,
                                    colorStart = Color(0xFF00C853),
                                    colorEnd = Color(0xFF76FF03),
                                    valueColor = Color(0xFF69F0AE),
                                    level = hpLv,
                                    canUpgrade = isUnlocked && hpLv < GameCatalog.MAX_UPGRADE_LEVEL,
                                    onUpgrade = { onUpgradeShark(selectedShark.id, "HP") }
                                )
                            }

                            Spacer(Modifier.height(6.dp))
                            // Powers mini-pill (visible when scrolling down slightly or compact)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x9902182C))
                                    .border(1.dp, SharkGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = SharkGold, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "${if (lang == "EN") selectedShark.primaryPower.nameEn else selectedShark.primaryPower.nameEs}  •  ${if (lang == "EN") selectedShark.secondaryPower.nameEn else selectedShark.secondaryPower.nameEs}",
                                    color = SharkGold,
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Arched Title Plaque floating on top border of pedestal
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-2).dp)
                                .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = accentColor, spotColor = accentColor)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF0A4A7D), Color(0xFF042240))
                                    )
                                )
                                .border(2.dp, Color(0xFF7BE8FF), RoundedCornerShape(16.dp))
                                .padding(horizontal = 22.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = (if (lang == "EN") selectedShark.nameEn else selectedShark.nameEs).uppercase(),
                                color = if (isGod) Color(0xFFFFF59D) else Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = 18.sp,
                                letterSpacing = 0.8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // ── RIGHT ACTION COLUMN: Vivid Upgrade Buttons + Equip + Radiant Golden Buy CTA ──
                    Column(
                        modifier = Modifier
                            .width(188.dp)
                            .fillMaxHeight()
                            .verticalScroll(rightScroll)
                            .padding(top = 8.dp, bottom = 6.dp)
                            .testTag("shop_actions_scroll"),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val dmgCost = GameCatalog.upgradeCost(dmgLv)
                        val hpCost = GameCatalog.upgradeCost(hpLv)
                        val spdCost = GameCatalog.upgradeCost(spdLv)

                        // Crimson: MEJORAR DAÑO
                        NeonActionButton(
                            title = if (lang == "EN") "UPGRADE DMG" else "MEJORAR DAÑO",
                            subtitle = if (dmgLv >= GameCatalog.MAX_UPGRADE_LEVEL) "MAX" else "Nv.$dmgLv/${GameCatalog.MAX_UPGRADE_LEVEL}",
                            costText = if (isUnlocked && dmgLv < GameCatalog.MAX_UPGRADE_LEVEL) "🪙 ${formatNumber(dmgCost)}" else null,
                            icon = Icons.Rounded.KeyboardDoubleArrowUp,
                            topColor = Color(0xFFFF4068),
                            bottomColor = Color(0xFF9E0B32),
                            borderColor = Color(0xFFFF9DB0),
                            enabled = isUnlocked && dmgLv < GameCatalog.MAX_UPGRADE_LEVEL,
                            testTag = "btn_upg_dmg",
                            onClick = { onUpgradeShark(selectedShark.id, "DMG") }
                        )

                        // Emerald: MEJORAR VIDA
                        NeonActionButton(
                            title = if (lang == "EN") "UPGRADE HP" else "MEJORAR VIDA",
                            subtitle = if (hpLv >= GameCatalog.MAX_UPGRADE_LEVEL) "MAX" else "Nv.$hpLv/${GameCatalog.MAX_UPGRADE_LEVEL}",
                            costText = if (isUnlocked && hpLv < GameCatalog.MAX_UPGRADE_LEVEL) "🪙 ${formatNumber(hpCost)}" else null,
                            icon = Icons.Rounded.Favorite,
                            topColor = Color(0xFF56EE5E),
                            bottomColor = Color(0xFF147A20),
                            borderColor = Color(0xFFB5FFBA),
                            enabled = isUnlocked && hpLv < GameCatalog.MAX_UPGRADE_LEVEL,
                            testTag = "btn_upg_hp",
                            onClick = { onUpgradeShark(selectedShark.id, "HP") }
                        )

                        // Electric Blue: MEJORAR VELOCIDAD
                        NeonActionButton(
                            title = if (lang == "EN") "UPGRADE SPD" else "MEJORAR VELOCIDAD",
                            subtitle = if (spdLv >= GameCatalog.MAX_UPGRADE_LEVEL) "MAX" else "Nv.$spdLv/${GameCatalog.MAX_UPGRADE_LEVEL}",
                            costText = if (isUnlocked && spdLv < GameCatalog.MAX_UPGRADE_LEVEL) "🪙 ${formatNumber(spdCost)}" else null,
                            icon = Icons.Rounded.Bolt,
                            topColor = Color(0xFF33C9FF),
                            bottomColor = Color(0xFF005B9E),
                            borderColor = Color(0xFFA8EBFF),
                            enabled = isUnlocked && spdLv < GameCatalog.MAX_UPGRADE_LEVEL,
                            testTag = "btn_upg_spd",
                            onClick = { onUpgradeShark(selectedShark.id, "SPD") }
                        )

                        // EQUIPADO ✓ / EQUIPAR
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isEquipped) Brush.verticalGradient(listOf(Color(0xFF2ED660), Color(0xFF0E7D31)))
                                    else if (isUnlocked) Brush.verticalGradient(listOf(Color(0xFF00E676), Color(0xFF007A33)))
                                    else Brush.verticalGradient(listOf(Color(0xAA263238), Color(0xAA162026)))
                                )
                                .border(
                                    width = 1.8.dp,
                                    color = if (isUnlocked) Color(0xFFA8FFBD) else Color(0x6690A4AE),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = isUnlocked && !isEquipped) {
                                    onEquipShark(selectedShark.id)
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("btn_equip_shark"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Pets,
                                    contentDescription = null,
                                    tint = if (isUnlocked) Color.White else Color(0xAAFFFFFF),
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = when {
                                        isEquipped -> if (lang == "EN") "EQUIPPED" else "EQUIPADO"
                                        isUnlocked -> if (lang == "EN") "EQUIP" else "EQUIPAR"
                                        else -> if (lang == "EN") "LOCKED" else "BLOQUEADO"
                                    },
                                    color = if (isUnlocked) Color.White else Color(0xCCCFD8DC),
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 13.5.sp
                                )
                                if (isEquipped) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(0xFFE8FFE8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Radiant Golden COMPRAR CTA (real purchase when locked!)
                        if (!isUnlocked) {
                            if (selectedShark.challengeOnly) {
                                GoldenBuyCta(
                                    label = if (lang == "EN") "LAB CHALLENGE" else "DESAFÍO LAB",
                                    priceText = "🔱 ${if (lang == "EN") "OPEN LAB" else "IR AL LAB"}",
                                    testTag = "btn_open_lab_challenge",
                                    onClick = onOpenLab
                                )
                            } else if (isCreatorBoss) {
                                GoldenBuyCta(
                                    label = if (lang == "EN") "CLAIM BOSS" else "OBTENER BOSS",
                                    priceText = if (lang == "EN") "FREE STAFF" else "GRATIS STAFF",
                                    testTag = "btn_buy_shark_coins",
                                    onClick = { onBuyShark(selectedShark.id, false) }
                                )
                            } else if (selectedShark.priceCoins <= 0 && selectedShark.priceGems > 0) {
                                // Exclusive Gems-only primary purchase button
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFF29D4FF), Color(0xFF01579B))))
                                        .border(2.dp, Color(0xFFB3E5FC), RoundedCornerShape(14.dp))
                                        .clickable { onBuyShark(selectedShark.id, true) }
                                        .padding(horizontal = 12.dp)
                                        .testTag("btn_buy_shark_gems"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${if (lang == "EN") "BUY WITH GEMS" else "COMPRAR CON GEMAS"} • 💎 ${formatNumber(selectedShark.priceGems)}",
                                        color = Color.White,
                                        fontFamily = SharkDisplayFont,
                                        fontSize = 11.5.sp
                                    )
                                }
                            } else {
                                GoldenBuyCta(
                                    label = if (lang == "EN") "BUY" else "COMPRAR",
                                    priceText = "🪙 ${formatNumber(selectedShark.priceCoins)}",
                                    testTag = "btn_buy_shark_coins",
                                    onClick = { onBuyShark(selectedShark.id, false) }
                                )
                                // Secondary Gems buy button
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF01579B))))
                                        .border(1.8.dp, Color(0xFFB3E5FC), RoundedCornerShape(14.dp))
                                        .clickable { onBuyShark(selectedShark.id, true) }
                                        .padding(horizontal = 12.dp)
                                        .testTag("btn_buy_shark_gems"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${if (lang == "EN") "BUY" else "COMPRAR"} • 💎 ${formatNumber(selectedShark.priceGems)}",
                                        color = Color.White,
                                        fontFamily = SharkDisplayFont,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (tab == "STORE") {
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    com.example.ui.components.CurrencyStoreTab(
                        accountId = account.id,
                        firstPurchaseAvailable = firstPurchaseAvailable,
                        gemPromoActive = gemPromoActive,
                        gemPromoEndsAtMs = gemPromoEndsAtMs,
                        spentTodayUsd = spentTodayUsd,
                        myPurchases = myPurchases,
                        onPurchaseConfirmed = onPurchaseCurrencyPack
                    )
                }
            } else {
                // ── COSMETICS / BOOSTERS TAB (Matching deep-ocean neon aesthetic) ──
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
                            contentPadding = PaddingValues(bottom = 12.dp, end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(list, key = { _, item -> item.id }) { _, item ->
                                val owned = unlockedSet.contains(item.id)
                                val equipped = equippedId == item.id
                                val qty = boosterQty[item.id] ?: 0
                                val rColor = if (item.rarity.isNotBlank()) TrailRenderer.rarityColor(item.rarity) else Color(0xFF4FC3F7)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xDD083258), Color(0xEE041930))
                                            )
                                        )
                                        .border(
                                            width = if (equipped) 2.dp else 1.3.dp,
                                            color = if (equipped) Color(0xFF4CFF77) else Color(0x7736B5FF),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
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
                                                    color = Color.White,
                                                    fontFamily = SharkDisplayFont,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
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
                                                color = TextSecondary,
                                                fontSize = 11.sp,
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
                                                height = 48.dp,
                                                fontSize = 12.sp,
                                                modifier = Modifier.width(140.dp),
                                                testTag = "buy_booster_${item.id}",
                                                onClick = { onBuyCosmetic(item, true) }
                                            )
                                        } else if (owned) {
                                            GlossyMenuButton(
                                                text = if (equipped) (if (lang == "EN") "EQUIPPED ✓" else "EQUIPADO ✓") else (if (lang == "EN") "EQUIP" else "EQUIPAR"),
                                                topColor = if (equipped) Color(0xFF2E7D32) else SharkEmerald,
                                                bottomColor = if (equipped) Color(0xFF1B5E20) else SharkEmeraldDark,
                                                height = 48.dp,
                                                fontSize = 12.sp,
                                                modifier = Modifier.width(130.dp),
                                                onClick = { onBuyCosmetic(item, false) }
                                            )
                                        } else {
                                            GlossyMenuButton(
                                                text = "🪙 ${formatNumber(item.priceCoins)}",
                                                topColor = SharkGold,
                                                bottomColor = SharkGoldDark,
                                                height = 48.dp,
                                                fontSize = 12.sp,
                                                modifier = Modifier.width(114.dp),
                                                onClick = { onBuyCosmetic(item, false) }
                                            )
                                            GlossyMenuButton(
                                                text = "💎 ${item.priceGems}",
                                                topColor = SharkCyan,
                                                bottomColor = SharkCyanDark,
                                                height = 48.dp,
                                                fontSize = 12.sp,
                                                modifier = Modifier.width(96.dp),
                                                onClick = { onBuyCosmetic(item, true) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Thin glowing scrollbar
                        val totalItems = list.size.coerceAtLeast(1)
                        val firstIdx = cosmeticListState.firstVisibleItemIndex.toFloat()
                        val maxScrollIndex = (totalItems - 3).coerceAtLeast(1)
                        val thumbFraction = (firstIdx / maxScrollIndex).coerceIn(0f, 1f)
                        Canvas(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight()
                                .padding(vertical = 6.dp)
                        ) {
                            drawRoundRect(Color(0x33FFFFFF), cornerRadius = CornerRadius(4f, 4f))
                            val thumbH = (size.height * (3f / totalItems).coerceIn(0.2f, 0.72f)).coerceAtLeast(24f)
                            drawRoundRect(
                                color = Color(0xFF42E8FF),
                                topLeft = Offset(0f, (size.height - thumbH) * thumbFraction),
                                size = Size(size.width, thumbH),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xEE0D446E), Color(0xEE051E36))))
                                .border(1.3.dp, Color(0xFF56D8FF), RoundedCornerShape(10.dp))
                                .clickable {
                                    scope.launch {
                                        val target = (cosmeticListState.firstVisibleItemIndex - 3).coerceAtLeast(0)
                                        cosmeticListState.animateScrollToItem(target)
                                    }
                                }
                                .testTag("shop_cosmetics_scroll_up")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = Color(0xFF8BEFFF), modifier = Modifier.size(18.dp))
                                Text(if (lang == "EN") "SCROLL UP" else "SUBIR", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xEE0D446E), Color(0xEE051E36))))
                                .border(1.3.dp, Color(0xFF56D8FF), RoundedCornerShape(10.dp))
                                .clickable {
                                    scope.launch {
                                        val target = (cosmeticListState.firstVisibleItemIndex + 3).coerceAtMost(list.lastIndex.coerceAtLeast(0))
                                        cosmeticListState.animateScrollToItem(target)
                                    }
                                }
                                .testTag("shop_cosmetics_scroll_down")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = Color(0xFF8BEFFF), modifier = Modifier.size(18.dp))
                                Text(if (lang == "EN") "SCROLL DOWN" else "BAJAR", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlossyStatRow(
    label: String,
    icon: ImageVector,
    value: Int,
    maxVal: Int,
    colorStart: Color,
    colorEnd: Color,
    valueColor: Color,
    level: Int,
    canUpgrade: Boolean,
    onUpgrade: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, contentDescription = null, tint = colorEnd, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = Color.White,
            fontFamily = SharkHeadingFont,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.width(62.dp),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF071B2F))
                .border(1.dp, Color(0x6680D8FF), RoundedCornerShape(6.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value.toFloat() / maxVal.coerceAtLeast(1)).coerceIn(0.08f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(listOf(colorStart, colorEnd)))
            ) {
                // Glossy top sheen highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color(0x55FFFFFF))
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = formatNumber(value),
            color = valueColor,
            fontFamily = SharkDisplayFont,
            fontSize = 11.sp,
            modifier = Modifier.width(44.dp),
            textAlign = TextAlign.End,
            maxLines = 1
        )
        if (canUpgrade) {
            Spacer(Modifier.width(3.dp))
            Text(
                text = "Nv.$level",
                color = SharkGold,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onUpgrade)
            )
        }
    }
}

@Composable
private fun NeonActionButton(
    title: String,
    subtitle: String,
    costText: String?,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val alphaVal = if (enabled) 1f else 0.58f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .alpha(alphaVal)
            .shadow(if (enabled) 8.dp else 0.dp, RoundedCornerShape(14.dp), ambientColor = topColor, spotColor = topColor)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.8.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.CenterStart
    ) {
        // Glossy top sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color(0x44FFFFFF), Color.Transparent)))
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0x44FFFFFF))
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = subtitle,
                        color = Color(0xFFF3F8FF),
                        fontFamily = SharkHeadingFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (costText != null) {
                        Text(
                            text = costText,
                            color = Color(0xFFFFEA61),
                            fontFamily = SharkHeadingFont,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoldenBuyCta(
    label: String,
    priceText: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFFFFC107), spotColor = Color(0xFFFFC107))
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFEA61), Color(0xFFFFB300), Color(0xFFE67E00))
                )
            )
            .border(2.2.dp, Color(0xFFFFF8C4), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color.Transparent)))
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0x44FFFFFF))
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingCart,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    color = Color(0xFF3A1E00),
                    fontFamily = SharkDisplayFont,
                    fontSize = 15.sp,
                    lineHeight = 15.sp
                )
                Text(
                    text = priceText,
                    color = Color(0xFF1A0E00),
                    fontFamily = SharkHeadingFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

private data class ShopTierMeta(
    val order: Int,
    val labelEs: String,
    val labelEn: String,
    val shortEs: String,
    val shortEn: String,
    val color: Color
)

private val SHOP_TIER_META = listOf(
    ShopTierMeta(0, "NORMALES", "NORMAL", "NORMALES", "NORM", Color(0xFF90CAF9)),
    ShopTierMeta(1, "RAROS", "RARE", "RAROS", "RARE", Color(0xFF29B6F6)),
    ShopTierMeta(2, "LEGENDARIOS", "LEGENDARY", "LEGEND.", "LEGEND", Color(0xFFFFB74D)),
    ShopTierMeta(3, "TÓXICOS", "TOXIC", "TÓXICOS", "TOXIC", Color(0xFF69F0AE)),
    ShopTierMeta(4, "DEMONIOS", "DEMONS", "DEMONIOS", "DEMON", Color(0xFFFF5252)),
    ShopTierMeta(5, "DIOSES", "GODS", "DIOSES", "GODS", Color(0xFFFFEA00)),
    ShopTierMeta(6, "MEGA DIOSES", "MEGA GODS", "MEGA", "MEGA", Color(0xFF00F0FF)),
    ShopTierMeta(7, "BOSS STAFF", "STAFF BOSS", "BOSS", "BOSS", Color(0xFFFF2E55))
)

/**
 * Enforces exact user-requested shop order:
 * 0 Normales -> 1 Raros -> 2 Legendarios -> 3 Tóxicos -> 4 Demonios -> 5 Dioses -> 6 Mega Dioses -> 7 Boss Staff
 */
private fun shopCategoryOrder(s: com.example.data.SharkSpec): Int = when {
    s.isCreatorBoss -> 7
    s.id in setOf(
        "megagod_leviathan", "megagod_apocalypse", "megagod_void_emperor",
        "megagod_phoenix", "megagod_galaxy_titan", "leviathan_crystal",
        "kraken_abyss_king", "god_omega_eternal", "megagod_abyss_serpent"
    ) || s.isMegaGod -> 6
    s.id in setOf(
        "god_poseidon", "god_zeus", "god_hades", "god_ares", "god_anubis",
        "god_sobek", "god_kukulkan", "god_ra", "god_odin", "god_cronos", "god_astraeus"
    ) -> 5
    s.id in setOf("demon_archfiend", "demon_blood_reaper", "demon_hell_shark") || s.isDemon -> 4
    s.id in setOf("tiger_omega", "infected_alpha", "infected_spore_lord", "hammer_purple_venom") || s.isInfected -> 3
    s.id in setOf(
        "lava", "ice", "golden", "cyber", "white_alpha", "hammer_storm",
        "megalodon_abyss", "lava_emperor", "cyber_god", "prism_colossus_op",
        "void_behemoth_op", "ancient_megalodon", "mission_atlantis_guardian",
        "mission_abyssal_sovereign", "mission_void_executioner"
    ) || s.isOpLegendary || s.challengeOnly -> 2
    s.id in setOf(
        "hammerhead", "tiger", "white", "goblin_phantom",
        "saw_titan", "megalodon", "ghost", "mosasaurus_king"
    ) || s.isPrehistoric -> 1
    else -> 0
}

