package com.example.game

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.data.BiomeSpec
import com.example.data.GameCatalog
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Provides photorealistic HD panoramic artwork for each of the 8 distinct ocean biomes,
 * with seamless horizontal mirror-tiling, smooth crossfades across biome borders,
 * atmospheric depth particles, and subtle animated sunlit caustics.
 */
object BiomeArt {

    fun drawableResForBiome(biomeId: String): Int = when (biomeId) {
        "beach" -> R.drawable.img_biome_beach
        "coral" -> R.drawable.img_biome_coral
        "city" -> R.drawable.img_biome_city
        "sunken" -> R.drawable.img_biome_sunken
        "ocean" -> R.drawable.img_biome_ocean
        "arctic" -> R.drawable.img_biome_arctic
        "volcano" -> R.drawable.img_biome_volcano
        "islands" -> R.drawable.img_biome_islands
        "atlantis" -> R.drawable.img_biome_atlantis
        "abyss_trench" -> R.drawable.img_biome_abyss_trench
        "void_sanctum" -> R.drawable.img_biome_abyss_trench
        "endless_sea" -> R.drawable.img_biome_atlantis
        else -> R.drawable.img_biome_coral
    }

    fun loadBiomeBitmap(context: Context, biomeId: String): ImageBitmap? {
        val resId = drawableResForBiome(biomeId)
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 768) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                inSampleSize = sample
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
        }.getOrNull()
    }

    /**
     * Draws a seamless, horizontally mirror-tiled HD biome panorama spanning the full viewport,
     * subtly crossfading to the neighboring biome as the player swims close to a border.
     */
    fun DrawScope.drawHdBiomePanorama(
        biome: BiomeSpec,
        bitmaps: Map<String, ImageBitmap>,
        world: GameWorldState,
        camX: Float,
        camY: Float,
        graphicsQuality: String,
        lockToSingleBiome: Boolean = true
    ) {
        if (size.width <= 1f || size.height <= 1f) return
        val primaryBmp = bitmaps[biome.id] ?: bitmaps.values.firstOrNull()
        if (primaryBmp == null) return

        // Parallax camera shift so the massive HD ocean scenery scrolls smoothly with depth
        val parallaxX = camX * 0.24f
        val verticalPan = ((camY - 40f) / (GameCatalog.WORLD_HEIGHT - size.height).coerceAtLeast(1f))
            .coerceIn(0f, 1f)

        drawSeamlessTiledImage(
            image = primaryBmp,
            parallaxX = parallaxX,
            verticalPan = verticalPan,
            alpha = 1f
        )

        // Smooth crossfade only when free-roaming across unlocked biome borders
        if (!lockToSingleBiome) {
            val wrappedX = world.wrapX(world.playerX)
            val distToStart = wrappedX - biome.startX
            val distToEnd = biome.endX - wrappedX
            val blendZone = 260f
            if (distToEnd < blendZone) {
                val nextBiome = GameCatalog.biomeAt(biome.endX + 40f)
                val nextBmp = bitmaps[nextBiome.id]
                if (nextBmp != null && nextBiome.id != biome.id) {
                    val blend = ((blendZone - distToEnd) / blendZone).coerceIn(0f, 1f) * 0.55f
                    drawSeamlessTiledImage(nextBmp, parallaxX, verticalPan, alpha = blend)
                }
            } else if (distToStart < blendZone) {
                val prevBiome = GameCatalog.biomeAt(biome.startX - 40f)
                val prevBmp = bitmaps[prevBiome.id]
                if (prevBmp != null && prevBiome.id != biome.id) {
                    val blend = ((blendZone - distToStart) / blendZone).coerceIn(0f, 1f) * 0.55f
                    drawSeamlessTiledImage(prevBmp, parallaxX, verticalPan, alpha = blend)
                }
            }
        }

        // Dynamic live atmospheric overlay so the HD photo breathes and moves every frame
        if (graphicsQuality != "BAJA") {
            drawLiveAtmosphereOverlay(biome, world, camX, camY)
        }
    }

    private fun DrawScope.drawSeamlessTiledImage(
        image: ImageBitmap,
        parallaxX: Float,
        verticalPan: Float,
        alpha: Float
    ) {
        // Compute overscanned aspect-preserving tile dimensions so zero blank edges ever appear
        val drawH = (size.height * 1.18f).coerceAtLeast(size.height)
        val aspect = image.width.toFloat() / image.height.coerceAtLeast(1).toFloat()
        val tileW = (drawH * aspect).coerceAtLeast(size.width * 0.85f)
        val maxOffsetY = (drawH - size.height).coerceAtLeast(0f)
        val topY = -(verticalPan * maxOffsetY)

        val tileIndexFloat = parallaxX / tileW
        val baseTileIndex = floor(tileIndexFloat).toInt()
        val localOffsetX = -(parallaxX - baseTileIndex * tileW)

        var drawX = localOffsetX
        var idx = baseTileIndex
        while (drawX < size.width + 8f) {
            val flipped = (idx and 1) != 0
            val intW = tileW.roundToInt().coerceAtLeast(1)
            val intH = drawH.roundToInt().coerceAtLeast(1)
            withTransform({
                if (flipped) {
                    translate(drawX + tileW, topY)
                    scale(-1f, 1f, pivot = Offset.Zero)
                } else {
                    translate(drawX, topY)
                }
            }) {
                drawImage(
                    image = image,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(intW + 2, intH),
                    alpha = alpha
                )
            }
            drawX += tileW
            idx++
        }
    }

    private fun DrawScope.drawLiveAtmosphereOverlay(
        biome: BiomeSpec,
        world: GameWorldState,
        camX: Float,
        camY: Float
    ) {
        val t = world.worldTime
        val surfaceY = (GameCatalog.SURFACE_Y - camY).coerceAtLeast(0f)

        // Subtle animated drifting caustic sun shafts over the upper water
        val rayColor = when (biome.id) {
            "volcano" -> Color(0xFFFF6D00)
            "ocean", "abyss_trench" -> Color(0xFF82B1FF)
            "void_sanctum" -> Color(0xFFE040FB)
            "atlantis", "endless_sea" -> Color(0xFFFFF1B5)
            "arctic" -> Color(0xFF80FFFF)
            "islands" -> Color(0xFFB9F6CA)
            else -> Color(0xFFFFF8E1)
        }
        if (surfaceY < size.height) {
            for (r in 0..4) {
                val rx = (((r * 310f - camX * 0.18f + sin(t * 0.4f + r) * 35f) % (size.width + 380f)) + (size.width + 380f)) % (size.width + 380f) - 190f
                val rw = 48f + (r % 3) * 36f
                val shimmer = 0.045f + 0.03f * sin(t * 1.1f + r * 1.7f)
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(rayColor.copy(alpha = shimmer), Color.Transparent),
                        startY = surfaceY,
                        endY = (surfaceY + size.height * 0.72f).coerceAtLeast(surfaceY + 1f)
                    ),
                    topLeft = Offset(rx, surfaceY),
                    size = Size(rw, size.height * 0.72f),
                    blendMode = BlendMode.Screen
                )
            }
        }

        // Biome-specific live drifting particles (embers, ice snow, bioluminescent spores, bubbles)
        val count = if (biome.id == "volcano" || biome.id == "ocean") 24 else 18
        for (i in 0 until count) {
            val speedY = when (biome.id) {
                "volcano" -> -38f - (i % 4) * 12f
                "arctic" -> 16f + (i % 3) * 9f
                else -> -14f - (i % 3) * 8f
            }
            val driftX = sin(t * (0.9f + (i % 3) * 0.35f) + i) * 26f
            val px = (((i * 173f - camX * 0.48f + driftX) % size.width) + size.width) % size.width
            val py = (((i * 107f + t * speedY - camY * 0.32f) % size.height) + size.height) % size.height
            val alpha = 0.35f + 0.45f * abs(cos(t * 1.4f + i * 0.9f))

            when (biome.id) {
                "volcano" -> {
                    val ember = if (i % 2 == 0) Color(0xFFFFAB40) else Color(0xFFFF3D00)
                    drawCircle(ember.copy(alpha = alpha), radius = 1.8f + (i % 3) * 1.1f, center = Offset(px, py), blendMode = BlendMode.Screen)
                }
                "arctic" -> {
                    drawCircle(Color(0xFFE0F7FA).copy(alpha = alpha * 0.8f), radius = 1.6f + (i % 3) * 1.0f, center = Offset(px, py))
                }
                "ocean", "abyss_trench" -> {
                    val spore = when (i % 3) {
                        0 -> Color(0xFF00E5FF)
                        1 -> Color(0xFFE040FB)
                        else -> Color(0xFF69F0AE)
                    }
                    drawCircle(spore.copy(alpha = alpha * 0.85f), radius = 2.0f + (i % 3) * 1.2f, center = Offset(px, py), blendMode = BlendMode.Screen)
                }
                "void_sanctum" -> {
                    val voidSpore = when (i % 3) {
                        0 -> Color(0xFFE040FB)
                        1 -> Color(0xFF7C4DFF)
                        else -> Color(0xFFFF4081)
                    }
                    drawCircle(voidSpore.copy(alpha = alpha * 0.9f), radius = 2.2f + (i % 3) * 1.3f, center = Offset(px, py), blendMode = BlendMode.Screen)
                }
                "sunken", "atlantis", "endless_sea" -> {
                    val glint = if (i % 3 == 0) Color(0xFFFFD54F) else Color(0xFF80FFFF)
                    drawCircle(glint.copy(alpha = alpha * 0.72f), radius = 1.8f + (i % 2) * 1.2f, center = Offset(px, py), blendMode = BlendMode.Screen)
                }
                else -> {
                    // Crisp translucent rising water bubbles with glint
                    if (py > surfaceY + 8f) {
                        val r = 2.2f + (i % 4) * 1.0f
                        drawCircle(Color(0x38FFFFFF).copy(alpha = alpha * 0.55f), radius = r, center = Offset(px, py))
                        drawCircle(Color.White.copy(alpha = alpha * 0.7f), radius = r * 0.34f, center = Offset(px - r * 0.3f, py - r * 0.3f))
                    }
                }
            }
        }

        // Subtle cinematic vignette at far edges to focus attention on sharks and action
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color(0x33000B14),
                    0.18f to Color.Transparent,
                    0.82f to Color.Transparent,
                    1f to Color(0x55000810)
                ),
                startY = 0f,
                endY = size.height
            ),
            size = size
        )
    }
}

@Composable
fun rememberBiomeBitmaps(activeBiomeId: String? = null): Map<String, ImageBitmap> {
    val context = LocalContext.current
    return remember(context, activeBiomeId) {
        if (!activeBiomeId.isNullOrBlank()) {
            val target = BiomeArt.loadBiomeBitmap(context, activeBiomeId)
            if (target != null) mapOf(activeBiomeId to target) else emptyMap()
        } else {
            GameCatalog.biomes.mapNotNull { b ->
                BiomeArt.loadBiomeBitmap(context, b.id)?.let { b.id to it }
            }.toMap()
        }
    }
}
