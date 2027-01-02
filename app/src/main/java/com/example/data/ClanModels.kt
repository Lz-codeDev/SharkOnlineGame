package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ClanEmblem(val id: String, val labelEs: String, val labelEn: String) {
    CROWN("crown", "Corona", "Crown"),
    SHARK_FIN("shark_fin", "Aleta", "Fin"),
    CLAW("claw", "Garras", "Claw"),
    TRIDENT("trident", "Tridente", "Trident"),
    STAR("star", "Estrella", "Star");

    companion object {
        fun fromId(id: String): ClanEmblem = entries.firstOrNull { it.id == id } ?: CROWN
    }
}

enum class ClanRole(val id: String, val labelEs: String, val labelEn: String, val order: Int) {
    LEADER("LEADER", "Líder", "Leader", 0),
    SUBLEADER("SUBLEADER", "Sublíder", "Subleader", 1),
    MEMBER("MEMBER", "Miembro", "Member", 2);

    companion object {
        fun fromId(id: String): ClanRole = entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MEMBER
    }
}

enum class ClanPrivacy(val id: String, val labelEs: String, val labelEn: String) {
    CLAN_ONLY("CLAN_ONLY", "Solo Clan", "Clan Only"),
    PRIVATE("PRIVATE", "Privada", "Private"),
    PUBLIC("PUBLIC", "Pública", "Public");

    companion object {
        fun fromId(id: String): ClanPrivacy = entries.firstOrNull { it.id == id } ?: CLAN_ONLY
    }
}

enum class ClanRoomMode(val id: String, val labelEs: String, val labelEn: String, val maxSuggested: Int) {
    TEAM_COMBAT("TEAM_COMBAT", "Combate en Equipo", "Team Combat", 12),
    CLAN_ONLY("CLAN_ONLY", "Solo Clan", "Clan Only", 10),
    SURVIVAL("SURVIVAL", "Supervivencia", "Survival", 16);

    companion object {
        fun fromId(id: String): ClanRoomMode = entries.firstOrNull { it.id == id } ?: TEAM_COMBAT
    }
}

data class ClanColorTheme(
    val id: String,
    val labelEs: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    val primary: Color get() = Color(primaryHex)
    val secondary: Color get() = Color(secondaryHex)
}

val ClanColorThemes: List<ClanColorTheme> = listOf(
    ClanColorTheme("electric_blue", "Azul Eléctrico", 0xFF00D4FF, 0xFF0057FF),
    ClanColorTheme("neon_purple", "Morado Neón", 0xFFC850FF, 0xFF6A00FF),
    ClanColorTheme("emerald_tide", "Esmeralda", 0xFF00F5A0, 0xFF009B72),
    ClanColorTheme("crimson_jaw", "Carmesí", 0xFFFF3864, 0xFF9C002B),
    ClanColorTheme("solar_gold", "Oro Imperial", 0xFFFFD54F, 0xFFFF8F00)
)

fun clanThemeById(id: String): ClanColorTheme =
    ClanColorThemes.firstOrNull { it.id == id } ?: ClanColorThemes.first()

data class ClanMember(
    val id: String,
    val name: String,
    val role: ClanRole,
    val isOnline: Boolean,
    val level: Int = 12,
    val trophies: Int = 1200,
    val killsTotal: Int = 0
)

