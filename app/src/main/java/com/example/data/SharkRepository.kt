package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.math.max

sealed class ActionResult {
    data class Success(val message: String, val accountId: Int? = null) : ActionResult()
    data class Error(val message: String) : ActionResult()
}

class SharkRepository(private val db: SharkDatabase) {
    private val accountDao = db.accountDao()
    private val promoDao = db.promoCodeDao()
    private val chatDao = db.chatDao()
    private val reportDao = db.reportDao()
    private val settingsDao = db.settingsDao()
    private val modLogDao = db.modLogDao()
    private val roomDao = db.gameRoomDao()

    val allAccounts: Flow<List<AccountEntity>> = accountDao.observeAllAccounts()
    val allPromoCodes: Flow<List<PromoCodeEntity>> = promoDao.observeAll()
    val allReports: Flow<List<ReportEntity>> = reportDao.observeAll()
    val allModLogs: Flow<List<ModLogEntity>> = modLogDao.observeAll()
    val allRooms: Flow<List<GameRoomEntity>> = roomDao.observeAll()
    val settings: Flow<SettingsEntity> = settingsDao.observeSettings().map { it ?: SettingsEntity() }

    fun observeAccount(id: Int): Flow<AccountEntity?> = accountDao.observeAccountById(id)
    suspend fun findAccountById(id: Int): AccountEntity? = accountDao.findById(id)
    fun observeChat(channel: String): Flow<List<ChatMessageEntity>> = chatDao.observeByChannel(channel)

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun makeSeedAccount(
        username: String,
        rawPassword: String,
        role: String,
        coins: Int,
        gems: Int,
        level: Int,
        xp: Int,
        mmr: Int,
        sharkId: String,
        unlockedSharks: String,
        status: String
    ): AccountEntity {
        val salt = generateSalt()
        return AccountEntity(
            username = username,
            passwordSalt = salt,
            passwordHash = hashPassword(rawPassword, salt),
            role = role,
            coins = coins,
            gems = gems,
            level = level,
            xp = xp,
            rankedMmr = mmr,
            wins = level / 2,
            kills = level * 6,
            bossKills = level / 5,
            selectedSharkId = sharkId,
            unlockedSharksCsv = unlockedSharks,
            sharkUpgradesCsv = "$sharkId:${(level / 8).coerceIn(1, 10)}:${(level / 9).coerceIn(1, 10)}:${(level / 10).coerceIn(1, 10)}",
            status = status
        )
    }

    suspend fun seedIfNeeded() {
        if (settingsDao.getSettings() == null) {
            settingsDao.save(SettingsEntity())
        }
        if (accountDao.count() == 0) {
            val allSharkIds = GameCatalog.sharks.joinToString(",") { it.id }
            val seeds = listOf(
                makeSeedAccount(
                    "SharkDev", "admin2026", "CREADOR", 250000, 2500, 65, 3200, 2650,
                    "cyber", allSharkIds, "OFFLINE"
                ),
                makeSeedAccount(
                    "SharkOnline", "SharkOnline2", "JUGADOR", 18500, 350, 24, 2450, 1280,
                    "white", "normal,hammerhead,tiger,white", "ONLINE"
                ),
                makeSeedAccount(
                    "TiburonKing", "1234", "JUGADOR", 12450, 320, 24, 2450, 1280,
                    "white", "normal,hammerhead,tiger,white", "ONLINE"
                ),
                makeSeedAccount(
                    "LaReinaDelMar", "1234", "VIP", 48200, 510, 38, 1900, 1850,
                    "ice", "normal,hammerhead,tiger,white,ice", "ONLINE"
                ),
                makeSeedAccount(
                    "ShadowJaws", "1234", "STAFF", 92000, 940, 52, 4100, 2120,
                    "ghost", "normal,hammerhead,tiger,white,megalodon,ghost", "ONLINE"
                ),
                makeSeedAccount(
                    "AlexShark", "1234", "JUGADOR", 21300, 190, 29, 980, 890,
                    "tiger", "normal,hammerhead,tiger", "ONLINE"
                ),
                makeSeedAccount(
                    "xX_Destructor_Xx", "1234", "JUGADOR", 64000, 420, 61, 5200, 2340,
                    "lava", "normal,hammerhead,tiger,white,megalodon,lava", "AFK"
                ),
                makeSeedAccount(
                    "Marina_22", "1234", "MOD", 24500, 290, 31, 1620, 1420,
                    "hammerhead", "normal,hammerhead,tiger", "ONLINE"
                ),
                makeSeedAccount(
                    "ElPaco", "1234", "JUGADOR", 14200, 95, 23, 1200, 740,
                    "normal", "normal,hammerhead", "OFFLINE"
                )
            )
            accountDao.insertAllIgnore(seeds)
        }
        // Always ensure the example account SharkOnline / SharkOnline2 exists for instant testing
        if (accountDao.findByUsername("SharkOnline") == null) {
            accountDao.insertAllIgnore(
                listOf(
                    makeSeedAccount(
                        "SharkOnline", "SharkOnline2", "JUGADOR", 18500, 350, 24, 2450, 1280,
                        "white", "normal,hammerhead,tiger,white", "ONLINE"
                    )
                )
            )
        }

        promoDao.insertAllIgnore(
            listOf(
                PromoCodeEntity("SHARK2026", "COINS", 15000, "", 500, 12, "PERMANENTE", "Bono de bienvenida Shark Online", "SharkDev"),
                PromoCodeEntity("MEGAORO", "GEMS", 120, "", 200, 8, "30D", "Gemas gratis de temporada", "SharkDev"),
                PromoCodeEntity("HIELOXP", "XP", 2500, "", 300, 14, "7D", "Impulso rápido de nivel", "SharkDev"),
                PromoCodeEntity("FANTASMA", "SHARK", 0, "ghost", 100, 3, "7D", "Desbloquea al Tiburón Fantasma", "SharkDev")
            )
        )

        if (chatDao.count() == 0) {
            chatDao.insert(
                ChatMessageEntity(
                    channel = "GLOBAL", serverId = "eu_west",
                    senderName = "SharkDev", senderRole = "CREADOR",
                    text = "¡Bienvenidos a SHARK ONLINE! Usad el código SHARK2026 para 15,000 monedas.",
                    isBroadcast = true
                )
            )
            chatDao.insert(
                ChatMessageEntity(
                    channel = "GLOBAL", serverId = "eu_west",
                    senderName = "LaReinaDelMar", senderRole = "VIP",
                    text = "¿Alguien va al Volcán de Lava contra el Leviatán?"
                )
            )
            chatDao.insert(
                ChatMessageEntity(
                    channel = "STAFF", serverId = "eu_west",
                    senderName = "ShadowJaws", senderRole = "STAFF",
                    text = "Todos los servidores locales estables. Revisad los reportes nuevos."
                )
            )
            chatDao.insert(
                ChatMessageEntity(
                    channel = "TEAM", serverId = "eu_west",
                    senderName = "AlexShark", senderRole = "JUGADOR",
                    text = "¡Reunión en el Arrecife de Coral para cazar al Kraken!"
                )
            )
        }

        if (reportDao.count() == 0) {
            reportDao.insert(
                ReportEntity(
                    reporterName = "Marina_22", targetName = "xX_Destructor_Xx",
                    category = "HACK", description = "Sospecha de velocidad extra en Ranked."
                )
            )
            reportDao.insert(
                ReportEntity(
                    reporterName = "AlexShark", targetName = "Mapa Volcán",
                    category = "BUG", description = "El Leviatán reapareció muy rápido tras ser derrotado."
                )
            )
        }

        // Ensure Creator account has golden @Creador tag and never fakes ONLINE before Google sign-in
        accountDao.findByUsername("SharkDev")?.let { creator ->
            val fixedTag = if (creator.customTag.isBlank() || creator.customTag.equals("SharkDev", ignoreCase = true)) {
                "Creador"
            } else creator.customTag
            if (fixedTag != creator.customTag || creator.status == "ONLINE") {
                accountDao.update(creator.copy(customTag = fixedTag, status = "OFFLINE"))
            }
        }
        // Migrate stale bare "SharkDev" friend entries on non-Creator local accounts to pending confirmation
        allAccounts.first().filter {
            !it.username.startsWith("g_") && !it.role.equals("CREADOR", ignoreCase = true)
        }.forEach { localAcc ->
            val tokens = localAcc.friendsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            if (tokens.any { it.equals("SharkDev", ignoreCase = true) }) {
                val migrated = tokens.map { tok ->
                    if (tok.equals("SharkDev", ignoreCase = true)) "pending:SharkDev" else tok
                }.distinct().joinToString(",")
                accountDao.update(localAcc.copy(friendsCsv = migrated))
            }
        }

        // Seed starter customizable game rooms
        if (roomDao.count() == 0) {
            roomDao.insertAllIgnore(
                listOf(
                    GameRoomEntity(name = "Arena Tiburón Pro", region = "EU-Oeste", biomeId = "coral", mode = "MULTIPLAYER", maxPlayers = 16, currentPlayers = 0, hostName = "SharkOnline"),
                    GameRoomEntity(name = "Duelo Ranked 1v1", region = "LATAM-Sur", biomeId = "ocean", mode = "RANKED", maxPlayers = 2, currentPlayers = 0, hostName = "LaReinaDelMar"),
                    GameRoomEntity(name = "Caos Volcánico", region = "NA-Este", biomeId = "volcano", mode = "MULTIPLAYER", maxPlayers = 24, currentPlayers = 0, hostName = "ShadowJaws"),
                    GameRoomEntity(name = "Expedición Polo Norte (BOTS)", region = "ASIA-Norte", biomeId = "arctic", mode = "SINGLE_PLAYER", maxPlayers = 8, currentPlayers = 5, hostName = "Marina_22"),
                    GameRoomEntity(name = "Islas Tropicales Abierta", region = "OCEANIA-Pro", biomeId = "islands", mode = "MULTIPLAYER", maxPlayers = 12, currentPlayers = 0, isPrivate = false, roomCode = "", hostName = "SharkDev")
                )
            )
        }
    }

