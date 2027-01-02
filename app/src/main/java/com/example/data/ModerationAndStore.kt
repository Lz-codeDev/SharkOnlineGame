package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// ═══════════════════════════════════════════════════════════════════════════
//  ROLE HIERARCHY (10 RANGOS CON COLORES Y PODERES):
//  OWNER > CO_OWNER > ADMIN > HEAD_GM > GM > SENIOR_STAFF > STAFF > HELPER > VIP_PLUS > VIP > JUGADOR
// ═══════════════════════════════════════════════════════════════════════════

enum class StaffTier(val level: Int, val label: String) {
    JUGADOR(0, "JUGADOR"),
    VIP(1, "VIP"),
    VIP_PLUS(2, "VIP+"),
    HELPER(3, "HELPER"),
    STAFF(4, "STAFF"),
    SENIOR_STAFF(5, "SENIOR STAFF"),
    GM(6, "GM"),
    HEAD_GM(7, "HEAD GM"),
    ADMIN(8, "ADMIN"),
    CO_OWNER(9, "CO-OWNER"),
    OWNER(10, "OWNER")
}

data class GameRoleSpec(
    val code: String,
    val label: String,
    val tagText: String,
    val tier: StaffTier,
    val primaryHex: Long,
    val secondaryHex: Long,
    val shortSummary: String,
    val restrictionsNote: String = ""
) {
    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
}

val GAME_ROLES: List<GameRoleSpec> = listOf(
    GameRoleSpec(
        code = "OWNER",
        label = "OWNER",
        tagText = "OWNER",
        tier = StaffTier.OWNER,
        primaryHex = 0xFFFFD54FL, // Rojo dorado
        secondaryHex = 0xFFE53935L,
        shortSummary = "Control total: oro, gemas, XP, tiburones, skins, estelas, ban/unban, eventos, reiniciar servidor, cambiar mapa y roles."
    ),
    GameRoleSpec(
        code = "CO_OWNER",
        label = "CO-OWNER",
        tagText = "CO-OWNER",
        tier = StaffTier.CO_OWNER,
        primaryHex = 0xFFFFCA28L, // Rojo dorado
        secondaryHex = 0xFFC62828L,
        shortSummary = "Casi todo excepto quitar al Owner y cerrar el juego. Oro y gemas solo con permiso del Owner.",
        restrictionsNote = "Oro/gemas requieren permiso del Owner"
    ),
    GameRoleSpec(
        code = "ADMIN",
        label = "ADMIN",
        tagText = "ADMIN",
        tier = StaffTier.ADMIN,
        primaryHex = 0xFFFF3B30L, // Rojo
        secondaryHex = 0xFFB71C1CL,
        shortSummary = "Banear, desbanear, silenciar, expulsar, eventos, ver logs y reiniciar servidor.",
        restrictionsNote = "NO puede dar oro ni gemas"
    ),
    GameRoleSpec(
        code = "HEAD_GM",
        label = "HEAD GM",
        tagText = "HEAD GM",
        tier = StaffTier.HEAD_GM,
        primaryHex = 0xFFFFAB40L, // Naranja
        secondaryHex = 0xFFE65100L,
        shortSummary = "Jefe de staff: ban, kick, mute, eventos, dar XP, tiburones, skins, TP y modo dios.",
        restrictionsNote = "NO puede dar oro ni gemas"
    ),
    GameRoleSpec(
        code = "GM",
        label = "GM",
        tagText = "GM",
        tier = StaffTier.GM,
        primaryHex = 0xFFFF9100L, // Naranja
        secondaryHex = 0xFFEF6C00L,
        shortSummary = "Ban, kick, mute, eventos, dar XP, tiburones, skins, estelas, TP y ver reportes.",
        restrictionsNote = "PROHIBIDO dar oro y gemas"
    ),
    GameRoleSpec(
        code = "SENIOR_STAFF",
        label = "SENIOR STAFF",
        tagText = "SR.STAFF",
        tier = StaffTier.SENIOR_STAFF,
        primaryHex = 0xFF40C4FFL, // Azul
        secondaryHex = 0xFF0D47A1L,
        shortSummary = "Silenciar 1 hora, expulsar, ver reportes, advertir y ver pruebas.",
        restrictionsNote = "Sin ban, oro, gemas ni ítems"
    ),
    GameRoleSpec(
        code = "STAFF",
        label = "STAFF / MOD",
        tagText = "STAFF",
        tier = StaffTier.STAFF,
        primaryHex = 0xFF448AFFL, // Azul
        secondaryHex = 0xFF1565C0L,
        shortSummary = "Silenciar 30 min, expulsar, ver reportes y advertir.",
        restrictionsNote = "Máx mute 30 min"
    ),
    GameRoleSpec(
        code = "HELPER",
        label = "HELPER",
        tagText = "HELPER",
        tier = StaffTier.HELPER,
        primaryHex = 0xFF00E676L, // Verde
        secondaryHex = 0xFF1B5E20L,
        shortSummary = "Ver reportes, ayudar en chat y pasar reportes a Staff.",
        restrictionsNote = "NO puede banear, silenciar ni expulsar"
    ),
    GameRoleSpec(
        code = "VIP_PLUS",
        label = "VIP+",
        tagText = "VIP+",
        tier = StaffTier.VIP_PLUS,
        primaryHex = 0xFFE040FBL, // Morado
        secondaryHex = 0xFFFFD54FL,
        shortSummary = "XP ×3, Oro ×2, tiburón/skin/estela exclusiva, nombre de color y sala VIP."
    ),
    GameRoleSpec(
        code = "VIP",
        label = "VIP",
        tagText = "VIP",
        tier = StaffTier.VIP,
        primaryHex = 0xFFCE93D8L, // Morado
        secondaryHex = 0xFF7B1FA2L,
        shortSummary = "XP ×2, Oro ×1.5, skin y estela exclusiva, y sala VIP."
    )
)

