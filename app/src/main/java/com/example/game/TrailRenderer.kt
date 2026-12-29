package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class TrailStyleSpec(
    val id: String,
    val rarity: String,
    val rarityColor: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val kind: String, // BUBBLE, FIRE, ICE, TOXIC, ELECTRIC, GOLD, SAKURA, CYBER, VOID, GALAXY, INFERNO_OP, OMEGA_OP, EMOJI
    val emojis: List<String> = emptyList(),
    val intensity: Float = 1f
)

object TrailRenderer {
    private val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT
    }

    private val styles: Map<String, TrailStyleSpec> = mapOf(
        "bubbles" to TrailStyleSpec(
            id = "bubbles", rarity = "COMÚN", rarityColor = Color(0xFF90CAF9),
            primary = Color(0xFFB3E5FC), secondary = Color(0xFFFFFFFF), tertiary = Color(0xFF4FC3F7),
            kind = "BUBBLE", intensity = 0.9f
        ),
        "coral_foam" to TrailStyleSpec(
            id = "coral_foam", rarity = "COMÚN", rarityColor = Color(0xFF90CAF9),
            primary = Color(0xFF69F0AE), secondary = Color(0xFFFF8A80), tertiary = Color(0xFFE0F7FA),
            kind = "BUBBLE", intensity = 1.0f
        ),
        "fire_trail" to TrailStyleSpec(
            id = "fire_trail", rarity = "RARA", rarityColor = Color(0xFF40C4FF),
            primary = Color(0xFFFF5722), secondary = Color(0xFFFFD600), tertiary = Color(0xFFFF1744),
            kind = "FIRE", intensity = 1.15f
        ),
        "ice_trail" to TrailStyleSpec(
            id = "ice_trail", rarity = "RARA", rarityColor = Color(0xFF40C4FF),
            primary = Color(0xFF00E5FF), secondary = Color(0xFFE0F7FA), tertiary = Color(0xFF448AFF),
            kind = "ICE", intensity = 1.15f
        ),
        "toxic_trail" to TrailStyleSpec(
            id = "toxic_trail", rarity = "RARA", rarityColor = Color(0xFF40C4FF),
            primary = Color(0xFF76FF03), secondary = Color(0xFFD500F9), tertiary = Color(0xFFCCFF90),
            kind = "TOXIC", intensity = 1.2f
        ),
        "gold_trail" to TrailStyleSpec(
            id = "gold_trail", rarity = "LEGENDARIA", rarityColor = Color(0xFFFFD54F),
            primary = Color(0xFFFFD600), secondary = Color(0xFFFFF8E1), tertiary = Color(0xFFFF8F00),
            kind = "GOLD", intensity = 1.35f
        ),
        "electric_trail" to TrailStyleSpec(
            id = "electric_trail", rarity = "LEGENDARIA", rarityColor = Color(0xFFFFD54F),
            primary = Color(0xFF00E5FF), secondary = Color(0xFFFFFF00), tertiary = Color(0xFFFFFFFF),
            kind = "ELECTRIC", intensity = 1.4f
        ),
        "sakura_trail" to TrailStyleSpec(
            id = "sakura_trail", rarity = "LEGENDARIA", rarityColor = Color(0xFFFFD54F),
            primary = Color(0xFFFF80AB), secondary = Color(0xFFFCE4EC), tertiary = Color(0xFFFF4081),
            kind = "SAKURA", intensity = 1.3f
        ),
        "cyber_trail" to TrailStyleSpec(
            id = "cyber_trail", rarity = "MÍTICA", rarityColor = Color(0xFFE040FB),
            primary = Color(0xFFFF2BD6), secondary = Color(0xFF00E5FF), tertiary = Color(0xFFEA80FC),
            kind = "CYBER", intensity = 1.55f
        ),
        "void_trail" to TrailStyleSpec(
            id = "void_trail", rarity = "MÍTICA", rarityColor = Color(0xFFE040FB),
            primary = Color(0xFF6200EA), secondary = Color(0xFFD500F9), tertiary = Color(0xFF000000),
            kind = "VOID", intensity = 1.6f
        ),
        "galaxy_trail" to TrailStyleSpec(
            id = "galaxy_trail", rarity = "MÍTICA", rarityColor = Color(0xFFE040FB),
            primary = Color(0xFF7C4DFF), secondary = Color(0xFF00E5FF), tertiary = Color(0xFFFF4081),
            kind = "GALAXY", intensity = 1.65f
        ),
        "inferno_op_trail" to TrailStyleSpec(
            id = "inferno_op_trail", rarity = "OP", rarityColor = Color(0xFFFF1744),
            primary = Color(0xFFFF1744), secondary = Color(0xFFFFEA00), tertiary = Color(0xFFFFFFFF),
            kind = "INFERNO_OP", intensity = 2.0f
        ),
        "god_omega_op_trail" to TrailStyleSpec(
            id = "god_omega_op_trail", rarity = "OP", rarityColor = Color(0xFFFF1744),
            primary = Color(0xFFFFEA00), secondary = Color(0xFF00E5FF), tertiary = Color(0xFFFF2BD6),
            kind = "OMEGA_OP", intensity = 2.15f
        ),
        "emoji_party_trail" to TrailStyleSpec(
            id = "emoji_party_trail", rarity = "EMOJIS", rarityColor = Color(0xFFFFAB40),
            primary = Color(0xFFFFD600), secondary = Color(0xFFFF4081), tertiary = Color(0xFF00E5FF),
            kind = "EMOJI",
            emojis = listOf("🔥", "💎", "👑", "⚡", "🦈", "✨", "🌟"),
            intensity = 1.65f
        ),
        "emoji_chaos_trail" to TrailStyleSpec(
            id = "emoji_chaos_trail", rarity = "EMOJIS", rarityColor = Color(0xFFFFAB40),
            primary = Color(0xFFFF2BD6), secondary = Color(0xFFFFEA00), tertiary = Color(0xFF76FF03),
            kind = "EMOJI",
            emojis = listOf("😂", "💀", "🚀", "💥", "❤️", "👑", "🦈", "🌈"),
            intensity = 1.75f
        )
    )

    fun styleFor(trailId: String): TrailStyleSpec = styles[trailId] ?: styles.getValue("bubbles")

    fun rarityColor(rarity: String): Color = when (rarity.uppercase()) {
        "COMÚN" -> Color(0xFF90CAF9)
        "RARA" -> Color(0xFF40C4FF)
        "LEGENDARIA" -> Color(0xFFFFD54F)
        "MÍTICA" -> Color(0xFFE040FB)
        "OP" -> Color(0xFFFF1744)
        "EMOJIS" -> Color(0xFFFFAB40)
        else -> Color(0xFF90CAF9)
    }

    /**
     * Draws a continuous, silky animated wake behind a shark's tail.
     * Used in BOTH the Lobby hero preview and live in-match behind the player shark!
     */
    fun DrawScope.drawTrailWake(
        trailId: String,
        tailPos: Offset,
        swimAngleRad: Float,
        timeSec: Float,
        scale: Float = 1f,
        isLobby: Boolean = false
    ) {
        val spec = styleFor(trailId)
        val dirX = -cos(swimAngleRad)
        val dirY = -sin(swimAngleRad)
        val perpX = -dirY
        val perpY = dirX
        val baseLen = (if (isLobby) 165f else 145f) * scale * (0.85f + spec.intensity * 0.22f)
        val segments = 16

        // 1) Flowing ribbon glow streams (double sinusoidal strands)
        if (spec.kind != "BUBBLE" || isLobby) {
            val ribbons = when {
                spec.kind == "OMEGA_OP" || spec.kind == "INFERNO_OP" -> 3
                spec.kind == "GALAXY" || spec.kind == "CYBER" || spec.kind == "VOID" -> 2
                else -> 2
            }
            for (rIdx in 0 until ribbons) {
                val path = Path()
                val phaseOffset = rIdx * 2.15f
                val spreadAmp = (if (spec.kind == "OMEGA_OP" || spec.kind == "INFERNO_OP") 22f else 14f) * scale
                val ribbonColor = when (rIdx % 3) {
                    0 -> spec.primary
                    1 -> spec.secondary
                    else -> spec.tertiary
                }
                for (i in 0..segments) {
                    val t = i.toFloat() / segments
                    val dist = t * baseLen
                    val wave = if (spec.kind == "ELECTRIC") {
                        (((sin(t * 26f - timeSec * 18f + phaseOffset) * 1.4f).toInt()) * 0.55f) * spreadAmp * (1f - t * 0.25f)
                    } else {
                        sin(t * 7.5f - timeSec * 6.5f + phaseOffset) * spreadAmp * (0.25f + t * 0.85f)
                    }
                    val px = tailPos.x + dirX * dist + perpX * wave
                    val py = tailPos.y + dirY * dist + perpY * wave
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                val baseStroke = (if (spec.kind == "OMEGA_OP" || spec.kind == "INFERNO_OP") 11f else 7.5f) * scale
                val alphaBase = if (spec.kind == "BUBBLE") 0.28f else if (spec.intensity >= 1.5f) 0.52f else 0.4f
                // Soft outer aura stroke
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colors = listOf(ribbonColor.copy(alpha = alphaBase * 0.5f), Color.Transparent),
                        start = tailPos,
                        end = Offset(tailPos.x + dirX * baseLen, tailPos.y + dirY * baseLen)
                    ),
                    style = Stroke(width = baseStroke * 2.2f, cap = StrokeCap.Round)
                )
                // Bright inner energy core stroke
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colors = listOf(ribbonColor.copy(alpha = alphaBase * 1.25f), Color.Transparent),
                        start = tailPos,
                        end = Offset(tailPos.x + dirX * baseLen, tailPos.y + dirY * baseLen)
                    ),
                    style = Stroke(width = baseStroke * 0.65f, cap = StrokeCap.Round)
                )
            }
        }

        // 2) Animated trailing ornaments (bubbles, flames, crystals, stars, emojis!)
        val count = when {
            spec.kind == "EMOJI" -> if (isLobby) 7 else 5
            spec.intensity >= 1.8f -> if (isLobby) 12 else 7
            spec.intensity >= 1.3f -> if (isLobby) 10 else 5
            else -> if (isLobby) 8 else 4
        }

        for (i in 0 until count) {
            val cycle = ((timeSec * (0.72f + (i % 3) * 0.14f) + i.toFloat() / count) % 1f)
            val fade = (1f - cycle).coerceIn(0f, 1f)
            val popIn = (cycle * 5f).coerceIn(0f, 1f)
            val alpha = fade * popIn
            val dist = cycle * baseLen * (0.95f + (i % 2) * 0.15f)
            val sway = sin(cycle * 9f + timeSec * 4f + i * 1.7f) * (18f + (i % 3) * 10f) * scale * (0.35f + cycle * 0.85f)
            val px = tailPos.x + dirX * dist + perpX * sway
            val py = tailPos.y + dirY * dist + perpY * sway
            val col = when (i % 3) {
                0 -> spec.primary
                1 -> spec.secondary
                else -> spec.tertiary
            }
            val r = (7f + (i % 3) * 3f) * scale * (0.55f + fade * 0.6f)

            when (spec.kind) {
                "BUBBLE" -> {
                    drawCircle(col.copy(alpha = alpha * 0.35f), r * 1.05f, Offset(px, py))
                    drawCircle(Color.White.copy(alpha = alpha * 0.85f), r * 1.05f, Offset(px, py), style = Stroke(width = 1.6f * scale))
                    drawCircle(Color.White.copy(alpha = alpha * 0.9f), r * 0.28f, Offset(px - r * 0.32f, py - r * 0.32f))
                }
                "FIRE", "INFERNO_OP" -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(col.copy(alpha = alpha * 0.85f), Color.Transparent),
                            center = Offset(px, py),
                            radius = r * 2.2f
                        ),
                        radius = r * 2.2f,
                        center = Offset(px, py)
                    )
                    drawCircle(Color(0xFFFFF59D).copy(alpha = alpha * 0.9f), r * 0.55f, Offset(px, py))
                }
                "ICE" -> {
                    drawDiamond(Offset(px, py), r * 1.45f, col.copy(alpha = alpha * 0.9f), timeSec * 90f + i * 35f)
                    drawCircle(Color.White.copy(alpha = alpha * 0.85f), r * 0.32f, Offset(px, py))
                }
                "TOXIC" -> {
                    drawCircle(col.copy(alpha = alpha * 0.72f), r * 1.15f, Offset(px, py))
                    drawCircle(spec.tertiary.copy(alpha = alpha * 0.85f), r * 0.5f, Offset(px - r * 0.2f, py - r * 0.2f))
                }
                "GOLD", "GALAXY", "OMEGA_OP" -> {
                    val rot = timeSec * (if (spec.kind == "OMEGA_OP") 150f else 85f) + i * 42f
                    drawStar4(Offset(px, py), r * 1.65f, col.copy(alpha = alpha * 0.95f), rot)
                    drawCircle(Color.White.copy(alpha = alpha * 0.85f), r * 0.32f, Offset(px, py))
                    if (spec.kind == "OMEGA_OP" && i % 3 == 0) {
                        drawCircle(
                            col.copy(alpha = alpha * 0.55f),
                            r * 2.3f,
                            Offset(px, py),
                            style = Stroke(width = 2f * scale)
                        )
                    }
                }
                "ELECTRIC" -> {
                    val jag = r * 1.7f
                    val p = Path().apply {
                        moveTo(px - jag, py - jag * 0.4f)
                        lineTo(px, py + jag * 0.35f)
                        lineTo(px + jag * 0.25f, py - jag * 0.25f)
                        lineTo(px + jag, py + jag * 0.55f)
                    }
                    drawPath(p, col.copy(alpha = alpha * 0.95f), style = Stroke(width = 2.6f * scale, cap = StrokeCap.Round))
                    drawCircle(Color.White.copy(alpha = alpha * 0.85f), r * 0.3f, Offset(px, py))
                }
                "SAKURA" -> {
                    rotate(degrees = timeSec * 120f + i * 50f, pivot = Offset(px, py)) {
                        drawOval(
                            color = col.copy(alpha = alpha * 0.9f),
                            topLeft = Offset(px - r * 1.15f, py - r * 0.6f),
                            size = androidx.compose.ui.geometry.Size(r * 2.3f, r * 1.2f)
                        )
                    }
                }
                "CYBER" -> {
                    rotate(degrees = timeSec * 110f + i * 45f, pivot = Offset(px, py)) {
                        drawRect(
                            color = col.copy(alpha = alpha * 0.88f),
                            topLeft = Offset(px - r * 0.7f, py - r * 0.7f),
                            size = androidx.compose.ui.geometry.Size(r * 1.4f, r * 1.4f),
                            style = Stroke(width = 2.2f * scale)
                        )
                    }
                    drawCircle(Color.White.copy(alpha = alpha * 0.9f), r * 0.28f, Offset(px, py))
                }
                "VOID" -> {
                    drawCircle(Color(0xFF1A0033).copy(alpha = alpha * 0.9f), r * 1.25f, Offset(px, py))
                    drawCircle(spec.secondary.copy(alpha = alpha * 0.9f), r * 1.3f, Offset(px, py), style = Stroke(width = 2.2f * scale))
                }
                "EMOJI" -> {
                    if (spec.emojis.isNotEmpty()) {
                        val em = spec.emojis[i % spec.emojis.size]
                        val emSize = (18f + (i % 3) * 5f) * scale * (0.72f + fade * 0.45f)
                        val tilt = sin(timeSec * 5f + i) * 18f
                        rotate(degrees = tilt, pivot = Offset(px, py)) {
                            emojiPaint.textSize = emSize.coerceAtLeast(10f)
                            emojiPaint.alpha = (alpha * 255f).toInt().coerceIn(0, 255)
                            drawContext.canvas.nativeCanvas.drawText(
                                em, px, py + emSize * 0.34f, emojiPaint
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Draws an individual spawned trail particle inside the live match world.
     */
    fun DrawScope.drawTrailParticle(pt: Particle, sx: Float, sy: Float, alpha: Float) {
        val r = (pt.radius * (0.55f + alpha * 0.65f)).coerceAtLeast(2f)
        when (pt.effectType) {
            "BUBBLE_RING" -> {
                drawCircle(pt.color.copy(alpha = alpha * 0.26f), r, Offset(sx, sy))
                drawCircle(Color.White.copy(alpha = alpha * 0.85f), r, Offset(sx, sy), style = Stroke(width = 1.6f))
                drawCircle(Color.White.copy(alpha = alpha * 0.85f), r * 0.26f, Offset(sx - r * 0.3f, sy - r * 0.3f))
            }
            "FLAME" -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(pt.color.copy(alpha = alpha * 0.9f), Color.Transparent),
                        center = Offset(sx, sy),
                        radius = r * 2.4f
                    ),
                    radius = r * 2.4f,
                    center = Offset(sx, sy)
                )
                drawCircle(Color(0xFFFFF59D).copy(alpha = alpha * 0.9f), r * 0.55f, Offset(sx, sy))
            }
            "CRYSTAL" -> {
                drawDiamond(Offset(sx, sy), r * 1.6f, pt.color.copy(alpha = alpha * 0.92f), pt.angle * 57.3f + (1f - alpha) * 140f)
                drawCircle(Color.White.copy(alpha = alpha * 0.8f), r * 0.3f, Offset(sx, sy))
            }
            "STAR" -> {
                drawStar4(Offset(sx, sy), r * 1.85f, pt.color.copy(alpha = alpha * 0.95f), pt.angle * 57.3f + (1f - alpha) * 180f)
                drawCircle(Color.White.copy(alpha = alpha * 0.9f), r * 0.32f, Offset(sx, sy))
            }
            "PETAL" -> {
                rotate(degrees = pt.angle * 57.3f + (1f - alpha) * 200f, pivot = Offset(sx, sy)) {
                    drawOval(
                        color = pt.color.copy(alpha = alpha * 0.9f),
                        topLeft = Offset(sx - r * 1.25f, sy - r * 0.65f),
                        size = androidx.compose.ui.geometry.Size(r * 2.5f, r * 1.3f)
                    )
                }
            }
            "VOID_ORB" -> {
                drawCircle(Color(0xFF140028).copy(alpha = alpha * 0.92f), r * 1.15f, Offset(sx, sy))
                drawCircle(pt.color.copy(alpha = alpha * 0.95f), r * 1.25f, Offset(sx, sy), style = Stroke(width = 2.4f))
            }
            "EMOJI" -> {
                val emSize = (pt.radius * (0.9f + (1f - alpha) * 0.55f)).coerceAtLeast(12f)
                val wobble = sin((1f - alpha) * PI.toFloat() * 3f) * 18f
                rotate(degrees = wobble, pivot = Offset(sx, sy)) {
                    emojiPaint.textSize = emSize
                    emojiPaint.alpha = (alpha * 255f).toInt().coerceIn(0, 255)
                    drawContext.canvas.nativeCanvas.drawText(
                        pt.emoji, sx, sy + emSize * 0.34f, emojiPaint
                    )
                }
            }
        }
    }

    private fun DrawScope.drawDiamond(center: Offset, r: Float, color: Color, degrees: Float) {
        rotate(degrees = degrees, pivot = center) {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r * 0.62f, center.y)
                lineTo(center.x, center.y + r)
                lineTo(center.x - r * 0.62f, center.y)
                close()
            }
            drawPath(path, color)
        }
    }

    private fun DrawScope.drawStar4(center: Offset, r: Float, color: Color, degrees: Float) {
        rotate(degrees = degrees, pivot = center) {
            val inner = r * 0.28f
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + inner, center.y - inner)
                lineTo(center.x + r, center.y)
                lineTo(center.x + inner, center.y + inner)
                lineTo(center.x, center.y + r)
                lineTo(center.x - inner, center.y + inner)
                lineTo(center.x - r, center.y)
                lineTo(center.x - inner, center.y - inner)
                close()
            }
            drawPath(path, color)
        }
    }
}
