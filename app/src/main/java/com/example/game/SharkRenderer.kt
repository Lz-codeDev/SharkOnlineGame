package com.example.game

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.data.BossSpec
import com.example.data.SharkSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun sharkDrawableRes(sharkId: String): Int = when (sharkId) {
    "normal" -> R.drawable.spr_shark_normal
    "hammerhead", "hammer_storm", "god_zeus" -> R.drawable.spr_shark_hammerhead
    "tiger", "tiger_omega", "god_sobek" -> R.drawable.spr_shark_tiger
    "white", "white_alpha", "god_ares" -> R.drawable.spr_shark_white
    "megalodon", "megalodon_abyss", "god_poseidon", "god_anubis", "megagod_leviathan" -> R.drawable.spr_shark_megalodon
    "ghost", "god_hades", "megagod_void_emperor" -> R.drawable.spr_shark_ghost
    "lava", "lava_emperor", "god_kukulkan", "megagod_apocalypse" -> R.drawable.spr_shark_lava
    "ice", "god_odin" -> R.drawable.spr_shark_ice
    "golden", "god_ra", "megagod_phoenix" -> R.drawable.spr_shark_golden
    "cyber", "cyber_god", "god_cronos", "megagod_galaxy_titan" -> R.drawable.spr_shark_cyber
    "creator_boss_sovereign" -> R.drawable.spr_shark_megalodon
    else -> R.drawable.spr_shark_white
}

object SharkSpriteCache {
    private val cache = mutableMapOf<Int, ImageBitmap>()

    fun get(context: Context, sharkId: String): ImageBitmap? {
        val resId = sharkDrawableRes(sharkId)
        cache[resId]?.let { return it }
        return runCatching {
            BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()?.also {
                cache[resId] = it
            }
        }.getOrNull()
    }

    fun getAll(context: Context): Map<String, ImageBitmap> {
        val ids = listOf(
            "normal", "hammerhead", "tiger", "white", "megalodon",
            "ghost", "lava", "ice", "golden", "cyber",
            "white_alpha", "hammer_storm", "tiger_omega",
            "megalodon_abyss", "lava_emperor", "cyber_god",
            "god_poseidon", "god_zeus", "god_hades", "god_ares", "god_anubis",
            "god_sobek", "god_kukulkan", "god_ra", "god_odin", "god_cronos",
            "megagod_leviathan", "megagod_apocalypse", "megagod_void_emperor",
            "megagod_phoenix", "megagod_galaxy_titan", "creator_boss_sovereign"
        )
        return ids.mapNotNull { id -> get(context, id)?.let { id to it } }.toMap()
    }
}

@Composable
fun rememberSharkSprites(): Map<String, ImageBitmap> {
    val context = LocalContext.current
    return remember { SharkSpriteCache.getAll(context) }
}

object SharkRenderer {

