package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.game.sharkDrawableRes
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkGoldDark
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun StreakRewardModal(
    account: AccountEntity,
    lang: String,
    feedback: String?,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val remainingMs = if (account.lastStreakClaimAt > 0L) {
        ((account.lastStreakClaimAt + GameCatalog.STREAK_COOLDOWN_MS) - nowMs).coerceAtLeast(0L)
    } else 0L
    val canClaim = remainingMs == 0L
    val nextClaimDay = (account.streakDay % 7) + 1
    val countdownText = formatCountdown(remainingMs)

    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8010A15))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF0A325A), Color(0xFF03152A))))
                .border(2.2.dp, Brush.horizontalGradient(listOf(SharkCyan, SharkGold, SharkCyan)), shape)
                .clickable(enabled = false) {}
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = SharkGold, modifier = Modifier.size(24.dp))
                    Column {
                        Text(
                            if (lang == "EN") "7-DAY LOGIN STREAK" else "RACHA DE 7 DÍAS",
                            color = Color.White, fontFamily = SharkDisplayFont, fontSize = 19.sp
                        )
                        Text(
                            if (canClaim) {
                                if (lang == "EN") "Reward ready! Day $nextClaimDay available" else "¡Regalo listo! Día $nextClaimDay disponible"
                            } else {
                                if (lang == "EN") "Next gift in: $countdownText" else "Siguiente regalo en: $countdownText"
                            },
                            color = if (canClaim) SharkEmerald else SharkGold,
                            fontFamily = SharkHeadingFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFFBFE6FF))
                }
            }

            // 7 Day tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameCatalog.streakRewards.forEach { reward ->
                    val claimed = if (canClaim && account.streakDay == 7) false else reward.day <= account.streakDay
                    val isCurrent = canClaim && reward.day == nextClaimDay
                    val isDay7 = reward.day == 7
                    val borderCol = when {
                        isCurrent -> SharkGold
                        claimed -> SharkEmerald.copy(alpha = 0.8f)
                        isDay7 -> SharkCyan
                        else -> Color(0x6638C8FF)
                    }
                    val bgBrush = when {
                        isCurrent -> Brush.verticalGradient(listOf(Color(0xFF4A3100), Color(0xFF1F1200)))
                        claimed -> Brush.verticalGradient(listOf(Color(0xFF0A3D28), Color(0xFF041C13)))
                        isDay7 -> Brush.verticalGradient(listOf(Color(0xFF0F4C75), Color(0xFF061E36)))
                        else -> Brush.verticalGradient(listOf(Color(0xCC062440), Color(0xCC031425)))
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .weight(if (isDay7) 1.3f else 1f)
                            .height(112.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgBrush)
                            .border(if (isCurrent) 2.2.dp else 1.2.dp, borderCol, RoundedCornerShape(14.dp))
                            .padding(horizontal = 4.dp, vertical = 7.dp)
                    ) {
                        Text(
                            if (lang == "EN") "DAY ${reward.day}" else "DÍA ${reward.day}",
                            color = if (isCurrent) SharkGold else TextSecondary,
                            fontFamily = SharkDisplayFont,
                            fontSize = 10.sp
                        )
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                            when (reward.type) {
                                "GEMS" -> Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF40C4FF), modifier = Modifier.size(34.dp))
                                "SHARK" -> Image(
                                    painter = painterResource(id = sharkDrawableRes(reward.sharkId)),
                                    contentDescription = reward.labelEs,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                                else -> Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SharkGold, modifier = Modifier.size(34.dp))
                            }
                            if (claimed) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(Color(0xDD04291A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SharkEmerald, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(
                            if (lang == "EN") reward.labelEn else reward.labelEs,
                            color = Color.White,
                            fontFamily = SharkHeadingFont,
                            fontSize = if (isDay7) 9.sp else 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 11.sp
                        )
                    }
                }
            }

            if (!feedback.isNullOrBlank()) {
                Text(
                    feedback,
                    color = SharkGold,
                    fontFamily = SharkHeadingFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bottom claim button / countdown timer
            if (canClaim) {
                GlossyMenuButton(
                    text = if (lang == "EN") "CLAIM DAY $nextClaimDay" else "RECLAMAR DÍA $nextClaimDay",
                    icon = Icons.Rounded.CardGiftcard,
                    topColor = SharkEmerald,
                    bottomColor = SharkEmeraldDark,
                    borderColor = Color(0xFFA7FFC0),
                    height = 48.dp,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(0.65f),
                    testTag = "btn_claim_streak",
                    onClick = onClaim
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xCC041B30))
                        .border(1.4.dp, SharkGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = SharkGold, modifier = Modifier.size(18.dp))
                    Text(
                        "${if (lang == "EN") "NEXT REWARD:" else "PRÓXIMO REGALO:"} $countdownText",
                        color = SharkGold,
                        fontFamily = SharkDisplayFont,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(Modifier.height(1.dp))
        }
    }
}

private fun formatCountdown(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
}
