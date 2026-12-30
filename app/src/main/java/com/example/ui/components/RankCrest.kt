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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.RankTitleSpec
import com.example.data.RankTitleTier
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun colorFilterForRankFire(spec: RankTitleSpec, phase: Float): ColorFilter? {
    return when (spec.id) {
        // Exact iconic purple-magenta-orange-gold plasma fire matching SharkDev reference!
        "leyenda_tiburon" -> null
        "furia_lava", "fenix_mar", "emperador_fuego" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.48f, 0.36f, 0.14f, 0f, 18f,
                    0.24f, 0.80f, 0.05f, 0f, -10f,
                    0.02f, 0.06f, 0.18f, 0f, -24f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "rey_diamante", "senor_tormenta" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.18f, 0.15f, 0.65f, 0f, -10f,
                    0.55f, 1.05f, 0.72f, 0f, 10f,
                    0.95f, 0.65f, 1.38f, 0f, 22f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "dios_abismo" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.92f, 0.12f, 0.45f, 0f, 8f,
                    0.12f, 0.58f, 0.62f, 0f, -4f,
                    0.95f, 0.35f, 1.35f, 0f, 18f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "soberano_supremo" -> {
            val shift = sin(phase * 1.4f) * 0.25f
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.22f + shift, 0.30f, 0.22f, 0f, 12f,
                        0.28f, 1.06f - shift * 0.5f, 0.32f, 0f, 6f,
                        0.32f, 0.25f, 1.24f - shift, 0f, 14f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        else -> null
    }
}

@Composable
fun rememberRankAnimPhase(): Float {
    val infinite = rememberInfiniteTransition(label = "rank_crest_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rank_phase"
    )
    return phase
}

/**
 * Full ornate animated Rank Crest + glowing metallic Plaque ribbon + horizontal plasma flare beam.
 * Replicates the iconic winged golden LEYENDA TIBURÓN crest with real Screen-blended plasma flames,
 * rotating radiant rays, rising embers, crown jewels, and animated neon effects per tier.
 */
@Composable
fun AnimatedRankCrestAndPlaque(
    spec: RankTitleSpec,
    lang: String,
    canChange: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val phase = rememberRankAnimPhase()
    val flameBitmap = if (spec.hasRealFire) ImageBitmap.imageResource(R.drawable.img_flame_aura_creator) else null
    val titleText = (if (lang == "EN") spec.nameEn else spec.nameEs).uppercase()
    val isHighTier = spec.tier == RankTitleTier.FIRE || spec.tier == RankTitleTier.COSMIC || spec.tier == RankTitleTier.NEON
    val fireFilter = remember(spec.id, (phase * 4f).roundToInt() / 4f) {
        if (spec.id == "soberano_supremo") colorFilterForRankFire(spec, phase)
        else colorFilterForRankFire(spec, 0f)
    }

    val clickableMod = if (onClick != null) {
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("profile_rank_crest_btn")
    } else {
        Modifier
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .then(clickableMod)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        // Ornate animated winged crest emblem
        AnimatedRankShieldEmblem(
            spec = spec,
            phase = phase,
            flameBitmap = flameBitmap,
            fireFilter = fireFilter,
            size = if (isHighTier) 84.dp else 64.dp
        )

        // Glowing metallic Rank Title Plaque + optional blazing horizontal flare beam
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.padding(end = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = if (lang == "EN") "RANK" else "RANGO",
                    color = if (isHighTier) Color(0xFFE9F4FF) else Color(0xFFB7D8F2),
                    fontFamily = SharkHeadingFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp
                )
                if (canChange) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xB80E2542))
                            .border(1.dp, spec.primaryColor.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = if (lang == "EN") "Change rank" else "Cambiar rango",
                            tint = spec.accentColor,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (lang == "EN") "CHANGE" else "ELEGIR",
                            color = Color.White,
                            fontFamily = SharkHeadingFont,
                            fontSize = 7.8.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            val sheenPos = ((phase / (2f * PI.toFloat())) * 1.6f) - 0.3f
            val plaqueGlowAlpha = if (isHighTier) 0.72f + 0.28f * sin(phase * 2.5f) else 0.45f

            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.horizontalGradient(
                            when (spec.tier) {
                                RankTitleTier.BASIC -> listOf(Color(0xCC0D2234), Color(0xCC071522))
                                RankTitleTier.RARE -> listOf(Color(0xDD1A1A28), Color(0xDD0B1520))
                                RankTitleTier.NEON -> listOf(Color(0xE8041A2E), Color(0xE8160830))
                                RankTitleTier.FIRE -> listOf(Color(0xF022062B), Color(0xF0380E10), Color(0xE8170422))
                                RankTitleTier.COSMIC -> listOf(Color(0xF01C0638), Color(0xF0081B3E), Color(0xF02E062A))
                            }
                        )
                    )
                    .border(
                        width = if (isHighTier) 1.7.dp else 1.2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                spec.primaryColor.copy(alpha = plaqueGlowAlpha),
                                spec.accentColor.copy(alpha = 0.96f),
                                spec.secondaryColor.copy(alpha = plaqueGlowAlpha)
                            )
                        ),
                        shape = RoundedCornerShape(9.dp)
                    )
            ) {
                // Animated sweeping sheen overlay across the plaque
                if (spec.tier != RankTitleTier.BASIC) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        if (w <= 1f || h <= 1f) return@Canvas
                        val sx = sheenPos * w
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (isHighTier) 0.34f else 0.18f),
                                    spec.accentColor.copy(alpha = if (isHighTier) 0.25f else 0.10f),
                                    Color.Transparent
                                ),
                                start = Offset(sx - w * 0.28f, 0f),
                                end = Offset(sx + w * 0.28f, h)
                            ),
                            blendMode = BlendMode.Screen
                        )
                    }
                }
                Text(
                    text = titleText,
                    color = when (spec.tier) {
                        RankTitleTier.FIRE, RankTitleTier.COSMIC -> Color(0xFFFFF4B8)
                        RankTitleTier.NEON -> Color(0xFFE0FCFF)
                        RankTitleTier.RARE -> spec.accentColor
                        RankTitleTier.BASIC -> Color(0xFFECEFF1)
                    },
                    fontFamily = SharkDisplayFont,
                    fontSize = if (isHighTier) 14.5.sp else 12.5.sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Dramatic horizontal plasma flare beam underneath plaque (matches SharkDev reference!)
            if (spec.hasFlareBeam || spec.tier == RankTitleTier.NEON) {
                Canvas(
                    modifier = Modifier
                        .width(if (isHighTier) 158.dp else 118.dp)
                        .height(10.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val cy = h * 0.45f
                    val pulse = 0.72f + 0.28f * sin(phase * 3.2f)
                    val travelX = (0.5f + 0.36f * sin(phase * 1.9f)) * w

                    drawRect(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0f to Color.Transparent,
                                0.18f to spec.secondaryColor.copy(alpha = 0.55f * pulse),
                                0.5f to spec.primaryColor.copy(alpha = 0.96f * pulse),
                                0.82f to spec.accentColor.copy(alpha = 0.55f * pulse),
                                1f to Color.Transparent
                            )
                        ),
                        topLeft = Offset(0f, cy - h * 0.36f),
                        size = Size(w, h * 0.72f),
                        blendMode = BlendMode.Screen
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White, spec.primaryColor, Color.Transparent)
                        ),
                        start = Offset(w * 0.06f, cy),
                        end = Offset(w * 0.94f, cy),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Screen
                    )
                    val flareRadius = (h * 1.35f).coerceAtLeast(4f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White, spec.primaryColor.copy(alpha = 0.8f), Color.Transparent),
                            center = Offset(travelX, cy),
                            radius = flareRadius
                        ),
                        radius = flareRadius,
                        center = Offset(travelX, cy),
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }
    }
}