    private fun omegaFilter(stripeStyle: String): ColorFilter? = when (stripeStyle) {
        "omega_crimson" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.55f, 0f, 0f, 0f, 45f,
                    0f, 0.58f, 0f, 0f, 0f,
                    0f, 0f, 0.58f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_storm" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.55f, 0f, 0f, 0f, 0f,
                    0f, 1.25f, 0f, 0f, 25f,
                    0f, 0f, 1.65f, 0f, 55f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_venom" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.62f, 0f, 0f, 0f, 0f,
                    0f, 1.5f, 0f, 0f, 32f,
                    0f, 0f, 0.65f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_abyss" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.18f, 0f, 0f, 0f, 24f,
                    0f, 0.55f, 0f, 0f, 0f,
                    0f, 0f, 1.55f, 0f, 52f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_solar" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.5f, 0.1f, 0f, 0f, 35f,
                    0f, 1.15f, 0f, 0f, 15f,
                    0f, 0f, 0.45f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_god" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.38f, 0f, 0.25f, 0f, 28f,
                    0f, 0.95f, 0.15f, 0f, 14f,
                    0.18f, 0f, 1.58f, 0f, 45f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_poseidon" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.48f, 0f, 0.15f, 0f, 0f,
                    0f, 1.32f, 0.22f, 0f, 34f,
                    0f, 0.18f, 1.72f, 0f, 68f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_zeus" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.28f, 0.22f, 0f, 0f, 42f,
                    0.12f, 1.35f, 0.2f, 0f, 42f,
                    0.2f, 0.1f, 1.65f, 0f, 62f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_hades" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.78f, 0f, 0.25f, 0f, 14f,
                    0f, 1.18f, 0f, 0f, 22f,
                    0.25f, 0f, 1.48f, 0f, 38f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_ares" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.75f, 0.15f, 0f, 0f, 58f,
                    0f, 0.45f, 0f, 0f, 0f,
                    0f, 0f, 0.45f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_anubis" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0.25f, 0f, 0f, 22f,
                    0.1f, 0.92f, 0.18f, 0f, 14f,
                    0f, 0.1f, 0.85f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_sobek" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.52f, 0.1f, 0f, 0f, 0f,
                    0.12f, 1.62f, 0f, 0f, 38f,
                    0f, 0.15f, 0.78f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_kukulkan" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0.35f, 0f, 0f, 24f,
                    0.15f, 1.48f, 0f, 0f, 30f,
                    0f, 0.1f, 0.52f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_ra" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.68f, 0.28f, 0f, 0f, 55f,
                    0.12f, 1.42f, 0f, 0f, 34f,
                    0f, 0f, 0.35f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_odin" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.95f, 0.1f, 0.22f, 0f, 28f,
                    0.08f, 1.38f, 0.28f, 0f, 44f,
                    0.12f, 0.22f, 1.72f, 0f, 66f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_cronos" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.55f, 0f, 0.42f, 0f, 36f,
                    0f, 1.05f, 0.25f, 0f, 18f,
                    0.35f, 0.18f, 1.78f, 0f, 62f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_leviathan" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.55f, 0.08f, 0.35f, 0f, 16f,
                    0.08f, 1.48f, 0.28f, 0f, 38f,
                    0.22f, 0.22f, 1.88f, 0f, 70f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_apocalypse" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.85f, 0.25f, 0f, 0f, 62f,
                    0.12f, 1.08f, 0f, 0f, 22f,
                    0f, 0f, 0.35f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_void" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.42f, 0f, 0.45f, 0f, 38f,
                    0f, 0.48f, 0.28f, 0f, 0f,
                    0.38f, 0f, 1.82f, 0f, 68f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_phoenix" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.28f, 0.32f, 0f, 0f, 32f,
                    0.15f, 1.68f, 0.1f, 0f, 44f,
                    0f, 0.1f, 0.72f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_galaxy" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.65f, 0.08f, 0.55f, 0f, 48f,
                    0.1f, 1.18f, 0.38f, 0f, 28f,
                    0.42f, 0.24f, 1.92f, 0f, 74f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "boss_creator_sovereign" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.92f, 0.2f, 0.1f, 0f, 68f,
                    0.1f, 0.65f, 0f, 0f, 14f,
                    0.15f, 0f, 0.45f, 0f, 6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        else -> null
    }

    private fun skinColorFilter(skinId: String, stripeStyle: String, frozen: Boolean, venomized: Boolean): ColorFilter? {
        return when {
            frozen -> ColorFilter.tint(Color(0x6680E5FF), androidx.compose.ui.graphics.BlendMode.SrcAtop)
            venomized -> ColorFilter.tint(Color(0x5576FF03), androidx.compose.ui.graphics.BlendMode.SrcAtop)
            skinId == "neon_ocean" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.6f, 0f, 0f, 0f, 0f,
                        0f, 1.15f, 0f, 0f, 20f,
                        0f, 0f, 1.45f, 0f, 40f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            skinId == "crimson_war" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.45f, 0f, 0f, 0f, 35f,
                        0f, 0.72f, 0f, 0f, 0f,
                        0f, 0f, 0.72f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            skinId == "obsidian" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.75f, 0f, 0f, 0f, 18f,
                        0f, 0.65f, 0f, 0f, 0f,
                        0f, 0f, 1.25f, 0f, 30f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            skinId == "emerald_reef" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.65f, 0f, 0f, 0f, 0f,
                        0f, 1.32f, 0f, 0f, 20f,
                        0f, 0f, 0.85f, 0f, 10f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            else -> omegaFilter(stripeStyle)
        }
    }

