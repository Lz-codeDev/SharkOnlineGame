package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Ornate neon Level Progress modal matching Interfaz_ne_n_de_nivel_100_submarino_25a57eb9.png:
 * - Glowing cyan-purple border with angled top "★ NIVEL ★" plaque and glossy red X button
 * - Ornate crowned golden circular level medal surrounded by real Screen-blended purple plasma fire
 * - Big golden "NIVEL X" title + horizontal flare beam + cyan->green XP bar + remaining XP readout
 * - Bottom "Siguiente Nivel: NIVEL X+1" card with animated upward chevrons
 */
@Composable
fun LevelProgressModal(
    account: AccountEntity,
    lang: String,
    onDismiss: () -> Unit
) {
    val xpNeeded = GameCatalog.xpForLevel(account.level).coerceAtLeast(1)
    val currentXp = account.xp.coerceAtLeast(0)
    val xpRemaining = (xpNeeded - currentXp).coerceAtLeast(0)
    val xpRatio = (currentXp.toFloat() / xpNeeded.toFloat()).coerceIn(0f, 1f)
    val isHighLevel = account.level >= 50 || account.role.equals("CREADOR", ignoreCase = true)
    val flameBitmap = ImageBitmap.imageResource(R.drawable.img_flame_aura_creator)
    val numFmt = NumberFormat.getIntegerInstance(Locale.US)

    val infinite = rememberInfiniteTransition(label = "level_modal_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "level_phase"
    )
    val bounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chevron_bounce"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC8010A16))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .clickable(enabled = false) {}
            ) {
                // Main glowing deep-ocean neon frame
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, end = 8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFA031229), Color(0xFA081236), Color(0xFA0A0828))
                            )
                        )
                        .border(
                            width = 2.6.dp,
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF00E5FF), Color(0xFF2979FF), Color(0xFFD500F9), Color(0xFF00E5FF))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(start = 20.dp, end = 24.dp, top = 30.dp, bottom = 22.dp)
                ) {
                    // LEFT: Ornate crowned Level Medal with real blended plasma fire!
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(168.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val cx = w * 0.5f
                            val cy = h * 0.53f
                            val pulse = 0.5f + 0.5f * sin(phase * 2.3f)

                            // Rotating neon starburst rays behind medal
                            withTransform({ rotate((phase / (2f * PI.toFloat())) * 180f, pivot = Offset(cx, cy)) }) {
                                for (i in 0 until 12) {
                                    val ang = (i / 12f) * 2f * PI.toFloat()
                                    val end = Offset(cx + cos(ang) * w * 0.48f, cy + sin(ang) * h * 0.48f)
                                    drawLine(
                                        brush = Brush.linearGradient(
                                            listOf(
                                                (if (isHighLevel) Color(0xFFE040FB) else SharkCyan).copy(alpha = 0.45f * (0.65f + 0.35f * pulse)),
                                                Color.Transparent
                                            ),
                                            start = Offset(cx, cy),
                                            end = end
                                        ),
                                        start = Offset(cx, cy),
                                        end = end,
                                        strokeWidth = w * 0.055f,
                                        cap = StrokeCap.Round,
                                        blendMode = BlendMode.Screen
                                    )
                                }
                            }

                            // Real plasma fire ring (Screen blended!)
                            val fScale = if (isHighLevel) 1.0f + 0.06f * sin(phase * 2f) else 0.86f + 0.04f * sin(phase * 2f)
                            val fw = (w * fScale).roundToInt().coerceAtLeast(1)
                            val fh = (h * fScale).roundToInt().coerceAtLeast(1)
                            withTransform({ rotate(sin(phase * 2f) * 6f, pivot = Offset(cx, cy)) }) {
                                drawImage(
                                    image = flameBitmap,
                                    dstOffset = IntOffset(((w - fw) * 0.5f).roundToInt(), ((h - fh) * 0.48f).roundToInt()),
                                    dstSize = IntSize(fw, fh),
                                    alpha = if (isHighLevel) 0.96f else 0.52f,
                                    blendMode = BlendMode.Screen
                                )
                            }

                            // Outer glowing purple/cyan halo ring
                            val medalR = w * 0.31f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFF4A148C), Color(0xFF1A0636)),
                                    center = Offset(cx, cy),
                                    radius = (medalR * 1.16f).coerceAtLeast(4f)
                                ),
                                radius = medalR * 1.16f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = if (isHighLevel) Color(0xFFE040FB) else SharkCyan,
                                radius = medalR * 1.14f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 4.5f)
                            )

                            // Ornate golden metallic rim
                            drawCircle(
                                brush = Brush.linearGradient(
                                    listOf(Color(0xFFFFF8C4), SharkGold, Color(0xFFE68A00), Color(0xFFFFF59D))
                                ),
                                radius = medalR,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFF7B1FA2), Color(0xFF280547)),
                                    center = Offset(cx, cy - medalR * 0.15f),
                                    radius = (medalR * 0.84f).coerceAtLeast(4f)
                                ),
                                radius = medalR * 0.84f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color(0xFFFFF59D).copy(alpha = 0.72f + 0.28f * pulse),
                                radius = medalR * 0.85f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.6f)
                            )

                            // Golden royal crown resting on top of the medal
                            val crownW = w * 0.36f
                            val crownH = h * 0.20f
                            val topY = h * 0.05f
                            val half = crownW * 0.5f
                            val crownPath = Path().apply {
                                moveTo(cx - half * 0.78f, topY + crownH)
                                lineTo(cx - half, topY + crownH * 0.24f)
                                lineTo(cx - half * 0.38f, topY + crownH * 0.58f)
                                lineTo(cx, topY)
                                lineTo(cx + half * 0.38f, topY + crownH * 0.58f)
                                lineTo(cx + half, topY + crownH * 0.24f)
                                lineTo(cx + half * 0.78f, topY + crownH)
                                close()
                            }
                            drawPath(
                                crownPath,
                                brush = Brush.verticalGradient(
                                    listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFE68A00)),
                                    startY = topY,
                                    endY = topY + crownH
                                )
                            )
                            drawPath(
                                crownPath,
                                color = Color(0xFFFFFDE7),
                                style = Stroke(width = 2.4f, join = StrokeJoin.Round)
                            )
                            listOf(
                                Offset(cx - half, topY + crownH * 0.24f),
                                Offset(cx, topY),
                                Offset(cx + half, topY + crownH * 0.24f)
                            ).forEach { tip ->
                                drawCircle(Color(0xFFFFF59D), radius = 4f, center = tip)
                                drawCircle(Color.White, radius = 1.8f, center = tip)
                            }
                        }

                        // Center Level Number
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.offset(y = 10.dp)
                        ) {
                            Text(
                                text = "${account.level}",
                                color = Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = if (account.level >= 100) 36.sp else 42.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF4A148C), Color(0xFFAA00FF), Color(0xFF4A148C))
                                        )
                                    )
                                    .border(1.5.dp, Color(0xFFE1BEE7), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 16.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (lang == "EN") "LEVEL" else "NIVEL",
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }
                    }

                    // RIGHT: Level title, flare beam, XP bar, remaining XP, and next level card
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (lang == "EN") "YOUR CURRENT LEVEL:" else "TU NIVEL ACTUAL:",
                            color = Color(0xFFE2F1FF),
                            fontFamily = SharkHeadingFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${if (lang == "EN") "LEVEL" else "NIVEL"} ${account.level}",
                            color = Color(0xFFFFD54F),
                            fontFamily = SharkDisplayFont,
                            fontSize = 36.sp,
                            fontStyle = FontStyle.Italic
                        )
                        // Golden flare beam under title
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        ) {
                            val cy = size.height * 0.5f
                            val travelX = (0.5f + 0.36f * sin(phase * 1.9f)) * size.width
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color(0xFFFF6D00), Color(0xFFFFEA00), Color(0xFFFF6D00), Color.Transparent)
                                ),
                                topLeft = Offset(0f, cy - 2f),
                                size = Size(size.width, 4f),
                                blendMode = BlendMode.Screen
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color.White, Color(0xFFFFD600), Color.Transparent),
                                    center = Offset(travelX, cy),
                                    radius = 22f
                                ),
                                radius = 22f,
                                center = Offset(travelX, cy),
                                blendMode = BlendMode.Screen
                            )
                        }

                        // XP Label + Progress Bar + Numbers
                        Text(
                            text = if (lang == "EN") "EXPERIENCE:" else "EXPERIENCIA:",
                            color = Color(0xFFE2F1FF),
                            fontFamily = SharkHeadingFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF041428))
                                    .border(1.4.dp, Color(0x9938C8FF), RoundedCornerShape(10.dp))
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(xpRatio.coerceAtLeast(0.03f))
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF00E5FF), Color(0xFF00E676), Color(0xFF76FF03))
                                            )
                                        )
                                )
                            }
                            Text(
                                text = "${numFmt.format(currentXp)} / ${numFmt.format(xpNeeded)} XP",
                                color = SharkCyan,
                                fontFamily = SharkDisplayFont,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }

                        Text(
                            text = if (lang == "EN") {
                                "Remaining: ${numFmt.format(xpRemaining)} XP for the next level"
                            } else {
                                "Faltan: ${numFmt.format(xpRemaining)} XP para el siguiente nivel"
                            },
                            color = SharkGold,
                            fontFamily = SharkHeadingFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(Modifier.height(2.dp))

                        // Next Level card with animated double chevrons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xCC110F33), Color(0xCC210C42), Color(0xCC0D1838))
                                    )
                                )
                                .border(1.3.dp, Color(0xAAAB47BC), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardDoubleArrowUp,
                                contentDescription = null,
                                tint = Color(0xFFE040FB),
                                modifier = Modifier
                                    .size(32.dp)
                                    .offset(y = bounce.dp)
                            )
                            Column {
                                Text(
                                    text = if (lang == "EN") "Next Level:" else "Siguiente Nivel:",
                                    color = Color(0xFFD8E6F7),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 10.5.sp,
                                    fontStyle = FontStyle.Italic
                                )
                                Text(
                                    text = "${if (lang == "EN") "LEVEL" else "NIVEL"} ${account.level + 1}",
                                    color = Color(0xFFEA80FC),
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 19.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                }

                // Angled top "★ NIVEL ★" header plaque
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF280648), Color(0xFF4A148C), Color(0xFF280648))
                            )
                        )
                        .border(2.dp, Color(0xFFE040FB), RoundedCornerShape(14.dp))
                        .padding(horizontal = 24.dp, vertical = 5.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFF80FF), modifier = Modifier.size(16.dp))
                    Text(
                        text = if (lang == "EN") "LEVEL" else "NIVEL",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.4.sp
                    )
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFF80FF), modifier = Modifier.size(16.dp))
                }

                // Glossy Red Close "X" button (>= 48dp touch target)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFF5252), Color(0xFFB71C1C))))
                        .border(2.dp, Color(0xFFFFB2B2), RoundedCornerShape(12.dp))
                        .clickable(onClick = onDismiss)
                        .testTag("level_modal_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
