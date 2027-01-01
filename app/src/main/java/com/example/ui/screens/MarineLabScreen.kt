package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.SettingsEntity
import com.example.game.MutationSpec
import com.example.game.OceanEvolutionCatalog
import com.example.game.SharkRenderer.drawShark
import com.example.game.rememberSharkSprites
import com.example.ui.components.BackPillButton
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class LabTab(val labelEs: String, val labelEn: String) {
    OBSERVE("OBSERVAR", "OBSERVE"),
    MUTATIONS("MUTACIONES", "MUTATIONS"),
    COMPARE("COMPARAR", "COMPARE"),
    MEGALODON("MISIONES", "MISSIONS"),
    DISCOVERIES("HALLAZGOS", "DISCOVERY")
}

@Composable
fun MarineLabScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    statusMessage: String?,
    statusIsError: Boolean = false,
    onUnlockOrEquipMutation: (String, Boolean) -> Unit,
    onClaimAncientMegalodon: () -> Unit,
    onClaimMissionShark: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    val sprites = rememberSharkSprites()
    var activeTab by remember { mutableStateOf(LabTab.OBSERVE) }
    var previewMutationId by remember(account.selectedMutationId) { mutableStateOf(account.selectedMutationId) }
    var selectedMissionSharkId by remember { mutableStateOf(OceanEvolutionCatalog.ANCIENT_MEGALODON_ID) }
    var localFeedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var compareSharkId by remember { mutableStateOf("megalodon") }
    var nightPreview by remember { mutableStateOf(false) }

    // Live animation test triggers
    var bitePulse by remember { mutableFloatStateOf(0f) }
    var dashPulse by remember { mutableFloatStateOf(0f) }
    var powerPulse by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(bitePulse, dashPulse, powerPulse) {
        if (bitePulse > 0f || dashPulse > 0f || powerPulse > 0f) {
            delay(16L)
            bitePulse = (bitePulse - 0.055f).coerceAtLeast(0f)
            dashPulse = (dashPulse - 0.045f).coerceAtLeast(0f)
            powerPulse = (powerPulse - 0.035f).coerceAtLeast(0f)
        }
    }

    val transition = rememberInfiniteTransition(label = "lab_swim")
    val animTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat() * 10f,
        animationSpec = infiniteRepeatable(tween(42000, easing = LinearEasing), RepeatMode.Restart),
        label = "lab_time"
    )

    val equippedShark = remember(account.selectedSharkId) { GameCatalog.sharkById(account.selectedSharkId) }
    val megSpec = remember { GameCatalog.sharkById(OceanEvolutionCatalog.ANCIENT_MEGALODON_ID) }
    val megState = remember(account) { OceanEvolutionCatalog.ancientMegalodonState(account) }
    val missionStates = remember(account) { OceanEvolutionCatalog.missionChallenges(account) }
    val unlockedMutations = remember(account.unlockedMutationsCsv) { OceanEvolutionCatalog.parseCsv(account.unlockedMutationsCsv) }
    val discoveredIds = remember(account.oceanDiscoveriesCsv) { OceanEvolutionCatalog.parseCsv(account.oceanDiscoveriesCsv) }
    val previewShark = if (activeTab == LabTab.MEGALODON) GameCatalog.sharkById(selectedMissionSharkId) else equippedShark
    val previewMutation = OceanEvolutionCatalog.mutationById(
        when {
            activeTab == LabTab.MEGALODON && selectedMissionSharkId == OceanEvolutionCatalog.ANCIENT_MEGALODON_ID -> "mut_ancient_rune"
            activeTab == LabTab.MEGALODON -> "none"
            else -> previewMutationId
        }
    )
    val comparePool = remember(account.role) {
        GameCatalog.sharks.filterNot { it.staffOnly }.take(20)
    }
    val compareShark = remember(compareSharkId) { GameCatalog.sharkById(compareSharkId) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF03192D), Color(0xFF020F1F), Color(0xFF010811))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                    Column {
                        Text(
                            if (lang == "EN") "MARINE LABORATORY" else "LABORATORIO MARINO",
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 18.sp
                        )
                        Text(
                            if (lang == "EN") "Ocean Evolution • Mutations & Ancient Megalodon" else "Ocean Evolution • Mutaciones y Megalodón Antiguo",
                            color = SharkCyan,
                            fontSize = 10.sp
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val activeBannerText = statusMessage?.takeIf { it.isNotBlank() } ?: localFeedback?.first
                    val activeBannerErr = if (!statusMessage.isNullOrBlank()) statusIsError else (localFeedback?.second == true)
                    if (!activeBannerText.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (activeBannerErr) Color(0xDD440B14) else Color(0xDD062E22))
                                .border(1.2.dp, if (activeBannerErr) SharkRuby else SharkEmerald, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("lab_status_banner")
                        ) {
                            Text(
                                activeBannerText,
                                color = if (activeBannerErr) Color(0xFFFFB4BC) else Color(0xFFB9F6CA),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xCC041D35))
                            .border(1.dp, GlassPanelBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("🪙 ${account.coins}", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 12.sp)
                        Text("💎 ${account.gems}", color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Tab Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LabTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val icon = when (tab) {
                        LabTab.OBSERVE -> Icons.Rounded.Visibility
                        LabTab.MUTATIONS -> Icons.Rounded.Science
                        LabTab.COMPARE -> Icons.Rounded.CompareArrows
                        LabTab.MEGALODON -> Icons.Rounded.Star
                        LabTab.DISCOVERIES -> Icons.Rounded.Explore
                    }
                    val activeColor = if (tab == LabTab.MEGALODON) SharkGold else SharkCyan
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) activeColor.copy(alpha = 0.24f) else Color(0xAA041B30))
                            .border(1.5.dp, if (selected) activeColor else GlassPanelBorder, RoundedCornerShape(12.dp))
                            .testTag("lab_tab_${tab.name.lowercase()}")
                            .clickable { activeTab = tab }
                    ) {
                        Icon(icon, contentDescription = null, tint = if (selected) activeColor else Color(0xFFB0BEC5), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (lang == "EN") tab.labelEn else tab.labelEs,
                            color = if (selected) Color.White else Color(0xFFB0BEC5),
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Main Split Area: Left Live Tank (always visible!) + Right Tab Content
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Interactive Tank
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, previewMutation.rarity.color.takeIf { previewMutation.id != "none" } ?: SharkCyan, RoundedCornerShape(18.dp))
                        .testTag("lab_live_tank")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        // Tank water gradient (day / night preview toggle!)
                        drawRect(
                            brush = Brush.verticalGradient(
                                if (nightPreview) listOf(Color(0xFF041028), Color(0xFF020918), Color(0xFF01040B))
                                else listOf(Color(0xFF007EA7), Color(0xFF004770), Color(0xFF011B33))
                            )
                        )
                        // Volumetric rays
                        val rayCol = if (nightPreview) Color(0xFF64B5F6) else Color(0xFF84FFFF)
                        for (r in 0..4) {
                            val bx = w * (0.12f + r * 0.2f) + sin(animTime * 0.45f + r) * 18f
                            val path = Path().apply {
                                moveTo(bx, 0f)
                                lineTo(bx + 26f, 0f)
                                lineTo(bx + 90f, h)
                                lineTo(bx - 16f, h)
                                close()
                            }
                            drawPath(
                                path,
                                brush = Brush.verticalGradient(listOf(rayCol.copy(alpha = if (nightPreview) 0.08f else 0.16f), Color.Transparent)),
                                blendMode = BlendMode.Screen
                            )
                        }
                        // Swaying kelp
                        for (k in 0..9) {
                            val kx = w * (0.06f + k * 0.1f)
                            val kh = h * (0.16f + (k % 3) * 0.05f)
                            val sway = sin(animTime * 0.9f + k) * 12f
                            val kp = Path().apply {
                                moveTo(kx, h)
                                quadraticTo(kx + sway * 0.5f, h - kh * 0.5f, kx + sway, h - kh)
                            }
                            drawPath(kp, color = if (k % 2 == 0) Color(0xAA1F9D55) else Color(0xAA0E7490), style = Stroke(width = 6f, cap = StrokeCap.Round))
                        }
                        // Rising ambient bubbles
                        for (b in 0..16) {
                            val frac = ((animTime * 0.08f + b * 0.07f) % 1f)
                            val bx = ((b * 71f) % w) + sin(animTime + b) * 8f
                            val by = h * (1f - frac)
                            drawCircle(Color(0x66E1F5FE), 2.5f + (b % 3) * 1.4f, Offset(bx, by), style = Stroke(width = 1.2f))
                        }

                        // Power test shockwave ring
                        if (powerPulse > 0.02f) {
                            val pr = (1f - powerPulse) * w * 0.45f
                            drawCircle(
                                color = previewShark.primaryPower.accent.copy(alpha = powerPulse * 0.8f),
                                radius = pr,
                                center = Offset(w * 0.5f, h * 0.48f),
                                style = Stroke(width = 5f)
                            )
                        }

                        // Live swimming shark (preserving original sprite 100%!)
                        val bobY = sin(animTime * 0.9f) * 10f
                        val dashOffsetX = dashPulse * 56f
                        val sc = (previewShark.scale * 0.92f).coerceIn(0.85f, 1.48f)
                        val scCenter = Offset(w * 0.5f + dashOffsetX, h * 0.48f + bobY)
                        drawOval(Color(0x44000000), Offset(scCenter.x - 86f * sc, h * 0.78f), Size(172f * sc, 20f))
                        drawShark(
                            spec = previewShark,
                            sprites = sprites,
                            skinId = account.selectedSkinId,
                            decorId = account.selectedDecorId,
                            center = scCenter,
                            angleRad = sin(animTime * 0.7f) * 0.04f - dashPulse * 0.08f,
                            scale = sc,
                            flipY = false,
                            swimPhase = animTime * (2.2f + dashPulse * 3.5f),
                            biteAmount = bitePulse,
                            shieldActive = powerPulse > 0.25f,
                            mutationId = previewMutation.id
                        )
                    }

                    // Top overlay label in tank
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xBB021526))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                if (lang == "EN") previewShark.nameEn else previewShark.nameEs,
                                color = Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = 13.sp
                            )
                            Text(
                                "${previewMutation.emblem} ${if (lang == "EN") previewMutation.nameEn else previewMutation.nameEs} • ${if (lang == "EN") previewMutation.rarity.labelEn else previewMutation.rarity.labelEs}",
                                color = previewMutation.rarity.color.takeIf { previewMutation.id != "none" } ?: SharkCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xCC031E34))
                                .border(1.dp, if (nightPreview) SharkCyan else SharkGold, RoundedCornerShape(10.dp))
                                .clickable { nightPreview = !nightPreview }
                                .padding(horizontal = 10.dp)
                                .testTag("lab_toggle_lighting"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (nightPreview) "🌙 NOCHE" else "☀️ DÍA", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Bottom ability test buttons inside tank
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LabActionChip(
                            label = if (lang == "EN") "BITE" else "MORDER",
                            color = SharkRuby,
                            icon = Icons.Rounded.Pets,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_test_bite",
                            onClick = { bitePulse = 1f }
                        )
                        LabActionChip(
                            label = "DASH",
                            color = SharkCyan,
                            icon = Icons.Rounded.Bolt,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_test_dash",
                            onClick = { dashPulse = 1f }
                        )
                        LabActionChip(
                            label = if (lang == "EN") "POWER" else "PODER",
                            color = SharkGold,
                            icon = Icons.Rounded.Star,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_test_power",
                            onClick = { powerPulse = 1f }
                        )
                    }
                }

                // Right Panel switches by active tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xCC041B30))
                        .border(1.5.dp, GlassPanelBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp)
                ) {
                    when (activeTab) {
                        LabTab.OBSERVE -> ObservePanel(equippedShark, previewMutation, lang)
                        LabTab.MUTATIONS -> MutationsPanel(
                            mutations = OceanEvolutionCatalog.mutations,
                            unlockedIds = unlockedMutations,
                            equippedId = account.selectedMutationId,
                            previewId = previewMutationId,
                            coins = account.coins,
                            gems = account.gems,
                            hasAncientMegalodon = megState.isUnlocked,
                            lang = lang,
                            onPreview = { previewMutationId = it },
                            onGoToMegalodonChallenge = {
                                activeTab = LabTab.MEGALODON
                                localFeedback = (if (lang == "EN") "Complete the Ancient Megalodon challenges to unlock!" else "Completa los desafíos del Megalodón Antiguo para desbloquearlo.") to false
                            },
                            onBuyOrEquip = { id, useGems ->
                                previewMutationId = id
                                val spec = OceanEvolutionCatalog.mutationById(id)
                                val alreadyUnlocked = id == "none" || unlockedMutations.contains(id) || (id == "mut_ancient_rune" && megState.isUnlocked)
                                if (!alreadyUnlocked && id != "mut_ancient_rune") {
                                    val gemsOnly = spec.priceCoins <= 0 && spec.priceGems > 0
                                    val payGems = (useGems && spec.priceGems > 0) || gemsOnly
                                    val canBuy = if (payGems) account.gems >= spec.priceGems else account.coins >= spec.priceCoins
                                    localFeedback = if (canBuy) {
                                        (if (lang == "EN") "Unlocking ${spec.nameEn}..." else "Desbloqueando ${spec.nameEs}...") to false
                                    } else {
                                        (if (payGems) {
                                            if (lang == "EN") "Not enough gems: need ${spec.priceGems} (have ${account.gems})"
                                            else "Gemas insuficientes: necesitas ${spec.priceGems} (tienes ${account.gems})"
                                        } else {
                                            if (lang == "EN") "Not enough coins: need ${spec.priceCoins} (have ${account.coins})"
                                            else "Monedas insuficientes: necesitas ${spec.priceCoins} (tienes ${account.coins})"
                                        }) to true
                                    }
                                } else {
                                    localFeedback = null
                                }
                                onUnlockOrEquipMutation(id, useGems)
                            }
                        )
                        LabTab.COMPARE -> ComparePanel(equippedShark, previewMutation, compareShark, comparePool, lang) { compareSharkId = it }
                        LabTab.MEGALODON -> MegalodonPanel(
                            state = megState,
                            missions = missionStates,
                            selectedSharkId = selectedMissionSharkId,
                            lang = lang,
                            onSelectPreview = { selectedMissionSharkId = it },
                            onClaimMegalodon = onClaimAncientMegalodon,
                            onClaimMissionShark = onClaimMissionShark
                        )
                        LabTab.DISCOVERIES -> DiscoveriesPanel(discoveredIds, lang)
                    }
                }
            }
        }
    }
}