fun normalizeRoleCode(role: String): String = when (role.trim().uppercase()) {
    "CREADOR", "OWNER" -> "OWNER"
    "CO_OWNER", "CO-OWNER", "COOWNER" -> "CO_OWNER"
    "ADMIN", "ADMINISTRADOR" -> "ADMIN"
    "HEAD_GM", "HEAD GM", "HEADGM" -> "HEAD_GM"
    "GM" -> "GM"
    "SENIOR_STAFF", "SENIOR STAFF", "SR_STAFF", "SR.STAFF" -> "SENIOR_STAFF"
    "STAFF", "MOD" -> "STAFF"
    "HELPER", "AYUDANTE" -> "HELPER"
    "VIP_PLUS", "VIP+", "VIPPLUS" -> "VIP_PLUS"
    "VIP" -> "VIP"
    else -> "JUGADOR"
}

fun roleSpecOf(role: String): GameRoleSpec {
    val code = normalizeRoleCode(role)
    return GAME_ROLES.firstOrNull { it.code == code } ?: GameRoleSpec(
        code = "JUGADOR",
        label = "JUGADOR",
        tagText = "Jugador",
        tier = StaffTier.JUGADOR,
        primaryHex = 0xFF90CAF9L,
        secondaryHex = 0xFF37474FL,
        shortSummary = "Jugador estándar sin privilegios administrativos."
    )
}

fun staffTierOf(role: String): StaffTier = roleSpecOf(role).tier

fun isStrictOwnerRole(role: String): Boolean = staffTierOf(role) == StaffTier.OWNER
fun isOwnerRole(role: String): Boolean = staffTierOf(role) >= StaffTier.CO_OWNER
fun isStaffOnlyRole(role: String): Boolean = staffTierOf(role) in setOf(StaffTier.HELPER, StaffTier.STAFF, StaffTier.SENIOR_STAFF, StaffTier.ADMIN)
fun isGmOnlyRole(role: String): Boolean = staffTierOf(role) in setOf(StaffTier.GM, StaffTier.HEAD_GM)
fun isHelperRole(role: String): Boolean = staffTierOf(role) == StaffTier.HELPER
fun isAdminOrHigher(role: String): Boolean = staffTierOf(role) >= StaffTier.ADMIN
fun isGmOrHigher(role: String): Boolean = staffTierOf(role) >= StaffTier.GM
fun isStaffOrHigher(role: String): Boolean = staffTierOf(role) >= StaffTier.HELPER
fun isVipOrHigher(role: String): Boolean = staffTierOf(role) >= StaffTier.VIP

fun canGiveCurrency(role: String, coOwnerAllowed: Boolean): Boolean = when (staffTierOf(role)) {
    StaffTier.OWNER -> true
    StaffTier.CO_OWNER -> coOwnerAllowed
    else -> false
}

fun canGiveXpOrItems(role: String): Boolean = staffTierOf(role) in setOf(
    StaffTier.OWNER, StaffTier.CO_OWNER, StaffTier.HEAD_GM, StaffTier.GM
)

fun canBanPlayers(role: String): Boolean = staffTierOf(role) in setOf(
    StaffTier.OWNER, StaffTier.CO_OWNER, StaffTier.ADMIN, StaffTier.HEAD_GM, StaffTier.GM
)

fun canUnbanPlayers(role: String): Boolean = staffTierOf(role) in setOf(
    StaffTier.OWNER, StaffTier.CO_OWNER, StaffTier.ADMIN
)