/**
 * Standalone animated crest icon used in both the Profile header and the 18-rank Picker Modal.
 */
@Composable
fun AnimatedRankShieldEmblem(
    spec: RankTitleSpec,
    phase: Float,
    flameBitmap: ImageBitmap?,
    fireFilter: ColorFilter? = null,
    size: Dp = 74.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            if (w <= 2f || h <= 2f) return@Canvas
            val cx = w * 0.5f
            val cy = h * 0.52f
            val pulse = 0.5f + 0.5f * sin(phase * 2.4f)

            // 1. Rotating radiant rays behind Fire / Cosmic / Neon crests
            if (spec.tier == RankTitleTier.FIRE || spec.tier == RankTitleTier.COSMIC) {
                val rayCount = 10
                val rotDeg = (phase / (2f * PI.toFloat())) * 360f * 0.5f
                withTransform({ rotate(rotDeg, pivot = Offset(cx, cy)) }) {
                    for (i in 0 until rayCount) {
                        val a = (i.toFloat() / rayCount) * 2f * PI.toFloat()
                        val endX = cx + cos(a) * w * 0.49f
                        val endY = cy + sin(a) * h * 0.49f
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(spec.primaryColor.copy(alpha = 0.42f * (0.6f + 0.4f * pulse)), Color.Transparent),
                                start = Offset(cx, cy),
                                end = Offset(endX, endY)
                            ),
                            start = Offset(cx, cy),
                            end = Offset(endX, endY),
                            strokeWidth = w * 0.06f,
                            cap = StrokeCap.Round,
                            blendMode = BlendMode.Screen
                        )
                    }
                }
            }

            // 2. Real photorealistic Screen-blended plasma fire behind FIRE / COSMIC ranks
            if (spec.hasRealFire && flameBitmap != null) {
                val s1 = 0.96f + 0.07f * sin(phase * 2f)
                val s2 = 0.90f + 0.08f * cos(phase * 3f + 0.8f)
                val drawW1 = (w * s1).roundToInt().coerceAtLeast(1)
                val drawH1 = (h * s1).roundToInt().coerceAtLeast(1)
                withTransform({
                    rotate(sin(phase * 2f) * 7f, pivot = Offset(cx, cy))
                }) {
                    drawImage(
                        image = flameBitmap,
                        dstOffset = IntOffset(((w - drawW1) * 0.5f).roundToInt(), ((h - drawH1) * 0.46f).roundToInt()),
                        dstSize = IntSize(drawW1, drawH1),
                        alpha = 0.92f,
                        colorFilter = fireFilter,
                        blendMode = BlendMode.Screen
                    )
                }
                val drawW2 = (w * s2).roundToInt().coerceAtLeast(1)
                val drawH2 = (h * s2).roundToInt().coerceAtLeast(1)
                withTransform({
                    translate(cx, cy)
                    scale(-1f, 1f, pivot = Offset.Zero)
                    rotate(cos(phase * 2.5f) * 9f, pivot = Offset.Zero)
                    translate(-cx, -cy)
                }) {
                    drawImage(
                        image = flameBitmap,
                        dstOffset = IntOffset(((w - drawW2) * 0.5f).roundToInt(), ((h - drawH2) * 0.44f).roundToInt()),
                        dstSize = IntSize(drawW2, drawH2),
                        alpha = 0.62f,
                        colorFilter = fireFilter,
                        blendMode = BlendMode.Screen
                    )
                }
            }

            // 3. Pulsing Neon Aura Rings + chasing electric arcs for NEON tier
            if (spec.tier == RankTitleTier.NEON || spec.tier == RankTitleTier.COSMIC) {
                val rOuter = (w * (0.37f + 0.04f * pulse)).coerceAtLeast(4f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(spec.primaryColor.copy(alpha = 0.42f), spec.secondaryColor.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = (rOuter * 1.35f).coerceAtLeast(5f)
                    ),
                    radius = rOuter * 1.35f,
                    center = Offset(cx, cy),
                    blendMode = BlendMode.Screen
                )
                val sweepDeg = (phase / (2f * PI.toFloat())) * 360f
                drawArc(
                    color = spec.primaryColor,
                    startAngle = sweepDeg,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(cx - rOuter, cy - rOuter),
                    size = Size(rOuter * 2f, rOuter * 2f),
                    style = Stroke(width = w * 0.036f, cap = StrokeCap.Round),
                    blendMode = BlendMode.Screen
                )
                drawArc(
                    color = spec.secondaryColor,
                    startAngle = sweepDeg + 180f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(cx - rOuter, cy - rOuter),
                    size = Size(rOuter * 2f, rOuter * 2f),
                    style = Stroke(width = w * 0.032f, cap = StrokeCap.Round),
                    blendMode = BlendMode.Screen
                )
            }

            // 4. Ornate golden double wings on both sides (matches LEYENDA TIBURÓN reference!)
            if (spec.hasWings) {
                val wingFlap = sin(phase * 2.2f) * (h * 0.02f)
                drawRankWing(cx, cy + wingFlap, w, h, left = true, primary = spec.primaryColor, accent = spec.accentColor, secondary = spec.secondaryColor)
                drawRankWing(cx, cy + wingFlap, w, h, left = false, primary = spec.primaryColor, accent = spec.accentColor, secondary = spec.secondaryColor)
            }

            // 5. Lower blazing diamond flame spike under the hexagon
            if (spec.hasWings || spec.tier == RankTitleTier.FIRE || spec.tier == RankTitleTier.COSMIC) {
                val spike = Path().apply {
                    moveTo(cx, h * 0.94f)
                    lineTo(cx + w * 0.14f, h * 0.72f)
                    lineTo(cx, h * 0.79f)
                    lineTo(cx - w * 0.14f, h * 0.72f)
                    close()
                }
                drawPath(
                    spike,
                    brush = Brush.verticalGradient(listOf(spec.accentColor, spec.primaryColor, spec.secondaryColor))
                )
                drawPath(spike, color = Color(0xFFFFF8D2), style = Stroke(width = w * 0.018f))
            }

            // 6. Outer ornate faceted hexagonal shield frame
            val shield = Path().apply {
                moveTo(cx, h * 0.21f)
                lineTo(cx + w * 0.25f, h * 0.34f)
                lineTo(cx + w * 0.23f, h * 0.65f)
                lineTo(cx, h * 0.80f)
                lineTo(cx - w * 0.23f, h * 0.65f)
                lineTo(cx - w * 0.25f, h * 0.34f)
                close()
            }
            val frameTop = when (spec.tier) {
                RankTitleTier.FIRE, RankTitleTier.COSMIC -> Color(0xFFFFF6B8)
                else -> spec.accentColor
            }
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(listOf(frameTop, spec.primaryColor, spec.secondaryColor))
            )
            drawPath(
                path = shield,
                color = Color(0xFFFFFDE7).copy(alpha = 0.75f + 0.25f * pulse),
                style = Stroke(width = w * 0.025f, join = StrokeJoin.Round)
            )

            // 7. Inner dark metallic bevel core
            val inner = Path().apply {
                moveTo(cx, h * 0.29f)
                lineTo(cx + w * 0.18f, h * 0.39f)
                lineTo(cx + w * 0.165f, h * 0.61f)
                lineTo(cx, h * 0.72f)
                lineTo(cx - w * 0.165f, h * 0.61f)
                lineTo(cx - w * 0.18f, h * 0.39f)
                close()
            }
            drawPath(
                path = inner,
                brush = Brush.verticalGradient(
                    listOf(
                        spec.secondaryColor.copy(alpha = 0.95f),
                        Color(0xFF1A0E04),
                        Color(0xFF0A0502)
                    )
                )
            )
            drawPath(
                path = inner,
                color = spec.primaryColor.copy(alpha = 0.85f),
                style = Stroke(width = w * 0.016f, join = StrokeJoin.Round)
            )

            // 8. Inner emblem: Glowing royal crown (matches SharkDev reference!) OR sleek shark fin
            if (spec.hasCrown) {
                drawRoyalEmblemCrown(cx, h * 0.41f, w * 0.25f, h * 0.18f, spec.accentColor, pulse)
                // Top mini royal crown resting above the hexagon!
                if (spec.tier == RankTitleTier.FIRE || spec.tier == RankTitleTier.COSMIC || spec.tier == RankTitleTier.NEON) {
                    drawRoyalEmblemCrown(cx, h * 0.10f, w * 0.26f, h * 0.15f, Color(0xFFFFF59D), pulse)
                }
            } else {
                val fin = Path().apply {
                    moveTo(cx - w * 0.10f, h * 0.61f)
                    quadraticTo(cx - w * 0.02f, h * 0.38f, cx + w * 0.10f, h * 0.37f)
                    quadraticTo(cx + w * 0.04f, h * 0.50f, cx + w * 0.11f, h * 0.61f)
                    close()
                }
                drawPath(fin, brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), spec.primaryColor)))
            }

            // 9. Metallic sheen sweep on RARE / NEON / FIRE / COSMIC shields
            if (spec.tier != RankTitleTier.BASIC) {
                val shimmerX = cx + sin(phase * 1.6f) * w * 0.16f
                drawLine(
                    color = Color.White.copy(alpha = 0.28f + 0.22f * pulse),
                    start = Offset(shimmerX - w * 0.05f, h * 0.27f),
                    end = Offset(shimmerX + w * 0.07f, h * 0.72f),
                    strokeWidth = w * 0.035f,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Screen
                )
            }

            // 10. Floating rising embers / electric sparks
            if (spec.hasRealFire || spec.tier == RankTitleTier.NEON) {
                for (i in 0 until 7) {
                    val prog = ((phase / (2f * PI.toFloat())) + i * 0.143f) % 1f
                    val ex = cx + sin(i * 2.1f + phase * 1.7f) * w * (0.28f + (i % 3) * 0.08f)
                    val ey = h * (0.86f - prog * 0.80f)
                    val ea = (1f - prog).coerceIn(0f, 1f)
                    val col = if (i % 2 == 0) spec.accentColor else spec.primaryColor
                    drawCircle(
                        color = col.copy(alpha = ea * 0.9f),
                        radius = w * (0.018f + (i % 2) * 0.01f),
                        center = Offset(ex, ey),
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawRankWing(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    left: Boolean,
    primary: Color,
    accent: Color,
    secondary: Color
) {
    val dir = if (left) -1f else 1f
    val upperWing = Path().apply {
        moveTo(cx + dir * w * 0.20f, cy - h * 0.08f)
        lineTo(cx + dir * w * 0.47f, cy - h * 0.17f)
        lineTo(cx + dir * w * 0.36f, cy - h * 0.01f)
        lineTo(cx + dir * w * 0.45f, cy + h * 0.04f)
        lineTo(cx + dir * w * 0.22f, cy + h * 0.12f)
        close()
    }
    drawPath(
        upperWing,
        brush = Brush.horizontalGradient(
            listOf(secondary, primary, Color(0xFFFFF8C4), accent)
        )
    )
    drawPath(
        upperWing,
        color = Color(0xFFFFFDE7).copy(alpha = 0.88f),
        style = Stroke(width = w * 0.014f, join = StrokeJoin.Round)
    )
    val lowerFeather = Path().apply {
        moveTo(cx + dir * w * 0.20f, cy + h * 0.10f)
        lineTo(cx + dir * w * 0.38f, cy + h * 0.15f)
        lineTo(cx + dir * w * 0.24f, cy + h * 0.22f)
        close()
    }
    drawPath(
        lowerFeather,
        brush = Brush.linearGradient(listOf(primary, accent))
    )
}

private fun DrawScope.drawRoyalEmblemCrown(
    cx: Float,
    topY: Float,
    width: Float,
    height: Float,
    tint: Color,
    pulse: Float
) {
    val half = width * 0.5f
    val crown = Path().apply {
        moveTo(cx - half * 0.82f, topY + height)
        lineTo(cx - half, topY + height * 0.22f)
        lineTo(cx - half * 0.38f, topY + height * 0.56f)
        lineTo(cx, topY)
        lineTo(cx + half * 0.38f, topY + height * 0.56f)
        lineTo(cx + half, topY + height * 0.22f)
        lineTo(cx + half * 0.82f, topY + height)
        close()
    }
    drawPath(
        crown,
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFE68A00)),
            startY = topY,
            endY = topY + height
        )
    )
    drawPath(
        crown,
        color = tint.copy(alpha = 0.72f + 0.28f * pulse),
        style = Stroke(width = width * 0.055f, join = StrokeJoin.Round)
    )
    drawCircle(Color.White, radius = width * 0.06f, center = Offset(cx, topY))
    drawCircle(Color(0xFFFF2BD6), radius = width * 0.065f, center = Offset(cx, topY + height * 0.72f))
}

