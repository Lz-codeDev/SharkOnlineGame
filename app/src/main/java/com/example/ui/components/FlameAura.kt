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
 * Animated circular level badge surrounded by real photorealistic blended plasma fire
 * for Level >= 50 or Creator.
 */
@Composable
fun FlameLevelBadge(
    level: Int,
    isCreator: Boolean = false,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val hasFlames = level >= 50 || isCreator
    val flamePhase = if (hasFlames) rememberFlameTime() else 0f
    val flameBitmap = if (hasFlames) ImageBitmap.imageResource(R.drawable.img_flame_aura_creator) else null
    val levelFilter = remember(isCreator) { if (isCreator) null else buildGoldCrimsonFilter() }

    Box(
        modifier = modifier.size(if (hasFlames) size + 24.dp else size),
        contentAlignment = Alignment.Center
    ) {
        if (hasFlames && flameBitmap != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (this.size.minDimension <= 1f) return@Canvas
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val drawSide = (this.size.minDimension * 1.18f).roundToInt().coerceAtLeast(2)
                val half = drawSide / 2
                val flickerA = 1f + sin(flamePhase * 2f) * 0.05f
                val rotA = sin(flamePhase) * 9f

                // Ambient glow halo
                val glowColor = if (isCreator) Color(0xFFFF2BD6) else Color(0xFFFF6D00)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(glowColor.copy(alpha = 0.42f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = this.size.minDimension * 0.52f
                    ),
                    radius = this.size.minDimension * 0.52f,
                    center = Offset(cx, cy)
                )

                // Layer 1: Primary blazing fire ring (BlendMode.Screen turns pure black 100% transparent)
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

                // Layer 2: Counter-flipped flickering plasma tongues for organic roaring motion
                val flickerB = 1.03f + cos(flamePhase * 3f) * 0.045f
                withTransform({
                    translate(cx, cy)
                    rotate(-rotA * 0.8f, pivot = Offset.Zero)
                    scale(-flickerB, flickerB, pivot = Offset.Zero)
                }) {
                    drawImage(
                        image = flameBitmap,
                        dstOffset = IntOffset(-half, -half),
                        dstSize = IntSize(drawSide, drawSide),
                        alpha = 0.62f,
                        colorFilter = levelFilter,
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    if (hasFlames) {
                        Brush.verticalGradient(
                            if (isCreator) listOf(Color(0xFFFFEA00), Color(0xFFFF6D00), Color(0xFF9C27B0))
                            else listOf(Color(0xFFFFD54F), Color(0xFFFF5722), Color(0xFFB71C1C))
                        )
                    } else {
                        Brush.verticalGradient(listOf(SharkCyan, SharkCyanDark))
                    }
                )
                .border(2.dp, if (hasFlames) Color(0xFFFFF59D) else Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$level",
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = if (level >= 100) 12.sp else 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Real photorealistic raging plasma fire aura & royal crown around the circular shark avatar
 * in ProfileModal. Uses BlendMode.Screen with dual counter-oscillating fire layers so the
 * pure black image background disappears completely leaving cinematic flames & sparks.
 */
@Composable
fun ProfileFlameAvatarRing(
    isCreator: Boolean,
    hasFlames: Boolean,
    modifier: Modifier = Modifier
) {
    if (!hasFlames && !isCreator) return
    val phase = rememberFlameTime()
    val flameBitmap = ImageBitmap.imageResource(R.drawable.img_flame_aura_creator)
    val flameFilter = remember(isCreator) { if (isCreator) null else buildGoldCrimsonFilter() }

    Canvas(modifier = modifier) {
        if (size.minDimension <= 1f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f + (if (isCreator) 10.dp.toPx() else 0f)
        val r = size.minDimension * 0.34f
        val midGlow = if (isCreator) Color(0xFFFF2BD6) else Color(0xFFFF5722)
        val outerGlow = if (isCreator) Color(0xFF8E24AA) else Color(0xFFD50000)

        // Wide ambient atmospheric fire bloom radiating over the profile banner
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color(0xFFFF9100).copy(alpha = 0.28f),
                    midGlow.copy(alpha = 0.30f),
                    outerGlow.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(cx, cy - r * 0.08f),
                radius = size.minDimension * 0.72f
            ),
            radius = size.minDimension * 0.72f,
            center = Offset(cx, cy - r * 0.08f),
            blendMode = BlendMode.Screen
        )

        // Align the photorealistic plasma ring tightly around the 90dp golden avatar frame
        val baseSide = (size.minDimension * 1.24f).roundToInt().coerceAtLeast(2)
        val half = baseSide / 2
        val breathA = 1.0f + sin(phase * 2f) * 0.045f
        val breathB = 1.04f + cos(phase * 3f) * 0.05f
        val tiltA = sin(phase) * 7f
        val tiltB = cos(phase * 1.5f) * 10f

        // Layer 1: Primary roaring photorealistic fire ring
        withTransform({
            translate(cx, cy - r * 0.06f)
            rotate(tiltA, pivot = Offset.Zero)
            scale(breathA, breathA + 0.04f, pivot = Offset.Zero)
        }) {
            drawImage(
                image = flameBitmap,
                dstOffset = IntOffset(-half, -half),
                dstSize = IntSize(baseSide, baseSide),
                alpha = 0.98f,
                colorFilter = flameFilter,
                blendMode = BlendMode.Screen
            )
        }

        // Layer 2: Mirrored, slightly larger rising plasma turbulence for real animated fire flicker
        val sideB = (baseSide * 1.09f).roundToInt().coerceAtLeast(2)
        val halfB = sideB / 2
        withTransform({
            translate(cx, cy - r * 0.14f)
            rotate(tiltB, pivot = Offset.Zero)
            scale(-breathB, breathB + 0.06f, pivot = Offset.Zero)
        }) {
            drawImage(
                image = flameBitmap,
                dstOffset = IntOffset(-halfB, -halfB),
                dstSize = IntSize(sideB, sideB),
                alpha = 0.68f + 0.14f * sin(phase * 4f),
                colorFilter = flameFilter,
                blendMode = BlendMode.Screen
            )
        }

        // Layer 3: Sharp bright golden-white ember sparks ascending around the flames
        for (s in 0 until 18) {
            val prog = ((phase / (2f * PI.toFloat())) + s * 0.055f) % 1f
            val side = if (s % 2 == 0) -1f else 1f
            val sx = cx + side * (r * (0.72f + 0.62f * sin(s * 2.1f + phase * 1.2f)))
            val sy = cy + r * 0.7f - prog * (r * 2.75f)
            val emberColor = when (s % 3) {
                0 -> Color(0xFFFFF8E1)
                1 -> if (isCreator) Color(0xFFFF6CF0) else Color(0xFFFFAB40)
                else -> Color(0xFFFFB300)
            }
            val a = (1f - prog).coerceIn(0f, 1f)
            drawCircle(
                color = emberColor.copy(alpha = a * 0.95f),
                radius = (1.1f + (1f - prog) * 1.9f),
                center = Offset(sx, sy),
                blendMode = BlendMode.Screen
            )
        }

        // Golden royal crown resting on top of the Creator's avatar ring
        if (isCreator) {
            val crownShimmer = 0.5f + 0.5f * sin(phase * 2f)
            drawCreatorCrown(
                cx = cx,
                topY = cy - r - r * 0.68f,
                width = r * 0.96f,
                height = r * 0.48f,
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
    val hasFlames = level >= 50 || isCreator
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (hasFlames) {
                    Brush.horizontalGradient(
                        if (isCreator) listOf(Color(0xEE2B0747), Color(0xEE6A1B9A), Color(0xEEFF6D00))
                        else listOf(Color(0xEE4E0E04), Color(0xEEBF360C), Color(0xEEFF6F00))
                    )
                } else {
                    Brush.horizontalGradient(listOf(Color(0xCC062848), Color(0xCC062848)))
                }
            )
            .border(
                1.6.dp,
                if (hasFlames) SharkGold else SharkCyan.copy(alpha = 0.85f),
                shape
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = (if (hasFlames) "🔥 " else "") + (if (lang == "EN") "Level: $level" else "Nivel: $level"),
            color = if (hasFlames) Color(0xFFFFF59D) else Color.White,
            fontFamily = SharkDisplayFont,
            fontSize = 13.sp
        )
    }
}
