package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object OceanEvolutionRenderer {

    private fun skyTintColor(phase: TimeOfDayPhase, dayProgress: Float): Color = when (phase) {
        TimeOfDayPhase.DAWN -> Color(0xFFFF8A65).copy(alpha = 0.24f)
        TimeOfDayPhase.DAY -> Color(0xFF4FC3F7).copy(alpha = 0.05f)
        TimeOfDayPhase.DUSK -> Color(0xFFFF7043).copy(alpha = 0.28f)
        TimeOfDayPhase.NIGHT -> Color(0xFF06102A).copy(alpha = 0.44f + sin(dayProgress * PI.toFloat()) * 0.08f)
    }

    /**
     * Drawn right AFTER the HD biome panorama and BEFORE sharks/prey.
     * Adds realistic day/night sky lighting, drifting clouds, sun/moon reflection,
     * animated surface waves, volumetric god rays, refraction caustics, and depth haze.
     */
    fun DrawScope.drawAtmosphereBack(
        env: OceanEnvironmentEngine,
        camX: Float,
        camY: Float,
        surfaceScreenY: Float,
        time: Float,
        zoom: Float
    ) {
        val w = size.width
        val h = size.height
        val safeSurf = surfaceScreenY.coerceIn(-h * 0.3f, h * 0.85f)
        val cfg = env.config
        val quality = cfg.graphicsQuality

        // 1. Dynamic Sky tint & clouds + Sun/Moon above water surface
        if (safeSurf > 0f) {
            val skyTint = skyTintColor(env.timeOfDay, env.dayProgress)
            drawRect(skyTint, Offset.Zero, Size(w, safeSurf))

            // Celestial body (sun or moon)
            if (cfg.enableDayNight) {
                val isNight = env.timeOfDay == TimeOfDayPhase.NIGHT
                val arcX = w * (0.14f + env.dayProgress * 0.72f)
                val arcY = (safeSurf * 0.38f) - sin(env.dayProgress * PI.toFloat()) * safeSurf * 0.22f
                val bodyColor = when (env.timeOfDay) {
                    TimeOfDayPhase.DAWN -> Color(0xFFFFCC80)
                    TimeOfDayPhase.DAY -> Color(0xFFFFF59D)
                    TimeOfDayPhase.DUSK -> Color(0xFFFFAB91)
                    TimeOfDayPhase.NIGHT -> Color(0xFFE1F5FE)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(bodyColor.copy(alpha = if (isNight) 0.55f else 0.72f), bodyColor.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(arcX, arcY),
                        radius = if (isNight) 84f else 128f
                    ),
                    radius = if (isNight) 84f else 128f,
                    center = Offset(arcX, arcY)
                )
                drawCircle(bodyColor, radius = if (isNight) 18f else 22f, center = Offset(arcX, arcY))

                // Night stars
                if (isNight) {
                    for (s in 0..18) {
                        val sx = ((s * 97f + camX * 0.04f) % w + w) % w
                        val sy = (s * 43f) % (safeSurf * 0.85f).coerceAtLeast(10f)
                        val tw = 0.45f + sin(time * 2.5f + s) * 0.35f
                        drawCircle(Color.White.copy(alpha = tw * 0.75f), 1.6f + (s % 2), Offset(sx, sy))
                    }
                }
            }

            // Layered drifting realistic clouds
            val cloudCount = if (quality == "BAJA") 3 else if (quality == "MEDIA") 5 else 7
            val cloudAlpha = when (env.weather) {
                WeatherType.STORM -> 0.46f
                WeatherType.RAIN -> 0.38f
                WeatherType.FOG -> 0.32f
                WeatherType.CLEAR -> 0.22f
            }
            val cloudColor = when (env.timeOfDay) {
                TimeOfDayPhase.NIGHT -> Color(0xFF455A64)
                TimeOfDayPhase.DUSK -> Color(0xFFFFAB91)
                TimeOfDayPhase.DAWN -> Color(0xFFFFCCBC)
                TimeOfDayPhase.DAY -> if (env.weather == WeatherType.STORM) Color(0xFF546E7A) else Color(0xFFFFFFFF)
            }
            for (c in 0 until cloudCount) {
                val base = ((c * (w / cloudCount) * 1.18f + time * (10f + c % 3 * 5f) - camX * 0.06f) % (w + 260f) + (w + 260f)) % (w + 260f) - 130f
                val cy = safeSurf * (0.18f + (c % 3) * 0.16f)
                val cw = 110f + (c % 4) * 38f
                val ch = 26f + (c % 3) * 10f
                drawOval(cloudColor.copy(alpha = cloudAlpha), Offset(base, cy), Size(cw, ch))
                drawOval(cloudColor.copy(alpha = cloudAlpha * 0.85f), Offset(base + cw * 0.22f, cy - ch * 0.42f), Size(cw * 0.56f, ch * 1.05f))
                drawOval(cloudColor.copy(alpha = cloudAlpha * 0.65f), Offset(base + cw * 0.48f, cy - ch * 0.22f), Size(cw * 0.44f, ch * 0.88f))
            }
        }

        // 2. Underwater Depth Darkening & Day/Night Ambient Water Tint
        val depthTop = safeSurf.coerceAtLeast(0f)
        val ambientWaterTint = when (env.timeOfDay) {
            TimeOfDayPhase.NIGHT -> Color(0xFF010818).copy(alpha = 0.34f)
            TimeOfDayPhase.DUSK -> Color(0xFF1A0F28).copy(alpha = 0.16f)
            TimeOfDayPhase.DAWN -> Color(0xFF0E2A3A).copy(alpha = 0.10f)
            TimeOfDayPhase.DAY -> Color(0xFF002D47).copy(alpha = 0.04f)
        }
        drawRect(ambientWaterTint, Offset(0f, depthTop), Size(w, h - depthTop))

        // Depth darkening gradient for realism (farther down looks deeper & richer)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x0A00E5FF),
                    Color.Transparent,
                    Color(0x45010E1F),
                    Color(0x88000814)
                ),
                startY = depthTop,
                endY = h
            ),
            topLeft = Offset(0f, depthTop),
            size = Size(w, (h - depthTop).coerceAtLeast(0f))
        )

        // 3. Volumetric God Rays & Underwater Refraction Caustics
        if (cfg.enableVolumetricRays && quality != "BAJA") {
            val rayCount = if (quality == "MEDIA") 4 else 6
            val rayColor = when (env.timeOfDay) {
                TimeOfDayPhase.DAWN -> Color(0xFFFFD180)
                TimeOfDayPhase.DUSK -> Color(0xFFFF9E80)
                TimeOfDayPhase.NIGHT -> Color(0xFF64B5F6)
                TimeOfDayPhase.DAY -> Color(0xFF84FFFF)
            }
            val rayIntensity = (if (env.timeOfDay == TimeOfDayPhase.NIGHT) 0.055f else 0.12f) *
                (1f - env.weatherIntensity * 0.6f)
            for (r in 0 until rayCount) {
                val baseX = ((r * (w / rayCount) * 1.12f - camX * 0.22f) % (w + 220f) + (w + 220f)) % (w + 220f) - 110f
                val sway = sin(time * 0.75f + r * 1.3f) * 34f
                val topW = 28f + (r % 3) * 16f
                val botW = topW * 3.1f
                val rayPath = Path().apply {
                    moveTo(baseX, depthTop)
                    lineTo(baseX + topW, depthTop)
                    lineTo(baseX + topW + botW * 0.75f + sway, h)
                    lineTo(baseX - botW * 0.25f + sway, h)
                    close()
                }
                drawPath(
                    path = rayPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(rayColor.copy(alpha = rayIntensity), rayColor.copy(alpha = rayIntensity * 0.28f), Color.Transparent),
                        startY = depthTop,
                        endY = h
                    ),
                    blendMode = BlendMode.Screen
                )
            }

            // Shimmering subsurface refraction ripples (caustic arcs near top water layer)
            val shimmerBands = if (quality == "MEDIA") 3 else 5
            for (b in 0 until shimmerBands) {
                val by = depthTop + 18f + b * 24f
                if (by > h) break
                val bandAlpha = (0.14f - b * 0.022f).coerceAtLeast(0.02f) * (1f - env.weatherIntensity * 0.35f)
                val bandPath = Path()
                var started = false
                var sx = 0f
                while (sx <= w + 40f) {
                    val wy = by + sin((sx + camX * 0.6f) * 0.014f + time * (1.6f + b * 0.2f) + b) * (4f + b * 1.4f)
                    if (!started) { bandPath.moveTo(sx, wy); started = true } else bandPath.lineTo(sx, wy)
                    sx += 44f
                }
                drawPath(
                    path = bandPath,
                    color = rayColor.copy(alpha = bandAlpha),
                    style = Stroke(width = 2.2f + (shimmerBands - b) * 0.5f, cap = StrokeCap.Round),
                    blendMode = BlendMode.Screen
                )
            }
        }

        // 4. Natural animated ocean surface wave crest + sky reflection shimmer
        if (safeSurf > -24f && safeSurf < h + 24f) {
            val wavePath = Path()
            val foamPath = Path()
            val amp = 5f + env.weatherIntensity * 9f
            var x = 0f
            var first = true
            while (x <= w + 24f) {
                val wy = safeSurf +
                    sin((x + camX * 0.92f) * 0.018f + time * 2.4f) * amp +
                    cos((x + camX * 0.62f) * 0.033f - time * 1.7f) * (amp * 0.45f)
                if (first) {
                    wavePath.moveTo(x, wy)
                    foamPath.moveTo(x, wy)
                    first = false
                } else {
                    wavePath.lineTo(x, wy)
                    foamPath.lineTo(x, wy)
                }
                x += 20f
            }
            wavePath.lineTo(w + 24f, safeSurf + 34f)
            wavePath.lineTo(0f, safeSurf + 34f)
            wavePath.close()

            val reflColor = when (env.timeOfDay) {
                TimeOfDayPhase.DAWN -> Color(0xFFFFCC80)
                TimeOfDayPhase.DUSK -> Color(0xFFFFAB91)
                TimeOfDayPhase.NIGHT -> Color(0xFF80D8FF)
                TimeOfDayPhase.DAY -> Color(0xFFB3E5FC)
            }
            drawPath(
                path = wavePath,
                brush = Brush.verticalGradient(
                    listOf(reflColor.copy(alpha = 0.28f), Color.Transparent),
                    startY = safeSurf - 10f,
                    endY = safeSurf + 34f
                ),
                blendMode = BlendMode.Screen
            )
            drawPath(
                path = foamPath,
                color = Color.White.copy(alpha = 0.56f),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
            drawPath(
                path = foamPath,
                color = reflColor.copy(alpha = 0.40f),
                style = Stroke(width = 7.5f, cap = StrokeCap.Round),
                blendMode = BlendMode.Screen
            )
        }

        // 5. Swaying seabed kelp, coral fans & bioluminescent anemones
        if (cfg.enableEvents || quality != "BAJA") {
            val floorScreenY = (1400f - camY) * zoom
            if (floorScreenY > -120f && floorScreenY < h + 220f) {
                for (p in env.plants) {
                    val px = (p.x - camX) * zoom
                    if (px < -120f || px > w + 120f) continue
                    val ph = p.height * zoom
                    val sway = sin(time * 1.4f + p.phaseOffset) * 16f * zoom
                    when (p.kind) {
                        0 -> { // Kelp stalks
                            for (b in 0 until p.blades) {
                                val ox = (b - p.blades / 2f) * 9f * zoom
                                val bh = ph * (0.72f + (b % 2) * 0.24f)
                                val path = Path().apply {
                                    moveTo(px + ox, floorScreenY)
                                    quadraticTo(px + ox + sway * 0.55f, floorScreenY - bh * 0.52f, px + ox + sway, floorScreenY - bh)
                                }
                                drawPath(
                                    path,
                                    color = p.color.copy(alpha = 0.72f),
                                    style = Stroke(width = (5.5f * zoom).coerceAtLeast(2.5f), cap = StrokeCap.Round)
                                )
                            }
                        }
                        1 -> { // Coral fan branches
                            for (b in 0..3) {
                                val ang = -PI.toFloat() * 0.75f + b * (PI.toFloat() * 0.17f) + sin(time + p.phaseOffset) * 0.05f
                                val ex = px + cos(ang) * ph * 0.85f
                                val ey = floorScreenY + sin(ang) * ph * 0.85f
                                drawLine(
                                    color = p.color.copy(alpha = 0.76f),
                                    start = Offset(px, floorScreenY),
                                    end = Offset(ex, ey),
                                    strokeWidth = (4.5f * zoom).coerceAtLeast(2f),
                                    cap = StrokeCap.Round
                                )
                                drawCircle(p.color.copy(alpha = 0.82f), 4f * zoom, Offset(ex, ey))
                            }
                        }
                        else -> { // Glowing anemone
                            val pulse = 0.72f + sin(time * 2.6f + p.phaseOffset) * 0.28f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(p.color.copy(alpha = 0.34f * pulse), Color.Transparent),
                                    center = Offset(px, floorScreenY - ph * 0.3f),
                                    radius = ph * 0.7f
                                ),
                                radius = ph * 0.7f,
                                center = Offset(px, floorScreenY - ph * 0.3f)
                            )
                            for (t in 0..4) {
                                val tx = px + (t - 2) * 8f * zoom + sway * 0.35f
                                val ty = floorScreenY - ph * (0.48f + (t % 2) * 0.18f)
                                drawLine(p.color.copy(alpha = 0.9f), Offset(px + (t - 2) * 4f * zoom, floorScreenY), Offset(tx, ty), strokeWidth = 3f * zoom, cap = StrokeCap.Round)
                                drawCircle(Color.White.copy(alpha = 0.8f * pulse), 2.8f * zoom, Offset(tx, ty))
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Drawn right AFTER atmosphere back and BEFORE sharks so currents, whirlpools,
     * volcanoes, caves, bubble geysers, destructible props & shadows feel integrated.
     */
    fun DrawScope.drawEnvironmentEvents(
        env: OceanEnvironmentEngine,
        camX: Float,
        camY: Float,
        zoom: Float,
        time: Float
    ) {
        if (!env.config.enableEvents) return
        val w = size.width
        val h = size.height

        // 1. Marine Currents (translucent animated flow ribbons + chevrons)
        for (c in env.currents) {
            val sx = (c.x - camX) * zoom
            val sy = (c.y - camY) * zoom
            val sw = c.width * zoom
            val sh = c.height * zoom
            if (sx + sw < -60f || sx - sw > w + 60f || sy + sh < -60f || sy - sh > h + 60f) continue
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0x2800E5FF), Color(0x4080F8FF), Color(0x2800E5FF), Color.Transparent),
                    startX = sx - sw * 0.5f,
                    endX = sx + sw * 0.5f
                ),
                topLeft = Offset(sx - sw * 0.5f, sy - sh * 0.5f),
                size = Size(sw, sh),
                cornerRadius = CornerRadius(sh * 0.5f)
            )
            // Moving streamline streaks
            val streakCount = 4
            for (s in 0 until streakCount) {
                val frac = ((time * 0.9f + s.toFloat() / streakCount) % 1f)
                val lx = if (c.dirX >= 0f) (sx - sw * 0.45f) + frac * sw * 0.9f else (sx + sw * 0.45f) - frac * sw * 0.9f
                val ly = sy + (s - 1.5f) * (sh * 0.22f)
                val arrow = if (c.dirX >= 0f) 1f else -1f
                drawLine(Color(0xBB84FFFF), Offset(lx - 18f * arrow * zoom, ly), Offset(lx + 10f * arrow * zoom, ly), strokeWidth = 2.4f * zoom, cap = StrokeCap.Round)
                drawLine(Color(0xDDFFFFFF), Offset(lx + 4f * arrow * zoom, ly - 5f * zoom), Offset(lx + 10f * arrow * zoom, ly), strokeWidth = 2.2f * zoom, cap = StrokeCap.Round)
                drawLine(Color(0xDDFFFFFF), Offset(lx + 4f * arrow * zoom, ly + 5f * zoom), Offset(lx + 10f * arrow * zoom, ly), strokeWidth = 2.2f * zoom, cap = StrokeCap.Round)
            }
        }

        // 2. Whirlpools (swirling abyssal vortex rings)
        for (wp in env.whirlpools) {
            val sx = (wp.x - camX) * zoom
            val sy = (wp.y - camY) * zoom
            val r = wp.radius * zoom
            if (sx + r < -60f || sx - r > w + 60f || sy + r < -60f || sy - r > h + 60f) continue
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xAA02091E), Color(0x552979FF), Color(0x2200E5FF), Color.Transparent),
                    center = Offset(sx, sy),
                    radius = r
                ),
                radius = r,
                center = Offset(sx, sy)
            )
            for (ring in 0..3) {
                val rr = r * (0.28f + ring * 0.19f)
                val startAng = (wp.phase * 57f * (if (ring % 2 == 0) 1f else -0.8f) + ring * 70f) % 360f
                drawArc(
                    color = if (ring % 2 == 0) Color(0xAA80D8FF) else Color(0x887C4DFF),
                    startAngle = startAng,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(sx - rr, sy - rr),
                    size = Size(rr * 2f, rr * 2f),
                    style = Stroke(width = (3.6f - ring * 0.5f) * zoom, cap = StrokeCap.Round)
                )
            }
        }

        // 3. Bubble Geysers (ascending glowing vents)
        for (g in env.geysers) {
            val sx = (g.x - camX) * zoom
            val baseY = (g.y - camY) * zoom
            val gh = g.height * zoom
            val gw = g.width * zoom
            if (sx + gw < -50f || sx - gw > w + 50f) continue
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0x2280F8FF), Color(0x4400E5FF)),
                    startY = baseY - gh,
                    endY = baseY
                ),
                topLeft = Offset(sx - gw * 0.45f, baseY - gh),
                size = Size(gw * 0.9f, gh)
            )
            for (b in 0..7) {
                val frac = ((time * (0.75f + (b % 3) * 0.22f) + b * 0.13f + g.phase) % 1f)
                val bx = sx + sin(frac * 9f + b) * gw * 0.28f
                val by = baseY - frac * gh
                val br = (3f + (1f - frac) * 5f) * zoom
                drawCircle(Color(0x99E1F5FE), br, Offset(bx, by), style = Stroke(width = 1.6f * zoom))
                drawCircle(Color(0x55FFFFFF), br * 0.35f, Offset(bx - br * 0.3f, by - br * 0.3f))
            }
            // Rocky vent base
            drawOval(Color(0xFF1D3547), Offset(sx - gw * 0.55f, baseY - 12f * zoom), Size(gw * 1.1f, 22f * zoom))
        }

        // 4. Secret Treasure Caves with rising bubbles & glowing chest
        for (cave in env.caves) {
            val sx = (cave.x - camX) * zoom
            val sy = (cave.y - camY) * zoom
            val r = cave.radius * zoom
            if (sx + r * 1.4f < -60f || sx - r * 1.4f > w + 60f) continue
            // Outer rocky arch
            drawArc(
                color = Color(0xFF1B2B3A),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(sx - r * 1.12f, sy - r * 0.95f),
                size = Size(r * 2.24f, r * 1.9f)
            )
            drawArc(
                color = Color(0xFF0A1420),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(sx - r * 0.72f, sy - r * 0.62f),
                size = Size(r * 1.44f, r * 1.24f)
            )
            if (!cave.looted) {
                val glowPulse = 0.72f + sin(time * 3.4f + cave.id) * 0.25f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFFD54F).copy(alpha = 0.58f * glowPulse), Color.Transparent),
                        center = Offset(sx, sy - 6f * zoom),
                        radius = r * 0.75f
                    ),
                    radius = r * 0.75f,
                    center = Offset(sx, sy - 6f * zoom)
                )
                // Treasure chest icon
                drawRoundRect(Color(0xFF8D5524), Offset(sx - 18f * zoom, sy - 18f * zoom), Size(36f * zoom, 22f * zoom), CornerRadius(4f * zoom))
                drawRoundRect(Color(0xFFFFD54F), Offset(sx - 18f * zoom, sy - 10f * zoom), Size(36f * zoom, 5f * zoom), CornerRadius(2f * zoom))
                drawCircle(Color(0xFFFFF59D), 3.6f * zoom, Offset(sx, sy - 7.5f * zoom))
            }
            // Bubbles rising from cave entrance
            for (b in 0..3) {
                val frac = ((time * 0.55f + b * 0.25f + cave.id) % 1f)
                val bx = sx + sin(frac * 6f + b) * 20f * zoom
                val by = sy - 18f * zoom - frac * 110f * zoom
                drawCircle(Color(0x8884FFFF), (2.5f + b * 0.9f) * zoom, Offset(bx, by), style = Stroke(width = 1.4f))
            }
        }

        // 5. Erupting Submarine Volcanoes
        for (v in env.volcanoes) {
            val sx = (v.x - camX) * zoom
            val sy = (v.y - camY) * zoom
            val bw = v.baseWidth * zoom
            if (sx + bw < -80f || sx - bw > w + 80f) continue
            // Volcano cone
            val cone = Path().apply {
                moveTo(sx - bw * 0.55f, sy + 20f * zoom)
                lineTo(sx - bw * 0.16f, sy - bw * 0.42f)
                lineTo(sx + bw * 0.16f, sy - bw * 0.42f)
                lineTo(sx + bw * 0.55f, sy + 20f * zoom)
                close()
            }
            drawPath(cone, brush = Brush.verticalGradient(listOf(Color(0xFF4E261E), Color(0xFF1E1314))))
            // Glowing magma mouth
            val craterY = sy - bw * 0.42f
            drawOval(Color(0xFFFF5722), Offset(sx - bw * 0.18f, craterY - 8f * zoom), Size(bw * 0.36f, 16f * zoom))
            val ph = v.plumeHeight * zoom
            if (ph > 25f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xCCFF6D00), Color(0x55FF1744), Color.Transparent),
                        center = Offset(sx, craterY - ph * 0.32f),
                        radius = ph * 0.55f
                    ),
                    radius = ph * 0.55f,
                    center = Offset(sx, craterY - ph * 0.32f)
                )
                val emberCount = if (v.erupting) 12 else 4
                for (e in 0 until emberCount) {
                    val frac = ((time * (if (v.erupting) 1.35f else 0.55f) + e * 0.09f) % 1f)
                    val ex = sx + sin(frac * 10f + e * 1.9f) * (24f + frac * 42f) * zoom
                    val ey = craterY - frac * ph
                    val ec = if (e % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFF3D00)
                    drawCircle(ec.copy(alpha = 1f - frac * 0.8f), (4.5f + (1f - frac) * 4f) * zoom, Offset(ex, ey))
                }
            }
        }

        // 6. Destructible Barrels, Supply Crates & Coral Urns
        for (p in env.props) {
            if (!p.alive) continue
            val sx = (p.x - camX) * zoom
            val sy = (p.y + sin(time * 2.1f + p.bobOffset) * 5f - camY) * zoom
            val r = p.radius * zoom
            if (sx + r < -40f || sx - r > w + 40f || sy + r < -40f || sy - r > h + 40f) continue
            // Dynamic soft shadow under prop
            drawOval(Color(0x36000000), Offset(sx - r * 0.9f, sy + r * 0.85f), Size(r * 1.8f, r * 0.45f))
            val flash = p.hitFlash > 0.1f
            when (p.kind) {
                0 -> { // Barrel
                    val body = if (flash) Color.White else Color(0xFF8D5524)
                    drawRoundRect(body, Offset(sx - r * 0.72f, sy - r * 0.85f), Size(r * 1.44f, r * 1.7f), CornerRadius(6f * zoom))
                    drawRect(Color(0xFF37474F), Offset(sx - r * 0.74f, sy - r * 0.45f), Size(r * 1.48f, 4f * zoom))
                    drawRect(Color(0xFF37474F), Offset(sx - r * 0.74f, sy + r * 0.35f), Size(r * 1.48f, 4f * zoom))
                }
                1 -> { // Golden Supply Crate
                    val body = if (flash) Color.White else Color(0xFF5D4037)
                    drawRoundRect(body, Offset(sx - r * 0.86f, sy - r * 0.86f), Size(r * 1.72f, r * 1.72f), CornerRadius(4f * zoom))
                    drawRoundRect(Color(0xFFFFCA28), Offset(sx - r * 0.86f, sy - r * 0.86f), Size(r * 1.72f, r * 1.72f), CornerRadius(4f * zoom), style = Stroke(width = 2.6f * zoom))
                    drawLine(Color(0xFFFFCA28), Offset(sx - r * 0.65f, sy - r * 0.65f), Offset(sx + r * 0.65f, sy + r * 0.65f), strokeWidth = 2.4f * zoom)
                }
                else -> { // Glowing Coral Urn
                    val body = if (flash) Color.White else Color(0xFF00838F)
                    drawOval(body, Offset(sx - r * 0.68f, sy - r * 0.85f), Size(r * 1.36f, r * 1.7f))
                    drawOval(Color(0xFF84FFFF), Offset(sx - r * 0.42f, sy - r * 0.92f), Size(r * 0.84f, r * 0.3f))
                }
            }
            if (p.hp < p.maxHp) {
                val ratio = (p.hp / p.maxHp).coerceIn(0f, 1f)
                drawRect(Color(0xAA000000), Offset(sx - r, sy - r - 9f * zoom), Size(r * 2f, 4.5f * zoom))
                drawRect(Color(0xFFFFD54F), Offset(sx - r, sy - r - 9f * zoom), Size(r * 2f * ratio, 4.5f * zoom))
            }
        }

        // 7. Bioluminescent Jellyfish Hazards
        for (j in env.jellyfish) {
            val sx = (j.x - camX) * zoom
            val sy = (j.y - camY) * zoom
            val r = j.radius * zoom
            if (sx + r * 2f < -40f || sx - r * 2f > w + 40f || sy + r * 2f < -40f || sy - r * 2f > h + 40f) continue
            val pulse = 0.88f + sin(j.phase * 2.1f) * 0.14f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(j.color.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(sx, sy),
                    radius = r * 2.0f
                ),
                radius = r * 2.0f,
                center = Offset(sx, sy)
            )
            // Tentacles
            for (t in 0..4) {
                val tx = sx + (t - 2) * r * 0.34f
                val sway = sin(j.phase * 2.4f + t * 0.9f) * r * 0.45f
                val tent = Path().apply {
                    moveTo(tx, sy + r * 0.15f)
                    quadraticTo(tx + sway * 0.6f, sy + r * 1.1f, tx - sway * 0.4f, sy + r * 1.95f)
                }
                drawPath(tent, color = j.color.copy(alpha = 0.72f), style = Stroke(width = 2f * zoom, cap = StrokeCap.Round))
            }
            // Translucent pulsing bell
            drawArc(
                color = j.color.copy(alpha = 0.85f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(sx - r * pulse, sy - r * 0.75f),
                size = Size(r * 2f * pulse, r * 1.5f)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.6f),
                startAngle = 200f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(sx - r * 0.72f * pulse, sy - r * 0.56f),
                size = Size(r * 1.44f * pulse, r * 0.9f),
                style = Stroke(width = 1.6f * zoom, cap = StrokeCap.Round)
            )
        }

        // 8. Debris burst particles (barrels, chests, jellyfish sparks)
        for (d in env.debris) {
            val sx = (d.x - camX) * zoom
            val sy = (d.y - camY) * zoom
            val a = (d.life / d.maxLife).coerceIn(0f, 1f)
            drawCircle(d.color.copy(alpha = a), d.size * zoom * a, Offset(sx, sy))
        }
    }

    /**
     * Drawn AFTER sharks and prey.
     * Adds floating marine dust/micro-bubbles, fog mist, rain streaks, lightning flash,
     * and the dramatic Megalodón Antiguo entrance shockwave.
     */
    fun DrawScope.drawAtmosphereFront(
        env: OceanEnvironmentEngine,
        surfaceScreenY: Float,
        time: Float
    ) {
        val w = size.width
        val h = size.height
        val cfg = env.config
        val quality = cfg.graphicsQuality

        // Floating marine plankton, dust & micro-bubbles
        if (cfg.enableParticles) {
            val limit = if (quality == "BAJA") 18 else if (quality == "MEDIA") 38 else env.dust.size
            for (i in 0 until limit) {
                val p = env.dust[i]
                val px = p.x * w
                val py = p.y * h
                if (py < surfaceScreenY) continue
                if (p.isBubble) {
                    drawCircle(Color(0xFFE1F5FE).copy(alpha = p.alpha), p.size, Offset(px, py), style = Stroke(width = 1.2f))
                    drawCircle(Color.White.copy(alpha = p.alpha * 0.8f), p.size * 0.32f, Offset(px - p.size * 0.25f, py - p.size * 0.25f))
                } else {
                    drawCircle(Color(0xFFB3E5FC).copy(alpha = p.alpha * (0.7f + sin(time * 2f + i) * 0.3f)), p.size, Offset(px, py))
                }
            }
        }

        // Fog mist haze & underwater storm dimming
        if (cfg.enableWeather && env.weatherIntensity > 0.02f) {
            val fogColor = when (env.weather) {
                WeatherType.FOG -> Color(0xFFB0BEC5).copy(alpha = env.weatherIntensity * 0.24f)
                WeatherType.RAIN -> Color(0xFF102A43).copy(alpha = env.weatherIntensity * 0.16f)
                WeatherType.STORM -> Color(0xFF061124).copy(alpha = env.weatherIntensity * 0.28f)
                WeatherType.CLEAR -> Color.Transparent
            }
            if (fogColor.alpha > 0.01f) {
                drawRect(fogColor, Offset.Zero, Size(w, h))
            }

            // Rain drops above surface + slight streaks near top water
            if (env.weather == WeatherType.RAIN || env.weather == WeatherType.STORM) {
                val rLimit = if (quality == "BAJA") 20 else if (quality == "MEDIA") 40 else env.rainDrops.size
                val rColor = Color(0xFFCFD8DC).copy(alpha = if (env.weather == WeatherType.STORM) 0.45f else 0.30f)
                for (i in 0 until rLimit) {
                    val r = env.rainDrops[i]
                    val rx = r.x * w
                    val ry = r.y * h
                    val dy = r.len * h
                    drawLine(rColor, Offset(rx, ry), Offset(rx - dy * 0.18f, ry + dy), strokeWidth = 1.6f, cap = StrokeCap.Round)
                }
            }

            // Lightning flash illuminating the entire ocean
            if (env.lightningFlash > 0.02f) {
                drawRect(Color(0xFFE3F2FD).copy(alpha = env.lightningFlash * 0.52f), Offset.Zero, Size(w, h), blendMode = BlendMode.Screen)
                if (env.lightningFlash > 0.55f && surfaceScreenY > 10f) {
                    val boltX = w * (0.28f + (sin(time * 7f) * 0.24f + 0.24f))
                    val bolt = Path().apply {
                        moveTo(boltX, 0f)
                        lineTo(boltX - 24f, surfaceScreenY * 0.42f)
                        lineTo(boltX + 18f, surfaceScreenY * 0.58f)
                        lineTo(boltX - 10f, surfaceScreenY)
                    }
                    drawPath(bolt, color = Color(0xFFFFFFFF).copy(alpha = env.lightningFlash), style = Stroke(width = 3.6f, cap = StrokeCap.Round))
                }
            }
        }

        // Dramatic Megalodón Antiguo entrance shockwave
        if (env.megalodonEntranceFlash > 0.02f) {
            val f = env.megalodonEntranceFlash
            val rad = (1f - f) * w * 0.85f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF00E5FF).copy(alpha = f * 0.35f), Color(0xFFFFCA28).copy(alpha = f * 0.2f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = rad.coerceAtLeast(40f)
                ),
                radius = rad.coerceAtLeast(40f),
                center = Offset(w * 0.5f, h * 0.5f),
                blendMode = BlendMode.Screen
            )
            drawCircle(
                color = Color(0xFFFFD54F).copy(alpha = f * 0.65f),
                radius = rad.coerceAtLeast(20f),
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = 5f)
            )
        }
    }

    /** Subtle realistic elliptical shadow drawn right below each shark / object. */
    fun DrawScope.drawSharkShadow(center: Offset, scale: Float, alpha: Float = 0.28f) {
        withTransform({
            translate(center.x, center.y + 42f * scale)
        }) {
            drawOval(
                color = Color(0xFF000914).copy(alpha = alpha),
                topLeft = Offset(-74f * scale, -13f * scale),
                size = Size(148f * scale, 26f * scale)
            )
        }
    }
}