    suspend fun getDefaultPlayerId(): Int {
        return accountDao.findByUsername("SharkOnline")?.id
            ?: accountDao.findByUsername("TiburonKing")?.id
            ?: accountDao.findByUsername("SharkDev")?.id
            ?: 1
    }

    suspend fun login(username: String, password: String): ActionResult {
        val clean = username.trim()
        if (clean.contains("@")) {
            return ActionResult.Error("Para entrar con tu correo y ser Creador o usar la nube, pulsa arriba CONTINUAR CON GOOGLE (ONLINE).")
        }
        if (clean.length < 3 || password.isEmpty()) {
            return ActionResult.Error("Usuario y contraseña requeridos.")
        }
        val acc = accountDao.findByUsername(clean) ?: return ActionResult.Error("Cuenta no encontrada.")
        if (acc.isBanned) {
            return ActionResult.Error("Cuenta baneada: ${acc.banReason.ifBlank { "Incumplimiento" }}")
        }
        val expected = hashPassword(password, acc.passwordSalt)
        if (expected != acc.passwordHash) {
            return ActionResult.Error("Contraseña incorrecta.")
        }
        accountDao.update(acc.copy(status = "ONLINE", isKicked = false, lastSeenAt = System.currentTimeMillis()))
        return ActionResult.Success("¡Bienvenido, ${acc.username}!", acc.id)
    }

    suspend fun register(username: String, displayName: String, password: String): ActionResult {
        val clean = username.trim()
        val shown = displayName.trim().ifBlank { clean }
        if (clean.contains("@")) {
            return ActionResult.Error("Para registrar tu correo (@gmail.com), ser Creador o guardar en la nube, pulsa arriba CONTINUAR CON GOOGLE (ONLINE).")
        }
        if (clean.length < 3 || clean.length > 20) {
            return ActionResult.Error("El ID debe tener entre 3 y 20 caracteres.")
        }
        if (shown.length > 24) {
            return ActionResult.Error("El nombre no puede superar 24 caracteres.")
        }
        if (password.length < 4) {
            return ActionResult.Error("La clave debe tener al menos 4 caracteres.")
        }
        if (accountDao.findByUsername(clean) != null) {
            return ActionResult.Error("Ese ID ya está en uso.")
        }
        val salt = generateSalt()
        val id = accountDao.insert(
            AccountEntity(
                username = clean,
                displayName = shown,
                passwordSalt = salt,
                passwordHash = hashPassword(password, salt),
                role = "JUGADOR",
                coins = 1000,
                gems = 0,
                level = 1,
                xp = 0,
                rankedMmr = 0,
                wins = 0,
                kills = 0,
                bossKills = 0
            )
        ).toInt()
        return ActionResult.Success("Cuenta creada: $shown ($clean) — Nivel 1 • Novato", id)
    }

