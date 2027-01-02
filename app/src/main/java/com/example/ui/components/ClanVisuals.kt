package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.net.Uri
import android.os.Build
import android.webkit.MimeTypeMap
import android.widget.ImageView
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ClanEmblem
import com.example.data.ClanWarResult
import com.example.data.ClanWarState
import com.example.data.clanThemeById
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun copyCustomMediaToInternalStorage(context: Context, uri: Uri, folder: String, prefix: String): String? {
    return runCatching {
        val mime = context.contentResolver.getType(uri)
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.lowercase()
            ?.takeIf { it in setOf("gif", "jpg", "jpeg", "png", "webp") } ?: "jpg"
        val dir = File(context.filesDir, folder).apply { mkdirs() }
        val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        } ?: return null
        outFile.absolutePath
    }.getOrNull()
}

/**
 * Renders a local image or animated GIF from internal storage cleanly with CENTER_CROP.
 */
@Composable
fun LocalCustomImageView(
    path: String,
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    val file = remember(path) { path.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() } }
    if (file != null) {
        val fileKey = remember(file.absolutePath, file.lastModified()) {
            "${file.absolutePath}:${file.lastModified()}"
        }
        val isGif = remember(fileKey) { file.extension.equals("gif", ignoreCase = true) }
        val staticBitmap = remember(fileKey, isGif) {
            if (isGif) null
            else runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, opts)
                var sample = 1
                while (opts.outWidth / sample > 1280 || opts.outHeight / sample > 1280) sample *= 2
                BitmapFactory.decodeFile(
                    file.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )?.asImageBitmap()
            }.getOrNull()
        }
        if (staticBitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = staticBitmap,
                contentDescription = "Imagen personalizada",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                alpha = alpha,
                modifier = modifier
            )
        } else {
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        clipToOutline = true
                        this.alpha = alpha
                    }
                },
                update = { iv ->
                    iv.alpha = alpha
                    if (iv.tag != fileKey) {
                        iv.tag = fileKey
                        runCatching {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                val src = ImageDecoder.createSource(file)
                                val drawable = ImageDecoder.decodeDrawable(src)
                                iv.setImageDrawable(drawable)
                                if (drawable is AnimatedImageDrawable) drawable.start()
                            } else {
                                iv.setImageBitmap(BitmapFactory.decodeFile(file.absolutePath))
                            }
                        }
                    }
                },
                modifier = modifier
            )
        }
    }
}

/**
 * Sleek glowing electric-blue/purple shield + crown + shark fin icon for the compact top-bar CLAN button.
 */
@Composable
fun ClanLogoButtonIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        val shield = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.88f, h * 0.24f)
            lineTo(w * 0.80f, h * 0.68f)
            lineTo(cx, h * 0.94f)
            lineTo(w * 0.20f, h * 0.68f)
            lineTo(w * 0.12f, h * 0.24f)
            close()
        }
        drawPath(
            shield,
            Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF536DFE), Color(0xFF8E24FF)))
        )
        drawPath(
            shield,
            color = Color.White.copy(alpha = 0.92f),
            style = Stroke(width = w * 0.055f, join = StrokeJoin.Round)
        )
        val inner = Path().apply {
            moveTo(cx, h * 0.18f)
            lineTo(w * 0.77f, h * 0.30f)
            lineTo(w * 0.71f, h * 0.64f)
            lineTo(cx, h * 0.84f)
            lineTo(w * 0.29f, h * 0.64f)
            lineTo(w * 0.23f, h * 0.30f)
            close()
        }
        drawPath(inner, Brush.verticalGradient(listOf(Color(0xFF0A244D), Color(0xFF040D22))))

        // Shark fin silhouette + golden crown accent
        val fin = Path().apply {
            moveTo(cx - w * 0.16f, h * 0.68f)
            quadraticTo(cx - w * 0.04f, h * 0.40f, cx + w * 0.12f, h * 0.38f)
            quadraticTo(cx + w * 0.05f, h * 0.56f, cx + w * 0.18f, h * 0.68f)
            close()
        }
        drawPath(fin, Brush.verticalGradient(listOf(Color.White, Color(0xFF40E0FF))))
        val crown = Path().apply {
            moveTo(cx - w * 0.14f, h * 0.32f)
            lineTo(cx - w * 0.17f, h * 0.22f)
            lineTo(cx - w * 0.06f, h * 0.27f)
            lineTo(cx, h * 0.18f)
            lineTo(cx + w * 0.06f, h * 0.27f)
            lineTo(cx + w * 0.17f, h * 0.22f)
            lineTo(cx + w * 0.14f, h * 0.32f)
            close()
        }
        drawPath(crown, Color(0xFFFFD54F))
    }
}

