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
import androidx.compose.ui.graphics.nativeCanvas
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

        // 0. Sculpted HD Underwater Ruins (classical aqueduct arches, fluted colonnades, sunken domes, rune obelisks)
        for (ruin in env.ruins) {
            val sx = (ruin.x - camX) * zoom
            val baseY = (ruin.y - camY) * zoom
            val rw = ruin.width * zoom
            val rh = ruin.height * zoom
            if (sx + rw < -90f || sx - rw > w + 90f) continue
            drawSculptedRuin(ruin, sx, baseY, rw, rh, zoom, time)
        }

        // 0b. Sunny Shoreline Beaches with umbrellas, palm trees & fleeing beachgoers!
        for (beach in env.beaches) {
            val sx = (beach.x - camX) * zoom
            val sy = (0f - camY) * zoom // surface shoreline
            val bw = beach.width * zoom
            if (sx + bw < -120f || sx - bw > w + 120f) continue
            // Golden sandy island slope
            val sandPath = Path().apply {
                moveTo(sx - bw * 0.56f, sy + 18f * zoom)
                quadraticTo(sx - bw * 0.36f, sy - 38f * zoom, sx, sy - 42f * zoom)
                quadraticTo(sx + bw * 0.38f, sy - 36f * zoom, sx + bw * 0.56f, sy + 18f * zoom)
                close()
            }
            drawPath(
                sandPath,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFE082), Color(0xFFFFCA28), Color(0xFFD7A052)),
                    startY = sy - 42f * zoom,
                    endY = sy + 18f * zoom
                )
            )
            // Foam shoreline lap
            drawLine(
                Color(0xCCE0F7FA),
                Offset(sx - bw * 0.54f, sy + 6f * zoom),
                Offset(sx + bw * 0.54f, sy + 6f * zoom),
                strokeWidth = 4f * zoom,
                cap = StrokeCap.Round
            )
            // Striped Beach Umbrella
            val ux = sx - bw * 0.24f
            val uy = sy - 32f * zoom
            drawLine(Color(0xFF8D6E63), Offset(ux, uy), Offset(ux, uy - 48f * zoom), strokeWidth = 3.5f * zoom)
            drawArc(
                color = beach.umbrellaColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(ux - 30f * zoom, uy - 64f * zoom),
                size = Size(60f * zoom, 32f * zoom)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.78f),
                startAngle = 210f,
                sweepAngle = 60f,
                useCenter = true,
                topLeft = Offset(ux - 30f * zoom, uy - 64f * zoom),
                size = Size(60f * zoom, 32f * zoom)
            )
            // Swaying Palm Tree on right side of beach
            val px = sx + bw * 0.28f
            val py = sy - 32f * zoom
            val palmSway = sin(time * 1.4f + beach.seed) * 7f * zoom
            val trunk = Path().apply {
                moveTo(px, py)
                quadraticTo(px + 12f * zoom, py - 42f * zoom, px + 6f * zoom + palmSway, py - 84f * zoom)
            }
            drawPath(trunk, Color(0xFF795548), style = Stroke(width = 7f * zoom, cap = StrokeCap.Round))
            val crownX = px + 6f * zoom + palmSway
            val crownY = py - 84f * zoom
            for (f in -2..2) {
                val frond = Path().apply {
                    moveTo(crownX, crownY)
                    quadraticTo(crownX + f * 22f * zoom, crownY - 18f * zoom, crownX + f * 38f * zoom, crownY + 8f * zoom + kotlin.math.abs(f) * 6f * zoom)
                }
                drawPath(frond, if (f % 2 == 0) Color(0xFF2E7D32) else Color(0xFF43A047), style = Stroke(width = 6f * zoom, cap = StrokeCap.Round))
            }
            // People on the beach (running in panic with "!" when shark gets close!)
            for (person in env.beachPeople) {
                if (person.beachId != beach.id || !person.alive) continue
                val bx = (person.x - camX) * zoom
                val bob = kotlin.math.abs(sin(person.phase)) * (if (person.fleeing) 9f else 2f) * zoom
                val by = sy - 34f * zoom - bob
                val stride = sin(person.phase) * (if (person.fleeing) 7f else 1.5f) * zoom
                // Legs
                drawLine(Color(0xFF1A237E), Offset(bx, by - 4f * zoom), Offset(bx - stride, by + 6f * zoom), strokeWidth = 3f * zoom, cap = StrokeCap.Round)
                drawLine(Color(0xFF1A237E), Offset(bx, by - 4f * zoom), Offset(bx + stride, by + 6f * zoom), strokeWidth = 3f * zoom, cap = StrokeCap.Round)
                // Torso
                drawLine(person.shirtColor, Offset(bx, by - 16f * zoom), Offset(bx, by - 4f * zoom), strokeWidth = 5.5f * zoom, cap = StrokeCap.Round)
                // Panic raised arms
                if (person.fleeing) {
                    drawLine(person.skinColor, Offset(bx, by - 14f * zoom), Offset(bx - 8f * zoom, by - 25f * zoom), strokeWidth = 2.6f * zoom, cap = StrokeCap.Round)
                    drawLine(person.skinColor, Offset(bx, by - 14f * zoom), Offset(bx + 8f * zoom, by - 25f * zoom), strokeWidth = 2.6f * zoom, cap = StrokeCap.Round)
                    // Bright crimson exclamation alert bubble!
                    drawCircle(Color(0xFFFF1744), 9f * zoom, Offset(bx, by - 38f * zoom))
                    drawContext.canvas.nativeCanvas.drawText(
                        "!",
                        bx,
                        by - 34f * zoom,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.WHITE
                            textSize = 15f * zoom
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                        }
                    )
                }
                // Head
                drawCircle(person.skinColor, 4.8f * zoom, Offset(bx, by - 21f * zoom))
            }
        }

        // 1. Turbo Marine Currents (high-speed animated flow ribbons + bright chevrons)
        for (c in env.currents) {
            val sx = (c.x - camX) * zoom
            val sy = (c.y - camY) * zoom
            val sw = c.width * zoom
            val sh = c.height * zoom
            if (sx + sw < -60f || sx - sw > w + 60f || sy + sh < -60f || sy - sh > h + 60f) continue
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0x4000E5FF), Color(0x6684FFFF), Color(0x4000E5FF), Color.Transparent),
                    startX = sx - sw * 0.5f,
                    endX = sx + sw * 0.5f
                ),
                topLeft = Offset(sx - sw * 0.5f, sy - sh * 0.5f),
                size = Size(sw, sh),
                cornerRadius = CornerRadius(sh * 0.5f)
            )
            // Fast racing streamline streaks
            val streakCount = 6
            for (s in 0 until streakCount) {
                val frac = ((time * 1.9f + s.toFloat() / streakCount) % 1f)
                val lx = if (c.dirX >= 0f) (sx - sw * 0.45f) + frac * sw * 0.9f else (sx + sw * 0.45f) - frac * sw * 0.9f
                val ly = sy + (s - 2.5f) * (sh * 0.16f)
                val arrow = if (c.dirX >= 0f) 1f else -1f
                drawLine(Color(0xDD84FFFF), Offset(lx - 24f * arrow * zoom, ly), Offset(lx + 12f * arrow * zoom, ly), strokeWidth = 3.0f * zoom, cap = StrokeCap.Round)
                drawLine(Color(0xFFFFFFFF), Offset(lx + 4f * arrow * zoom, ly - 6f * zoom), Offset(lx + 12f * arrow * zoom, ly), strokeWidth = 2.6f * zoom, cap = StrokeCap.Round)
                drawLine(Color(0xFFFFFFFF), Offset(lx + 4f * arrow * zoom, ly + 6f * zoom), Offset(lx + 12f * arrow * zoom, ly), strokeWidth = 2.6f * zoom, cap = StrokeCap.Round)
            }
        }

        // 2. Teleporting Whirlpools (swirling abyssal vortex with glowing magenta portal eye!)
        for (wp in env.whirlpools) {
            val sx = (wp.x - camX) * zoom
            val sy = (wp.y - camY) * zoom
            val r = wp.radius * zoom
            if (sx + r < -60f || sx - r > w + 60f || sy + r < -60f || sy - r > h + 60f) continue
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xDD1A0033), Color(0x887C4DFF), Color(0x4400E5FF), Color.Transparent),
                    center = Offset(sx, sy),
                    radius = r
                ),
                radius = r,
                center = Offset(sx, sy)
            )
            for (ring in 0..4) {
                val rr = r * (0.20f + ring * 0.17f)
                val startAng = (wp.phase * 76f * (if (ring % 2 == 0) 1f else -0.85f) + ring * 68f) % 360f
                drawArc(
                    color = when (ring % 3) {
                        0 -> Color(0xDD80D8FF)
                        1 -> Color(0xCCE040FB)
                        else -> Color(0xAA00E5FF)
                    },
                    startAngle = startAng,
                    sweepAngle = 215f,
                    useCenter = false,
                    topLeft = Offset(sx - rr, sy - rr),
                    size = Size(rr * 2f, rr * 2f),
                    style = Stroke(width = (4.0f - ring * 0.45f) * zoom, cap = StrokeCap.Round)
                )
            }
            // Portal swallow eye
            drawCircle(Color(0xFFEA80FC).copy(alpha = 0.72f + sin(time * 5f) * 0.25f), 20f * zoom, Offset(sx, sy), style = Stroke(width = 2.6f * zoom))
            drawCircle(Color(0xFF0A001A), 14f * zoom, Offset(sx, sy))
        }

        // 3. Bubble Sanctuary Zones (tall columns to breathe, recover HP & hide from enemies!)
        for (g in env.geysers) {
            val sx = (g.x - camX) * zoom
            val baseY = (g.y - camY) * zoom
            val gh = g.height * zoom
            val gw = g.width * zoom
            if (sx + gw < -50f || sx - gw > w + 50f) continue
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0x2869F0AE), Color(0x4000E5FF), Color(0x5500E676)),
                    startY = baseY - gh,
                    endY = baseY
                ),
                topLeft = Offset(sx - gw * 0.56f, baseY - gh),
                size = Size(gw * 1.12f, gh),
                cornerRadius = CornerRadius(gw * 0.45f)
            )
            for (b in 0..11) {
                val frac = ((time * (0.72f + (b % 3) * 0.22f) + b * 0.09f + g.phase) % 1f)
                val bx = sx + sin(frac * 9f + b) * gw * 0.36f
                val by = baseY - frac * gh
                val br = (3.5f + (1f - frac) * 6f) * zoom
                drawCircle(Color(0xBBE1F5FE), br, Offset(bx, by), style = Stroke(width = 1.8f * zoom))
                drawCircle(Color(0x88FFFFFF), br * 0.35f, Offset(bx - br * 0.3f, by - br * 0.3f))
            }
            // Rocky vent base with soft green sanctuary glow
            drawOval(Color(0xFF1D3547), Offset(sx - gw * 0.62f, baseY - 12f * zoom), Size(gw * 1.24f, 24f * zoom))
            drawOval(Color(0x5569F0AE), Offset(sx - gw * 0.52f, baseY - 14f * zoom), Size(gw * 1.04f, 12f * zoom))
        }

        // 4. Sculpted HD Secret Treasure Caves with basalt rock ridges, carved pillars, glowing crystals & ornate domed chest
        for (cave in env.caves) {
            val sx = (cave.x - camX) * zoom
            val sy = (cave.y - camY) * zoom
            val r = cave.radius * zoom
            if (sx + r * 1.6f < -80f || sx - r * 1.6f > w + 80f) continue
            drawSculptedCave(cave, sx, sy, r, zoom, time)
        }

        // 5. Rugged Layered Submarine Volcanoes with glowing magma fissures
        for (v in env.volcanoes) {
            val sx = (v.x - camX) * zoom
            val sy = (v.y - camY) * zoom
            val bw = v.baseWidth * zoom
            if (sx + bw < -90f || sx - bw > w + 90f) continue
            drawSculptedVolcano(v, sx, sy, bw, zoom, time)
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

        // 7b. Collectible Mission Relics (Golden Pearls, Atlantean Relics, Void Cores)
        for (rel in env.missionRelics) {
            if (rel.collected) continue
            val sx = (rel.x - camX) * zoom
            val sy = (rel.y + sin(time * 2.8f + rel.bobPhase) * 9f - camY) * zoom
            val r = 20f * zoom
            if (sx + r * 3f < -50f || sx - r * 3f > w + 50f || sy + r * 3f < -50f || sy - r * 3f > h + 50f) continue
            val pulse = 0.85f + sin(time * 4.2f + rel.bobPhase) * 0.18f
            val (mainCol, coreCol, haloCol) = when (rel.kind) {
                0 -> Triple(Color(0xFFFFD600), Color(0xFFFFFFF0), Color(0xFFFFAB00)) // Golden Pearl
                1 -> Triple(Color(0xFF00E5FF), Color(0xFFE0FFFF), Color(0xFFFFD54F)) // Atlantean Relic
                else -> Triple(Color(0xFFD500F9), Color(0xFFFF80AB), Color(0xFF651FFF)) // Void Core
            }
            // Radial luminous beacon halo
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(mainCol.copy(alpha = 0.56f * pulse), haloCol.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(sx, sy),
                    radius = r * 2.8f * pulse
                ),
                radius = r * 2.8f * pulse,
                center = Offset(sx, sy),
                blendMode = BlendMode.Screen
            )
            // Rotating rune ring
            drawCircle(
                color = haloCol.copy(alpha = 0.72f),
                radius = r * 1.42f * pulse,
                center = Offset(sx, sy),
                style = Stroke(width = 2.0f * zoom)
            )
            // Ascending shimmer rays
            for (s in 0..3) {
                val ang = time * 1.8f + rel.bobPhase + s * (PI.toFloat() * 0.5f)
                drawLine(
                    color = coreCol.copy(alpha = 0.65f),
                    start = Offset(sx + cos(ang) * r * 0.9f, sy + sin(ang) * r * 0.9f),
                    end = Offset(sx + cos(ang) * r * 1.8f, sy + sin(ang) * r * 1.8f),
                    strokeWidth = 2.0f * zoom,
                    cap = StrokeCap.Round
                )
            }
            when (rel.kind) {
                0 -> { // Golden Pearl inside open scalloped shell
                    val shell = Path().apply {
                        moveTo(sx - r * 1.0f, sy + r * 0.15f)
                        quadraticTo(sx, sy + r * 1.15f, sx + r * 1.0f, sy + r * 0.15f)
                        lineTo(sx + r * 0.65f, sy - r * 0.18f)
                        lineTo(sx - r * 0.65f, sy - r * 0.18f)
                        close()
                    }
                    drawPath(shell, color = Color(0xFF8D6E63))
                    drawPath(shell, color = mainCol, style = Stroke(width = 1.8f * zoom))
                    drawCircle(
                        brush = Brush.radialGradient(listOf(coreCol, mainCol, Color(0xFFFF8F00)), Offset(sx - r * 0.2f, sy - r * 0.25f), r * 0.8f),
                        radius = r * 0.68f,
                        center = Offset(sx, sy - r * 0.12f)
                    )
                }
                1 -> { // Atlantean Relic (glowing crystal diamond with golden cross-bar)
                    val d = r * 1.05f
                    val diamond = Path().apply {
                        moveTo(sx, sy - d * 1.15f)
                        lineTo(sx + d * 0.85f, sy)
                        lineTo(sx, sy + d * 1.15f)
                        lineTo(sx - d * 0.85f, sy)
                        close()
                    }
                    drawPath(diamond, brush = Brush.verticalGradient(listOf(coreCol, mainCol, Color(0xFF00838F))))
                    drawPath(diamond, color = haloCol, style = Stroke(width = 2.4f * zoom))
                    drawCircle(coreCol, r * 0.28f, Offset(sx, sy))
                }
                else -> { // Void Core (dark pulsing singularity sphere with neon magenta ring)
                    drawCircle(Color(0xFF12002B), r * 0.88f, Offset(sx, sy))
                    drawCircle(mainCol, r * 0.88f, Offset(sx, sy), style = Stroke(width = 2.6f * zoom))
                    drawCircle(
                        brush = Brush.radialGradient(listOf(coreCol, mainCol.copy(alpha = 0.7f), Color.Transparent), Offset(sx, sy), r * 0.62f),
                        radius = r * 0.62f,
                        center = Offset(sx, sy)
                    )
                    drawOval(
                        color = coreCol.copy(alpha = 0.85f),
                        topLeft = Offset(sx - r * 1.3f, sy - r * 0.35f),
                        size = Size(r * 2.6f, r * 0.7f),
                        style = Stroke(width = 1.8f * zoom)
                    )
                }
            }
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

    private fun DrawScope.drawFlutedColumn(
        cx: Float,
        baseY: Float,
        colW: Float,
        colH: Float,
        zoom: Float,
        mossColor: Color
    ) {
        val topY = baseY - colH
        // Stepped plinth base
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF748894), Color(0xFF394D58))),
            topLeft = Offset(cx - colW * 0.72f, baseY - 11f * zoom),
            size = Size(colW * 1.44f, 14f * zoom),
            cornerRadius = CornerRadius(2.5f * zoom)
        )
        // Tapered weathered marble shaft
        val shaft = Path().apply {
            moveTo(cx - colW * 0.50f, baseY - 9f * zoom)
            lineTo(cx - colW * 0.42f, topY + 10f * zoom)
            lineTo(cx + colW * 0.42f, topY + 10f * zoom)
            lineTo(cx + colW * 0.50f, baseY - 9f * zoom)
            close()
        }
        drawPath(
            shaft,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF425966), Color(0xFF8DA3AF), Color(0xFF5D7682), Color(0xFF283B45)),
                startX = cx - colW * 0.50f,
                endX = cx + colW * 0.50f
            )
        )
        // Classical vertical flutes for realistic stone depth
        for (f in -1..1) {
            val fx = cx + f * colW * 0.19f
            drawLine(
                color = Color(0x5510202C),
                start = Offset(fx, topY + 14f * zoom),
                end = Offset(fx, baseY - 12f * zoom),
                strokeWidth = 1.6f * zoom
            )
            drawLine(
                color = Color(0x33D8F3FF),
                start = Offset(fx + 1.4f * zoom, topY + 14f * zoom),
                end = Offset(fx + 1.4f * zoom, baseY - 12f * zoom),
                strokeWidth = 1.0f * zoom
            )
        }
        // Carved Doric/Corinthian capital
        val cap = Path().apply {
            moveTo(cx - colW * 0.68f, topY)
            lineTo(cx + colW * 0.68f, topY)
            lineTo(cx + colW * 0.52f, topY + 11f * zoom)
            lineTo(cx - colW * 0.52f, topY + 11f * zoom)
            close()
        }
        drawPath(cap, brush = Brush.verticalGradient(listOf(Color(0xFF9EB5C1), Color(0xFF48606D))))
        // Organic sea-moss tufts clinging to capital
        drawCircle(mossColor.copy(alpha = 0.72f), 5.5f * zoom, Offset(cx - colW * 0.42f, topY + 2f * zoom))
        drawCircle(mossColor.copy(alpha = 0.65f), 4.2f * zoom, Offset(cx + colW * 0.34f, topY + 3f * zoom))
    }

    private fun DrawScope.drawSculptedRuin(
        ruin: UnderwaterRuin,
        sx: Float,
        baseY: Float,
        rw: Float,
        rh: Float,
        zoom: Float,
        time: Float
    ) {
        val moss = if (ruin.id % 2 == 0) Color(0xFF2E7D5C) else Color(0xFF1F6E68)
        val runeGlow = 0.55f + sin(time * 2.2f + ruin.seed) * 0.32f
        val runeColor = if (ruin.id % 3 == 0) Color(0xFF00E5FF) else Color(0xFFFFD54F)

        // Subtle seabed contact shadow
        drawOval(Color(0x45000810), Offset(sx - rw * 0.56f, baseY - 12f * zoom), Size(rw * 1.12f, 24f * zoom))

        when (ruin.kind) {
            0 -> {
                // Grand classical curved Aqueduct Arch with keystone voussoirs & draped vines
                val archH = rh * 0.78f
                val pillarSpan = rw * 0.76f
                val colW = 24f * zoom
                // Left & right carved stone piers
                drawFlutedColumn(sx - pillarSpan * 0.5f, baseY, colW, archH * 0.72f, zoom, moss)
                drawFlutedColumn(sx + pillarSpan * 0.5f, baseY, colW, archH * 0.72f, zoom, moss)
                // Weathered curved arch spandrel & intrados
                val archTopY = baseY - archH
                val archOuter = Path().apply {
                    moveTo(sx - rw * 0.48f, baseY - archH * 0.70f)
                    quadraticTo(sx - rw * 0.46f, archTopY, sx, archTopY - 14f * zoom)
                    quadraticTo(sx + rw * 0.46f, archTopY, sx + rw * 0.48f, baseY - archH * 0.70f)
                    lineTo(sx + pillarSpan * 0.42f, baseY - archH * 0.70f)
                    quadraticTo(sx, archTopY + 34f * zoom, sx - pillarSpan * 0.42f, baseY - archH * 0.70f)
                    close()
                }
                drawPath(
                    archOuter,
                    brush = Brush.verticalGradient(listOf(Color(0xFF7D94A1), Color(0xFF425967), Color(0xFF233742)))
                )
                drawPath(archOuter, color = Color(0x66A9C6D4), style = Stroke(width = 1.8f * zoom))
                // Curved carved keystone ring highlight
                val keystoneY = archTopY + 6f * zoom
                drawCircle(runeColor.copy(alpha = runeGlow * 0.65f), 11f * zoom, Offset(sx, keystoneY))
                drawCircle(Color(0xFF9EB5C1), 5.5f * zoom, Offset(sx, keystoneY), style = Stroke(width = 2.0f * zoom))
                // Hanging kelp vines swaying in current
                for (v in -2..2) {
                    val vx = sx + v * (rw * 0.14f)
                    val sway = sin(time * 1.4f + ruin.seed + v) * 9f * zoom
                    val vLen = (34f + (v * v) * 6f) * zoom
                    val vine = Path().apply {
                        moveTo(vx, archTopY + 24f * zoom)
                        quadraticTo(vx + sway * 0.6f, archTopY + 24f * zoom + vLen * 0.5f, vx + sway, archTopY + 24f * zoom + vLen)
                    }
                    drawPath(vine, color = moss.copy(alpha = 0.78f), style = Stroke(width = 2.8f * zoom, cap = StrokeCap.Round))
                }
            }
            1 -> {
                // Fluted Atlantean Temple Colonnade with stepped platform & weathered triangular pediment
                val deckY = baseY - 22f * zoom
                // Two-tier carved stone steps
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF6A818D), Color(0xFF2B3E4A))),
                    topLeft = Offset(sx - rw * 0.50f, baseY - 14f * zoom),
                    size = Size(rw, 16f * zoom),
                    cornerRadius = CornerRadius(3f * zoom)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF839AA6), Color(0xFF394F5C))),
                    topLeft = Offset(sx - rw * 0.44f, deckY - 4f * zoom),
                    size = Size(rw * 0.88f, 12f * zoom),
                    cornerRadius = CornerRadius(2.5f * zoom)
                )
                val cols = 4
                val colH = rh * 0.66f
                for (i in 0 until cols) {
                    val frac = i.toFloat() / (cols - 1)
                    val cx = sx - rw * 0.34f + frac * rw * 0.68f
                    val actualH = if (i == 2) colH * 0.74f else colH
                    drawFlutedColumn(cx, deckY, 20f * zoom, actualH, zoom, moss)
                }
                // Broken triangular carved pediment roof across intact side
                val entY = deckY - colH
                val ped = Path().apply {
                    moveTo(sx - rw * 0.42f, entY + 4f * zoom)
                    lineTo(sx - rw * 0.04f, entY - 38f * zoom)
                    lineTo(sx + rw * 0.24f, entY - 18f * zoom)
                    lineTo(sx + rw * 0.14f, entY + 4f * zoom)
                    close()
                }
                drawPath(ped, brush = Brush.verticalGradient(listOf(Color(0xFF8EA5B2), Color(0xFF3D5361))))
                drawPath(ped, color = Color(0x88B9D2DF), style = Stroke(width = 1.6f * zoom))
                // Glowing sunken emblem inside pediment
                drawCircle(runeColor.copy(alpha = runeGlow * 0.85f), 6.5f * zoom, Offset(sx - rw * 0.06f, entY - 14f * zoom))
            }
            2 -> {
                // Sunken Domed Sanctuary with glowing vaulted doorway & ribbed stone dome
                val sanctuaryW = rw * 0.82f
                val domeR = sanctuaryW * 0.42f
                val archBaseY = baseY - 12f * zoom
                // Soft inner glow radiating from sanctuary portal
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(runeColor.copy(alpha = 0.45f * runeGlow), Color.Transparent),
                        center = Offset(sx, archBaseY - domeR * 0.48f),
                        radius = domeR * 1.15f
                    ),
                    radius = domeR * 1.15f,
                    center = Offset(sx, archBaseY - domeR * 0.48f),
                    blendMode = BlendMode.Screen
                )
                // Curved ribbed cupola dome
                drawArc(
                    brush = Brush.verticalGradient(listOf(Color(0xFF7B95A3), Color(0xFF2B414F)), archBaseY - rh * 0.88f, archBaseY - domeR * 0.65f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(sx - domeR, archBaseY - rh * 0.86f),
                    size = Size(domeR * 2f, domeR * 1.45f)
                )
                // Dome vertical stone ribs
                for (rib in -1..1) {
                    val ribX = sx + rib * domeR * 0.42f
                    drawLine(
                        color = Color(0x66A9CBD9),
                        start = Offset(sx, archBaseY - rh * 0.86f),
                        end = Offset(ribX, archBaseY - domeR * 0.65f),
                        strokeWidth = 2.0f * zoom
                    )
                }
                // Flanking fluted columns supporting cornice
                drawFlutedColumn(sx - domeR * 0.82f, archBaseY, 18f * zoom, rh * 0.48f, zoom, moss)
                drawFlutedColumn(sx + domeR * 0.82f, archBaseY, 18f * zoom, rh * 0.48f, zoom, moss)
                // Dark vaulted sanctuary doorway
                val portal = Path().apply {
                    moveTo(sx - domeR * 0.45f, archBaseY)
                    lineTo(sx - domeR * 0.45f, archBaseY - rh * 0.28f)
                    quadraticTo(sx, archBaseY - rh * 0.48f, sx + domeR * 0.45f, archBaseY - rh * 0.28f)
                    lineTo(sx + domeR * 0.45f, archBaseY)
                    close()
                }
                drawPath(portal, brush = Brush.verticalGradient(listOf(Color(0xFF061624), runeColor.copy(alpha = 0.28f * runeGlow))))
                drawPath(portal, color = runeColor.copy(alpha = 0.55f * runeGlow), style = Stroke(width = 2.0f * zoom))
            }
            else -> {
                // Carved Glowing Rune Obelisk
                val obH = rh
                val halfW = rw * 0.44f
                val obelisk = Path().apply {
                    moveTo(sx - halfW, baseY)
                    lineTo(sx - halfW * 0.55f, baseY - obH * 0.82f)
                    lineTo(sx, baseY - obH)
                    lineTo(sx + halfW * 0.55f, baseY - obH * 0.82f)
                    lineTo(sx + halfW, baseY)
                    close()
                }
                drawPath(
                    obelisk,
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF1D2D3B), Color(0xFF4B6678), Color(0xFF182530)),
                        startX = sx - halfW,
                        endX = sx + halfW
                    )
                )
                drawPath(obelisk, color = runeColor.copy(alpha = 0.48f * runeGlow), style = Stroke(width = 1.6f * zoom))
                // Glowing ancient geometric rune bands etched down the spire
                for (rIdx in 0..3) {
                    val ry = baseY - obH * (0.24f + rIdx * 0.16f)
                    drawCircle(
                        color = runeColor.copy(alpha = 0.85f * runeGlow),
                        radius = (5.5f - rIdx * 0.7f) * zoom,
                        center = Offset(sx, ry),
                        style = Stroke(width = 1.8f * zoom)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f * runeGlow),
                        radius = 2.1f * zoom,
                        center = Offset(sx, ry)
                    )
                }
            }
        }
    }

    private fun DrawScope.drawSculptedCave(
        cave: SecretCave,
        sx: Float,
        sy: Float,
        r: Float,
        zoom: Float,
        time: Float
    ) {
        // Layered jagged basalt rock cavern silhouette (never a plain flat semicircle!)
        val outerRock = Path().apply {
            moveTo(sx - r * 1.48f, sy + 18f * zoom)
            lineTo(sx - r * 1.32f, sy - r * 0.34f)
            lineTo(sx - r * 1.05f, sy - r * 0.78f)
            lineTo(sx - r * 0.56f, sy - r * 1.08f)
            lineTo(sx - r * 0.12f, sy - r * 1.16f)
            lineTo(sx + r * 0.38f, sy - r * 1.06f)
            lineTo(sx + r * 0.88f, sy - r * 0.82f)
            lineTo(sx + r * 1.28f, sy - r * 0.38f)
            lineTo(sx + r * 1.50f, sy + 18f * zoom)
            close()
        }
        drawPath(
            outerRock,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF355061), Color(0xFF1A2D3C), Color(0xFF0A141F)),
                startY = sy - r * 1.16f,
                endY = sy + 18f * zoom
            )
        )
        // Lit upper rock ridge bevels
        val highlight = Path().apply {
            moveTo(sx - r * 1.02f, sy - r * 0.76f)
            lineTo(sx - r * 0.56f, sy - r * 1.06f)
            lineTo(sx - r * 0.12f, sy - r * 1.14f)
            lineTo(sx + r * 0.38f, sy - r * 1.04f)
        }
        drawPath(highlight, color = Color(0x887BA7BA), style = Stroke(width = 3.2f * zoom, cap = StrokeCap.Round))

        // Carved interior dark cavern vault
        val cavernHole = Path().apply {
            moveTo(sx - r * 0.78f, sy + 12f * zoom)
            cubicTo(sx - r * 0.84f, sy - r * 0.58f, sx - r * 0.38f, sy - r * 0.78f, sx, sy - r * 0.80f)
            cubicTo(sx + r * 0.42f, sy - r * 0.78f, sx + r * 0.84f, sy - r * 0.58f, sx + r * 0.78f, sy + 12f * zoom)
            close()
        }
        drawPath(
            cavernHole,
            brush = Brush.verticalGradient(listOf(Color(0xFF020812), Color(0xFF081B2B)), sy - r * 0.80f, sy + 12f * zoom)
        )

        // Glowing cyan bioluminescent crystal clusters flanking the cave mouth
        val pulse = 0.72f + sin(time * 2.8f + cave.id) * 0.25f
        listOf(-0.82f to -0.18f, 0.76f to -0.22f, -0.58f to -0.58f, 0.56f to -0.55f).forEachIndexed { idx, (fx, fy) ->
            val cx = sx + r * fx
            val cy = sy + r * fy
            val shard = Path().apply {
                moveTo(cx - 5f * zoom, cy + 7f * zoom)
                lineTo(cx + (if (idx % 2 == 0) -3f else 3f) * zoom, cy - 14f * zoom)
                lineTo(cx + 5f * zoom, cy + 7f * zoom)
                close()
            }
            drawPath(shard, color = Color(0xFF00E5FF).copy(alpha = 0.88f * pulse))
            drawCircle(Color(0xFF80FFFF).copy(alpha = 0.28f * pulse), 16f * zoom, Offset(cx, cy - 4f * zoom), blendMode = BlendMode.Screen)
        }

        // Hanging stone stalactites along upper cavern lip
        for (st in -2..2) {
            val stX = sx + st * r * 0.22f
            val stH = (16f + (2 - kotlin.math.abs(st)) * 7f) * zoom
            val stalactite = Path().apply {
                moveTo(stX - 6f * zoom, sy - r * 0.76f)
                lineTo(stX, sy - r * 0.76f + stH)
                lineTo(stX + 6f * zoom, sy - r * 0.76f)
                close()
            }
            drawPath(stalactite, color = Color(0xFF223646))
        }

        if (!cave.looted) {
            val glowPulse = 0.72f + sin(time * 3.4f + cave.id) * 0.25f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFD54F).copy(alpha = 0.65f * glowPulse), Color(0x55FFAB00), Color.Transparent),
                    center = Offset(sx, sy - 10f * zoom),
                    radius = r * 0.88f
                ),
                radius = r * 0.88f,
                center = Offset(sx, sy - 10f * zoom),
                blendMode = BlendMode.Screen
            )
            // Ornate curved domed treasure chest with golden clasp
            val cw = 46f * zoom
            val ch = 26f * zoom
            val chestLeft = sx - cw * 0.5f
            val chestTop = sy - ch + 4f * zoom
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF9B5A25), Color(0xFF4A280E))),
                topLeft = Offset(chestLeft, chestTop + 8f * zoom),
                size = Size(cw, ch - 8f * zoom),
                cornerRadius = CornerRadius(4f * zoom)
            )
            drawArc(
                brush = Brush.verticalGradient(listOf(Color(0xFFC27A33), Color(0xFF6B3912))),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(chestLeft, chestTop - 4f * zoom),
                size = Size(cw, 24f * zoom)
            )
            // Gold trim straps & gleaming jewel lock
            drawRect(Color(0xFFFFD54F), Offset(chestLeft + 6f * zoom, chestTop + 3f * zoom), Size(5f * zoom, ch - 3f * zoom))
            drawRect(Color(0xFFFFD54F), Offset(chestLeft + cw - 11f * zoom, chestTop + 3f * zoom), Size(5f * zoom, ch - 3f * zoom))
            drawRoundRect(Color(0xFFFFCA28), Offset(chestLeft, chestTop + 7f * zoom), Size(cw, 4.5f * zoom), CornerRadius(2f * zoom))
            drawCircle(Color(0xFFFFF59D), 4.6f * zoom, Offset(sx, chestTop + 9.5f * zoom))
            drawCircle(Color(0xFF00E5FF), 2.1f * zoom, Offset(sx, chestTop + 9.5f * zoom))
        }
        // Rising cavern bubbles
        for (b in 0..4) {
            val frac = ((time * 0.55f + b * 0.21f + cave.id) % 1f)
            val bx = sx + sin(frac * 6f + b) * 24f * zoom
            val by = sy - 18f * zoom - frac * 130f * zoom
            drawCircle(Color(0x9984FFFF), (2.4f + b * 0.85f) * zoom, Offset(bx, by), style = Stroke(width = 1.4f * zoom))
        }
    }

    private fun DrawScope.drawSculptedVolcano(
        v: UnderwaterVolcano,
        sx: Float,
        sy: Float,
        bw: Float,
        zoom: Float,
        time: Float
    ) {
        val craterY = sy - bw * 0.48f
        // Jagged layered basalt mountain ridge
        val rockBody = Path().apply {
            moveTo(sx - bw * 0.64f, sy + 24f * zoom)
            lineTo(sx - bw * 0.48f, sy - bw * 0.14f)
            lineTo(sx - bw * 0.34f, sy - bw * 0.26f)
            lineTo(sx - bw * 0.19f, craterY)
            lineTo(sx - bw * 0.06f, craterY + 7f * zoom)
            lineTo(sx + bw * 0.08f, craterY + 3f * zoom)
            lineTo(sx + bw * 0.19f, craterY - 2f * zoom)
            lineTo(sx + bw * 0.36f, sy - bw * 0.28f)
            lineTo(sx + bw * 0.52f, sy - bw * 0.11f)
            lineTo(sx + bw * 0.66f, sy + 24f * zoom)
            close()
        }
        drawPath(
            rockBody,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF4A251D), Color(0xFF281617), Color(0xFF120B0D)),
                startY = craterY,
                endY = sy + 24f * zoom
            )
        )
        // Secondary shadowed ridge facet for 3D craggy relief
        val ridge = Path().apply {
            moveTo(sx + bw * 0.02f, craterY + 5f * zoom)
            lineTo(sx + bw * 0.16f, sy - bw * 0.18f)
            lineTo(sx + bw * 0.32f, sy + 20f * zoom)
            lineTo(sx + bw * 0.62f, sy + 20f * zoom)
            lineTo(sx + bw * 0.34f, sy - bw * 0.26f)
            lineTo(sx + bw * 0.18f, craterY)
            close()
        }
        drawPath(ridge, color = Color(0x55000000))

        // Glowing molten magma veins running down the volcanic slopes
        val glowPulse = 0.72f + sin(time * 3.8f + v.id) * 0.25f
        val lavaPaths = listOf(
            Path().apply {
                moveTo(sx - bw * 0.06f, craterY + 4f * zoom)
                quadraticTo(sx - bw * 0.16f, sy - bw * 0.24f, sx - bw * 0.28f, sy - bw * 0.04f)
                quadraticTo(sx - bw * 0.34f, sy + 6f * zoom, sx - bw * 0.42f, sy + 18f * zoom)
            },
            Path().apply {
                moveTo(sx + bw * 0.06f, craterY + 3f * zoom)
                quadraticTo(sx + bw * 0.14f, sy - bw * 0.21f, sx + bw * 0.24f, sy - bw * 0.05f)
                quadraticTo(sx + bw * 0.30f, sy + 8f * zoom, sx + bw * 0.38f, sy + 18f * zoom)
            }
        )
        lavaPaths.forEach { lp ->
            drawPath(lp, color = Color(0xFFFF3D00).copy(alpha = 0.85f * glowPulse), style = Stroke(width = 7f * zoom, cap = StrokeCap.Round))
            drawPath(lp, color = Color(0xFFFFD54F).copy(alpha = 0.92f * glowPulse), style = Stroke(width = 2.8f * zoom, cap = StrokeCap.Round))
        }
        // Molten caldera mouth
        drawOval(Color(0xFFFF5722), Offset(sx - bw * 0.19f, craterY - 9f * zoom), Size(bw * 0.38f, 18f * zoom))
        drawOval(Color(0xFFFFEA00).copy(alpha = glowPulse), Offset(sx - bw * 0.11f, craterY - 5f * zoom), Size(bw * 0.22f, 9f * zoom))

        val ph = v.plumeHeight * zoom
        if (ph > 25f) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xCCFF6D00), Color(0x55FF1744), Color.Transparent),
                    center = Offset(sx, craterY - ph * 0.32f),
                    radius = ph * 0.62f
                ),
                radius = ph * 0.62f,
                center = Offset(sx, craterY - ph * 0.32f),
                blendMode = BlendMode.Screen
            )
            val emberCount = if (v.erupting) 14 else 5
            for (e in 0 until emberCount) {
                val frac = ((time * (if (v.erupting) 1.35f else 0.55f) + e * 0.08f) % 1f)
                val ex = sx + sin(frac * 10f + e * 1.9f) * (24f + frac * 48f) * zoom
                val ey = craterY - frac * ph
                val ec = if (e % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFF3D00)
                drawCircle(ec.copy(alpha = 1f - frac * 0.8f), (4.5f + (1f - frac) * 4f) * zoom, Offset(ex, ey))
            }
        }
    }
}