@Composable
private fun LabActionChip(
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.28f))
            .border(1.4.dp, color, RoundedCornerShape(12.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp)
    }
}

@Composable
private fun ObservePanel(shark: com.example.data.SharkSpec, mutation: MutationSpec, lang: String) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (lang == "EN") "SPECIMEN DETAILS" else "DETALLES DEL ESPÉCIMEN", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 13.sp)
        Text(if (lang == "EN") shark.descEn else shark.descEs, color = Color(0xFFD6E4F0), fontSize = 11.sp)
        Spacer(Modifier.height(2.dp))
        StatBarRow(if (lang == "EN") "DAMAGE" else "DAÑO", shark.baseDamage, 4000, Color(0xFFFF5252), mutation.damageBonusPct)
        StatBarRow(if (lang == "EN") "HEALTH" else "VIDA", shark.baseHealth, 4000, SharkEmerald, mutation.hpBonusPct)
        StatBarRow(if (lang == "EN") "SPEED" else "VELOCIDAD", shark.baseSpeed, 260, SharkCyan, mutation.speedBonusPct)
        StatBarRow(if (lang == "EN") "BITE" else "MORDIDA", shark.baseBitePower, 2000, SharkGold, 0)
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xAA062A48))
                .border(1.dp, mutation.rarity.color.takeIf { mutation.id != "none" } ?: GlassPanelBorder, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "${mutation.emblem} ${if (lang == "EN") mutation.ability.nameEn else mutation.ability.nameEs}",
                    color = SharkCyan,
                    fontFamily = SharkHeadingFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (lang == "EN") mutation.ability.descEn else mutation.ability.descEs,
                    color = Color(0xFFD6E4F0),
                    fontSize = 10.5.sp
                )
            }
        }
    }
}

