package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.net.Uri
import android.os.Build
import android.util.Base64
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
import androidx.compose.material.icons.rounded.PersonAdd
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
import androidx.compose.ui.graphics.asImageBitmap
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
import com.example.game.sharkOrMutationDrawableRes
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
import java.io.ByteArrayOutputStream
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

private val COUNTRY_OPTIONS = listOf(
    "Países Bajos" to "🇳🇱",
    "México" to "🇲🇽",
    "España" to "🇪🇸",
    "Argentina" to "🇦🇷",
    "Colombia" to "🇨🇴",
    "Chile" to "🇨🇱",
    "Perú" to "🇵🇪",
    "Estados Unidos" to "🇺🇸",
    "Brasil" to "🇧🇷",
    "Venezuela" to "🇻🇪",
    "Ecuador" to "🇪🇨",
    "Uruguay" to "🇺🇾",
    "Bolivia" to "🇧🇴",
    "Paraguay" to "🇵🇾",
    "Guatemala" to "🇬🇹",
    "Costa Rica" to "🇨🇷",
    "Panamá" to "🇵🇦",
    "Rep. Dominicana" to "🇩🇴",
    "Canadá" to "🇨🇦",
    "Francia" to "🇫🇷",
    "Alemania" to "🇩🇪",
    "Reino Unido" to "🇬🇧",
    "Italia" to "🇮🇹",
    "Portugal" to "🇵🇹",
    "Japón" to "🇯🇵",
    "Corea del Sur" to "🇰🇷",
    "Australia" to "🇦🇺"
)

private fun flagForCountry(country: String): String {
    val clean = country.trim()
    if (clean.isBlank()) return "🌍"
    return COUNTRY_OPTIONS.firstOrNull { it.first.equals(clean, ignoreCase = true) }?.second ?: "🌍"
}

private fun encodeBannerThumbnailFromFile(file: File): String {
    return runCatching {
        if (!file.exists()) return ""
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val raw: Bitmap = if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            var sample = 1
            while (bounds.outWidth / sample > 1080 || bounds.outHeight / sample > 640) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } else {
            null
        } ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                val src = ImageDecoder.createSource(file)
                ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                    val w = info.size.width.coerceAtLeast(1)
                    val h = info.size.height.coerceAtLeast(1)
                    val ratio = minOf(640f / w, 320f / h, 1f)
                    decoder.setTargetSize(
                        (w * ratio).toInt().coerceAtLeast(1),
                        (h * ratio).toInt().coerceAtLeast(1)
                    )
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            }.getOrNull()
        } else {
            null
        } ?: return ""

        val targetSizes = listOf(480 to 192, 384 to 154, 320 to 128, 260 to 104, 200 to 80, 160 to 64)
        var bestBytes: ByteArray? = null
        var smallestBytes: ByteArray? = null
        for ((maxW, maxH) in targetSizes) {
            val ratio = minOf(
                maxW.toFloat() / raw.width.coerceAtLeast(1),
                maxH.toFloat() / raw.height.coerceAtLeast(1),
                1f
            )
            val scaled = if (ratio < 1f) {
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * ratio).toInt().coerceAtLeast(1),
                    (raw.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else raw
            var quality = 78
            while (quality >= 18) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val bytes = out.toByteArray()
                if (smallestBytes == null || bytes.size < smallestBytes.size) {
                    smallestBytes = bytes
                }
                if (bytes.size <= 98_000) {
                    bestBytes = bytes
                    break
                }
                quality -= 12
            }
            if (scaled !== raw) scaled.recycle()
            if (bestBytes != null) break
        }
        raw.recycle()
        val chosen = bestBytes ?: smallestBytes?.takeIf { it.size <= 102_000 }
        chosen?.let { Base64.encodeToString(it, Base64.NO_WRAP) }.orEmpty()
    }.getOrDefault("")
}

