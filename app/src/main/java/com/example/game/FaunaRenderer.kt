package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sleek, anatomically proportioned 2D shaded renderer for ocean wildlife,
 * swimmers, divers, and boats. Local coordinates face RIGHT (+X).
 */
object FaunaRenderer {

    fun DrawScope.drawFauna(
        f: FaunaEntity,
        sx: Float,
        sy: Float,
        worldTime: Float
    ) {
        val dir = if (f.vx >= 0f) 1f else -1f
        val hdScale = when (f.kind) {
            FaunaKind.FISH -> 1.32f
            FaunaKind.TURTLE -> 1.26f
            FaunaKind.CRAB -> 1.22f
            FaunaKind.BIRD -> 1.24f
            FaunaKind.DOLPHIN -> 1.22f
            FaunaKind.HUMAN -> 1.28f
            FaunaKind.DIVER -> 1.24f
            FaunaKind.FISHERMAN_BOAT -> 1.18f
            else -> 1.08f
        }
        withTransform({
            translate(sx, sy)
            scale(scaleX = dir * hdScale, scaleY = hdScale, pivot = Offset.Zero)
        }) {
            // Subtle sunlit soft contrast bloom + trailing micro-bubbles so HD wildlife integrates into photorealistic water
            if (f.kind != FaunaKind.BIRD && f.kind != FaunaKind.FISHERMAN_BOAT && f.kind != FaunaKind.GEM_FISH) {
                val glowRad = (f.size * 1.6f).coerceAtLeast(20f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x309BF6FF), Color.Transparent),
                        center = Offset.Zero,
                        radius = glowRad
                    ),
                    radius = glowRad,
                    center = Offset.Zero
                )
                if (f.kind != FaunaKind.CRAB) {
                    for (b in 0..2) {
                        val drift = ((worldTime * 1.8f + f.phase + b * 0.34f) % 1f)
                        drawCircle(
                            color = Color(0xAAFFFFFF).copy(alpha = (1f - drift) * 0.42f),
                            radius = (1.1f + (1f - drift) * 1.4f),
                            center = Offset(-f.size * (1.25f + drift * 1.05f), (b - 1) * f.size * 0.14f - drift * 8f)
                        )
                    }
                }
            }
            when (f.kind) {
                FaunaKind.FISH -> drawTropicalFish(f)
                FaunaKind.TURTLE -> drawSeaTurtle(f)
                FaunaKind.CRAB -> drawCrab(f)
                FaunaKind.BIRD -> drawSeagull(f)
                FaunaKind.DOLPHIN -> drawDolphin(f)
                FaunaKind.WHALE -> drawWhale(f, worldTime)
                FaunaKind.HUMAN -> drawSwimmer(f)
                FaunaKind.DIVER -> drawDiver(f, worldTime)
                FaunaKind.FISHERMAN_BOAT -> drawFishermanBoat(f, worldTime)
                FaunaKind.GEM_FISH -> drawGemFish(f, worldTime)
            }
        }
    }

    private fun DrawScope.drawGemFish(f: FaunaEntity, worldTime: Float) {
        val s = f.size
        val pulse = 0.85f + 0.25f * sin(worldTime * 5.5f)
        val wag = sin(f.phase * 3.5f) * (s * 0.26f)

        // Radiant golden-cyan aura
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x9980FFFF), Color(0x66FFD740), Color.Transparent),
                center = Offset.Zero,
                radius = s * 2.5f * pulse
            ),
            radius = s * 2.5f * pulse,
            center = Offset.Zero
        )
        // Spinning sparkle rays
        for (i in 0 until 6) {
            val a = worldTime * 2.2f + i * 1.047f
            drawLine(
                color = Color(0xCCFFF59D),
                start = Offset(cos(a) * s * 0.9f, sin(a) * s * 0.9f),
                end = Offset(cos(a) * s * 1.95f * pulse, sin(a) * s * 1.95f * pulse),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
        }
        // Crystalline tail
        val tail = Path().apply {
            moveTo(-s * 0.85f, 0f)
            lineTo(-s * 1.85f, -s * 0.72f + wag)
            lineTo(-s * 1.4f, wag * 0.2f)
            lineTo(-s * 1.85f, s * 0.72f + wag)
            close()
        }
        drawPath(tail, Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFFFFD740))))
        // Diamond fish body
        val body = Path().apply {
            moveTo(s * 1.35f, 0f)
            lineTo(s * 0.1f, -s * 0.78f)
            lineTo(-s * 1.0f, 0f)
            lineTo(s * 0.1f, s * 0.78f)
            close()
        }
        drawPath(
            body,
            Brush.linearGradient(
                listOf(Color(0xFFE0FFFF), Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFFEA00)),
                Offset(-s, -s),
                Offset(s, s)
            )
        )
        drawPath(body, Color.White.copy(alpha = 0.92f), style = Stroke(width = 2.2f))
        // Faceted inner diamond gem shine
        val gem = Path().apply {
            moveTo(s * 0.6f, 0f)
            lineTo(0f, -s * 0.36f)
            lineTo(-s * 0.45f, 0f)
            lineTo(0f, s * 0.36f)
            close()
        }
        drawPath(gem, Color(0xAAFFFFFF))
        // Eye
        drawCircle(Color(0xFF011627), radius = s * 0.13f, center = Offset(s * 0.72f, -s * 0.12f))
        drawCircle(Color.White, radius = s * 0.055f, center = Offset(s * 0.75f, -s * 0.15f))
    }

    private fun DrawScope.drawTropicalFish(f: FaunaEntity) {
        val s = f.size
        val wag = sin(f.phase * 2.5f) * (s * 0.24f)
        val dorsalColor = darkenColor(f.color, 0.56f)
        val midColor = f.color
        val bellyColor = lightenColor(f.color, 0.72f)
        val rimDark = darkenColor(f.color, 0.34f)

        // Subtle underwater ambient shadow below fish
        drawOval(Color(0x28000A14), Offset(-s * 0.9f, s * 0.52f), Size(s * 1.7f, s * 0.22f))

        // Translucent rayed caudal tail fin
        val tail = Path().apply {
            moveTo(-s * 0.82f, 0f)
            cubicTo(-s * 1.18f, -s * 0.16f + wag * 0.5f, -s * 1.48f, -s * 0.56f + wag, -s * 1.72f, -s * 0.48f + wag)
            quadraticTo(-s * 1.32f, wag * 0.25f, -s * 1.70f, s * 0.48f + wag)
            cubicTo(-s * 1.46f, s * 0.56f + wag, -s * 1.18f, s * 0.16f + wag * 0.5f, -s * 0.82f, 0f)
            close()
        }
        drawPath(
            tail,
            brush = Brush.horizontalGradient(
                listOf(midColor.copy(alpha = 0.42f), dorsalColor.copy(alpha = 0.92f)),
                startX = -s * 1.72f, endX = -s * 0.78f
            )
        )
        // Delicate fin rays
        for (ray in -2..2) {
            drawLine(
                color = rimDark.copy(alpha = 0.38f),
                start = Offset(-s * 0.88f, ray * s * 0.04f),
                end = Offset(-s * 1.56f, ray * s * 0.18f + wag * 0.85f),
                strokeWidth = 1f
            )
        }

        // Swept dorsal & pelvic fins
        val dorsal = Path().apply {
            moveTo(s * 0.34f, -s * 0.26f)
            cubicTo(s * 0.12f, -s * 0.74f, -s * 0.38f, -s * 0.68f, -s * 0.70f, -s * 0.20f)
            close()
        }
        drawPath(dorsal, Brush.verticalGradient(listOf(dorsalColor.copy(alpha = 0.55f), midColor.copy(alpha = 0.9f)), -s * 0.74f, -s * 0.2f))

        val anal = Path().apply {
            moveTo(-s * 0.10f, s * 0.28f)
            quadraticTo(-s * 0.36f, s * 0.68f, -s * 0.68f, s * 0.24f)
            close()
        }
        drawPath(anal, dorsalColor.copy(alpha = 0.76f))

        // Sleek fusiform fish body (real taper!)
        val body = Path().apply {
            moveTo(s * 1.16f, s * 0.02f)
            cubicTo(s * 0.86f, -s * 0.52f, -s * 0.28f, -s * 0.50f, -s * 0.92f, 0f)
            cubicTo(-s * 0.28f, s * 0.50f, s * 0.86f, s * 0.52f, s * 1.16f, s * 0.02f)
            close()
        }
        drawPath(
            body,
            brush = Brush.verticalGradient(
                0f to dorsalColor,
                0.48f to midColor,
                1f to bellyColor,
                startY = -s * 0.48f,
                endY = s * 0.48f
            )
        )

        // Subtle curved scale sheen bands
        for (i in 0..2) {
            val sx = s * (0.18f - i * 0.32f)
            val band = Path().apply {
                moveTo(sx, -s * 0.36f)
                quadraticTo(sx - s * 0.16f, 0f, sx + s * 0.04f, s * 0.36f)
            }
            drawPath(band, rimDark.copy(alpha = 0.24f), style = Stroke(width = (s * 0.09f).coerceAtLeast(1.8f), cap = StrokeCap.Round))
        }
        // Specular sunlit wet-skin caustic rim highlight
        drawOval(Color.White.copy(alpha = 0.40f), Offset(-s * 0.34f, -s * 0.36f), Size(s * 0.96f, s * 0.14f))
        val rimHighlight = Path().apply {
            moveTo(s * 0.94f, -s * 0.18f)
            quadraticTo(s * 0.28f, -s * 0.50f, -s * 0.58f, -s * 0.16f)
        }
        drawPath(rimHighlight, Color(0x99E0F7FA), style = Stroke(width = 1.5f, cap = StrokeCap.Round))
        drawPath(body, rimDark.copy(alpha = 0.36f), style = Stroke(width = 1.0f))

        // Realistic operculum gill cover
        val gill = Path().apply {
            moveTo(s * 0.44f, -s * 0.22f)
            cubicTo(s * 0.28f, -s * 0.05f, s * 0.28f, s * 0.12f, s * 0.46f, s * 0.26f)
        }
        drawPath(gill, rimDark.copy(alpha = 0.65f), style = Stroke(width = 1.6f, cap = StrokeCap.Round))

        // Lateral line shimmer
        val latLine = Path().apply {
            moveTo(s * 0.26f, -s * 0.06f)
            quadraticTo(-s * 0.22f, -s * 0.12f, -s * 0.78f, 0f)
        }
        drawPath(latLine, Color.White.copy(alpha = 0.22f), style = Stroke(width = 1.1f))

        // Animated pectoral fin
        val finWag = sin(f.phase * 3.0f) * s * 0.08f
        val pec = Path().apply {
            moveTo(s * 0.28f, s * 0.08f)
            cubicTo(s * 0.02f, s * 0.18f + finWag, -s * 0.22f, s * 0.38f + finWag, -s * 0.16f, s * 0.48f + finWag)
            quadraticTo(s * 0.16f, s * 0.32f, s * 0.28f, s * 0.08f)
            close()
        }
        drawPath(pec, bellyColor.copy(alpha = 0.62f))
        drawPath(pec, rimDark.copy(alpha = 0.35f), style = Stroke(width = 1f))

        // Crisp predatory/realistic iris eye
        val eyeC = Offset(s * 0.72f, -s * 0.09f)
        drawCircle(Color(0xFFCFD8DC), radius = (s * 0.115f).coerceAtLeast(2.6f), center = eyeC)
        drawCircle(Color(0xFF102027), radius = (s * 0.072f).coerceAtLeast(1.6f), center = Offset(eyeC.x + s * 0.02f, eyeC.y))
        drawCircle(Color.White.copy(alpha = 0.9f), radius = (s * 0.032f).coerceAtLeast(0.8f), center = Offset(eyeC.x - s * 0.02f, eyeC.y - s * 0.03f))
    }

    private fun DrawScope.drawSeaTurtle(f: FaunaEntity) {
        val s = f.size
        val flap = sin(f.phase * 1.9f) * (s * 0.26f)
        val oliveDark = Color(0xFF1F3B26)
        val oliveMid = Color(0xFF3F6A42)
        val oliveLight = Color(0xFF8AA87E)
        val shellDark = Color(0xFF263322)
        val shellMid = Color(0xFF4A5D3B)
        val shellGold = Color(0xFFC2B26F)

        // Back steering flipper
        val rear = Path().apply {
            moveTo(-s * 0.65f, s * 0.24f)
            cubicTo(-s * 0.95f, s * 0.52f - flap * 0.3f, -s * 1.32f, s * 0.50f, -s * 1.24f, s * 0.26f)
            quadraticTo(-s * 0.90f, s * 0.08f, -s * 0.58f, s * 0.12f)
            close()
        }
        drawPath(rear, oliveDark)

        // Sculpted reptile head & beak
        val head = Path().apply {
            moveTo(s * 0.72f, -s * 0.16f)
            cubicTo(s * 1.10f, -s * 0.28f, s * 1.48f, -s * 0.12f, s * 1.48f, s * 0.04f)
            cubicTo(s * 1.38f, s * 0.22f, s * 1.02f, s * 0.26f, s * 0.72f, s * 0.18f)
            close()
        }
        drawPath(head, Brush.verticalGradient(listOf(oliveLight, oliveMid, oliveDark), -s * 0.28f, s * 0.26f))
        drawPath(head, oliveDark, style = Stroke(width = 1.3f))
        // Subtle mottled head scales
        drawOval(oliveDark.copy(alpha = 0.45f), Offset(s * 0.92f, -s * 0.14f), Size(s * 0.18f, s * 0.1f))
        drawCircle(Color(0xFF0A140C), radius = (s * 0.075f).coerceAtLeast(2.2f), center = Offset(s * 1.22f, -s * 0.03f))
        drawCircle(Color.White, radius = (s * 0.028f).coerceAtLeast(0.9f), center = Offset(s * 1.20f, -s * 0.055f))

        // Far pectoral wing flipper
        val farFlip = Path().apply {
            moveTo(s * 0.44f, -s * 0.28f)
            cubicTo(s * 0.68f, -s * 0.88f - flap * 0.5f, s * 0.18f, -s * 1.04f - flap * 0.4f, -s * 0.06f, -s * 0.78f - flap * 0.35f)
            quadraticTo(s * 0.08f, -s * 0.44f, s * 0.22f, -s * 0.26f)
            close()
        }
        drawPath(farFlip, oliveDark.copy(alpha = 0.9f))

        // Pale plastron underbelly
        drawOval(shellGold.copy(alpha = 0.88f), Offset(-s * 0.94f, -s * 0.36f), Size(s * 1.88f, s * 0.88f))

        // Hydrodynamic domed sea-turtle carapace
        val shell = Path().apply {
            moveTo(-s * 0.98f, s * 0.08f)
            cubicTo(-s * 0.86f, -s * 0.66f, s * 0.58f, -s * 0.72f, s * 0.92f, -s * 0.02f)
            quadraticTo(s * 0.12f, s * 0.38f, -s * 0.98f, s * 0.08f)
            close()
        }
        drawPath(
            shell,
            Brush.radialGradient(
                listOf(Color(0xFF6B8449), shellMid, shellDark),
                Offset(-s * 0.04f, -s * 0.24f),
                s * 1.18f
            )
        )
        drawPath(shell, shellGold.copy(alpha = 0.65f), style = Stroke(width = 2.2f))

        // Hexagonal scute plates (realistic turtle mosaic!)
        for (i in -1..1) {
            val cx = i * s * 0.38f
            val cy = -s * 0.22f + (if (i == 0) -s * 0.06f else s * 0.03f)
            val hex = Path().apply {
                moveTo(cx - s * 0.14f, cy - s * 0.16f)
                lineTo(cx + s * 0.14f, cy - s * 0.16f)
                lineTo(cx + s * 0.24f, cy)
                lineTo(cx + s * 0.14f, cy + s * 0.16f)
                lineTo(cx - s * 0.14f, cy + s * 0.16f)
                lineTo(cx - s * 0.24f, cy)
                close()
            }
            drawPath(hex, shellDark.copy(alpha = 0.58f), style = Stroke(width = 1.6f, join = StrokeJoin.Round))
            drawPath(hex, shellGold.copy(alpha = 0.16f))
        }
        // Wet glossy dome highlight
        drawOval(Color.White.copy(alpha = 0.18f), Offset(-s * 0.44f, -s * 0.52f), Size(s * 0.88f, s * 0.18f))

        // Front paddle flipper (sleek curved hydrofoil)
        val frontFlip = Path().apply {
            moveTo(s * 0.50f, s * 0.16f)
            cubicTo(s * 0.78f, s * 0.86f + flap, s * 0.16f, s * 1.12f + flap, -s * 0.22f, s * 0.90f + flap)
            cubicTo(-s * 0.08f, s * 0.62f, s * 0.06f, s * 0.38f, s * 0.16f, s * 0.18f)
            close()
        }
        drawPath(frontFlip, Brush.verticalGradient(listOf(oliveLight, oliveMid, oliveDark)))
        drawPath(frontFlip, oliveDark.copy(alpha = 0.72f), style = Stroke(width = 1.4f))
    }

    private fun DrawScope.drawCrab(f: FaunaEntity) {
        val s = f.size
        val step = sin(f.phase * 3.4f) * (s * 0.14f)
        val deepShell = Color(0xFF6B1414)
        val midShell = Color(0xFFC43426)
        val rimLight = Color(0xFFFF8A65)

        // Jointed armored walking legs (4 per side)
        for (side in listOf(-1f, 1f)) {
            for (l in 0..2) {
                val baseX = side * s * (0.42f + l * 0.17f)
                val baseY = s * (0.06f + l * 0.1f)
                val w = if (l % 2 == 0) step else -step
                val leg = Path().apply {
                    moveTo(baseX, baseY)
                    lineTo(side * s * (1.06f + l * 0.11f), baseY - s * 0.24f + w * side)
                    lineTo(side * s * (1.30f + l * 0.08f), s * 0.44f + w * side)
                }
                drawPath(leg, deepShell, style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(leg, midShell, style = Stroke(width = 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        // Sculpted asymmetric crab pincers
        for (side in listOf(-1f, 1f)) {
            val pinch = sin(f.phase * 2.5f + side) * (s * 0.08f)
            val arm = Path().apply {
                moveTo(side * s * 0.56f, -s * 0.12f)
                quadraticTo(side * s * 0.94f, -s * 0.28f, side * s * 0.92f, -s * 0.66f + pinch)
            }
            drawPath(arm, midShell, style = Stroke(width = 6f, cap = StrokeCap.Round))
            // Outer curved claw
            val claw = Path().apply {
                moveTo(side * s * 0.92f, -s * 0.58f + pinch)
                cubicTo(side * s * 1.28f, -s * 0.68f + pinch, side * s * 1.22f, -s * 1.06f + pinch, side * s * 0.90f, -s * 1.04f + pinch)
                lineTo(side * s * 0.96f, -s * 0.80f + pinch)
                lineTo(side * s * 0.72f, -s * 0.96f + pinch)
                cubicTo(side * s * 0.66f, -s * 0.74f + pinch, side * s * 0.74f, -s * 0.58f + pinch, side * s * 0.92f, -s * 0.58f + pinch)
                close()
            }
            drawPath(claw, Brush.radialGradient(listOf(rimLight, midShell, deepShell), Offset(side * s * 0.94f, -s * 0.78f + pinch), s * 0.45f))
            drawPath(claw, deepShell, style = Stroke(width = 1.4f))
        }

        // Armored scalloped carapace
        val body = Path().apply {
            moveTo(-s * 1.02f, -s * 0.06f)
            quadraticTo(-s * 0.72f, -s * 0.56f, 0f, -s * 0.52f)
            quadraticTo(s * 0.72f, -s * 0.56f, s * 1.02f, -s * 0.06f)
            quadraticTo(s * 0.76f, s * 0.42f, 0f, s * 0.40f)
            quadraticTo(-s * 0.76f, s * 0.42f, -s * 1.02f, -s * 0.06f)
            close()
        }
        drawPath(body, Brush.radialGradient(listOf(rimLight, midShell, deepShell), Offset(-s * 0.1f, -s * 0.24f), s * 1.25f))
        drawPath(body, deepShell, style = Stroke(width = 1.8f))
        // Shell ridge highlights
        drawOval(Color.White.copy(alpha = 0.2f), Offset(-s * 0.48f, -s * 0.36f), Size(s * 0.92f, s * 0.16f))

        // Stalked compact eyes
        for (side in listOf(-1f, 1f)) {
            drawLine(deepShell, Offset(side * s * 0.24f, -s * 0.42f), Offset(side * s * 0.30f, -s * 0.66f), strokeWidth = 2.8f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF1A1010), radius = (s * 0.10f).coerceAtLeast(2.2f), center = Offset(side * s * 0.30f, -s * 0.68f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = (s * 0.032f).coerceAtLeast(0.8f), center = Offset(side * s * 0.28f, -s * 0.71f))
        }
    }

    private fun DrawScope.drawSeagull(f: FaunaEntity) {
        val s = f.size
        val flap = sin(f.phase * 2.9f) * (s * 0.66f)
        val wingGrey = Color(0xFF90A4AE)
        val wingTip = Color(0xFF263238)

        // Far swept gull wing
        val backWing = Path().apply {
            moveTo(-s * 0.05f, -s * 0.06f)
            cubicTo(-s * 0.38f, -s * 0.72f - flap * 0.7f, -s * 0.84f, -s * 0.98f - flap, -s * 1.32f, -s * 0.46f - flap)
            quadraticTo(-s * 0.62f, -s * 0.28f - flap * 0.4f, s * 0.18f, -s * 0.08f)
            close()
        }
        drawPath(backWing, Color(0xFFCFD8DC))

        // Tail fan
        val tail = Path().apply {
            moveTo(-s * 0.66f, 0f)
            lineTo(-s * 1.18f, -s * 0.14f)
            lineTo(-s * 1.14f, s * 0.12f)
            close()
        }
        drawPath(tail, Color(0xFFECEFF1))

        // Streamlined avian fuselage
        val body = Path().apply {
            moveTo(s * 0.84f, -s * 0.08f)
            cubicTo(s * 0.56f, -s * 0.36f, -s * 0.34f, -s * 0.28f, -s * 0.82f, -s * 0.02f)
            cubicTo(-s * 0.36f, s * 0.30f, s * 0.52f, s * 0.32f, s * 0.84f, -s * 0.02f)
            close()
        }
        drawPath(body, Brush.verticalGradient(listOf(Color.White, Color(0xFFECEFF1), Color(0xFFB0BEC5))))

        // Front gull wing with feathered dark primary tips
        val frontWing = Path().apply {
            moveTo(s * 0.30f, -s * 0.06f)
            cubicTo(-s * 0.04f, -s * 0.64f + flap * 0.5f, -s * 0.52f, -s * 0.98f + flap, -s * 1.16f, -s * 0.36f + flap)
            quadraticTo(-s * 0.46f, -s * 0.04f + flap * 0.3f, -s * 0.22f, s * 0.08f)
            close()
        }
        drawPath(frontWing, Brush.linearGradient(listOf(Color.White, wingGrey)))
        val tip = Path().apply {
            moveTo(-s * 0.80f, -s * 0.66f + flap * 0.85f)
            lineTo(-s * 1.16f, -s * 0.36f + flap)
            lineTo(-s * 0.72f, -s * 0.28f + flap * 0.6f)
            close()
        }
        drawPath(tip, wingTip)

        // Hooked golden gull beak & crisp eye
        val beak = Path().apply {
            moveTo(s * 0.80f, -s * 0.14f)
            lineTo(s * 1.24f, -s * 0.05f)
            lineTo(s * 1.20f, s * 0.03f)
            lineTo(s * 0.78f, s * 0.01f)
            close()
        }
        drawPath(beak, Color(0xFFFFA000))
        drawCircle(Color(0xFF102027), radius = (s * 0.05f).coerceAtLeast(1.6f), center = Offset(s * 0.66f, -s * 0.12f))
    }

    private fun DrawScope.drawDolphin(f: FaunaEntity) {
        val s = f.size
        val fluke = sin(f.phase * 2.2f) * (s * 0.16f)
        val topBlue = Color(0xFF28465E)
        val midBlue = Color(0xFF4F7A9A)
        val bellySilver = Color(0xFFE3EFF5)

        // Curved horizontal tail fluke
        val tail = Path().apply {
            moveTo(-s * 0.96f, 0f)
            cubicTo(-s * 1.22f, -s * 0.12f + fluke * 0.5f, -s * 1.48f, -s * 0.44f + fluke, -s * 1.56f, -s * 0.38f + fluke)
            quadraticTo(-s * 1.24f, fluke * 0.4f, -s * 1.56f, s * 0.38f + fluke)
            cubicTo(-s * 1.48f, s * 0.44f + fluke, -s * 1.22f, s * 0.12f + fluke * 0.5f, -s * 0.96f, 0f)
            close()
        }
        drawPath(tail, Brush.verticalGradient(listOf(topBlue, midBlue)))

        // Falcate dorsal fin
        val dorsal = Path().apply {
            moveTo(s * 0.16f, -s * 0.24f)
            cubicTo(-s * 0.02f, -s * 0.68f, -s * 0.28f, -s * 0.80f, -s * 0.46f, -s * 0.66f)
            quadraticTo(-s * 0.26f, -s * 0.38f, -s * 0.38f, -s * 0.18f)
            close()
        }
        drawPath(dorsal, topBlue)

        // Sleek dolphin anatomy with melon forehead & rostrum
        val body = Path().apply {
            moveTo(s * 1.34f, s * 0.08f)
            quadraticTo(s * 1.02f, -s * 0.04f, s * 0.88f, -s * 0.14f)
            cubicTo(s * 0.66f, -s * 0.56f, -s * 0.38f, -s * 0.44f, -s * 1.06f, 0f)
            cubicTo(-s * 0.42f, s * 0.38f, s * 0.58f, s * 0.44f, s * 0.96f, s * 0.16f)
            lineTo(s * 1.34f, s * 0.13f)
            close()
        }
        drawPath(
            body,
            Brush.verticalGradient(
                0f to topBlue,
                0.56f to midBlue,
                1f to bellySilver,
                startY = -s * 0.48f, endY = s * 0.38f
            )
        )
        // Bright sunlit caustic sheen along dorsal curve
        val sheen = Path().apply {
            moveTo(s * 0.80f, -s * 0.16f)
            cubicTo(s * 0.36f, -s * 0.46f, -s * 0.20f, -s * 0.36f, -s * 0.78f, -s * 0.09f)
        }
        drawPath(sheen, Color(0xAAFFFFFF).copy(alpha = 0.36f), style = Stroke(width = 3.8f, cap = StrokeCap.Round))
        drawPath(sheen, Color(0x6680FFFF), style = Stroke(width = 1.6f, cap = StrokeCap.Round))

        // Counter-shaded flank stripe
        val flank = Path().apply {
            moveTo(s * 0.82f, s * 0.04f)
            quadraticTo(s * 0.12f, -s * 0.12f, -s * 0.80f, s * 0.04f)
        }
        drawPath(flank, Color(0x441B3144), style = Stroke(width = 4f, cap = StrokeCap.Round))

        // Pectoral flipper
        val pec = Path().apply {
            moveTo(s * 0.34f, s * 0.16f)
            quadraticTo(s * 0.04f, s * 0.62f, -s * 0.22f, s * 0.50f)
            quadraticTo(s * 0.0f, s * 0.28f, s * 0.08f, s * 0.14f)
            close()
        }
        drawPath(pec, Brush.verticalGradient(listOf(midBlue, topBlue)))

        // Eye & smile contour
        drawCircle(Color(0xFF0A1622), radius = (s * 0.052f).coerceAtLeast(2.2f), center = Offset(s * 0.74f, -s * 0.03f))
        drawCircle(Color.White.copy(alpha = 0.85f), radius = (s * 0.02f).coerceAtLeast(0.8f), center = Offset(s * 0.72f, -s * 0.05f))
    }

    private fun DrawScope.drawWhale(f: FaunaEntity, worldTime: Float) {
        val s = f.size
        val fluke = sin(f.phase * 1.1f) * (s * 0.12f)
        val deepBack = Color(0xFF142436)
        val midBack = Color(0xFF284660)
        val belly = Color(0xFFCBD9E4)

        // Subtle mist spout
        val sprayLift = ((worldTime * 0.85f + f.phase) % 1f)
        val sprayAlpha = (1f - sprayLift) * 0.42f
        if (sprayAlpha > 0.04f) {
            drawCircle(Color.White.copy(alpha = sprayAlpha), radius = s * 0.07f + sprayLift * s * 0.1f, center = Offset(s * 0.56f, -s * 0.48f - sprayLift * s * 0.38f))
            drawCircle(Color.White.copy(alpha = sprayAlpha * 0.75f), radius = s * 0.05f + sprayLift * s * 0.08f, center = Offset(s * 0.46f, -s * 0.52f - sprayLift * s * 0.42f))
        }

        // Broad sculpted fluke
        val tail = Path().apply {
            moveTo(-s * 0.96f, 0f)
            cubicTo(-s * 1.28f, -s * 0.24f + fluke, -s * 1.54f, -s * 0.46f + fluke, -s * 1.62f, -s * 0.24f + fluke)
            quadraticTo(-s * 1.28f, fluke * 0.35f, -s * 1.62f, s * 0.30f + fluke)
            cubicTo(-s * 1.50f, s * 0.44f + fluke, -s * 1.24f, s * 0.20f + fluke, -s * 0.96f, 0f)
            close()
        }
        drawPath(tail, deepBack)

        // Massive humpback/blue whale silhouette
        val body = Path().apply {
            moveTo(s * 1.12f, s * 0.04f)
            cubicTo(s * 0.86f, -s * 0.56f, -s * 0.36f, -s * 0.52f, -s * 1.06f, -s * 0.04f)
            lineTo(-s * 1.06f, s * 0.10f)
            cubicTo(-s * 0.38f, s * 0.44f, s * 0.66f, s * 0.58f, s * 1.12f, s * 0.18f)
            close()
        }
        drawPath(
            body,
            Brush.verticalGradient(
                0f to deepBack,
                0.55f to midBack,
                1f to belly,
                startY = -s * 0.52f, endY = s * 0.50f
            )
        )
        // Pale dorsal ridge highlight
        drawOval(Color.White.copy(alpha = 0.14f), Offset(-s * 0.42f, -s * 0.40f), Size(s * 1.18f, s * 0.14f))

        // Pleated ventral rorqual throat grooves
        for (g in 0..4) {
            val gy = s * (0.20f + g * 0.055f)
            drawLine(Color(0x5518293A), Offset(s * 0.98f, gy - s * 0.06f), Offset(s * 0.06f, gy), strokeWidth = 2f)
        }

        // Long barnacle-edged pectoral fin
        val pec = Path().apply {
            moveTo(s * 0.36f, s * 0.14f)
            cubicTo(s * 0.16f, s * 0.58f, -s * 0.22f, s * 0.78f, -s * 0.42f, s * 0.62f)
            quadraticTo(-s * 0.14f, s * 0.34f, s * 0.06f, s * 0.12f)
            close()
        }
        drawPath(pec, Brush.verticalGradient(listOf(midBack, deepBack)))
        drawPath(pec, Color.White.copy(alpha = 0.22f), style = Stroke(width = 1.6f))

        val mouth = Path().apply {
            moveTo(s * 1.10f, s * 0.14f)
            quadraticTo(s * 0.62f, s * 0.24f, s * 0.32f, s * 0.10f)
        }
        drawPath(mouth, Color(0xFF0B1622), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
        drawCircle(Color(0xFF070F18), radius = (s * 0.045f).coerceAtLeast(3.4f), center = Offset(s * 0.68f, -s * 0.02f))
        drawCircle(Color.White.copy(alpha = 0.85f), radius = (s * 0.016f).coerceAtLeast(1.2f), center = Offset(s * 0.66f, -s * 0.04f))
    }

    private fun DrawScope.drawSwimmer(f: FaunaEntity) {
        val s = f.size
        val kick = sin(f.phase * 4.0f) * 6f
        val arm = cos(f.phase * 3.0f) * 11f
        val skinDark = darkenColor(f.color, 0.76f)

        // Surface wake ring
        drawOval(Color.White.copy(alpha = 0.32f), Offset(-s * 1.18f, -4f), Size(s * 2.36f, 10f), style = Stroke(width = 1.6f))

        // Sculpted kicking legs & feet
        drawLine(skinDark, Offset(-s * 0.36f, 4f), Offset(-s * 1.08f, 9f + kick), strokeWidth = 5.5f, cap = StrokeCap.Round)
        drawLine(f.color, Offset(-s * 0.36f, 0f), Offset(-s * 1.04f, -3f - kick), strokeWidth = 5.5f, cap = StrokeCap.Round)
        // Swim shorts with stripe
        drawRoundRect(Color(0xFF0288D1), Offset(-s * 0.56f, -6f), Size(s * 0.64f, 13f), CornerRadius(5f, 5f))
        drawLine(Color.White.copy(alpha = 0.7f), Offset(-s * 0.44f, -5f), Offset(-s * 0.44f, 6f), strokeWidth = 2f)
        // Contoured shaded torso
        drawRoundRect(Brush.verticalGradient(listOf(lightenColor(f.color, 0.25f), f.color, skinDark)), Offset(-s * 0.08f, -6f), Size(s * 0.72f, 13f), CornerRadius(6f, 6f))
        // Front crawl arm stroke
        drawLine(f.color, Offset(s * 0.44f, -1f), Offset(s * 0.96f, -11f + arm), strokeWidth = 4.6f, cap = StrokeCap.Round)
        // Head, hair & swim goggles
        drawCircle(Brush.radialGradient(listOf(lightenColor(f.color, 0.2f), skinDark), Offset(s * 0.78f, -4f), 10f), radius = 8.2f, center = Offset(s * 0.78f, -3f))
        drawArc(Color(0xFF2E1E16), 185f, 175f, true, Offset(s * 0.78f - 8.2f, -11.2f), Size(16.4f, 11f))
        drawRoundRect(Color(0xFF00E5FF), Offset(s * 0.80f, -6f), Size(7.5f, 4.5f), CornerRadius(2f, 2f))
    }

    private fun DrawScope.drawDiver(f: FaunaEntity, worldTime: Float) {
        val s = f.size
        val kick = sin(f.phase * 3.0f) * 7f

        // Regulator bubble stream
        for (b in 0..3) {
            val lift = ((worldTime * 1.9f + b * 0.25f) % 1f)
            drawCircle(
                color = Color(0xFFB3E5FC).copy(alpha = (1f - lift) * 0.72f),
                radius = 2.2f + b * 0.75f,
                center = Offset(s * 0.72f - lift * 9f, -10f - lift * 32f)
            )
        }

        // Articulated fins & neoprene legs
        val finDark = Color(0xFF37474F)
        val finAccent = Color(0xFFFFB300)
        drawLine(Color(0xFF151E28), Offset(-s * 0.42f, 3f), Offset(-s * 0.98f, 7f + kick), strokeWidth = 6f, cap = StrokeCap.Round)
        val finBottom = Path().apply {
            moveTo(-s * 0.98f, 6f + kick); lineTo(-s * 1.48f, 1f + kick); lineTo(-s * 1.46f, 12f + kick); close()
        }
        drawPath(finBottom, Brush.horizontalGradient(listOf(finAccent, finDark)))

        drawLine(Color(0xFF151E28), Offset(-s * 0.42f, -2f), Offset(-s * 0.96f, -6f - kick), strokeWidth = 6f, cap = StrokeCap.Round)
        val finTop = Path().apply {
            moveTo(-s * 0.96f, -6f - kick); lineTo(-s * 1.44f, -12f - kick); lineTo(-s * 1.44f, -1f - kick); close()
        }
        drawPath(finTop, Brush.horizontalGradient(listOf(finAccent, finDark)))

        // Brushed metallic scuba cylinder & valve
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFF57F17)), -16f, -4f), Offset(-s * 0.30f, -16f), Size(s * 0.78f, 10f), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFF455A64), Offset(-s * 0.14f, -17f), Size(5f, 12f), CornerRadius(2f, 2f))

        // Armored neoprene wetsuit body with glowing chest stripe
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF2B3A4A), Color(0xFF0E1620))), Offset(-s * 0.50f, -7f), Size(s * 1.18f, 15f), CornerRadius(7f, 7f))
        drawLine(Color(0xFF00E5FF), Offset(-s * 0.32f, 0f), Offset(s * 0.52f, 0f), strokeWidth = 2.4f)

        // Hooded head & reflective cyan glass mask
        drawCircle(Brush.radialGradient(listOf(Color(0xFF37474F), Color(0xFF101920)), Offset(s * 0.72f, -3f), 11f), radius = 10f, center = Offset(s * 0.72f, -2f))
        drawRoundRect(Brush.linearGradient(listOf(Color(0xFF80FFFF), Color(0xFF00838F))), Offset(s * 0.74f, -7f), Size(9.5f, 8f), CornerRadius(3f, 3f))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = 1.9f, center = Offset(s * 0.80f, -4.5f))

        // Detailed speargun / harpoon
        drawLine(Color(0xFFB0BEC5), Offset(s * 0.18f, 7f), Offset(s * 1.62f, 4f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFF263238), Offset(s * 0.18f, 7f), Offset(s * 0.68f, 5.8f), strokeWidth = 5.6f, cap = StrokeCap.Round)
        val tip = Path().apply {
            moveTo(s * 1.80f, 3.6f); lineTo(s * 1.48f, -1f); lineTo(s * 1.48f, 8.2f); close()
        }
        drawPath(tip, Color(0xFFECEFF1))
    }

    private fun DrawScope.drawFishermanBoat(f: FaunaEntity, worldTime: Float) {
        val bob = sin(worldTime * 2.1f + f.phase) * 3f
        val flagWave = sin(worldTime * 5.2f + f.phase) * 4f

        withTransform({ translate(0f, bob) }) {
            // Rigging mast & pennant
            drawLine(Color(0xFF4E342E), Offset(-14f, -24f), Offset(-14f, -82f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(Color(0x66CFD8DC), Offset(-14f, -76f), Offset(56f, -16f), strokeWidth = 1.2f)
            val flag = Path().apply {
                moveTo(-14f, -81f)
                quadraticTo(4f, -80f + flagWave, 20f, -71f + flagWave)
                lineTo(-14f, -63f)
                close()
            }
            drawPath(flag, Color(0xFFFF3B47))

            // Wheelhouse cabin with shaded roof & warm interior window glow
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFECEFF1), Color(0xFFB0BEC5))), Offset(-28f, -46f), Size(42f, 32f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFF0D47A1), Offset(-31f, -50f), Size(48f, 7f), CornerRadius(3f, 3f))
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF80E5FF), Color(0xFF0288D1))), Offset(-12f, -40f), Size(20f, 13f), CornerRadius(3f, 3f))

            // Fisherman silhouette in yellow oilskin jacket + bent rod
            drawRoundRect(Color(0xFFFFD600), Offset(22f, -30f), Size(14f, 18f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFFFFCC80), radius = 6.2f, center = Offset(29f, -35f))
            drawRoundRect(Color(0xFFFFA000), Offset(20f, -41f), Size(18f, 5f), CornerRadius(2f, 2f))
            val rod = Path().apply {
                moveTo(32f, -22f); quadraticTo(60f, -48f, 80f, -34f)
            }
            drawPath(rod, Color(0xFF6D4C41), style = Stroke(width = 2.8f, cap = StrokeCap.Round))
            drawLine(Color(0xCCFFFFFF), Offset(80f, -34f), Offset(84f, 24f), strokeWidth = 1.4f)
            drawCircle(Color(0xFFFF1744), radius = 3.6f, center = Offset(84f, 24f))

            // Curved fiberglass/timber trawler hull with wood plank seams, radar, buoy & churning wake
            val hull = Path().apply {
                moveTo(-68f, -16f)
                lineTo(72f, -19f)
                quadraticTo(64f, 16f, 40f, 18f)
                lineTo(-50f, 18f)
                quadraticTo(-68f, 12f, -68f, -16f)
                close()
            }
            drawPath(
                hull,
                Brush.verticalGradient(
                    0f to Color(0xFFB57C5A),
                    0.30f to Color(0xFF7D4B33),
                    0.74f to Color(0xFF422419),
                    1f to Color(0xFF1A0D09),
                    startY = -19f,
                    endY = 18f
                )
            )
            // Subtle hull plank seams
            for (py in listOf(-9f, -1f, 6f)) {
                drawLine(Color(0x331B0E09), Offset(-62f, py), Offset(62f, py - 1f), strokeWidth = 1.1f)
            }
            // Radar dome on roof & masthead beacon glow
            drawRoundRect(Color(0xFFECEFF1), Offset(-22f, -56f), Size(14f, 6f), CornerRadius(3f, 3f))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xAAFFF59D), Color.Transparent), Offset(-14f, -83f), 14f),
                radius = 14f, center = Offset(-14f, -83f)
            )
            drawCircle(Color(0xFFFFF59D), radius = 2.6f, center = Offset(-14f, -83f))
            // Life preserver buoy mounted on side
            drawCircle(Color(0xFFE53935), radius = 6.2f, center = Offset(-36f, -3f))
            drawCircle(Color.White, radius = 6.2f, center = Offset(-36f, -3f), style = Stroke(width = 2f))
            drawCircle(Color(0xFF5D3322), radius = 2.4f, center = Offset(-36f, -3f))
            // Soft sunlit gunwale highlight & gold/crimson waterline trim
            drawLine(Color(0x88FFE8C4), Offset(-66f, -16f), Offset(68f, -18f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFFD54F), Offset(-64f, -5f), Offset(64f, -7f), strokeWidth = 2.6f)
            drawLine(Color(0xFFB71C1C), Offset(-60f, 10f), Offset(56f, 10f), strokeWidth = 3.5f)
            // Foaming bow spray & hull wake reflection
            drawOval(Color(0x40000B14), Offset(-58f, 17f), Size(118f, 12f))
            drawLine(Color(0xDDFFFFFF), Offset(-66f, 16f), Offset(62f, 16f), strokeWidth = 3.6f, cap = StrokeCap.Round)
            for (w in 0..3) {
                val wx = -64f - ((worldTime * 32f + w * 14f) % 44f)
                drawCircle(Color.White.copy(alpha = (0.48f - w * 0.1f).coerceAtLeast(0.1f)), radius = 3.2f + w * 1.1f, center = Offset(wx, 15f + sin(worldTime * 6f + w) * 2f))
            }
        }
    }

    private fun darkenColor(c: Color, factor: Float): Color = Color(
        red = (c.red * factor).coerceIn(0f, 1f),
        green = (c.green * factor).coerceIn(0f, 1f),
        blue = (c.blue * factor).coerceIn(0f, 1f),
        alpha = c.alpha
    )

    private fun lightenColor(c: Color, mixWhite: Float): Color = Color(
        red = (c.red + (1f - c.red) * mixWhite).coerceIn(0f, 1f),
        green = (c.green + (1f - c.green) * mixWhite).coerceIn(0f, 1f),
        blue = (c.blue + (1f - c.blue) * mixWhite).coerceIn(0f, 1f),
        alpha = c.alpha
    )
}
