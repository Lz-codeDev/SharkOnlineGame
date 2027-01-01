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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class FriendRelationStatus {
    NONE,
    PENDING_OUT,
    PENDING_IN,
    ACCEPTED
}

@Composable
fun rememberFlameTime(): Float {
    val infinite = rememberInfiniteTransition(label = "flame_aura_time")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flame_phase"
    )
    return t
}

private fun buildGoldCrimsonFilter(): ColorFilter {
    // Shifts purple/magenta plasma flame toward blazing orange-red-gold for Level 50+ non-Creators
    val matrix = ColorMatrix(
        floatArrayOf(
            1.45f, 0.35f, 0.15f, 0f, 18f,
            0.22f, 0.78f, 0.05f, 0f, -12f,
            0.00f, 0.05f, 0.18f, 0f, -20f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorFilter.colorMatrix(matrix)
}

/**
 * Draws a crisp golden royal crown resting on top of the Creator's avatar ring.
 */
private fun DrawScope.drawCreatorCrown(
    cx: Float,
    topY: Float,
    width: Float,
    height: Float,
    shimmer: Float
) {
    val half = width * 0.5f
    val crownPath = Path().apply {
        moveTo(cx - half * 0.78f, topY + height)
        lineTo(cx - half, topY + height * 0.24f)
        lineTo(cx - half * 0.38f, topY + height * 0.58f)
        lineTo(cx, topY)
        lineTo(cx + half * 0.38f, topY + height * 0.58f)
        lineTo(cx + half, topY + height * 0.24f)
        lineTo(cx + half * 0.78f, topY + height)
        close()
    }
    drawPath(
        crownPath,
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFFF8C4), Color(0xFFFFD54F), Color(0xFFE68A00)),
            startY = topY,
            endY = topY + height
        )
    )
    drawPath(
        crownPath,
        color = Color(0xFFFFFDE7).copy(alpha = 0.85f + 0.15f * shimmer),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawLine(
        color = Color(0xFFBF6D00),
        start = Offset(cx - half * 0.74f, topY + height * 0.84f),
        end = Offset(cx + half * 0.74f, topY + height * 0.84f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    listOf(
        Offset(cx - half, topY + height * 0.22f),
        Offset(cx, topY - 1f),
        Offset(cx + half, topY + height * 0.22f)
    ).forEach { tip ->
        drawCircle(Color(0xFFFFF59D), radius = 3.2f, center = tip)
        drawCircle(Color.White, radius = 1.4f, center = tip)
    }
    drawCircle(Color(0xFFFF2BD6), radius = 3.4f, center = Offset(cx, topY + height * 0.68f))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = 1.3f, center = Offset(cx - 0.8f, topY + height * 0.65f))
}

/**
 * Level tier visual classification so every progression bracket feels distinct and alive.
 */
enum class LevelVisualTier {
    BUBBLES_CYAN,      // Lv 1–9
    ORBIT_EMERALD,     // Lv 10–24
    SHIMMER_GOLD,      // Lv 25–49
    PLASMA_CRIMSON,    // Lv 50–99
    MYTHIC_PRISM,      // Lv 100+
    CREATOR_ROYAL      // CREADOR
}

fun levelVisualTier(level: Int, isCreator: Boolean): LevelVisualTier = when {
    isCreator -> LevelVisualTier.CREATOR_ROYAL
    level >= 100 -> LevelVisualTier.MYTHIC_PRISM
    level >= 50 -> LevelVisualTier.PLASMA_CRIMSON
    level >= 25 -> LevelVisualTier.SHIMMER_GOLD
    level >= 10 -> LevelVisualTier.ORBIT_EMERALD
    else -> LevelVisualTier.BUBBLES_CYAN
}

private fun buildMythicPrismFilter(): ColorFilter {
    // Cool cyan-violet electric tint for Level 100+ non-Creators
    val matrix = ColorMatrix(
        floatArrayOf(
            0.95f, 0.12f, 0.45f, 0f, 12f,
            0.05f, 1.15f, 0.35f, 0f, 20f,
            0.30f, 0.25f, 1.55f, 0f, 36f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorFilter.colorMatrix(matrix)
}

/**
 * Animated circular level badge with unique visual effects for EVERY level bracket:
 * - 1–9: Rising cyan bubbles & gentle ripple
 * - 10–24: Rotating emerald/cyan orbital ring
 * - 25–49: Golden shimmer halo & orbiting stars
 * - 50–99: Blazing orange/crimson plasma fire
 * - 100+: Mythic cyan/violet/gold dual aura & fast embers
 * - CREADOR: Royal magenta/gold plasma
 */
@Composable
fun FlameLevelBadge(
    level: Int,
    isCreator: Boolean = false,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val tier = levelVisualTier(level, isCreator)
    val hasPlasma = tier == LevelVisualTier.PLASMA_CRIMSON ||
        tier == LevelVisualTier.MYTHIC_PRISM ||
        tier == LevelVisualTier.CREATOR_ROYAL
    val animPhase = rememberFlameTime()
    val flameBitmap = if (hasPlasma) ImageBitmap.imageResource(R.drawable.img_flame_aura_creator) else null
    val levelFilter = remember(tier) {
        when (tier) {
            LevelVisualTier.PLASMA_CRIMSON -> buildGoldCrimsonFilter()
            LevelVisualTier.MYTHIC_PRISM -> buildMythicPrismFilter()
            else -> null
        }
    }

    Box(
        modifier = modifier.size(if (hasPlasma) size + 22.dp else size + 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (this.size.minDimension <= 1f) return@Canvas
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseR = size.toPx() / 2f

            when (tier) {
                LevelVisualTier.BUBBLES_CYAN -> {
                    val pulse = 1f + sin(animPhase * 1.5f) * 0.08f
                    drawCircle(
                        color = SharkCyan.copy(alpha = 0.25f),
                        radius = baseR * 1.18f * pulse,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.8f)
                    )
                    for (i in 0 until 4) {
                        val p = ((animPhase / (2f * PI.toFloat())) + i * 0.25f) % 1f
                        val bx = cx + sin(p * 6f + i * 1.9f) * baseR * 0.72f
                        val by = cy + baseR * 0.85f - p * baseR * 1.9f
                        drawCircle(
                            color = Color(0xFFB2EBF2).copy(alpha = (1f - p) * 0.85f),
                            radius = 2.0f + (1f - p) * 2.0f,
                            center = Offset(bx, by)
                        )
                    }
                }
                LevelVisualTier.ORBIT_EMERALD -> {
                    val rotDeg = (animPhase * 180f / PI.toFloat()) % 360f
                    withTransform({
                        translate(cx, cy)
                        rotate(rotDeg, pivot = Offset.Zero)
                    }) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, Color(0xFF00E676), Color(0xFF00E5FF), Color.Transparent)
                            ),
                            radius = baseR * 1.16f,
                            center = Offset.Zero,
                            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                        )
                    }
                    for (i in 0 until 2) {
                        val a = animPhase * 2f + i * PI.toFloat()
                        drawCircle(
                            color = Color(0xFF69F0AE),
                            radius = 3.0f,
                            center = Offset(cx + cos(a) * baseR * 1.16f, cy + sin(a) * baseR * 1.16f)
                        )
                    }
                }
                LevelVisualTier.SHIMMER_GOLD -> {
                    val pulse = 1f + sin(animPhase * 2.2f) * 0.06f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFFD54F).copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = baseR * 1.32f * pulse
                        ),
                        radius = baseR * 1.32f * pulse,
                        center = Offset(cx, cy)
                    )
                    for (i in 0 until 4) {
                        val a = animPhase * 1.4f + i * (PI.toFloat() / 2f)
                        val sx = cx + cos(a) * baseR * 1.16f
                        val sy = cy + sin(a) * baseR * 1.16f
                        drawCircle(Color(0xFFFFF59D), radius = 3.2f, center = Offset(sx, sy))
                        drawCircle(Color.White, radius = 1.4f, center = Offset(sx, sy))
                    }
                }
                LevelVisualTier.PLASMA_CRIMSON,
                LevelVisualTier.MYTHIC_PRISM,
                LevelVisualTier.CREATOR_ROYAL -> {
                    if (flameBitmap != null) {
                        val drawSide = (this.size.minDimension * 1.16f).roundToInt().coerceAtLeast(2)
                        val half = drawSide / 2
                        val flickerA = 1f + sin(animPhase * 2f) * 0.05f
                        val rotA = sin(animPhase) * (if (tier == LevelVisualTier.MYTHIC_PRISM) 14f else 9f)
                        val glowColor = when (tier) {
                            LevelVisualTier.CREATOR_ROYAL -> Color(0xFFFF2BD6)
                            LevelVisualTier.MYTHIC_PRISM -> Color(0xFF00E5FF)
                            else -> Color(0xFFFF6D00)
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(glowColor.copy(alpha = 0.46f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = this.size.minDimension * 0.52f
                            ),
                            radius = this.size.minDimension * 0.52f,
                            center = Offset(cx, cy)
                        )
                        withTransform({
                            translate(cx, cy)
                            rotate(rotA, pivot = Offset.Zero)
                            scale(flickerA, flickerA, pivot = Offset.Zero)
                        }) {
                            drawImage(
                                image = flameBitmap,
                                dstOffset = IntOffset(-half, -half),
                                dstSize = IntSize(drawSide, drawSide),
                                alpha = 0.96f,
                                colorFilter = levelFilter,
                                blendMode = BlendMode.Screen
                            )
                        }
                        val flickerB = 1.03f + cos(animPhase * 3f) * 0.045f
                        withTransform({
                            translate(cx, cy)
                            rotate(-rotA * 0.85f, pivot = Offset.Zero)
                            scale(-flickerB, flickerB, pivot = Offset.Zero)
                        }) {
                            drawImage(
                                image = flameBitmap,
                                dstOffset = IntOffset(-half, -half),
                                dstSize = IntSize(drawSide, drawSide),
                                alpha = 0.64f,
                                colorFilter = levelFilter,
                                blendMode = BlendMode.Screen
                            )
                        }
                        if (tier == LevelVisualTier.MYTHIC_PRISM) {
                            // Orbiting golden/cyan mythic ring for Lv 100+
                            val ringRot = (animPhase * 180f / PI.toFloat()) % 360f
                            withTransform({
                                translate(cx, cy)
                                rotate(ringRot, pivot = Offset.Zero)
                            }) {
                                drawCircle(
                                    brush = Brush.sweepGradient(
                                        listOf(Color.Transparent, Color(0xFFFFD54F), Color(0xFF00E5FF), Color(0xFFE040FB), Color.Transparent)
                                    ),
                                    radius = baseR * 1.18f,
                                    center = Offset.Zero,
                                    style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }
                }
            }
        }
        val innerBrush = when (tier) {
            LevelVisualTier.CREATOR_ROYAL -> Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF6D00), Color(0xFF9C27B0)))
            LevelVisualTier.MYTHIC_PRISM -> Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFF4081)))
            LevelVisualTier.PLASMA_CRIMSON -> Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF5722), Color(0xFFB71C1C)))
            LevelVisualTier.SHIMMER_GOLD -> Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFE65100)))
            LevelVisualTier.ORBIT_EMERALD -> Brush.verticalGradient(listOf(Color(0xFF69F0AE), Color(0xFF00897B)))
            LevelVisualTier.BUBBLES_CYAN -> Brush.verticalGradient(listOf(SharkCyan, SharkCyanDark))
        }
        val borderColor = when (tier) {
            LevelVisualTier.CREATOR_ROYAL, LevelVisualTier.PLASMA_CRIMSON, LevelVisualTier.SHIMMER_GOLD -> Color(0xFFFFF59D)
            LevelVisualTier.MYTHIC_PRISM -> Color(0xFF84FFFF)
            LevelVisualTier.ORBIT_EMERALD -> Color(0xFFB9F6CA)
            LevelVisualTier.BUBBLES_CYAN -> Color.White
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(innerBrush)
                .border(2.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$level",
                color = if (tier == LevelVisualTier.SHIMMER_GOLD) Color(0xFF2B1700) else Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = if (level >= 100) 12.sp else 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Compact photorealistic plasma fire aura & royal crown around the circular shark avatar
 * in ProfileModal. Sized tightly so it frames the avatar without covering the user's banner.
 */
@Composable
fun ProfileFlameAvatarRing(
    isCreator: Boolean,
    hasFlames: Boolean,
    level: Int = if (isCreator) 100 else if (hasFlames) 50 else 1,
    modifier: Modifier = Modifier
) {
    val tier = levelVisualTier(level, isCreator)
    if (!hasFlames && !isCreator) return
    val phase = rememberFlameTime()
    val flameBitmap = ImageBitmap.imageResource(R.drawable.img_flame_aura_creator)
    val flameFilter = remember(tier) {
        when (tier) {
            LevelVisualTier.PLASMA_CRIMSON -> buildGoldCrimsonFilter()
            LevelVisualTier.MYTHIC_PRISM -> buildMythicPrismFilter()
            else -> null
        }
    }

    Canvas(modifier = modifier) {
        if (size.minDimension <= 1f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f + (if (isCreator) 5.dp.toPx() else 0f)
        val r = size.minDimension * 0.34f
        val midGlow = when (tier) {
            LevelVisualTier.CREATOR_ROYAL -> Color(0xFFFF2BD6)
            LevelVisualTier.MYTHIC_PRISM -> Color(0xFF00E5FF)
            else -> Color(0xFFFF5722)
        }
        val outerGlow = when (tier) {
            LevelVisualTier.CREATOR_ROYAL -> Color(0xFF8E24AA)
            LevelVisualTier.MYTHIC_PRISM -> Color(0xFF651FFF)
            else -> Color(0xFFD50000)
        }

        // Tighter ambient glow so custom profile banners remain crisp & clearly visible!
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color(0xFFFF9100).copy(alpha = 0.22f),
                    midGlow.copy(alpha = 0.24f),
                    outerGlow.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.56f
            ),
            radius = size.minDimension * 0.56f,
            center = Offset(cx, cy),
            blendMode = BlendMode.Screen
        )

        val baseSide = (size.minDimension * 1.16f).roundToInt().coerceAtLeast(2)
        val half = baseSide / 2
        val breathA = 1.0f + sin(phase * 2f) * 0.04f
        val breathB = 1.03f + cos(phase * 3f) * 0.045f
        val tiltA = sin(phase) * 7f
        val tiltB = cos(phase * 1.5f) * 10f

        withTransform({
            translate(cx, cy)
            rotate(tiltA, pivot = Offset.Zero)
            scale(breathA, breathA + 0.03f, pivot = Offset.Zero)
        }) {
            drawImage(
                image = flameBitmap,
                dstOffset = IntOffset(-half, -half),
                dstSize = IntSize(baseSide, baseSide),
                alpha = 0.94f,
                colorFilter = flameFilter,
                blendMode = BlendMode.Screen
            )
        }

        val sideB = (baseSide * 1.06f).roundToInt().coerceAtLeast(2)
        val halfB = sideB / 2
        withTransform({
            translate(cx, cy - r * 0.05f)
            rotate(tiltB, pivot = Offset.Zero)
            scale(-breathB, breathB + 0.04f, pivot = Offset.Zero)
        }) {
            drawImage(
                image = flameBitmap,
                dstOffset = IntOffset(-halfB, -halfB),
                dstSize = IntSize(sideB, sideB),
                alpha = 0.60f + 0.12f * sin(phase * 4f),
                colorFilter = flameFilter,
                blendMode = BlendMode.Screen
            )
        }

        for (s in 0 until 12) {
            val prog = ((phase / (2f * PI.toFloat())) + s * 0.083f) % 1f
            val side = if (s % 2 == 0) -1f else 1f
            val sx = cx + side * (r * (0.72f + 0.48f * sin(s * 2.1f + phase * 1.2f)))
            val sy = cy + r * 0.6f - prog * (r * 2.1f)
            val emberColor = when (s % 3) {
                0 -> Color(0xFFFFF8E1)
                1 -> if (tier == LevelVisualTier.CREATOR_ROYAL) Color(0xFFFF6CF0) else if (tier == LevelVisualTier.MYTHIC_PRISM) Color(0xFF84FFFF) else Color(0xFFFFAB40)
                else -> Color(0xFFFFB300)
            }
            val a = (1f - prog).coerceIn(0f, 1f)
            drawCircle(
                color = emberColor.copy(alpha = a * 0.9f),
                radius = (1.0f + (1f - prog) * 1.6f),
                center = Offset(sx, sy),
                blendMode = BlendMode.Screen
            )
        }

        // Compact golden royal crown resting neatly right above the Creator's avatar ring
        if (isCreator) {
            val crownShimmer = 0.5f + 0.5f * sin(phase * 2f)
            drawCreatorCrown(
                cx = cx,
                topY = cy - r - r * 0.46f,
                width = r * 0.86f,
                height = r * 0.42f,
                shimmer = crownShimmer
            )
        }
    }
}

@Composable
fun FlameLevelPill(
    level: Int,
    lang: String,
    isCreator: Boolean,
    modifier: Modifier = Modifier
) {
    val tier = levelVisualTier(level, isCreator)
    val phase = rememberFlameTime()
    val pulseAlpha = 0.72f + 0.28f * sin(phase * (if (tier == LevelVisualTier.MYTHIC_PRISM || tier == LevelVisualTier.CREATOR_ROYAL) 2.5f else 1.5f))
    val shape = RoundedCornerShape(14.dp)

    val bgBrush = when (tier) {
        LevelVisualTier.CREATOR_ROYAL -> Brush.horizontalGradient(listOf(Color(0xEE2B0747), Color(0xEE6A1B9A), Color(0xEEFF6D00)))
        LevelVisualTier.MYTHIC_PRISM -> Brush.horizontalGradient(listOf(Color(0xEE0B1E40), Color(0xEE4A148C), Color(0xEE00838F)))
        LevelVisualTier.PLASMA_CRIMSON -> Brush.horizontalGradient(listOf(Color(0xEE4E0E04), Color(0xEEBF360C), Color(0xEEFF6F00)))
        LevelVisualTier.SHIMMER_GOLD -> Brush.horizontalGradient(listOf(Color(0xEE4A3200), Color(0xEE8D5B00), Color(0xEE4A3200)))
        LevelVisualTier.ORBIT_EMERALD -> Brush.horizontalGradient(listOf(Color(0xDD042E24), Color(0xDD00695C)))
        LevelVisualTier.BUBBLES_CYAN -> Brush.horizontalGradient(listOf(Color(0xCC062848), Color(0xCC062848)))
    }
    val borderCol = when (tier) {
        LevelVisualTier.CREATOR_ROYAL -> SharkGold.copy(alpha = pulseAlpha)
        LevelVisualTier.MYTHIC_PRISM -> Color(0xFF84FFFF).copy(alpha = pulseAlpha)
        LevelVisualTier.PLASMA_CRIMSON -> Color(0xFFFFAB40).copy(alpha = pulseAlpha)
        LevelVisualTier.SHIMMER_GOLD -> SharkGold.copy(alpha = pulseAlpha)
        LevelVisualTier.ORBIT_EMERALD -> Color(0xFF69F0AE).copy(alpha = pulseAlpha)
        LevelVisualTier.BUBBLES_CYAN -> SharkCyan.copy(alpha = pulseAlpha)
    }
    val icon = when (tier) {
        LevelVisualTier.CREATOR_ROYAL -> "👑 "
        LevelVisualTier.MYTHIC_PRISM -> "⚡ "
        LevelVisualTier.PLASMA_CRIMSON -> "🔥 "
        LevelVisualTier.SHIMMER_GOLD -> "⭐ "
        LevelVisualTier.ORBIT_EMERALD -> "💠 "
        LevelVisualTier.BUBBLES_CYAN -> "🫧 "
    }
    val textColor = when (tier) {
        LevelVisualTier.CREATOR_ROYAL, LevelVisualTier.PLASMA_CRIMSON, LevelVisualTier.SHIMMER_GOLD -> Color(0xFFFFF59D)
        LevelVisualTier.MYTHIC_PRISM -> Color(0xFFE0F7FA)
        LevelVisualTier.ORBIT_EMERALD -> Color(0xFFB9F6CA)
        LevelVisualTier.BUBBLES_CYAN -> Color.White
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(1.5.dp, borderCol, shape)
            .padding(horizontal = 11.dp, vertical = 4.dp)
    ) {
        Text(
            text = icon + (if (lang == "EN") "Level: $level" else "Nivel: $level"),
            color = textColor,
            fontFamily = SharkDisplayFont,
            fontSize = 12.sp
        )
    }
}