@Composable
fun ProfileModal(
    account: AccountEntity,
    lang: String,
    connectedEmail: String? = null,
    feedbackMessage: String? = null,
    offlineNotice: String? = null,
    isReadOnly: Boolean = false,
    isFriend: Boolean = false,
    friendStatus: FriendRelationStatus = if (isFriend) FriendRelationStatus.ACCEPTED else FriendRelationStatus.NONE,
    onToggleFriend: (() -> Unit)? = null,
    onAcceptFriend: (() -> Unit)? = null,
    onRejectFriend: (() -> Unit)? = null,
    maskedEmailOverride: String? = null,
    onSaveDisplayName: (String) -> Unit = {},
    onSaveCountry: (String) -> Unit = {},
    onSaveBanner: (String, String) -> Unit = { _, _ -> },
    onSelectOrBuyRankTitle: (String) -> Unit = {},
    onSwitchId: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onOpenSharks: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activeShark = GameCatalog.sharkById(account.selectedSharkId)
    val rankSpec = GameCatalog.resolvedRankTitle(account)
    val rankTitleName = if (lang == "EN") rankSpec.nameEn else rankSpec.nameEs
    val sharkName = if (lang == "EN") activeShark.nameEn else activeShark.nameEs
    val xpNeeded = GameCatalog.xpForLevel(account.level).coerceAtLeast(1)
    val xpProgress = (account.xp.toFloat() / xpNeeded).coerceIn(0f, 1f)
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val isVerifiedOrStaff = account.role.uppercase() in setOf("CREADOR", "STAFF", "GM", "MOD", "VIP")
    val displayTitle = account.displayName.ifBlank { account.username }

    var isEditing by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showRankPicker by remember { mutableStateOf(false) }
    var bannerGateError by remember { mutableStateOf<String?>(null) }
    val isBotAccount = remember(account.username, account.displayName) {
        val knownBots = setOf(
            "xx_destructor_xx", "shadowjaws", "lareinadelmar",
            "marina_22", "elpaco", "alexshark", "tiburonking",
            "sharkonline", "abismal_99", "neptuno_pro"
        )
        account.username.lowercase() in knownBots || account.displayName.lowercase() in knownBots
    }
    var draftName by remember(account.displayName, account.username) {
        mutableStateOf(displayTitle)
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyBannerToInternalStorage(context, uri, account.id)
            if (!savedPath.isNullOrBlank()) {
                val base64Thumb = encodeBannerThumbnailFromFile(File(savedPath))
                onSaveBanner(savedPath, base64Thumb)
            }
        }
    }

    val customBannerFile = remember(account.bannerUri) {
        account.bannerUri.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }
    val cloudBannerBitmap = remember(account.bannerBase64) {
        val rawB64 = account.bannerBase64.substringAfter("base64,").trim()
        if (rawB64.isNotBlank()) {
            runCatching {
                val decoded = runCatching { Base64.decode(rawB64, Base64.NO_WRAP) }
                    .getOrElse { Base64.decode(rawB64, Base64.DEFAULT) }
                BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
            }.getOrNull()
        } else null
    }
    val hasCustomBanner = customBannerFile != null || cloudBannerBitmap != null
    val isCreator = account.role.equals("CREADOR", ignoreCase = true)
    val hasFlames = account.level >= 50 || isCreator
    val shownEmail = if (isReadOnly) {
        maskedEmailOverride?.takeIf { it.isNotBlank() }
            ?: account.maskedEmail.takeIf { it.isNotBlank() }
            ?: com.example.firebase.maskEmail(connectedEmail).takeIf { it.isNotBlank() }
    } else {
        connectedEmail?.takeIf { it.isNotBlank() }
    }

    val cardShape = RoundedCornerShape(24.dp)
    val cardBorderBrush = if (hasFlames) {
        Brush.linearGradient(
            colors = if (isCreator) listOf(Color(0xFFD500F9), Color(0xFFFF2BD6), SharkGold, Color(0xFF00E5FF), Color(0xFFD500F9))
            else listOf(Color(0xFFFF3D00), Color(0xFFFFAB00), Color(0xFFFF1744), SharkGold),
            start = Offset(0f, 0f),
            end = Offset(900f, 520f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFF4CE3FF), Color(0xFF1A7AD9), Color(0xFF4CE3FF), SharkGold.copy(alpha = 0.85f)),
            start = Offset(0f, 0f),
            end = Offset(900f, 520f)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8010A15))
            .clickable { onDismiss() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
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
            // Hero underwater shark background header OR custom local/cloud image/GIF banner — VIVID FULL-CARD VISIBILITY!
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
                    modifier = Modifier.matchParentSize()
                )
            } else if (cloudBannerBitmap != null) {
                Image(
                    bitmap = cloudBannerBitmap,
                    contentDescription = "Banner del jugador",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.bg_menu_shark),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.72f,
                    modifier = Modifier.matchParentSize()
                )
            }
            // Light readability scrim — keeps custom banner BRIGHT and crystal-clear!
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to if (hasCustomBanner) Color(0x28020B18) else Color(0x38031B36),
                            0.48f to if (hasCustomBanner) Color(0x5A030E20) else Color(0x88041B33),
                            1f to if (hasCustomBanner) Color(0xB8030A18) else Color(0xE803152A)
                        )
                    )
            )
            // Legendary purple/gold energy glow for Level 50+ or Creator
            if (hasFlames) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    (if (isCreator) Color(0xFFD500F9) else Color(0xFFFF5722)).copy(alpha = 0.24f),
                                    Color.Transparent
                                ),
                                center = Offset(140f, 160f),
                                radius = 480f
                            )
                        )
                )
            }

            // Main scrollable card body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Top row: Creator welcome badge (left) + Banner Action Pill (right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isCreator) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xDD2B0747), Color(0xDD4E1478))
                                    )
                                )
                                .border(1.2.dp, SharkGold, RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (lang == "EN") "Welcome Creator $displayTitle! 👑" else "¡Bienvenido Creador $displayTitle! 👑",
                                color = Color(0xFFFFF59D),
                                fontFamily = SharkHeadingFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (!isReadOnly) {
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
                                    if (!account.bannerUnlocked && account.gems < GameCatalog.BANNER_PRICE_GEMS) {
                                        bannerGateError = if (lang == "EN") {
                                            "You need ${numFmt.format(GameCatalog.BANNER_PRICE_GEMS)} gems to unlock custom banners (you have ${numFmt.format(account.gems)})."
                                        } else {
                                            "Necesitas ${numFmt.format(GameCatalog.BANNER_PRICE_GEMS)} gemas para desbloquear el banner (tienes ${numFmt.format(account.gems)})."
                                        }
                                    } else {
                                        bannerGateError = null
                                        bannerPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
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
                                    "BANNER IMG/GIF • ${numFmt.format(GameCatalog.BANNER_PRICE_GEMS)}"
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
                }
                if (!offlineNotice.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xCC3B2200))
                            .border(1.dp, SharkGold.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = offlineNotice,
                            color = Color(0xFFFFE082),
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!bannerGateError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xDD440B14))
                            .border(1.2.dp, Color(0xFFFF5252), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("profile_banner_gate_error")
                    ) {
                        Text(
                            text = bannerGateError.orEmpty(),
                            color = Color(0xFFFFCDD2),
                            fontFamily = SharkHeadingFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (!feedbackMessage.isNullOrBlank()) {
                    Text(
                        text = feedbackMessage,
                        color = SharkGold,
                        fontFamily = SharkHeadingFont,
                        fontSize = 10.5.sp,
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
                        // Golden Double-Ring Circular Shark Avatar with tier-matched animated aura (kept compact so it never covers the banner!)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(if (hasFlames) 94.dp else 82.dp)
                        ) {
                            ProfileFlameAvatarRing(
                                isCreator = isCreator,
                                hasFlames = hasFlames,
                                level = account.level,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(top = if (isCreator) 6.dp else 0.dp)
                                    .size(if (hasFlames) 68.dp else 72.dp)
                                    .shadow(
                                        elevation = 14.dp,
                                        shape = CircleShape,
                                        ambientColor = if (isCreator) Color(0xFFFF2BD6) else SharkGold,
                                        spotColor = if (isCreator) Color(0xFFFF6D00) else SharkGold
                                    )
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
                                        painter = painterResource(id = sharkOrMutationDrawableRes(activeShark.id, account.selectedMutationId)),
                                        contentDescription = sharkName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(5.dp)
                                    )
                                }
                            }
                        }

                        // Name + Verified badge + @handle + subtitle (subtle scrim over custom banner)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (hasCustomBanner) {
                                        Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0x99020D1A))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    } else Modifier
                                )
                        ) {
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
                                text = if (isBotAccount) sharkName else "$sharkName  •  $rankTitleName",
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
                                    .background(if (!shownEmail.isNullOrBlank()) Color(0xAA06281A) else Color(0xAA3A2200))
                                    .border(
                                        1.dp,
                                        if (!shownEmail.isNullOrBlank()) SharkEmerald else SharkGold,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable(enabled = !isReadOnly && shownEmail.isNullOrBlank()) {
                                        onDismiss()
                                        onSwitchId()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = "Correo",
                                    tint = if (!shownEmail.isNullOrBlank()) SharkEmerald else SharkGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (!shownEmail.isNullOrBlank()) {
                                        "${if (lang == "EN") "Email" else "Correo"}: $shownEmail"
                                    } else if (isReadOnly) {
                                        if (lang == "EN") "Email: Hidden" else "Correo: Privado"
                                    } else {
                                        if (lang == "EN") "Email: Not linked (tap)" else "Correo: Sin vincular (toca)"
                                    },
                                    color = if (!shownEmail.isNullOrBlank()) Color(0xFFCFFFE0) else SharkGold,
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            // Country (País) Selector Pill right under Email (matching reference!)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xB8190A2E))
                                    .border(
                                        1.dp,
                                        if (isCreator) Color(0xFFD500F9) else SharkCyan.copy(alpha = 0.7f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(enabled = !isReadOnly) { showCountryPicker = true }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                    .testTag("profile_country_pill")
                            ) {
                                Text(
                                    text = flagForCountry(account.country),
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = if (account.country.isNotBlank()) {
                                        "${if (lang == "EN") "Country" else "País"}: ${account.country}"
                                    } else {
                                        if (lang == "EN") "Country: Select" else "País: Elegir"
                                    },
                                    color = Color(0xFFF3E5F5),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!isReadOnly) {
                                    Text(
                                        text = "▾",
                                        color = Color(0xFFE0A8FF),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Right side: Animated Ornate Winged Rank Crest + Flare Plaque + Close icon
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        AnimatedRankCrestAndPlaque(
                            spec = rankSpec,
                            lang = lang,
                            canChange = !isReadOnly,
                            onClick = if (!isReadOnly) { { showRankPicker = true } } else null,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_close_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC06223C))
                                    .border(1.dp, SharkCyan.copy(alpha = 0.7f), CircleShape)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = if (lang == "EN") "Close profile" else "Cerrar perfil",
                                    tint = Color(0xFFDFF4FF),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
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
                            // Level Pill placed cleanly in the lower row so it never floats over the banner!
                            FlameLevelPill(level = account.level, lang = lang, isCreator = isCreator)

                            // Gold Rank Pill (omitted for NPC bots!)
                            if (!isBotAccount) {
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
                                        text = "${if (lang == "EN") "Rank" else "Rango"}: ${rankTitleName.uppercase()}",
                                        color = rankSpec.accentColor,
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (account.ancientMegalodonBadge) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xDD04283D))
                                        .border(1.4.dp, Color(0xFF00E5FF), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                        .testTag("profile_ancient_megalodon_badge")
                                ) {
                                    Text(
                                        text = if (lang == "EN") "🔱 Ancient Megalodon" else "🔱 Megalodón Antiguo",
                                        color = Color(0xFFFFD54F),
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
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
                                .height(13.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF0A0A1A))
                                .border(
                                    1.2.dp,
                                    if (hasFlames) SharkGold.copy(alpha = 0.8f) else SharkCyan.copy(alpha = 0.55f),
                                    RoundedCornerShape(7.dp)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpProgress.coerceAtLeast(0.04f))
                                    .height(13.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            if (hasFlames) {
                                                listOf(
                                                    Color(0xFFFF6D00),
                                                    Color(0xFFFFD54F),
                                                    Color(0xFFFFF9C4)
                                                )
                                            } else {
                                                listOf(
                                                    Color(0xFF00A8FF),
                                                    Color(0xFF56ECFF),
                                                    Color(0xFFFFFFFF)
                                                )
                                            }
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

                // STATS TILES: Kills, Victorias, Oro, Gemas, Tiburón Equipado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Kills tile
                    ProfileStatTile(
                        modifier = Modifier.weight(0.76f),
                        label = "Kills",
                        value = numFmt.format(account.kills),
                        accentColor = Color(0xFFFF5A52),
                        iconContent = {
                            CrossedSwordsIcon(modifier = Modifier.size(18.dp))
                        }
                    )

                    // Victorias tile
                    ProfileStatTile(
                        modifier = Modifier.weight(0.8f),
                        label = if (lang == "EN") "Wins" else "Victorias",
                        value = numFmt.format(account.wins),
                        accentColor = SharkGold,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = SharkGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    // Oro (Coins) tile
                    ProfileStatTile(
                        modifier = Modifier.weight(0.88f),
                        label = if (lang == "EN") "Gold" else "Oro",
                        value = numFmt.format(account.coins),
                        accentColor = Color(0xFFFFD54F),
                        iconContent = {
                            Text("🪙", fontSize = 14.sp)
                        }
                    )

                    // Gemas (Gems) tile
                    ProfileStatTile(
                        modifier = Modifier.weight(0.78f),
                        label = if (lang == "EN") "Gems" else "Gemas",
                        value = numFmt.format(account.gems),
                        accentColor = SharkCyan,
                        iconContent = {
                            Text("💎", fontSize = 14.sp)
                        }
                    )

                    // Equipped Shark tile (clickable to open shop/sharks)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .weight(1.24f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xCC072A4D), Color(0xCC041B33))
                                )
                            )
                            .border(1.2.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .clickable(enabled = !isReadOnly) {
                                onDismiss()
                                onOpenSharks()
                            }
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                            .testTag("profile_equipped_shark_card")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(width = 48.dp, height = 38.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFF0E5380), Color(0xFF03182B))
                                        )
                                    )
                                    .border(1.dp, SharkCyan.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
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
                                    text = if (lang == "EN") "Shark" else "Tiburón",
                                    color = TextSecondary,
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sharkName,
                                    color = TextPrimary,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF8CD9FF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Bottom Buttons: owner controls vs read-only Add Friend action
                if (!isReadOnly) {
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
                } else if (onToggleFriend != null || onAcceptFriend != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        if (friendStatus == FriendRelationStatus.PENDING_OUT) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xCC3D2800))
                                    .border(1.2.dp, SharkGold, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "⏳ Espera confirmación · \"No amigos\"",
                                    color = Color(0xFFFFE082),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Pendiente",
                                    color = SharkGold,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when (friendStatus) {
                                FriendRelationStatus.PENDING_IN -> {
                                    GlossyMenuButton(
                                        text = if (lang == "EN") "ACCEPT" else "ACEPTAR",
                                        icon = Icons.Rounded.Check,
                                        topColor = SharkEmerald,
                                        bottomColor = SharkEmeraldDark,
                                        borderColor = Color(0xFFA7FFC0),
                                        height = 48.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f),
                                        testTag = "profile_accept_friend",
                                        onClick = { onAcceptFriend?.invoke() }
                                    )
                                    GlossyMenuButton(
                                        text = if (lang == "EN") "REJECT" else "RECHAZAR",
                                        icon = Icons.Rounded.Close,
                                        topColor = Color(0xFFE53935),
                                        bottomColor = Color(0xFF8E0000),
                                        borderColor = Color(0xFFFF9E9E),
                                        height = 48.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f),
                                        testTag = "profile_reject_friend",
                                        onClick = { onRejectFriend?.invoke() }
                                    )
                                }
                                FriendRelationStatus.PENDING_OUT -> {
                                    GlossyMenuButton(
                                        text = "ESPERA CONFIRMACIÓN",
                                        icon = Icons.Rounded.Shield,
                                        topColor = Color(0xFF8D6E00),
                                        bottomColor = Color(0xFF4A3800),
                                        borderColor = SharkGold,
                                        height = 48.dp,
                                        fontSize = 11.sp,
                                        modifier = Modifier.weight(1f),
                                        testTag = "profile_toggle_friend",
                                        onClick = { onToggleFriend?.invoke() }
                                    )
                                }
                                FriendRelationStatus.ACCEPTED -> {
                                    GlossyMenuButton(
                                        text = if (lang == "EN") "FRIENDS ✓" else "AMIGOS ✓",
                                        icon = Icons.Rounded.Check,
                                        topColor = Color(0xFF1AA7FF),
                                        bottomColor = SharkCyanDark,
                                        borderColor = Color(0xFF9DE6FF),
                                        height = 48.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f),
                                        testTag = "profile_toggle_friend",
                                        onClick = { onToggleFriend?.invoke() }
                                    )
                                }
                                FriendRelationStatus.NONE -> {
                                    GlossyMenuButton(
                                        text = if (lang == "EN") "+ ADD FRIEND" else "+ AGREGAR AMIGO",
                                        icon = Icons.Rounded.PersonAdd,
                                        topColor = SharkEmerald,
                                        bottomColor = SharkEmeraldDark,
                                        borderColor = Color(0xFFA7FFC0),
                                        height = 48.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f),
                                        testTag = "profile_toggle_friend",
                                        onClick = { onToggleFriend?.invoke() }
                                    )
                                }
                            }
                            GlossyMenuButton(
                                text = if (lang == "EN") "CLOSE" else "CERRAR",
                                icon = Icons.Rounded.Close,
                                topColor = Color(0xFF1B3A57),
                                bottomColor = Color(0xFF0A1E33),
                                borderColor = GlassPanelBorder,
                                height = 48.dp,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(0.55f),
                                testTag = "profile_readonly_close",
                                onClick = onDismiss
                            )
                        }
                    }
                }
            }
        }

        if (showRankPicker && !isReadOnly) {
            RankTitlePickerModal(
                account = account,
                lang = lang,
                feedbackMessage = feedbackMessage,
                onSelectOrBuy = onSelectOrBuyRankTitle,
                onDismiss = { showRankPicker = false }
            )
        }

        if (showCountryPicker) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA010812))
                    .clickable { showCountryPicker = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .height(320.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xF51A0930), Color(0xF8061428))))
                        .border(1.8.dp, if (isCreator) Color(0xFFD500F9) else SharkCyan, RoundedCornerShape(20.dp))
                        .clickable(enabled = false) {}
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (lang == "EN") "SELECT COUNTRY" else "ELIGE TU PAÍS",
                            color = SharkGold,
                            fontFamily = SharkDisplayFont,
                            fontSize = 15.sp
                        )
                        IconButton(
                            onClick = { showCountryPicker = false },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        COUNTRY_OPTIONS.forEach { (countryName, flag) ->
                            val selected = account.country.equals(countryName, ignoreCase = true)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) Brush.horizontalGradient(listOf(Color(0xFF6A1B9A), Color(0xFFD81B60)))
                                        else Brush.horizontalGradient(listOf(Color(0xAA0A223D), Color(0xAA06182C)))
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) SharkGold else Color(0x444EC9F5),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        onSaveCountry(countryName)
                                        showCountryPicker = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(flag, fontSize = 16.sp)
                                    Text(countryName, color = Color.White, fontFamily = SharkHeadingFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = SharkGold, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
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
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xCC062646), Color(0xCC04172B))
                )
            )
            .border(1.2.dp, SharkCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 7.dp, vertical = 6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f))
        ) {
            iconContent()
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = TextSecondary,
                fontFamily = SharkHeadingFont,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