fun canMutePlayers(role: String): Boolean = staffTierOf(role) >= StaffTier.STAFF
fun canKickPlayers(role: String): Boolean = staffTierOf(role) >= StaffTier.STAFF
fun canRestartServer(role: String): Boolean = staffTierOf(role) >= StaffTier.ADMIN
fun canChangeMap(role: String): Boolean = staffTierOf(role) >= StaffTier.CO_OWNER
fun canUseGodMode(role: String): Boolean = staffTierOf(role) in setOf(StaffTier.OWNER, StaffTier.CO_OWNER, StaffTier.HEAD_GM)
fun canTeleportPlayers(role: String): Boolean = staffTierOf(role) in setOf(StaffTier.OWNER, StaffTier.CO_OWNER, StaffTier.HEAD_GM, StaffTier.GM)
fun canViewLogs(role: String): Boolean = staffTierOf(role) >= StaffTier.ADMIN
fun canCreateEvents(role: String): Boolean = staffTierOf(role) >= StaffTier.GM
fun canManageRoles(role: String): Boolean = staffTierOf(role) >= StaffTier.CO_OWNER

fun maxMuteDurationForRole(role: String): String = when (staffTierOf(role)) {
    StaffTier.STAFF -> "30min"
    StaffTier.SENIOR_STAFF -> "1h"
    StaffTier.HELPER -> "NONE"
    else -> "24h"
}

fun xpMultiplierForRole(role: String): Float = when (staffTierOf(role)) {
    StaffTier.VIP_PLUS -> 3.0f
    StaffTier.VIP -> 2.0f
    else -> 1.0f
}

fun coinMultiplierForRole(role: String): Float = when (staffTierOf(role)) {
    StaffTier.VIP_PLUS -> 2.0f
    StaffTier.VIP -> 1.5f
    else -> 1.0f
}

fun roleDisplayLabel(role: String): String = roleSpecOf(role).label


// ═══════════════════════════════════════════════════════════════════════════
//  STRUCTURED SANCTION RECORD (encoded cleanly inside banReason <= 200 chars)
// ═══════════════════════════════════════════════════════════════════════════

