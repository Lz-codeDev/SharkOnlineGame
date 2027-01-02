package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameCatalog
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

enum class BannerUploadKind { IMAGE, GIF }

@Composable
fun ChangeBannerModal(
    lang: String,
    currentGems: Int,
    bannerUnlocked: Boolean,
    priceGems: Int = GameCatalog.BANNER_PRICE_GEMS,
    onPickImage: () -> Unit,
    onPickGif: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    var selectedKind by remember { mutableStateOf(BannerUploadKind.IMAGE) }
    var gateError by remember { mutableStateOf<String?>(null) }

    val frameShape = RoundedCornerShape(22.dp)
    val frameBorder = Brush.linearGradient(
        colors = listOf(Color(0xFF00E5FF), Color(0xFFB537FF), Color(0xFFFF2BD6), Color(0xFF00E5FF)),
        start = Offset(0f, 0f),
        end = Offset(720f, 420f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD4010712))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .shadow(26.dp, frameShape, ambientColor = Color(0xFFAA00FF), spotColor = Color(0xFF00E5FF))
                .clip(frameShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF8091E3A), Color(0xF8051226), Color(0xFC0A0820))
                    )
                )
                .border(2.2.dp, frameBorder, frameShape)
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("change_banner_modal"),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF6A1B9A), Color(0xFF00838F))))
                        .border(1.2.dp, SharkCyan, RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = Color(0xFF64E8FF), modifier = Modifier.size(20.dp))
                    Text(
                        text = if (lang == "EN") "CHANGE BANNER" else "CAMBIAR BANNER",
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 18.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("change_banner_close_btn")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFD500F9), Color(0xFFFF1744))))
                            .border(1.4.dp, Color(0xFFFFB2FF), CircleShape)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Two Banner Options: 1. BANNER IMAGEN & 2. BANNER GIF
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BannerOptionCard(
                    modifier = Modifier.weight(1f),
                    title = if (lang == "EN") "1. IMAGE BANNER" else "1. BANNER IMAGEN",
                    subtitle = if (lang == "EN") "Upload your image" else "Subir tu imagen",
                    isGif = false,
                    selected = selectedKind == BannerUploadKind.IMAGE,
                    accentColor = Color(0xFF00E5FF),
                    secondaryAccent = Color(0xFF0077FF),
                    testTag = "banner_option_image",
                    onClick = {
                        selectedKind = BannerUploadKind.IMAGE
                        gateError = null
                    }
                )
                BannerOptionCard(
                    modifier = Modifier.weight(1f),
                    title = if (lang == "EN") "2. GIF BANNER" else "2. BANNER GIF",
                    subtitle = if (lang == "EN") "Upload animated GIF" else "Subir tu GIF animado",
                    isGif = true,
                    selected = selectedKind == BannerUploadKind.GIF,
                    accentColor = Color(0xFFFF2BD6),
                    secondaryAccent = Color(0xFF9C27B0),
                    testTag = "banner_option_gif",
                    onClick = {
                        selectedKind = BannerUploadKind.GIF
                        gateError = null
                    }
                )
            }

            // Price vs Current Gems readout (700 GEMAS!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xCC0D2342), Color(0xCC1B1040))
                        )
                    )
                    .border(
                        1.4.dp,
                        Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFFFF2BD6))),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Canvas(modifier = Modifier.size(28.dp)) {
                        val w = size.width
                        val h = size.height
                        val p = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.5f, 0f)
                            lineTo(w, h * 0.36f)
                            lineTo(w * 0.5f, h)
                            lineTo(0f, h * 0.36f)
                            close()
                        }
                        drawPath(
                            p,
                            brush = Brush.linearGradient(
                                listOf(Color(0xFF80F3FF), Color(0xFFD500F9), Color(0xFFFF4081))
                            )
                        )
                    }
                    Column {
                        Text(
                            text = if (bannerUnlocked) {
                                if (lang == "EN") "UNLOCKED" else "DESBLOQUEADO"
                            } else {
                                "${numFmt.format(priceGems)}"
                            },
                            color = if (bannerUnlocked) SharkEmerald else Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = if (bannerUnlocked) 14.sp else 18.sp
                        )
                        Text(
                            text = if (bannerUnlocked) {
                                if (lang == "EN") "Free changes" else "Cambios gratis"
                            } else {
                                if (lang == "EN") "GEMS" else "GEMAS"
                            },
                            color = if (bannerUnlocked) Color(0xFFB9F6CA) else Color(0xFF9BE7FF),
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color(0x55FFFFFF))
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (lang == "EN") "Your Gems" else "Tus Gemas",
                        color = TextSecondary,
                        fontFamily = SharkHeadingFont,
                        fontSize = 10.5.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = numFmt.format(currentGems),
                            color = if (bannerUnlocked || currentGems >= priceGems) Color(0xFF80F8FF) else Color(0xFFFF8A80),
                            fontFamily = SharkDisplayFont,
                            fontSize = 17.sp
                        )
                        Icon(
                            Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = Color(0xFF40C4FF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (!gateError.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xEE4A0B18))
                        .border(1.2.dp, Color(0xFFFF5252), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("change_banner_error")
                ) {
                    Text(
                        text = gateError.orEmpty(),
                        color = Color(0xFFFFCDD2),
                        fontFamily = SharkHeadingFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Primary glowing Buy / Upload CTA
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shadow(14.dp, RoundedCornerShape(14.dp), ambientColor = Color(0xFFFF2BD6), spotColor = Color(0xFF00E5FF))
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (bannerUnlocked) listOf(Color(0xFF00C853), Color(0xFF00B0FF), Color(0xFF651FFF))
                            else listOf(Color(0xFFFF2BD6), Color(0xFFFF4081), Color(0xFFFF7043))
                        )
                    )
                    .border(
                        1.6.dp,
                        Brush.horizontalGradient(listOf(Color(0xFFFFFFFF), SharkGold, Color(0xFF80F3FF))),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable {
                        if (!bannerUnlocked && currentGems < priceGems) {
                            gateError = if (lang == "EN") {
                                "You need ${numFmt.format(priceGems)} gems to unlock custom banners (you have ${numFmt.format(currentGems)})."
                            } else {
                                "Necesitas ${numFmt.format(priceGems)} gemas para desbloquear tu banner (tienes ${numFmt.format(currentGems)})."
                            }
                        } else {
                            gateError = null
                            if (selectedKind == BannerUploadKind.GIF) onPickGif() else onPickImage()
                        }
                    }
                    .testTag("change_banner_confirm_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (bannerUnlocked) {
                            if (selectedKind == BannerUploadKind.GIF) Icons.Rounded.GifBox else Icons.Rounded.AddPhotoAlternate
                        } else Icons.Rounded.Diamond,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when {
                            bannerUnlocked && selectedKind == BannerUploadKind.GIF ->
                                if (lang == "EN") "UPLOAD GIF BANNER" else "SUBIR BANNER GIF"
                            bannerUnlocked ->
                                if (lang == "EN") "UPLOAD IMAGE BANNER" else "SUBIR BANNER IMAGEN"
                            else ->
                                if (lang == "EN") "BUY WITH ${numFmt.format(priceGems)} GEMS" else "COMPRAR CON ${numFmt.format(priceGems)} GEMAS"
                        },
                        color = Color.White,
                        fontFamily = SharkDisplayFont,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Cancel button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x99162040))
                    .border(1.2.dp, Color(0xFF9C27B0).copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onDismiss)
                    .testTag("change_banner_cancel_btn")
            ) {
                Text(
                    text = if (lang == "EN") "CANCEL" else "CANCELAR",
                    color = Color(0xFFE1F5FE),
                    fontFamily = SharkDisplayFont,
                    fontSize = 13.sp
                )
            }

            // Footer info note
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (lang == "EN") "Your banner will be visible in your profile and lobby."
                    else "Tu banner se verá en tu perfil y en el lobby.",
                    color = Color(0xFFCDE9FF),
                    fontFamily = SharkHeadingFont,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun BannerOptionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    isGif: Boolean,
    selected: Boolean,
    accentColor: Color,
    secondaryAccent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = if (selected) 0.24f else 0.10f),
                        Color(0xEE07172E)
                    )
                )
            )
            .border(
                width = if (selected) 2.2.dp else 1.2.dp,
                color = if (selected) accentColor else accentColor.copy(alpha = 0.45f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(7.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
        ) {
            Image(
                painter = painterResource(
                    id = if (isGif) R.drawable.bg_creator_shark else R.drawable.bg_menu_shark
                ),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                secondaryAccent.copy(alpha = if (isGif) 0.28f else 0.12f),
                                Color(0x88031122)
                            )
                        )
                    )
            )
            if (isGif) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xDD9C27B0))
                        .border(1.dp, Color(0xFFFF80AB), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("GIF", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xCCFF2BD6))
                        .border(1.5.dp, Color.White, CircleShape)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
            if (selected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .border(1.2.dp, Color.White, CircleShape)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF041426), modifier = Modifier.size(14.dp))
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.22f))
                    .border(1.2.dp, accentColor, CircleShape)
            ) {
                Icon(
                    imageVector = if (isGif) Icons.Rounded.GifBox else Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontFamily = SharkDisplayFont,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontFamily = SharkHeadingFont,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