@Composable
private fun MutationsPanel(
    mutations: List<MutationSpec>,
    unlockedIds: Set<String>,
    equippedId: String,
    previewId: String,
    coins: Int,
    gems: Int,
    hasAncientMegalodon: Boolean,
    lang: String,
    onPreview: (String) -> Unit,
    onGoToMegalodonChallenge: () -> Unit,
    onBuyOrEquip: (String, Boolean) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        items(mutations, key = { it.id }) { m ->
            val unlocked = m.id == "none" || unlockedIds.contains(m.id) || (m.id == "mut_ancient_rune" && hasAncientMegalodon)
            val equipped = equippedId == m.id
            val previewing = previewId == m.id
            val canAffordCoins = coins >= m.priceCoins
            val canAffordGems = m.priceGems > 0 && gems >= m.priceGems
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (previewing) m.rarity.color.copy(alpha = 0.22f) else Color(0xAA062238))
                    .border(1.4.dp, if (equipped) SharkEmerald else if (previewing) m.rarity.color else GlassPanelBorder, RoundedCornerShape(12.dp))
                    .clickable { onPreview(m.id) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("${m.emblem} ${if (lang == "EN") m.nameEn else m.nameEs}", color = Color.White, fontFamily = SharkHeadingFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(if (lang == "EN") m.rarity.labelEn else m.rarity.labelEs, color = m.rarity.color, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(if (lang == "EN") m.ability.descEn else m.ability.descEs, color = Color(0xFFB0CADF), fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(6.dp))
                when {
                    equipped -> Icon(Icons.Rounded.CheckCircle, contentDescription = "Equipped", tint = SharkEmerald, modifier = Modifier.size(24.dp))
                    unlocked -> Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SharkEmerald)
                            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .testTag("lab_equip_${m.id}")
                            .clickable { onBuyOrEquip(m.id, false) }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(if (lang == "EN") "EQUIP" else "USAR", color = Color(0xFF021426), fontFamily = SharkDisplayFont, fontSize = 10.sp) }
                    m.id == "mut_ancient_rune" -> Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xCC3B2500))
                            .border(1.2.dp, SharkGold, RoundedCornerShape(10.dp))
                            .testTag("lab_challenge_ancient")
                            .clickable { onGoToMegalodonChallenge() }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (lang == "EN") "CHALLENGE" else "DESAFÍO", color = SharkGold, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                    else -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (m.priceCoins > 0) {
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (canAffordCoins) SharkGold else Color(0xFF3E3520))
                                    .border(1.dp, if (canAffordCoins) Color(0xFFFFF59D) else Color(0xFF6B5D38), RoundedCornerShape(10.dp))
                                    .testTag("lab_buy_coins_${m.id}")
                                    .clickable { onBuyOrEquip(m.id, false) }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "🪙${com.example.ui.components.formatNumber(m.priceCoins)}",
                                    color = if (canAffordCoins) Color(0xFF021426) else Color(0xFFD6C8A0),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                        if (m.priceGems > 0) {
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (canAffordGems) SharkCyan else Color(0xFF173645))
                                    .border(1.dp, if (canAffordGems) Color(0xFFB2EBF2) else Color(0xFF386073), RoundedCornerShape(10.dp))
                                    .testTag("lab_buy_gems_${m.id}")
                                    .clickable { onBuyOrEquip(m.id, true) }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "💎${m.priceGems}",
                                    color = if (canAffordGems) Color(0xFF021426) else Color(0xFF9AC6D9),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparePanel(
    equipped: com.example.data.SharkSpec,
    mutation: MutationSpec,
    other: com.example.data.SharkSpec,
    pool: List<com.example.data.SharkSpec>,
    lang: String,
    onPickOther: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "${if (lang == "EN") equipped.nameEn else equipped.nameEs} vs ${if (lang == "EN") other.nameEn else other.nameEs}",
            color = SharkCyan,
            fontFamily = SharkHeadingFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        CompareRow(if (lang == "EN") "DMG" else "DAÑO", equipped.baseDamage * (100 + mutation.damageBonusPct) / 100, other.baseDamage)
        CompareRow(if (lang == "EN") "HP" else "VIDA", equipped.baseHealth * (100 + mutation.hpBonusPct) / 100, other.baseHealth)
        CompareRow(if (lang == "EN") "SPD" else "VEL", equipped.baseSpeed * (100 + mutation.speedBonusPct) / 100, other.baseSpeed)
        CompareRow(if (lang == "EN") "BITE" else "MORD", equipped.baseBitePower, other.baseBitePower)
        Spacer(Modifier.height(4.dp))
        Text(if (lang == "EN") "Pick shark to compare:" else "Elige tiburón para comparar:", color = Color(0xFFB0CADF), fontSize = 10.sp)
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items(pool, key = { it.id }) { s ->
                val sel = s.id == other.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) SharkCyan.copy(alpha = 0.25f) else Color(0xAA062238))
                        .border(1.dp, if (sel) SharkCyan else GlassPanelBorder, RoundedCornerShape(10.dp))
                        .clickable { onPickOther(s.id) }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (lang == "EN") s.nameEn else s.nameEs, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("⚔${s.baseDamage} ❤${s.baseHealth}", color = SharkGold, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun MegalodonPanel(
    state: com.example.game.AncientMegalodonChallengeState,
    missions: List<com.example.game.MissionSharkChallengeState>,
    selectedSharkId: String,
    lang: String,
    onSelectPreview: (String) -> Unit,
    onClaimMegalodon: () -> Unit,
    onClaimMissionShark: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Card 1: Ancient Megalodon
        val megSelected = selectedSharkId == OceanEvolutionCatalog.ANCIENT_MEGALODON_ID
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (megSelected) SharkGold.copy(alpha = 0.14f) else Color(0xAA062238))
                .border(1.5.dp, if (megSelected) SharkGold else GlassPanelBorder, RoundedCornerShape(14.dp))
                .clickable { onSelectPreview(OceanEvolutionCatalog.ANCIENT_MEGALODON_ID) }
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("🔱 MEGALODÓN ANTIGUO", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 13.5.sp)
            Text(
                if (lang == "EN") "Complete ocean challenges to unlock the Ancient Megalodon, its Mythic Runes, and Badge!"
                else "Completa desafíos oceánicos para desbloquear al Megalodón Antiguo, Runas Míticas e Insignia.",
                color = Color(0xFFD6E4F0),
                fontSize = 9.5.sp
            )
            ChallengeRow(if (lang == "EN") "Kills" else "Eliminaciones", state.kills, state.killsGoal, Color(0xFFFF5252))
            ChallengeRow(if (lang == "EN") "Bosses Defeated" else "Jefes Derrotados", state.bossKills, state.bossKillsGoal, SharkGold)
            ChallengeRow(if (lang == "EN") "Barrels Broken" else "Barriles Rotos", state.barrelsBroken, state.barrelsGoal, Color(0xFFFFB74D))
            ChallengeRow(if (lang == "EN") "Secret Caves Looted" else "Cuevas Saqueadas", state.cavesLooted, state.cavesGoal, SharkEmerald)
            ChallengeRow(if (lang == "EN") "Ocean Discoveries" else "Hallazgos Marinos", state.discoveries, state.discoveriesGoal, SharkCyan)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            state.isUnlocked -> Brush.horizontalGradient(listOf(SharkEmerald, Color(0xFF00A152)))
                            state.allGoalsMet -> Brush.horizontalGradient(listOf(SharkGold, Color(0xFFFF8F00)))
                            else -> Brush.horizontalGradient(listOf(Color(0xFF26384B), Color(0xFF1A2836)))
                        }
                    )
                    .border(1.5.dp, if (state.isUnlocked || state.allGoalsMet) Color.White else GlassPanelBorder, RoundedCornerShape(12.dp))
                    .testTag("lab_claim_megalodon")
                    .clickable(enabled = state.isUnlocked || state.allGoalsMet, onClick = onClaimMegalodon),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when {
                        state.isUnlocked -> if (lang == "EN") "EQUIP ANCIENT MEGALODON" else "EQUIPAR MEGALODÓN ANTIGUO"
                        state.allGoalsMet -> if (lang == "EN") "UNLOCK LEGENDARY SHARK!" else "¡DESBLOQUEAR + INSIGNIA!"
                        else -> "${(state.overallProgress * 100).toInt()}% ${if (lang == "EN") "COMPLETED" else "COMPLETADO"}"
                    },
                    color = if (state.allGoalsMet && !state.isUnlocked) Color(0xFF021426) else Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 10.5.sp
                )
            }
        }

        // Cards 2..4: 3 New Collectible Mission Sharks
        Text(
            if (lang == "EN") "MAP RELIC MISSIONS (3 SHARKS)" else "MISIONES DE RELIQUIAS EN MAPAS (3 TIBURONES)",
            color = SharkCyan,
            fontFamily = SharkDisplayFont,
            fontSize = 11.5.sp
        )
        missions.forEach { m ->
            val selected = selectedSharkId == m.sharkId
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) m.accent.copy(alpha = 0.16f) else Color(0xAA062238))
                    .border(1.5.dp, if (selected) m.accent else GlassPanelBorder, RoundedCornerShape(14.dp))
                    .clickable { onSelectPreview(m.sharkId) }
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (lang == "EN") m.titleEn else m.titleEs,
                        color = m.accent,
                        fontFamily = SharkDisplayFont,
                        fontSize = 12.5.sp
                    )
                    Text(
                        "+💎${m.rewardGems}",
                        color = SharkCyan,
                        fontFamily = SharkDisplayFont,
                        fontSize = 10.5.sp
                    )
                }
                Text(
                    if (lang == "EN") m.subtitleEn else m.subtitleEs,
                    color = Color(0xFFD6E4F0),
                    fontSize = 9.5.sp
                )
                m.goals.forEach { g ->
                    ChallengeRow(if (lang == "EN") g.labelEn else g.labelEs, g.current, g.goal, g.color)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                m.isUnlocked -> Brush.horizontalGradient(listOf(SharkEmerald, Color(0xFF00A152)))
                                m.allGoalsMet -> Brush.horizontalGradient(listOf(m.accent, m.accent.copy(alpha = 0.72f)))
                                else -> Brush.horizontalGradient(listOf(Color(0xFF26384B), Color(0xFF1A2836)))
                            }
                        )
                        .border(1.4.dp, if (m.isUnlocked || m.allGoalsMet) Color.White else GlassPanelBorder, RoundedCornerShape(12.dp))
                        .testTag("lab_claim_${m.sharkId}")
                        .clickable(enabled = m.isUnlocked || m.allGoalsMet) { onClaimMissionShark(m.sharkId) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when {
                            m.isUnlocked -> if (lang == "EN") "EQUIP ${m.titleEn.uppercase()}" else "EQUIPAR"
                            m.allGoalsMet -> if (lang == "EN") "CLAIM SHARK + ${m.rewardGems} GEMS" else "¡RECLAMAR + ${m.rewardGems} GEMAS!"
                            else -> "${(m.overallProgress * 100).toInt()}% ${if (lang == "EN") "COMPLETED" else "COMPLETADO"}"
                        },
                        color = if (m.allGoalsMet && !m.isUnlocked) Color(0xFF021426) else Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 10.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoveriesPanel(discoveredIds: Set<String>, lang: String) {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        items(OceanEvolutionCatalog.discoveries, key = { it.id }) { d ->
            val found = discoveredIds.contains(d.id)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (found) d.accent.copy(alpha = 0.16f) else Color(0xAA062238))
                    .border(1.2.dp, if (found) d.accent else GlassPanelBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(d.icon, fontSize = 20.sp)
                    Column {
                        Text(if (lang == "EN") d.nameEn else d.nameEs, color = if (found) Color.White else Color(0xFFB0BEC5), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        Text(if (lang == "EN") d.descEn else d.descEs, color = Color(0xFF90B2CE), fontSize = 9.5.sp)
                    }
                }
                Text(
                    if (found) "✓" else "🪙${d.rewardCoins}",
                    color = if (found) SharkEmerald else SharkGold,
                    fontFamily = SharkDisplayFont,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun StatBarRow(label: String, value: Int, maxVal: Int, color: Color, bonusPct: Int) {
    val ratio = (value.toFloat() / maxVal.coerceAtLeast(1)).coerceIn(0.05f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color(0xFFD6E4F0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(if (bonusPct > 0) "$value (+$bonusPct%)" else "$value", color = color, fontFamily = SharkDisplayFont, fontSize = 11.sp)
        }
        Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF0A2034))) {
            Box(modifier = Modifier.fillMaxWidth(ratio).fillMaxHeight().background(color))
        }
    }
}

@Composable
private fun CompareRow(label: String, a: Int, b: Int) {
    val aColor = if (a >= b) SharkEmerald else Color(0xFFFF8A80)
    val bColor = if (b >= a) SharkEmerald else Color(0xFFFF8A80)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("$a", color = aColor, fontFamily = SharkDisplayFont, fontSize = 11.sp)
        Text(label, color = Color(0xFFB0CADF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text("$b", color = bColor, fontFamily = SharkDisplayFont, fontSize = 11.sp)
    }
}

@Composable
private fun ChallengeRow(label: String, current: Int, goal: Int, color: Color) {
    val ratio = (current.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Text("${current.coerceAtMost(goal)} / $goal", color = if (current >= goal) SharkEmerald else color, fontFamily = SharkDisplayFont, fontSize = 10.5.sp)
        }
        Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF0A2034))) {
            Box(modifier = Modifier.fillMaxWidth(ratio).fillMaxHeight().background(if (current >= goal) SharkEmerald else color))
        }
    }
}