/**
 * Full-screen landscape picker modal showing all 18 selectable Rank Titles with live animated crests,
 * win progress bars, diamond purchase prices, and instant equip buttons.
 */
@Composable
fun RankTitlePickerModal(
    account: AccountEntity,
    lang: String,
    feedbackMessage: String? = null,
    onSelectOrBuy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var filterTab by remember { mutableStateOf("ALL") } // ALL, WINS, GEMS
    val phase = rememberRankAnimPhase()
    val flameBitmap = ImageBitmap.imageResource(R.drawable.img_flame_aura_creator)
    val equippedSpec = GameCatalog.resolvedRankTitle(account)
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }

    val filtered = remember(filterTab) {
        when (filterTab) {
            "WINS" -> GameCatalog.rankTitles.filter { it.priceGems <= 0 }
            "GEMS" -> GameCatalog.rankTitles.filter { it.priceGems > 0 }
            else -> GameCatalog.rankTitles
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC8000814))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .fillMaxHeight(0.95f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xF60A1930), Color(0xF8061020), Color(0xFA120622))
                        )
                    )
                    .border(
                        2.dp,
                        Brush.horizontalGradient(listOf(SharkCyan, SharkGold, Color(0xFFD500F9))),
                        RoundedCornerShape(22.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (lang == "EN") "RANK TITLES & CRESTS" else "RANGOS Y ESCUDOS ANIMADOS",
                            color = SharkGold,
                            fontFamily = SharkDisplayFont,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (lang == "EN") "Unlock with Wins or Diamonds • Real Neon & Fire!"
                            else "Desbloquea con Victorias o Diamantes • ¡Neón y Fuego Real!",
                            color = TextSecondary,
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.5.sp
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Current Wins chip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xCC2A1E04))
                                .border(1.dp, SharkGold, RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SharkGold, modifier = Modifier.size(15.dp))
                            Text("${account.wins}", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 12.5.sp)
                        }
                        // Current Gems chip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xCC04243A))
                                .border(1.dp, SharkCyan, RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(15.dp))
                            Text(numFmt.format(account.gems), color = Color.White, fontFamily = SharkDisplayFont, fontSize = 12.5.sp)
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("rank_picker_close_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = Color.White)
                        }
                    }
                }

                // Filter tabs + optional status toast
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf(
                            "ALL" to (if (lang == "EN") "ALL (${GameCatalog.rankTitles.size})" else "TODOS (${GameCatalog.rankTitles.size})"),
                            "WINS" to (if (lang == "EN") "BY WINS" else "POR VICTORIAS"),
                            "GEMS" to (if (lang == "EN") "DIAMONDS" else "DIAMANTES")
                        ).forEach { (id, label) ->
                            val active = filterTab == id
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (active) Brush.horizontalGradient(listOf(SharkCyan, Color(0xFF0088CC)))
                                        else Brush.horizontalGradient(listOf(Color(0xAA082038), Color(0xAA051426)))
                                    )
                                    .border(1.2.dp, if (active) Color.White else SharkCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .clickable { filterTab = id }
                                    .padding(horizontal = 14.dp)
                                    .testTag("rank_tab_${id.lowercase()}")
                            ) {
                                Text(
                                    label,
                                    color = if (active) Color(0xFF011627) else Color.White,
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    if (!feedbackMessage.isNullOrBlank()) {
                        Text(
                            text = feedbackMessage,
                            color = SharkEmerald,
                            fontFamily = SharkHeadingFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }

                // Grid of 18 animated rank titles
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 230.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(filtered, key = { it.id }) { spec ->
                        val unlocked = GameCatalog.isRankTitleUnlocked(spec, account)
                        val equipped = equippedSpec.id == spec.id
                        val cardBorder = when {
                            equipped -> SharkEmerald
                            unlocked -> spec.primaryColor.copy(alpha = 0.85f)
                            else -> Color(0x554E6E8A)
                        }
                        val fireFilter = remember(spec.id) { colorFilterForRankFire(spec, 0f) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            spec.secondaryColor.copy(alpha = if (unlocked) 0.34f else 0.16f),
                                            Color(0xEE071322)
                                        )
                                    )
                                )
                                .border(if (equipped) 2.dp else 1.2.dp, cardBorder, RoundedCornerShape(14.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AnimatedRankShieldEmblem(
                                    spec = spec,
                                    phase = phase,
                                    flameBitmap = if (spec.hasRealFire) flameBitmap else null,
                                    fireFilter = if (spec.id == "soberano_supremo") colorFilterForRankFire(spec, phase) else fireFilter,
                                    size = 54.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == "EN") spec.tier.labelEn else spec.tier.labelEs,
                                        color = spec.primaryColor,
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 8.8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.7.sp
                                    )
                                    Text(
                                        text = (if (lang == "EN") spec.nameEn else spec.nameEs).uppercase(),
                                        color = Color.White,
                                        fontFamily = SharkDisplayFont,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (lang == "EN") spec.descEn else spec.descEs,
                                        color = TextSecondary,
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 9.5.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 12.sp
                                    )
                                }
                            }

                            // Wins progress bar for locked victory-based ranks
                            if (!unlocked && spec.priceGems <= 0 && spec.requiredWins > 0) {
                                val pct = (account.wins.toFloat() / spec.requiredWins).coerceIn(0f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            text = if (lang == "EN") "Wins" else "Victorias",
                                            color = TextSecondary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${account.wins} / ${spec.requiredWins}",
                                            color = SharkGold,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF0A1B2C))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(pct)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(Brush.horizontalGradient(listOf(spec.secondaryColor, spec.primaryColor)))
                                        )
                                    }
                                }
                            }

                            // Action button (>= 48dp accessible height!)
                            val btnBg = when {
                                equipped -> Brush.horizontalGradient(listOf(Color(0xFF0E5E36), Color(0xFF093B22)))
                                unlocked -> Brush.horizontalGradient(listOf(spec.primaryColor, spec.secondaryColor))
                                spec.priceGems > 0 -> Brush.horizontalGradient(listOf(Color(0xFF00B8D4), Color(0xFF1A237E)))
                                else -> Brush.horizontalGradient(listOf(Color(0xAA1C2B3A), Color(0xAA101B26)))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(btnBg)
                                    .border(
                                        1.dp,
                                        if (equipped) SharkEmerald else if (unlocked || spec.priceGems > 0) Color.White.copy(alpha = 0.65f) else Color(0x44FFFFFF),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(enabled = !equipped) { onSelectOrBuy(spec.id) }
                                    .testTag("rank_action_${spec.id}")
                            ) {
                                when {
                                    equipped -> {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = SharkEmerald, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            if (lang == "EN") "EQUIPPED" else "EQUIPADO",
                                            color = SharkEmerald,
                                            fontFamily = SharkDisplayFont,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    unlocked -> {
                                        Text(
                                            if (lang == "EN") "EQUIP" else "EQUIPAR",
                                            color = Color.White,
                                            fontFamily = SharkDisplayFont,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    spec.priceGems > 0 -> {
                                        Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF84FFFF), modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            "${numFmt.format(spec.priceGems)} ${if (lang == "EN") "BUY" else "COMPRAR"}",
                                            color = Color.White,
                                            fontFamily = SharkDisplayFont,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    else -> {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF90A4AE), modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            if (lang == "EN") "${spec.requiredWins} WINS" else "${spec.requiredWins} VICTORIAS",
                                            color = Color(0xFFCFD8DC),
                                            fontFamily = SharkHeadingFont,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