    /**
     * Renders a photorealistic HD shark sprite facing RIGHT at local origin (0,0),
     * sliced into smooth flexing vertical strips for lifelike swimming wave motion!
     */
    fun DrawScope.drawShark(
        spec: SharkSpec,
        sprites: Map<String, ImageBitmap> = emptyMap(),
        skinId: String = "default",
        decorId: String = "none",
        center: Offset,
        angleRad: Float = 0f,
        scale: Float = 1f,
        flipY: Boolean = false,
        swimPhase: Float = 0f,
        biteAmount: Float = 0f,
        shieldActive: Boolean = false,
        frozen: Boolean = false,
        venomized: Boolean = false,
        ghostAlpha: Float = 1f
    ) {
        val bitmap = sprites[spec.id]
        val baseAlpha = (if (spec.stripeStyle == "ghost") 0.88f else 1f) * ghostAlpha
        val filter = skinColorFilter(skinId, spec.stripeStyle, frozen, venomized)
        val effectiveDecor = if (decorId != "none") decorId else when (spec.stripeStyle) {
            "omega_solar" -> "horns"
            "omega_god" -> "halo"
            else -> "none"
        }

        withTransform({
            translate(center.x, center.y)
            rotate(degrees = (angleRad * 180f / PI).toFloat(), pivot = Offset.Zero)
            val biteStretchX = 1f + biteAmount * 0.12f
            val biteSquashY = 1f + biteAmount * 0.06f
            scale(
                scaleX = scale * biteStretchX,
                scaleY = (if (flipY) -scale else scale) * biteSquashY,
                pivot = Offset.Zero
            )
        }) {
            // Celestial God / Mega God / Sovereign Boss Aura + Rotating Rays + Animated Wings!
            if (spec.isGod) {
                val pulse = 0.88f + sin(swimPhase * 1.6f) * 0.14f
                val auraRadius = when {
                    spec.isCreatorBoss -> 196f * pulse
                    spec.isMegaGod -> 178f * pulse
                    else -> 152f * pulse
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            spec.accentColor.copy(alpha = (if (spec.isCreatorBoss) 0.62f else 0.50f) * baseAlpha),
                            spec.finColor.copy(alpha = 0.30f * baseAlpha),
                            Color.Transparent
                        ),
                        center = Offset(0f, 0f),
                        radius = auraRadius
                    ),
                    radius = auraRadius,
                    center = Offset.Zero
                )
                // Counter-rotating divine rings for Mega Dioses and Creator Boss
                if (spec.isMegaGod || spec.isCreatorBoss) {
                    val ringCount = if (spec.isCreatorBoss) 3 else 2
                    for (ri in 0 until ringCount) {
                        val rW = 128f + ri * 28f
                        val rH = 52f + ri * 14f + sin(swimPhase * 2f + ri) * 6f
                        val col = if (ri % 2 == 0) spec.accentColor else spec.finColor
                        drawOval(
                            color = col.copy(alpha = 0.65f * baseAlpha),
                            topLeft = Offset(-rW, -rH),
                            size = Size(rW * 2f, rH * 2f),
                            style = Stroke(width = if (spec.isCreatorBoss) 4.2f else 3f)
                        )
                    }
                }
                // Rotating divine rays behind shark body
                val rayTotal = if (spec.isCreatorBoss) 12 else if (spec.isMegaGod) 10 else 8
                for (r in 0 until rayTotal) {
                    val ang = swimPhase * (if (spec.isCreatorBoss) 0.6f else 0.4f) + r * (2f * PI.toFloat() / rayTotal)
                    val len = if (r % 2 == 0) auraRadius * 0.96f else auraRadius * 0.72f
                    drawLine(
                        color = (if (r % 2 == 0) spec.accentColor else spec.finColor).copy(alpha = 0.48f * baseAlpha),
                        start = Offset(cos(ang) * 26f, sin(ang) * 20f),
                        end = Offset(cos(ang) * len, sin(ang) * (len * 0.68f)),
                        strokeWidth = if (r % 2 == 0) 4.6f else 2.5f,
                        cap = StrokeCap.Round
                    )
                }
                // Stylized animated mythological wings (bigger & dual-tone on Mega Gods / Sovereign Boss!)
                val wingFlap = sin(swimPhase * 2.1f) * (if (spec.isCreatorBoss) 20f else 15f)
                val wingStretch = if (spec.isCreatorBoss) 1.28f else if (spec.isMegaGod) 1.15f else 1f
                val wingPath = Path().apply {
                    moveTo(14f, -16f)
                    lineTo(-56f * wingStretch, (-88f + wingFlap) * wingStretch)
                    lineTo(-28f * wingStretch, (-54f + wingFlap * 0.6f) * wingStretch)
                    lineTo(-76f * wingStretch, (-68f + wingFlap) * wingStretch)
                    lineTo(-24f, -20f)
                    close()
                }
                drawPath(wingPath, color = spec.finColor.copy(alpha = 0.78f * baseAlpha))
                drawPath(wingPath, color = spec.accentColor.copy(alpha = 0.95f * baseAlpha), style = Stroke(width = 2.6f, join = StrokeJoin.Round))
                if (spec.isCreatorBoss || spec.isMegaGod) {
                    val lowWing = Path().apply {
                        moveTo(8f, 16f)
                        lineTo(-52f * wingStretch, (70f - wingFlap * 0.8f) * wingStretch)
                        lineTo(-28f * wingStretch, (42f - wingFlap * 0.5f) * wingStretch)
                        lineTo(-20f, 18f)
                        close()
                    }
                    drawPath(lowWing, color = spec.finColor.copy(alpha = 0.62f * baseAlpha))
                    drawPath(lowWing, color = spec.accentColor.copy(alpha = 0.85f * baseAlpha), style = Stroke(width = 2f, join = StrokeJoin.Round))
                }
            } else if (spec.tier >= 4 || skinId != "default") {
                // Soft pulsing elemental underwater aura behind legendary sharks or skins
                val auraPulse = 0.94f + sin(swimPhase * 1.6f) * 0.08f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(spec.accentColor.copy(alpha = 0.34f * baseAlpha), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = 128f * auraPulse
                    ),
                    topLeft = Offset(-130f * auraPulse, -74f * auraPulse),
                    size = Size(260f * auraPulse, 148f * auraPulse)
                )
            }

            if (bitmap != null) {
                // Draw photorealistic 640x320 PNG sliced into 8 articulated horizontal segments
                // so the tail & rear torso genuinely undulate smoothly as the shark swims!
                val drawW = 248f
                val drawH = 124f
                val halfW = drawW / 2f
                val halfH = drawH / 2f
                val strips = 8
                val srcStripW = bitmap.width / strips
                val dstStripW = drawW / strips
                val waveAmp = if (spec.isCreatorBoss) 14f else if (spec.isMegaGod) 13f else 12.2f

                for (i in 0 until strips) {
                    // i = 0 is tail tip (most flexible), i = 7 is snout (stable)
                    val flex = ((strips - 1 - i).toFloat() / (strips - 1))
                    val waveY = sin(swimPhase - i * 0.68f) * (flex * flex) * waveAmp
                    val srcX = i * srcStripW
                    val actualSrcW = if (i == strips - 1) bitmap.width - srcX else srcStripW
                    // +1.2f overlap eliminates hairline gaps between segments
                    val dstX = -halfW + i * dstStripW
                    val actualDstW = if (i == strips - 1) dstStripW else dstStripW + 1.4f
                    drawImage(
                        image = bitmap,
                        srcOffset = IntOffset(srcX, 0),
                        srcSize = IntSize(actualSrcW, bitmap.height),
                        dstOffset = IntOffset(dstX.toInt(), (-halfH + waveY).toInt()),
                        dstSize = IntSize(actualDstW.toInt() + 1, drawH.toInt()),
                        alpha = baseAlpha,
                        colorFilter = filter
                    )
                }

                // Bite flash snap glow right at the jaws when biting!
                if (biteAmount > 0.25f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xAAFFFFFF), spec.accentColor.copy(alpha = 0.55f), Color.Transparent),
                            center = Offset(86f, 12f),
                            radius = 36f * biteAmount
                        ),
                        radius = 36f * biteAmount,
                        center = Offset(86f, 12f)
                    )
                }
            } else {
                // Fallback clean silhouette if bitmap not yet loaded
                val body = Path().apply {
                    moveTo(96f, 0f)
                    quadraticTo(28f, -34f, -68f, -6f)
                    lineTo(-104f, -34f)
                    lineTo(-86f, 0f)
                    lineTo(-100f, 30f)
                    lineTo(-68f, 8f)
                    quadraticTo(28f, 32f, 96f, 0f)
                    close()
                }
                drawPath(body, brush = Brush.verticalGradient(listOf(spec.bodyTop, spec.bodyBottom)))
            }

            // Decorations (positioned precisely on photorealistic shark head)
            when (effectiveDecor) {
                "crown" -> {
                    val crown = Path().apply {
                        moveTo(28f, -32f)
                        lineTo(24f, -54f)
                        lineTo(37f, -40f)
                        lineTo(46f, -58f)
                        lineTo(54f, -40f)
                        lineTo(65f, -52f)
                        lineTo(59f, -30f)
                        close()
                    }
                    drawPath(crown, color = Color(0xFFFFD700))
                    drawPath(crown, color = Color(0xFFFF8F00), style = Stroke(width = 2f, join = StrokeJoin.Round))
                    drawCircle(Color(0xFFFF1744), radius = 3f, center = Offset(46f, -37f))
                }
                "halo" -> {
                    drawOval(
                        color = Color(0xFF00E5FF),
                        topLeft = Offset(18f, -64f),
                        size = Size(54f, 13f),
                        style = Stroke(width = 4f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = Offset(20f, -62f),
                        size = Size(50f, 9f),
                        style = Stroke(width = 1.6f)
                    )
                }
                "horns" -> {
                    val horn = Path().apply {
                        moveTo(46f, -24f)
                        quadraticTo(38f, -58f, 14f, -64f)
                        quadraticTo(30f, -42f, 34f, -26f)
                        close()
                    }
                    drawPath(horn, color = Color(0xFF3E1810))
                    drawPath(horn, color = Color(0xFFFF5722), style = Stroke(width = 2.2f))
                }
                "visor" -> {
                    drawRoundRect(
                        color = Color(0xDD00E5FF),
                        topLeft = Offset(66f, -18f),
                        size = Size(24f, 12f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawLine(Color(0xFFFF1744), Offset(70f, -12f), Offset(86f, -12f), strokeWidth = 2.6f)
                }
            }

            // Unique Mythological God Modifications (crowns, trident crests, solar disks, runes, lightning & glowing eyes!)
            if (spec.isGod) {
                // Glowing divine eye flare
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White, spec.accentColor, Color.Transparent),
                        center = Offset(74f, -8f),
                        radius = 16f
                    ),
                    radius = 16f,
                    center = Offset(74f, -8f)
                )
                drawCircle(Color.White, radius = 4f, center = Offset(74f, -8f))

                // Orbiting celestial energy orbs/runes
                for (o in 0 until 4) {
                    val ang = swimPhase * 1.1f + o * (PI.toFloat() / 2f)
                    val ox = cos(ang) * 108f
                    val oy = sin(ang) * 52f
                    drawCircle(spec.accentColor.copy(alpha = 0.85f), radius = 6.5f, center = Offset(ox, oy))
                    drawCircle(Color.White, radius = 2.8f, center = Offset(ox, oy))
                }

                // God-specific head regalia
                when (spec.id) {
                    "god_poseidon" -> {
                        // Golden Trident crest
                        drawLine(Color(0xFFFFD700), Offset(42f, -26f), Offset(42f, -72f), strokeWidth = 4f)
                        drawLine(Color(0xFFFFD700), Offset(28f, -54f), Offset(56f, -54f), strokeWidth = 4f)
                        drawLine(Color(0xFF00FFFF), Offset(28f, -54f), Offset(28f, -68f), strokeWidth = 3.5f)
                        drawLine(Color(0xFF00FFFF), Offset(56f, -54f), Offset(56f, -68f), strokeWidth = 3.5f)
                    }
                    "god_ra" -> {
                        // Blazing Solar Disk behind head
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFFFFFF8D), Color(0xFFFF9100), Color.Transparent), Offset(44f, -50f), 34f),
                            radius = 34f,
                            center = Offset(44f, -50f)
                        )
                        drawCircle(Color(0xFFFFD600), radius = 16f, center = Offset(44f, -50f), style = Stroke(width = 3.5f))
                    }
                    "god_zeus", "god_odin" -> {
                        // Crackling lightning bolts
                        val bolt = Path().apply {
                            moveTo(22f, -68f)
                            lineTo(38f, -44f)
                            lineTo(28f, -42f)
                            lineTo(48f, -22f)
                        }
                        drawPath(bolt, color = Color.White, style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawPath(bolt, color = spec.accentColor, style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    "god_cronos" -> {
                        // Rotating Time Rings
                        drawOval(
                            color = Color(0xFFFFEA00).copy(alpha = 0.85f),
                            topLeft = Offset(-72f, -72f),
                            size = Size(144f, 144f),
                            style = Stroke(width = 3.2f)
                        )
                        drawOval(
                            color = Color(0xFF00FFFF).copy(alpha = 0.8f),
                            topLeft = Offset(-102f, -46f),
                            size = Size(204f, 92f),
                            style = Stroke(width = 2.6f)
                        )
                    }
                    else -> {
                        // Ornate Divine Crown + Floating Halo
                        val godCrown = Path().apply {
                            moveTo(22f, -30f)
                            lineTo(14f, -62f)
                            lineTo(34f, -44f)
                            lineTo(46f, -68f)
                            lineTo(58f, -44f)
                            lineTo(76f, -60f)
                            lineTo(66f, -28f)
                            close()
                        }
                        drawPath(godCrown, color = spec.accentColor)
                        drawPath(godCrown, color = spec.finColor, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
                    }
                }
                // Floating Celestial Halo above every God shark
                drawOval(
                    color = spec.accentColor,
                    topLeft = Offset(10f, -78f),
                    size = Size(68f, 15f),
                    style = Stroke(width = 3.5f)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset(14f, -76f),
                    size = Size(60f, 11f),
                    style = Stroke(width = 1.4f)
                )
            }

            // Shield Overlay
            if (shieldActive) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1800E5FF), Color(0x6600E5FF)),
                        center = Offset.Zero,
                        radius = 128f
                    ),
                    radius = 128f,
                    center = Offset.Zero
                )
                drawCircle(
                    color = Color(0xFF80FFFF),
                    radius = 128f,
                    center = Offset.Zero,
                    style = Stroke(width = 4f)
                )
            }
        }
    }

    fun DrawScope.drawBoss(
        spec: BossSpec,
        sprites: Map<String, ImageBitmap> = emptyMap(),
        center: Offset,
        phase: Float,
        scale: Float = 1f,
        hpRatio: Float = 1f
    ) {
        withTransform({
            translate(center.x, center.y)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(spec.secondaryColor.copy(alpha = 0.36f), Color.Transparent),
                    radius = 190f
                ),
                radius = 190f
            )
            when (spec.id) {
                "boss_kraken" -> {
                    for (t in 0..7) {
                        val baseAngle = (t / 8f) * 2f * PI.toFloat() - 0.2f
                        val tent = Path().apply {
                            moveTo(cos(baseAngle) * 32f, sin(baseAngle) * 26f + 30f)
                            val wx = cos(baseAngle) * 140f + sin(phase * 2.2f + t) * 28f
                            val wy = sin(baseAngle) * 105f + 62f + cos(phase * 1.8f + t) * 20f
                            quadraticTo(cos(baseAngle) * 76f, sin(baseAngle) * 60f + 52f, wx, wy)
                        }
                        drawPath(tent, color = spec.primaryColor, style = Stroke(width = 22f, cap = StrokeCap.Round))
                        drawPath(tent, color = spec.secondaryColor.copy(alpha = 0.65f), style = Stroke(width = 7f, cap = StrokeCap.Round))
                    }
                    drawOval(
                        brush = Brush.radialGradient(listOf(spec.secondaryColor, spec.primaryColor, Color(0xFF21052D))),
                        topLeft = Offset(-70f, -92f),
                        size = Size(140f, 138f)
                    )
                    drawCircle(Color(0xFFFFEA00), 12f, Offset(-26f, -12f))
                    drawCircle(Color(0xFFFFEA00), 12f, Offset(26f, -12f))
                    drawCircle(Color(0xFF1A0010), 5.5f, Offset(-26f, -12f))
                    drawCircle(Color(0xFF1A0010), 5.5f, Offset(26f, -12f))
                }
                "boss_lava_leviathan" -> {
                    val lavaSpec = com.example.data.GameCatalog.sharkById("lava")
                    drawShark(
                        spec = lavaSpec,
                        sprites = sprites,
                        decorId = "horns",
                        center = Offset.Zero,
                        scale = 1.65f,
                        swimPhase = phase * 3.8f,
                        biteAmount = 0.45f + sin(phase * 3f) * 0.25f
                    )
                }
                "boss_ice_dragon" -> {
                    val wingY = sin(phase * 3.2f) * 30f
                    val wing = Path().apply {
                        moveTo(-10f, -22f)
                        lineTo(-82f, -135f + wingY)
                        lineTo(44f, -86f + wingY * 0.6f)
                        close()
                    }
                    drawPath(wing, color = Color(0xCC80E5FF))
                    drawPath(wing, color = Color.White, style = Stroke(width = 3f))
                    val iceSpec = com.example.data.GameCatalog.sharkById("ice")
                    drawShark(
                        spec = iceSpec,
                        sprites = sprites,
                        center = Offset.Zero,
                        scale = 1.55f,
                        swimPhase = phase * 3.8f,
                        biteAmount = if (hpRatio < 0.5f) 0.7f else 0.25f
                    )
                }
                "boss_sovereign" -> {
                    val sovSpec = com.example.data.GameCatalog.sharkById("creator_boss_sovereign")
                    drawShark(
                        spec = sovSpec,
                        sprites = sprites,
                        decorId = "crown",
                        center = Offset.Zero,
                        scale = 1.92f,
                        swimPhase = phase * 3.4f,
                        biteAmount = 0.55f + sin(phase * 4.5f) * 0.30f
                    )
                }
                else -> {
                    val megaSpec = com.example.data.GameCatalog.sharkById("megalodon")
                    drawShark(
                        spec = megaSpec,
                        sprites = sprites,
                        skinId = "crimson_war",
                        decorId = "horns",
                        center = Offset.Zero,
                        scale = 1.78f,
                        swimPhase = phase * 3.0f,
                        biteAmount = 0.5f + sin(phase * 4f) * 0.25f
                    )
                }
            }
        }
    }
}