data class SanctionRecord(
    val type: String, // WARN, MUTE, KICK, SUSPEND, BAN
    val reason: String,
    val durationLabel: String, // "10min", "30min", "1h", "6h", "12h", "24h", "3d", "7d", "PERMANENTE"
    val actorName: String,
    val actorRole: String, // GM, STAFF, OWNER
    val dateStr: String,
    val expiresAtMs: Long = 0L // 0 = permanent or instant (kick/warn)
) {
    fun encode(): String {
        val cleanReason = reason.replace("|", "/").trim().take(72).ifBlank { "Incumplimiento de normas" }
        val cleanActor = actorName.replace("|", "").trim().take(24).ifBlank { "Sistema" }
        val cleanRole = roleDisplayLabel(actorRole)
        val cleanDur = durationLabel.replace("|", "").trim().take(18).ifBlank { "PERMANENTE" }
        val cleanDate = dateStr.replace("|", "").trim().take(20)
        return "SNC|$type|$cleanReason|$cleanDur|$cleanActor|$cleanRole|$cleanDate|$expiresAtMs".take(200)
    }

    fun isCurrentlyActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (expiresAtMs <= 0L) return true
        return nowMs < expiresAtMs
    }

    fun remainingText(nowMs: Long = System.currentTimeMillis()): String {
        if (expiresAtMs <= 0L) return if (type == "BAN") "Permanente" else durationLabel
        val remSec = ((expiresAtMs - nowMs).coerceAtLeast(0L) / 1000L)
        if (remSec <= 0L) return "Finalizada"
        val days = remSec / 86400
        val hours = (remSec % 86400) / 3600
        val mins = (remSec % 3600) / 60
        return when {
            days > 0 -> "${days}d ${hours}h"
            hours > 0 -> "${hours}h ${mins}m"
            else -> "${mins.coerceAtLeast(1)}m"
        }
    }

    companion object {
        fun nowDateStr(): String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        fun durationToMs(durationLabel: String): Long = when (durationLabel.uppercase()) {
            "2MIN", "2M" -> 2 * 60_000L
            "10MIN", "10M" -> 10 * 60_000L
            "30MIN", "30M" -> 30 * 60_000L
            "1H" -> 60 * 60_000L
            "6H" -> 6 * 60 * 60_000L
            "12H" -> 12 * 60 * 60_000L
            "24H", "1D" -> 24 * 60 * 60_000L
            "3D" -> 3 * 24 * 60 * 60_000L
            "7D" -> 7 * 24 * 60 * 60_000L
            else -> 0L
        }

        fun decode(raw: String, fallbackType: String = "BAN"): SanctionRecord? {
            if (raw.isBlank()) return null
            if (!raw.startsWith("SNC|")) {
                return SanctionRecord(
                    type = fallbackType,
                    reason = raw.take(120),
                    durationLabel = if (fallbackType == "BAN") "PERMANENTE" else "TEMPORAL",
                    actorName = "Moderación",
                    actorRole = "STAFF",
                    dateStr = nowDateStr(),
                    expiresAtMs = 0L
                )
            }
            val parts = raw.split("|")
            if (parts.size < 7) return null
            return SanctionRecord(
                type = parts.getOrNull(1).orEmpty().ifBlank { fallbackType },
                reason = parts.getOrNull(2).orEmpty().ifBlank { "Incumplimiento de normas" },
                durationLabel = parts.getOrNull(3).orEmpty().ifBlank { "PERMANENTE" },
                actorName = parts.getOrNull(4).orEmpty().ifBlank { "Moderación" },
                actorRole = parts.getOrNull(5).orEmpty().ifBlank { "STAFF" },
                dateStr = parts.getOrNull(6).orEmpty().ifBlank { nowDateStr() },
                expiresAtMs = parts.getOrNull(7)?.toLongOrNull() ?: 0L
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  PANEL CUSTOMIZATION (Shared across OWNER, STAFF, GM panels)
// ═══════════════════════════════════════════════════════════════════════════

data class PanelThemeConfig(
    val titleText: String,
    val bgHex: Long,
    val accentHex: Long,
    val buttonHex: Long,
    val animatedBg: Boolean = true,
    val opacity: Float = 0.88f,
    val bgImagePath: String = ""
) {
    val bgColor: Color get() = Color(bgHex)
    val accentColor: Color get() = Color(accentHex)
    val buttonColor: Color get() = Color(buttonHex)
}

val PANEL_BG_SWATCHES: List<Pair<String, Long>> = listOf(
    "Abisal" to 0xFF041C32L,
    "Púrpura" to 0xFF1F0C38L,
    "Carmesí" to 0xFF330A14L,
    "Dorado" to 0xFF2B2004L,
    "Esmeralda" to 0xFF06291EL,
    "Obsidiana" to 0xFF0A0D12L
)

val PANEL_ACCENT_SWATCHES: List<Pair<String, Long>> = listOf(
    "Cian" to 0xFF00E5FFL,
    "Violeta" to 0xFFC048FFL,
    "Oro" to 0xFFFFD54FL,
    "Rojo" to 0xFFFF4D5EL,
    "Neón" to 0xFF00E676L,
    "Rosa" to 0xFFFF4081L
)

fun defaultPanelTheme(roleKey: String): PanelThemeConfig = when (roleKey.uppercase()) {
    "STAFF" -> PanelThemeConfig(
        titleText = "STAFF PANEL",
        bgHex = 0xFF1F0C38L,
        accentHex = 0xFFFFD54FL,
        buttonHex = 0xFFC048FFL,
        animatedBg = true,
        opacity = 0.88f
    )
    "GM" -> PanelThemeConfig(
        titleText = "GM PANEL",
        bgHex = 0xFF041C32L,
        accentHex = 0xFF00E5FFL,
        buttonHex = 0xFF00B8D4L,
        animatedBg = true,
        opacity = 0.88f
    )
    else -> PanelThemeConfig(
        titleText = "PANEL CREADOR",
        bgHex = 0xFF041C32L,
        accentHex = 0xFF00E5FFL,
        buttonHex = 0xFF00E676L,
        animatedBg = true,
        opacity = 0.88f
    )
}

// ═══════════════════════════════════════════════════════════════════════════
//  GM / STAFF EVENTS, REQUIREMENTS & WARNINGS
// ═══════════════════════════════════════════════════════════════════════════

data class RequirementItem(val label: String, val met: Boolean, val detail: String)

fun evaluateGmRequirements(
    account: AccountEntity,
    ageYears: Int = 14,
    accountDays: Int = 30,
    bansLast30d: Int = 0,
    warnsLast30d: Int = 0,
    hoursPlayed14d: Int = 15,
    discordDays: Int = 14,
    interviewPassed: Boolean = false,
    hasBannedAlts: Boolean = false
): List<RequirementItem> = listOf(
    RequirementItem("Mínimo 14 años", ageYears >= 14, "$ageYears años"),
    RequirementItem("Cuenta 30 días", accountDays >= 30, "$accountDays/30 días"),
    RequirementItem("Nivel 25", account.level >= 25, "Nv.${account.level}/25"),
    RequirementItem("0 baneos y máx 1 warn (30d)", bansLast30d == 0 && warnsLast30d <= 1, "$bansLast30d ban • $warnsLast30d warn"),
    RequirementItem("15h jugadas en 14 días", hoursPlayed14d >= 15, "${hoursPlayed14d}h/15h"),
    RequirementItem("Discord 14 días", discordDays >= 14, "$discordDays/14 días"),
    RequirementItem("Entrevista con Staff/Owner", interviewPassed, if (interviewPassed) "Aprobada" else "Pendiente"),
    RequirementItem("Sin cuentas baneadas", !hasBannedAlts, if (!hasBannedAlts) "Limpio" else "Cuenta baneada")
)

fun evaluateStaffRequirements(
    account: AccountEntity,
    gmDaysNoAbuse: Int = 0,
    ageYears: Int = 16,
    accountDays: Int = 90,
    bansLast60d: Int = 0,
    warnsLast60d: Int = 0,
    hoursPlayed30d: Int = 40,
    correctModActions: Int = 0,
    recommended: Boolean = false,
    ownerInterviewPassed: Boolean = false,
    twoFactorEnabled: Boolean = false
): List<RequirementItem> = listOf(
    RequirementItem("GM 30 días sin abusos", gmDaysNoAbuse >= 30, "$gmDaysNoAbuse/30 días"),
    RequirementItem("Mínimo 16 años", ageYears >= 16, "$ageYears años"),
    RequirementItem("Cuenta 90 días", accountDays >= 90, "$accountDays/90 días"),
    RequirementItem("Nivel 50", account.level >= 50, "Nv.${account.level}/50"),
    RequirementItem("0 baneos y 0 warns (60d)", bansLast60d == 0 && warnsLast60d == 0, "$bansLast60d ban • $warnsLast60d warn"),
    RequirementItem("40h jugadas en 30 días", hoursPlayed30d >= 40, "${hoursPlayed30d}h/40h"),
    RequirementItem("50 moderaciones correctas (GM)", correctModActions >= 50, "$correctModActions/50"),
    RequirementItem("Recomendado por Staff/Owner", recommended, if (recommended) "Sí" else "Falta"),
    RequirementItem("Entrevista final con Owner", ownerInterviewPassed, if (ownerInterviewPassed) "Aprobada" else "Pendiente"),
    RequirementItem("2FA activado", twoFactorEnabled, if (twoFactorEnabled) "Activo" else "Inactivo")
)

data class GmEventProposal(
    val id: String,
    val title: String, // Carrera, Escondite, Caza
    val rewardCoins: Int,
    val maxWinners: Int,
    val createdBy: String,
    val status: String, // PENDIENTE, APROBADO, ACTIVO, RECHAZADO
    val createdAt: Long
)

data class ModHistoryRecord(
    val id: String,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val targetName: String,
    val reason: String,
    val duration: String,
    val timestamp: Long
)

// ═══════════════════════════════════════════════════════════════════════════
//  REAL-MONEY COINS & GEMS STORE CATALOG + ANTI-FRAUD PURCHASE HISTORY
// ═══════════════════════════════════════════════════════════════════════════

enum class CurrencyPackKind { COINS, GEMS }

enum class PaymentMethod(val id: String, val label: String, val tag: String) {
    CARD("CARD", "Tarjeta", "Visa / MC"),
    PAYPAL("PAYPAL", "PayPal", "Express"),
    OFFICIAL_STORE("STORE", "Google Play / App Store", "Oficial"),
    YAPE_PLIN("YAPE_PLIN", "Yape / Plin", "Perú")
}

data class CurrencyPackage(
    val id: String,
    val kind: CurrencyPackKind,
    val amount: Int,
    val priceUsd: Double,
    val badge: String? = null, // "MÁS VENDIDO", "MEJOR OFERTA"
    val bonusLabel: String? = null, // "+Badge VIP", "+Tiburón Exclusivo"
    val grantsVipBadge: Boolean = false,
    val grantsExclusiveSharkId: String? = null
)

val COIN_PACKAGES: List<CurrencyPackage> = listOf(
    CurrencyPackage("coins_1000", CurrencyPackKind.COINS, 1_000, 0.99),
    CurrencyPackage("coins_5500", CurrencyPackKind.COINS, 5_500, 3.99, badge = "MÁS VENDIDO"),
    CurrencyPackage("coins_12000", CurrencyPackKind.COINS, 12_000, 6.99),
    CurrencyPackage("coins_30000", CurrencyPackKind.COINS, 30_000, 14.99),
    CurrencyPackage("coins_100000", CurrencyPackKind.COINS, 100_000, 39.99, badge = "MEJOR OFERTA", bonusLabel = "+ Badge VIP", grantsVipBadge = true)
)

val GEM_PACKAGES: List<CurrencyPackage> = listOf(
    CurrencyPackage("gems_100", CurrencyPackKind.GEMS, 100, 0.99),
    CurrencyPackage("gems_550", CurrencyPackKind.GEMS, 550, 4.99, badge = "MÁS VENDIDO"),
    CurrencyPackage("gems_1200", CurrencyPackKind.GEMS, 1_200, 9.99),
    CurrencyPackage("gems_3000", CurrencyPackKind.GEMS, 3_000, 19.99),
    CurrencyPackage("gems_10000", CurrencyPackKind.GEMS, 10_000, 49.99, badge = "MEJOR OFERTA", bonusLabel = "+ Tiburón Exclusivo", grantsExclusiveSharkId = "leviathan_crystal")
)

const val DAILY_SPEND_LIMIT_USD = 100.0

data class StorePurchaseRecord(
    val txId: String,
    val accountId: Int,
    val buyerName: String,
    val packId: String,
    val kind: CurrencyPackKind,
    val baseAmount: Int,
    val deliveredAmount: Int,
    val priceUsd: Double,
    val methodLabel: String,
    val bonusNotes: String,
    val status: String, // COMPLETED, REFUNDED
    val timestamp: Long
)

// ═══════════════════════════════════════════════════════════════════════════
//  PERSISTENT GOVERNANCE & STORE PREFS (Zero Room migration crash risk!)
// ═══════════════════════════════════════════════════════════════════════════

class GovernancePrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("shark_governance_store_v1", Context.MODE_PRIVATE)

    fun loadTheme(roleKey: String): PanelThemeConfig {
        val def = defaultPanelTheme(roleKey)
        val raw = prefs.getString("theme_${roleKey.uppercase()}", null) ?: return def
        return runCatching {
            val o = JSONObject(raw)
            PanelThemeConfig(
                titleText = o.optString("title", def.titleText).ifBlank { def.titleText },
                bgHex = o.optLong("bg", def.bgHex),
                accentHex = o.optLong("accent", def.accentHex),
                buttonHex = o.optLong("btn", def.buttonHex),
                animatedBg = o.optBoolean("anim", def.animatedBg),
                opacity = o.optDouble("alpha", def.opacity.toDouble()).toFloat().coerceIn(0.45f, 1f),
                bgImagePath = o.optString("bgImg", "")
            )
        }.getOrDefault(def)
    }

    fun saveTheme(roleKey: String, theme: PanelThemeConfig) {
        val o = JSONObject().apply {
            put("title", theme.titleText.take(26))
            put("bg", theme.bgHex)
            put("accent", theme.accentHex)
            put("btn", theme.buttonHex)
            put("anim", theme.animatedBg)
            put("alpha", theme.opacity.toDouble())
            put("bgImg", theme.bgImagePath)
        }
        prefs.edit().putString("theme_${roleKey.uppercase()}", o.toString()).apply()
    }

    fun resetTheme(roleKey: String): PanelThemeConfig {
        prefs.edit().remove("theme_${roleKey.uppercase()}").apply()
        return defaultPanelTheme(roleKey)
    }

    fun getGemPromoEndsAtMs(): Long = prefs.getLong("gem_promo_24h_end_ms", 0L)

    fun isGemPromoActive(nowMs: Long = System.currentTimeMillis()): Boolean =
        getGemPromoEndsAtMs() > nowMs

    fun setGemPromo24h(enabled: Boolean): Long {
        val endMs = if (enabled) System.currentTimeMillis() + 24 * 60 * 60_000L else 0L
        prefs.edit().putLong("gem_promo_24h_end_ms", endMs).apply()
        return endMs
    }

    fun isCoOwnerCurrencyAllowed(): Boolean = prefs.getBoolean("co_owner_currency_allowed", false)
    fun setCoOwnerCurrencyAllowed(allowed: Boolean) {
        prefs.edit().putBoolean("co_owner_currency_allowed", allowed).apply()
    }

    fun hasUsedFirstPurchase(accountId: Int): Boolean =
        prefs.getBoolean("first_buy_done_$accountId", false)

    fun markFirstPurchaseDone(accountId: Int) {
        prefs.edit().putBoolean("first_buy_done_$accountId", true).apply()
    }

    fun getLastGmKickMs(actorKey: String): Long = prefs.getLong("gm_last_kick_$actorKey", 0L)
    fun setLastGmKickMs(actorKey: String, ts: Long) {
        prefs.edit().putLong("gm_last_kick_$actorKey", ts).apply()
    }

    fun getAbuseCount(targetKey: String): Int = prefs.getInt("abuse_cnt_$targetKey", 0)
    fun incrementAbuseCount(targetKey: String): Int {
        val next = getAbuseCount(targetKey) + 1
        prefs.edit().putInt("abuse_cnt_$targetKey", next).apply()
        return next
    }

    fun loadPurchases(): List<StorePurchaseRecord> {
        val raw = prefs.getString("purchases_json", "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                StorePurchaseRecord(
                    txId = o.optString("txId"),
                    accountId = o.optInt("accId"),
                    buyerName = o.optString("buyer"),
                    packId = o.optString("packId"),
                    kind = if (o.optString("kind") == "GEMS") CurrencyPackKind.GEMS else CurrencyPackKind.COINS,
                    baseAmount = o.optInt("base"),
                    deliveredAmount = o.optInt("deliv"),
                    priceUsd = o.optDouble("price"),
                    methodLabel = o.optString("method"),
                    bonusNotes = o.optString("bonus"),
                    status = o.optString("status", "COMPLETED"),
                    timestamp = o.optLong("ts")
                )
            }.sortedByDescending { it.timestamp }
        }.getOrDefault(emptyList())
    }

    fun savePurchases(list: List<StorePurchaseRecord>) {
        val arr = JSONArray()
        list.take(150).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("txId", r.txId)
                    put("accId", r.accountId)
                    put("buyer", r.buyerName)
                    put("packId", r.packId)
                    put("kind", r.kind.name)
                    put("base", r.baseAmount)
                    put("deliv", r.deliveredAmount)
                    put("price", r.priceUsd)
                    put("method", r.methodLabel)
                    put("bonus", r.bonusNotes)
                    put("status", r.status)
                    put("ts", r.timestamp)
                }
            )
        }
        prefs.edit().putString("purchases_json", arr.toString()).apply()
    }

    fun spentTodayUsd(accountId: Int, nowMs: Long = System.currentTimeMillis()): Double {
        val startOfWindow = nowMs - 24 * 60 * 60_000L
        return loadPurchases()
            .filter { it.accountId == accountId && it.status == "COMPLETED" && it.timestamp >= startOfWindow }
            .sumOf { it.priceUsd }
    }

    fun newTransactionId(): String =
        "TXN-${UUID.randomUUID().toString().replace("-", "").take(10).uppercase()}"

    fun loadEvents(): List<GmEventProposal> {
        val raw = prefs.getString("gm_events_json", "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                GmEventProposal(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    rewardCoins = o.optInt("reward"),
                    maxWinners = o.optInt("winners"),
                    createdBy = o.optString("by"),
                    status = o.optString("status", "PENDIENTE"),
                    createdAt = o.optLong("ts")
                )
            }.sortedByDescending { it.createdAt }
        }.getOrDefault(emptyList())
    }

    fun saveEvents(list: List<GmEventProposal>) {
        val arr = JSONArray()
        list.take(40).forEach { ev ->
            arr.put(
                JSONObject().apply {
                    put("id", ev.id)
                    put("title", ev.title)
                    put("reward", ev.rewardCoins)
                    put("winners", ev.maxWinners)
                    put("by", ev.createdBy)
                    put("status", ev.status)
                    put("ts", ev.createdAt)
                }
            )
        }
        prefs.edit().putString("gm_events_json", arr.toString()).apply()
    }

    fun loadModHistory(): List<ModHistoryRecord> {
        val raw = prefs.getString("mod_history_json", "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ModHistoryRecord(
                    id = o.optString("id"),
                    actorName = o.optString("actor"),
                    actorRole = o.optString("role"),
                    action = o.optString("action"),
                    targetName = o.optString("target"),
                    reason = o.optString("reason"),
                    duration = o.optString("dur"),
                    timestamp = o.optLong("ts")
                )
            }.sortedByDescending { it.timestamp }
        }.getOrDefault(emptyList())
    }

    fun appendModHistory(entry: ModHistoryRecord) {
        val current = loadModHistory().toMutableList()
        current.add(0, entry)
        val arr = JSONArray()
        current.take(200).forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("actor", m.actorName)
                    put("role", m.actorRole)
                    put("action", m.action)
                    put("target", m.targetName)
                    put("reason", m.reason)
                    put("dur", m.duration)
                    put("ts", m.timestamp)
                }
            )
        }
        prefs.edit().putString("mod_history_json", arr.toString()).apply()
    }

    fun clearModHistory() {
        prefs.edit().putString("mod_history_json", "[]").apply()
    }

    fun loadCodeClaims(): List<CodeClaimRecord> {
        val raw = prefs.getString("code_claims_json", null)
        if (raw.isNullOrBlank()) return defaultCodeClaims()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CodeClaimRecord(
                    id = o.optString("id"),
                    code = o.optString("code"),
                    playerName = o.optString("player"),
                    coins = o.optInt("coins", 0),
                    gems = o.optInt("gems", 0),
                    vipLabel = o.optString("vip", "Sin VIP"),
                    timestamp = o.optLong("ts", System.currentTimeMillis()),
                    verified = o.optBoolean("verified", true)
                )
            }.sortedByDescending { it.timestamp }
        }.getOrDefault(defaultCodeClaims())
    }

    fun appendCodeClaim(entry: CodeClaimRecord) {
        val current = loadCodeClaims().toMutableList()
        current.add(0, entry)
        val arr = JSONArray()
        current.take(200).forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("code", c.code)
                    put("player", c.playerName)
                    put("coins", c.coins)
                    put("gems", c.gems)
                    put("vip", c.vipLabel)
                    put("ts", c.timestamp)
                    put("verified", c.verified)
                }
            )
        }
        prefs.edit().putString("code_claims_json", arr.toString()).apply()
    }

    fun loadCreatorEvents(): List<CreatorEventRecord> {
        val raw = prefs.getString("creator_events_json", null)
        if (raw.isNullOrBlank()) return defaultCreatorEvents()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CreatorEventRecord(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    category = o.optString("category", "PVP"),
                    description = o.optString("desc"),
                    rewardLabel = o.optString("reward"),
                    timerLabel = o.optString("timer"),
                    maxPlayersLabel = o.optString("players", "Ilimitados"),
                    isActive = o.optBoolean("active", true)
                )
            }
        }.getOrDefault(defaultCreatorEvents())
    }

    fun saveCreatorEvents(list: List<CreatorEventRecord>) {
        val arr = JSONArray()
        list.take(50).forEach { ev ->
            arr.put(
                JSONObject().apply {
                    put("id", ev.id)
                    put("title", ev.title)
                    put("category", ev.category)
                    put("desc", ev.description)
                    put("reward", ev.rewardLabel)
                    put("timer", ev.timerLabel)
                    put("players", ev.maxPlayersLabel)
                    put("active", ev.isActive)
                }
            )
        }
        prefs.edit().putString("creator_events_json", arr.toString()).apply()
    }
}

