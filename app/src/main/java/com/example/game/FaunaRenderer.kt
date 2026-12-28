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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-detail procedural HD 2D vector renderer for ocean fauna, swimmers, divers, and boats.
 * Drawn in local coordinates facing RIGHT (+X), flipped horizontally when moving left.
 */
object FaunaRenderer {

    fun DrawScope.drawFauna(
        f: FaunaEntity,
        sx: Float,
        sy: Float,
        worldTime: Float
    ) {
        val dir = if (f.vx >= 0f) 1f else -1f
        withTransform({
            translate(sx, sy)
            scale(scaleX = dir, scaleY = 1f, pivot = Offset.Zero)
        }) {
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
            }
        }
    }

    private fun DrawScope.drawTropicalFish(f: FaunaEntity) {
        val s = f.size
        val wag = sin(f.phase * 2.4f) * (s * 0.22f)
        val bodyDark = darkenColor(f.color, 0.72f)
        val bellyLight = lightenColor(f.color, 0.62f)

        // Forked caudal tail fin
        val tail = Path().apply {
            moveTo(-s * 0.78f, 0f)
            lineTo(-s * 1.56f, -s * 0.54f + wag)
            quadraticTo(-s * 1.24f, wag * 0.4f, -s * 1.54f, s * 0.54f + wag)
            close()
        }
        drawPath(
            tail,
            brush = Brush.horizontalGradient(
                colors = listOf(bodyDark.copy(alpha = 0.85f), f.color.copy(alpha = 0.92f)),
                startX = -s * 1.56f,
                endX = -s * 0.72f
            )
        )
        drawPath(tail, color = bodyDark.copy(alpha = 0.6f), style = Stroke(width = 1.2f, join = StrokeJoin.Round))

        // Top dorsal fin
        val dorsal = Path().apply {
            moveTo(s * 0.28f, -s * 0.34f)
            quadraticTo(-s * 0.12f, -s * 0.86f, -s * 0.56f, -s * 0.3f)
            close()
        }
        drawPath(dorsal, color = bodyDark.copy(alpha = 0.85f))

        // Lower anal fin
        val anal = Path().apply {
            moveTo(-s * 0.12f, s * 0.34f)
            lineTo(-s * 0.52f, s * 0.66f)
            lineTo(-s * 0.64f, s * 0.22f)
            close()
        }
        drawPath(anal, color = bodyDark.copy(alpha = 0.8f))

        // Streamlined body silhouette
        val body = Path().apply {
            moveTo(s * 1.05f, 0f)
            cubicTo(s * 0.75f, -s * 0.62f, -s * 0.38f, -s * 0.62f, -s * 0.86f, 0f)
            cubicTo(-s * 0.38f, s * 0.62f, s * 0.75f, s * 0.62f, s * 1.05f, 0f)
            close()
        }
        drawPath(
            body,
            brush = Brush.verticalGradient(
                colors = listOf(bodyDark, f.color, bellyLight),
                startY = -s * 0.58f,
                endY = s * 0.56f
            )
        )

        // Tropical iridescent accent stripes
        val stripeColor = Color.White.copy(alpha = 0.5f)
        for (i in 0..1) {
            val sx = s * (0.14f - i * 0.38f)
            val stripe = Path().apply {
                moveTo(sx, -s * 0.42f)
                quadraticTo(sx - s * 0.14f, 0f, sx + s * 0.04f, s * 0.42f)
            }
            drawPath(stripe, color = stripeColor, style = Stroke(width = (s * 0.12f).coerceAtLeast(2f), cap = StrokeCap.Round))
        }

        // Top glossy sheen highlight
        drawOval(
            color = Color.White.copy(alpha = 0.32f),
            topLeft = Offset(-s * 0.32f, -s * 0.36f),
            size = Size(s * 0.88f, s * 0.18f)
        )

        // Subtle dark outline for HD pop
        drawPath(body, color = Color(0x55001A2C), style = Stroke(width = 1.4f))

        // Curved gill line
        val gill = Path().apply {
            moveTo(s * 0.36f, -s * 0.24f)
            quadraticTo(s * 0.2f, 0f, s * 0.36f, s * 0.24f)
        }
        drawPath(gill, color = bodyDark.copy(alpha = 0.75f), style = Stroke(width = 1.5f, cap = StrokeCap.Round))

        // Pectoral side fin (gentle flutter)
        val finWag = sin(f.phase * 2.8f) * s * 0.08f
        val pec = Path().apply {
            moveTo(s * 0.22f, s * 0.08f)
            quadraticTo(-s * 0.12f, s * 0.22f + finWag, -s * 0.18f, s * 0.44f + finWag)
            quadraticTo(s * 0.14f, s * 0.36f, s * 0.22f, s * 0.08f)
            close()
        }
        drawPath(pec, color = bellyLight.copy(alpha = 0.78f))

        // Glossy eye with white glint
        val eyeC = Offset(s * 0.62f, -s * 0.12f)
        drawCircle(Color(0xFFEFFBFF), radius = (s * 0.16f).coerceAtLeast(3.2f), center = eyeC)
        drawCircle(Color(0xFF0A1420), radius = (s * 0.095f).coerceAtLeast(1.9f), center = Offset(eyeC.x + s * 0.03f, eyeC.y))
        drawCircle(Color.White, radius = (s * 0.045f).coerceAtLeast(0.9f), center = Offset(eyeC.x - s * 0.02f, eyeC.y - s * 0.04f))
    }

    private fun DrawScope.drawSeaTurtle(f: FaunaEntity) {
        val s = f.size
        val flap = sin(f.phase * 1.9f) * (s * 0.24f)
        val skinColor = Color(0xFF66BB6A)
        val skinDark = Color(0xFF2E7D32)

        // Back flipper
        val rearFlip = Path().apply {
            moveTo(-s * 0.62f, s * 0.32f)
            quadraticTo(-s * 1.05f, s * 0.64f - flap * 0.4f, -s * 1.18f, s * 0.38f)
            quadraticTo(-s * 0.86f, s * 0.16f, -s * 0.56f, s * 0.2f)
            close()
        }
        drawPath(rearFlip, color = skinDark)

        // Head & neck
        val head = Path().apply {
            moveTo(s * 0.74f, -s * 0.16f)
            quadraticTo(s * 1.28f, -s * 0.24f, s * 1.38f, s * 0.04f)
            quadraticTo(s * 1.24f, s * 0.28f, s * 0.76f, s * 0.2f)
            close()
        }
        drawPath(head, brush = Brush.verticalGradient(listOf(Color(0xFF81C784), skinDark), startY = -s * 0.24f, endY = s * 0.28f))
        drawCircle(Color(0xFF0A1A0A), radius = (s * 0.09f).coerceAtLeast(2.4f), center = Offset(s * 1.14f, -s * 0.03f))
        drawCircle(Color.White, radius = (s * 0.035f).coerceAtLeast(1f), center = Offset(s * 1.11f, -s * 0.06f))

        // Far upper flipper
        val farFlip = Path().apply {
            moveTo(s * 0.42f, -s * 0.32f)
            quadraticTo(s * 0.66f, -s * 0.92f - flap * 0.5f, s * 0.1f, -s * 0.82f - flap * 0.4f)
            quadraticTo(s * 0.08f, -s * 0.48f, s * 0.2f, -s * 0.32f)
            close()
        }
        drawPath(farFlip, color = skinDark.copy(alpha = 0.88f))

        // Belly plastron rim
        drawOval(
            color = Color(0xFFDCE775),
            topLeft = Offset(-s * 0.92f, -s * 0.46f),
            size = Size(s * 1.84f, s * 1.06f)
        )

        // Domed carapace shell
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF558B2F), Color(0xFF2E7D32), Color(0xFF1B5E20)),
                center = Offset(-s * 0.08f, -s * 0.16f),
                radius = s * 1.15f
            ),
            topLeft = Offset(-s * 0.92f, -s * 0.64f),
            size = Size(s * 1.84f, s * 1.16f)
        )
        drawOval(
            color = Color(0xFFA5D6A7).copy(alpha = 0.65f),
            topLeft = Offset(-s * 0.92f, -s * 0.64f),
            size = Size(s * 1.84f, s * 1.16f),
            style = Stroke(width = 2.4f)
        )
        // Shell scute pattern
        for (k in -1..1) {
            drawOval(
                color = Color(0x66103B14),
                topLeft = Offset(k * s * 0.38f - s * 0.22f, -s * 0.32f),
                size = Size(s * 0.44f, s * 0.44f),
                style = Stroke(width = 1.8f)
            )
        }
        drawOval(
            color = Color.White.copy(alpha = 0.2f),
            topLeft = Offset(-s * 0.45f, -s * 0.48f),
            size = Size(s * 0.9f, s * 0.26f)
        )

        // Front paddle flipper (animated!)
        val frontFlip = Path().apply {
            moveTo(s * 0.48f, s * 0.2f)
            quadraticTo(s * 0.72f, s * 0.98f + flap, -s * 0.06f, s * 0.96f + flap)
            quadraticTo(-s * 0.02f, s * 0.56f, s * 0.14f, s * 0.26f)
            close()
        }
        drawPath(frontFlip, brush = Brush.verticalGradient(listOf(skinColor, skinDark)))
        drawPath(frontFlip, color = Color(0x55123815), style = Stroke(width = 1.4f))
    }

    private fun DrawScope.drawCrab(f: FaunaEntity) {
        val s = f.size
        val step = sin(f.phase * 3.4f) * (s * 0.16f)
        val darkRed = Color(0xFF9B1414)
        val brightRed = Color(0xFFFF5252)

        // Articulated walking legs (3 per side)
        for (side in listOf(-1f, 1f)) {
            for (l in 0..2) {
                val baseX = side * s * (0.45f + l * 0.16f)
                val baseY = s * (0.14f + l * 0.1f)
                val w = if (l % 2 == 0) step else -step
                val leg = Path().apply {
                    moveTo(baseX, baseY)
                    lineTo(side * s * (1.02f + l * 0.12f), baseY - s * 0.16f + w * side)
                    lineTo(side * s * (1.18f + l * 0.08f), s * 0.58f + w * side)
                }
                drawPath(leg, color = darkRed, style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        // Raised pincer claws
        for (side in listOf(-1f, 1f)) {
            val pinch = sin(f.phase * 2.5f + side) * (s * 0.08f)
            drawLine(
                color = f.color,
                start = Offset(side * s * 0.65f, -s * 0.18f),
                end = Offset(side * s * 0.96f, -s * 0.66f + pinch),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(brightRed, darkRed), Offset(side * s * 0.94f, -s * 0.72f + pinch), s * 0.42f),
                radius = s * 0.34f,
                center = Offset(side * s * 0.94f, -s * 0.74f + pinch)
            )
            // Claw jaw notch
            val notch = Path().apply {
                moveTo(side * s * 0.94f, -s * 0.74f + pinch)
                lineTo(side * s * 0.74f, -s * 0.98f + pinch)
                lineTo(side * s * 1.12f, -s * 0.98f + pinch)
                close()
            }
            drawPath(notch, color = Color(0x44000000))
        }

        // Glossy carapace shell
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(brightRed, f.color, darkRed),
                center = Offset(-s * 0.16f, -s * 0.24f),
                radius = s * 1.2f
            ),
            topLeft = Offset(-s * 0.92f, -s * 0.48f),
            size = Size(s * 1.84f, s * 0.98f)
        )
        drawOval(
            color = Color.White.copy(alpha = 0.26f),
            topLeft = Offset(-s * 0.44f, -s * 0.38f),
            size = Size(s * 0.74f, s * 0.2f)
        )

        // Stalked eyes
        for (side in listOf(-1f, 1f)) {
            drawLine(darkRed, Offset(side * s * 0.26f, -s * 0.44f), Offset(side * s * 0.32f, -s * 0.72f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawCircle(Color.White, radius = (s * 0.15f).coerceAtLeast(3.2f), center = Offset(side * s * 0.32f, -s * 0.74f))
            drawCircle(Color(0xFF0A0A0A), radius = (s * 0.08f).coerceAtLeast(1.8f), center = Offset(side * s * 0.34f, -s * 0.74f))
        }
    }

    private fun DrawScope.drawSeagull(f: FaunaEntity) {
        val s = f.size
        val flap = sin(f.phase * 2.8f) * (s * 0.68f)

        // Far swept wing
        val backWing = Path().apply {
            moveTo(-s * 0.15f, -s * 0.05f)
            quadraticTo(-s * 0.45f, -s * 0.95f - flap * 0.8f, -s * 1.15f, -s * 0.58f - flap)
            quadraticTo(-s * 0.55f, -s * 0.28f - flap * 0.4f, s * 0.15f, -s * 0.08f)
            close()
        }
        drawPath(backWing, color = Color(0xFFDCE4EB))

        // Tail feathers
        val tail = Path().apply {
            moveTo(-s * 0.62f, 0f)
            lineTo(-s * 1.12f, -s * 0.16f)
            lineTo(-s * 1.06f, s * 0.16f)
            close()
        }
        drawPath(tail, color = Color(0xFFECEFF1))

        // Streamlined white body
        drawOval(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFCFD8DC))),
            topLeft = Offset(-s * 0.78f, -s * 0.26f),
            size = Size(s * 1.56f, s * 0.52f)
        )

        // Front swept seagull wing with dark slate tip
        val frontWing = Path().apply {
            moveTo(s * 0.28f, -s * 0.06f)
            quadraticTo(-s * 0.12f, -s * 0.85f + flap * 0.6f, -s * 0.98f, -s * 0.48f + flap)
            quadraticTo(-s * 0.34f, -s * 0.02f + flap * 0.35f, -s * 0.22f, s * 0.08f)
            close()
        }
        drawPath(frontWing, brush = Brush.linearGradient(listOf(Color.White, Color(0xFFB0BEC5))))
        // Slate wingtip accent
        drawCircle(Color(0xFF37474F), radius = s * 0.11f, center = Offset(-s * 0.9f, -s * 0.46f + flap))

        // Head, eye & orange beak
        drawCircle(Color.White, radius = s * 0.24f, center = Offset(s * 0.68f, -s * 0.1f))
        val beak = Path().apply {
            moveTo(s * 0.88f, -s * 0.14f)
            lineTo(s * 1.24f, -s * 0.04f)
            lineTo(s * 0.88f, s * 0.02f)
            close()
        }
        drawPath(beak, color = Color(0xFFFF8F00))
        drawCircle(Color(0xFF102027), radius = (s * 0.06f).coerceAtLeast(1.6f), center = Offset(s * 0.74f, -s * 0.13f))
    }

    private fun DrawScope.drawDolphin(f: FaunaEntity) {
        val s = f.size
        val fluke = sin(f.phase * 2.1f) * (s * 0.16f)
        val topBlue = Color(0xFF3D6885)
        val midBlue = Color(0xFF608FAE)
        val bellyWhite = Color(0xFFE1EEF5)

        // Tail fluke
        val tail = Path().apply {
            moveTo(-s * 0.9f, 0f)
            quadraticTo(-s * 1.32f, -s * 0.38f + fluke, -s * 1.44f, -s * 0.34f + fluke)
            quadraticTo(-s * 1.18f, fluke * 0.5f, -s * 1.44f, s * 0.34f + fluke)
            quadraticTo(-s * 1.28f, s * 0.38f + fluke, -s * 0.9f, 0f)
            close()
        }
        drawPath(tail, color = topBlue)

        // Swept dorsal fin
        val dorsal = Path().apply {
            moveTo(s * 0.1f, -s * 0.24f)
            quadraticTo(-s * 0.14f, -s * 0.78f, -s * 0.44f, -s * 0.68f)
            quadraticTo(-s * 0.26f, -s * 0.38f, -s * 0.36f, -s * 0.2f)
            close()
        }
        drawPath(dorsal, color = topBlue)

        // Arched graceful body + rostrum beak
        val body = Path().apply {
            moveTo(s * 1.24f, s * 0.08f)
            quadraticTo(s * 0.94f, -s * 0.04f, s * 0.84f, -s * 0.14f)
            cubicTo(s * 0.58f, -s * 0.54f, -s * 0.42f, -s * 0.42f, -s * 1.02f, 0f)
            cubicTo(-s * 0.46f, s * 0.38f, s * 0.56f, s * 0.42f, s * 0.94f, s * 0.14f)
            lineTo(s * 1.24f, s * 0.12f)
            close()
        }
        drawPath(
            body,
            brush = Brush.verticalGradient(
                colors = listOf(topBlue, midBlue, bellyWhite),
                startY = -s * 0.44f,
                endY = s * 0.36f
            )
        )

        // Pectoral flipper
        val pec = Path().apply {
            moveTo(s * 0.34f, s * 0.16f)
            quadraticTo(s * 0.06f, s * 0.56f, -s * 0.16f, s * 0.48f)
            quadraticTo(s * 0.02f, s * 0.28f, s * 0.1f, s * 0.14f)
            close()
        }
        drawPath(pec, color = topBlue.copy(alpha = 0.92f))

        // Glossy dorsal highlight
        drawOval(
            color = Color.White.copy(alpha = 0.25f),
            topLeft = Offset(-s * 0.2f, -s * 0.32f),
            size = Size(s * 0.78f, s * 0.14f)
        )
        // Friendly eye
        drawCircle(Color(0xFF0A1926), radius = (s * 0.06f).coerceAtLeast(2.4f), center = Offset(s * 0.72f, -s * 0.04f))
        drawCircle(Color.White, radius = (s * 0.022f).coerceAtLeast(0.9f), center = Offset(s * 0.7f, -s * 0.06f))
    }

    private fun DrawScope.drawWhale(f: FaunaEntity, worldTime: Float) {
        val s = f.size
        val fluke = sin(f.phase * 1.2f) * (s * 0.1f)
        val deepBack = Color(0xFF1A2D42)
        val midBack = Color(0xFF334E68)
        val belly = Color(0xFFD5E1EB)

        // Rising blowhole mist spray
        val sprayLift = ((worldTime * 0.9f + f.phase) % 1f)
        val sprayAlpha = (1f - sprayLift) * 0.5f
        if (sprayAlpha > 0.04f) {
            drawCircle(Color.White.copy(alpha = sprayAlpha), radius = s * 0.08f + sprayLift * s * 0.08f, center = Offset(s * 0.54f, -s * 0.46f - sprayLift * s * 0.35f))
            drawCircle(Color.White.copy(alpha = sprayAlpha * 0.8f), radius = s * 0.06f + sprayLift * s * 0.06f, center = Offset(s * 0.44f, -s * 0.5f - sprayLift * s * 0.4f))
        }

        // Massive horizontal tail fluke
        val tail = Path().apply {
            moveTo(-s * 0.92f, 0f)
            quadraticTo(-s * 1.38f, -s * 0.4f + fluke, -s * 1.54f, -s * 0.24f + fluke)
            quadraticTo(-s * 1.24f, fluke * 0.4f, -s * 1.54f, s * 0.28f + fluke)
            quadraticTo(-s * 1.32f, s * 0.38f + fluke, -s * 0.92f, 0f)
            close()
        }
        drawPath(tail, color = deepBack)

        // Huge majestic whale body
        val body = Path().apply {
            moveTo(s * 1.04f, s * 0.02f)
            cubicTo(s * 0.82f, -s * 0.54f, -s * 0.34f, -s * 0.5f, -s * 1.0f, -s * 0.04f)
            lineTo(-s * 1.0f, s * 0.1f)
            cubicTo(-s * 0.36f, s * 0.42f, s * 0.64f, s * 0.56f, s * 1.04f, s * 0.16f)
            close()
        }
        drawPath(
            body,
            brush = Brush.verticalGradient(
                colors = listOf(deepBack, midBack, belly),
                startY = -s * 0.48f,
                endY = s * 0.46f
            )
        )

        // Pleated ventral throat grooves
        for (g in 0..3) {
            val gy = s * (0.22f + g * 0.06f)
            drawLine(
                color = Color(0x55243A4D),
                start = Offset(s * 0.92f, gy - s * 0.06f),
                end = Offset(s * 0.1f, gy),
                strokeWidth = 2f
            )
        }

        // Long sweeping pectoral flipper
        val pec = Path().apply {
            moveTo(s * 0.34f, s * 0.12f)
            quadraticTo(s * 0.04f, s * 0.68f, -s * 0.34f, s * 0.58f)
            quadraticTo(-s * 0.08f, s * 0.32f, s * 0.06f, s * 0.1f)
            close()
        }
        drawPath(pec, brush = Brush.verticalGradient(listOf(midBack, deepBack)))
        drawPath(pec, color = Color.White.copy(alpha = 0.2f), style = Stroke(width = 1.6f))

        // Gentle smile line & eye
        val mouth = Path().apply {
            moveTo(s * 1.02f, s * 0.12f)
            quadraticTo(s * 0.62f, s * 0.22f, s * 0.36f, s * 0.1f)
        }
        drawPath(mouth, color = Color(0xFF0E1D2B), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
        drawCircle(Color(0xFF0A141E), radius = (s * 0.048f).coerceAtLeast(3.8f), center = Offset(s * 0.66f, -s * 0.02f))
        drawCircle(Color.White, radius = (s * 0.018f).coerceAtLeast(1.4f), center = Offset(s * 0.64f, -s * 0.04f))
    }

    private fun DrawScope.drawSwimmer(f: FaunaEntity) {
        val s = f.size
        val kick = sin(f.phase * 3.8f) * 6f
        val arm = cos(f.phase * 2.8f) * 10f

        // Surface splash ripples
        drawOval(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(-s * 1.1f, -4f),
            size = Size(s * 2.2f, 10f),
            style = Stroke(width = 1.6f)
        )
        // Kicking legs
        drawLine(f.color, Offset(-s * 0.4f, 4f), Offset(-s * 1.1f, 8f + kick), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(f.color, Offset(-s * 0.4f, 0f), Offset(-s * 1.05f, -4f - kick), strokeWidth = 5f, cap = StrokeCap.Round)
        // Swim trunks
        drawRoundRect(Color(0xFFE91E63), Offset(-s * 0.55f, -6f), Size(s * 0.65f, 14f), CornerRadius(5f, 5f))
        // Torso
        drawRoundRect(f.color, Offset(-s * 0.05f, -6f), Size(s * 0.68f, 13f), CornerRadius(6f, 6f))
        // Front crawl arm
        drawLine(f.color, Offset(s * 0.42f, -1f), Offset(s * 0.92f, -10f + arm), strokeWidth = 4.6f, cap = StrokeCap.Round)
        // Head + hair + goggles
        drawCircle(f.color, radius = 8.5f, center = Offset(s * 0.78f, -3f))
        drawArc(Color(0xFF3E2723), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(s * 0.78f - 8.5f, -11.5f), size = Size(17f, 12f))
        drawRoundRect(Color(0xFF00E5FF), Offset(s * 0.82f, -6f), Size(8f, 5f), CornerRadius(2f, 2f))
    }

    private fun DrawScope.drawDiver(f: FaunaEntity, worldTime: Float) {
        val s = f.size
        val kick = sin(f.phase * 3.0f) * 7f

        // Rising oxygen bubbles
        for (b in 0..2) {
            val lift = ((worldTime * 1.8f + b * 0.35f) % 1f)
            drawCircle(
                color = Color(0xFFB3E5FC).copy(alpha = (1f - lift) * 0.75f),
                radius = 2.5f + b * 0.8f,
                center = Offset(s * 0.68f - lift * 6f, -12f - lift * 28f)
            )
        }

        // Swim fins & legs
        val finColor = Color(0xFFFFAB00)
        drawLine(Color(0xFF1E293B), Offset(-s * 0.42f, 3f), Offset(-s * 0.96f, 7f + kick), strokeWidth = 6f, cap = StrokeCap.Round)
        drawOval(finColor, Offset(-s * 1.3f, 3f + kick), Size(14f, 6f))
        drawLine(Color(0xFF1E293B), Offset(-s * 0.42f, -2f), Offset(-s * 0.94f, -6f - kick), strokeWidth = 6f, cap = StrokeCap.Round)
        drawOval(finColor, Offset(-s * 1.28f, -10f - kick), Size(14f, 6f))

        // Yellow scuba tank on back
        drawRoundRect(Color(0xFFFFD600), Offset(-s * 0.28f, -15f), Size(s * 0.76f, 10f), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFF455A64), Offset(-s * 0.14f, -16f), Size(4f, 12f), CornerRadius(2f, 2f))

        // Contoured dark wetsuit torso
        drawRoundRect(Color(0xFF1B2430), Offset(-s * 0.48f, -7f), Size(s * 1.15f, 15f), CornerRadius(7f, 7f))
        drawLine(Color(0xFF00E5FF), Offset(-s * 0.3f, 0f), Offset(s * 0.48f, 0f), strokeWidth = 2.4f)

        // Helmet / hood & glowing cyan dive mask
        drawCircle(Color(0xFF263238), radius = 10f, center = Offset(s * 0.72f, -2f))
        drawRoundRect(Color(0xFF00E5FF), Offset(s * 0.74f, -7f), Size(9.5f, 8f), CornerRadius(3f, 3f))
        drawCircle(Color.White.copy(alpha = 0.75f), radius = 2f, center = Offset(s * 0.8f, -4.5f))

        // Sleek metallic harpoon rifle
        drawLine(Color(0xFF90A4AE), Offset(s * 0.18f, 7f), Offset(s * 1.56f, 4f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFF37474F), Offset(s * 0.18f, 7f), Offset(s * 0.65f, 5.8f), strokeWidth = 5.4f, cap = StrokeCap.Round)
        // Spear tip
        val tip = Path().apply {
            moveTo(s * 1.72f, 3.6f)
            lineTo(s * 1.48f, -0.5f)
            lineTo(s * 1.48f, 8.2f)
            close()
        }
        drawPath(tip, color = Color(0xFFECEFF1))
    }

    private fun DrawScope.drawFishermanBoat(f: FaunaEntity, worldTime: Float) {
        val bob = sin(worldTime * 2.2f + f.phase) * 3f
        val flagWave = sin(worldTime * 5.2f + f.phase) * 4f

        withTransform({ translate(0f, bob) }) {
            // Mast & waving flag
            drawLine(Color(0xFF5D4037), Offset(-14f, -24f), Offset(-14f, -76f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            val flag = Path().apply {
                moveTo(-14f, -75f)
                quadraticTo(4f, -74f + flagWave, 18f, -66f + flagWave)
                lineTo(-14f, -58f)
                close()
            }
            drawPath(flag, color = Color(0xFFFF3B47))

            // White cabin wheelhouse with tinted glowing window
            drawRoundRect(Color(0xFFECEFF1), Offset(-26f, -44f), Size(38f, 30f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFF1565C0), Offset(-28f, -47f), Size(42f, 6f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF80E5FF), Offset(-12f, -38f), Size(18f, 12f), CornerRadius(3f, 3f))

            // Fisherman in yellow slicker holding bent rod
            drawRoundRect(Color(0xFFFFD600), Offset(22f, -30f), Size(14f, 18f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFFFFCC80), radius = 6.5f, center = Offset(29f, -35f))
            drawRoundRect(Color(0xFFFFAB00), Offset(20f, -41f), Size(18f, 5f), CornerRadius(2f, 2f))
            // Curved fishing rod + taut line
            val rod = Path().apply {
                moveTo(32f, -22f)
                quadraticTo(58f, -46f, 78f, -34f)
            }
            drawPath(rod, color = Color(0xFF8D6E63), style = Stroke(width = 2.8f, cap = StrokeCap.Round))
            drawLine(Color(0xCCFFFFFF), Offset(78f, -34f), Offset(82f, 24f), strokeWidth = 1.4f)
            drawCircle(Color(0xFFFF1744), radius = 3.5f, center = Offset(82f, 24f))

            // Curved wooden boat hull
            val hull = Path().apply {
                moveTo(-62f, -16f)
                lineTo(64f, -18f)
                quadraticTo(58f, 16f, 38f, 18f)
                lineTo(-46f, 18f)
                quadraticTo(-62f, 12f, -62f, -16f)
                close()
            }
            drawPath(
                hull,
                brush = Brush.verticalGradient(listOf(Color(0xFF8D6E63), Color(0xFF5D4037), Color(0xFF3E2723)), startY = -18f, endY = 18f)
            )
            // Hull trim stripe
            drawLine(Color(0xFFFFD54F), Offset(-58f, -6f), Offset(58f, -7f), strokeWidth = 3f)
            drawPath(hull, color = Color(0xFF2B1A14), style = Stroke(width = 2f, join = StrokeJoin.Round))
            // Waterline foam
            drawLine(Color(0xBBFFFFFF), Offset(-54f, 16f), Offset(50f, 16f), strokeWidth = 3.5f, cap = StrokeCap.Round)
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