/**
 * Glowing futuristic shield/banner emblem drawn with Compose Canvas (or displays custom clan photo if set).
 */
@Composable
fun ClanEmblemShield(
    emblem: ClanEmblem,
    primary: Color,
    secondary: Color,
    size: Dp = 64.dp,
    isBannerPennant: Boolean = false,
    showTopCrown: Boolean = false,
    photoUri: String = "",
    modifier: Modifier = Modifier
) {
    val hasPhoto = remember(photoUri) {
        photoUri.isNotBlank() && File(photoUri).exists()
    }
    if (hasPhoto) {
        val frameShape = if (isBannerPennant) RoundedCornerShape(14.dp) else CircleShape
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.size(size)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(frameShape)
                    .background(Brush.verticalGradient(listOf(primary, secondary)))
                    .border(2.5.dp, Brush.sweepGradient(listOf(primary, Color.White, secondary, primary)), frameShape)
                    .padding(3.dp)
            ) {
                LocalCustomImageView(
                    path = photoUri,
                    modifier = Modifier.fillMaxSize().clip(frameShape)
                )
            }
        }
        return
    }
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f

        val outerPath = if (isBannerPennant) {
            Path().apply {
                moveTo(w * 0.14f, h * 0.10f)
                lineTo(w * 0.86f, h * 0.10f)
                lineTo(w * 0.86f, h * 0.72f)
                lineTo(cx, h * 0.94f)
                lineTo(w * 0.14f, h * 0.72f)
                close()
            }
        } else {
            Path().apply {
                moveTo(cx, h * 0.06f)
                lineTo(w * 0.88f, h * 0.22f)
                lineTo(w * 0.80f, h * 0.66f)
                lineTo(cx, h * 0.94f)
                lineTo(w * 0.20f, h * 0.66f)
                lineTo(w * 0.12f, h * 0.22f)
                close()
            }
        }

        // Ambient neon halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(cx, h * 0.48f),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(cx, h * 0.48f)
        )

        if (isBannerPennant) {
            drawLine(
                color = primary.copy(alpha = 0.9f),
                start = Offset(w * 0.06f, h * 0.10f),
                end = Offset(w * 0.94f, h * 0.10f),
                strokeWidth = h * 0.045f,
                cap = StrokeCap.Round
            )
        }

        drawPath(
            path = outerPath,
            brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.85f), secondary))
        )
        drawPath(
            path = outerPath,
            color = Color(0xFFFFFFFF).copy(alpha = 0.85f),
            style = Stroke(width = w * 0.036f, join = StrokeJoin.Round)
        )
        drawPath(
            path = outerPath,
            color = primary,
            style = Stroke(width = w * 0.065f, join = StrokeJoin.Round)
        )

        val innerScale = 0.78f
        val innerPath = if (isBannerPennant) {
            Path().apply {
                moveTo(w * 0.21f, h * 0.16f)
                lineTo(w * 0.79f, h * 0.16f)
                lineTo(w * 0.79f, h * 0.68f)
                lineTo(cx, h * 0.86f)
                lineTo(w * 0.21f, h * 0.68f)
                close()
            }
        } else {
            Path().apply {
                moveTo(cx, h * (0.5f - 0.40f * innerScale))
                lineTo(w * (0.5f + 0.34f * innerScale), h * (0.5f - 0.22f * innerScale))
                lineTo(w * (0.5f + 0.27f * innerScale), h * (0.5f + 0.18f * innerScale))
                lineTo(cx, h * (0.5f + 0.42f * innerScale))
                lineTo(w * (0.5f - 0.27f * innerScale), h * (0.5f + 0.18f * innerScale))
                lineTo(w * (0.5f - 0.34f * innerScale), h * (0.5f - 0.22f * innerScale))
                close()
            }
        }
        drawPath(
            path = innerPath,
            brush = Brush.verticalGradient(listOf(Color(0xFF0A2444), Color(0xFF030C1B)))
        )

        // Emblem symbol inside shield
        val cy = h * 0.48f
        val r = w * 0.20f
        when (emblem) {
            ClanEmblem.CROWN -> {
                val p = Path().apply {
                    moveTo(cx - r, cy + r * 0.62f)
                    lineTo(cx - r * 1.15f, cy - r * 0.45f)
                    lineTo(cx - r * 0.42f, cy + r * 0.05f)
                    lineTo(cx, cy - r * 0.82f)
                    lineTo(cx + r * 0.42f, cy + r * 0.05f)
                    lineTo(cx + r * 1.15f, cy - r * 0.45f)
                    lineTo(cx + r, cy + r * 0.62f)
                    close()
                }
                drawPath(p, Color.White)
                drawPath(p, primary.copy(alpha = 0.4f), style = Stroke(width = w * 0.02f))
            }
            ClanEmblem.SHARK_FIN -> {
                val p = Path().apply {
                    moveTo(cx - r * 1.0f, cy + r * 0.72f)
                    quadraticTo(cx - r * 0.25f, cy - r * 0.90f, cx + r * 0.55f, cy - r * 0.88f)
                    quadraticTo(cx + r * 0.22f, cy + r * 0.05f, cx + r * 0.92f, cy + r * 0.72f)
                    close()
                }
                drawPath(p, Brush.linearGradient(listOf(Color.White, primary)))
            }
            ClanEmblem.CLAW -> {
                for (i in -1..1) {
                    val ox = i * r * 0.56f
                    val p = Path().apply {
                        moveTo(cx + ox - r * 0.35f, cy - r * 0.85f)
                        quadraticTo(cx + ox + r * 0.12f, cy, cx + ox + r * 0.42f, cy + r * 0.88f)
                        quadraticTo(cx + ox - r * 0.12f, cy + r * 0.10f, cx + ox - r * 0.55f, cy - r * 0.68f)
                        close()
                    }
                    drawPath(p, if (i == 0) Color.White else primary)
                }
            }
            ClanEmblem.TRIDENT -> {
                val sw = w * 0.055f
                drawLine(Color.White, Offset(cx, cy - r * 0.95f), Offset(cx, cy + r * 0.92f), strokeWidth = sw, cap = StrokeCap.Round)
                val arc = Path().apply {
                    moveTo(cx - r * 0.78f, cy - r * 0.48f)
                    quadraticTo(cx - r * 0.72f, cy + r * 0.22f, cx, cy + r * 0.22f)
                    quadraticTo(cx + r * 0.72f, cy + r * 0.22f, cx + r * 0.78f, cy - r * 0.48f)
                }
                drawPath(arc, Color.White, style = Stroke(width = sw, cap = StrokeCap.Round))
                drawLine(primary, Offset(cx - r * 0.78f, cy - r * 0.48f), Offset(cx - r * 0.92f, cy - r * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(primary, Offset(cx + r * 0.78f, cy - r * 0.48f), Offset(cx + r * 0.92f, cy - r * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            ClanEmblem.STAR -> {
                val p = Path()
                for (i in 0 until 10) {
                    val angle = -PI / 2.0 + i * PI / 5.0
                    val rad = if (i % 2 == 0) r * 1.05f else r * 0.45f
                    val px = cx + (cos(angle) * rad).toFloat()
                    val py = cy + (sin(angle) * rad).toFloat()
                    if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
                }
                p.close()
                drawPath(p, Brush.radialGradient(listOf(Color.White, SharkGold), center = Offset(cx, cy), radius = r * 1.1f))
            }
        }

        if (showTopCrown) {
            val crownW = w * 0.34f
            val crownY = h * 0.13f
            val cp = Path().apply {
                moveTo(cx - crownW * 0.5f, crownY + crownW * 0.22f)
                lineTo(cx - crownW * 0.58f, crownY - crownW * 0.26f)
                lineTo(cx - crownW * 0.18f, crownY)
                lineTo(cx, crownY - crownW * 0.42f)
                lineTo(cx + crownW * 0.18f, crownY)
                lineTo(cx + crownW * 0.58f, crownY - crownW * 0.26f)
                lineTo(cx + crownW * 0.5f, crownY + crownW * 0.22f)
                close()
            }
            drawPath(cp, SharkGold)
            drawPath(cp, Color.White.copy(alpha = 0.75f), style = Stroke(width = w * 0.018f))
        }
    }
}

@Composable
fun OceanClanBackdrop(
    isArena: Boolean = false,
    timeSec: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Real underwater ocean photo background
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                id = if (isArena) com.example.R.drawable.img_biome_atlantis else com.example.R.drawable.bg_ocean_clean
            ),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Rich electric-blue / neon-purple tint matching the Clan mockups
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isArena) {
                        Brush.horizontalGradient(
                            0f to Color(0xCC00397A),
                            0.36f to Color(0xAA041E4A),
                            0.50f to Color(0xBB160E45),
                            0.66f to Color(0xAA2E076B),
                            1f to Color(0xCC4B0885)
                        )
                    } else {
                        Brush.verticalGradient(
                            0f to Color(0x99024A80),
                            0.42f to Color(0xB8041C42),
                            1f to Color(0xE0130736)
                        )
                    }
                )
        )
        // Volumetric god-rays, stadium spotlights (arena), and electric sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Top surface volumetric sun rays
            val rayAngles = listOf(-0.22f, -0.07f, 0.08f, 0.24f)
            rayAngles.forEachIndexed { idx, spread ->
                val sway = sin(timeSec * 0.45f + idx * 1.4f) * w * 0.018f
                val topX = w * 0.50f + spread * w * 0.25f + sway
                val topW = w * 0.065f
                val botX = w * 0.50f + spread * w * 1.25f + sway
                val botW = w * 0.16f
                val ray = Path().apply {
                    moveTo(topX - topW, 0f)
                    lineTo(topX + topW, 0f)
                    lineTo(botX + botW, h * 0.92f)
                    lineTo(botX - botW, h * 0.92f)
                    close()
                }
                drawPath(
                    path = ray,
                    brush = Brush.verticalGradient(
                        0f to Color(if (isArena && idx >= 2) 0x38D580FF else 0x3E7BF0FF),
                        0.65f to Color(if (isArena && idx >= 2) 0x10B040FF else 0x1200D4FF),
                        1f to Color.Transparent
                    )
                )
            }

            if (isArena) {
                // Cyan energy aura left & Neon Purple energy aura right
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x5500F0FF), Color.Transparent),
                        center = Offset(w * 0.18f, h * 0.50f),
                        radius = w * 0.36f
                    ),
                    center = Offset(w * 0.18f, h * 0.50f),
                    radius = w * 0.36f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x55D500FF), Color.Transparent),
                        center = Offset(w * 0.82f, h * 0.50f),
                        radius = w * 0.36f
                    ),
                    center = Offset(w * 0.82f, h * 0.50f),
                    radius = w * 0.36f
                )
                // Underwater stadium floodlights top-left & top-right
                listOf(Offset(w * 0.27f, h * 0.06f) to Color(0xFF9DF4FF), Offset(w * 0.73f, h * 0.06f) to Color(0xFFE7B3FF)).forEach { (pos, col) ->
                    drawCircle(
                        brush = Brush.radialGradient(listOf(col.copy(alpha = 0.65f), Color.Transparent), center = pos, radius = w * 0.09f),
                        center = pos,
                        radius = w * 0.09f
                    )
                    for (r in 0..1) {
                        for (c in -2..2) {
                            drawCircle(Color.White.copy(alpha = 0.9f), radius = 3.2f, center = Offset(pos.x + c * 9f, pos.y + r * 8f))
                        }
                    }
                }
                // Horizontal electric lightning crackling across the VS clash line
                val midY = h * 0.42f
                val pulse = 0.55f + 0.45f * sin(timeSec * 6f).coerceIn(0f, 1f)
                val boltLeft = Path().apply {
                    moveTo(w * 0.33f, midY - 12f)
                    lineTo(w * 0.39f, midY + 8f)
                    lineTo(w * 0.43f, midY - 10f)
                    lineTo(w * 0.48f, midY + 2f)
                }
                val boltRight = Path().apply {
                    moveTo(w * 0.67f, midY - 10f)
                    lineTo(w * 0.61f, midY + 9f)
                    lineTo(w * 0.57f, midY - 8f)
                    lineTo(w * 0.52f, midY + 2f)
                }
                drawPath(boltLeft, Color(0xFF00F0FF).copy(alpha = pulse), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
                drawPath(boltRight, Color(0xFFFF55FF).copy(alpha = pulse), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
fun ClanNeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    topColor: Color = Color(0xFF00C2FF),
    bottomColor: Color = Color(0xFF0057C2),
    borderColor: Color = Color(0xFF8BEAFF),
    height: Dp = 48.dp,
    fontSize: TextUnit = 13.sp,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (enabled) listOf(topColor, bottomColor)
                    else listOf(Color(0xFF283747), Color(0xFF1A252F))
                )
            )
            .border(
                1.8.dp,
                if (enabled) Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), borderColor, bottomColor))
                else Brush.verticalGradient(listOf(Color(0xFF5D6D7E), Color(0xFF3E4A56))),
                shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
    ) {
        // Glossy top specular sheen strip — matchParentSize prevents inflating Box width!
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.30f),
                            0.44f to Color.White.copy(alpha = 0.04f),
                            0.46f to Color.Transparent,
                            1f to Color.Transparent
                        )
                    )
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color.White else Color(0xFFAEB6BF),
                fontFamily = SharkDisplayFont,
                fontSize = fontSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Live scoreboard displayed at top-center throughout a Clan War match.
 */