data class CodeClaimRecord(
    val id: String,
    val code: String,
    val playerName: String,
    val coins: Int,
    val gems: Int,
    val vipLabel: String,
    val timestamp: Long = System.currentTimeMillis(),
    val verified: Boolean = true
)

data class CreatorEventRecord(
    val id: String,
    val title: String,
    val category: String, // PVP, Especiales, Recompensas, Temporales, Globales
    val description: String,
    val rewardLabel: String,
    val timerLabel: String,
    val maxPlayersLabel: String = "Ilimitados",
    val isActive: Boolean = true
)

private fun defaultCodeClaims(): List<CodeClaimRecord> {
    val now = System.currentTimeMillis()
    return listOf(
        CodeClaimRecord("clm_1", "SHARKVOL-2354", "SharkDev23", 100_000, 0, "VIP", now - 2 * 60_000L, true),
        CodeClaimRecord("clm_2", "SHARKNEW-9981", "MarLuna", 50_000, 100, "Sin VIP", now - 15 * 60_000L, true),
        CodeClaimRecord("clm_3", "ABYSS-2027", "DarkShark", 25_000, 50, "Sin VIP", now - 48 * 60_000L, true)
    )
}

private fun defaultCreatorEvents(): List<CreatorEventRecord> = listOf(
    CreatorEventRecord("ev_realeza", "Evento de Realeza", "PVP", "Demuestra tu poder y consigue la corona para ser el rey del océano.", "10,000 monedas + VIP", "Termina en: 1d 5h 32m", "Ilimitados", true),
    CreatorEventRecord("ev_zombi", "Evento Zombi", "Especiales", "Sobrevive a la horda infectada en el océano profundo.", "25,000 monedas + 120 gemas", "Inicia en: 2d 3h 10m", "32 jugadores", false),
    CreatorEventRecord("ev_regalos", "Evento de Regalos", "Recompensas", "Inicia sesión cada día y obtén cofres y premios especiales.", "5,000 monedas + 50 gemas", "Termina en: 3h 20m", "Ilimitados", true),
    CreatorEventRecord("ev_captura", "Evento de Captura", "Temporales", "Atrapa la mayor presa en la zona de coral para liderar el ranking.", "15,000 monedas + Estela", "Inicia en: 1d 22h 15m", "20 jugadores", false),
    CreatorEventRecord("ev_tsunami", "Tsunami Global", "Globales", "Corrientes extremas multiplicadas ×2 en todos los servidores.", "×2 XP + 8,000 monedas", "Termina en: 5h 12m", "Ilimitados", true)
)