data class ClanJoinRequest(
    val id: String,
    val playerName: String,
    val level: Int,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class ClanInfo(
    val id: String,
    val name: String,
    val tag: String,
    val description: String,
    val emblem: ClanEmblem,
    val themeId: String,
    val level: Int = 1,
    val xp: Int = 0,
    val xpToNext: Int = 1000,
    val maxMembers: Int = 20,
    val leaderName: String,
    val createdDate: String,
    val rankingPoints: Int = 1200,
    val warsWon: Int = 0,
    val warsLost: Int = 0,
    val members: List<ClanMember> = emptyList(),
    val bannerUri: String = "",
    val photoUri: String = "",
    val bannerBase64: String = "",
    val photoBase64: String = ""
)

data class ClanRoomConfig(
    val id: String,
    val name: String,
    val mode: ClanRoomMode,
    val maxPlayers: Int,
    val privacy: ClanPrivacy,
    val hasPassword: Boolean,
    val password: String,
    val clanName: String,
    val biomeId: String = "ocean",
    val createdAt: Long = System.currentTimeMillis()
)

data class ClanWarSettings(
    val targetWins: Int = 6,
    val isCustomTarget: Boolean = false,
    val mapBiomeId: String = "ocean",
    val matchTimeSec: Int = 120, // 2:00 default
    val maxPerClan: Int = 6,
    val mode: ClanRoomMode = ClanRoomMode.TEAM_COMBAT,
    val allowSpectators: Boolean = true,
    val password: String = "",
    val noBosses: Boolean = false,
    val noOpPowers: Boolean = false,
    val friendlyFireOff: Boolean = true,
    val damageBoost: Boolean = false
)

data class ClanWarChatMessage(
    val id: String,
    val sender: String,
    val role: ClanRole,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class ClanWarState(
    val clanA: ClanInfo,
    val clanB: ClanInfo,
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val roundNumber: Int = 1,
    val settings: ClanWarSettings = ClanWarSettings(),
    val liveMatchKillsA: Int = 0,
    val liveMatchKillsB: Int = 0,
    val chatMessages: List<ClanWarChatMessage> = emptyList(),
    val isActiveMatch: Boolean = false
)

data class ClanWarPlayerStat(
    val name: String,
    val clanName: String,
    val isTeamA: Boolean,
    val kills: Int,
    val deaths: Int,
    val damage: Int,
    val score: Int
)

data class ClanWarResult(
    val clanAName: String,
    val clanAEmblem: ClanEmblem,
    val clanAThemeId: String,
    val clanBName: String,
    val clanBEmblem: ClanEmblem,
    val clanBThemeId: String,
    val finalScoreA: Int,
    val finalScoreB: Int,
    val winnerIsA: Boolean,
    val mvpName: String,
    val mvpClan: String,
    val topPlayers: List<ClanWarPlayerStat>,
    val rewardCoins: Int,
    val rewardGems: Int,
    val rewardTrophies: Int,
    val mmrDelta: Int,
    val clanXpGain: Int
)

fun todayClanDate(): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

data class ClanWarChallenge(
    val id: String,
    val fromClanId: String,
    val fromClanName: String,
    val fromClanTag: String,
    val fromEmblemId: String,
    val fromThemeId: String,
    val fromLeaderName: String,
    val targetWins: Int = 6,
    val matchTimeSec: Int = 120,
    val mapBiomeId: String = "ocean",
    val timestamp: Long = System.currentTimeMillis()
)

fun buildWaitingRivalClan(
    name: String = "Esperando Clan...",
    tag: String = "VS",
    emblem: ClanEmblem = ClanEmblem.CROWN,
    themeId: String = "neon_purple",
    leaderName: String = "—"
): ClanInfo = ClanInfo(
    id = "clan_waiting",
    name = name,
    tag = tag,
    description = "Esperando que un clan real acepte la solicitud de guerra.",
    emblem = emblem,
    themeId = themeId,
    level = 1,
    xp = 0,
    xpToNext = 1000,
    maxMembers = 20,
    leaderName = leaderName,
    createdDate = todayClanDate(),
    rankingPoints = 1200,
    warsWon = 0,
    warsLost = 0,
    members = emptyList()
)

fun buildDefaultJoinRequests(): List<ClanJoinRequest> = emptyList()

fun buildSeededClanMembers(leaderName: String): List<ClanMember> = listOf(
    ClanMember(
        id = "m_leader",
        name = leaderName.ifBlank { "Jugador" },
        role = ClanRole.LEADER,
        isOnline = true,
        level = 1,
        trophies = 1200,
        killsTotal = 0
    )
)

class ClanStore(context: Context) {
    private val prefs = context.getSharedPreferences("shark_clans_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_MY_CLAN = "my_clan_json"
        private const val KEY_REQUESTS = "join_requests_json"
        private const val KEY_ROOMS = "clan_rooms_json"
        private const val KEY_WAR_SETTINGS = "war_settings_json"
        private const val KEY_CLAN_DIRECTORY = "clan_directory_json"
        private const val KEY_PROFILE_PHOTO_PREFIX = "profile_photo_uri_"
        private const val KEY_PROFILE_BIO_PREFIX = "profile_bio_"
        private const val KEY_PROFILE_ALPHA_PREFIX = "profile_card_alpha_"
    }

    fun loadProfilePhotoUri(accountId: Int): String =
        prefs.getString("$KEY_PROFILE_PHOTO_PREFIX$accountId", "").orEmpty()

    fun saveProfilePhotoUri(accountId: Int, path: String) {
        if (path.isBlank()) {
            prefs.edit().remove("$KEY_PROFILE_PHOTO_PREFIX$accountId").apply()
        } else {
            prefs.edit().putString("$KEY_PROFILE_PHOTO_PREFIX$accountId", path).apply()
        }
    }

    fun loadProfileBio(accountId: Int): String =
        prefs.getString("$KEY_PROFILE_BIO_PREFIX$accountId", "").orEmpty()

    fun saveProfileBio(accountId: Int, bio: String) {
        prefs.edit().putString("$KEY_PROFILE_BIO_PREFIX$accountId", bio.take(120)).apply()
    }

    fun loadProfileCardAlpha(accountId: Int): Float =
        prefs.getFloat("$KEY_PROFILE_ALPHA_PREFIX$accountId", 0.52f).coerceIn(0.10f, 0.92f)

    fun saveProfileCardAlpha(accountId: Int, alpha: Float) {
        prefs.edit().putFloat("$KEY_PROFILE_ALPHA_PREFIX$accountId", alpha.coerceIn(0.10f, 0.92f)).apply()
    }

    fun loadMyClan(): ClanInfo? {
        val raw = prefs.getString(KEY_MY_CLAN, null) ?: return null
        val botMemberIds = setOf("m_sub1", "m_mem1", "m_mem2", "m_mem3", "m_mem4", "sd_1", "sd_2", "sd_3", "sd_4", "sd_5")
        return runCatching {
            val clan = decodeClan(JSONObject(raw))
            clan.copy(members = clan.members.filterNot { it.id in botMemberIds })
        }.getOrNull()
    }

    fun saveMyClan(clan: ClanInfo?) {
        if (clan == null) {
            prefs.edit().remove(KEY_MY_CLAN).apply()
        } else {
            prefs.edit().putString(KEY_MY_CLAN, encodeClan(clan).toString()).apply()
            saveClanToDirectory(clan)
        }
    }

    fun loadClanDirectory(): List<ClanInfo> {
        val raw = prefs.getString(KEY_CLAN_DIRECTORY, null)
        val parsed = if (!raw.isNullOrBlank()) {
            runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { i -> decodeClan(arr.getJSONObject(i)) }
            }.getOrElse { emptyList() }
        } else emptyList()
        val mine = loadMyClan()
        return if (mine != null && parsed.none { it.id == mine.id }) {
            listOf(mine) + parsed
        } else parsed
    }

    fun saveClanToDirectory(clan: ClanInfo) {
        val existing = loadClanDirectory().filterNot { it.id == clan.id }
        val updated = (listOf(clan) + existing).take(100)
        val arr = JSONArray()
        updated.forEach { arr.put(encodeClan(it)) }
        prefs.edit().putString(KEY_CLAN_DIRECTORY, arr.toString()).apply()
    }

    fun loadRequests(): List<ClanJoinRequest> {
        val raw = prefs.getString(KEY_REQUESTS, null) ?: return buildDefaultJoinRequests()
        val botReqIds = setOf("req_sharkplay", "req_abyssal")
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ClanJoinRequest(
                    id = o.optString("id"),
                    playerName = o.optString("playerName"),
                    level = o.optInt("level", 1),
                    message = o.optString("message"),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            }.filterNot { it.id in botReqIds }
        }.getOrElse { emptyList() }
    }

    fun saveRequests(list: List<ClanJoinRequest>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("playerName", r.playerName)
                    put("level", r.level)
                    put("message", r.message)
                    put("timestamp", r.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_REQUESTS, arr.toString()).apply()
    }

    fun loadRooms(): List<ClanRoomConfig> {
        val raw = prefs.getString(KEY_ROOMS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ClanRoomConfig(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    mode = ClanRoomMode.fromId(o.optString("mode")),
                    maxPlayers = o.optInt("maxPlayers", 10),
                    privacy = ClanPrivacy.fromId(o.optString("privacy")),
                    hasPassword = o.optBoolean("hasPassword", false),
                    password = o.optString("password"),
                    clanName = o.optString("clanName"),
                    biomeId = o.optString("biomeId", "ocean"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }.getOrElse { emptyList() }
    }

    fun saveRooms(rooms: List<ClanRoomConfig>) {
        val arr = JSONArray()
        rooms.forEach { room ->
            arr.put(
                JSONObject().apply {
                    put("id", room.id)
                    put("name", room.name)
                    put("mode", room.mode.id)
                    put("maxPlayers", room.maxPlayers)
                    put("privacy", room.privacy.id)
                    put("hasPassword", room.hasPassword)
                    put("password", room.password)
                    put("clanName", room.clanName)
                    put("biomeId", room.biomeId)
                    put("createdAt", room.createdAt)
                }
            )
        }
        prefs.edit().putString(KEY_ROOMS, arr.toString()).apply()
    }

    fun loadWarSettings(): ClanWarSettings {
        val raw = prefs.getString(KEY_WAR_SETTINGS, null) ?: return ClanWarSettings()
        return runCatching {
            val o = JSONObject(raw)
            ClanWarSettings(
                targetWins = o.optInt("targetWins", 6).coerceIn(1, 25),
                isCustomTarget = o.optBoolean("isCustomTarget", false),
                mapBiomeId = o.optString("mapBiomeId", "ocean"),
                matchTimeSec = o.optInt("matchTimeSec", 120).coerceIn(60, 900),
                maxPerClan = o.optInt("maxPerClan", 6).coerceIn(2, 10),
                mode = ClanRoomMode.fromId(o.optString("mode")),
                allowSpectators = o.optBoolean("allowSpectators", true),
                password = o.optString("password"),
                noBosses = o.optBoolean("noBosses", false),
                noOpPowers = o.optBoolean("noOpPowers", false),
                friendlyFireOff = o.optBoolean("friendlyFireOff", true),
                damageBoost = o.optBoolean("damageBoost", false)
            )
        }.getOrElse { ClanWarSettings() }
    }

    fun saveWarSettings(s: ClanWarSettings) {
        val o = JSONObject().apply {
            put("targetWins", s.targetWins)
            put("isCustomTarget", s.isCustomTarget)
            put("mapBiomeId", s.mapBiomeId)
            put("matchTimeSec", s.matchTimeSec)
            put("maxPerClan", s.maxPerClan)
            put("mode", s.mode.id)
            put("allowSpectators", s.allowSpectators)
            put("password", s.password)
            put("noBosses", s.noBosses)
            put("noOpPowers", s.noOpPowers)
            put("friendlyFireOff", s.friendlyFireOff)
            put("damageBoost", s.damageBoost)
        }
        prefs.edit().putString(KEY_WAR_SETTINGS, o.toString()).apply()
    }

    private fun encodeClan(c: ClanInfo): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("name", c.name)
        put("tag", c.tag)
        put("description", c.description)
        put("emblem", c.emblem.id)
        put("themeId", c.themeId)
        put("level", c.level)
        put("xp", c.xp)
        put("xpToNext", c.xpToNext)
        put("maxMembers", c.maxMembers)
        put("leaderName", c.leaderName)
        put("createdDate", c.createdDate)
        put("rankingPoints", c.rankingPoints)
        put("warsWon", c.warsWon)
        put("warsLost", c.warsLost)
        put("bannerUri", c.bannerUri)
        put("photoUri", c.photoUri)
        val mArr = JSONArray()
        c.members.forEach { m ->
            mArr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("role", m.role.id)
                    put("isOnline", m.isOnline)
                    put("level", m.level)
                    put("trophies", m.trophies)
                    put("killsTotal", m.killsTotal)
                }
            )
        }
        put("members", mArr)
    }

    private fun decodeClan(o: JSONObject): ClanInfo {
        val mArr = o.optJSONArray("members") ?: JSONArray()
        val members = (0 until mArr.length()).map { i ->
            val mo = mArr.getJSONObject(i)
            ClanMember(
                id = mo.optString("id"),
                name = mo.optString("name"),
                role = ClanRole.fromId(mo.optString("role")),
                isOnline = mo.optBoolean("isOnline", false),
                level = mo.optInt("level", 10),
                trophies = mo.optInt("trophies", 1000),
                killsTotal = mo.optInt("killsTotal", 0)
            )
        }
        return ClanInfo(
            id = o.optString("id"),
            name = o.optString("name"),
            tag = o.optString("tag"),
            description = o.optString("description"),
            emblem = ClanEmblem.fromId(o.optString("emblem")),
            themeId = o.optString("themeId", "electric_blue"),
            level = o.optInt("level", 1),
            xp = o.optInt("xp", 0),
            xpToNext = o.optInt("xpToNext", 1000),
            maxMembers = o.optInt("maxMembers", 20),
            leaderName = o.optString("leaderName"),
            createdDate = o.optString("createdDate", todayClanDate()),
            rankingPoints = o.optInt("rankingPoints", 1200),
            warsWon = o.optInt("warsWon", 0),
            warsLost = o.optInt("warsLost", 0),
            members = members,
            bannerUri = o.optString("bannerUri"),
            photoUri = o.optString("photoUri")
        )
    }
}
