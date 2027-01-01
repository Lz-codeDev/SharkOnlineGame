package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Payments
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.COIN_PACKAGES
import com.example.data.CurrencyPackKind
import com.example.data.CurrencyPackage
import com.example.data.DAILY_SPEND_LIMIT_USD
import com.example.data.GEM_PACKAGES
import com.example.data.PaymentMethod
import com.example.data.StorePurchaseRecord
import com.example.ui.theme.SharkAmber
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkGoldDark
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CurrencyStoreTab(
    accountId: Int,
    firstPurchaseAvailable: Boolean,
    gemPromoActive: Boolean,
    gemPromoEndsAtMs: Long,
    spentTodayUsd: Double,
    myPurchases: List<StorePurchaseRecord>,
    onPurchaseConfirmed: (pack: CurrencyPackage, method: PaymentMethod) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.OFFICIAL_STORE) }
    var showHistory by remember { mutableStateOf(false) }
    var checkoutPack by remember { mutableStateOf<CurrencyPackage?>(null) }

    val pulse by rememberInfiniteTransition(label = "promo_pulse").animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Promo & Anti-fraud Status Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (gemPromoActive) {
                val hrsLeft = (((gemPromoEndsAtMs - System.currentTimeMillis()).coerceAtLeast(0L)) / 3_600_000L).coerceAtLeast(1L)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4A148C), Color(0xFF880E4F))))
                        .border(1.6.dp, SharkGold.copy(alpha = pulse), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SharkGold, modifier = Modifier.size(16.dp))
                    Text(
                        "¡OFERTA 24H! +50% EXTRA GEMAS (${hrsLeft}h restantes)",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (firstPurchaseAvailable) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xEE0A4D2E))
                        .border(1.4.dp, SharkEmerald, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SharkGold, modifier = Modifier.size(15.dp))
                    Text("PRIMERA COMPRA x2 BONUS", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.weight(if (gemPromoActive) 0.01f else 1f))
            // Daily Spend Limit + History button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xDD062138))
                    .border(1.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                Text(
                    "Límite: \$${String.format(Locale.US, "%.2f", spentTodayUsd)} / \$${DAILY_SPEND_LIMIT_USD.toInt()}",
                    color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0E3A5E))
                    .border(1.dp, SharkGold, RoundedCornerShape(10.dp))
                    .clickable { showHistory = !showHistory }
                    .padding(horizontal = 9.dp)
                    .testTag("store_toggle_history")
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = SharkGold, modifier = Modifier.size(15.dp))
                Text(if (showHistory) "VER PACKS" else "HISTORIAL", color = SharkGold, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        if (showHistory) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD041A2E))
                    .border(1.4.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("MI HISTORIAL DE COMPRAS", color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 14.sp)
                if (myPurchases.isEmpty()) {
                    Text("Aún no tienes compras registradas.", color = TextSecondary, fontSize = 11.sp)
                } else {
                    val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    myPurchases.take(30).forEach { r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF062540))
                                .border(1.dp, if (r.status == "REFUNDED") SharkRuby else SharkEmerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${if (r.kind == CurrencyPackKind.GEMS) "💎" else "🪙"} ${formatNumber(r.deliveredAmount)} ${if (r.kind == CurrencyPackKind.GEMS) "Gemas" else "Coins"} • \$${String.format(Locale.US, "%.2f", r.priceUsd)}",
                                    color = Color.White, fontFamily = SharkHeadingFont, fontSize = 11.sp, fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${r.txId} • ${r.methodLabel} • ${fmt.format(Date(r.timestamp))}${if (r.bonusNotes.isNotBlank()) " • ${r.bonusNotes}" else ""}",
                                    color = TextSecondary, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                if (r.status == "REFUNDED") "REEMBOLSADO" else "COMPLETADO",
                                color = if (r.status == "REFUNDED") SharkRuby else SharkEmerald,
                                fontSize = 9.sp, fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
            return@Column
        }

        // Payment Methods Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("PAGO:", color = SharkCyan, fontFamily = SharkHeadingFont, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            PaymentMethod.entries.forEach { pm ->
                val act = selectedMethod == pm
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (act) Color(0xFF0E4D78) else Color(0xCC041B30))
                        .border(1.4.dp, if (act) SharkGold else Color(0x4438C8FF), RoundedCornerShape(10.dp))
                        .clickable { selectedMethod = pm }
                        .padding(horizontal = 10.dp)
                ) {
                    Icon(
                        if (pm == PaymentMethod.CARD) Icons.Rounded.CreditCard else Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = if (act) SharkGold else SharkCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Text("${pm.label} (${pm.tag})", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Notice about Coins vs Gems utility & Official Billing
        Text(
            "🪙 Coins: se obtienen jugando o comprando.   💎 Gemas (premium): exclusivas para tiburones únicos, mutaciones premium, skins legendarias, Pase Batalla y cambio de nombre. (Entorno demo sin cobro real hasta conectar tienda oficial).",
            color = Color(0xFFB3E5FC),
            fontSize = 9.sp,
            lineHeight = 12.sp
        )

        // COINS SECTION
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SharkGold, modifier = Modifier.size(18.dp))
            Text("PAQUETES DE COINS", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 14.sp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            COIN_PACKAGES.forEach { pack ->
                CurrencyPackCard(
                    pack = pack,
                    firstPurchaseBonus = firstPurchaseAvailable,
                    gemPromoActive = false,
                    onClick = { checkoutPack = pack }
                )
            }
        }

        // GEMS SECTION
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(18.dp))
            Text("PAQUETES DE GEMAS (PREMIUM)", color = SharkCyan, fontFamily = SharkDisplayFont, fontSize = 14.sp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GEM_PACKAGES.forEach { pack ->
                CurrencyPackCard(
                    pack = pack,
                    firstPurchaseBonus = firstPurchaseAvailable,
                    gemPromoActive = gemPromoActive,
                    onClick = { checkoutPack = pack }
                )
            }
        }
    }

    // Checkout Confirmation Dialog
    val pending = checkoutPack
    if (pending != null) {
        val overLimit = spentTodayUsd + pending.priceUsd > DAILY_SPEND_LIMIT_USD
        val multX2 = if (firstPurchaseAvailable) pending.amount else 0
        val promoExtra = if (pending.kind == CurrencyPackKind.GEMS && gemPromoActive) (pending.amount * 50) / 100 else 0
        val totalDelivery = pending.amount + multX2 + promoExtra
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD8010A16))
                .clickable { checkoutPack = null },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .widthIn(min = 340.dp, max = 460.dp)
                    .fillMaxWidth(0.8f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF0A3256), Color(0xFF031426))))
                    .border(2.dp, if (pending.kind == CurrencyPackKind.GEMS) SharkCyan else SharkGold, RoundedCornerShape(20.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CONFIRMAR COMPRA", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 17.sp)
                    IconButton(onClick = { checkoutPack = null }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = Color.White)
                    }
                }
                Text(
                    "${if (pending.kind == CurrencyPackKind.GEMS) "💎" else "🪙"} ${formatNumber(pending.amount)} ${if (pending.kind == CurrencyPackKind.GEMS) "Gemas" else "Coins"}",
                    color = if (pending.kind == CurrencyPackKind.GEMS) SharkCyan else SharkGold,
                    fontFamily = SharkDisplayFont, fontSize = 20.sp
                )
                if (multX2 > 0) {
                    Text("+${formatNumber(multX2)} BONUS PRIMERA COMPRA (x2)", color = SharkEmerald, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                if (promoExtra > 0) {
                    Text("+${formatNumber(promoExtra)} BONUS OFERTA 24H (+50% GEMAS)", color = SharkGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                pending.bonusLabel?.let {
                    Text("Incluye: $it", color = SharkGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "TOTAL A RECIBIR: ${formatNumber(totalDelivery)} ${if (pending.kind == CurrencyPackKind.GEMS) "Gemas" else "Coins"}",
                    color = Color.White, fontFamily = SharkHeadingFont, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Método: ${selectedMethod.label} (${selectedMethod.tag}) • Precio: \$${String.format(Locale.US, "%.2f", pending.priceUsd)}",
                    color = TextSecondary, fontSize = 10.5.sp, textAlign = TextAlign.Center
                )
                if (overLimit) {
                    Text(
                        "Límite diario de \$100 sin verificación alcanzado. Espera 24h o verifica tu cuenta.",
                        color = SharkRuby, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        "Modo prueba oficial: se genera ID anti-fraude TXN y entrega instantánea (sin cargo bancario real).",
                        color = Color(0xFFB3E5FC), fontSize = 9.sp, textAlign = TextAlign.Center
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    GlossyMenuButton(
                        text = "CANCELAR",
                        topColor = Color(0xFF455A64), bottomColor = Color(0xFF263238),
                        height = 48.dp, fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                        onClick = { checkoutPack = null }
                    )
                    GlossyMenuButton(
                        text = if (overLimit) "BLOQUEADO" else "PAGAR \$${String.format(Locale.US, "%.2f", pending.priceUsd)}",
                        icon = Icons.Rounded.CheckCircle,
                        topColor = if (overLimit) SharkRuby else SharkEmerald,
                        bottomColor = if (overLimit) Color(0xFF6B0912) else SharkEmeraldDark,
                        height = 48.dp, fontSize = 12.sp,
                        modifier = Modifier.weight(1.25f),
                        testTag = "store_confirm_pay",
                        onClick = {
                            if (!overLimit) {
                                onPurchaseConfirmed(pending, selectedMethod)
                                checkoutPack = null
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyPackCard(
    pack: CurrencyPackage,
    firstPurchaseBonus: Boolean,
    gemPromoActive: Boolean,
    onClick: () -> Unit
) {
    val isGems = pack.kind == CurrencyPackKind.GEMS
    val accent = if (isGems) SharkCyan else SharkGold
    val isBest = pack.badge == "MEJOR OFERTA"
    val isHot = pack.badge == "MÁS VENDIDO"
    val bonusAmount = (if (firstPurchaseBonus) pack.amount else 0) + (if (isGems && gemPromoActive) (pack.amount * 50) / 100 else 0)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .width(146.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    if (isGems) listOf(Color(0xEE083B5E), Color(0xF503172B))
                    else listOf(Color(0xEE3D2B04), Color(0xF51A1102))
                )
            )
            .border(
                width = if (isBest || isHot) 2.2.dp else 1.2.dp,
                color = if (isBest) SharkGold else if (isHot) SharkRuby else accent.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("store_pack_${pack.id}")
    ) {
        if (pack.badge != null) {
            Text(
                text = pack.badge,
                color = Color.White,
                fontFamily = SharkHeadingFont,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isBest) SharkAmber else SharkRuby)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        } else {
            Spacer(Modifier.height(14.dp))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isGems) "💎" else "🪙",
                fontSize = 22.sp
            )
            Text(
                text = formatNumber(pack.amount),
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 16.sp
            )
            if (bonusAmount > 0) {
                Text(
                    text = "+${formatNumber(bonusAmount)} BONUS",
                    color = SharkEmerald,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            pack.bonusLabel?.let {
                Text(it, color = SharkGold, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(
                    Brush.verticalGradient(
                        if (isGems) listOf(SharkCyan, Color(0xFF0077A8))
                        else listOf(SharkGold, SharkGoldDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "\$${String.format(Locale.US, "%.2f", pack.priceUsd)}",
                color = Color(0xFF021426),
                fontFamily = SharkDisplayFont,
                fontSize = 13.sp
            )
        }
    }
}