    suspend fun linkOrRestoreGoogleAccount(
        firebaseUid: String,
        googleDisplayName: String?,
        isCreator: Boolean,
        cloudProfile: com.example.firebase.CloudUserProfile?
    ): AccountEntity {
        val allSharkIds = GameCatalog.sharks.joinToString(",") { it.id }
        if (isCreator) {
            val existing = accountDao.findByUsername("SharkDev")
            val merged = if (existing != null) {
                val base = if (cloudProfile != null) {
                    val sharksSet = (existing.unlockedSharksCsv.split(",") + cloudProfile.unlockedSharksCsv.split(","))
                        .filter { it.isNotBlank() }.toSet()
                    existing.copy(
                        displayName = "SharkDev",
                        role = "CREADOR",
                        customTag = "Creador",
                        coins = max(existing.coins, cloudProfile.coins.toInt()),
                        gems = max(existing.gems, cloudProfile.gems.toInt()),
                        level = max(existing.level, cloudProfile.level.toInt()),
                        xp = max(existing.xp, cloudProfile.xp.toInt()),
                        rankedMmr = max(existing.rankedMmr, cloudProfile.rankedMmr.toInt()),
                        wins = max(existing.wins, cloudProfile.wins.toInt()),
                        kills = max(existing.kills, cloudProfile.kills.toInt()),
                        bossKills = max(existing.bossKills, cloudProfile.bossKills.toInt()),
                        unlockedSharksCsv = sharksSet.joinToString(",").ifBlank { allSharkIds },
                        selectedSharkId = cloudProfile.selectedSharkId.ifBlank { existing.selectedSharkId },
                        streakDay = max(existing.streakDay, cloudProfile.streakDay.toInt()),
                        lastStreakClaimAt = max(existing.lastStreakClaimAt, cloudProfile.lastStreakClaimAt),
                        bannerUnlocked = existing.bannerUnlocked || cloudProfile.bannerUnlocked,
                        bannerBase64 = cloudProfile.bannerBase64.ifBlank { existing.bannerBase64 },
                        country = cloudProfile.country.ifBlank { existing.country },
                        maskedEmail = cloudProfile.maskedEmail.ifBlank { existing.maskedEmail },
                        selectedRankTitleId = cloudProfile.selectedRankTitleId.ifBlank { existing.selectedRankTitleId },
                        friendsCsv = (existing.friendsCsv.split(",") + cloudProfile.friendsCsv.split(","))
                            .filter { it.isNotBlank() }.distinct().joinToString(","),
                        status = "ONLINE",
                        lastSeenAt = System.currentTimeMillis()
                    )
                } else {
                    existing.copy(
                        displayName = "SharkDev",
                        role = "CREADOR",
                        customTag = "Creador",
                        status = "ONLINE",
                        lastSeenAt = System.currentTimeMillis()
                    )
                }
                accountDao.update(base)
                base
            } else {
                val salt = generateSalt()
                val created = AccountEntity(
                    username = "SharkDev",
                    displayName = "SharkDev",
                    passwordSalt = salt,
                    passwordHash = hashPassword(firebaseUid.take(16), salt),
                    role = "CREADOR",
                    customTag = "Creador",
                    coins = cloudProfile?.coins?.toInt() ?: 250000,
                    gems = cloudProfile?.gems?.toInt() ?: 2500,
                    level = cloudProfile?.level?.toInt() ?: 65,
                    xp = cloudProfile?.xp?.toInt() ?: 3200,
                    rankedMmr = cloudProfile?.rankedMmr?.toInt() ?: 2650,
                    wins = cloudProfile?.wins?.toInt() ?: 32,
                    kills = cloudProfile?.kills?.toInt() ?: 390,
                    bossKills = cloudProfile?.bossKills?.toInt() ?: 13,
                    selectedSharkId = cloudProfile?.selectedSharkId?.ifBlank { "cyber" } ?: "cyber",
                    selectedSkinId = cloudProfile?.selectedSkinId?.ifBlank { "default" } ?: "default",
                    selectedTrailId = cloudProfile?.selectedTrailId?.ifBlank { "bubbles" } ?: "bubbles",
                    selectedDecorId = cloudProfile?.selectedDecorId?.ifBlank { "none" } ?: "none",
                    unlockedSharksCsv = cloudProfile?.unlockedSharksCsv?.ifBlank { allSharkIds } ?: allSharkIds,
                    sharkUpgradesCsv = cloudProfile?.sharkUpgradesCsv?.ifBlank { "cyber:8:7:6" } ?: "cyber:8:7:6",
                    unlockedSkinsCsv = cloudProfile?.unlockedSkinsCsv?.ifBlank { "default" } ?: "default",
                    unlockedTrailsCsv = cloudProfile?.unlockedTrailsCsv?.ifBlank { "bubbles" } ?: "bubbles",
                    unlockedDecorsCsv = cloudProfile?.unlockedDecorsCsv?.ifBlank { "none" } ?: "none",
                    redeemedCodesCsv = cloudProfile?.redeemedCodesCsv ?: "",
                    streakDay = cloudProfile?.streakDay?.toInt() ?: 0,
                    lastStreakClaimAt = cloudProfile?.lastStreakClaimAt ?: 0L,
                    bannerUnlocked = cloudProfile?.bannerUnlocked ?: false,
                    bannerBase64 = cloudProfile?.bannerBase64.orEmpty(),
                    country = cloudProfile?.country.orEmpty(),
                    maskedEmail = cloudProfile?.maskedEmail.orEmpty(),
                    selectedRankTitleId = cloudProfile?.selectedRankTitleId.orEmpty(),
                    friendsCsv = cloudProfile?.friendsCsv.orEmpty(),
                    status = "ONLINE",
                    lastSeenAt = System.currentTimeMillis()
                )
                val id = accountDao.insert(created).toInt()
                created.copy(id = id)
            }
            return merged
        }

        // Regular Google player — isolated per Firebase UID
        val safeUidSuffix = firebaseUid.replace(Regex("[^a-zA-Z0-9]"), "").take(14).ifBlank { "player" }
        val localUsername = "g_$safeUidSuffix"
        val defaultDisplay = googleDisplayName?.trim()?.take(24)?.ifBlank { "Tiburon" } ?: "Tiburon"
        val existing = accountDao.findByUsername(localUsername)
        return if (existing != null) {
            val restored = if (cloudProfile != null) {
                existing.copy(
                    displayName = cloudProfile.displayName.ifBlank { existing.displayName }.ifBlank { defaultDisplay },
                    role = cloudProfile.role.ifBlank { existing.role },
                    customTag = cloudProfile.customTag.ifBlank { existing.customTag }.ifBlank { "Jugador" },
                    coins = if (cloudProfile.updatedAt != null || cloudProfile.coins > 0L) cloudProfile.coins.toInt() else existing.coins,
                    gems = if (cloudProfile.updatedAt != null || cloudProfile.gems > 0L) cloudProfile.gems.toInt() else existing.gems,
                    level = if (cloudProfile.updatedAt != null) cloudProfile.level.toInt().coerceAtLeast(1) else max(existing.level, cloudProfile.level.toInt()),
                    xp = if (cloudProfile.level.toInt() > existing.level) cloudProfile.xp.toInt() else max(existing.xp, cloudProfile.xp.toInt()),
                    rankedMmr = max(existing.rankedMmr, cloudProfile.rankedMmr.toInt()),
                    wins = max(existing.wins, cloudProfile.wins.toInt()),
                    kills = max(existing.kills, cloudProfile.kills.toInt()),
                    bossKills = max(existing.bossKills, cloudProfile.bossKills.toInt()),
                    selectedSharkId = cloudProfile.selectedSharkId.ifBlank { existing.selectedSharkId },
                    selectedSkinId = cloudProfile.selectedSkinId.ifBlank { existing.selectedSkinId },
                    selectedTrailId = cloudProfile.selectedTrailId.ifBlank { existing.selectedTrailId },
                    selectedDecorId = cloudProfile.selectedDecorId.ifBlank { existing.selectedDecorId },
                    unlockedSharksCsv = (existing.unlockedSharksCsv.split(",") + cloudProfile.unlockedSharksCsv.split(","))
                        .filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "normal" },
                    sharkUpgradesCsv = cloudProfile.sharkUpgradesCsv.ifBlank { existing.sharkUpgradesCsv },
                    unlockedSkinsCsv = (existing.unlockedSkinsCsv.split(",") + cloudProfile.unlockedSkinsCsv.split(","))
                        .filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "default" },
                    unlockedTrailsCsv = (existing.unlockedTrailsCsv.split(",") + cloudProfile.unlockedTrailsCsv.split(","))
                        .filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "bubbles" },
                    unlockedDecorsCsv = (existing.unlockedDecorsCsv.split(",") + cloudProfile.unlockedDecorsCsv.split(","))
                        .filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "none" },
                    redeemedCodesCsv = (existing.redeemedCodesCsv.split(",") + cloudProfile.redeemedCodesCsv.split(","))
                        .filter { it.isNotBlank() }.distinct().joinToString(","),
                    streakDay = max(existing.streakDay, cloudProfile.streakDay.toInt()),
                    lastStreakClaimAt = max(existing.lastStreakClaimAt, cloudProfile.lastStreakClaimAt),
                    bannerUnlocked = existing.bannerUnlocked || cloudProfile.bannerUnlocked,
                    bannerBase64 = cloudProfile.bannerBase64.ifBlank { existing.bannerBase64 },
                    maskedEmail = cloudProfile.maskedEmail.ifBlank { existing.maskedEmail },
                    country = cloudProfile.country.ifBlank { existing.country },
                    selectedRankTitleId = cloudProfile.selectedRankTitleId.ifBlank { existing.selectedRankTitleId },
                    friendsCsv = (existing.friendsCsv.split(",") + cloudProfile.friendsCsv.split(","))
                        .filter { it.isNotBlank() }.distinct().joinToString(","),
                    isBanned = cloudProfile.isBanned,
                    isKicked = cloudProfile.isKicked,
                    banReason = cloudProfile.banReason,
                    status = "ONLINE",
                    lastSeenAt = System.currentTimeMillis()
                )
            } else {
                existing.copy(status = "ONLINE", lastSeenAt = System.currentTimeMillis())
            }
            accountDao.update(restored)
            restored
        } else {
            val salt = generateSalt()
            val created = AccountEntity(
                username = localUsername,
                displayName = cloudProfile?.displayName?.ifBlank { defaultDisplay } ?: defaultDisplay,
                passwordSalt = salt,
                passwordHash = hashPassword(firebaseUid, salt),
                role = if (cloudProfile?.role == "CREADOR") "JUGADOR" else (cloudProfile?.role ?: "JUGADOR"),
                customTag = cloudProfile?.customTag?.ifBlank { "Jugador" } ?: "Jugador",
                coins = cloudProfile?.coins?.toInt() ?: 1000,
                gems = cloudProfile?.gems?.toInt() ?: 0,
                level = cloudProfile?.level?.toInt() ?: 1,
                xp = cloudProfile?.xp?.toInt() ?: 0,
                rankedMmr = cloudProfile?.rankedMmr?.toInt() ?: 0,
                wins = cloudProfile?.wins?.toInt() ?: 0,
                kills = cloudProfile?.kills?.toInt() ?: 0,
                bossKills = cloudProfile?.bossKills?.toInt() ?: 0,
                selectedSharkId = cloudProfile?.selectedSharkId?.ifBlank { "normal" } ?: "normal",
                selectedSkinId = cloudProfile?.selectedSkinId?.ifBlank { "default" } ?: "default",
                selectedTrailId = cloudProfile?.selectedTrailId?.ifBlank { "bubbles" } ?: "bubbles",
                selectedDecorId = cloudProfile?.selectedDecorId?.ifBlank { "none" } ?: "none",
                unlockedSharksCsv = cloudProfile?.unlockedSharksCsv?.ifBlank { "normal" } ?: "normal",
                sharkUpgradesCsv = cloudProfile?.sharkUpgradesCsv?.ifBlank { "normal:1:1:1" } ?: "normal:1:1:1",
                unlockedSkinsCsv = cloudProfile?.unlockedSkinsCsv?.ifBlank { "default" } ?: "default",
                unlockedTrailsCsv = cloudProfile?.unlockedTrailsCsv?.ifBlank { "bubbles" } ?: "bubbles",
                unlockedDecorsCsv = cloudProfile?.unlockedDecorsCsv?.ifBlank { "none" } ?: "none",
                redeemedCodesCsv = cloudProfile?.redeemedCodesCsv ?: "",
                streakDay = cloudProfile?.streakDay?.toInt() ?: 0,
                lastStreakClaimAt = cloudProfile?.lastStreakClaimAt ?: 0L,
                bannerUnlocked = cloudProfile?.bannerUnlocked ?: false,
                bannerBase64 = cloudProfile?.bannerBase64 ?: "",
                maskedEmail = cloudProfile?.maskedEmail ?: "",
                country = cloudProfile?.country ?: "",
                selectedRankTitleId = cloudProfile?.selectedRankTitleId ?: "",
                friendsCsv = cloudProfile?.friendsCsv ?: "",
                isBanned = cloudProfile?.isBanned ?: false,
                isKicked = cloudProfile?.isKicked ?: false,
                banReason = cloudProfile?.banReason ?: "",
                status = "ONLINE",
                lastSeenAt = System.currentTimeMillis()
            )
            val id = runCatching { accountDao.insert(created).toInt() }.getOrElse {
                accountDao.findByUsername(localUsername)?.id ?: throw it
            }
            created.copy(id = id)
        }
    }

    suspend fun applyLiveCloudProfile(
        accountId: Int,
        cloud: com.example.firebase.CloudUserProfile,
        isInitialSync: Boolean
    ): String? {
        val acc = accountDao.findById(accountId) ?: return null
        val isCreatorLocal = acc.username.equals("SharkDev", ignoreCase = true) || acc.role.equals("CREADOR", ignoreCase = true)
        val isGoogleLinked = isCreatorLocal || acc.username.startsWith("g_")
        if (!isGoogleLinked) return null

        val targetRole = if (isCreatorLocal) {
            "CREADOR"
        } else {
            cloud.role.ifBlank { acc.role }.uppercase()
        }
        val targetTag = if (isCreatorLocal) {
            acc.customTag.ifBlank { "Creador" }
        } else {
            cloud.customTag.ifBlank { acc.customTag }
        }
        val rawCloudCoins = cloud.coins.toInt().coerceIn(0, 999999999)
        val rawCloudGems = cloud.gems.toInt().coerceIn(0, 999999999)
        val rawCloudLevel = cloud.level.toInt().coerceIn(1, 9999)

        // On initial sign-in for Creator, avoid clobbering a rich local balance with an older empty cloud doc.
        // On subsequent live cloud updates (e.g. Creator Panel +DAR/-QUITAR), apply exact cloud values!
        val applyEconomy = !isCreatorLocal || !isInitialSync || rawCloudCoins > acc.coins || rawCloudGems > acc.gems || rawCloudLevel > acc.level
        val targetCoins = if (applyEconomy) rawCloudCoins else acc.coins
        val targetGems = if (applyEconomy) rawCloudGems else acc.gems
        val targetLevel = if (applyEconomy) rawCloudLevel else acc.level
        val targetXp = if (isInitialSync && !isCreatorLocal && cloud.xp >= 0L) {
            if (rawCloudLevel > acc.level) cloud.xp.toInt() else max(acc.xp, cloud.xp.toInt())
        } else max(acc.xp, cloud.xp.toInt())
        val targetMmr = max(acc.rankedMmr, cloud.rankedMmr.toInt())
        val targetWins = max(acc.wins, cloud.wins.toInt())
        val targetKills = max(acc.kills, cloud.kills.toInt())
        val targetBossKills = max(acc.bossKills, cloud.bossKills.toInt())
        val targetDisplayName = if (isCreatorLocal) acc.displayName else cloud.displayName.ifBlank { acc.displayName }
        val targetSelectedShark = cloud.selectedSharkId.ifBlank { acc.selectedSharkId }
        val targetSelectedSkin = cloud.selectedSkinId.ifBlank { acc.selectedSkinId }
        val targetSelectedTrail = cloud.selectedTrailId.ifBlank { acc.selectedTrailId }
        val targetSelectedDecor = cloud.selectedDecorId.ifBlank { acc.selectedDecorId }
        val targetSharksCsv = (acc.unlockedSharksCsv.split(",") + cloud.unlockedSharksCsv.split(","))
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "normal" }
        val targetUpgradesCsv = cloud.sharkUpgradesCsv.ifBlank { acc.sharkUpgradesCsv }
        val targetSkinsCsv = (acc.unlockedSkinsCsv.split(",") + cloud.unlockedSkinsCsv.split(","))
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "default" }
        val targetTrailsCsv = (acc.unlockedTrailsCsv.split(",") + cloud.unlockedTrailsCsv.split(","))
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "bubbles" }
        val targetDecorsCsv = (acc.unlockedDecorsCsv.split(",") + cloud.unlockedDecorsCsv.split(","))
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",").ifBlank { "none" }
        val targetCodesCsv = (acc.redeemedCodesCsv.split(",") + cloud.redeemedCodesCsv.split(","))
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",")
        val targetFriendsCsv = (acc.friendsCsv.split(",") + cloud.friendsCsv.split(","))
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",")
        val targetStreakDay = max(acc.streakDay, cloud.streakDay.toInt())
        val targetStreakClaimAt = max(acc.lastStreakClaimAt, cloud.lastStreakClaimAt)
        val targetBannerUnlocked = acc.bannerUnlocked || cloud.bannerUnlocked || cloud.bannerBase64.isNotBlank()
        val targetBannerBase64 = cloud.bannerBase64.ifBlank { acc.bannerBase64 }
        val targetCountry = cloud.country.ifBlank { acc.country }
        val targetRankTitle = cloud.selectedRankTitleId.ifBlank { acc.selectedRankTitleId }
        val targetBanned = if (isCreatorLocal) false else cloud.isBanned
        val targetKicked = if (isCreatorLocal) false else cloud.isKicked
        val targetBanReason = if (isCreatorLocal) "" else cloud.banReason

        val coinsDelta = targetCoins - acc.coins
        val gemsDelta = targetGems - acc.gems
        val levelDelta = targetLevel - acc.level
        val roleChanged = !targetRole.equals(acc.role, ignoreCase = true)
        val tagChanged = !isCreatorLocal && !targetTag.equals(acc.customTag, ignoreCase = true)
        val sanctionChanged = targetBanned != acc.isBanned || targetKicked != acc.isKicked || targetBanReason != acc.banReason
        val progressChanged = targetXp != acc.xp || targetMmr != acc.rankedMmr ||
            targetWins != acc.wins || targetKills != acc.kills || targetBossKills != acc.bossKills ||
            targetDisplayName != acc.displayName || targetSelectedShark != acc.selectedSharkId ||
            targetSelectedSkin != acc.selectedSkinId || targetSelectedTrail != acc.selectedTrailId ||
            targetSelectedDecor != acc.selectedDecorId || targetSharksCsv != acc.unlockedSharksCsv ||
            targetUpgradesCsv != acc.sharkUpgradesCsv || targetSkinsCsv != acc.unlockedSkinsCsv ||
            targetTrailsCsv != acc.unlockedTrailsCsv || targetDecorsCsv != acc.unlockedDecorsCsv ||
            targetCodesCsv != acc.redeemedCodesCsv || targetFriendsCsv != acc.friendsCsv ||
            targetStreakDay != acc.streakDay || targetStreakClaimAt != acc.lastStreakClaimAt
        val metaChanged = targetBannerUnlocked != acc.bannerUnlocked ||
            targetBannerBase64 != acc.bannerBase64 ||
            targetCountry != acc.country ||
            targetRankTitle != acc.selectedRankTitleId

        if (coinsDelta == 0 && gemsDelta == 0 && levelDelta == 0 && !roleChanged && !tagChanged && !sanctionChanged && !metaChanged && !progressChanged) {
            return null
        }

        accountDao.update(
            acc.copy(
                displayName = targetDisplayName,
                coins = targetCoins,
                gems = targetGems,
                level = targetLevel,
                xp = targetXp,
                rankedMmr = targetMmr,
                wins = targetWins,
                kills = targetKills,
                bossKills = targetBossKills,
                selectedSharkId = targetSelectedShark,
                selectedSkinId = targetSelectedSkin,
                selectedTrailId = targetSelectedTrail,
                selectedDecorId = targetSelectedDecor,
                unlockedSharksCsv = targetSharksCsv,
                sharkUpgradesCsv = targetUpgradesCsv,
                unlockedSkinsCsv = targetSkinsCsv,
                unlockedTrailsCsv = targetTrailsCsv,
                unlockedDecorsCsv = targetDecorsCsv,
                redeemedCodesCsv = targetCodesCsv,
                friendsCsv = targetFriendsCsv,
                streakDay = targetStreakDay,
                lastStreakClaimAt = targetStreakClaimAt,
                role = targetRole,
                customTag = targetTag,
                bannerUnlocked = targetBannerUnlocked,
                bannerBase64 = targetBannerBase64,
                country = targetCountry,
                selectedRankTitleId = targetRankTitle,
                isBanned = targetBanned,
                isKicked = targetKicked,
                banReason = targetBanReason
            )
        )

        val given = mutableListOf<String>()
        val taken = mutableListOf<String>()
        if (gemsDelta > 0) given += "$gemsDelta gemas"
        else if (gemsDelta < 0) taken += "${-gemsDelta} gemas"
        if (coinsDelta > 0) given += "$coinsDelta oro"
        else if (coinsDelta < 0) taken += "${-coinsDelta} oro"
        if (levelDelta > 0) given += "+$levelDelta nivel (Nv.$targetLevel)"
        else if (levelDelta < 0) taken += "${-levelDelta} nivel (Nv.$targetLevel)"
        val rolePart = if (roleChanged) "Rol @$targetRole" else if (tagChanged) "Tag @$targetTag" else ""

        val decodedSanction = com.example.data.SanctionRecord.decode(targetBanReason, if (targetBanned) "BAN" else "KICK")
        return when {
            targetBanned && !acc.isBanned -> "Fuiste Sancionado - Motivo: ${decodedSanction?.reason ?: "Sanción de Staff"}"
            targetKicked && !acc.isKicked -> "Fuiste Expulsado - Motivo: ${decodedSanction?.reason ?: "Aviso de moderación"}"
            given.isNotEmpty() -> "Te dieron ${given.joinToString(" y ")}${if (rolePart.isNotBlank()) " • $rolePart" else ""}"
            taken.isNotEmpty() -> "Te quitaron ${taken.joinToString(" y ")}${if (rolePart.isNotBlank()) " • $rolePart" else ""}"
            rolePart.isNotBlank() -> "¡Actualización de cuenta! $rolePart"
            else -> null
        }
    }

    suspend fun saveCustomBanner(accountId: Int, localPath: String, bannerBase64: String = ""): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        if (localPath.isBlank()) return ActionResult.Error("No se pudo cargar la imagen o GIF.")
        val safeB64 = bannerBase64.takeIf { it.length <= 680000 }.orEmpty()
        return if (!acc.bannerUnlocked) {
            if (acc.gems < GameCatalog.BANNER_PRICE_GEMS) {
                ActionResult.Error("Necesitas ${GameCatalog.BANNER_PRICE_GEMS} gemas para desbloquear el banner y la foto de perfil.")
            } else {
                accountDao.update(
                    acc.copy(
                        gems = acc.gems - GameCatalog.BANNER_PRICE_GEMS,
                        bannerUnlocked = true,
                        bannerUri = localPath,
                        bannerBase64 = safeB64.ifBlank { acc.bannerBase64 }
                    )
                )
                ActionResult.Success("¡Banner y foto de perfil desbloqueados! (-${GameCatalog.BANNER_PRICE_GEMS} gemas)")
            }
        } else {
            accountDao.update(acc.copy(bannerUri = localPath, bannerBase64 = safeB64.ifBlank { acc.bannerBase64 }))
            ActionResult.Success(
                if (safeB64.isNotBlank()) "¡Banner actualizado y sincronizado!"
                else "Banner guardado localmente (usa una imagen más liviana para nube)."
            )
        }
    }

    suspend fun unlockProfileMediaForPhoto(accountId: Int): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        return if (!acc.bannerUnlocked) {
            if (acc.gems < GameCatalog.BANNER_PRICE_GEMS) {
                ActionResult.Error("Necesitas ${GameCatalog.BANNER_PRICE_GEMS} gemas para personalizar foto y banner de perfil.")
            } else {
                accountDao.update(acc.copy(gems = acc.gems - GameCatalog.BANNER_PRICE_GEMS, bannerUnlocked = true))
                ActionResult.Success("¡Foto y banner de perfil desbloqueados! (-${GameCatalog.BANNER_PRICE_GEMS} gemas)")
            }
        } else {
            ActionResult.Success("¡Foto de perfil actualizada!")
        }
    }

    suspend fun toggleFriend(accountId: Int, friendKey: String, friendName: String): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val cleanKey = friendKey.trim().replace(",", "")
        if (cleanKey.isBlank()) return ActionResult.Error("Jugador inválido.")
        val current = acc.friendsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
        return if (current.contains(cleanKey)) {
            current.remove(cleanKey)
            accountDao.update(acc.copy(friendsCsv = current.joinToString(",")))
            ActionResult.Success("$friendName eliminado de amigos.")
        } else {
            current.add(cleanKey)
            accountDao.update(acc.copy(friendsCsv = current.joinToString(",")))
            ActionResult.Success("¡$friendName agregado a tus amigos!")
        }
    }

    suspend fun setLocalPendingFriend(accountId: Int, friendKey: String, friendName: String): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val cleanKey = friendKey.trim().replace(",", "").removePrefix("pending:")
        if (cleanKey.isBlank()) return ActionResult.Error("Jugador inválido.")
        val current = acc.friendsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList()
        if (current.any { it.equals(cleanKey, ignoreCase = true) }) {
            return ActionResult.Success("$friendName ya está en tu lista de amigos.")
        }
        val pendingEntry = "pending:$cleanKey"
        return if (current.any { it.equals(pendingEntry, ignoreCase = true) }) {
            ActionResult.Success("Solicitud pendiente a $friendName · Espera confirmación.")
        } else {
            current.add(pendingEntry)
            accountDao.update(acc.copy(friendsCsv = current.joinToString(",")))
            ActionResult.Success("Solicitud enviada a $friendName · Espera confirmación (No amigos).")
        }
    }

    suspend fun removeLocalFriendEntry(accountId: Int, friendKey: String, friendName: String): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val cleanKey = friendKey.trim().replace(",", "").removePrefix("pending:")
        if (cleanKey.isBlank()) return ActionResult.Error("Jugador inválido.")
        val current = acc.friendsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val updated = current.filterNot {
            it.equals(cleanKey, ignoreCase = true) || it.equals("pending:$cleanKey", ignoreCase = true)
        }
        accountDao.update(acc.copy(friendsCsv = updated.joinToString(",")))
        return ActionResult.Success("Solicitud cancelada / $friendName eliminado.")
    }

    suspend fun claimDailyStreak(accountId: Int): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val now = System.currentTimeMillis()
        val remaining = (acc.lastStreakClaimAt + GameCatalog.STREAK_COOLDOWN_MS) - now
        if (acc.lastStreakClaimAt > 0L && remaining > 0L) {
            val hrs = remaining / 3_600_000L
            val mins = (remaining % 3_600_000L) / 60_000L
            return ActionResult.Error("Próximo regalo en ${hrs}h ${mins}m.")
        }
        val nextDay = (acc.streakDay % 7) + 1
        val reward = GameCatalog.streakRewards.first { it.day == nextDay }
        val unlocked = acc.unlockedSharksCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val (updated, summary) = when (reward.type) {
            "COINS" -> acc.copy(coins = acc.coins + reward.amount) to "+${reward.amount} monedas"
            "GEMS" -> acc.copy(gems = acc.gems + reward.amount) to "+${reward.amount} gemas"
            "SHARK" -> {
                if (unlocked.contains(reward.sharkId)) {
                    acc.copy(coins = acc.coins + 2500, gems = acc.gems + 15) to "+2,500 monedas y +15 gemas (ya tenías el tiburón)"
                } else {
                    unlocked.add(reward.sharkId)
                    acc.copy(
                        unlockedSharksCsv = unlocked.joinToString(","),
                        selectedSharkId = reward.sharkId
                    ) to "¡${reward.labelEs} desbloqueado!"
                }
            }
            else -> acc to reward.labelEs
        }
        accountDao.update(updated.copy(streakDay = nextDay, lastStreakClaimAt = now))
        return ActionResult.Success("¡Día $nextDay reclamado! $summary")
    }

    suspend fun updateDisplayName(accountId: Int, newName: String): ActionResult {
        val clean = newName.trim()
        if (clean.length < 2 || clean.length > 24) {
            return ActionResult.Error("El nombre debe tener entre 2 y 24 caracteres.")
        }
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        accountDao.update(acc.copy(displayName = clean))
        return ActionResult.Success("Nombre actualizado: $clean")
    }

    suspend fun updateCountry(accountId: Int, country: String): ActionResult {
        val clean = country.trim().take(40)
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        accountDao.update(acc.copy(country = clean))
        return ActionResult.Success(if (clean.isNotBlank()) "País actualizado: $clean" else "País eliminado.")
    }

    suspend fun selectOrBuyRankTitle(accountId: Int, titleId: String): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val spec = GameCatalog.rankTitles.find { it.id == titleId }
            ?: return ActionResult.Error("Rango no encontrado.")
        val unlocked = GameCatalog.isRankTitleUnlocked(spec, acc)
        if (unlocked) {
            accountDao.update(acc.copy(selectedRankTitleId = spec.id))
            return ActionResult.Success("¡Rango '${spec.nameEs}' equipado!")
        }
        if (spec.priceGems > 0) {
            if (acc.gems < spec.priceGems) {
                return ActionResult.Error("Necesitas ${spec.priceGems} 💎 para '${spec.nameEs}'.")
            }
            val ownedSet = acc.ownedRankTitlesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
            ownedSet.add(spec.id)
            accountDao.update(
                acc.copy(
                    gems = acc.gems - spec.priceGems,
                    ownedRankTitlesCsv = ownedSet.joinToString(","),
                    selectedRankTitleId = spec.id
                )
            )
            return ActionResult.Success("¡Comprado y equipado '${spec.nameEs}' (-${spec.priceGems} 💎)!")
        }
        val missing = (spec.requiredWins - acc.wins).coerceAtLeast(1)
        return ActionResult.Error("Te faltan $missing victorias para '${spec.nameEs}'.")
    }

    suspend fun saveSettings(settings: SettingsEntity) = settingsDao.save(settings)

    suspend fun buyShark(accountId: Int, sharkId: String, useGems: Boolean): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val shark = GameCatalog.sharkById(sharkId)
        val isPrivileged = acc.role.uppercase() in setOf("CREADOR", "GM", "STAFF", "MOD")
        if (shark.staffOnly && !isPrivileged) {
            return ActionResult.Error("Este BOSS es exclusivo para Creador, GM y Staff.")
        }
        val unlocked = acc.unlockedSharksCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (unlocked.contains(sharkId)) {
            accountDao.update(acc.copy(selectedSharkId = sharkId))
            return ActionResult.Success("${shark.nameEs} equipado.")
        }
        if (shark.staffOnly && isPrivileged) {
            unlocked.add(sharkId)
            val upgrades = GameCatalog.parseUpgrades(acc.sharkUpgradesCsv).toMutableMap()
            if (!upgrades.containsKey(sharkId)) upgrades[sharkId] = Triple(1, 1, 1)
            accountDao.update(
                acc.copy(
                    selectedSharkId = sharkId,
                    unlockedSharksCsv = unlocked.joinToString(","),
                    sharkUpgradesCsv = GameCatalog.serializeUpgrades(upgrades)
                )
            )
            return ActionResult.Success("☠ ¡${shark.nameEs} desbloqueado para Staff!")
        }
        if (shark.challengeOnly) {
            return ActionResult.Error("Este tiburón solo se desbloquea completando su misión en el Laboratorio.")
        }
        val gemsOnly = shark.priceCoins <= 0 && shark.priceGems > 0
        val updated = if (useGems || gemsOnly) {
            if (!useGems && gemsOnly) {
                return ActionResult.Error("Este tiburón solo se compra con ${shark.priceGems} Gemas.")
            }
            if (acc.gems < shark.priceGems) return ActionResult.Error("Gemas insuficientes: necesitas ${shark.priceGems}.")
            acc.copy(gems = acc.gems - shark.priceGems)
        } else {
            if (acc.coins < shark.priceCoins) return ActionResult.Error("Monedas insuficientes.")
            acc.copy(coins = acc.coins - shark.priceCoins)
        }
        unlocked.add(sharkId)
        val upgrades = GameCatalog.parseUpgrades(acc.sharkUpgradesCsv).toMutableMap()
        if (!upgrades.containsKey(sharkId)) upgrades[sharkId] = Triple(1, 1, 1)
        accountDao.update(
            updated.copy(
                selectedSharkId = sharkId,
                unlockedSharksCsv = unlocked.joinToString(","),
                sharkUpgradesCsv = GameCatalog.serializeUpgrades(upgrades)
            )
        )
        return ActionResult.Success("¡${shark.nameEs} desbloqueado!")
    }

    suspend fun equipShark(accountId: Int, sharkId: String): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val shark = GameCatalog.sharkById(sharkId)
        val isPrivileged = acc.role.uppercase() in setOf("CREADOR", "GM", "STAFF", "MOD")
        if (shark.staffOnly && !isPrivileged) {
            return ActionResult.Error("Este BOSS es exclusivo para Creador, GM y Staff.")
        }
        val unlocked = acc.unlockedSharksCsv.split(",").toSet()
        if (!unlocked.contains(sharkId)) return ActionResult.Error("Compra este tiburón primero.")
        accountDao.update(acc.copy(selectedSharkId = sharkId))
        return ActionResult.Success("Equipado: ${shark.nameEs}")
    }

    suspend fun upgradeSharkStat(accountId: Int, sharkId: String, stat: String): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val upgrades = GameCatalog.parseUpgrades(acc.sharkUpgradesCsv).toMutableMap()
        val (dmg, hp, spd) = upgrades[sharkId] ?: Triple(1, 1, 1)
        val current = when (stat) {
            "DMG" -> dmg
            "HP" -> hp
            else -> spd
        }
        if (current >= GameCatalog.MAX_UPGRADE_LEVEL) {
            return ActionResult.Error("¡Ya está al MÁXIMO!")
        }
        val cost = GameCatalog.upgradeCost(current)
        if (acc.coins < cost) return ActionResult.Error("Necesitas $cost monedas.")
        upgrades[sharkId] = when (stat) {
            "DMG" -> Triple(dmg + 1, hp, spd)
            "HP" -> Triple(dmg, hp + 1, spd)
            else -> Triple(dmg, hp, spd + 1)
        }
        accountDao.update(
            acc.copy(
                coins = acc.coins - cost,
                sharkUpgradesCsv = GameCatalog.serializeUpgrades(upgrades)
            )
        )
        return ActionResult.Success("Mejora aplicada (Nv. ${current + 1})")
    }

    suspend fun buyCosmetic(accountId: Int, item: ShopCosmetic, useGems: Boolean): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        if (item.category == "BOOSTER") {
            if (acc.gems < item.priceGems) return ActionResult.Error("Necesitas ${item.priceGems} gemas.")
            val updated = acc.copy(gems = acc.gems - item.priceGems)
            val map = GameCatalog.parseBoosters(acc.activeBoostersCsv).toMutableMap()
            map[item.id] = (map[item.id] ?: 0) + 1
            accountDao.update(updated.copy(activeBoostersCsv = GameCatalog.serializeBoosters(map)))
            return ActionResult.Success("+1 ${item.nameEs} (-${item.priceGems} gemas)")
        }

        val currentCsv = when (item.category) {
            "SKIN" -> acc.unlockedSkinsCsv
            "TRAIL" -> acc.unlockedTrailsCsv
            else -> acc.unlockedDecorsCsv
        }
        val unlocked = currentCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val already = unlocked.contains(item.id)
        val paidAcc = if (already) acc else if (useGems) {
            if (acc.gems < item.priceGems) return ActionResult.Error("Gemas insuficientes.")
            acc.copy(gems = acc.gems - item.priceGems)
        } else {
            if (acc.coins < item.priceCoins) return ActionResult.Error("Monedas insuficientes.")
            acc.copy(coins = acc.coins - item.priceCoins)
        }
        unlocked.add(item.id)
        val newCsv = unlocked.joinToString(",")
        val finalAcc = when (item.category) {
            "SKIN" -> paidAcc.copy(unlockedSkinsCsv = newCsv, selectedSkinId = item.id)
            "TRAIL" -> paidAcc.copy(unlockedTrailsCsv = newCsv, selectedTrailId = item.id)
            else -> paidAcc.copy(unlockedDecorsCsv = newCsv, selectedDecorId = item.id)
        }
        accountDao.update(finalAcc)
        return ActionResult.Success(if (already) "${item.nameEs} equipado" else "¡${item.nameEs} comprado!")
    }

    suspend fun redeemCode(accountId: Int, rawCode: String): ActionResult {
        val codeKey = rawCode.trim()
        if (codeKey.isEmpty()) return ActionResult.Error("Introduce un código válido.")
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val promo = promoDao.findByCode(codeKey) ?: return ActionResult.Error("Código inexistente (sensible a mayúsculas).")
        val redeemed = acc.redeemedCodesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (redeemed.contains(codeKey)) return ActionResult.Error("Ya canjeaste este código.")
        if (promo.usedCount >= promo.maxUses) return ActionResult.Error("Este código alcanzó el límite de usos.")

        redeemed.add(codeKey)
        var updated = acc.copy(redeemedCodesCsv = redeemed.joinToString(","))
        val rewardMsg = when (promo.type) {
            "COINS" -> {
                updated = updated.copy(coins = updated.coins + promo.value)
                "+${promo.value} Monedas"
            }
            "GEMS" -> {
                updated = updated.copy(gems = updated.gems + promo.value)
                "+${promo.value} Gemas"
            }
            "XP" -> {
                val (newLv, newXp) = applyXp(updated.level, updated.xp, promo.value)
                updated = updated.copy(level = newLv, xp = newXp)
                "+${promo.value} XP (Nv. $newLv)"
            }
            "SHARK" -> {
                val sid = promo.sharkId.ifBlank { "ghost" }
                val set = updated.unlockedSharksCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
                set.add(sid)
                updated = updated.copy(unlockedSharksCsv = set.joinToString(","), selectedSharkId = sid)
                "Tiburón ${GameCatalog.sharkById(sid).nameEs}"
            }
            "VIP" -> {
                updated = updated.copy(role = if (updated.role == "JUGADOR") "VIP" else updated.role, gems = updated.gems + max(50, promo.value))
                "Rango VIP + gemas"
            }
            "MOD" -> {
                updated = updated.copy(role = if (updated.role == "CREADOR" || updated.role == "STAFF") updated.role else "MOD")
                "Rango MOD desbloqueado"
            }
            "ADMIN" -> {
                updated = updated.copy(role = if (updated.role == "CREADOR") "CREADOR" else "STAFF")
                "Rango STAFF desbloqueado"
            }
            else -> "+${promo.value}"
        }
        accountDao.update(updated)
        promoDao.upsert(promo.copy(usedCount = promo.usedCount + 1))
        return ActionResult.Success("¡Canjeado! Recibiste: $rewardMsg")
    }

    suspend fun redeemCloudCodeReward(accountId: Int, promo: com.example.firebase.CloudPromoCode): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val codeKey = promo.code.trim()
        val redeemed = acc.redeemedCodesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (redeemed.contains(codeKey)) return ActionResult.Error("Ya canjeaste este código.")
        redeemed.add(codeKey)
        var updated = acc.copy(redeemedCodesCsv = redeemed.joinToString(","))
        val valueInt = promo.value.toInt().coerceAtLeast(0)
        val rewardMsg = when (promo.type) {
            "COINS" -> {
                updated = updated.copy(coins = updated.coins + valueInt)
                "+$valueInt Monedas"
            }
            "GEMS" -> {
                updated = updated.copy(gems = updated.gems + valueInt)
                "+$valueInt Gemas"
            }
            "XP" -> {
                val (newLv, newXp) = applyXp(updated.level, updated.xp, valueInt)
                updated = updated.copy(level = newLv, xp = newXp)
                "+$valueInt XP (Nv. $newLv)"
            }
            "SHARK" -> {
                val sid = promo.sharkId.ifBlank { "ghost" }
                val set = updated.unlockedSharksCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
                set.add(sid)
                updated = updated.copy(unlockedSharksCsv = set.joinToString(","), selectedSharkId = sid)
                "Tiburón ${GameCatalog.sharkById(sid).nameEs}"
            }
            "VIP" -> {
                updated = updated.copy(role = if (updated.role == "JUGADOR") "VIP" else updated.role, gems = updated.gems + max(50, valueInt))
                "Rango VIP + gemas"
            }
            "MOD" -> {
                updated = updated.copy(role = if (updated.role == "CREADOR" || updated.role == "STAFF") updated.role else "MOD")
                "Rango MOD desbloqueado"
            }
            "ADMIN" -> {
                updated = updated.copy(role = if (updated.role == "CREADOR") "CREADOR" else "STAFF")
                "Rango STAFF desbloqueado"
            }
            else -> "+$valueInt"
        }
        accountDao.update(updated)
        return ActionResult.Success("¡Código Online canjeado! Recibiste: $rewardMsg")
    }

    suspend fun awardMatchRewards(
        accountId: Int,
        coinsEarned: Int,
        gemsEarned: Int,
        xpEarned: Int,
        kills: Int,
        bossKills: Int,
        mmrDelta: Int,
        won: Boolean,
        consumedBoosters: List<String>,
        barrelsBroken: Int = 0,
        cavesLooted: Int = 0,
        newDiscoveries: Set<String> = emptySet()
    ) {
        val acc = accountDao.findById(accountId) ?: return
        val boosterMap = GameCatalog.parseBoosters(acc.activeBoostersCsv).toMutableMap()
        val roleCoinMult = coinMultiplierForRole(acc.role)
        val roleXpMult = xpMultiplierForRole(acc.role)
        val boosterCoinMult = if (boosterMap["double_coins"] != null && consumedBoosters.contains("double_coins")) 2f else 1f
        val boosterXpMult = if (boosterMap["double_xp"] != null && consumedBoosters.contains("double_xp")) 2f else 1f
        val coinMult = boosterCoinMult * roleCoinMult
        val xpMult = boosterXpMult * roleXpMult
        val mut = com.example.game.OceanEvolutionCatalog.mutationById(acc.selectedMutationId)
        val mutCoinBonus = if (mut.coinBonusPct > 0) (coinsEarned * mut.coinBonusPct) / 100 else 0
        val mutXpBonus = if (mut.xpBonusPct > 0) (xpEarned * mut.xpBonusPct) / 100 else 0
        consumedBoosters.forEach { key ->
            val left = (boosterMap[key] ?: 0) - 1
            if (left > 0) boosterMap[key] = left else boosterMap.remove(key)
        }
        val mergedDiscoveries = com.example.game.OceanEvolutionCatalog.parseCsv(acc.oceanDiscoveriesCsv).toMutableSet()
        val newlyUnlocked = newDiscoveries.filter { mergedDiscoveries.add(it) }
        val discCoins = newlyUnlocked.sumOf { com.example.game.OceanEvolutionCatalog.discoveryById(it)?.rewardCoins ?: 0 }
        val discGems = newlyUnlocked.sumOf { com.example.game.OceanEvolutionCatalog.discoveryById(it)?.rewardGems ?: 0 }

        val finalXp = (xpEarned * xpMult).toInt() + mutXpBonus
        val finalCoins = (coinsEarned * coinMult).toInt() + mutCoinBonus
        val (newLevel, newXp) = applyXp(acc.level, acc.xp, finalXp)
        val levelBonus = if (newLevel > acc.level) (newLevel - acc.level) * 25 else 0
        accountDao.update(
            acc.copy(
                coins = acc.coins + finalCoins + levelBonus + discCoins,
                gems = acc.gems + gemsEarned + discGems,
                level = newLevel,
                xp = newXp,
                rankedMmr = (acc.rankedMmr + mmrDelta).coerceAtLeast(0),
                wins = acc.wins + if (won) 1 else 0,
                kills = acc.kills + kills,
                bossKills = acc.bossKills + bossKills,
                activeBoostersCsv = GameCatalog.serializeBoosters(boosterMap),
                barrelsBroken = acc.barrelsBroken + barrelsBroken,
                cavesLooted = acc.cavesLooted + cavesLooted,
                oceanDiscoveriesCsv = com.example.game.OceanEvolutionCatalog.serializeCsv(mergedDiscoveries)
            )
        )
    }

    suspend fun unlockOrSelectMutation(accountId: Int, mutationId: String, useGems: Boolean): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val spec = com.example.game.OceanEvolutionCatalog.mutationById(mutationId)
        val unlocked = com.example.game.OceanEvolutionCatalog.parseCsv(acc.unlockedMutationsCsv).toMutableSet()
        if (spec.id == "none" || unlocked.contains(spec.id)) {
            accountDao.update(acc.copy(selectedMutationId = spec.id))
            return ActionResult.Success("Mutación equipada: ${spec.nameEs}")
        }
        if (spec.id == "mut_ancient_rune") {
            val hasMeg = com.example.game.OceanEvolutionCatalog.parseCsv(acc.unlockedSharksCsv).contains(com.example.game.OceanEvolutionCatalog.ANCIENT_MEGALODON_ID)
            if (!hasMeg) {
                return ActionResult.Error("Desbloquea al Megalodón Antiguo para activar sus Runas.")
            }
            unlocked.add(spec.id)
            accountDao.update(
                acc.copy(
                    selectedMutationId = spec.id,
                    unlockedMutationsCsv = com.example.game.OceanEvolutionCatalog.serializeCsv(unlocked)
                )
            )
            return ActionResult.Success("¡Mutación mítica equipada: ${spec.nameEs}!")
        }
        val gemsOnly = spec.priceCoins <= 0 && spec.priceGems > 0
        val payWithGems = (useGems && spec.priceGems > 0) || gemsOnly
        if (!useGems && gemsOnly) {
            return ActionResult.Error("Esta mutación solo se desbloquea con ${spec.priceGems} Gemas.")
        }
        val canAfford = if (payWithGems) acc.gems >= spec.priceGems else acc.coins >= spec.priceCoins
        if (!canAfford) {
            return ActionResult.Error(
                if (payWithGems) "Gemas insuficientes: necesitas ${spec.priceGems} (tienes ${acc.gems})."
                else "Monedas insuficientes: necesitas ${spec.priceCoins} (tienes ${acc.coins})."
            )
        }
        val newCoins = if (payWithGems) acc.coins else acc.coins - spec.priceCoins
        val newGems = if (payWithGems) acc.gems - spec.priceGems else acc.gems
        unlocked.add(spec.id)
        accountDao.update(
            acc.copy(
                coins = newCoins,
                gems = newGems,
                selectedMutationId = spec.id,
                unlockedMutationsCsv = com.example.game.OceanEvolutionCatalog.serializeCsv(unlocked)
            )
        )
        return ActionResult.Success("¡Mutación desbloqueada y equipada: ${spec.nameEs}!")
    }

    suspend fun claimAncientMegalodon(accountId: Int): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val state = com.example.game.OceanEvolutionCatalog.ancientMegalodonState(acc)
        if (state.isUnlocked) {
            accountDao.update(
                acc.copy(
                    selectedSharkId = com.example.game.OceanEvolutionCatalog.ANCIENT_MEGALODON_ID,
                    ancientMegalodonBadge = true
                )
            )
            return ActionResult.Success("¡Megalodón Antiguo equipado!")
        }
        if (!state.allGoalsMet) {
            return ActionResult.Error("Completa todos los desafíos oceánicos para desbloquearlo.")
        }
        val sharks = com.example.game.OceanEvolutionCatalog.parseCsv(acc.unlockedSharksCsv).toMutableSet()
        sharks.add(com.example.game.OceanEvolutionCatalog.ANCIENT_MEGALODON_ID)
        val muts = com.example.game.OceanEvolutionCatalog.parseCsv(acc.unlockedMutationsCsv).toMutableSet()
        muts.add("mut_ancient_rune")
        val upgs = GameCatalog.parseUpgrades(acc.sharkUpgradesCsv).toMutableMap()
        upgs.putIfAbsent(com.example.game.OceanEvolutionCatalog.ANCIENT_MEGALODON_ID, Triple(1, 1, 1))
        accountDao.update(
            acc.copy(
                unlockedSharksCsv = com.example.game.OceanEvolutionCatalog.serializeCsv(sharks),
                sharkUpgradesCsv = GameCatalog.serializeUpgrades(upgs),
                selectedSharkId = com.example.game.OceanEvolutionCatalog.ANCIENT_MEGALODON_ID,
                unlockedMutationsCsv = com.example.game.OceanEvolutionCatalog.serializeCsv(muts),
                selectedMutationId = "mut_ancient_rune",
                ancientMegalodonBadge = true,
                gems = acc.gems + 15
            )
        )
        return ActionResult.Success("¡MEGALODÓN ANTIGUO DESBLOQUEADO! +Insignia Legendaria +15 Gemas")
    }

    suspend fun claimMissionShark(accountId: Int, sharkId: String): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val challenge = com.example.game.OceanEvolutionCatalog.missionChallenges(acc).find { it.sharkId == sharkId }
            ?: return ActionResult.Error("Misión no encontrada.")
        if (challenge.isUnlocked) {
            accountDao.update(acc.copy(selectedSharkId = sharkId))
            return ActionResult.Success("¡${challenge.titleEs} equipado!")
        }
        if (!challenge.allGoalsMet) {
            return ActionResult.Error("Completa todos los objetivos de esta misión para desbloquearlo.")
        }
        val sharks = com.example.game.OceanEvolutionCatalog.parseCsv(acc.unlockedSharksCsv).toMutableSet()
        sharks.add(sharkId)
        val upgs = GameCatalog.parseUpgrades(acc.sharkUpgradesCsv).toMutableMap()
        upgs.putIfAbsent(sharkId, Triple(1, 1, 1))
        accountDao.update(
            acc.copy(
                unlockedSharksCsv = com.example.game.OceanEvolutionCatalog.serializeCsv(sharks),
                sharkUpgradesCsv = GameCatalog.serializeUpgrades(upgs),
                selectedSharkId = sharkId,
                gems = acc.gems + challenge.rewardGems
            )
        )
        return ActionResult.Success("¡${challenge.titleEs} desbloqueado! +${challenge.rewardGems} Gemas")
    }

    private fun applyXp(level: Int, currentXp: Int, added: Int): Pair<Int, Int> {
        var lv = level
        var xp = currentXp + added
        while (xp >= GameCatalog.xpForLevel(lv)) {
            xp -= GameCatalog.xpForLevel(lv)
            lv++
        }
        return lv to xp
    }

    suspend fun createPromoCode(
        actorName: String,
        code: String,
        type: String,
        value: Int,
        sharkId: String,
        maxUses: Int,
        duration: String,
        description: String
    ): ActionResult {
        val clean = code.trim()
        if (clean.length < 3) return ActionResult.Error("El código necesita al menos 3 caracteres.")
        promoDao.upsert(
            PromoCodeEntity(
                code = clean,
                type = type,
                value = value,
                sharkId = sharkId,
                maxUses = maxUses.coerceIn(1, 100000),
                usedCount = 0,
                durationLabel = duration,
                description = description.trim(),
                createdBy = actorName
            )
        )
        modLogDao.insert(ModLogEntity(actorName = actorName, action = "CREAR_CODIGO", targetName = clean, reason = "$type ($value)"))
        return ActionResult.Success("Código $clean creado y activo.")
    }

    suspend fun deletePromoCode(code: String) = promoDao.delete(code)

    private fun mergeCsv(existing: String, addId: String): String {
        val set = existing.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
        if (addId.isNotBlank()) set.add(addId.trim())
        return set.joinToString(",")
    }

    private fun applyRolePerks(target: AccountEntity, normalizedRole: String): AccountEntity {
        val spec = roleSpecOf(normalizedRole)
        var out = target.copy(role = spec.code, customTag = spec.tagText)
        when (spec.code) {
            "VIP" -> {
                out = out.copy(
                    unlockedSkinsCsv = mergeCsv(out.unlockedSkinsCsv, "neon_ocean"),
                    unlockedTrailsCsv = mergeCsv(out.unlockedTrailsCsv, "gold_trail")
                )
            }
            "VIP_PLUS" -> {
                out = out.copy(
                    unlockedSharksCsv = mergeCsv(out.unlockedSharksCsv, "prism_colossus_op"),
                    unlockedSkinsCsv = mergeCsv(out.unlockedSkinsCsv, "obsidian"),
                    unlockedTrailsCsv = mergeCsv(out.unlockedTrailsCsv, "galaxy_trail")
                )
            }
        }
        return out
    }

    suspend fun staffAction(
        actorName: String,
        targetId: Int,
        action: String,
        amount: Int,
        reason: String
    ): ActionResult {
        val target = accountDao.findById(targetId) ?: return ActionResult.Error("Jugador no encontrado.")
        val targetIsProtectedCreator = target.username.equals("SharkDev", ignoreCase = true)
        val updated = when (action) {
            "SET_ROLE" -> {
                val nextRole = normalizeRoleCode(reason)
                if (targetIsProtectedCreator && nextRole != "OWNER") {
                    return ActionResult.Error("No puedes quitar el rango al Creador principal.")
                }
                applyRolePerks(target, nextRole)
            }
            "GIVE_OWNER" -> applyRolePerks(target, "OWNER")
            "GIVE_CO_OWNER" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "CO_OWNER")
            "GIVE_ADMIN" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "ADMIN")
            "GIVE_HEAD_GM" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "HEAD_GM")
            "GIVE_GM" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "GM")
            "GIVE_SENIOR_STAFF" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "SENIOR_STAFF")
            "GIVE_STAFF", "GIVE_MOD" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "STAFF")
            "GIVE_HELPER" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "HELPER")
            "GIVE_VIP_PLUS" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "VIP_PLUS")
            "GIVE_VIP" -> if (targetIsProtectedCreator) target else applyRolePerks(target, "VIP")
            "REMOVE_ROLE", "REMOVE_ADMIN", "REMOVE_STAFF", "REMOVE_GM", "REMOVE_VIP", "REMOVE_VIP_PLUS", "REMOVE_HELPER" ->
                if (targetIsProtectedCreator) return ActionResult.Error("No puedes quitar el rango al Creador principal.")
                else target.copy(role = "JUGADOR", customTag = "Jugador")
            "SET_TAG" -> {
                val tag = reason.trim().removePrefix("@").take(16)
                if (tag.isBlank()) return ActionResult.Error("Escribe un tag en el campo Motivo/Tag.")
                target.copy(customTag = tag)
            }
            "GIVE_MONEY" -> target.copy(coins = target.coins + amount.coerceAtLeast(0))
            "TAKE_MONEY" -> target.copy(coins = (target.coins - amount.coerceAtLeast(0)).coerceAtLeast(0))
            "GIVE_GEMS" -> target.copy(gems = target.gems + amount.coerceAtLeast(0))
            "TAKE_GEMS" -> target.copy(gems = (target.gems - amount.coerceAtLeast(0)).coerceAtLeast(0))
            "GIVE_XP" -> {
                val (newLv, newXp) = applyXp(target.level, target.xp, amount.coerceAtLeast(100))
                target.copy(level = newLv, xp = newXp)
            }
            "GIVE_SHARK" -> {
                val sharkId = reason.trim().ifBlank { "leviathan_crystal" }
                target.copy(unlockedSharksCsv = mergeCsv(target.unlockedSharksCsv, sharkId))
            }
            "GIVE_SKIN" -> {
                val skinId = reason.trim().ifBlank { "obsidian" }
                target.copy(unlockedSkinsCsv = mergeCsv(target.unlockedSkinsCsv, skinId))
            }
            "GIVE_TRAIL" -> {
                val trailId = reason.trim().ifBlank { "galaxy_trail" }
                target.copy(unlockedTrailsCsv = mergeCsv(target.unlockedTrailsCsv, trailId))
            }
            "GIVE_LEVEL" -> target.copy(level = (target.level + amount.coerceAtLeast(1)).coerceAtMost(500))
            "TAKE_LEVEL" -> target.copy(level = (target.level - amount.coerceAtLeast(1)).coerceAtLeast(1))
            "KICK" -> target.copy(isKicked = true, status = "OFFLINE")
            "SUSPEND" -> target.copy(isKicked = true, banReason = reason.ifBlank { "Suspendido temporalmente" }, status = "OFFLINE")
            "MUTE" -> target.copy(banReason = reason.ifBlank { "Silenciado por Staff" })
            "BAN" -> target.copy(isBanned = true, banReason = reason.ifBlank { "Sanción de Staff" }, status = "OFFLINE")
            "UNBAN" -> target.copy(isBanned = false, banReason = "", status = "ONLINE")
            else -> return ActionResult.Error("Acción desconocida.")
        }
        accountDao.update(updated)
        modLogDao.insert(ModLogEntity(actorName = actorName, action = action, targetName = target.username, reason = reason.ifBlank { "Sin motivo" }))
        return ActionResult.Success("Acción '$action' aplicada a ${target.displayName.ifBlank { target.username }}.")
    }

    suspend fun createRoom(
        name: String,
        region: String,
        biomeId: String,
        mode: String,
        maxPlayers: Int,
        isPrivate: Boolean,
        roomCode: String,
        hostName: String,
        matchType: String = "DEATHMATCH",
        cloudRoomId: String = ""
    ): ActionResult {
        val cleanName = name.trim()
        if (cleanName.length < 3) return ActionResult.Error("El nombre de la sala debe tener al menos 3 letras.")
        val clampedMax = maxPlayers.coerceIn(2, 32)
        val finalCode = if (isPrivate) roomCode.trim().uppercase().ifBlank { "SHK-${(100..999).random()}" } else ""
        val safeMatchType = if (matchType == "SUPERVIVENCIA") "SUPERVIVENCIA" else "DEATHMATCH"
        roomDao.insert(
            GameRoomEntity(
                name = cleanName.take(28),
                region = region,
                biomeId = biomeId,
                mode = mode,
                matchType = safeMatchType,
                cloudRoomId = cloudRoomId,
                maxPlayers = clampedMax,
                currentPlayers = 1,
                isPrivate = isPrivate,
                roomCode = finalCode,
                hostName = hostName
            )
        )
        return ActionResult.Success("Sala '$cleanName' ($safeMatchType) creada (${clampedMax} jug.)")
    }

    suspend fun deleteRoom(roomId: Int) = roomDao.deleteById(roomId)

    suspend fun sendChat(
        channel: String,
        serverId: String,
        senderName: String,
        senderRole: String,
        text: String,
        isBroadcast: Boolean = false
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        chatDao.insert(
            ChatMessageEntity(
                channel = channel,
                serverId = serverId,
                senderName = senderName,
                senderRole = senderRole,
                text = clean,
                isBroadcast = isBroadcast
            )
        )
    }

    suspend fun submitReport(reporter: String, target: String, category: String, description: String) {
        reportDao.insert(
            ReportEntity(
                reporterName = reporter,
                targetName = target.trim().ifBlank { "Desconocido" },
                category = category,
                description = description.trim()
            )
        )
    }

    suspend fun resolveReport(id: Int) = reportDao.updateStatus(id, "RESUELTO")

    suspend fun creditStorePurchase(
        accountId: Int,
        kind: CurrencyPackKind,
        amount: Int,
        grantsVipBadge: Boolean,
        grantsExclusiveSharkId: String?
    ): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val safeAmt = amount.coerceAtLeast(0)
        val unlocked = acc.unlockedSharksCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (!grantsExclusiveSharkId.isNullOrBlank()) unlocked.add(grantsExclusiveSharkId)
        val newRole = if (grantsVipBadge && acc.role.equals("JUGADOR", ignoreCase = true)) "VIP" else acc.role
        val newTag = if (grantsVipBadge && (acc.customTag.isBlank() || acc.customTag.equals("Jugador", ignoreCase = true))) "VIP" else acc.customTag
        val updated = when (kind) {
            CurrencyPackKind.COINS -> acc.copy(
                coins = (acc.coins.toLong() + safeAmt).coerceAtMost(999_999_999L).toInt(),
                role = newRole,
                customTag = newTag,
                unlockedSharksCsv = unlocked.joinToString(",")
            )
            CurrencyPackKind.GEMS -> acc.copy(
                gems = (acc.gems.toLong() + safeAmt).coerceAtMost(999_999_999L).toInt(),
                role = newRole,
                customTag = newTag,
                unlockedSharksCsv = unlocked.joinToString(",")
            )
        }
        accountDao.update(updated)
        return ActionResult.Success(
            "¡Compra exitosa! Recibiste $safeAmt ${if (kind == CurrencyPackKind.GEMS) "Gemas" else "Coins"}"
        )
    }

    suspend fun clawbackStoreRefund(accountId: Int, kind: CurrencyPackKind, amount: Int): ActionResult {
        val acc = accountDao.findById(accountId) ?: return ActionResult.Error("Cuenta no encontrada.")
        val updated = when (kind) {
            CurrencyPackKind.COINS -> acc.copy(coins = (acc.coins - amount.coerceAtLeast(0)).coerceAtLeast(0))
            CurrencyPackKind.GEMS -> acc.copy(gems = (acc.gems - amount.coerceAtLeast(0)).coerceAtLeast(0))
        }
        accountDao.update(updated)
        return ActionResult.Success("Reembolso aplicado: -$amount ${if (kind == CurrencyPackKind.GEMS) "Gemas" else "Coins"}")
    }
}
