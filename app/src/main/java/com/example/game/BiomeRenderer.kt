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
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.BiomeSpec
import com.example.data.GameCatalog
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rich, multi-layered procedural HD renderer giving EVERY biome a unique sky,
 * atmosphere, horizon landmarks, volumetric light rays, underwater ridges,
 * and dense thematic seabed structures (shipwrecks, coral arches, Atlantis ruins,
 * sunken city towers, abyssal bioluminescent caves, submarines, hydrothermal vents,
 * treasure chests, kelp forests, and obsidian lava fissures).
 */
object BiomeRenderer {

    fun DrawScope.drawBiomeSkyAndHorizon(
        biome: BiomeSpec,
        world: GameWorldState,
        camX: Float,
        surfaceScreenY: Float,
        graphicsQuality: String
    ) {
        if (size.width <= 1f || size.height <= 1f || surfaceScreenY <= 0f) return

        // Rich 4-stop atmospheric sky gradient with warm/cool horizon scattering
        val skyMid = lerpColor(biome.skyTop, biome.skyBottom, 0.45f)
        val skyHorizonGlow = lerpColor(biome.skyBottom, biome.ambientAccent, 0.28f)
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to biome.skyTop,
                    0.48f to skyMid,
                    0.82f to biome.skyBottom,
                    1f to skyHorizonGlow
                ),
                startY = 0f,
                endY = surfaceScreenY.coerceAtLeast(1f)
            ),
            size = Size(size.width, surfaceScreenY)
        )
        // Soft atmospheric horizon mist band for depth separation
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, biome.ambientAccent.copy(alpha = 0.24f), Color.White.copy(alpha = 0.16f)),
                startY = (surfaceScreenY - 95f).coerceAtLeast(0f),
                endY = surfaceScreenY.coerceAtLeast(1f)
            ),
            topLeft = Offset(0f, (surfaceScreenY - 95f).coerceAtLeast(0f)),
            size = Size(size.width, 95f.coerceAtMost(surfaceScreenY))
        )

        // Biome-specific celestial / atmospheric backdrop
        when (biome.id) {
            "ocean" -> {
                // Starlit twilight night sky & crescent moon
                for (s in 0..24) {
                    val sx = (((s * 173f - camX * 0.04f) % size.width) + size.width) % size.width
                    val sy = (s * 47f) % (surfaceScreenY * 0.72f).coerceAtLeast(30f)
                    val twinkle = 0.4f + 0.6f * abs(sin(world.worldTime * 2f + s))
                    drawCircle(Color.White.copy(alpha = twinkle * 0.7f), radius = (1.5f + (s % 3) * 0.7f), center = Offset(sx, sy))
                }
                val moonX = size.width * 0.76f
                val moonY = (surfaceScreenY * 0.28f).coerceAtLeast(36f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x669FA8DA), Color.Transparent), Offset(moonX, moonY), 120f),
                    radius = 120f, center = Offset(moonX, moonY)
                )
                drawCircle(Color(0xFFE8EAF6), radius = 32f, center = Offset(moonX, moonY))
                drawCircle(biome.skyTop, radius = 28f, center = Offset(moonX + 12f, moonY - 6f))
            }
            "arctic" -> {
                // Shimmering aurora borealis curtains
                for (a in 0..2) {
                    val path = Path().apply {
                        val yBase = (surfaceScreenY * (0.18f + a * 0.14f)).coerceAtLeast(24f)
                        moveTo(0f, yBase)
                        for (x in 0..size.width.toInt() step 80) {
                            val wave = sin(x * 0.008f + world.worldTime * (0.7f + a * 0.2f) + a) * 26f
                            lineTo(x.toFloat(), yBase + wave)
                        }
                    }
                    val auroraColor = when (a) {
                        0 -> Color(0x5500FFB7)
                        1 -> Color(0x4400E5FF)
                        else -> Color(0x447C4DFF)
                    }
                    drawPath(path, color = auroraColor, style = Stroke(width = 34f, cap = StrokeCap.Round))
                }
            }
            "volcano" -> {
                // Fiery volcanic ember haze & ash clouds
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x331A0504), Color(0x55FF3D00)),
                        startY = 0f, endY = surfaceScreenY.coerceAtLeast(1f)
                    ),
                    size = Size(size.width, surfaceScreenY)
                )
                for (e in 0..16) {
                    val ex = (((e * 190f + world.worldTime * 18f - camX * 0.1f) % size.width) + size.width) % size.width
                    val ey = (surfaceScreenY - ((world.worldTime * 28f + e * 53f) % surfaceScreenY.coerceAtLeast(40f)))
                    drawCircle(Color(0xAAFFAB40), radius = 2.5f + (e % 2), center = Offset(ex, ey))
                }
            }
            else -> {
                // Radiant sun with soft atmospheric halo & horizon sheen
                val sunX = size.width * 0.72f
                val sunY = (surfaceScreenY * 0.32f).coerceAtLeast(36f)
                val sunCore = if (biome.id == "beach" || biome.id == "islands") Color(0xFFFFF8E1) else Color(0xFFE1F5FE)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(sunCore.copy(alpha = 0.92f), biome.ambientAccent.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(sunX, sunY),
                        radius = 190f
                    ),
                    radius = 190f,
                    center = Offset(sunX, sunY)
                )
                drawCircle(sunCore, radius = 34f, center = Offset(sunX, sunY))
            }
        }

        // Soft feathered volumetric clouds with radial light puffs & diffused shadow bellies
        if (biome.id != "ocean") {
            val cloudLit = when (biome.id) {
                "volcano" -> Color(0xFF9C5E4F)
                "arctic" -> Color(0xFFEAFBFF)
                "sunken" -> Color(0xFFBCEEF7)
                else -> Color(0xFFFFFDF8)
            }
            val cloudShade = when (biome.id) {
                "volcano" -> Color(0xFF331814)
                "arctic" -> Color(0xFF69B5DC)
                else -> lerpColor(biome.skyTop, Color(0xFF7B9EB8), 0.45f)
            }
            for (c in 0..5) {
                val speedDrift = world.worldTime * (3.5f + (c % 2) * 2.5f)
                val cx = (((c * 350f + speedDrift - camX * 0.10f) % (size.width + 420f)) + (size.width + 420f)) % (size.width + 420f) - 210f
                val cy = (surfaceScreenY * (0.17f + (c % 3) * 0.12f)).coerceAtLeast(24f)
                val puffs = listOf(
                    Triple(-38f, 6f, 62f),
                    Triple(14f, -6f, 76f),
                    Triple(68f, 2f, 64f),
                    Triple(112f, 10f, 48f)
                )
                // Soft shadow underbelly
                puffs.forEach { (ox, oy, rad) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(cloudShade.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(cx + ox, cy + oy + 12f),
                            radius = rad
                        ),
                        radius = rad,
                        center = Offset(cx + ox, cy + oy + 12f)
                    )
                }
                // Sunlit feathered top puffs
                puffs.forEach { (ox, oy, rad) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(cloudLit.copy(alpha = 0.62f), cloudLit.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(cx + ox, cy + oy - 4f),
                            radius = rad * 1.05f
                        ),
                        radius = rad * 1.05f,
                        center = Offset(cx + ox, cy + oy - 4f)
                    )
                }
            }
        }

        // Distinct horizon landmarks per biome (12 biomes across 19200f ocean)
        for (lm in 0..11) {
            val worldLmX = lm * 1600f + 420f
            val dx = world.signedWrapDx(camX + size.width / 2f, worldLmX)
            val sx = dx + size.width / 2f
            if (sx !in -580f..(size.width + 580f)) continue
            val lmBiome = GameCatalog.biomeAt(worldLmX)
            drawHorizonLandmark(lmBiome, sx, surfaceScreenY, world.worldTime)
        }
    }

    private fun DrawScope.drawHorizonLandmark(biome: BiomeSpec, sx: Float, surfaceY: Float, time: Float) {
        when (biome.id) {
            "beach" -> {
                // Distant atmospheric volcano silhouettes behind the golden beach atoll
                val farPeak = Path().apply {
                    moveTo(sx - 340f, surfaceY)
                    cubicTo(sx - 230f, surfaceY - 128f, sx - 90f, surfaceY - 110f, sx + 20f, surfaceY)
                    close()
                }
                drawPath(
                    farPeak,
                    Brush.verticalGradient(listOf(lerpColor(biome.skyTop, Color(0xFF1F5470), 0.55f).copy(alpha = 0.52f), biome.skyBottom.copy(alpha = 0.18f)), surfaceY - 120f, surfaceY)
                )
                // Shaded curved sand dune island with shoreline foam
                val dune = Path().apply {
                    moveTo(sx - 250f, surfaceY + 4f)
                    cubicTo(sx - 180f, surfaceY - 46f, sx + 180f, surfaceY - 48f, sx + 250f, surfaceY + 4f)
                    close()
                }
                drawPath(
                    dune,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFE59E), Color(0xFFD9A652), Color(0xFF9E6E28)), surfaceY - 46f, surfaceY + 4f)
                )
                drawLine(Color(0xAAFFFFFF), Offset(sx - 246f, surfaceY + 2f), Offset(sx + 246f, surfaceY + 2f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                // Lush tropical palms & shaded canopy tufts
                drawPalmTree(sx - 82f, surfaceY - 26f, -26f, 126f, time)
                drawPalmTree(sx + 74f, surfaceY - 24f, 22f, 102f, time + 1.4f)
                drawPalmTree(sx + 124f, surfaceY - 18f, 34f, 76f, time + 2.1f)
                // Soft shaded beach umbrella
                drawLine(Color(0xFF5D4037), Offset(sx + 10f, surfaceY - 28f), Offset(sx + 16f, surfaceY - 70f), strokeWidth = 3.8f)
                drawArc(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFF7043), Color(0xFFD84315)), surfaceY - 84f, surfaceY - 56f),
                    startAngle = 180f, sweepAngle = 180f, useCenter = true,
                    topLeft = Offset(sx - 20f, surfaceY - 84f), size = Size(72f, 30f)
                )
                drawArc(Color(0xFFFFF8E1).copy(alpha = 0.9f), 220f, 100f, true, Offset(sx - 20f, surfaceY - 84f), Size(72f, 30f))
            }
            "coral" -> {
                // Distant hazy lagoon headland for atmospheric depth
                val headland = Path().apply {
                    moveTo(sx - 300f, surfaceY)
                    cubicTo(sx - 220f, surfaceY - 96f, sx - 55f, surfaceY - 104f, sx + 120f, surfaceY - 28f)
                    lineTo(sx + 240f, surfaceY)
                    close()
                }
                drawPath(
                    headland,
                    Brush.verticalGradient(listOf(Color(0xFF1F6680).copy(alpha = 0.45f), Color(0xFF3E95AE).copy(alpha = 0.14f)), surfaceY - 104f, surfaceY)
                )
                // Soft shaded coral sandy cay
                val cay = Path().apply {
                    moveTo(sx - 196f, surfaceY + 4f)
                    cubicTo(sx - 135f, surfaceY - 32f, sx + 135f, surfaceY - 32f, sx + 196f, surfaceY + 4f)
                    close()
                }
                drawPath(cay, Brush.verticalGradient(listOf(Color(0xFFF3D89A), Color(0xFFC49A52)), surfaceY - 32f, surfaceY + 4f))
                drawLine(Color(0x99FFFFFF), Offset(sx - 190f, surfaceY + 2f), Offset(sx + 190f, surfaceY + 2f), strokeWidth = 3f, cap = StrokeCap.Round)
                // Tapered HD lighthouse with lit/shadow side & rotating volumetric beam
                val tower = Path().apply {
                    moveTo(sx - 21f, surfaceY - 16f)
                    lineTo(sx - 11f, surfaceY - 122f)
                    lineTo(sx + 11f, surfaceY - 122f)
                    lineTo(sx + 21f, surfaceY - 16f)
                    close()
                }
                drawPath(
                    tower,
                    Brush.horizontalGradient(listOf(Color(0xFF90A4AE), Color(0xFFF5F8FA), Color(0xFFCFD8DC)), sx - 21f, sx + 21f)
                )
                // Shaded crimson bands following tower taper
                val stripe1 = Path().apply {
                    moveTo(sx - 17.5f, surfaceY - 52f); lineTo(sx - 15.2f, surfaceY - 74f)
                    lineTo(sx + 15.2f, surfaceY - 74f); lineTo(sx + 17.5f, surfaceY - 52f); close()
                }
                val stripe2 = Path().apply {
                    moveTo(sx - 13.6f, surfaceY - 94f); lineTo(sx - 11.8f, surfaceY - 114f)
                    lineTo(sx + 11.8f, surfaceY - 114f); lineTo(sx + 13.6f, surfaceY - 94f); close()
                }
                drawPath(stripe1, Brush.horizontalGradient(listOf(Color(0xFF8E1B1B), Color(0xFFE53935), Color(0xFFB71C1C)), sx - 18f, sx + 18f))
                drawPath(stripe2, Brush.horizontalGradient(listOf(Color(0xFF8E1B1B), Color(0xFFE53935), Color(0xFFB71C1C)), sx - 14f, sx + 14f))
                // Gallery balcony & cupola dome
                drawRoundRect(Color(0xFF263238), Offset(sx - 14f, surfaceY - 125f), Size(28f, 5f), CornerRadius(2f, 2f))
                drawRect(Color(0xFFFFF176), Offset(sx - 8f, surfaceY - 136f), Size(16f, 11f))
                drawArc(Color(0xFF37474F), 180f, 180f, true, Offset(sx - 10f, surfaceY - 144f), Size(20f, 16f))
                // Sweeping volumetric lighthouse beacon cone
                val beamDir = sin(time * 0.9f)
                val beamLen = 195f * (0.45f + abs(beamDir) * 0.55f)
                val bSign = if (beamDir >= 0f) 1f else -1f
                val beamPath = Path().apply {
                    moveTo(sx, surfaceY - 131f)
                    lineTo(sx + bSign * beamLen, surfaceY - 168f)
                    lineTo(sx + bSign * beamLen, surfaceY - 94f)
                    close()
                }
                drawPath(
                    beamPath,
                    Brush.horizontalGradient(
                        colors = listOf(Color(0x66FFF59D), Color.Transparent),
                        startX = sx,
                        endX = sx + bSign * beamLen
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xCCFFF9C4), Color(0x44FFE082), Color.Transparent), Offset(sx, surfaceY - 131f), 58f),
                    radius = 58f, center = Offset(sx, surfaceY - 131f)
                )
                // Lush shoreline palms framing the lighthouse
                drawPalmTree(sx - 98f, surfaceY - 16f, -20f, 92f, time)
                drawPalmTree(sx + 88f, surfaceY - 14f, 18f, 78f, time + 1.2f)
            }
            "city" -> {
                // Layered modern skyline + lit windows + suspension bridge
                for (b in 0..6) {
                    val bx = sx + b * 54f - 185f
                    val bh = 78f + ((b * 37) % 92)
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF1C3A54), Color(0xFF0E2133)), surfaceY - bh, surfaceY),
                        topLeft = Offset(bx, surfaceY - bh),
                        size = Size(44f, bh)
                    )
                    // Lit window matrix
                    val cols = 3
                    for (r in 0..((bh - 22f) / 14f).toInt()) {
                        for (c in 0 until cols) {
                            val lit = ((b + r + c) % 3 != 0)
                            drawRect(
                                color = if (lit) Color(0xFFFFE082).copy(alpha = 0.72f) else Color(0xFF264966),
                                topLeft = Offset(bx + 6f + c * 11f, surfaceY - bh + 10f + r * 14f),
                                size = Size(7f, 6f)
                            )
                        }
                    }
                }
                // Suspension bridge silhouette & cables
                drawRect(Color(0xFF78909C), Offset(sx - 340f, surfaceY - 20f), Size(680f, 12f))
                for (px in listOf(sx - 180f, sx + 180f)) {
                    drawRect(Color(0xFFB0BEC5), Offset(px - 10f, surfaceY - 160f), Size(20f, 160f))
                    drawRect(Color(0xFFFF5252), Offset(px - 3f, surfaceY - 170f), Size(6f, 10f))
                }
                val cable = Path().apply {
                    moveTo(sx - 340f, surfaceY - 20f)
                    quadraticTo(sx - 250f, surfaceY - 110f, sx - 180f, surfaceY - 154f)
                    quadraticTo(sx, surfaceY - 40f, sx + 180f, surfaceY - 154f)
                    quadraticTo(sx + 250f, surfaceY - 110f, sx + 340f, surfaceY - 20f)
                }
                drawPath(cable, Color(0xFFCFD8DC), style = Stroke(width = 3.5f))
            }
            "sunken" -> {
                // Mist-shrouded ancient stone arch emerging from waves
                val arch = Path().apply {
                    moveTo(sx - 140f, surfaceY)
                    lineTo(sx - 110f, surfaceY - 110f)
                    quadraticTo(sx, surfaceY - 165f, sx + 110f, surfaceY - 110f)
                    lineTo(sx + 140f, surfaceY)
                    close()
                }
                drawPath(arch, Color(0xFF1D404B))
                drawCircle(Color(0xFF00E5FF).copy(alpha = 0.35f), radius = 38f, center = Offset(sx, surfaceY - 56f))
            }
            "ocean" -> {
                // Distant silhouette of cargo/research ship with warm cabin lights
                drawRect(Color(0xFF0D1B2A), Offset(sx - 110f, surfaceY - 28f), Size(220f, 30f))
                drawRect(Color(0xFF1B263B), Offset(sx - 40f, surfaceY - 62f), Size(84f, 36f))
                drawRect(Color(0xFFFFD54F).copy(alpha = 0.85f), Offset(sx - 26f, surfaceY - 52f), Size(18f, 10f))
                drawRect(Color(0xFFFFD54F).copy(alpha = 0.85f), Offset(sx + 6f, surfaceY - 52f), Size(18f, 10f))
                drawLine(Color(0xFF415A77), Offset(sx + 60f, surfaceY - 28f), Offset(sx + 60f, surfaceY - 96f), strokeWidth = 5f)
                drawCircle(Color(0xFFFF1744).copy(alpha = 0.7f + 0.3f * sin(time * 4f)), radius = 4f, center = Offset(sx + 60f, surfaceY - 98f))
            }
            "arctic" -> {
                // Faceted crystalline icebergs with sunlit & shaded sides
                val leftBerg = Path().apply {
                    moveTo(sx - 210f, surfaceY)
                    lineTo(sx - 70f, surfaceY - 155f)
                    lineTo(sx - 20f, surfaceY)
                    close()
                }
                val rightBerg = Path().apply {
                    moveTo(sx - 70f, surfaceY - 155f)
                    lineTo(sx + 40f, surfaceY - 95f)
                    lineTo(sx + 165f, surfaceY)
                    lineTo(sx - 20f, surfaceY)
                    close()
                }
                drawPath(leftBerg, Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFB3E5FC)), surfaceY - 155f, surfaceY))
                drawPath(rightBerg, Brush.verticalGradient(listOf(Color(0xFF81D4FA), Color(0xFF0288D1)), surfaceY - 155f, surfaceY))
                // Secondary distant floe
                drawOval(Color(0xFFE0F7FA), Offset(sx + 190f, surfaceY - 14f), Size(150f, 26f))
            }
            "volcano" -> {
                // Jagged obsidian caldera erupting lava glow + smoke plume
                val peak = Path().apply {
                    moveTo(sx - 280f, surfaceY)
                    lineTo(sx - 120f, surfaceY - 115f)
                    lineTo(sx - 52f, surfaceY - 215f)
                    lineTo(sx + 48f, surfaceY - 210f)
                    lineTo(sx + 130f, surfaceY - 105f)
                    lineTo(sx + 290f, surfaceY)
                    close()
                }
                drawPath(peak, Brush.verticalGradient(listOf(Color(0xFF4E1B16), Color(0xFF1A0908)), surfaceY - 215f, surfaceY))
                // Lava veins running down crater
                val lavaVein = Path().apply {
                    moveTo(sx - 12f, surfaceY - 208f)
                    quadraticTo(sx - 35f, surfaceY - 130f, sx - 65f, surfaceY - 24f)
                }
                drawPath(lavaVein, Color(0xFFFF6D00), style = Stroke(width = 7f, cap = StrokeCap.Round))
                drawPath(lavaVein, Color(0xFFFFEA00), style = Stroke(width = 2.5f, cap = StrokeCap.Round))
                // Glowing caldera crater & drifting ash plume
                drawOval(Color(0xFFFF3D00), Offset(sx - 52f, surfaceY - 224f), Size(100f, 24f))
                for (p in 0..3) {
                    val drift = sin(time * 0.9f + p) * 16f
                    drawCircle(
                        color = Color(0x552E1A18),
                        radius = 34f + p * 14f,
                        center = Offset(sx + p * 22f + drift, surfaceY - 245f - p * 32f)
                    )
                }
            }
            else -> {
                // Lush volcanic wild islands with layered jungle canopy & waterfall mist
                val mtn = Path().apply {
                    moveTo(sx - 240f, surfaceY)
                    quadraticTo(sx - 80f, surfaceY - 165f, sx + 40f, surfaceY - 128f)
                    quadraticTo(sx + 150f, surfaceY - 150f, sx + 250f, surfaceY)
                    close()
                }
                drawPath(mtn, Brush.verticalGradient(listOf(Color(0xFF2E7D32), Color(0xFF1B5E20), Color(0xFF0D3B12)), surfaceY - 160f, surfaceY))
                drawOval(Color(0xFFDBC17B), Offset(sx - 230f, surfaceY - 22f), Size(460f, 44f))
                drawPalmTree(sx - 120f, surfaceY - 20f, -20f, 100f, time)
                drawPalmTree(sx + 125f, surfaceY - 22f, 24f, 112f, time + 0.9f)
                // Sparkling waterfall line
                drawLine(Color(0xAA80DEEA), Offset(sx - 20f, surfaceY - 102f), Offset(sx - 12f, surfaceY - 8f), strokeWidth = 10f)
            }
        }
    }

    private fun DrawScope.drawPalmTree(baseX: Float, baseY: Float, curveX: Float, height: Float, time: Float) {
        val sway = sin(time * 1.4f) * 5.5f
        val topX = baseX + curveX + sway
        val topY = baseY - height
        val trunk = Path().apply {
            moveTo(baseX, baseY)
            quadraticTo(baseX + curveX * 0.35f, baseY - height * 0.55f, topX, topY)
        }
        drawPath(trunk, Color(0xFF432A22), style = Stroke(width = 13f, cap = StrokeCap.Round))
        drawPath(trunk, Color(0xFF7B5443), style = Stroke(width = 7f, cap = StrokeCap.Round))
        drawPath(trunk, Color(0xFFA97B5D).copy(alpha = 0.7f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
        // Feathered curved palm fronds with sunlit rim
        for (leaf in -3..3) {
            if (leaf == 0) continue
            val lx = topX + leaf * 21f + sway * 0.3f
            val ly = topY + abs(leaf) * 11f - 2f
            val frond = Path().apply {
                moveTo(topX, topY)
                quadraticTo(topX + leaf * 13f, topY - 26f, lx, ly)
                quadraticTo(topX + leaf * 11f, topY - 8f, topX, topY + 2f)
                close()
            }
            val frondColor = if (leaf % 2 == 0) Color(0xFF1B5E20) else Color(0xFF2E7D32)
            drawPath(
                frond,
                Brush.linearGradient(listOf(Color(0xFF66BB6A), frondColor), Offset(topX, topY - 12f), Offset(lx, ly))
            )
        }
    }

    fun DrawScope.drawBiomeWaterAndStructures(
        biome: BiomeSpec,
        world: GameWorldState,
        camX: Float,
        camY: Float,
        surfaceScreenY: Float,
        graphicsQuality: String
    ) {
        if (size.width <= 1f || size.height <= 1f) return
        val waterStart = surfaceScreenY.coerceAtLeast(0f)
        if (waterStart < size.height) {
            val upperMid = lerpColor(biome.waterTop, biome.waterMid, 0.36f)
            val deepMid = lerpColor(biome.waterMid, biome.waterBottom, 0.56f)
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to biome.waterTop,
                        0.22f to upperMid,
                        0.58f to biome.waterMid,
                        0.84f to deepMid,
                        1f to biome.waterBottom
                    ),
                    startY = surfaceScreenY,
                    endY = (GameCatalog.WORLD_HEIGHT - camY).coerceAtLeast(surfaceScreenY + 1f)
                ),
                topLeft = Offset(0f, waterStart),
                size = Size(size.width, size.height - waterStart)
            )

            // Sun / Moon specular shimmer band reflecting across upper water
            val lightX = if (biome.id == "ocean") size.width * 0.76f else size.width * 0.72f
            val reflectColor = when (biome.id) {
                "volcano" -> Color(0xFFFF9100)
                "ocean" -> Color(0xFFB3E5FC)
                else -> Color(0xFFFFF8E1)
            }
            if (surfaceScreenY < size.height) {
                for (band in 0..5) {
                    val by = waterStart + 10f + band * 16f
                    val bw = (220f - band * 26f).coerceAtLeast(60f)
                    val sway = sin(world.worldTime * 2.4f + band * 1.3f) * 18f
                    drawOval(
                        color = reflectColor.copy(alpha = (0.28f - band * 0.04f).coerceAtLeast(0.05f)),
                        topLeft = Offset(lightX - bw / 2f + sway, by),
                        size = Size(bw, 5.5f)
                    )
                }
            }

            // Soft subsurface refraction bloom & multi-layered shimmering water surface
            if (surfaceScreenY in -60f..(size.height + 60f)) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            lerpColor(biome.waterTop, Color.White, 0.32f).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        startY = surfaceScreenY - 4f,
                        endY = surfaceScreenY + 46f
                    ),
                    topLeft = Offset(0f, surfaceScreenY - 4f),
                    size = Size(size.width, 50f)
                )
                val step = 28
                val backPts = (0..size.width.toInt() + step step step).map { x ->
                    val wy = sin(x * 0.011f - world.worldTime * 2.0f) * 5.2f + cos(x * 0.025f + world.worldTime * 1.4f) * 2.2f
                    Offset(x.toFloat(), surfaceScreenY + wy + 3.5f)
                }
                val frontPts = (0..size.width.toInt() + step step step).map { x ->
                    val wy = sin(x * 0.015f + world.worldTime * 2.7f) * 6.0f + cos(x * 0.031f - world.worldTime * 1.7f) * 2.6f
                    Offset(x.toFloat(), surfaceScreenY + wy)
                }
                val backWave = smoothCurvePath(backPts)
                val frontWave = smoothCurvePath(frontPts)
                drawPath(backWave, biome.ambientAccent.copy(alpha = 0.20f), style = Stroke(width = 18f, cap = StrokeCap.Round))
                drawPath(frontWave, lerpColor(biome.waterTop, Color.White, 0.42f).copy(alpha = 0.48f), style = Stroke(width = 8f, cap = StrokeCap.Round))
                drawPath(frontWave, Color.White.copy(alpha = 0.72f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
            }

            // Layered diagonal volumetric sun shafts & delicate crisscrossing caustics
            if (graphicsQuality != "BAJA") {
                val rayTint = when (biome.id) {
                    "volcano" -> Color(0xFFFF8A65).copy(alpha = 0.075f)
                    "arctic" -> Color(0xFFB2F7EF).copy(alpha = 0.095f)
                    "ocean" -> Color(0xFF82B1FF).copy(alpha = 0.055f)
                    "sunken" -> Color(0xFF40F2FF).copy(alpha = 0.09f)
                    else -> Color(0xFFFFFDF0).copy(alpha = 0.095f)
                }
                for (r in 0..7) {
                    val rx = (((r * 235f - camX * 0.20f) % (size.width + 320f)) + (size.width + 320f)) % (size.width + 320f) - 160f
                    val sway = sin(world.worldTime * 0.65f + r * 0.95f) * 28f
                    val rw = 38f + (r % 3) * 34f
                    val ray = Path().apply {
                        moveTo(rx, waterStart)
                        lineTo(rx + rw, waterStart)
                        lineTo(rx + rw + 250f + sway, size.height)
                        lineTo(rx + 28f + sway, size.height)
                        close()
                    }
                    drawPath(
                        ray,
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0f to rayTint,
                                0.45f to rayTint.copy(alpha = rayTint.alpha * 0.55f),
                                1f to Color.Transparent
                            ),
                            startY = waterStart,
                            endY = size.height.coerceAtLeast(waterStart + 1f)
                        )
                    )
                }
                // Delicate dual-phase caustic light filaments dancing beneath the surface
                val causticColor = when (biome.id) {
                    "volcano" -> Color(0x2EFFAB91)
                    "arctic" -> Color(0x38E0F7FA)
                    "ocean" -> Color(0x2280D8FF)
                    else -> Color(0x2FFFFFFF)
                }
                for (row in 0..3) {
                    val cy = (waterStart + 28f + row * 54f).coerceAtMost(size.height)
                    val cPath1 = Path().apply {
                        moveTo(0f, cy)
                        for (x in 0..size.width.toInt() step 44) {
                            val wy = cy + sin((x + camX * 0.38f) * 0.022f + world.worldTime * 2.1f + row * 1.6f) * 11f +
                                cos((x - camX * 0.16f) * 0.041f - world.worldTime * 1.4f) * 5f
                            lineTo(x.toFloat(), wy)
                        }
                    }
                    drawPath(cPath1, color = causticColor, style = Stroke(width = (2.8f - row * 0.5f).coerceAtLeast(1f)))
                }
            }

            // Smooth organic depth-layered parallax underwater mountains (no jagged steps!)
            drawParallaxRidge(
                camX = camX * 0.20f,
                baseY = size.height * 0.74f,
                amp = 92f,
                topColor = lerpColor(biome.waterMid, biome.ambientAccent, 0.14f).copy(alpha = 0.34f),
                bottomColor = biome.waterBottom.copy(alpha = 0.48f),
                rimColor = biome.ambientAccent.copy(alpha = 0.10f),
                seed = biome.id.hashCode().toFloat()
            )
            drawParallaxRidge(
                camX = camX * 0.34f,
                baseY = size.height * 0.83f,
                amp = 74f,
                topColor = lerpColor(biome.waterMid, biome.waterBottom, 0.56f).copy(alpha = 0.62f),
                bottomColor = biome.waterBottom.copy(alpha = 0.86f),
                rimColor = lerpColor(biome.waterTop, Color.White, 0.3f).copy(alpha = 0.12f),
                seed = biome.id.hashCode().toFloat() + 13f
            )
            drawParallaxRidge(
                camX = camX * 0.52f,
                baseY = size.height * 0.92f,
                amp = 52f,
                topColor = lerpColor(biome.waterBottom, Color.Black, 0.18f).copy(alpha = 0.86f),
                bottomColor = lerpColor(biome.waterBottom, Color.Black, 0.42f).copy(alpha = 0.95f),
                rimColor = biome.ambientAccent.copy(alpha = 0.08f),
                seed = biome.id.hashCode().toFloat() + 29f
            )

            // Floating plankton / ash / ice motes for rich atmospheric motion
            if (graphicsQuality != "BAJA") {
                val moteColor = when (biome.id) {
                    "volcano" -> Color(0xAAFFAB40)
                    "arctic" -> Color(0xAAFFFFFF)
                    "ocean" -> Color(0xAA00E5FF)
                    "sunken" -> Color(0xAA64FFDA)
                    else -> Color(0x55E1F5FE)
                }
                for (m in 0..20) {
                    val mx = (((m * 149f - camX * 0.65f + world.worldTime * 12f) % size.width) + size.width) % size.width
                    val my = (((m * 97f - camY * 0.5f + sin(world.worldTime + m) * 18f) % size.height) + size.height) % size.height
                    if (my > waterStart + 10f) {
                        drawCircle(moteColor, radius = 1.8f + (m % 3) * 0.9f, center = Offset(mx, my))
                    }
                }
            }
        }

        // Sculpted Seabed & DENSE Biome-Specific Underwater Structures
        val floorY = GameCatalog.WORLD_HEIGHT - 55f - camY
        if (floorY < size.height + 260f) {
            // Sculpted smooth seabed dune contour with subtle sunlit caustic ripples
            val sandStep = 36
            val sandPts = (0..size.width.toInt() + sandStep step sandStep).map { x ->
                val worldSample = x + camX
                val dune = sin(worldSample * 0.0075f) * 16f + cos(worldSample * 0.019f) * 7f
                Offset(x.toFloat(), floorY + dune)
            }
            val sandCrest = smoothCurvePath(sandPts)
            val sandPath = Path().apply {
                addPath(sandCrest)
                lineTo(size.width + 40f, size.height + 200f)
                lineTo(-40f, size.height + 200f)
                close()
            }
            drawPath(
                sandPath,
                brush = Brush.verticalGradient(
                    colors = listOf(biome.sandColor, lerpColor(biome.sandColor, Color.Black, 0.28f), lerpColor(biome.sandColor, Color.Black, 0.58f)),
                    startY = floorY - 24f,
                    endY = floorY + 150f
                )
            )
            // Soft shimmering sand crest caustic highlight
            drawPath(sandCrest, color = biome.ambientAccent.copy(alpha = 0.26f), style = Stroke(width = 4.5f))
            // Subtle animated ripple lines inside sand shelf
            for (rp in 0..2) {
                val rPts = (0..size.width.toInt() + 48 step 48).map { x ->
                    val worldSample = x + camX
                    val y = floorY + 26f + rp * 24f + sin(worldSample * 0.018f + world.worldTime * 0.9f + rp) * 6f
                    Offset(x.toFloat(), y)
                }
                drawPath(smoothCurvePath(rPts), color = Color.White.copy(alpha = 0.08f - rp * 0.02f), style = Stroke(width = 2.2f))
            }

            // Abundant unique underwater structures spaced across every biome
            for (i in 0..31) {
                val wx = i * 400f + 120f
                val dx = world.signedWrapDx(camX + size.width / 2f, wx)
                val sx = dx + size.width / 2f
                if (sx !in -280f..(size.width + 280f)) continue
                val localBiome = GameCatalog.biomeAt(wx)
                val duneY = floorY + sin(wx * 0.0075f) * 16f + cos(wx * 0.019f) * 7f
                drawBiomeStructure(localBiome, sx, duneY, i, world.worldTime)
            }
        }
    }

    private fun smoothCurvePath(points: List<Offset>): Path = Path().apply {
        if (points.isEmpty()) return@apply
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = (prev.x + curr.x) * 0.5f
            val midY = (prev.y + curr.y) * 0.5f
            quadraticTo(prev.x, prev.y, midX, midY)
        }
        lineTo(points.last().x, points.last().y)
    }

    private fun DrawScope.drawParallaxRidge(
        camX: Float,
        baseY: Float,
        amp: Float,
        topColor: Color,
        bottomColor: Color,
        rimColor: Color,
        seed: Float
    ) {
        val step = 52
        val pts = (0..size.width.toInt() + step step step).map { x ->
            val wx = x + camX + seed * 41f
            val wave1 = (sin(wx * 0.0038f) * 0.5f + 0.5f) * amp * 0.65f
            val wave2 = (cos(wx * 0.0092f + seed) * 0.5f + 0.5f) * amp * 0.35f
            val detail = sin(wx * 0.021f) * 8f
            Offset(x.toFloat(), baseY - wave1 - wave2 + detail)
        }
        val crest = smoothCurvePath(pts)
        val ridgeFill = Path().apply {
            addPath(crest)
            lineTo(size.width + 60f, size.height + 40f)
            lineTo(-60f, size.height + 40f)
            close()
        }
        drawPath(
            ridgeFill,
            brush = Brush.verticalGradient(
                colors = listOf(topColor, bottomColor),
                startY = (baseY - amp).coerceAtLeast(0f),
                endY = size.height.coerceAtLeast(baseY + 1f)
            )
        )
        drawPath(crest, color = rimColor, style = Stroke(width = 3.2f))
    }

    private fun DrawScope.drawBiomeStructure(biome: BiomeSpec, sx: Float, floorY: Float, idx: Int, time: Float) {
        val kind = idx % 4
        when (biome.id) {
            "beach" -> when (kind) {
                0 -> drawShipwreck(sx, floorY)
                1 -> drawTreasureChest(sx, floorY, time)
                2 -> drawKelpForest(sx, floorY, idx, time, Color(0xFF2E7D32), Color(0xFF66BB6A))
                else -> drawAnchorAndRocks(sx, floorY)
            }
            "coral" -> when (kind) {
                0 -> drawCoralArch(sx, floorY)
                1 -> drawBrainAndBranchCoral(sx, floorY, idx)
                2 -> drawGiantClam(sx, floorY, time)
                else -> drawKelpForest(sx, floorY, idx, time, Color(0xFF00897B), Color(0xFF4DB6AC))
            }
            "city" -> when (kind) {
                0 -> drawBridgePillar(sx, floorY)
                1 -> drawSunkenCarAndSign(sx, floorY)
                2 -> drawIndustrialPipes(sx, floorY, time)
                else -> drawAnchorAndRocks(sx, floorY)
            }
            "sunken" -> when (kind) {
                0 -> drawAtlantisTemple(sx, floorY, time)
                1 -> drawBrokenColumn(sx, floorY, idx)
                2 -> drawGlowingRuneObelisk(sx, floorY, time, Color(0xFF00E5FF))
                else -> drawTreasureChest(sx, floorY, time)
            }
            "ocean" -> when (kind) {
                0 -> drawSunkenSubmarine(sx, floorY, time)
                1 -> drawBioluminescentFlora(sx, floorY, idx, time)
                2 -> drawGlowingRuneObelisk(sx, floorY, time, Color(0xFF7C4DFF))
                else -> drawAbyssRockSpire(sx, floorY)
            }
            "arctic" -> when (kind) {
                0 -> drawIceCaveArch(sx, floorY)
                1 -> drawFrozenShipwreck(sx, floorY)
                2 -> drawIceCrystalCluster(sx, floorY, time)
                else -> drawSunkenSubmarine(sx, floorY, time)
            }
            "volcano" -> when (kind) {
                0 -> drawHydrothermalVent(sx, floorY, time)
                1 -> drawObsidianSpire(sx, floorY, time)
                2 -> drawLavaFissure(sx, floorY, time)
                else -> drawObsidianArch(sx, floorY, time)
            }
            else -> when (kind) {
                0 -> drawTikiRuins(sx, floorY)
                1 -> drawCoralArch(sx, floorY)
                2 -> drawKelpForest(sx, floorY, idx, time, Color(0xFF1B5E20), Color(0xFF69F0AE))
                else -> drawTreasureChest(sx, floorY, time)
            }
        }
    }

    private fun DrawScope.drawShipwreck(sx: Float, floorY: Float) {
        rotate(degrees = -11f, pivot = Offset(sx, floorY - 30f)) {
            // Hull timbers
            val hull = Path().apply {
                moveTo(sx - 125f, floorY - 82f)
                lineTo(sx + 128f, floorY - 68f)
                quadraticTo(sx + 100f, floorY + 8f, sx + 48f, floorY + 12f)
                lineTo(sx - 92f, floorY + 10f)
                quadraticTo(sx - 128f, floorY - 18f, sx - 125f, floorY - 82f)
                close()
            }
            drawPath(hull, Brush.verticalGradient(listOf(Color(0xFF5D4037), Color(0xFF2C1914)), floorY - 82f, floorY + 12f))
            drawPath(hull, Color(0xFF1B0F0B), style = Stroke(width = 3f))
            // Portholes
            for (p in -2..2) {
                drawCircle(Color(0xFF0A1F2E), radius = 8f, center = Offset(sx + p * 36f, floorY - 40f))
                drawCircle(Color(0xFF795548), radius = 8f, center = Offset(sx + p * 36f, floorY - 40f), style = Stroke(width = 2.4f))
            }
            // Broken mast & crossbeam
            drawLine(Color(0xFF4E342E), Offset(sx - 10f, floorY - 65f), Offset(sx - 4f, floorY - 190f), strokeWidth = 10f)
            drawLine(Color(0xFF4E342E), Offset(sx - 56f, floorY - 140f), Offset(sx + 52f, floorY - 130f), strokeWidth = 6f)
        }
    }

    private fun DrawScope.drawTreasureChest(sx: Float, floorY: Float, time: Float) {
        val pulse = 0.55f + 0.45f * sin(time * 3.5f)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFD54F).copy(alpha = 0.36f * pulse), Color.Transparent), Offset(sx, floorY - 26f), 64f),
            radius = 64f, center = Offset(sx, floorY - 26f)
        )
        drawRoundRect(Color(0xFF5D4037), Offset(sx - 28f, floorY - 34f), Size(56f, 36f), CornerRadius(6f, 6f))
        drawArc(Color(0xFF6D4C41), 180f, 180f, true, Offset(sx - 28f, floorY - 48f), Size(56f, 28f))
        drawRect(Color(0xFFFFD54F), Offset(sx - 28f, floorY - 28f), Size(56f, 5f))
        drawRect(Color(0xFFFFD54F), Offset(sx - 6f, floorY - 34f), Size(12f, 16f))
        drawCircle(Color(0xFFFFEA00), radius = 3.5f, center = Offset(sx, floorY - 36f))
    }

    private fun DrawScope.drawKelpForest(sx: Float, floorY: Float, idx: Int, time: Float, dark: Color, light: Color) {
        for (k in -1..2) {
            val kx = sx + k * 24f
            val h = 115f + ((idx + k * 7).mod(3)) * 38f
            val sway = sin(time * 1.9f + idx + k) * 20f
            val strand = Path().apply {
                moveTo(kx, floorY + 8f)
                cubicTo(kx - sway * 0.4f, floorY - h * 0.35f, kx + sway, floorY - h * 0.7f, kx + sway * 1.15f, floorY - h)
            }
            drawPath(strand, dark, style = Stroke(width = 8f, cap = StrokeCap.Round))
            // Leaf blades along stalk
            for (l in 1..4) {
                val t = l / 5f
                val ly = floorY - h * t
                val lx = kx + sway * t
                val dir = if (l % 2 == 0) 1f else -1f
                drawOval(light.copy(alpha = 0.85f), Offset(lx + (if (dir > 0) 0f else -24f), ly - 6f), Size(24f, 11f))
            }
        }
    }

    private fun DrawScope.drawAnchorAndRocks(sx: Float, floorY: Float) {
        // Shaded seafloor boulders
        drawOval(Color(0xFF37474F), Offset(sx - 60f, floorY - 26f), Size(86f, 44f))
        drawOval(Color(0xFF546E7A), Offset(sx - 18f, floorY - 18f), Size(62f, 34f))
        // Iron anchor
        val ax = sx + 32f
        drawLine(Color(0xFF263238), Offset(ax, floorY - 76f), Offset(ax, floorY - 4f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(Color(0xFF263238), Offset(ax - 18f, floorY - 62f), Offset(ax + 18f, floorY - 62f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawArc(Color(0xFF263238), 10f, 160f, false, Offset(ax - 24f, floorY - 38f), Size(48f, 36f), style = Stroke(width = 6f, cap = StrokeCap.Round))
        drawCircle(Color(0xFF455A64), radius = 7f, center = Offset(ax, floorY - 82f), style = Stroke(width = 3.5f))
    }

    private fun DrawScope.drawCoralArch(sx: Float, floorY: Float) {
        val arch = Path().apply {
            moveTo(sx - 96f, floorY + 8f)
            quadraticTo(sx - 90f, floorY - 155f, sx, floorY - 160f)
            quadraticTo(sx + 90f, floorY - 155f, sx + 96f, floorY + 8f)
            lineTo(sx + 56f, floorY + 8f)
            quadraticTo(sx + 52f, floorY - 108f, sx, floorY - 112f)
            quadraticTo(sx - 52f, floorY - 108f, sx - 56f, floorY + 8f)
            close()
        }
        drawPath(arch, Brush.verticalGradient(listOf(Color(0xFFFF7043), Color(0xFFD81B60), Color(0xFF4A148C)), floorY - 160f, floorY))
        drawPath(arch, Color(0x55FFCCBC), style = Stroke(width = 2.5f))
    }

    private fun DrawScope.drawBrainAndBranchCoral(sx: Float, floorY: Float, idx: Int) {
        // Branching staghorn coral
        val col = if (idx % 2 == 0) Color(0xFFFF5252) else Color(0xFFFFAB40)
        for (b in -2..2) {
            drawLine(col, Offset(sx, floorY), Offset(sx + b * 24f, floorY - 68f + abs(b) * 14f), strokeWidth = 9f, cap = StrokeCap.Round)
            drawLine(col.copy(alpha = 0.85f), Offset(sx + b * 14f, floorY - 40f), Offset(sx + b * 32f, floorY - 78f + abs(b) * 12f), strokeWidth = 6f, cap = StrokeCap.Round)
        }
        // Ribbed dome brain coral
        drawOval(Brush.radialGradient(listOf(Color(0xFF26C6DA), Color(0xFF006064)), Offset(sx + 54f, floorY - 18f), 42f), Offset(sx + 20f, floorY - 38f), Size(68f, 46f))
    }

    private fun DrawScope.drawGiantClam(sx: Float, floorY: Float, time: Float) {
        val pulse = 0.6f + 0.4f * sin(time * 2.5f)
        drawOval(Color(0xFF6A1B9A), Offset(sx - 42f, floorY - 26f), Size(84f, 34f))
        drawArc(Color(0xFF8E24AA), 180f, 180f, true, Offset(sx - 42f, floorY - 58f), Size(84f, 46f))
        // Glowing pearl inside
        drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.35f * pulse), radius = 26f, center = Offset(sx, floorY - 26f))
        drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFE1BEE7)), Offset(sx - 3f, floorY - 29f), 11f), radius = 10f, center = Offset(sx, floorY - 26f))
    }

    private fun DrawScope.drawBridgePillar(sx: Float, floorY: Float) {
        drawRect(
            Brush.horizontalGradient(listOf(Color(0xFF37474F), Color(0xFF78909C), Color(0xFF263238)), sx - 42f, sx + 42f),
            Offset(sx - 42f, floorY - 360f), Size(84f, 370f)
        )
        // Warning stripes & barnacles
        drawRect(Color(0xFFFFB300).copy(alpha = 0.7f), Offset(sx - 42f, floorY - 96f), Size(84f, 12f))
        drawRect(Color(0xFFFFB300).copy(alpha = 0.7f), Offset(sx - 42f, floorY - 122f), Size(84f, 12f))
    }

    private fun DrawScope.drawSunkenCarAndSign(sx: Float, floorY: Float) {
        // Rusted sunken sedan silhouette
        drawRoundRect(Color(0xFF455A64), Offset(sx - 56f, floorY - 38f), Size(112f, 30f), CornerRadius(8f, 8f))
        drawRoundRect(Color(0xFF37474F), Offset(sx - 32f, floorY - 62f), Size(64f, 26f), CornerRadius(8f, 8f))
        drawRoundRect(Color(0xFF00838F).copy(alpha = 0.55f), Offset(sx - 24f, floorY - 56f), Size(22f, 16f), CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFF00838F).copy(alpha = 0.55f), Offset(sx + 2f, floorY - 56f), Size(22f, 16f), CornerRadius(3f, 3f))
        drawCircle(Color(0xFF1C242B), radius = 12f, center = Offset(sx - 34f, floorY - 8f))
        drawCircle(Color(0xFF1C242B), radius = 12f, center = Offset(sx + 34f, floorY - 8f))
    }

    private fun DrawScope.drawIndustrialPipes(sx: Float, floorY: Float, time: Float) {
        drawRect(Color(0xFF37474F), Offset(sx - 90f, floorY - 54f), Size(180f, 26f))
        drawRect(Color(0xFF607D8B), Offset(sx - 48f, floorY - 58f), Size(14f, 34f))
        drawRect(Color(0xFF607D8B), Offset(sx + 34f, floorY - 58f), Size(14f, 34f))
        // Rising bubbles from pipe seam
        for (b in 0..2) {
            val lift = ((time * 0.9f + b * 0.33f) % 1f)
            drawCircle(Color(0xAA80DEEA).copy(alpha = 1f - lift), radius = 5f + b * 2f, center = Offset(sx + 40f, floorY - 64f - lift * 120f))
        }
    }

    private fun DrawScope.drawAtlantisTemple(sx: Float, floorY: Float, time: Float) {
        // Stepped marble platform
        drawRect(Color(0xFF4F7C82), Offset(sx - 120f, floorY - 18f), Size(240f, 22f))
        // Four fluted marble columns
        for (c in listOf(-88f, -32f, 32f, 88f)) {
            drawRect(Brush.horizontalGradient(listOf(Color(0xFF689F9F), Color(0xFFA7D3D3), Color(0xFF4A7373)), sx + c - 12f, sx + c + 12f), Offset(sx + c - 12f, floorY - 155f), Size(24f, 138f))
        }
        // Triangular pediment roof
        val roof = Path().apply {
            moveTo(sx - 118f, floorY - 155f)
            lineTo(sx, floorY - 212f)
            lineTo(sx + 118f, floorY - 155f)
            close()
        }
        drawPath(roof, Color(0xFF54868A))
        drawPath(roof, Color(0xFF9ED4D6), style = Stroke(width = 3f, join = StrokeJoin.Round))
        // Glowing Atlantis crystal core
        val pulse = 0.65f + 0.35f * sin(time * 2.8f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFF00E5FF).copy(alpha = 0.6f * pulse), Color.Transparent), Offset(sx, floorY - 96f), 58f), radius = 58f, center = Offset(sx, floorY - 96f))
        val gem = Path().apply {
            moveTo(sx, floorY - 128f); lineTo(sx + 18f, floorY - 96f); lineTo(sx, floorY - 64f); lineTo(sx - 18f, floorY - 96f); close()
        }
        drawPath(gem, Color(0xFF80FFFF))
    }

    private fun DrawScope.drawBrokenColumn(sx: Float, floorY: Float, idx: Int) {
        val h = 75f + (idx % 3) * 32f
        drawRect(Brush.horizontalGradient(listOf(Color(0xFF4B6E73), Color(0xFF8FB8BD), Color(0xFF395458)), sx - 18f, sx + 18f), Offset(sx - 18f, floorY - h), Size(36f, h + 6f))
        drawRect(Color(0xFF8FB8BD), Offset(sx - 24f, floorY - 14f), Size(48f, 16f))
    }

    private fun DrawScope.drawGlowingRuneObelisk(sx: Float, floorY: Float, time: Float, glow: Color) {
        val pulse = 0.55f + 0.45f * sin(time * 3.1f)
        val obelisk = Path().apply {
            moveTo(sx - 24f, floorY + 6f)
            lineTo(sx - 16f, floorY - 148f)
            lineTo(sx, floorY - 186f)
            lineTo(sx + 16f, floorY - 148f)
            lineTo(sx + 24f, floorY + 6f)
            close()
        }
        drawPath(obelisk, Color(0xFF1F2F3E))
        drawLine(glow.copy(alpha = pulse), Offset(sx, floorY - 140f), Offset(sx, floorY - 34f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawCircle(glow.copy(alpha = 0.35f * pulse), radius = 34f, center = Offset(sx, floorY - 115f))
    }

    private fun DrawScope.drawSunkenSubmarine(sx: Float, floorY: Float, time: Float) {
        rotate(degrees = 7f, pivot = Offset(sx, floorY - 40f)) {
            drawOval(Brush.verticalGradient(listOf(Color(0xFF546E7A), Color(0xFF263238)), floorY - 82f, floorY + 2f), Offset(sx - 130f, floorY - 78f), Size(260f, 78f))
            // Conning tower
            drawRoundRect(Color(0xFF37474F), Offset(sx - 30f, floorY - 122f), Size(58f, 48f), CornerRadius(10f, 10f))
            // Glowing searchlight window
            val glow = 0.6f + 0.4f * sin(time * 4f)
            drawCircle(Color(0xFFFFD54F).copy(alpha = glow), radius = 8f, center = Offset(sx + 78f, floorY - 42f))
            for (p in -2..1) {
                drawCircle(Color(0xFF00E5FF).copy(alpha = 0.55f), radius = 7f, center = Offset(sx + p * 34f, floorY - 40f))
            }
        }
    }

    private fun DrawScope.drawBioluminescentFlora(sx: Float, floorY: Float, idx: Int, time: Float) {
        val color = when (idx % 3) {
            0 -> Color(0xFF00E5FF)
            1 -> Color(0xFFE040FB)
            else -> Color(0xFF69F0AE)
        }
        val sway = sin(time * 2.2f + idx) * 14f
        for (m in -1..1) {
            val h = 95f + (if (m == 0) 45f else 0f)
            val mx = sx + m * 28f
            drawLine(Color(0xFF263238), Offset(mx, floorY + 6f), Offset(mx + sway, floorY - h), strokeWidth = 7f, cap = StrokeCap.Round)
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.55f), Color.Transparent), Offset(mx + sway, floorY - h), 40f), radius = 40f, center = Offset(mx + sway, floorY - h))
            drawOval(color, Offset(mx + sway - 18f, floorY - h - 10f), Size(36f, 20f))
        }
    }

    private fun DrawScope.drawAbyssRockSpire(sx: Float, floorY: Float) {
        val spire = Path().apply {
            moveTo(sx - 56f, floorY + 12f)
            lineTo(sx - 18f, floorY - 178f)
            lineTo(sx + 10f, floorY - 135f)
            lineTo(sx + 48f, floorY + 12f)
            close()
        }
        drawPath(spire, Brush.verticalGradient(listOf(Color(0xFF283593), Color(0xFF0D1424)), floorY - 178f, floorY))
    }

    private fun DrawScope.drawIceCaveArch(sx: Float, floorY: Float) {
        val arch = Path().apply {
            moveTo(sx - 115f, floorY + 10f)
            lineTo(sx - 85f, floorY - 135f)
            lineTo(sx, floorY - 185f)
            lineTo(sx + 85f, floorY - 130f)
            lineTo(sx + 115f, floorY + 10f)
            lineTo(sx + 68f, floorY + 10f)
            lineTo(sx + 50f, floorY - 92f)
            lineTo(sx, floorY - 122f)
            lineTo(sx - 52f, floorY - 90f)
            lineTo(sx - 68f, floorY + 10f)
            close()
        }
        drawPath(arch, Brush.verticalGradient(listOf(Color(0xFFE0F7FA), Color(0xFF4FC3F7), Color(0xFF0277BD)), floorY - 185f, floorY))
    }

    private fun DrawScope.drawFrozenShipwreck(sx: Float, floorY: Float) {
        drawShipwreck(sx, floorY)
        // Frost snow caps
        drawOval(Color(0xDDFFFFFF), Offset(sx - 92f, floorY - 82f), Size(184f, 22f))
    }

    private fun DrawScope.drawIceCrystalCluster(sx: Float, floorY: Float, time: Float) {
        val pulse = 0.6f + 0.4f * sin(time * 2.4f)
        for (c in listOf(-28f to 96f, 0f to 148f, 26f to 108f)) {
            val crystal = Path().apply {
                moveTo(sx + c.first - 14f, floorY + 6f)
                lineTo(sx + c.first - 6f, floorY - c.second)
                lineTo(sx + c.first, floorY - c.second - 22f)
                lineTo(sx + c.first + 12f, floorY - c.second + 6f)
                lineTo(sx + c.first + 16f, floorY + 6f)
                close()
            }
            drawPath(crystal, Brush.verticalGradient(listOf(Color(0xFFE0FFFF).copy(alpha = 0.9f), Color(0xFF00B8D4)), floorY - c.second, floorY))
        }
        drawCircle(Color(0xFF80FFFF).copy(alpha = 0.25f * pulse), radius = 58f, center = Offset(sx, floorY - 90f))
    }

    private fun DrawScope.drawHydrothermalVent(sx: Float, floorY: Float, time: Float) {
        val vent = Path().apply {
            moveTo(sx - 44f, floorY + 10f)
            lineTo(sx - 18f, floorY - 118f)
            lineTo(sx + 18f, floorY - 118f)
            lineTo(sx + 44f, floorY + 10f)
            close()
        }
        drawPath(vent, Color(0xFF211311))
        drawOval(Color(0xFFFF5722), Offset(sx - 18f, floorY - 124f), Size(36f, 12f))
        // Rising fiery smoke plumes
        for (p in 0..3) {
            val lift = ((time * 0.7f + p * 0.25f) % 1f)
            drawCircle(
                color = lerpColor(Color(0xAAFF5722), Color(0x331A0B0A), lift),
                radius = 14f + lift * 30f,
                center = Offset(sx + sin(time * 2f + p) * 12f, floorY - 126f - lift * 165f)
            )
        }
    }

    private fun DrawScope.drawObsidianSpire(sx: Float, floorY: Float, time: Float) {
        val spire = Path().apply {
            moveTo(sx - 48f, floorY + 12f)
            lineTo(sx - 8f, floorY - 186f)
            lineTo(sx + 46f, floorY + 12f)
            close()
        }
        drawPath(spire, Color(0xFF1A0D0C))
        val pulse = 0.65f + 0.35f * sin(time * 3.8f)
        drawLine(Color(0xFFFF3D00).copy(alpha = pulse), Offset(sx - 4f, floorY - 165f), Offset(sx - 20f, floorY - 10f), strokeWidth = 4f)
        drawLine(Color(0xFFFFEA00).copy(alpha = pulse), Offset(sx - 4f, floorY - 165f), Offset(sx - 20f, floorY - 10f), strokeWidth = 1.6f)
    }

    private fun DrawScope.drawLavaFissure(sx: Float, floorY: Float, time: Float) {
        val pulse = 0.65f + 0.35f * sin(time * 4.5f)
        drawOval(Color(0xFFFF3D00).copy(alpha = 0.45f * pulse), Offset(sx - 80f, floorY - 18f), Size(160f, 34f))
        drawOval(Color(0xFFFFEA00).copy(alpha = 0.8f * pulse), Offset(sx - 48f, floorY - 8f), Size(96f, 16f))
    }

    private fun DrawScope.drawObsidianArch(sx: Float, floorY: Float, time: Float) {
        val arch = Path().apply {
            moveTo(sx - 102f, floorY + 10f)
            quadraticTo(sx, floorY - 190f, sx + 102f, floorY + 10f)
            lineTo(sx + 58f, floorY + 10f)
            quadraticTo(sx, floorY - 122f, sx - 58f, floorY + 10f)
            close()
        }
        drawPath(arch, Color(0xFF21100E))
        drawPath(arch, Color(0xFFFF6D00).copy(alpha = 0.45f + 0.25f * sin(time * 3f)), style = Stroke(width = 3f))
    }

    private fun DrawScope.drawTikiRuins(sx: Float, floorY: Float) {
        drawRoundRect(Color(0xFF5D4037), Offset(sx - 28f, floorY - 118f), Size(56f, 124f), CornerRadius(12f, 12f))
        drawOval(Color(0xFF00E676), Offset(sx - 18f, floorY - 94f), Size(14f, 10f))
        drawOval(Color(0xFF00E676), Offset(sx + 4f, floorY - 94f), Size(14f, 10f))
        drawRect(Color(0xFF3E2723), Offset(sx - 18f, floorY - 58f), Size(36f, 14f))
        drawLine(Color(0xFF2E7D32), Offset(sx - 30f, floorY - 118f), Offset(sx + 30f, floorY - 118f), strokeWidth = 10f, cap = StrokeCap.Round)
    }

    private fun lerpColor(a: Color, b: Color, t: Float): Color {
        val k = t.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * k,
            green = a.green + (b.green - a.green) * k,
            blue = a.blue + (b.blue - a.blue) * k,
            alpha = a.alpha + (b.alpha - a.alpha) * k
        )
    }
}