@Composable
fun ClanWarLiveHud(
    war: ClanWarState,
    timeLeftSec: Float,
    lang: String,
    modifier: Modifier = Modifier
) {
    val themeA = clanThemeById(war.clanA.themeId)
    val themeB = clanThemeById(war.clanB.themeId)
    val mins = (timeLeftSec.coerceAtLeast(0f) / 60).toInt()
    val secs = (timeLeftSec.coerceAtLeast(0f) % 60).toInt()
    val roundsLeft = (war.settings.targetWins - maxOf(war.scoreA, war.scoreB)).coerceAtLeast(0)
    val leaderTag = when {
        war.scoreA > war.scoreB -> "◀ ${war.clanA.name.uppercase()}"
        war.scoreB > war.scoreA -> "${war.clanB.name.uppercase()} ▶"
        else -> if (lang == "EN") "TIED" else "EMPATE"
    }
    val pulse by rememberInfiniteTransition(label = "cw_hud").animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "cw_pulse"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .widthIn(min = 260.dp, max = 380.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xDD041A33), Color(0xEE0B102E), Color(0xDD1A0730))))
            .border(
                1.8.dp,
                Brush.horizontalGradient(listOf(themeA.primary, Color.White.copy(alpha = pulse), themeB.primary)),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Clan A
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ClanEmblemShield(war.clanA.emblem, themeA.primary, themeA.secondary, size = 24.dp, photoUri = war.clanA.photoUri)
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        war.clanA.name.take(10),
                        color = themeA.primary,
                        fontFamily = SharkDisplayFont,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                    Text(
                        "${war.liveMatchKillsA} KO",
                        color = Color(0xCCFFFFFF),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Score & Timer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xAA020B18))
                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    "${war.scoreA}  -  ${war.scoreB}",
                    color = Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 14.sp
                )
                Text(
                    "%d:%02d • META ${war.settings.targetWins}".format(mins, secs),
                    color = SharkGold,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Clan B
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        war.clanB.name.take(10),
                        color = themeB.primary,
                        fontFamily = SharkDisplayFont,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                    Text(
                        "${war.liveMatchKillsB} KO",
                        color = Color(0xCCFFFFFF),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                ClanEmblemShield(war.clanB.emblem, themeB.primary, themeB.secondary, size = 24.dp, photoUri = war.clanB.photoUri)
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (lang == "EN") "LEAD: $leaderTag • $roundsLeft WIN(S) LEFT"
            else "LÍDER: $leaderTag • FALTAN $roundsLeft VIC.",
            color = if (war.scoreA > war.scoreB) themeA.primary else if (war.scoreB > war.scoreA) themeB.primary else SharkCyan,
            fontSize = 8.sp,
            fontFamily = SharkHeadingFont,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * Spectacular Final Results Overlay for Clan War series completion.
 */
@Composable
fun ClanWarResultsOverlay(
    result: ClanWarResult,
    lang: String,
    onRematch: () -> Unit,
    onClose: () -> Unit
) {
    val themeA = clanThemeById(result.clanAThemeId)
    val themeB = clanThemeById(result.clanBThemeId)
    val winnerName = if (result.winnerIsA) result.clanAName else result.clanBName
    val loserName = if (result.winnerIsA) result.clanBName else result.clanAName
    val winnerColor = if (result.winnerIsA) themeA.primary else themeB.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDC020817))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0B224B), Color(0xFF040E22), Color(0xFF1A0A33))))
                .border(2.5.dp, Brush.horizontalGradient(listOf(themeA.primary, SharkGold, themeB.primary)), RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SharkGold, modifier = Modifier.size(30.dp))
                Text(
                    if (result.winnerIsA) {
                        if (lang == "EN") "CLAN VICTORY!" else "¡VICTORIA DE CLAN!"
                    } else {
                        if (lang == "EN") "CLAN WAR ENDED" else "FIN DE GUERRA DE CLANES"
                    },
                    color = SharkGold,
                    fontFamily = SharkDisplayFont,
                    fontSize = 22.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (lang == "EN") "Winner: $winnerName  •  Defeated: $loserName"
                else "Ganador: $winnerName  •  Perdedor: $loserName",
                color = winnerColor,
                fontFamily = SharkHeadingFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))
            // Scoreboard Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x99020D1F))
                    .border(1.2.dp, Color(0x44FFFFFF), RoundedCornerShape(14.dp))
                    .padding(vertical = 8.dp, horizontal = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClanEmblemShield(result.clanAEmblem, themeA.primary, themeA.secondary, size = 38.dp, showTopCrown = result.winnerIsA)
                    Text(result.clanAName, color = themeA.primary, fontFamily = SharkDisplayFont, fontSize = 14.sp)
                }
                Text(
                    "${result.finalScoreA}  -  ${result.finalScoreB}",
                    color = Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 28.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(result.clanBName, color = themeB.primary, fontFamily = SharkDisplayFont, fontSize = 14.sp)
                    ClanEmblemShield(result.clanBEmblem, themeB.primary, themeB.secondary, size = 38.dp, showTopCrown = !result.winnerIsA)
                }
            }

            Spacer(Modifier.height(10.dp))
            // MVP & Rewards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x88241442))
                        .border(1.2.dp, SharkGold, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text("👑 MVP", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 11.sp)
                    Text(result.mvpName, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 15.sp, maxLines = 1)
                    Text(result.mvpClan, color = SharkCyan, fontSize = 10.sp)
                }
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x8804253B))
                        .border(1.2.dp, SharkEmerald, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        if (lang == "EN") "REWARDS & RANKING" else "RECOMPENSAS Y RANKING",
                        color = SharkEmerald,
                        fontFamily = SharkDisplayFont,
                        fontSize = 10.sp
                    )
                    Text(
                        "🪙 +${result.rewardCoins}   💎 +${result.rewardGems}   🏆 +${result.rewardTrophies}",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Clan MMR: ${if (result.mmrDelta >= 0) "+" else ""}${result.mmrDelta}  •  +${result.clanXpGain} XP",
                        color = if (result.mmrDelta >= 0) SharkCyan else SharkRuby,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            // Top players mini table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x77020B18))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    if (lang == "EN") "TOP PLAYERS" else "MEJORES JUGADORES",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    fontFamily = SharkHeadingFont,
                    fontWeight = FontWeight.Bold
                )
                result.topPlayers.take(4).forEachIndexed { idx, p ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "#${idx + 1}  ${p.name} (${p.clanName})",
                            color = if (p.isTeamA) themeA.primary else themeB.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${p.kills} KO • ${p.score} pts",
                            color = TextPrimary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClanNeonButton(
                    text = if (lang == "EN") "REMATCH" else "REVANCHA",
                    icon = Icons.Rounded.Replay,
                    topColor = SharkPurple,
                    bottomColor = Color(0xFF4A009E),
                    borderColor = Color(0xFFE0B0FF),
                    modifier = Modifier.weight(1f),
                    testTag = "clan_war_rematch",
                    onClick = onRematch
                )
                ClanNeonButton(
                    text = if (lang == "EN") "BACK TO CLAN" else "VOLVER AL CLAN",
                    topColor = SharkEmerald,
                    bottomColor = Color(0xFF007B4F),
                    borderColor = Color(0xFFA7FFD6),
                    modifier = Modifier.weight(1f),
                    testTag = "clan_war_results_close",
                    onClick = onClose
                )
            }
        }
    }
}
