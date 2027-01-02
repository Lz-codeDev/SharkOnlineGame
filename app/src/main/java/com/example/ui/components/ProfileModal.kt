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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.AccountEntity
import com.example.data.ClanInfo
import com.example.data.ClanStore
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
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

private fun copyBannerToInternalStorage(context: Context, uri: Uri, accountId: Int, preferGif: Boolean = false): String? {
    return runCatching {
        val mime = context.contentResolver.getType(uri)
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.lowercase()
            ?.takeIf { it in setOf("gif", "jpg", "jpeg", "png", "webp") }
            ?: if (preferGif) "gif" else "jpg"
        val dir = File(context.filesDir, "banners").apply { mkdirs() }
        val outFile = File(dir, "banner_${accountId}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        } ?: return null
        outFile.absolutePath
    }.getOrNull()
}

private val COUNTRY_OPTIONS = listOf(
    "Perú" to "🇵🇪",
    "México" to "🇲🇽",
    "España" to "🇪🇸",
    "Argentina" to "🇦🇷",
    "Colombia" to "🇨🇴",
    "Chile" to "🇨🇱",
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
    "Países Bajos" to "🇳🇱",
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
        val decodedFirst: Bitmap? = if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            var sample = 1
            while (bounds.outWidth / sample > 1920 || bounds.outHeight / sample > 1080) sample *= 2
            BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
        } else null
        val decodedSecond: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, info, _ ->
                    val w = info.size.width.coerceAtLeast(1)
                    val h = info.size.height.coerceAtLeast(1)
                    val ratio = minOf(1280f / w, 640f / h, 1f)
                    decoder.setTargetSize((w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1))
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            }.getOrNull()
        } else null
        val raw: Bitmap = decodedFirst ?: decodedSecond ?: return ""

        // Keep crisp HD quality while staying safely under Firestore's 1 MiB document cap (~660KB base64)
        val targetSizes = listOf(1280 to 512, 1080 to 432, 960 to 384, 800 to 320, 640 to 256)
        var bestBytes: ByteArray? = null
        var smallestBytes: ByteArray? = null
        for ((maxW, maxH) in targetSizes) {
            val ratio = minOf(maxW.toFloat() / raw.width.coerceAtLeast(1), maxH.toFloat() / raw.height.coerceAtLeast(1), 1f)
            val scaled = if (ratio < 1f) {
                Bitmap.createScaledBitmap(raw, (raw.width * ratio).toInt().coerceAtLeast(1), (raw.height * ratio).toInt().coerceAtLeast(1), true)
            } else raw
            var quality = 92
            while (quality >= 60) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val bytes = out.toByteArray()
                if (smallestBytes == null || bytes.size < smallestBytes.size) smallestBytes = bytes
                if (bytes.size <= 495_000) {
                    bestBytes = bytes
                    break
                }
                quality -= 6
            }
            if (scaled !== raw) scaled.recycle()
            if (bestBytes != null) break
        }
        raw.recycle()
        val chosen = bestBytes ?: smallestBytes?.takeIf { it.size <= 505_000 }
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
    profilePhotoUri: String = "",
    onSaveProfilePhoto: (String) -> Unit = {},
    onSelectOrBuyRankTitle: (String) -> Unit = {},
    onSwitchId: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onOpenSharks: () -> Unit = {},
    clan: ClanInfo? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val clanStore = remember(context) { ClanStore(context) }

    val activeShark = GameCatalog.sharkById(account.selectedSharkId)
    val rankSpec = GameCatalog.resolvedRankTitle(account)
    val rankTitleName = if (lang == "EN") rankSpec.nameEn else rankSpec.nameEs
    val leagueSpec = GameCatalog.leagueForMmr(account.rankedMmr)
    val leagueName = if (lang == "EN") leagueSpec.nameEn else leagueSpec.nameEs
    val sharkName = if (lang == "EN") activeShark.nameEn else activeShark.nameEs
    val xpNeeded = GameCatalog.xpForLevel(account.level).coerceAtLeast(1)
    val xpProgress = (account.xp.toFloat() / xpNeeded).coerceIn(0f, 1f)
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val roleSpec = com.example.data.roleSpecOf(account.role)
    val isCreator = com.example.data.isStrictOwnerRole(account.role)
    val isVerifiedOrStaff = com.example.data.staffTierOf(account.role).level >= com.example.data.StaffTier.VIP.level
    val isAccountOnline = !isReadOnly || account.status.equals("ONLINE", ignoreCase = true)
    val displayTitle = account.displayName.ifBlank { account.username }
    val hasFlames = account.level >= 50 || isCreator

    var activeSection by remember { mutableStateOf("PERFIL") } // PERFIL, ESTADÍSTICAS, LOGROS, COLECCIÓN, AMIGOS
    var isEditing by remember { mutableStateOf(false) }
    var showEmail by remember { mutableStateOf(true) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showRankPicker by remember { mutableStateOf(false) }
    var showChangeBannerModal by remember { mutableStateOf(false) }
    var showBioEditor by remember { mutableStateOf(false) }
    var bioSavedNotice by remember { mutableStateOf(false) }
    var copiedIdNotice by remember { mutableStateOf(false) }
    var bannerGateError by remember { mutableStateOf<String?>(null) }
    var pendingGifUpload by remember { mutableStateOf(false) }

    var draftName by remember(account.displayName, account.username) { mutableStateOf(displayTitle) }
    var bioText by remember(account.id) {
        mutableStateOf(
            clanStore.loadProfileBio(account.id).ifBlank {
                if (isCreator) "Dev del océano. Caza en manada, domina el lobby."
                else "Cazador abisal en Shark Online."
            }
        )
    }
    var draftBio by remember(bioText) { mutableStateOf(bioText) }
    var cardAlpha by remember(account.id) { mutableFloatStateOf(clanStore.loadProfileCardAlpha(account.id)) }
    var showTransparencyBar by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showChangeBannerModal -> showChangeBannerModal = false
            showRankPicker -> showRankPicker = false
            showCountryPicker -> showCountryPicker = false
            showBioEditor -> showBioEditor = false
            else -> onDismiss()
        }
    }

    val isBotAccount = remember(account.username, account.displayName) {
        val knownBots = setOf(
            "xx_destructor_xx", "shadowjaws", "lareinadelmar",
            "marina_22", "elpaco", "alexshark", "tiburonking",
            "sharkonline", "abismal_99", "neptuno_pro"
        )
        account.username.lowercase() in knownBots || account.displayName.lowercase() in knownBots
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyBannerToInternalStorage(context, uri, account.id, preferGif = pendingGifUpload)
            if (!savedPath.isNullOrBlank()) {
                val base64Thumb = encodeBannerThumbnailFromFile(File(savedPath))
                onSaveBanner(savedPath, base64Thumb)
                showChangeBannerModal = false
            }
        }
    }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyCustomMediaToInternalStorage(context, uri, "profile_photos", "avatar_${account.id}")
            if (!savedPath.isNullOrBlank()) {
                onSaveProfilePhoto(savedPath)
            }
        }
    }

    val hasCustomPhoto = remember(profilePhotoUri) {
        profilePhotoUri.isNotBlank() && File(profilePhotoUri).exists()
    }
    // Only use local bannerUri for the owner's own profile; viewed profiles only display their own cloud banner!
    val customBannerFile = remember(isReadOnly, account.bannerUri) {
        if (isReadOnly) null
        else account.bannerUri.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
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
    val shownEmail = if (isReadOnly) {
        maskedEmailOverride?.takeIf { it.isNotBlank() }
            ?: account.maskedEmail.takeIf { it.isNotBlank() }
            ?: com.example.firebase.maskEmail(connectedEmail).takeIf { it.isNotBlank() }
    } else {
        connectedEmail?.takeIf { it.isNotBlank() }
    }

    val matchesCount = (account.wins * 2 + 12).coerceAtLeast(account.wins)
    val kdRatio = remember(account.kills, matchesCount) {
        val deaths = (matchesCount - account.wins).coerceAtLeast(1)
        String.format(Locale.US, "%.2f", account.kills.toFloat() / deaths.toFloat())
    }
    val ownedSharkIds = remember(account.unlockedSharksCsv, account.selectedSharkId) {
        (account.unlockedSharksCsv.split(",").map { it.trim() }.filter { it.isNotBlank() } + account.selectedSharkId).toSet()
    }
    val favoriteSharks = remember(account.selectedSharkId, account.unlockedSharksCsv) {
        val list = mutableListOf(GameCatalog.sharkById(account.selectedSharkId))
        listOf("mosasaurus_king", "megagod_abyss_serpent", "megalodon", "lava", "kraken_abyss_king").forEach { id ->
            if (list.size < 3 && list.none { it.id == id }) {
                list.add(GameCatalog.sharkById(id))
            }
        }
        list.take(3)
    }
    val friendListTokens = remember(account.friendsCsv) {
        account.friendsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() && !it.startsWith("pending:", true) }
    }
    val displayClanName = if (!isReadOnly && clan != null) clan.name else if (isCreator) "SharkDev" else "Sin clan"
    val displayClanRole = if (!isReadOnly && clan != null) {
        val me = clan.members.firstOrNull { it.name.equals(displayTitle, true) }
        if (me != null) me.role.labelEs.uppercase() else "LÍDER"
    } else if (isCreator) "LÍDER" else "—"
    val displayId = remember(account.id, account.username) {
        val base = (account.id.coerceAtLeast(1) * 104729 + account.username.hashCode().and(0xFFFFF))
        (base.and(0x7FFFFFFF) % 89999999 + 10000000).toString()
    }

    val cardShape = RoundedCornerShape(22.dp)
    val neonBorder = Brush.linearGradient(
        colors = if (hasFlames && isCreator) listOf(Color(0xFF00E5FF), Color(0xFFD500F9), Color(0xFFFF2BD6), SharkGold, Color(0xFF00E5FF))
        else listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFF00E5FF), Color(0xFFFF2BD6))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDC010712))
            .clickable { onDismiss() }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize()
                .shadow(24.dp, cardShape, ambientColor = SharkCyan, spotColor = Color(0xFFAA00FF))
                .clip(cardShape)
                .background(Brush.verticalGradient(listOf(Color(0xFF061A36), Color(0xFF030E22), Color(0xFF06071A))))
                .border(2.dp, neonBorder, cardShape)
                .clickable(enabled = false) {}
        ) {
            // Vivid full-card background banner (Image HD or Animated GIF!)
            if (customBannerFile != null) {
                LocalCustomImageView(
                    path = customBannerFile.absolutePath,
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
                    alpha = 0.62f,
                    modifier = Modifier.matchParentSize()
                )
            }
            // Readability overlay gradient — respects player's Transparency slider!
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0xFF020A18).copy(alpha = (cardAlpha * 0.15f).coerceIn(0f, 0.25f)),
                            0.38f to Color(0xFF030C1E).copy(alpha = (cardAlpha * 0.50f).coerceIn(0.04f, 0.62f)),
                            1f to Color(0xFF020918).copy(alpha = (cardAlpha * 0.85f).coerceIn(0.10f, 0.88f))
                        )
                    )
            )

            // Main Content (scroll-safe panoramic banner hero + 3-column body)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // ── MASSIVE PANORAMIC BANNER HERO (144.dp tall!) ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .shadow(14.dp, RoundedCornerShape(16.dp), ambientColor = Color(0xFF00E5FF), spotColor = Color(0xFFFF2BD6))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF0A2A5E), Color(0xFF1A0942))))
                        .border(
                            1.8.dp,
                            Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFFFF2BD6), SharkGold, Color(0xFF00F0FF))),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = !isReadOnly) {
                            bannerGateError = null
                            showChangeBannerModal = true
                        }
                ) {
                    if (customBannerFile != null) {
                        LocalCustomImageView(
                            path = customBannerFile.absolutePath,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (cloudBannerBitmap != null) {
                        Image(
                            bitmap = cloudBannerBitmap,
                            contentDescription = "Banner showcase",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.bg_menu_shark),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.92f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Light bottom vignette only so 75%+ of the banner stays completely clear & vivid!
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color(0x55010A1A),
                                    0.28f to Color.Transparent,
                                    0.62f to Color.Transparent,
                                    1f to Color(0xCC020A1E)
                                )
                            )
                    )

                    // Floating Top Bar over the upper edge of the giant banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("profile_close_btn")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xAA041834))
                                        .border(1.4.dp, SharkCyan, RoundedCornerShape(10.dp))
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x88021024))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SHARK ONLINE",
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = if (lang == "EN") "PLAY • DOMINATE • SURVIVE" else "JUEGA • DOMINA • SOBREVIVE",
                                    color = Color(0xFF7AEBFF),
                                    fontFamily = SharkHeadingFont,
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xAA071E3E))
                                    .border(1.1.dp, Color(0xFF00E5FF), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF40C4FF), modifier = Modifier.size(12.dp))
                                Text(numFmt.format(account.gems), color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xAA2A1A04))
                                    .border(1.1.dp, SharkGold, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text("🪙", fontSize = 11.sp)
                                Text(numFmt.format(account.coins), color = Color(0xFFFFF59D), fontFamily = SharkDisplayFont, fontSize = 10.sp)
                            }
                            if (!isReadOnly) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xB8062140))
                                        .border(1.2.dp, if (showTransparencyBar) SharkGold else Color(0xFF00E5FF), RoundedCornerShape(12.dp))
                                        .clickable { showTransparencyBar = !showTransparencyBar }
                                        .padding(horizontal = 7.dp)
                                        .testTag("btn_profile_transparency")
                                ) {
                                    Icon(Icons.Rounded.Opacity, contentDescription = "Transparencia", tint = if (showTransparencyBar) SharkGold else SharkCyan, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${(100 - (cardAlpha * 100).toInt()).coerceIn(8, 90)}%",
                                        color = Color.White,
                                        fontFamily = SharkHeadingFont,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .height(32.dp)
                                        .shadow(10.dp, RoundedCornerShape(14.dp), ambientColor = Color(0xFF00E5FF), spotColor = Color(0xFFFF2BD6))
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.horizontalGradient(listOf(Color(0xEE0B4F9E), Color(0xEE6A1B9A))))
                                        .border(1.6.dp, Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFFFF40FF))), RoundedCornerShape(14.dp))
                                        .clickable {
                                            bannerGateError = null
                                            showChangeBannerModal = true
                                        }
                                        .padding(horizontal = 10.dp)
                                        .testTag("btn_profile_banner_pick")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Editar Banner", tint = Color.White, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = if (lang == "EN") "EDIT BANNER" else "EDITAR BANNER",
                                        color = Color.White,
                                        fontFamily = SharkDisplayFont,
                                        fontSize = 9.5.sp
                                    )
                                }
                            }
                        }
                    }

                    // Floating Avatar + Player Name + Level + Banner status pill anchored at bottom of the HUGE banner!
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(68.dp)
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
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(Color(0xFF0E4F7E), Color(0xFF03192D))))
                                    .border(2.2.dp, Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFFFF2BD6))), CircleShape)
                                    .clickable(enabled = !isReadOnly) {
                                        if (!account.bannerUnlocked && account.gems < GameCatalog.BANNER_PRICE_GEMS) {
                                            bannerGateError = if (lang == "EN") {
                                                "You need ${numFmt.format(GameCatalog.BANNER_PRICE_GEMS)} gems to unlock custom photo & banner."
                                            } else {
                                                "Necesitas ${numFmt.format(GameCatalog.BANNER_PRICE_GEMS)} gemas para desbloquear foto y banner."
                                            }
                                        } else {
                                            bannerGateError = null
                                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        }
                                    }
                                    .testTag("btn_profile_photo_pick")
                            ) {
                                if (!isReadOnly && hasCustomPhoto) {
                                    LocalCustomImageView(path = profilePhotoUri, modifier = Modifier.fillMaxSize().clip(CircleShape))
                                } else {
                                    Image(
                                        painter = painterResource(id = sharkOrMutationDrawableRes(activeShark.id, account.selectedMutationId)),
                                        contentDescription = sharkName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize().padding(3.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f).padding(bottom = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = displayTitle,
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isVerifiedOrStaff) {
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verificado", tint = Color(0xFF39B7FF), modifier = Modifier.size(16.dp))
                                }
                                if (!isBotAccount && com.example.data.normalizeRoleCode(account.role) != "JUGADOR") {
                                    AnimatedRoleTagBadge(role = account.role, customTag = account.customTag, compact = true)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Brush.horizontalGradient(listOf(Color(0xFF8E24AA), Color(0xFF00B0FF))))
                                        .padding(horizontal = 7.dp, vertical = 1.dp)
                                ) {
                                    Text("NVL ${account.level}", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 9.5.sp)
                                }
                                Text(
                                    text = "XP ${numFmt.format(account.xp)} / ${numFmt.format(xpNeeded)}",
                                    color = Color(0xFFE0F7FF),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 60.dp, max = 160.dp)
                                        .weight(1f, fill = false)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0x99041022))
                                        .border(0.8.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(xpProgress.coerceAtLeast(0.05f))
                                            .fillMaxHeight()
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFFB388FF), SharkGold)))
                                    )
                                }
                                if (copiedIdNotice) {
                                    Text("ID copiado ✓", color = SharkEmerald, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Subtle Banner Tag Pill on bottom-right of hero
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xAA021024))
                                .border(1.1.dp, Color(0xCC00F0FF), RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(12.dp))
                            Text(
                                if (hasCustomBanner) {
                                    if (lang == "EN") "ACTIVE BANNER" else "BANNER ACTIVO"
                                } else {
                                    if (lang == "EN") "TAP TO ADD (700💎)" else "PONER BANNER (700💎)"
                                },
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Expandable Transparency Control Bar (lets player dial glass color opacity so Banner shines!)
                AnimatedVisibility(visible = showTransparencyBar && !isReadOnly) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC04142E))
                            .border(1.2.dp, Color(0xFF00E5FF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Icon(Icons.Rounded.Opacity, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(16.dp))
                        Text(
                            if (lang == "EN") "Color Opacity:" else "Transparencia:",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = cardAlpha,
                            onValueChange = {
                                cardAlpha = it.coerceIn(0.10f, 0.92f)
                                clanStore.saveProfileCardAlpha(account.id, cardAlpha)
                            },
                            valueRange = 0.10f..0.92f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFF2BD6),
                                activeTrackColor = Color(0xFF00E5FF),
                                inactiveTrackColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier.weight(1f).height(24.dp)
                        )
                        listOf(0.16f to "Cristal", 0.42f to "Medio", 0.78f to "Sólido").forEach { (preset, lbl) ->
                            val active = kotlin.math.abs(cardAlpha - preset) < 0.08f
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) Color(0xFF00B8D4) else Color(0xFF092542))
                                    .border(1.dp, if (active) Color.White else Color(0x4400E5FF), RoundedCornerShape(6.dp))
                                    .clickable {
                                        cardAlpha = preset
                                        clanStore.saveProfileCardAlpha(account.id, preset)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(lbl, color = if (active) Color(0xFF021222) else Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // Notices
                if (!offlineNotice.isNullOrBlank()) {
                    Text(
                        text = offlineNotice,
                        color = Color(0xFFFFE082),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC3B2200))
                            .border(1.dp, SharkGold, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (!bannerGateError.isNullOrBlank()) {
                    Text(
                        text = bannerGateError.orEmpty(),
                        color = Color(0xFFFFCDD2),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xDD440B14))
                            .border(1.dp, Color(0xFFFF5252), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("profile_banner_gate_error")
                    )
                }
                if (!feedbackMessage.isNullOrBlank()) {
                    Text(
                        text = feedbackMessage,
                        color = SharkGold,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // ── MAIN 3-COLUMN FUTURISTIC PROFILE BODY ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    // LEFT COLUMN: Chips + 4 Stats + BIOGRAFÍA + CLAN
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {

                        // Inline display name edit when active
                        AnimatedVisibility(visible = isEditing && !isReadOnly) {
                            OutlinedTextField(
                                value = draftName,
                                onValueChange = { draftName = it },
                                label = { Text(if (lang == "EN") "Display Name" else "Nuevo nombre", color = TextSecondary, fontSize = 10.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = SharkCyan,
                                    unfocusedBorderColor = GlassPanelBorder,
                                    focusedContainerColor = Color(0xDD021222),
                                    unfocusedContainerColor = Color(0xDD021222)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                            )
                        }

                        // ID / Language / League chips
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MiniProfileChip(
                                icon = Icons.Rounded.ContentCopy,
                                text = "ID: $displayId",
                                accent = Color(0xFF00E5FF),
                                onClick = {
                                    clipboard.setText(AnnotatedString(displayId))
                                    copiedIdNotice = true
                                }
                            )
                            MiniProfileChip(icon = Icons.Rounded.Language, text = lang, accent = Color(0xFF64FFDA))
                            MiniProfileChip(icon = Icons.Rounded.Shield, text = "Liga $leagueName", accent = leagueSpec.color)
                        }

                        // 4 Stat Badges (VICTORIAS, K/D, PARTIDAS, ASESINATOS)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CompactStatBadge(Modifier.weight(1f), "VICTORIAS", numFmt.format(account.wins), SharkGold, Icons.Rounded.EmojiEvents)
                            CompactStatBadge(Modifier.weight(1f), "K/D", kdRatio, Color(0xFF00E5FF), Icons.Rounded.Whatshot)
                            CompactStatBadge(Modifier.weight(1f), "PARTIDAS", numFmt.format(matchesCount), Color(0xFF7C4DFF), Icons.Rounded.BarChart)
                            CompactStatBadge(Modifier.weight(1f), "KILLS", numFmt.format(account.kills), Color(0xFFFF4081), Icons.Rounded.AutoAwesome)
                        }

                        ProfileBioCard(
                            cardAlpha = cardAlpha,
                            isReadOnly = isReadOnly,
                            bioText = bioText,
                            draftBio = draftBio,
                            showBioEditor = showBioEditor,
                            bioSavedNotice = bioSavedNotice,
                            onDraftBioChange = { draftBio = it },
                            onStartEdit = {
                                draftBio = bioText
                                bioSavedNotice = false
                                showBioEditor = true
                            },
                            onCancelEdit = { showBioEditor = false },
                            onSaveBio = {
                                val saved = draftBio.trim().ifBlank { "Cazador abisal en Shark Online." }
                                bioText = saved
                                clanStore.saveProfileBio(account.id, saved)
                                showBioEditor = false
                                bioSavedNotice = true
                            }
                        )

                        // CLAN Summary Card
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF062849).copy(alpha = cardAlpha), Color(0xFF12143B).copy(alpha = cardAlpha))))
                                .border(1.2.dp, SharkCyan.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0A3A5E))
                                    .border(1.dp, SharkGold, RoundedCornerShape(8.dp))
                            ) {
                                if (clan != null && !isReadOnly) {
                                    val cTheme = com.example.data.clanThemeById(clan.themeId)
                                    ClanEmblemShield(
                                        emblem = clan.emblem,
                                        primary = cTheme.primary,
                                        secondary = cTheme.secondary,
                                        size = 26.dp,
                                        photoUri = clan.photoUri
                                    )
                                } else {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(18.dp))
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text("CLAN", color = Color(0xFF8CD9FF), fontFamily = SharkHeadingFont, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(displayClanName, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.5.sp, maxLines = 1)
                                Text(
                                    if (clan != null && !isReadOnly) "Miembro desde ${clan.createdDate}" else "Sin clan asignado",
                                    color = TextSecondary,
                                    fontSize = 8.5.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        // Bottom owner / readonly action row
                        if (!isReadOnly) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                GlossyMenuButton(
                                    text = if (lang == "EN") "SAVE" else "GUARDAR",
                                    icon = Icons.Rounded.Check,
                                    topColor = SharkEmerald, bottomColor = SharkEmeraldDark, borderColor = Color(0xFFA7FFC0),
                                    height = 42.dp, fontSize = 9.5.sp, modifier = Modifier.weight(1f),
                                    testTag = "profile_save_name",
                                    onClick = {
                                        if (draftName.trim().isNotEmpty()) onSaveDisplayName(draftName.trim())
                                        clanStore.saveProfileBio(account.id, bioText)
                                        isEditing = false
                                        onDismiss()
                                    }
                                )
                                GlossyMenuButton(
                                    text = if (lang == "EN") "EDIT" else "EDITAR",
                                    icon = Icons.Rounded.Edit,
                                    topColor = SharkPurple, bottomColor = SharkPurpleDark, borderColor = Color(0xFFE0B0FF),
                                    height = 42.dp, fontSize = 9.5.sp, modifier = Modifier.weight(1f),
                                    testTag = "profile_edit_toggle",
                                    onClick = { isEditing = !isEditing }
                                )
                                GlossyMenuButton(
                                    text = if (lang == "EN") "ACC" else "CUENTA",
                                    icon = Icons.Rounded.Badge,
                                    topColor = Color(0xFF1AA7FF), bottomColor = SharkCyanDark, borderColor = Color(0xFF9DE6FF),
                                    height = 42.dp, fontSize = 9.5.sp, modifier = Modifier.weight(1f),
                                    testTag = "profile_switch_account",
                                    onClick = { onDismiss(); onSwitchId() }
                                )
                                GlossyMenuButton(
                                    text = if (lang == "EN") "OUT" else "SALIR",
                                    icon = Icons.AutoMirrored.Rounded.Logout,
                                    topColor = Color(0xFFE53935), bottomColor = Color(0xFF8E0000), borderColor = Color(0xFFFF9E9E),
                                    height = 42.dp, fontSize = 9.5.sp, modifier = Modifier.weight(1f),
                                    testTag = "profile_sign_out",
                                    onClick = { onDismiss(); onSignOut() }
                                )
                            }
                        } else if (onToggleFriend != null || onAcceptFriend != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                when (friendStatus) {
                                    FriendRelationStatus.PENDING_IN -> {
                                        GlossyMenuButton(
                                            text = "ACEPTAR", icon = Icons.Rounded.Check,
                                            topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                                            height = 44.dp, fontSize = 10.sp, modifier = Modifier.weight(1f),
                                            testTag = "profile_accept_friend", onClick = { onAcceptFriend?.invoke() }
                                        )
                                        GlossyMenuButton(
                                            text = "RECHAZAR", icon = Icons.Rounded.Close,
                                            topColor = Color(0xFFE53935), bottomColor = Color(0xFF8E0000),
                                            height = 44.dp, fontSize = 10.sp, modifier = Modifier.weight(1f),
                                            testTag = "profile_reject_friend", onClick = { onRejectFriend?.invoke() }
                                        )
                                    }
                                    FriendRelationStatus.PENDING_OUT -> {
                                        GlossyMenuButton(
                                            text = "PENDIENTE", icon = Icons.Rounded.Shield,
                                            topColor = Color(0xFF8D6E00), bottomColor = Color(0xFF4A3800),
                                            height = 44.dp, fontSize = 10.sp, modifier = Modifier.weight(1f),
                                            testTag = "profile_toggle_friend", onClick = { onToggleFriend?.invoke() }
                                        )
                                    }
                                    FriendRelationStatus.ACCEPTED -> {
                                        GlossyMenuButton(
                                            text = "AMIGOS ✓", icon = Icons.Rounded.Check,
                                            topColor = Color(0xFF1AA7FF), bottomColor = SharkCyanDark,
                                            height = 44.dp, fontSize = 10.sp, modifier = Modifier.weight(1f),
                                            testTag = "profile_toggle_friend", onClick = { onToggleFriend?.invoke() }
                                        )
                                    }
                                    FriendRelationStatus.NONE -> {
                                        GlossyMenuButton(
                                            text = "+ AGREGAR", icon = Icons.Rounded.PersonAdd,
                                            topColor = SharkEmerald, bottomColor = SharkEmeraldDark,
                                            height = 44.dp, fontSize = 10.sp, modifier = Modifier.weight(1f),
                                            testTag = "profile_toggle_friend", onClick = { onToggleFriend?.invoke() }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CENTER COLUMN: Section Content (PERFIL / ESTADÍSTICAS / LOGROS / COLECCIÓN / AMIGOS)
                    Column(
                        modifier = Modifier
                            .weight(1.36f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when (activeSection) {
                            "PERFIL" -> {
                                // DATOS DE LA CUENTA compact bar
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF05152C).copy(alpha = cardAlpha))
                                        .border(1.2.dp, Color(0xAA7C4DFF), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text("DATOS DE LA CUENTA", color = Color(0xFFC5A8FF), fontFamily = SharkDisplayFont, fontSize = 9.5.sp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        AccountMetaCell("CREADA", "2026")
                                        AccountMetaCell("CONEXIÓN", if (isAccountOnline) "ONLINE" else "OFFLINE")
                                        AccountMetaCell("RACHA", "${account.streakDay}/7 Días")
                                        AccountMetaCell("EQUIPO", "Android")
                                        AccountMetaCell("SERVIDOR", "LATAM-SA")
                                    }
                                }

                                // INFO DEL JUGADOR (2-column neon card)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFF061E3D).copy(alpha = cardAlpha), Color(0xFF0C0F2A).copy(alpha = cardAlpha))))
                                        .border(1.4.dp, Brush.horizontalGradient(listOf(SharkCyan, Color(0xFFFF2BD6))), RoundedCornerShape(14.dp))
                                        .padding(7.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text("INFO DEL JUGADOR", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 11.5.sp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        // Sub-col A: ROL, CORREO, PAÍS
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            InfoRowBox(
                                                "ROL",
                                                if (isBotAccount) "NPC" else roleSpec.label,
                                                if (isBotAccount) Color(0xFFB0BEC5) else roleSpec.primaryColor,
                                                Icons.Rounded.Star
                                            )
                                            InfoRowBox(
                                                label = "CORREO",
                                                value = when {
                                                    !showEmail -> "••••••••"
                                                    !shownEmail.isNullOrBlank() -> shownEmail
                                                    isReadOnly -> "Privado"
                                                    else -> "Sin vincular"
                                                },
                                                accent = SharkCyan,
                                                icon = Icons.Rounded.Email,
                                                trailingIcon = if (showEmail) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                onTrailingClick = { showEmail = !showEmail },
                                                onClick = if (!isReadOnly && shownEmail.isNullOrBlank()) { { onDismiss(); onSwitchId() } } else null
                                            )
                                            InfoRowBox(
                                                label = "PAÍS",
                                                value = "${flagForCountry(account.country)} ${account.country.ifBlank { "Elegir" }}",
                                                accent = Color(0xFFFF80AB),
                                                icon = Icons.Rounded.Public,
                                                onClick = if (!isReadOnly) { { showCountryPicker = true } } else null
                                            )
                                        }
                                        // Sub-col B: CLAN, ROL CLAN, UNIÓN, VERIFICADO, ESTADO
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            InfoCompactLine("CLAN:", displayClanName, Color.White)
                                            InfoCompactLine("ROL EN CLAN:", displayClanRole, SharkGold)
                                            InfoCompactLine("UNIÓN:", if (clan != null && !isReadOnly) clan.createdDate else "2026", Color(0xFFCDE9FF))
                                            InfoCompactLine("VERIFICADO:", if (isVerifiedOrStaff) "Cuenta Verificada" else "Estándar", Color(0xFF40C4FF))
                                            InfoCompactLine(
                                                "ESTADO:",
                                                if (isAccountOnline) "● ONLINE" else "● OFFLINE",
                                                if (isAccountOnline) SharkEmerald else Color(0xFF90A4AE)
                                            )
                                        }
                                    }
                                }

                                // Bottom Split: TIBURONES FAVORITOS + LOGROS RECIENTES
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    // Tiburones Favoritos
                                    Column(
                                        modifier = Modifier
                                            .weight(1.1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF051730).copy(alpha = cardAlpha))
                                            .border(1.2.dp, SharkCyan.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                                            .padding(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("TIBURONES FAVORITOS", color = Color(0xFF8CD9FF), fontFamily = SharkDisplayFont, fontSize = 9.sp)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            favoriteSharks.forEach { sp ->
                                                val tagLabel = when {
                                                    sp.isMegaGod -> "MEGA"
                                                    sp.isPrehistoric -> "PREHIST."
                                                    sp.isGod -> "DIOS"
                                                    sp.tier >= 5 -> "LEGEND."
                                                    else -> "ÉPICO"
                                                }
                                                val tagColor = when {
                                                    sp.isMegaGod -> Color(0xFF00F0FF)
                                                    sp.isPrehistoric -> Color(0xFF64FFDA)
                                                    sp.isGod -> SharkGold
                                                    else -> Color(0xFFFFAB40)
                                                }
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF08223F))
                                                        .border(1.dp, tagColor.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                                        .clickable(enabled = !isReadOnly) { onDismiss(); onOpenSharks() }
                                                        .padding(3.dp)
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = sharkDrawableRes(sp.id)),
                                                        contentDescription = sp.nameEs,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.fillMaxWidth().height(34.dp)
                                                    )
                                                    Text(
                                                        if (lang == "EN") sp.nameEn else sp.nameEs,
                                                        color = Color.White,
                                                        fontSize = 7.2.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(tagLabel, color = tagColor, fontSize = 6.8.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                            }
                                        }
                                    }

                                    // Logros Recientes
                                    Column(
                                        modifier = Modifier
                                            .weight(0.95f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF051730).copy(alpha = cardAlpha))
                                            .border(1.2.dp, Color(0xAAFFD54F), RoundedCornerShape(12.dp))
                                            .padding(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text("LOGROS RECIENTES", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 9.sp)
                                        AchievementMiniRow("Primera Sangre", "Kills: ${account.kills}", account.kills >= 1, Color(0xFF40C4FF))
                                        AchievementMiniRow("Cazador Imparable", "Victorias: ${account.wins}", account.wins >= 5, SharkEmerald)
                                        AchievementMiniRow("Rey del Océano", "Liga $leagueName", account.rankedMmr >= 350, SharkGold)
                                    }
                                }
                            }
                            "ESTADÍSTICAS" -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xCC061E3D))
                                        .border(1.4.dp, SharkCyan, RoundedCornerShape(14.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("ESTADÍSTICAS COMPLETAS", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProfileStatTile(Modifier.weight(1f), "Kills", numFmt.format(account.kills), Color(0xFFFF5252)) { CrossedSwordsIcon(Modifier.size(16.dp)) }
                                        ProfileStatTile(Modifier.weight(1f), "Victorias", numFmt.format(account.wins), SharkGold) { Icon(Icons.Rounded.EmojiEvents, null, tint = SharkGold, modifier = Modifier.size(16.dp)) }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProfileStatTile(Modifier.weight(1f), "Boss Kills", numFmt.format(account.bossKills), Color(0xFFE040FB)) { Icon(Icons.Rounded.Whatshot, null, tint = Color(0xFFE040FB), modifier = Modifier.size(16.dp)) }
                                        ProfileStatTile(Modifier.weight(1f), "MMR Ranked", numFmt.format(account.rankedMmr), SharkCyan) { Icon(Icons.Rounded.Shield, null, tint = SharkCyan, modifier = Modifier.size(16.dp)) }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProfileStatTile(Modifier.weight(1f), "Oro", numFmt.format(account.coins), SharkGold) { Text("🪙", fontSize = 13.sp) }
                                        ProfileStatTile(Modifier.weight(1f), "Gemas", numFmt.format(account.gems), SharkCyan) { Text("💎", fontSize = 13.sp) }
                                    }
                                }
                            }
                            "LOGROS" -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xCC061E3D))
                                        .border(1.4.dp, SharkGold, RoundedCornerShape(14.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text("LOGROS Y PROGRESO", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                                    AchievementMiniRow("Cazador Novato", "${account.kills}/10 bajas", account.kills >= 10, SharkCyan)
                                    AchievementMiniRow("Asesino de Jefes", "${account.bossKills}/3 bosses", account.bossKills >= 3, Color(0xFFE040FB))
                                    AchievementMiniRow("Racha de 7 días", "${account.streakDay}/7 días", account.streakDay >= 7, SharkGold)
                                    AchievementMiniRow("Maestro del Arrecife", "Nivel ${account.level}/25", account.level >= 25, SharkEmerald)
                                    AchievementMiniRow("Leyenda del Abismo", "${account.wins}/50 victorias", account.wins >= 50, Color(0xFFFF4081))
                                }
                            }
                            "COLECCIÓN" -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xCC061E3D))
                                        .border(1.4.dp, Color(0xFF7C4DFF), RoundedCornerShape(14.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("COLECCIÓN (${ownedSharkIds.size})", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 12.sp)
                                        if (!isReadOnly) {
                                            Text(
                                                "IR A TIENDA ›",
                                                color = SharkCyan, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.clickable { onDismiss(); onOpenSharks() }
                                            )
                                        }
                                    }
                                    ownedSharkIds.chunked(3).take(4).forEach { rowIds ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                            rowIds.forEach { sid ->
                                                val sp = GameCatalog.sharkById(sid)
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF0A2A4D))
                                                        .border(1.dp, SharkCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                                        .padding(4.dp)
                                                ) {
                                                    Image(painterResource(sharkDrawableRes(sp.id)), sp.nameEs, Modifier.fillMaxWidth().height(34.dp), contentScale = ContentScale.Fit)
                                                    Text(sp.nameEs, color = Color.White, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                            repeat(3 - rowIds.size) { Spacer(Modifier.weight(1f)) }
                                        }
                                    }
                                }
                            }
                            else -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xCC061E3D))
                                        .border(1.4.dp, SharkEmerald, RoundedCornerShape(14.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text("AMIGOS (${friendListTokens.size})", color = SharkEmerald, fontFamily = SharkDisplayFont, fontSize = 13.sp)
                                    if (friendListTokens.isEmpty()) {
                                        Text("Aún no tienes amigos agregados. Búscalos desde el botón AMIGOS en el lobby.", color = TextSecondary, fontSize = 10.sp)
                                    } else {
                                        friendListTokens.take(8).forEach { fname ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF082746))
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Rounded.Person, null, tint = SharkCyan, modifier = Modifier.size(16.dp))
                                                Text(fname, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                Text("AMIGO", color = SharkEmerald, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // RIGHT COLUMN: Vertical Tabs + RANGO ACTUAL Card
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                Triple("PERFIL", "PERFIL", Icons.Rounded.Person),
                                Triple("ESTADÍSTICAS", "ESTADÍST.", Icons.Rounded.BarChart),
                                Triple("LOGROS", "LOGROS", Icons.Rounded.EmojiEvents),
                                Triple("COLECCIÓN", "COLECCIÓN", Icons.Rounded.Shield),
                                Triple("AMIGOS", "AMIGOS", Icons.Rounded.Group)
                            ).forEach { (id, label, icon) ->
                                val active = activeSection == id
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (active) Brush.horizontalGradient(listOf(Color(0xEE0D6E9E), Color(0xEE4A148C)))
                                            else Brush.horizontalGradient(listOf(Color(0xAA071D38), Color(0xAA041126)))
                                        )
                                        .border(if (active) 1.6.dp else 1.dp, if (active) SharkCyan else Color(0x4440C4FF), RoundedCornerShape(10.dp))
                                        .clickable { activeSection = id }
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Icon(icon, contentDescription = null, tint = if (active) SharkCyan else TextSecondary, modifier = Modifier.size(14.dp))
                                    Text(label, color = if (active) Color.White else TextSecondary, fontFamily = SharkDisplayFont, fontSize = 9.sp, maxLines = 1)
                                }
                            }
                        }

                        // RANGO ACTUAL card
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xDD1A1144), Color(0xDD061A36))))
                                .border(1.4.dp, Brush.verticalGradient(listOf(Color(0xFFFF2BD6), SharkCyan)), RoundedCornerShape(14.dp))
                                .clickable(enabled = !isReadOnly) { showRankPicker = true }
                                .padding(vertical = 5.dp, horizontal = 6.dp)
                        ) {
                            Text("RANGO ACTUAL", color = Color(0xFFCDE9FF), fontFamily = SharkHeadingFont, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            AnimatedRankCrestAndPlaque(
                                spec = rankSpec,
                                lang = lang,
                                canChange = !isReadOnly,
                                onClick = if (!isReadOnly) { { showRankPicker = true } } else null
                            )
                            Text(
                                "${numFmt.format(account.rankedMmr)} PR",
                                color = SharkGold,
                                fontFamily = SharkDisplayFont,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
            }
        }

        // Dedicated CAMBIAR BANNER Modal (Imagen / GIF • 700 GEMAS)
        if (showChangeBannerModal && !isReadOnly) {
            ChangeBannerModal(
                lang = lang,
                currentGems = account.gems,
                bannerUnlocked = account.bannerUnlocked,
                priceGems = GameCatalog.BANNER_PRICE_GEMS,
                onPickImage = {
                    pendingGifUpload = false
                    bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onPickGif = {
                    pendingGifUpload = true
                    bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onDismiss = { showChangeBannerModal = false }
            )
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
                        .height(310.dp)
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
                        IconButton(onClick = { showCountryPicker = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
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
                                    .background(if (selected) Color(0xFF6A1B9A) else Color(0xAA0A223D))
                                    .border(1.dp, if (selected) SharkGold else Color(0x444EC9F5), RoundedCornerShape(10.dp))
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
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = SharkGold, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniProfileChip(icon: ImageVector, text: String, accent: Color, onClick: (() -> Unit)? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xC8051C36))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(11.dp))
        Text(text, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun CompactStatBadge(modifier: Modifier, label: String, value: String, accent: Color, icon: ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xC8061934))
            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Text(label, color = TextSecondary, fontSize = 6.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(value, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun AccountMetaCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextSecondary, fontSize = 6.8.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
private fun InfoRowBox(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xAA082144))
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = accent, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
            Text(value, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailingIcon != null && onTrailingClick != null) {
            Icon(
                trailingIcon, contentDescription = null, tint = TextSecondary,
                modifier = Modifier.size(16.dp).clickable(onClick = onTrailingClick)
            )
        }
    }
}

@Composable
private fun InfoCompactLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0x8808203D))
            .padding(horizontal = 6.dp, vertical = 2.5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextSecondary, fontSize = 7.2.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(value, color = valueColor, fontSize = 8.2.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AchievementMiniRow(title: String, detail: String, done: Boolean, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xAA082242))
            .border(1.dp, if (done) accent.copy(alpha = 0.7f) else Color(0x33FFFFFF), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Icon(
            if (done) Icons.Rounded.Verified else Icons.Rounded.Schedule,
            contentDescription = null,
            tint = if (done) accent else TextSecondary,
            modifier = Modifier.size(13.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 8.2.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(detail, color = TextSecondary, fontSize = 7.sp, maxLines = 1)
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
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xCC062646), Color(0xCC04172B))))
            .border(1.2.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(28.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.16f))
        ) { iconContent() }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = TextSecondary, fontSize = 8.5.sp, maxLines = 1)
            Text(value, color = Color.White, fontFamily = SharkDisplayFont, fontSize = 13.sp, maxLines = 1)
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
        drawLine(bladeColor, Offset(w * 0.20f, h * 0.16f), Offset(w * 0.78f, h * 0.76f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(bladeColor, Offset(w * 0.80f, h * 0.16f), Offset(w * 0.22f, h * 0.76f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(hiltColor, Offset(w * 0.18f, h * 0.62f), Offset(w * 0.36f, h * 0.80f), strokeWidth = 4.5f, cap = StrokeCap.Round)
        drawLine(hiltColor, Offset(w * 0.82f, h * 0.62f), Offset(w * 0.64f, h * 0.80f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    }
}

@Composable
private fun ProfileBioCard(
    cardAlpha: Float,
    isReadOnly: Boolean,
    bioText: String,
    draftBio: String,
    showBioEditor: Boolean,
    bioSavedNotice: Boolean,
    onDraftBioChange: (String) -> Unit,
    onStartEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSaveBio: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF071A36).copy(alpha = cardAlpha))
            .border(1.2.dp, Color(0xAAFF2BD6), RoundedCornerShape(12.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("BIOGRAFÍA", color = Color(0xFFFF9EF4), fontFamily = SharkDisplayFont, fontSize = 9.5.sp)
                if (bioSavedNotice) {
                    Text("Guardado ✓", color = SharkEmerald, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            if (!isReadOnly) {
                if (showBioEditor) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF2B1220))
                                .border(1.dp, SharkRuby.copy(alpha = 0.8f), RoundedCornerShape(7.dp))
                                .clickable { onCancelEdit() }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancelar", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(SharkEmerald)
                                .border(1.2.dp, Color.White, RoundedCornerShape(7.dp))
                                .clickable { onSaveBio() }
                                .testTag("btn_save_bio_check")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Guardar biografía", tint = Color(0xFF012010), modifier = Modifier.size(17.dp))
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF082744))
                            .border(1.dp, SharkCyan.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                            .clickable { onStartEdit() }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                            .testTag("btn_edit_bio")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(11.dp))
                        Text("EDITAR", color = SharkCyan, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        if (showBioEditor && !isReadOnly) {
            OutlinedTextField(
                value = draftBio,
                onValueChange = { if (it.length <= 120) onDraftBioChange(it) },
                singleLine = false,
                maxLines = 2,
                placeholder = { Text("Escribe tu biografía...", color = Color(0x88CFE8FF), fontSize = 9.5.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = SharkEmerald,
                    unfocusedBorderColor = Color(0x88FF2BD6)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(bioText, color = Color(0xFFE3F2FD), fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

