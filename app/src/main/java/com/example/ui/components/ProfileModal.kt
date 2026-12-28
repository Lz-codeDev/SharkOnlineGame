package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.net.Uri
import android.os.Build
import android.webkit.MimeTypeMap
import android.widget.ImageView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.game.sharkDrawableRes
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkGoldDark
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkPurple
import com.example.ui.theme.SharkPurpleDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

private fun copyBannerToInternalStorage(context: Context, uri: Uri, accountId: Int): String? {
    return runCatching {
        val mime = context.contentResolver.getType(uri)
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.lowercase()
            ?.takeIf { it in setOf("gif", "jpg", "jpeg", "png", "webp") } ?: "jpg"
        val dir = File(context.filesDir, "banners").apply { mkdirs() }
        val outFile = File(dir, "banner_${accountId}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        } ?: return null
        outFile.absolutePath
    }.getOrNull()
}

@Composable
fun ProfileModal(
    account: AccountEntity,
    lang: String,
    connectedEmail: String? = null,
    feedbackMessage: String? = null,
    onSaveDisplayName: (String) -> Unit,
    onSaveBanner: (String) -> Unit = {},
    onSwitchId: () -> Unit,
    onSignOut: () -> Unit = {},
    onOpenSharks: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activeShark = GameCatalog.sharkById(account.selectedSharkId)
    val league = GameCatalog.leagueForMmr(account.rankedMmr)
    val leagueName = if (lang == "EN") league.nameEn else league.nameEs
    val sharkName = if (lang == "EN") activeShark.nameEn else activeShark.nameEs
    val xpNeeded = GameCatalog.xpForLevel(account.level).coerceAtLeast(1)
    val xpProgress = (account.xp.toFloat() / xpNeeded).coerceIn(0f, 1f)
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val isVerifiedOrStaff = account.role.uppercase() in setOf("CREADOR", "STAFF", "MOD", "VIP")
    val displayTitle = account.displayName.ifBlank { account.username }

    var isEditing by remember { mutableStateOf(false) }
    var draftName by remember(account.displayName, account.username) {
        mutableStateOf(displayTitle)
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyBannerToInternalStorage(context, uri, account.id)
            if (!savedPath.isNullOrBlank()) {
                onSaveBanner(savedPath)
            }
        }
    }

    val customBannerFile = remember(account.bannerUri) {
        account.bannerUri.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }

    val cardShape = RoundedCornerShape(24.dp)
    val cardBorderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF4CE3FF),
            Color(0xFF1A7AD9),
            Color(0xFF4CE3FF),
            SharkGold.copy(alpha = 0.85f)
        ),
        start = Offset(0f, 0f),
        end = Offset(900f, 520f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8010A15))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .shadow(24.dp, cardShape, ambientColor = SharkCyan, spotColor = SharkCyan)
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF062544), Color(0xFF03152A), Color(0xFF020F1F))
                    )
                )
                .border(2.2.dp, cardBorderBrush, cardShape)
                .clickable(enabled = false) {}
        ) {
            // Hero underwater shark background header OR custom image/GIF banner
            if (customBannerFile != null) {
                AndroidView(
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                    },
                    update = { iv ->
                        val tagPath = iv.tag as? String
                        if (tagPath != customBannerFile.absolutePath) {
                            iv.tag = customBannerFile.absolutePath
                            runCatching {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                    val src = ImageDecoder.createSource(customBannerFile)
                                    val drawable = ImageDecoder.decodeDrawable(src)
                                    iv.setImageDrawable(drawable)
                                    if (drawable is AnimatedImageDrawable) drawable.start()
                                } else {
                                    val bmp = BitmapFactory.decodeFile(customBannerFile.absolutePath)
                                    iv.setImageBitmap(bmp)
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .align(Alignment.TopCenter)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.bg_menu_shark),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.58f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .align(Alignment.TopCenter)
                )
            }
            // Seamless vertical fade into the glass body
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x44031B36),
                            0.55f to Color(0x99041B33),
                            1f to Color(0xFF03152A)
                        )
                    )
            )
            // Subtle bottom-left golden corner sheen matching reference card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(SharkGold.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(120f, 900f),
                            radius = 560f
                        )
                    )
            )

            // Main scrollable card body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Banner Action Pill Row (top right, zero-permission Photo Picker for image/GIF)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xCC06284A))
                            .border(
                                1.2.dp,
                                if (account.bannerUnlocked) SharkCyan else SharkGold,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                bannerPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("btn_profile_banner_pick")
                    ) {
                        Icon(
                            Icons.Rounded.Image,
                            contentDescription = "Banner",
                            tint = if (account.bannerUnlocked) SharkCyan else SharkGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (account.bannerUnlocked) {
                                if (lang == "EN") "CHANGE BANNER (IMG/GIF)" else "CAMBIAR BANNER (IMG/GIF)"
                            } else {
                                if (lang == "EN") "BANNER IMG/GIF • 1,000" else "BANNER IMG/GIF • 1,000"
                            },
                            color = Color.White,
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (!account.bannerUnlocked) {
                            Icon(
                                Icons.Rounded.Diamond,
                                contentDescription = null,
                                tint = Color(0xFF40C4FF),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                if (!feedbackMessage.isNullOrBlank()) {
                    Text(
                        text = feedbackMessage,
                        color = SharkGold,
                        fontFamily = SharkHeadingFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                // TOP HERO IDENTITY ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Golden Double-Ring Circular Shark Avatar
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(92.dp)
                                .shadow(14.dp, CircleShape, ambientColor = SharkGold, spotColor = SharkGold)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(
                                            SharkGold,
                                            Color(0xFFFFF5B8),
                                            SharkGoldDark,
                                            SharkGold,
                                            Color(0xFFFFEC8B),
                                            SharkGold
                                        )
                                    )
                                )
                                .padding(4.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFF0E4F7E), Color(0xFF03192D))
                                        )
                                    )
                                    .border(2.dp, Color(0xFFFFF1A8), CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = sharkDrawableRes(activeShark.id)),
                                    contentDescription = sharkName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                )
                            }
                        }

                        // Name + Verified badge + @handle + subtitle
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = displayTitle,
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 24.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isVerifiedOrStaff) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Verificado",
                                        tint = Color(0xFF39B7FF),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "@${account.username.lowercase()}",
                                    color = Color(0xFFCFE8FF),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                AnimatedRoleTagBadge(
                                    role = account.role,
                                    customTag = account.customTag,
                                    compact = true
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$sharkName  •  $leagueName",
                                color = TextSecondary,
                                fontFamily = SharkHeadingFont,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (!connectedEmail.isNullOrBlank()) Color(0xAA06281A) else Color(0xAA3A2200))
                                    .border(
                                        1.dp,
                                        if (!connectedEmail.isNullOrBlank()) SharkEmerald else SharkGold,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (connectedEmail.isNullOrBlank()) {
                                            onDismiss()
                                            onSwitchId()
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = "Correo",
                                    tint = if (!connectedEmail.isNullOrBlank()) SharkEmerald else SharkGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (!connectedEmail.isNullOrBlank()) {
                                        "${if (lang == "EN") "Email" else "Correo"}: $connectedEmail"
                                    } else {
                                        if (lang == "EN") "Email: Not linked (tap)" else "Correo: Sin vincular (toca)"
                                    },
                                    color = if (!connectedEmail.isNullOrBlank()) Color(0xFFCFFFE0) else SharkGold,
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Right side: Golden Rank Shield Crest + Close icon
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RankShieldCrest(
                            leagueName = leagueName.uppercase(),
                            lang = lang,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_close_btn")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = if (lang == "EN") "Close profile" else "Cerrar perfil",
                                tint = Color(0xFFBFE6FF),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // LEVEL + RANK PILL + XP COUNTER & BAR
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Level Pill
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xCC062848))
                                    .border(1.4.dp, SharkCyan.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (lang == "EN") "Level: " else "Nivel: ",
                                    color = Color(0xFFD6EEFF),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${account.level}",
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 15.sp
                                )
                            }

                            // Gold Rank Pill
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xCC2A1B00))
                                    .border(1.3.dp, SharkGold.copy(alpha = 0.9f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = SharkGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${if (lang == "EN") "Rank" else "Rango"}: ${leagueName.uppercase()}",
                                    color = Color(0xFFFFE082),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "${account.xp} / $xpNeeded XP",
                            color = Color(0xFFE3F4FF),
                            fontFamily = SharkHeadingFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Glowing XP Bar with XP badge on right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF041425))
                                .border(1.dp, SharkCyan.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpProgress.coerceAtLeast(0.03f))
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF00A8FF),
                                                Color(0xFF56ECFF),
                                                Color(0xFFFFFFFF)
                                            )
                                        )
                                    )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xDD0A3764))
                                .border(1.dp, SharkCyan.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "XP",
                                color = Color.White,
                                fontFamily = SharkDisplayFont,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }

                // Inline editable display name field (revealed by tapping EDITAR PERFIL)
                AnimatedVisibility(visible = isEditing) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        label = {
                            Text(
                                if (lang == "EN") "Display Name" else "Nuevo nombre visible",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SharkCyan,
                            unfocusedBorderColor = GlassPanelBorder,
                            focusedContainerColor = Color(0xCC021222),
                            unfocusedContainerColor = Color(0xCC021222)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                }

                // 3 STAT TILES: Kills, Victorias, Tiburón Equipado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Kills tile
                    ProfileStatTile(
                        modifier = Modifier.weight(0.85f),
                        label = "Kills",
                        value = numFmt.format(account.kills),
                        accentColor = Color(0xFFFF5A52),
                        iconContent = {
                            CrossedSwordsIcon(modifier = Modifier.size(30.dp))
                        }
                    )

                    // Victorias tile
                    ProfileStatTile(
                        modifier = Modifier.weight(0.85f),
                        label = if (lang == "EN") "Wins" else "Victorias",
                        value = numFmt.format(account.wins),
                        accentColor = SharkGold,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = SharkGold,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    )

                    // Equipped Shark tile (clickable to open shop/sharks)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xCC072A4D), Color(0xCC041B33))
                                )
                            )
                            .border(1.2.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .clickable {
                                onDismiss()
                                onOpenSharks()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("profile_equipped_shark_card")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(width = 62.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFF0E5380), Color(0xFF03182B))
                                        )
                                    )
                                    .border(1.dp, SharkCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = sharkDrawableRes(activeShark.id)),
                                    contentDescription = sharkName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = if (lang == "EN") "Equipped Shark" else "Tiburón Equipado",
                                    color = TextSecondary,
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = sharkName,
                                    color = TextPrimary,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF8CD9FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 4 GLOSSY BOTTOM BUTTONS: GUARDAR, CAMBIAR, EDITAR, SALIR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlossyMenuButton(
                        text = if (lang == "EN") "SAVE" else "GUARDAR",
                        icon = Icons.Rounded.Check,
                        topColor = SharkEmerald,
                        bottomColor = SharkEmeraldDark,
                        borderColor = Color(0xFFA7FFC0),
                        height = 48.dp,
                        fontSize = 11.5.sp,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_save_name",
                        onClick = {
                            if (draftName.trim().isNotEmpty()) {
                                onSaveDisplayName(draftName.trim())
                            }
                            isEditing = false
                            onDismiss()
                        }
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "ACCOUNT" else "CUENTA",
                        icon = Icons.Rounded.Badge,
                        topColor = Color(0xFF1AA7FF),
                        bottomColor = SharkCyanDark,
                        borderColor = Color(0xFF9DE6FF),
                        height = 48.dp,
                        fontSize = 11.5.sp,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_switch_account",
                        onClick = {
                            onDismiss()
                            onSwitchId()
                        }
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "EDIT" else "EDITAR",
                        icon = Icons.Rounded.Edit,
                        topColor = SharkPurple,
                        bottomColor = SharkPurpleDark,
                        borderColor = Color(0xFFE0B0FF),
                        height = 48.dp,
                        fontSize = 11.5.sp,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_edit_toggle",
                        onClick = {
                            isEditing = !isEditing
                        }
                    )
                    GlossyMenuButton(
                        text = if (lang == "EN") "LOG OUT" else "SALIR",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        topColor = Color(0xFFE53935),
                        bottomColor = Color(0xFF8E0000),
                        borderColor = Color(0xFFFF9E9E),
                        height = 48.dp,
                        fontSize = 11.5.sp,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_sign_out",
                        onClick = {
                            onDismiss()
                            onSignOut()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accentColor: Color,
    iconContent: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xCC062646), Color(0xCC04172B))
                )
            )
            .border(1.2.dp, SharkCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.14f))
        ) {
            iconContent()
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                color = TextSecondary,
                fontFamily = SharkHeadingFont,
                fontSize = 10.5.sp,
                maxLines = 1
            )
            Text(
                text = value,
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 18.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RankShieldCrest(
    leagueName: String,
    lang: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        // Golden vector shield emblem
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val shield = Path().apply {
                    moveTo(w * 0.5f, h * 0.06f)
                    lineTo(w * 0.90f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.66f)
                    lineTo(w * 0.5f, h * 0.94f)
                    lineTo(w * 0.16f, h * 0.66f)
                    lineTo(w * 0.10f, h * 0.22f)
                    close()
                }
                drawPath(
                    path = shield,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFF3A1), SharkGold, SharkGoldDark)
                    )
                )
                val inner = Path().apply {
                    moveTo(w * 0.5f, h * 0.18f)
                    lineTo(w * 0.78f, h * 0.30f)
                    lineTo(w * 0.73f, h * 0.62f)
                    lineTo(w * 0.5f, h * 0.82f)
                    lineTo(w * 0.27f, h * 0.62f)
                    lineTo(w * 0.22f, h * 0.30f)
                    close()
                }
                drawPath(
                    path = inner,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF8C5600), Color(0xFF3E2200))
                    )
                )
                // Mini shark fin emblem silhouette inside shield
                val fin = Path().apply {
                    moveTo(w * 0.32f, h * 0.64f)
                    quadraticTo(w * 0.44f, h * 0.30f, w * 0.66f, h * 0.28f)
                    quadraticTo(w * 0.56f, h * 0.48f, w * 0.68f, h * 0.64f)
                    close()
                }
                drawPath(
                    path = fin,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFF8C2), SharkGold)
                    )
                )
            }
        }
        Column {
            Text(
                text = if (lang == "EN") "RANK" else "RANGO",
                color = Color(0xFFB7D8F2),
                fontFamily = SharkHeadingFont,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = leagueName,
                color = Color(0xFFFFE57F),
                fontFamily = SharkDisplayFont,
                fontSize = 15.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CrossedSwordsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bladeColor = Color(0xFFFF5252)
        val hiltColor = Color(0xFFFFB74D)
        drawLine(
            color = bladeColor,
            start = Offset(w * 0.20f, h * 0.16f),
            end = Offset(w * 0.78f, h * 0.76f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = bladeColor,
            start = Offset(w * 0.80f, h * 0.16f),
            end = Offset(w * 0.22f, h * 0.76f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        // Guards
        drawLine(
            color = hiltColor,
            start = Offset(w * 0.18f, h * 0.62f),
            end = Offset(w * 0.36f, h * 0.80f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = hiltColor,
            start = Offset(w * 0.82f, h * 0.62f),
            end = Offset(w * 0.64f, h * 0.80f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
    }
}
