package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.AccountEntity
import com.example.data.ActionResult
import com.example.data.ChatMessageEntity
import com.example.data.GameMode
import com.example.data.GameRoomEntity
import com.example.data.PromoCodeEntity
import com.example.data.ReportEntity
import com.example.data.SettingsEntity
import com.example.data.SharkRepository
import com.example.data.ShopCosmetic
import com.example.firebase.CloudChatMessage
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudOnlineRoom
import com.example.firebase.CloudRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    MENU, GAME, SHOP, CODES, MAPS, SERVERS, RANKED, CHAT, SETTINGS, CREATOR, GM_PANEL, STAFF_PANEL, AUTH, LAB, CLAN, CLAN_WAR
}

@OptIn(ExperimentalCoroutinesApi::class)
class SharkViewModel(
    private val repository: SharkRepository,
    val soundManager: SoundManager,
    private val cloudRepository: CloudRepository? = null,
    private val governancePrefs: com.example.data.GovernancePrefs? = null,
    private val clanStore: com.example.data.ClanStore? = null
) : ViewModel() {

    private val _ownerTheme = MutableStateFlow(governancePrefs?.loadTheme("OWNER") ?: com.example.data.defaultPanelTheme("OWNER"))
    val ownerTheme: StateFlow<com.example.data.PanelThemeConfig> = _ownerTheme.asStateFlow()

    private val _staffTheme = MutableStateFlow(governancePrefs?.loadTheme("STAFF") ?: com.example.data.defaultPanelTheme("STAFF"))
    val staffTheme: StateFlow<com.example.data.PanelThemeConfig> = _staffTheme.asStateFlow()

    private val _gmTheme = MutableStateFlow(governancePrefs?.loadTheme("GM") ?: com.example.data.defaultPanelTheme("GM"))
    val gmTheme: StateFlow<com.example.data.PanelThemeConfig> = _gmTheme.asStateFlow()

    private val _gemPromoEndsAtMs = MutableStateFlow(governancePrefs?.getGemPromoEndsAtMs() ?: 0L)
    val gemPromoEndsAtMs: StateFlow<Long> = _gemPromoEndsAtMs.asStateFlow()

    private val _coOwnerCurrencyAllowed = MutableStateFlow(governancePrefs?.isCoOwnerCurrencyAllowed() ?: false)
    val coOwnerCurrencyAllowed: StateFlow<Boolean> = _coOwnerCurrencyAllowed.asStateFlow()

    private val _purchases = MutableStateFlow(governancePrefs?.loadPurchases() ?: emptyList())
    val purchases: StateFlow<List<com.example.data.StorePurchaseRecord>> = _purchases.asStateFlow()

    private val _gmEvents = MutableStateFlow(governancePrefs?.loadEvents() ?: emptyList())
    val gmEvents: StateFlow<List<com.example.data.GmEventProposal>> = _gmEvents.asStateFlow()

    private val _modHistory = MutableStateFlow(governancePrefs?.loadModHistory() ?: emptyList())
    val modHistory: StateFlow<List<com.example.data.ModHistoryRecord>> = _modHistory.asStateFlow()

    private val _activeSanction = MutableStateFlow<com.example.data.SanctionRecord?>(null)
    val activeSanction: StateFlow<com.example.data.SanctionRecord?> = _activeSanction.asStateFlow()

    fun dismissSanctionModal() {
        _activeSanction.value = null
    }

    fun updatePanelTheme(roleKey: String, theme: com.example.data.PanelThemeConfig) {
        governancePrefs?.saveTheme(roleKey, theme)
        when (roleKey.uppercase()) {
            "STAFF" -> _staffTheme.value = theme
            "GM" -> _gmTheme.value = theme
            else -> _ownerTheme.value = theme
        }
        _statusIsError.value = false
        _statusMsg.value = "Tema del panel $roleKey guardado."
        soundManager.playClick()
    }

    fun resetPanelTheme(roleKey: String) {
        val def = governancePrefs?.resetTheme(roleKey) ?: com.example.data.defaultPanelTheme(roleKey)
        when (roleKey.uppercase()) {
            "STAFF" -> _staffTheme.value = def
            "GM" -> _gmTheme.value = def
            else -> _ownerTheme.value = def
        }
        _statusIsError.value = false
        _statusMsg.value = "Tema del panel $roleKey restablecido."
        soundManager.playClick()
    }

    fun toggleGemPromo24h(enabled: Boolean) {
        val role = currentAccount.value?.role.orEmpty()
        if (!com.example.data.isOwnerRole(role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo OWNER puede activar la oferta 24h de Gemas."
            soundManager.playHit()
            return
        }
        val endMs = governancePrefs?.setGemPromo24h(enabled) ?: if (enabled) System.currentTimeMillis() + 86_400_000L else 0L
        _gemPromoEndsAtMs.value = endMs
        _statusIsError.value = false
        _statusMsg.value = if (enabled) "¡Oferta 24h +50% EXTRA GEMAS activada!" else "Oferta +50% Gemas desactivada."
        android.util.Log.i("OwnerPanel", "Gem 24h promo set to enabled=$enabled endMs=$endMs")
        soundManager.playLevelUp()
    }

    fun setCoOwnerCurrencyAllowed(allowed: Boolean) {
        val role = currentAccount.value?.role.orEmpty()
        if (!com.example.data.isStrictOwnerRole(role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo el OWNER puede autorizar oro/gemas al CO-OWNER."
            soundManager.playHit()
            return
        }
        governancePrefs?.setCoOwnerCurrencyAllowed(allowed)
        _coOwnerCurrencyAllowed.value = allowed
        _statusIsError.value = false
        _statusMsg.value = if (allowed) "CO-OWNER autorizado para dar oro y gemas." else "Permiso de oro/gemas para CO-OWNER revocado."
        soundManager.playClick()
    }

    private val _currentScreen = MutableStateFlow(
        if (runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)) AppScreen.MENU else AppScreen.AUTH
    )
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedMode = MutableStateFlow(GameMode.SINGLE_PLAYER)
    val selectedMode: StateFlow<GameMode> = _selectedMode.asStateFlow()

    private val _selectedBiomeId = MutableStateFlow("coral")
    val selectedBiomeId: StateFlow<String> = _selectedBiomeId.asStateFlow()

    private val _activeRoom = MutableStateFlow<GameRoomEntity?>(null)
    val activeRoom: StateFlow<GameRoomEntity?> = _activeRoom.asStateFlow()

    private val _staffConfig = MutableStateFlow(com.example.game.StaffModeConfig())
    val staffConfig: StateFlow<com.example.game.StaffModeConfig> = _staffConfig.asStateFlow()

    fun saveStaffConfig(config: com.example.game.StaffModeConfig) {
        _staffConfig.value = config
        _statusIsError.value = false
        _statusMsg.value = if (config.isAnyActive) "Modo Staff actualizado." else "Modo Staff desactivado."
        soundManager.playClick()
    }

    private val _activeAccountId = MutableStateFlow<Int?>(null)

    private val _statusMsg = MutableStateFlow<String?>(null)
    val statusMsg: StateFlow<String?> = _statusMsg.asStateFlow()

    private val _statusIsError = MutableStateFlow(false)
    val statusIsError: StateFlow<Boolean> = _statusIsError.asStateFlow()

    private fun extractEmail(user: com.google.firebase.auth.FirebaseUser?): String? =
        user?.email?.takeIf { it.isNotBlank() }
            ?: user?.providerData?.firstNotNullOfOrNull { it.email?.takeIf(String::isNotBlank) }

    private val _firebaseUid = MutableStateFlow(runCatching { Firebase.auth.currentUser?.uid }.getOrNull())
    val firebaseUid: StateFlow<String?> = _firebaseUid.asStateFlow()

    private val _firebaseEmail = MutableStateFlow(runCatching { extractEmail(Firebase.auth.currentUser) }.getOrNull())
    val firebaseEmail: StateFlow<String?> = _firebaseEmail.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        _firebaseUid.value = auth.currentUser?.uid
        _firebaseEmail.value = extractEmail(auth.currentUser)
    }

    val currentAccount: StateFlow<AccountEntity?> = _activeAccountId
        .filterNotNull()
        .flatMapLatest { repository.observeAccount(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allAccounts: StateFlow<List<AccountEntity>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val promoCodes: StateFlow<List<PromoCodeEntity>> = repository.allPromoCodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ReportEntity>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalChat: StateFlow<List<ChatMessageEntity>> = repository.observeChat("GLOBAL")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teamChat: StateFlow<List<ChatMessageEntity>> = repository.observeChat("TEAM")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val staffChat: StateFlow<List<ChatMessageEntity>> = repository.observeChat("STAFF")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rooms: StateFlow<List<GameRoomEntity>> = repository.allRooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<SettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())

    // Live Cloud Firestore streams — strictly gated behind non-blank authenticated UID
    val cloudRooms: StateFlow<List<CloudOnlineRoom>> = _firebaseUid
        .flatMapLatest { uid ->
            val repo = cloudRepository
            if (uid.isNullOrBlank() || repo == null) flowOf(emptyList())
            else repo.observePublicRooms()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudChat: StateFlow<List<CloudChatMessage>> = _firebaseUid
        .flatMapLatest { uid ->
            val repo = cloudRepository
            if (uid.isNullOrBlank() || repo == null) flowOf(emptyList())
            else repo.observeGlobalChat()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudLeaderboard: StateFlow<List<CloudLeaderboardEntry>> = _firebaseUid
        .flatMapLatest { uid ->
            val repo = cloudRepository
            if (uid.isNullOrBlank() || repo == null) flowOf(emptyList())
            else repo.observeLeaderboard()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudUsers: StateFlow<List<com.example.firebase.CloudUserProfile>> = _firebaseUid
        .flatMapLatest { uid ->
            val repo = cloudRepository
            if (uid.isNullOrBlank() || repo == null) flowOf(emptyList())
            else repo.observeAllCloudUsersForCreator()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    data class ViewedPlayerProfile(
        val account: AccountEntity,
        val friendKey: String,
        val maskedEmail: String?
    )

    private val _viewedProfile = MutableStateFlow<ViewedPlayerProfile?>(null)
    val viewedProfile: StateFlow<ViewedPlayerProfile?> = _viewedProfile.asStateFlow()

    fun openViewedProfile(account: AccountEntity, friendKey: String, maskedEmail: String? = null) {
        soundManager.playClick()
        val self = currentAccount.value
        val uid = _firebaseUid.value
        val isCloudKey = friendKey.isNotBlank() && !friendKey.startsWith("local:")
        val isSameAccount = self != null && (
            (!uid.isNullOrBlank() && friendKey == uid) ||
                friendKey == "local:${self.id}" ||
                (!isCloudKey && account.username.equals(self.username, ignoreCase = true))
            )
        val localMatch = if (isSameAccount && self != null) {
            self
        } else {
            allAccounts.value.firstOrNull { local ->
                friendKey == "local:${local.id}" ||
                    (!isCloudKey && local.username.equals(account.username, ignoreCase = true))
            }
        }
        val cloudUserMatch = cloudUsers.value.firstOrNull {
            isCloudKey && it.userId == friendKey
        } ?: if (!isCloudKey) {
            cloudUsers.value.firstOrNull {
                it.displayName.equals(account.displayName, ignoreCase = true)
            }
        } else null
        val cloudLbMatch = cloudLeaderboard.value.firstOrNull {
            isCloudKey && it.userId == friendKey
        } ?: if (!isCloudKey) {
            cloudLeaderboard.value.firstOrNull {
                it.displayName.equals(account.displayName, ignoreCase = true)
            }
        } else null

        val targetRole = when {
            isSameAccount && self != null -> self.role.ifBlank { cloudUserMatch?.role ?: account.role }
            !cloudUserMatch?.role.isNullOrBlank() -> cloudUserMatch!!.role
            !cloudLbMatch?.role.isNullOrBlank() -> cloudLbMatch!!.role
            localMatch != null && localMatch.role.isNotBlank() -> localMatch.role
            else -> account.role
        }
        val mergedAccount = account.copy(
            role = targetRole,
            customTag = when {
                isSameAccount && self != null -> self.customTag.ifBlank { cloudUserMatch?.customTag ?: account.customTag }
                !cloudUserMatch?.customTag.isNullOrBlank() -> cloudUserMatch!!.customTag
                !cloudLbMatch?.customTag.isNullOrBlank() -> cloudLbMatch!!.customTag
                else -> localMatch?.customTag?.takeIf { it.isNotBlank() } ?: account.customTag
            },
            level = if (isSameAccount && self != null) {
                maxOf(self.level, cloudUserMatch?.level?.toInt() ?: 1)
            } else {
                maxOf(
                    account.level,
                    cloudUserMatch?.level?.toInt() ?: 1,
                    cloudLbMatch?.level?.toInt() ?: 1,
                    localMatch?.level ?: 1
                )
            },
            xp = if (isSameAccount && self != null) self.xp else maxOf(account.xp, cloudUserMatch?.xp?.toInt() ?: 0, localMatch?.xp ?: 0),
            coins = if (isSameAccount && self != null) {
                self.coins
            } else {
                cloudUserMatch?.coins?.toInt() ?: localMatch?.coins ?: account.coins
            },
            gems = if (isSameAccount && self != null) {
                self.gems
            } else {
                cloudUserMatch?.gems?.toInt() ?: localMatch?.gems ?: account.gems
            },
            wins = if (isSameAccount && self != null) self.wins else maxOf(account.wins, cloudUserMatch?.wins?.toInt() ?: 0, cloudLbMatch?.wins?.toInt() ?: 0, localMatch?.wins ?: 0),
            kills = if (isSameAccount && self != null) self.kills else maxOf(account.kills, cloudUserMatch?.kills?.toInt() ?: 0, cloudLbMatch?.kills?.toInt() ?: 0, localMatch?.kills ?: 0),
            bossKills = if (isSameAccount && self != null) self.bossKills else maxOf(account.bossKills, cloudUserMatch?.bossKills?.toInt() ?: 0, cloudLbMatch?.bossKills?.toInt() ?: 0, localMatch?.bossKills ?: 0),
            rankedMmr = if (isSameAccount && self != null) self.rankedMmr else maxOf(account.rankedMmr, cloudUserMatch?.rankedMmr?.toInt() ?: 0, cloudLbMatch?.rankedMmr?.toInt() ?: 0, localMatch?.rankedMmr ?: 0),
            selectedSharkId = when {
                isSameAccount && self != null -> self.selectedSharkId.ifBlank { "normal" }
                !cloudUserMatch?.selectedSharkId.isNullOrBlank() -> cloudUserMatch!!.selectedSharkId
                !cloudLbMatch?.selectedSharkId.isNullOrBlank() -> cloudLbMatch!!.selectedSharkId
                else -> account.selectedSharkId.ifBlank { localMatch?.selectedSharkId.orEmpty() }.ifBlank { "normal" }
            },
            status = when {
                isSameAccount -> "ONLINE"
                cloudUserMatch != null -> if (com.example.firebase.isCloudPresenceOnline(cloudUserMatch.status, cloudUserMatch.updatedAt)) "ONLINE" else "OFFLINE"
                cloudLbMatch != null -> if (com.example.firebase.isCloudPresenceOnline(cloudLbMatch.status, cloudLbMatch.updatedAt)) "ONLINE" else "OFFLINE"
                else -> "OFFLINE"
            },
            selectedRankTitleId = cloudUserMatch?.selectedRankTitleId?.takeIf { it.isNotBlank() }
                ?: cloudLbMatch?.selectedRankTitleId?.takeIf { it.isNotBlank() }
                ?: localMatch?.selectedRankTitleId?.takeIf { it.isNotBlank() }
                ?: account.selectedRankTitleId,
            // CRITICAL: NEVER leak the viewer's own local bannerUri onto another player's profile!
            bannerUri = if (isSameAccount && self != null) self.bannerUri else "",
            bannerBase64 = if (isSameAccount && self != null) {
                self.bannerBase64.ifBlank { cloudUserMatch?.bannerBase64.orEmpty() }
            } else {
                cloudUserMatch?.bannerBase64?.takeIf { it.isNotBlank() }
                    ?: cloudLbMatch?.bannerBase64?.takeIf { it.isNotBlank() }
                    ?: account.bannerBase64
            },
            bannerUnlocked = if (isSameAccount && self != null) {
                self.bannerUnlocked || cloudUserMatch?.bannerUnlocked == true
            } else {
                account.bannerUnlocked ||
                    (cloudUserMatch?.bannerUnlocked == true) ||
                    (cloudLbMatch?.bannerUnlocked == true)
            },
            country = cloudUserMatch?.country?.takeIf { it.isNotBlank() }
                ?: cloudLbMatch?.country?.takeIf { it.isNotBlank() }
                ?: localMatch?.country?.takeIf { it.isNotBlank() }
                ?: account.country,
            maskedEmail = cloudUserMatch?.maskedEmail?.takeIf { it.isNotBlank() }
                ?: cloudLbMatch?.maskedEmail?.takeIf { it.isNotBlank() }
                ?: localMatch?.maskedEmail?.takeIf { it.isNotBlank() }
                ?: account.maskedEmail
        )
        _viewedProfile.value = ViewedPlayerProfile(
            account = mergedAccount,
            friendKey = friendKey.ifBlank { account.username },
            maskedEmail = maskedEmail?.takeIf { it.isNotBlank() } ?: mergedAccount.maskedEmail.takeIf { it.isNotBlank() }
        )
    }

    fun closeViewedProfile() {
        _viewedProfile.value = null
    }

    val cloudFriendRequests: StateFlow<List<com.example.firebase.CloudFriendRequest>> = _firebaseUid
        .flatMapLatest { uid ->
            val repo = cloudRepository
            if (uid.isNullOrBlank() || repo == null) flowOf(emptyList())
            else repo.observeMyFriendRequests()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sendFriendRequest(friendKey: String, friendName: String) {
        val repo = cloudRepository
        val acc = currentAccount.value ?: return
        val uid = _firebaseUid.value
        if (repo != null && !uid.isNullOrBlank() && !friendKey.startsWith("local:") && friendKey.length > 10) {
            viewModelScope.launch {
                val res = repo.sendFriendRequest(friendKey, friendName, acc)
                res.onSuccess { msg ->
                    _statusIsError.value = false
                    _statusMsg.value = msg
                    soundManager.playClick()
                }.onFailure { err ->
                    _statusIsError.value = true
                    _statusMsg.value = err.localizedMessage ?: "No se pudo enviar la solicitud."
                    soundManager.playHit()
                }
            }
        } else {
            // Non-email or local fallback: mark strictly as PENDING confirmation ("No amigos")!
            viewModelScope.launch {
                val res = repository.setLocalPendingFriend(acc.id, friendKey, friendName)
                applyResult(res, playSuccessSfx = true)
            }
        }
    }

    fun respondFriendRequest(reqId: String, accept: Boolean) {
        val repo = cloudRepository ?: return
        viewModelScope.launch {
            val res = repo.respondToFriendRequest(reqId, accept)
            res.onSuccess { msg ->
                _statusIsError.value = false
                _statusMsg.value = msg
                if (accept) soundManager.playLevelUp() else soundManager.playClick()
            }.onFailure { err ->
                _statusIsError.value = true
                _statusMsg.value = err.localizedMessage ?: "No se pudo actualizar la solicitud."
                soundManager.playHit()
            }
        }
    }

    fun cancelOrRemoveFriendRequest(reqId: String, friendKey: String = "") {
        val repo = cloudRepository
        val uid = _firebaseUid.value
        if (repo != null && !uid.isNullOrBlank() && reqId.isNotBlank()) {
            viewModelScope.launch {
                val res = repo.cancelOrRemoveFriend(reqId)
                res.onSuccess {
                    _statusIsError.value = false
                    _statusMsg.value = "Solicitud cancelada / amigo eliminado."
                    soundManager.playClick()
                }.onFailure { err ->
                    _statusIsError.value = true
                    _statusMsg.value = err.localizedMessage ?: "Error al actualizar."
                    soundManager.playHit()
                }
            }
        } else if (friendKey.isNotBlank()) {
            val accId = _activeAccountId.value ?: return
            viewModelScope.launch {
                val res = repository.removeLocalFriendEntry(accId, friendKey, friendKey.removePrefix("pending:"))
                applyResult(res, playSuccessSfx = false)
            }
        }
    }

    fun toggleFriend(friendKey: String, friendName: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.toggleFriend(accId, friendKey, friendName)
            applyResult(res, playSuccessSfx = true)
            if (res is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    private fun currentOnlineRoomKey(): String {
        val room = _activeRoom.value
        return when {
            room != null && room.cloudRoomId.isNotBlank() ->
                room.cloudRoomId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
            room != null && room.name.isNotBlank() ->
                "room_${room.region}_${room.name}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
            else ->
                "region_${settings.value.activeServerId}"
        }
    }

    val activeRoomPlayers: StateFlow<List<com.example.firebase.CloudRoomPlayer>> =
        kotlinx.coroutines.flow.combine(_firebaseUid, _activeRoom, _selectedMode) { uid, _, mode ->
            Triple(uid, mode, currentOnlineRoomKey())
        }.flatMapLatest { (uid, mode, roomKey) ->
            val repo = cloudRepository
            if (uid.isNullOrBlank() || repo == null || mode == GameMode.SINGLE_PLAYER) flowOf(emptyList())
            else repo.observeRoomPlayers(roomKey)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncRoomPresence(x: Float, y: Float, angleRad: Float, hp: Int, maxHp: Int, score: Int) {
        val repo = cloudRepository ?: return
        if (_firebaseUid.value.isNullOrBlank() || _selectedMode.value == GameMode.SINGLE_PLAYER) return
        val acc = currentAccount.value ?: return
        val roomKey = currentOnlineRoomKey()
        val visibility = if (_activeRoom.value?.isPrivate == true) "PRIVATE" else "PUBLIC"
        viewModelScope.launch {
            repo.upsertRoomPresence(
                roomId = roomKey,
                roomVisibility = visibility,
                displayName = acc.displayName.ifBlank { acc.username },
                customTag = acc.customTag,
                sharkId = acc.selectedSharkId,
                x = x,
                y = y,
                angleRad = angleRad,
                hp = hp,
                maxHp = maxHp,
                score = score
            )
        }
    }

    fun leaveOnlineRoomPresence() {
        val repo = cloudRepository ?: return
        if (_firebaseUid.value.isNullOrBlank()) return
        val roomKey = currentOnlineRoomKey()
        viewModelScope.launch {
            repo.removeRoomPresence(roomKey)
        }
    }

    init {
        runCatching { Firebase.auth.addAuthStateListener(authStateListener) }
        viewModelScope.launch {
            try {
                repository.seedIfNeeded()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("Startup", "Database seeding failed", e)
                _statusIsError.value = true
                _statusMsg.value = "Error iniciando datos locales: ${e.localizedMessage ?: "desconocido"}"
            }
            val savedUser = runCatching { Firebase.auth.currentUser }.getOrNull()
            if (savedUser != null) {
                onCloudSignedIn()
            } else {
                try {
                    _activeAccountId.value = repository.getDefaultPlayerId()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    android.util.Log.e("Startup", "Failed to load default account", e)
                    _statusIsError.value = true
                    _statusMsg.value = "No se pudo cargar la cuenta inicial."
                }
            }
            try {
                soundManager.startAmbientMusic()
            } catch (e: Exception) {
                android.util.Log.w("Startup", "Music start failed: ${e.message}")
            }
        }
        // Lightweight presence heartbeat so ONLINE/OFFLINE detection stays accurate
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(35_000L)
                val repo = cloudRepository
                if (repo != null && !_firebaseUid.value.isNullOrBlank()) {
                    repo.updatePresence("ONLINE")
                }
            }
        }
        viewModelScope.launch {
            settings.collect { s ->
                soundManager.musicVolume = s.musicVolume
                soundManager.sfxVolume = s.sfxVolume
            }
        }
        // Live listener on /users/{selfUid} so Creator grants (gems, coins, level, role, tag, sanctions) apply immediately
        viewModelScope.launch {
            val lastSeenUpdatedMs = mutableMapOf<String, Long>()
            combine(_firebaseUid, _activeAccountId) { uid, accId -> uid to accId }
                .flatMapLatest { (uid, accId) ->
                    val repo = cloudRepository
                    if (uid.isNullOrBlank() || accId == null || repo == null) flowOf(null)
                    else repo.observeMyUserProfile()
                        .map { profile -> if (profile == null) null else Triple(uid, accId, profile) }
                        .catch { error ->
                            val fsError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (fsError == null && error is CancellationException) throw error
                            emit(null)
                        }
                }
                .collect { triple ->
                    if (triple == null) return@collect
                    val (uid, accId, cloud) = triple
                    val cloudUpdatedMs = cloud.updatedAt?.let { it.seconds * 1000L + it.nanoseconds / 1_000_000L } ?: 0L
                    val prevMs = lastSeenUpdatedMs[uid]
                    if (prevMs != null && cloudUpdatedMs > 0L && cloudUpdatedMs <= prevMs) return@collect
                    val isInitial = (prevMs == null)
                    if (cloudUpdatedMs > 0L) {
                        lastSeenUpdatedMs[uid] = cloudUpdatedMs
                    } else if (prevMs == null) {
                        lastSeenUpdatedMs[uid] = 0L
                    }
                    val msg = repository.applyLiveCloudProfile(accId, cloud, isInitialSync = isInitial)
                    if (!msg.isNullOrBlank()) {
                        val isSanction = cloud.isBanned || cloud.isKicked || cloud.banReason.startsWith("SNC|")
                        _statusIsError.value = isSanction
                        _statusMsg.value = msg
                        if (isSanction) {
                            soundManager.playHit()
                            val decoded = com.example.data.SanctionRecord.decode(
                                cloud.banReason,
                                if (cloud.isBanned) "BAN" else if (cloud.isKicked) "KICK" else "WARN"
                            )
                            if (decoded != null && decoded.isCurrentlyActive()) {
                                _activeSanction.value = decoded
                            }
                        } else {
                            soundManager.playCoin()
                        }
                    }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { Firebase.auth.removeAuthStateListener(authStateListener) }
    }

    fun onCloudSignedIn() {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return
        val uid = user.uid
        val email = extractEmail(user)
        val isCreator = com.example.firebase.isCreatorEmailAddress(email) && user.isEmailVerified
        _firebaseUid.value = uid
        _firebaseEmail.value = email
        android.util.Log.i("Auth", "onCloudSignedIn uid=$uid email=$email verified=${user.isEmailVerified} isCreator=$isCreator")
        viewModelScope.launch {
            val repo = cloudRepository
            // 1. Fetch existing cloud profile for this Google email FIRST so returning players appear with ALL their items immediately
            val prefetchedFetch = if (repo != null) {
                runCatching {
                    withTimeoutOrNull(5_000L) { repo.fetchUserProfile() }
                }.getOrNull()
            } else null
            val prefetchedCloudProfile = prefetchedFetch?.getOrNull()

            // 2. Link or restore local account using the cloud email data if available
            val linkedLocal = try {
                repository.linkOrRestoreGoogleAccount(
                    firebaseUid = uid,
                    googleDisplayName = user.displayName,
                    isCreator = isCreator,
                    cloudProfile = prefetchedCloudProfile
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("Auth", "Local account link failed", e)
                _statusIsError.value = true
                _statusMsg.value = "Error vinculando cuenta local: ${e.localizedMessage ?: "desconocido"}"
                soundManager.playHit()
                return@launch
            }
            _activeAccountId.value = linkedLocal.id
            _statusIsError.value = false
            _statusMsg.value = when {
                isCreator -> "¡Bienvenido Creador SharkDev (${email ?: "Google"})!"
                prefetchedCloudProfile != null -> "¡Cuenta restaurada: ${email ?: linkedLocal.displayName}!"
                else -> "Conectado: ${email ?: linkedLocal.displayName} — Sincronizando..."
            }
            soundManager.playLevelUp()
            _currentScreen.value = AppScreen.MENU

            // 3. Only sync to Firestore when fetch succeeded (never overwrite an existing cloud account if fetch timed out!)
            if (repo == null) return@launch
            try {
                val fetchResult = prefetchedFetch ?: withTimeoutOrNull(8_000L) {
                    repo.fetchUserProfile()
                }
                if (fetchResult != null && fetchResult.isSuccess) {
                    val cloudProfile = fetchResult.getOrNull()
                    val finalAccount = if (cloudProfile != null && prefetchedCloudProfile == null) {
                        repository.linkOrRestoreGoogleAccount(
                            firebaseUid = uid,
                            googleDisplayName = user.displayName,
                            isCreator = isCreator,
                            cloudProfile = cloudProfile
                        )
                    } else {
                        linkedLocal
                    }
                    _activeAccountId.value = finalAccount.id
                    val region = com.example.data.GameCatalog.serverById(settings.value.activeServerId).name
                    withTimeoutOrNull(8_000L) {
                        repo.syncProfileAndLeaderboard(finalAccount, region)
                    }
                } else {
                    android.util.Log.w("Auth", "Skipping cloud overwrite because fetchUserProfile did not succeed")
                }
                checkForGameUpdate()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("Auth", "Background cloud sync skipped: ${e.message}")
            }
        }
    }

    fun setCloudPresence(status: String) {
        val repo = cloudRepository ?: return
        if (_firebaseUid.value.isNullOrBlank()) return
        viewModelScope.launch {
            repo.updatePresence(status)
        }
    }

    fun onCloudSignedOut() {
        val repo = cloudRepository
        val hadUid = !_firebaseUid.value.isNullOrBlank()
        viewModelScope.launch {
            if (repo != null && hadUid) {
                withTimeoutOrNull(2_000L) { repo.updatePresence("OFFLINE") }
            }
            _firebaseUid.value = null
            _firebaseEmail.value = null
            _activeAccountId.value = repository.getDefaultPlayerId()
            _statusIsError.value = false
            _statusMsg.value = "Sesión cerrada. Elige una cuenta para volver a entrar."
            _currentScreen.value = AppScreen.AUTH
        }
    }

    private val _availableUpdate = MutableStateFlow<com.example.firebase.CloudAppUpdate?>(null)
    val availableUpdate: StateFlow<com.example.firebase.CloudAppUpdate?> = _availableUpdate.asStateFlow()

    fun checkForGameUpdate() {
        val repo = cloudRepository ?: return
        if (_firebaseUid.value.isNullOrBlank()) return
        viewModelScope.launch {
            val res = repo.fetchLatestUpdate().getOrNull()
            if (res != null && res.versionCode > com.example.BuildConfig.VERSION_CODE) {
                _availableUpdate.value = res
            }
        }
    }

    fun dismissUpdateModal() {
        _availableUpdate.value = null
    }

    fun publishAppUpdate(versionCode: Int, versionName: String, downloadUrl: String, notes: String) {
        val repo = cloudRepository
        if (repo == null || _firebaseUid.value.isNullOrBlank()) {
            _statusIsError.value = true
            _statusMsg.value = "Inicia sesión con Google (Creador) para publicar actualizaciones."
            soundManager.playHit()
            return
        }
        viewModelScope.launch {
            val res = repo.publishAppUpdate(versionCode, versionName, downloadUrl, notes)
            res.onSuccess {
                _statusIsError.value = false
                _statusMsg.value = "¡Actualización v$versionName publicada! Todos los jugadores recibirán aviso."
                soundManager.playLevelUp()
            }.onFailure { err ->
                _statusIsError.value = true
                _statusMsg.value = err.message ?: "No se pudo publicar la actualización."
                soundManager.playHit()
            }
        }
    }

    fun saveCustomBanner(localPath: String, bannerBase64: String = "") {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.saveCustomBanner(accId, localPath, bannerBase64)
            applyResult(res, playSuccessSfx = true)
            val fresh = repository.findAccountById(accId)
            val repo = cloudRepository
            if (fresh != null && repo != null && !_firebaseUid.value.isNullOrBlank()) {
                val region = com.example.data.GameCatalog.serverById(settings.value.activeServerId).name
                val syncRes = repo.syncProfileAndLeaderboard(fresh, region)
                syncRes.onSuccess {
                    if (fresh.bannerBase64.isNotBlank()) {
                        _statusIsError.value = false
                        _statusMsg.value = "¡Banner guardado permanentemente y visible para todos!"
                    } else {
                        _statusIsError.value = true
                        _statusMsg.value = "Banner guardado solo local: no se pudo comprimir para la nube."
                    }
                }.onFailure { err ->
                    _statusIsError.value = true
                    _statusMsg.value = "Banner guardado local (error nube: ${err.localizedMessage ?: "reintenta"})."
                }
            }
        }
    }

    fun claimDailyStreak() {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            applyResult(repository.claimDailyStreak(accId), playSuccessSfx = true)
            syncCurrentProfileToCloud()
        }
    }

    fun onCloudAuthError(msg: String) {
        _statusIsError.value = true
        _statusMsg.value = msg
        soundManager.playHit()
    }

    fun syncCurrentProfileToCloud() {
        val repo = cloudRepository ?: return
        val accId = _activeAccountId.value ?: return
        if (_firebaseUid.value.isNullOrBlank()) return
        val region = com.example.data.GameCatalog.serverById(settings.value.activeServerId).name
        viewModelScope.launch {
            val fresh = repository.findAccountById(accId) ?: currentAccount.value ?: return@launch
            repo.syncProfileAndLeaderboard(fresh, region)
        }
    }

    fun navigate(screen: AppScreen) {
        val role = currentAccount.value?.role.orEmpty()
        when (screen) {
            AppScreen.CREATOR -> if (!com.example.data.isOwnerRole(role)) {
                _statusIsError.value = true
                _statusMsg.value = "Error: Solo OWNER o CO-OWNER pueden acceder al Panel Creador."
                soundManager.playHit()
                return
            }
            AppScreen.STAFF_PANEL -> if (!com.example.data.isStaffOrHigher(role)) {
                _statusIsError.value = true
                _statusMsg.value = "Error: Solo Helper, Staff, Admin, GM o Owner pueden acceder al Panel Staff."
                soundManager.playHit()
                return
            }
            AppScreen.GM_PANEL -> if (!com.example.data.isGmOrHigher(role)) {
                _statusIsError.value = true
                _statusMsg.value = "Error: Solo GM, Head GM, Admin o Owner pueden acceder al Panel GM."
                soundManager.playHit()
                return
            }
            else -> {}
        }
        soundManager.playClick()
        _statusMsg.value = null
        _statusIsError.value = false
        _currentScreen.value = screen
    }

    fun startGame(mode: GameMode, biomeId: String = _selectedBiomeId.value, keepRoom: Boolean = false) {
        soundManager.playSplash()
        if (!keepRoom) _activeRoom.value = null
        _selectedMode.value = mode
        _selectedBiomeId.value = biomeId
        _currentScreen.value = AppScreen.GAME
    }

    fun joinRoomAndPlay(room: GameRoomEntity) {
        _activeRoom.value = room
        val mode = runCatching { GameMode.valueOf(room.mode) }.getOrDefault(GameMode.MULTIPLAYER)
        val srvMatch = com.example.data.GameCatalog.servers.find { it.name == room.region }
        if (srvMatch != null) {
            saveSettings(settings.value.copy(activeServerId = srvMatch.id))
        }
        startGame(mode, room.biomeId, keepRoom = true)
    }

    fun createRoom(
        name: String,
        region: String,
        biomeId: String,
        mode: String,
        maxPlayers: Int,
        isPrivate: Boolean,
        roomCode: String,
        matchType: String = "DEATHMATCH"
    ) {
        val host = currentAccount.value?.let { it.displayName.ifBlank { it.username } } ?: "SharkOnline"
        val safeRoomCode = if (isPrivate) roomCode.trim().uppercase().ifBlank { "SHK-${(100..999).random()}" } else ""
        viewModelScope.launch {
            var createdCloudId = ""
            if (!_firebaseUid.value.isNullOrBlank() && cloudRepository != null) {
                createdCloudId = cloudRepository.createOnlineRoom(
                    name = name,
                    region = region,
                    biomeId = biomeId,
                    mode = mode,
                    maxPlayers = maxPlayers,
                    isPrivate = isPrivate,
                    roomCode = safeRoomCode,
                    hostName = host,
                    matchType = matchType
                ).getOrNull().orEmpty()
            }
            applyResult(
                repository.createRoom(
                    name = name,
                    region = region,
                    biomeId = biomeId,
                    mode = mode,
                    maxPlayers = maxPlayers,
                    isPrivate = isPrivate,
                    roomCode = safeRoomCode,
                    hostName = host,
                    matchType = matchType,
                    cloudRoomId = createdCloudId
                ),
                playSuccessSfx = true
            )
        }
    }

    fun deleteRoom(roomId: Int) {
        viewModelScope.launch { repository.deleteRoom(roomId) }
    }

    fun saveSettings(s: SettingsEntity) {
        viewModelScope.launch { repository.saveSettings(s) }
    }

    fun buyShark(sharkId: String, useGems: Boolean) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.buyShark(accId, sharkId, useGems)
            applyResult(res, playSuccessSfx = true)
            if (res is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    fun equipShark(sharkId: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.equipShark(accId, sharkId)
            applyResult(res, playSuccessSfx = false)
            if (res is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    fun upgradeShark(sharkId: String, stat: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.upgradeSharkStat(accId, sharkId, stat)
            applyResult(res, playSuccessSfx = true)
            if (res is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    fun buyCosmetic(item: ShopCosmetic, useGems: Boolean) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.buyCosmetic(accId, item, useGems)
            applyResult(res, playSuccessSfx = true)
            if (res is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    fun redeemCode(code: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val localRes = repository.redeemCode(accId, code)
            if (localRes is ActionResult.Error && localRes.message.contains("inexistente", ignoreCase = true)) {
                val repo = cloudRepository
                if (repo != null && !_firebaseUid.value.isNullOrBlank()) {
                    val cloudRes = repo.redeemOnlinePromoCode(code)
                    val cloudPromo = cloudRes.getOrNull()
                    if (cloudPromo != null) {
                        applyResult(repository.redeemCloudCodeReward(accId, cloudPromo), playSuccessSfx = true)
                        syncCurrentProfileToCloud()
                        return@launch
                    } else {
                        val errMsg = cloudRes.exceptionOrNull()?.message ?: localRes.message
                        _statusIsError.value = true
                        _statusMsg.value = errMsg
                        soundManager.playHit()
                        return@launch
                    }
                }
            }
            applyResult(localRes, playSuccessSfx = true)
            if (localRes is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            when (val res = repository.login(username, password)) {
                is ActionResult.Success -> {
                    _activeAccountId.value = res.accountId
                    _statusIsError.value = false
                    _statusMsg.value = res.message
                    soundManager.playCoin()
                    _currentScreen.value = AppScreen.MENU
                }
                is ActionResult.Error -> {
                    _statusIsError.value = true
                    _statusMsg.value = res.message
                }
            }
        }
    }

    fun register(username: String, displayName: String, password: String) {
        viewModelScope.launch {
            when (val res = repository.register(username, displayName, password)) {
                is ActionResult.Success -> {
                    _activeAccountId.value = res.accountId
                    _statusIsError.value = false
                    _statusMsg.value = res.message
                    soundManager.playLevelUp()
                    _currentScreen.value = AppScreen.MENU
                }
                is ActionResult.Error -> {
                    _statusIsError.value = true
                    _statusMsg.value = res.message
                }
            }
        }
    }

    fun updateDisplayName(newName: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.updateDisplayName(accId, newName)
            applyResult(res, playSuccessSfx = true)
            if (res is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    fun updateCountry(country: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.updateCountry(accId, country)
            applyResult(res, playSuccessSfx = true)
            if (res is ActionResult.Success) {
                val fresh = repository.findAccountById(accId)
                val repo = cloudRepository
                if (fresh != null && repo != null && !_firebaseUid.value.isNullOrBlank()) {
                    val region = com.example.data.GameCatalog.serverById(settings.value.activeServerId).name
                    repo.syncProfileAndLeaderboard(fresh, region)
                }
            }
        }
    }

    fun selectOrBuyRankTitle(titleId: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.selectOrBuyRankTitle(accId, titleId)
            applyResult(res, playSuccessSfx = res is ActionResult.Success)
            if (res is ActionResult.Success) {
                syncCurrentProfileToCloud()
            }
        }
    }

    fun createCode(
        code: String, type: String, value: Int, sharkId: String,
        maxUses: Int, duration: String, desc: String,
        onlineMode: Boolean = false
    ) {
        val actor = currentAccount.value?.let { it.displayName.ifBlank { it.username } } ?: "SharkDev"
        viewModelScope.launch {
            if (onlineMode) {
                val repo = cloudRepository
                if (repo == null || _firebaseUid.value.isNullOrBlank()) {
                    _statusIsError.value = true
                    _statusMsg.value = "Inicia sesión con Google (Creador) para modo Online o elige Offline."
                    soundManager.playHit()
                    return@launch
                }
                val cloudRes = repo.publishPromoCode(code, type, value, sharkId, maxUses, duration, desc, actor)
                cloudRes.onSuccess { cleanCode ->
                    repository.createPromoCode(actor, cleanCode, type, value, sharkId, maxUses, duration, desc)
                    _statusIsError.value = false
                    _statusMsg.value = "¡Código ONLINE $cleanCode creado en la nube!"
                    soundManager.playLevelUp()
                }.onFailure { err ->
                    _statusIsError.value = true
                    _statusMsg.value = err.message ?: "Error creando código online."
                    soundManager.playHit()
                }
            } else {
                val res = repository.createPromoCode(actor, code, type, value, sharkId, maxUses, duration, desc)
                applyResult(
                    when (res) {
                        is ActionResult.Success -> ActionResult.Success("Código OFFLINE ${code.trim()} guardado localmente.")
                        is ActionResult.Error -> res
                    },
                    playSuccessSfx = true
                )
            }
        }
    }

    fun deleteCode(code: String) {
        viewModelScope.launch { repository.deletePromoCode(code) }
    }

    fun staffAction(targetId: Int, action: String, amount: Int, reason: String) {
        val actor = currentAccount.value?.let { it.displayName.ifBlank { it.username } } ?: "SharkDev"
        viewModelScope.launch {
            applyResult(repository.staffAction(actor, targetId, action, amount, reason), true)
        }
    }

    fun creatorCloudAction(targetUid: String, action: String, amount: Int, reason: String) {
        val actor = currentAccount.value
        if (actor == null || !com.example.data.isOwnerRole(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo OWNER o CO-OWNER pueden ejecutar acciones de Creador."
            soundManager.playHit()
            return
        }
        val currencyActions = setOf("GIVE_MONEY", "TAKE_MONEY", "GIVE_GEMS", "TAKE_GEMS")
        if (action in currencyActions && !com.example.data.canGiveCurrency(actor.role, _coOwnerCurrencyAllowed.value)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: CO-OWNER necesita permiso del OWNER para dar o quitar oro/gemas."
            soundManager.playHit()
            return
        }
        val repo = cloudRepository
        if (repo == null || _firebaseUid.value.isNullOrBlank()) {
            _statusIsError.value = true
            _statusMsg.value = "Inicia sesión como Creador con Google para editar cuentas en la nube."
            soundManager.playHit()
            return
        }
        val finalReason = if (action in setOf("KICK", "SUSPEND", "BAN", "MUTE")) {
            val dur = if (action == "BAN") "PERMANENTE" else if (action == "SUSPEND") "24h" else if (action == "MUTE") "1h" else "EXPULSIÓN"
            val exp = System.currentTimeMillis() + com.example.data.SanctionRecord.durationToMs(dur)
            com.example.data.SanctionRecord(
                type = action,
                reason = reason.ifBlank { "Sanción de OWNER" },
                durationLabel = dur,
                actorName = actor.displayName.ifBlank { actor.username },
                actorRole = "OWNER",
                dateStr = com.example.data.SanctionRecord.nowDateStr(),
                expiresAtMs = if (action == "BAN" || action == "KICK") 0L else exp
            ).encode()
        } else reason

        viewModelScope.launch {
            val res = repo.creatorUpdateCloudPlayer(targetUid, action, amount, finalReason)
            res.onSuccess { msg ->
                _statusIsError.value = false
                _statusMsg.value = "Acción completada: $msg"
                android.util.Log.i("OwnerPanel", "SUCCESS cloud $action amt=$amount target=$targetUid")
                recordModLog(actor.displayName.ifBlank { actor.username }, "OWNER", action, targetUid.take(12), reason.ifBlank { "N/A" }, "-")
                soundManager.playCoin()
            }.onFailure { err ->
                _statusIsError.value = true
                _statusMsg.value = "Error: ${err.message ?: "No se pudo actualizar la cuenta en la nube."}"
                android.util.Log.e("OwnerPanel", "FAILED cloud $action target=$targetUid: ${err.message}")
                soundManager.playHit()
            }
        }
    }

    private fun recordModLog(actorName: String, actorRole: String, action: String, targetName: String, reason: String, duration: String) {
        val entry = com.example.data.ModHistoryRecord(
            id = java.util.UUID.randomUUID().toString(),
            actorName = actorName,
            actorRole = actorRole,
            action = action,
            targetName = targetName,
            reason = reason.take(120),
            duration = duration,
            timestamp = System.currentTimeMillis()
        )
        governancePrefs?.appendModHistory(entry)
        _modHistory.value = governancePrefs?.loadModHistory() ?: (_modHistory.value + entry)
    }

    fun executeModeratedAction(
        targetId: Int,
        cloudUid: String?,
        action: String,
        amount: Int,
        reason: String,
        durationLabel: String
    ) {
        val actor = currentAccount.value ?: return
        val actorName = actor.displayName.ifBlank { actor.username }
        val actorTier = com.example.data.staffTierOf(actor.role)
        val actorRoleLabel = com.example.data.roleDisplayLabel(actor.role)
        if (actorTier.level < com.example.data.StaffTier.HELPER.level) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Sin permisos de moderación."
            soundManager.playHit()
            return
        }

        // Strict target hierarchy check
        val targetAcc = allAccounts.value.find { it.id == targetId }
        val targetCloud = if (!cloudUid.isNullOrBlank()) cloudUsers.value.find { it.userId == cloudUid || it.id == cloudUid } else null
        val targetRole = targetCloud?.role ?: targetAcc?.role ?: "JUGADOR"
        val targetTier = com.example.data.staffTierOf(targetRole)
        val targetName = targetCloud?.displayName ?: targetAcc?.displayName ?: "Jugador"

        val currencyActions = setOf("GIVE_MONEY", "TAKE_MONEY", "GIVE_GEMS", "TAKE_GEMS")
        if (action in currencyActions && !com.example.data.canGiveCurrency(actor.role, _coOwnerCurrencyAllowed.value)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: $actorRoleLabel tiene PROHIBIDO dar o quitar oro y gemas."
            soundManager.playHit()
            return
        }
        val itemActions = setOf("GIVE_XP", "GIVE_SHARK", "GIVE_SKIN", "GIVE_TRAIL", "GIVE_LEVEL", "TAKE_LEVEL")
        if (action in itemActions && !com.example.data.canGiveXpOrItems(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: $actorRoleLabel no puede dar XP, tiburones, skins ni estelas."
            soundManager.playHit()
            return
        }
        if (action == "BAN" && !com.example.data.canBanPlayers(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: $actorRoleLabel no puede banear jugadores."
            soundManager.playHit()
            return
        }
        if (action == "UNBAN" && !com.example.data.canUnbanPlayers(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo ADMIN, CO-OWNER u OWNER pueden desbanear."
            soundManager.playHit()
            return
        }
        if (action == "MUTE" && !com.example.data.canMutePlayers(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: HELPER no puede silenciar jugadores."
            soundManager.playHit()
            return
        }
        if (action == "MUTE") {
            val durMs = com.example.data.SanctionRecord.durationToMs(durationLabel)
            if (actorTier == com.example.data.StaffTier.STAFF && durMs > 30 * 60_000L) {
                _statusIsError.value = true
                _statusMsg.value = "Error: STAFF / MOD solo puede silenciar hasta 30 min."
                soundManager.playHit()
                return
            }
            if (actorTier == com.example.data.StaffTier.SENIOR_STAFF && durMs > 60 * 60_000L) {
                _statusIsError.value = true
                _statusMsg.value = "Error: SENIOR STAFF solo puede silenciar hasta 1 hora."
                soundManager.playHit()
                return
            }
        }
        if (action == "KICK" && !com.example.data.canKickPlayers(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: HELPER no puede expulsar jugadores."
            soundManager.playHit()
            return
        }
        if (action in setOf("SET_ROLE", "GIVE_ADMIN", "GIVE_GM", "REMOVE_ADMIN", "REMOVE_ROLE") && !com.example.data.canManageRoles(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo OWNER o CO-OWNER pueden dar o quitar roles."
            soundManager.playHit()
            return
        }
        if (action == "TP" && !com.example.data.canTeleportPlayers(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: $actorRoleLabel no puede teletransportar."
            soundManager.playHit()
            return
        }
        if (action == "GOD_MODE" && !com.example.data.canUseGodMode(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Modo Dios reservado para HEAD GM, CO-OWNER y OWNER."
            soundManager.playHit()
            return
        }
        if (action in setOf("WARN", "MUTE", "KICK", "SUSPEND", "BAN", "FREEZE") &&
            actorTier != com.example.data.StaffTier.OWNER &&
            targetTier.level >= actorTier.level
        ) {
            _statusIsError.value = true
            _statusMsg.value = "Error: No puedes sancionar a un rango igual o superior ($targetRole)."
            soundManager.playHit()
            return
        }
        if (action == "KICK" && reason.trim().length < 3) {
            _statusIsError.value = true
            _statusMsg.value = "Error: El motivo es obligatorio para Kick."
            soundManager.playHit()
            return
        }
        if (action == "BAN" && actorTier < com.example.data.StaffTier.CO_OWNER && reason.trim().length < 10) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Ban requiere motivo de mínimo 10 caracteres."
            soundManager.playHit()
            return
        }
        if (action == "EVENT_REWARD") {
            val hasApproved = _gmEvents.value.any { it.status == "APROBADO" || it.status == "ACTIVO" }
            if (!hasApproved && actorTier < com.example.data.StaffTier.ADMIN) {
                _statusIsError.value = true
                _statusMsg.value = "Error: El evento debe estar aprobado por Admin/Owner."
                soundManager.playHit()
                return
            }
            if (amount <= 0 || amount > 500) {
                _statusIsError.value = true
                _statusMsg.value = "Error: Premio de evento debe ser entre 1 y 500 coins."
                soundManager.playHit()
                return
            }
        }

        // Utility/non-destructive actions (Spectate, TP, Freeze, Spawn, Revive, God Mode, Clear warn)
        if (action in setOf("SPAWN", "SPECTATE", "TP", "FREEZE", "REVIVE", "GOD_MODE", "CLEAR_SELF_WARN", "CLEAR_WARN")) {
            if (action == "GOD_MODE") {
                val curCfg = _staffConfig.value
                _staffConfig.value = curCfg.copy(godMode = !curCfg.godMode)
                recordModLog(actorName, actorRoleLabel, action, targetName, if (_staffConfig.value.godMode) "Modo Dios ACTIVADO" else "Modo Dios DESACTIVADO", durationLabel)
                _statusIsError.value = false
                _statusMsg.value = if (_staffConfig.value.godMode) "Modo Dios ACTIVADO" else "Modo Dios DESACTIVADO"
                soundManager.playLevelUp()
                return
            }
            recordModLog(actorName, actorRoleLabel, action, targetName, reason.ifBlank { "Acción moderación" }, durationLabel)
            _statusIsError.value = false
            _statusMsg.value = "Acción completada: $action → $targetName"
            soundManager.playClick()
            return
        }

        val cleanReason = reason.trim().ifBlank { "Incumplimiento de normas" }
        val expiresAt = if (action == "BAN" || action == "KICK" || action == "WARN") 0L
            else System.currentTimeMillis() + com.example.data.SanctionRecord.durationToMs(durationLabel)
        val encoded = com.example.data.SanctionRecord(
            type = action,
            reason = cleanReason,
            durationLabel = durationLabel,
            actorName = actorName,
            actorRole = actorRoleLabel,
            dateStr = com.example.data.SanctionRecord.nowDateStr(),
            expiresAtMs = expiresAt
        ).encode()

        val isSanctionAction = action in setOf("WARN", "MUTE", "KICK", "SUSPEND", "BAN")
        val payloadReason = if (isSanctionAction) encoded else cleanReason

        viewModelScope.launch {
            if (action == "EVENT_REWARD") {
                val res = repository.staffAction(actorName, targetId, "GIVE_MONEY", amount, "Premio evento aprobado")
                applyResult(res, playSuccessSfx = true)
            } else if (!cloudUid.isNullOrBlank() && cloudRepository != null && actorTier >= com.example.data.StaffTier.CO_OWNER) {
                val res = cloudRepository.creatorUpdateCloudPlayer(cloudUid, if (action == "WARN") "MUTE" else action, amount, payloadReason)
                res.onSuccess {
                    _statusIsError.value = false
                    _statusMsg.value = "Acción completada: $action → $targetName"
                    soundManager.playCoin()
                }.onFailure {
                    _statusIsError.value = true
                    _statusMsg.value = "Error: ${it.message}"
                    soundManager.playHit()
                }
            } else {
                val localAction = if (action == "WARN") "MUTE" else action
                val res = repository.staffAction(actorName, targetId, localAction, amount, payloadReason)
                applyResult(res, playSuccessSfx = false)
            }
            recordModLog(actorName, actorRoleLabel, action, targetName, cleanReason, durationLabel)
        }
    }

    fun proposeGmEvent(title: String, rewardCoins: Int, maxWinners: Int) {
        val actor = currentAccount.value ?: return
        val coins = rewardCoins.coerceIn(1, 500)
        val winners = maxWinners.coerceIn(1, 5)
        val ev = com.example.data.GmEventProposal(
            id = "EV-${System.currentTimeMillis()}",
            title = title.ifBlank { "Carrera" },
            rewardCoins = coins,
            maxWinners = winners,
            createdBy = actor.displayName.ifBlank { actor.username },
            status = if (com.example.data.canCreateEvents(actor.role)) "APROBADO" else "PENDIENTE",
            createdAt = System.currentTimeMillis()
        )
        val updated = listOf(ev) + _gmEvents.value
        governancePrefs?.saveEvents(updated)
        _gmEvents.value = updated
        recordModLog(ev.createdBy, com.example.data.roleDisplayLabel(actor.role), "PROPONER_EVENTO", ev.title, "$coins coins / $winners gan.", "EVENTO")
        _statusIsError.value = false
        _statusMsg.value = "Evento '${ev.title}' enviado (${ev.status})."
        soundManager.playClick()
    }

    fun approveOrRejectEvent(eventId: String, approve: Boolean) {
        val actor = currentAccount.value ?: return
        if (!com.example.data.isAdminOrHigher(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo Admin, Co-Owner u Owner pueden aprobar eventos."
            soundManager.playHit()
            return
        }
        val updated = _gmEvents.value.map {
            if (it.id == eventId) it.copy(status = if (approve) "APROBADO" else "RECHAZADO") else it
        }
        governancePrefs?.saveEvents(updated)
        _gmEvents.value = updated
        recordModLog(actor.displayName.ifBlank { actor.username }, com.example.data.roleDisplayLabel(actor.role), if (approve) "APROBAR_EVENTO" else "RECHAZAR_EVENTO", eventId, "Revisión de evento", "-")
        _statusIsError.value = false
        _statusMsg.value = if (approve) "Evento aprobado." else "Evento rechazado."
        soundManager.playCoin()
    }

    fun clearModHistory() {
        val actor = currentAccount.value ?: return
        if (!com.example.data.isOwnerRole(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo OWNER puede borrar el historial."
            soundManager.playHit()
            return
        }
        governancePrefs?.clearModHistory()
        _modHistory.value = emptyList()
        _statusIsError.value = false
        _statusMsg.value = "Historial borrado."
        soundManager.playClick()
    }

    fun purchaseCurrencyPack(pack: com.example.data.CurrencyPackage, method: com.example.data.PaymentMethod) {
        val acc = currentAccount.value ?: return
        val prefs = governancePrefs
        val spentToday = prefs?.spentTodayUsd(acc.id) ?: 0.0
        if (spentToday + pack.priceUsd > com.example.data.DAILY_SPEND_LIMIT_USD) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Límite diario de \$100 sin verificación alcanzado."
            soundManager.playHit()
            return
        }
        val isFirst = !(prefs?.hasUsedFirstPurchase(acc.id) ?: false)
        val promoActive = prefs?.isGemPromoActive() ?: false
        val bonusX2 = if (isFirst) pack.amount else 0
        val bonusPromo = if (pack.kind == com.example.data.CurrencyPackKind.GEMS && promoActive) (pack.amount * 50) / 100 else 0
        val totalDelivery = pack.amount + bonusX2 + bonusPromo
        val txId = prefs?.newTransactionId() ?: "TXN-${System.currentTimeMillis()}"
        if (_purchases.value.any { it.txId == txId }) {
            _statusIsError.value = true
            _statusMsg.value = "Error anti-fraude: Transacción duplicada detectada."
            return
        }
        val bonusNotes = buildList {
            if (isFirst) add("x2 1ra Compra")
            if (bonusPromo > 0) add("+50% Oferta 24h")
            pack.bonusLabel?.let { add(it) }
        }.joinToString(", ")

        viewModelScope.launch {
            val res = repository.creditStorePurchase(
                accountId = acc.id,
                kind = pack.kind,
                amount = totalDelivery,
                grantsVipBadge = pack.grantsVipBadge,
                grantsExclusiveSharkId = pack.grantsExclusiveSharkId
            )
            if (res is ActionResult.Success) {
                if (isFirst) prefs?.markFirstPurchaseDone(acc.id)
                val record = com.example.data.StorePurchaseRecord(
                    txId = txId,
                    accountId = acc.id,
                    buyerName = acc.displayName.ifBlank { acc.username },
                    packId = pack.id,
                    kind = pack.kind,
                    baseAmount = pack.amount,
                    deliveredAmount = totalDelivery,
                    priceUsd = pack.priceUsd,
                    methodLabel = method.label,
                    bonusNotes = bonusNotes,
                    status = "COMPLETED",
                    timestamp = System.currentTimeMillis()
                )
                val updated = listOf(record) + _purchases.value
                prefs?.savePurchases(updated)
                _purchases.value = updated
                _statusIsError.value = false
                _statusMsg.value = "¡Compra exitosa! Recibiste ${com.example.ui.components.formatNumber(totalDelivery)} ${if (pack.kind == com.example.data.CurrencyPackKind.GEMS) "Gemas" else "Coins"} ($txId)"
                soundManager.playLevelUp()
                syncCurrentProfileToCloud()
            } else if (res is ActionResult.Error) {
                _statusIsError.value = true
                _statusMsg.value = res.message
                soundManager.playHit()
            }
        }
    }

    fun refundPurchase(txId: String) {
        val actor = currentAccount.value ?: return
        if (!com.example.data.isOwnerRole(actor.role)) {
            _statusIsError.value = true
            _statusMsg.value = "Error: Solo OWNER puede reembolsar compras."
            return
        }
        val rec = _purchases.value.find { it.txId == txId && it.status == "COMPLETED" } ?: return
        viewModelScope.launch {
            repository.clawbackStoreRefund(rec.accountId, rec.kind, rec.deliveredAmount)
            val updated = _purchases.value.map { if (it.txId == txId) it.copy(status = "REFUNDED") else it }
            governancePrefs?.savePurchases(updated)
            _purchases.value = updated
            recordModLog(actor.displayName.ifBlank { actor.username }, "OWNER", "REFUND", rec.buyerName, "Reversión $txId (-${rec.deliveredAmount})", "-")
            _statusIsError.value = false
            _statusMsg.value = "Reembolso completado: $txId (monedas retiradas)."
            syncCurrentProfileToCloud()
        }
    }

    fun sendChat(channel: String, text: String, isBroadcast: Boolean) {
        val acc = currentAccount.value ?: return
        val srv = settings.value.activeServerId
        val sender = acc.displayName.ifBlank { acc.username }
        viewModelScope.launch {
            repository.sendChat(channel, srv, sender, acc.role, text, isBroadcast)
            if (channel == "GLOBAL" && !_firebaseUid.value.isNullOrBlank() && cloudRepository != null) {
                cloudRepository.sendGlobalMessage(srv, sender, acc.customTag, text, isBroadcast)
            }
        }
    }

    fun broadcastGlobal(text: String) {
        val acc = currentAccount.value ?: return
        val srv = settings.value.activeServerId
        val sender = acc.displayName.ifBlank { acc.username }
        viewModelScope.launch {
            repository.sendChat("GLOBAL", srv, sender, acc.role, text, isBroadcast = true)
            repository.sendChat("STAFF", srv, sender, acc.role, "[GLOBAL] $text", isBroadcast = true)
            if (!_firebaseUid.value.isNullOrBlank() && cloudRepository != null) {
                cloudRepository.sendGlobalMessage(srv, sender, acc.customTag, text, broadcast = true)
            }
            _statusIsError.value = false
            _statusMsg.value = "Anuncio enviado a todos los servidores."
        }
    }

    fun submitReport(target: String, category: String, desc: String) {
        val acc = currentAccount.value ?: return
        viewModelScope.launch {
            repository.submitReport(acc.username, target, category, desc)
        }
    }

    fun resolveReport(id: Int) {
        viewModelScope.launch {
            repository.resolveReport(id)
            _statusMsg.value = "Reporte marcado como resuelto."
        }
    }

    fun unlockOrSelectMutation(mutationId: String, useGems: Boolean = false) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.unlockOrSelectMutation(accId, mutationId, useGems)
            applyResult(res, playSuccessSfx = res is ActionResult.Success)
            if (res is ActionResult.Success) syncCurrentProfileToCloud()
        }
    }

    fun claimAncientMegalodon() {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.claimAncientMegalodon(accId)
            applyResult(res, playSuccessSfx = res is ActionResult.Success)
            if (res is ActionResult.Success) {
                soundManager.playLevelUp()
                syncCurrentProfileToCloud()
            }
        }
    }

    fun claimMissionShark(sharkId: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            val res = repository.claimMissionShark(accId, sharkId)
            applyResult(res, playSuccessSfx = res is ActionResult.Success)
            if (res is ActionResult.Success) {
                soundManager.playLevelUp()
                syncCurrentProfileToCloud()
            }
        }
    }

    fun finishMatch(
        coins: Int, gems: Int, xp: Int, kills: Int, bossKills: Int,
        mmrDelta: Int, won: Boolean, consumed: List<String>,
        barrelsBroken: Int = 0, cavesLooted: Int = 0, newDiscoveries: Set<String> = emptySet()
    ) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            repository.awardMatchRewards(
                accId, coins, gems, xp, kills, bossKills, mmrDelta, won, consumed,
                barrelsBroken = barrelsBroken,
                cavesLooted = cavesLooted,
                newDiscoveries = newDiscoveries
            )
            syncCurrentProfileToCloud()
        }
    }

    private fun applyResult(result: ActionResult, playSuccessSfx: Boolean) {
        when (result) {
            is ActionResult.Success -> {
                _statusIsError.value = false
                _statusMsg.value = result.message
                if (playSuccessSfx) soundManager.playCoin() else soundManager.playClick()
            }
            is ActionResult.Error -> {
                _statusIsError.value = true
                _statusMsg.value = result.message
                soundManager.playHit()
            }
        }
    }

    // ===== CLAN & CLAN WAR SYSTEM =====
    private val _myClan = MutableStateFlow(clanStore?.loadMyClan())
    val myClan: StateFlow<com.example.data.ClanInfo?> = _myClan.asStateFlow()

    private val _localClanDirectory = MutableStateFlow(clanStore?.loadClanDirectory() ?: emptyList())

    val cloudClans: StateFlow<List<com.example.firebase.CloudClan>> = _firebaseUid
        .flatMapLatest { uid ->
            val repo = cloudRepository
            if (uid.isNullOrBlank() || repo == null) flowOf(emptyList())
            else repo.observePublicClans()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchableClans: StateFlow<List<com.example.data.ClanInfo>> = combine(
        _localClanDirectory,
        cloudClans
    ) { localList, cloudList ->
        val localById = localList.associateBy { it.id }
        val mergedCloud = cloudList.map { cc ->
            val local = localById[cc.clanId.ifBlank { cc.id }]
            com.example.data.ClanInfo(
                id = cc.clanId.ifBlank { cc.id },
                name = cc.name.ifBlank { local?.name ?: "Clan" },
                tag = cc.tag.ifBlank { local?.tag ?: "CLN" },
                description = cc.description.ifBlank { local?.description ?: "Unidos por el mar." },
                emblem = com.example.data.ClanEmblem.fromId(cc.emblem),
                themeId = cc.themeId.ifBlank { local?.themeId ?: "electric_blue" },
                level = cc.level.toInt().coerceAtLeast(1),
                maxMembers = cc.maxMembers.toInt().coerceIn(2, 50),
                leaderName = cc.leaderName.ifBlank { local?.leaderName ?: "Líder" },
                createdDate = cc.createdDate.ifBlank { local?.createdDate ?: com.example.data.todayClanDate() },
                rankingPoints = cc.rankingPoints.toInt(),
                warsWon = cc.warsWon.toInt(),
                warsLost = cc.warsLost.toInt(),
                members = local?.members?.takeIf { it.isNotEmpty() } ?: List(cc.memberCount.toInt().coerceAtLeast(1)) { idx ->
                    com.example.data.ClanMember(
                        id = if (idx == 0) "leader_${cc.id}" else "member_${cc.id}_$idx",
                        name = if (idx == 0) cc.leaderName.ifBlank { "Líder" } else "Miembro ${idx + 1}",
                        role = if (idx == 0) com.example.data.ClanRole.LEADER else com.example.data.ClanRole.MEMBER,
                        isOnline = idx == 0
                    )
                },
                bannerUri = local?.bannerUri.orEmpty(),
                photoUri = local?.photoUri.orEmpty(),
                bannerBase64 = cc.bannerBase64.ifBlank { local?.bannerBase64.orEmpty() },
                photoBase64 = cc.photoBase64.ifBlank { local?.photoBase64.orEmpty() }
            )
        }
        val cloudIds = mergedCloud.map { it.id }.toSet()
        mergedCloud + localList.filterNot { it.id in cloudIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _localClanDirectory.value)

    private fun encodeClanImageBase64(localPath: String, maxW: Int, maxH: Int, maxRawBytes: Int): String {
        if (localPath.isBlank()) return ""
        return runCatching {
            val file = java.io.File(localPath)
            if (!file.exists()) return ""
            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return ""
            var sample = 1
            while (bounds.outWidth / sample > maxW * 2 || bounds.outHeight / sample > maxH * 2) sample *= 2
            val raw = android.graphics.BitmapFactory.decodeFile(
                file.absolutePath,
                android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return ""
            val ratio = minOf(maxW.toFloat() / raw.width, maxH.toFloat() / raw.height, 1f)
            val scaled = if (ratio < 1f) {
                android.graphics.Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * ratio).toInt().coerceAtLeast(1),
                    (raw.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else raw
            var quality = 86
            var result: ByteArray? = null
            while (quality >= 52) {
                val out = java.io.ByteArrayOutputStream()
                scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, out)
                val bytes = out.toByteArray()
                if (bytes.size <= maxRawBytes) {
                    result = bytes
                    break
                }
                quality -= 8
            }
            if (scaled !== raw) scaled.recycle()
            raw.recycle()
            result?.let { android.util.Base64.encodeToString(it, android.util.Base64.NO_WRAP) }.orEmpty()
        }.getOrDefault("")
    }

    private val _clanRequests = MutableStateFlow(
        clanStore?.loadRequests() ?: com.example.data.buildDefaultJoinRequests()
    )
    val clanRequests: StateFlow<List<com.example.data.ClanJoinRequest>> = _clanRequests.asStateFlow()

    private val _clanRooms = MutableStateFlow(clanStore?.loadRooms() ?: emptyList())
    val clanRooms: StateFlow<List<com.example.data.ClanRoomConfig>> = _clanRooms.asStateFlow()

    private val _activeClanWar = MutableStateFlow<com.example.data.ClanWarState?>(null)
    val activeClanWar: StateFlow<com.example.data.ClanWarState?> = _activeClanWar.asStateFlow()

    private val _clanWarResult = MutableStateFlow<com.example.data.ClanWarResult?>(null)
    val clanWarResult: StateFlow<com.example.data.ClanWarResult?> = _clanWarResult.asStateFlow()

    private val _incomingWarChallenges = MutableStateFlow<List<com.example.data.ClanWarChallenge>>(emptyList())
    val incomingWarChallenges: StateFlow<List<com.example.data.ClanWarChallenge>> = _incomingWarChallenges.asStateFlow()

    private val _challengeSentNotice = MutableStateFlow<String?>(null)
    val challengeSentNotice: StateFlow<String?> = _challengeSentNotice.asStateFlow()

    private fun ensureClan(): com.example.data.ClanInfo {
        val existing = _myClan.value
        if (existing != null) return existing
        val leader = currentAccount.value?.displayName?.ifBlank { currentAccount.value?.username } ?: "Jugador"
        val created = com.example.data.ClanInfo(
            id = "clan_${System.currentTimeMillis()}",
            name = "LosShark",
            tag = "LSHK",
            description = "Unidos por el mar, fuertes en la batalla.",
            emblem = com.example.data.ClanEmblem.CROWN,
            themeId = "electric_blue",
            level = 1,
            xp = 0,
            xpToNext = 1000,
            maxMembers = 20,
            leaderName = leader,
            createdDate = com.example.data.todayClanDate(),
            rankingPoints = 1200,
            members = com.example.data.buildSeededClanMembers(leader)
        )
        _myClan.value = created
        clanStore?.saveMyClan(created)
        return created
    }

    /**
     * Broadcasts a Clan War challenge to ALL clans ("@clan Quiere luchar contigo. Acepta / rechaza").
     * Uses real global chat + Firestore sync when online so real rival clans receive it instantly.
     */
    fun sendClanWarChallenge() {
        val my = ensureClan()
        val warSettings = clanStore?.loadWarSettings() ?: com.example.data.ClanWarSettings()
        val payloadText = "@${my.name} Quiere luchar contigo. Acepta / rechaza"
        val encoded = "⚔CLANWAR|${my.id}|${my.name}|${my.tag}|${my.emblem.id}|${my.themeId}|${my.leaderName}|${warSettings.targetWins}|${warSettings.matchTimeSec}|${warSettings.mapBiomeId}"

        // Post readable + structured challenge to Global Chat (syncs via Firestore across devices!)
        sendChat("GLOBAL", "$payloadText\n[$encoded]", isBroadcast = true)

        // Add local challenge preview so sender sees confirmation & rival clans see it immediately
        _challengeSentNotice.value = "Solicitud enviada a todos los clanes: @${my.name} quiere luchar"
        _statusIsError.value = false
        _statusMsg.value = "Solicitud de GUERRA VS enviada a todos los clanes."

        // Open Clan War Waiting Room (zero bots — waiting for real rival clan to accept!)
        openClanWarLobby(overrideSettings = warSettings)
        soundManager.playLevelUp()
    }

    fun ingestIncomingWarChallengeFromChat(text: String) {
        val marker = "[⚔CLANWAR|"
        val idx = text.indexOf(marker)
        if (idx < 0) return
        val endIdx = text.indexOf("]", idx)
        if (endIdx < 0) return
        val parts = text.substring(idx + marker.length, endIdx).split("|")
        if (parts.size < 9) return
        val fromClanId = parts[0]
        if (_myClan.value?.id == fromClanId) return // ignore own challenge
        val challenge = com.example.data.ClanWarChallenge(
            id = "chal_$fromClanId",
            fromClanId = fromClanId,
            fromClanName = parts[1],
            fromClanTag = parts[2],
            fromEmblemId = parts[3],
            fromThemeId = parts[4],
            fromLeaderName = parts[5],
            targetWins = parts[6].toIntOrNull() ?: 6,
            matchTimeSec = parts[7].toIntOrNull() ?: 120,
            mapBiomeId = parts[8]
        )
        val cur = _incomingWarChallenges.value
        if (cur.none { it.id == challenge.id }) {
            _incomingWarChallenges.value = listOf(challenge) + cur.take(9)
        }
    }

    fun acceptClanWarChallenge(challenge: com.example.data.ClanWarChallenge) {
        _incomingWarChallenges.value = _incomingWarChallenges.value.filterNot { it.id == challenge.id }
        val rivalClan = com.example.data.buildWaitingRivalClan(
            name = challenge.fromClanName,
            tag = challenge.fromClanTag,
            emblem = com.example.data.ClanEmblem.fromId(challenge.fromEmblemId),
            themeId = challenge.fromThemeId,
            leaderName = challenge.fromLeaderName
        ).copy(
            members = listOf(
                com.example.data.ClanMember(
                    id = "rival_leader_${challenge.fromClanId}",
                    name = challenge.fromLeaderName,
                    role = com.example.data.ClanRole.LEADER,
                    isOnline = true,
                    level = 1,
                    trophies = 1200
                )
            )
        )
        val settings = (clanStore?.loadWarSettings() ?: com.example.data.ClanWarSettings()).copy(
            targetWins = challenge.targetWins,
            matchTimeSec = challenge.matchTimeSec,
            mapBiomeId = challenge.mapBiomeId
        )
        clanStore?.saveWarSettings(settings)
        openClanWarLobby(overrideSettings = settings, overrideRival = rivalClan)
        _statusIsError.value = false
        _statusMsg.value = "¡Aceptaste el reto de @${challenge.fromClanName}! Esperando miembros en la sala..."
        soundManager.playLevelUp()
    }

    fun rejectClanWarChallenge(challengeId: String) {
        _incomingWarChallenges.value = _incomingWarChallenges.value.filterNot { it.id == challengeId }
        _statusIsError.value = false
        _statusMsg.value = "Solicitud de batalla rechazada."
        soundManager.playClick()
    }

    fun clearChallengeNotice() {
        _challengeSentNotice.value = null
    }

    val profilePhotoUri: StateFlow<String> = _activeAccountId
        .map { accId -> if (accId != null) clanStore?.loadProfilePhotoUri(accId).orEmpty() else "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _profilePhotoOverride = MutableStateFlow<String?>(null)
    val effectiveProfilePhotoUri: StateFlow<String> = combine(profilePhotoUri, _profilePhotoOverride) { stored, override ->
        override ?: stored
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun saveCustomProfilePhoto(localPath: String) {
        val accId = _activeAccountId.value ?: return
        viewModelScope.launch {
            if (localPath.isBlank()) {
                clanStore?.saveProfilePhotoUri(accId, "")
                _profilePhotoOverride.value = ""
                _statusIsError.value = false
                _statusMsg.value = "Foto de perfil restablecida."
                soundManager.playClick()
                return@launch
            }
            val res = repository.unlockProfileMediaForPhoto(accId)
            applyResult(res, playSuccessSfx = res is ActionResult.Success)
            if (res is ActionResult.Success) {
                clanStore?.saveProfilePhotoUri(accId, localPath)
                _profilePhotoOverride.value = localPath
                syncCurrentProfileToCloud()
            }
        }
    }

    fun createClan(
        name: String,
        desc: String,
        emblem: com.example.data.ClanEmblem,
        themeId: String,
        bannerUri: String = "",
        photoUri: String = ""
    ) {
        val leader = currentAccount.value?.displayName?.ifBlank { currentAccount.value?.username } ?: "HardStyLe"
        val cleanName = name.trim().ifBlank { "LosShark" }.take(20)
        val tag = cleanName.uppercase().filter { it.isLetterOrDigit() }.take(4).ifBlank { "SHRK" }
        val clan = com.example.data.ClanInfo(
            id = "clan_${System.currentTimeMillis()}",
            name = cleanName,
            tag = tag,
            description = desc.trim().ifBlank { "Unidos por el mar, fuertes en la batalla." }.take(80),
            emblem = emblem,
            themeId = themeId,
            level = 1,
            xp = 150,
            xpToNext = 1000,
            maxMembers = 20,
            leaderName = leader,
            createdDate = com.example.data.todayClanDate(),
            rankingPoints = 1200,
            members = com.example.data.buildSeededClanMembers(leader),
            bannerUri = bannerUri,
            photoUri = photoUri
        )
        _myClan.value = clan
        clanStore?.saveMyClan(clan)
        _localClanDirectory.value = clanStore?.loadClanDirectory() ?: listOf(clan)
        cloudRepository?.let { repo ->
            if (!_firebaseUid.value.isNullOrBlank()) {
                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    val b64Banner = encodeClanImageBase64(bannerUri, 960, 420, 340_000)
                    val b64Photo = encodeClanImageBase64(photoUri, 320, 320, 120_000)
                    repo.upsertCloudClan(clan, b64Banner, b64Photo)
                }
            }
        }
        _statusIsError.value = false
        _statusMsg.value = "¡Clan \"$cleanName\" creado con éxito!"
        soundManager.playLevelUp()
    }

    fun joinClan(clan: com.example.data.ClanInfo) {
        val acc = currentAccount.value
        val playerName = acc?.displayName?.ifBlank { acc.username } ?: "Jugador"
        val existingMember = clan.members.any { it.name.equals(playerName, ignoreCase = true) }
        if (clan.members.size >= clan.maxMembers && !existingMember) {
            _statusIsError.value = true
            _statusMsg.value = "Este clan está lleno (${clan.members.size}/${clan.maxMembers})."
            soundManager.playHit()
            return
        }
        val newMember = com.example.data.ClanMember(
            id = "m_${_firebaseUid.value ?: System.currentTimeMillis()}",
            name = playerName,
            role = com.example.data.ClanRole.MEMBER,
            isOnline = true,
            level = acc?.level ?: 1,
            trophies = acc?.rankedMmr ?: 0,
            killsTotal = acc?.kills ?: 0
        )
        val updatedMembers = if (existingMember) clan.members else (clan.members + newMember)
        val joined = clan.copy(members = updatedMembers)
        _myClan.value = joined
        clanStore?.saveMyClan(joined)
        _localClanDirectory.value = clanStore?.loadClanDirectory() ?: listOf(joined)
        cloudRepository?.let { repo ->
            if (!_firebaseUid.value.isNullOrBlank()) {
                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    repo.joinCloudClan(clan.id)
                }
            }
        }
        _statusIsError.value = false
        _statusMsg.value = "¡Te uniste al clan \"${clan.name}\"!"
        soundManager.playLevelUp()
    }

    fun updateClan(
        name: String,
        desc: String,
        emblem: com.example.data.ClanEmblem,
        themeId: String,
        bannerUri: String = _myClan.value?.bannerUri.orEmpty(),
        photoUri: String = _myClan.value?.photoUri.orEmpty()
    ) {
        val current = _myClan.value ?: return
        val cleanName = name.trim().ifBlank { current.name }.take(20)
        val tag = cleanName.uppercase().filter { it.isLetterOrDigit() }.take(4).ifBlank { current.tag }
        val updated = current.copy(
            name = cleanName,
            tag = tag,
            description = desc.trim().ifBlank { current.description }.take(80),
            emblem = emblem,
            themeId = themeId,
            bannerUri = bannerUri,
            photoUri = photoUri
        )
        _myClan.value = updated
        clanStore?.saveMyClan(updated)
        _localClanDirectory.value = clanStore?.loadClanDirectory() ?: listOf(updated)
        _activeClanWar.value = _activeClanWar.value?.copy(clanA = updated)
        cloudRepository?.let { repo ->
            if (!_firebaseUid.value.isNullOrBlank()) {
                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    val b64Banner = encodeClanImageBase64(bannerUri, 960, 420, 340_000)
                    val b64Photo = encodeClanImageBase64(photoUri, 320, 320, 120_000)
                    repo.upsertCloudClan(updated, b64Banner, b64Photo)
                }
            }
        }
        _statusIsError.value = false
        _statusMsg.value = "Ajustes del clan guardados."
        soundManager.playClick()
    }

    fun updateClanMedia(bannerUri: String? = null, photoUri: String? = null) {
        val current = _myClan.value ?: return
        val nextBanner = bannerUri ?: current.bannerUri
        val nextPhoto = photoUri ?: current.photoUri
        val updated = current.copy(
            bannerUri = nextBanner,
            photoUri = nextPhoto
        )
        _myClan.value = updated
        clanStore?.saveMyClan(updated)
        _localClanDirectory.value = clanStore?.loadClanDirectory() ?: listOf(updated)
        _activeClanWar.value = _activeClanWar.value?.copy(clanA = updated)
        cloudRepository?.let { repo ->
            if (!_firebaseUid.value.isNullOrBlank()) {
                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    val b64Banner = if (bannerUri != null) encodeClanImageBase64(nextBanner, 960, 420, 340_000) else ""
                    val b64Photo = if (photoUri != null) encodeClanImageBase64(nextPhoto, 320, 320, 120_000) else ""
                    repo.upsertCloudClan(updated, b64Banner, b64Photo)
                }
            }
        }
        _statusIsError.value = false
        _statusMsg.value = "¡Imagen del clan actualizada gratis!"
        soundManager.playCoin()
    }

    fun inviteClanMember(playerName: String) {
        val current = _myClan.value ?: return
        val clean = playerName.trim().take(20)
        if (clean.isBlank()) return
        if (current.members.size >= current.maxMembers) {
            _statusIsError.value = true
            _statusMsg.value = "El clan ya está lleno (${current.maxMembers}/${current.maxMembers})."
            soundManager.playHit()
            return
        }
        val exists = current.members.any { it.name.equals(clean, ignoreCase = true) }
        if (exists) {
            _statusIsError.value = false
            _statusMsg.value = "$clean ya pertenece al clan."
            return
        }
        val newMember = com.example.data.ClanMember(
            id = "cm_${System.currentTimeMillis()}",
            name = clean,
            role = com.example.data.ClanRole.MEMBER,
            isOnline = true,
            level = (12..45).random(),
            trophies = (1100..2600).random()
        )
        val updated = current.copy(members = current.members + newMember)
        _myClan.value = updated
        clanStore?.saveMyClan(updated)
        _activeClanWar.value = _activeClanWar.value?.copy(clanA = updated)
        _statusIsError.value = false
        _statusMsg.value = "¡$clean se unió al clan!"
        soundManager.playCoin()
    }

    fun changeClanMemberRole(memberId: String, newRole: com.example.data.ClanRole) {
        val current = _myClan.value ?: return
        val updatedMembers = current.members.map {
            if (it.id == memberId && it.role != com.example.data.ClanRole.LEADER) it.copy(role = newRole) else it
        }
        val updated = current.copy(members = updatedMembers)
        _myClan.value = updated
        clanStore?.saveMyClan(updated)
        _activeClanWar.value = _activeClanWar.value?.copy(clanA = updated)
        _statusIsError.value = false
        _statusMsg.value = "Rol actualizado a ${newRole.labelEs}."
        soundManager.playClick()
    }

    fun kickClanMember(memberId: String) {
        val current = _myClan.value ?: return
        val victim = current.members.firstOrNull { it.id == memberId } ?: return
        if (victim.role == com.example.data.ClanRole.LEADER) return
        val updated = current.copy(members = current.members.filterNot { it.id == memberId })
        _myClan.value = updated
        clanStore?.saveMyClan(updated)
        _activeClanWar.value = _activeClanWar.value?.copy(clanA = updated)
        _statusIsError.value = false
        _statusMsg.value = "${victim.name} fue expulsado del clan."
        soundManager.playHit()
    }

    fun respondClanRequest(reqId: String, accept: Boolean) {
        val req = _clanRequests.value.firstOrNull { it.id == reqId } ?: return
        val remaining = _clanRequests.value.filterNot { it.id == reqId }
        _clanRequests.value = remaining
        clanStore?.saveRequests(remaining)
        if (accept) {
            val current = _myClan.value
            if (current != null && current.members.size < current.maxMembers) {
                val added = com.example.data.ClanMember(
                    id = "cm_${System.currentTimeMillis()}",
                    name = req.playerName,
                    role = com.example.data.ClanRole.MEMBER,
                    isOnline = true,
                    level = req.level,
                    trophies = 1200 + req.level * 30
                )
                val updated = current.copy(members = current.members + added)
                _myClan.value = updated
                clanStore?.saveMyClan(updated)
                _activeClanWar.value = _activeClanWar.value?.copy(clanA = updated)
            }
            _statusIsError.value = false
            _statusMsg.value = "${req.playerName} aceptado en el clan."
            soundManager.playCoin()
        } else {
            _statusIsError.value = false
            _statusMsg.value = "Solicitud de ${req.playerName} rechazada."
            soundManager.playClick()
        }
    }

    fun respondAllClanRequests(accept: Boolean) {
        val pending = _clanRequests.value
        if (pending.isEmpty()) return
        _clanRequests.value = emptyList()
        clanStore?.saveRequests(emptyList())
        if (accept) {
            val current = _myClan.value
            if (current != null) {
                val free = (current.maxMembers - current.members.size).coerceAtLeast(0)
                val added = pending.take(free).mapIndexed { i, r ->
                    com.example.data.ClanMember(
                        id = "cm_${System.currentTimeMillis()}_$i",
                        name = r.playerName,
                        role = com.example.data.ClanRole.MEMBER,
                        isOnline = true,
                        level = r.level,
                        trophies = 1200 + r.level * 30
                    )
                }
                val updated = current.copy(members = current.members + added)
                _myClan.value = updated
                clanStore?.saveMyClan(updated)
                _activeClanWar.value = _activeClanWar.value?.copy(clanA = updated)
            }
            _statusIsError.value = false
            _statusMsg.value = "¡Todas las solicitudes fueron aceptadas!"
            soundManager.playCoin()
        } else {
            _statusIsError.value = false
            _statusMsg.value = "Todas las solicitudes fueron rechazadas."
            soundManager.playClick()
        }
    }

    fun createClanRoom(room: com.example.data.ClanRoomConfig) {
        val list = listOf(room) + _clanRooms.value.take(14)
        _clanRooms.value = list
        clanStore?.saveRooms(list)
        _statusIsError.value = false
        _statusMsg.value = "¡Sala de Clan \"${room.name}\" creada (${room.privacy.labelEs})!"
        soundManager.playLevelUp()
        // Automatically launch into Clan War VS lobby pre-configured with this room's mode
        val settings = (clanStore?.loadWarSettings() ?: com.example.data.ClanWarSettings()).copy(
            mode = room.mode,
            mapBiomeId = room.biomeId,
            password = room.password
        )
        clanStore?.saveWarSettings(settings)
        openClanWarLobby(overrideSettings = settings)
    }

    fun openClanWarLobby(
        overrideSettings: com.example.data.ClanWarSettings? = null,
        overrideRival: com.example.data.ClanInfo? = null
    ) {
        val clanA = ensureClan()
        val existing = _activeClanWar.value
        val clanB = overrideRival ?: existing?.clanB ?: com.example.data.buildWaitingRivalClan()
        val settings = overrideSettings ?: clanStore?.loadWarSettings() ?: com.example.data.ClanWarSettings()
        _activeClanWar.value = com.example.data.ClanWarState(
            clanA = clanA,
            clanB = clanB,
            scoreA = existing?.scoreA ?: 0,
            scoreB = existing?.scoreB ?: 0,
            roundNumber = existing?.roundNumber ?: 1,
            settings = settings,
            liveMatchKillsA = 0,
            liveMatchKillsB = 0,
            chatMessages = existing?.chatMessages ?: emptyList(),
            isActiveMatch = false
        )
        _clanWarResult.value = null
        _currentScreen.value = AppScreen.CLAN_WAR
        soundManager.playClick()
    }

    fun updateClanWarSettings(settings: com.example.data.ClanWarSettings) {
        clanStore?.saveWarSettings(settings)
        _activeClanWar.value = _activeClanWar.value?.copy(settings = settings)
        _statusIsError.value = false
        _statusMsg.value = "Configuración guardada: ${settings.targetWins} victorias."
        soundManager.playClick()
    }

    fun sendClanWarChat(text: String) {
        val war = _activeClanWar.value ?: return
        val sender = currentAccount.value?.displayName?.ifBlank { currentAccount.value?.username } ?: war.clanA.leaderName
        val msg = com.example.data.ClanWarChatMessage(
            id = "cwc_${System.currentTimeMillis()}",
            sender = sender,
            role = com.example.data.ClanRole.LEADER,
            text = text.trim()
        )
        _activeClanWar.value = war.copy(chatMessages = (war.chatMessages + msg).takeLast(40))
        soundManager.playClick()
    }

    fun startClanWarMatch() {
        val war = _activeClanWar.value ?: return
        _clanWarResult.value = null
        _activeClanWar.value = war.copy(
            liveMatchKillsA = 0,
            liveMatchKillsB = 0,
            isActiveMatch = true
        )
        _selectedMode.value = GameMode.MULTIPLAYER
        _selectedBiomeId.value = war.settings.mapBiomeId
        _activeRoom.value = null
        _currentScreen.value = AppScreen.GAME
        soundManager.playLevelUp()
    }

    fun updateClanWarLiveKills(killsA: Int, killsB: Int) {
        val war = _activeClanWar.value ?: return
        if (!war.isActiveMatch) return
        if (war.liveMatchKillsA == killsA && war.liveMatchKillsB == killsB) return
        _activeClanWar.value = war.copy(liveMatchKillsA = killsA, liveMatchKillsB = killsB)
    }

    fun finishClanWarRound(wonRound: Boolean, playerKills: Int, rivalKills: Int) {
        val war = _activeClanWar.value ?: return
        val nextA = war.scoreA + if (wonRound) 1 else 0
        val nextB = war.scoreB + if (wonRound) 0 else 1
        val target = war.settings.targetWins.coerceAtLeast(1)
        val seriesDone = nextA >= target || nextB >= target

        val updatedWar = war.copy(
            scoreA = nextA,
            scoreB = nextB,
            roundNumber = war.roundNumber + 1,
            liveMatchKillsA = playerKills,
            liveMatchKillsB = rivalKills,
            isActiveMatch = false
        )
        _activeClanWar.value = updatedWar

        if (seriesDone) {
            val winnerIsA = nextA >= target
            val leaderName = currentAccount.value?.displayName?.ifBlank { currentAccount.value?.username } ?: war.clanA.leaderName
            val topStats = listOfNotNull(
                com.example.data.ClanWarPlayerStat(leaderName, war.clanA.name, true, playerKills, if (wonRound) 0 else 1, playerKills * 180, playerKills * 120 + nextA * 50),
                if (war.clanB.leaderName != "—") {
                    com.example.data.ClanWarPlayerStat(war.clanB.leaderName, war.clanB.name, false, rivalKills, if (wonRound) 1 else 0, rivalKills * 150, rivalKills * 110 + nextB * 40)
                } else null
            ).sortedByDescending { it.score }

            val rewardCoins = if (winnerIsA) 1500 else 400
            val rewardGems = if (winnerIsA) 45 else 10
            val rewardTrophies = if (winnerIsA) 120 else 25
            val mmrDelta = if (winnerIsA) 48 else -18
            val clanXpGain = if (winnerIsA) 380 else 140

            // Persist clan progression
            val curClan = _myClan.value
            if (curClan != null) {
                var newXp = curClan.xp + clanXpGain
                var newLvl = curClan.level
                var nextNeed = curClan.xpToNext
                while (newXp >= nextNeed) {
                    newXp -= nextNeed
                    newLvl++
                    nextNeed += 350
                }
                val saved = curClan.copy(
                    level = newLvl,
                    xp = newXp,
                    xpToNext = nextNeed,
                    rankingPoints = (curClan.rankingPoints + mmrDelta).coerceAtLeast(0),
                    warsWon = curClan.warsWon + if (winnerIsA) 1 else 0,
                    warsLost = curClan.warsLost + if (winnerIsA) 0 else 1
                )
                _myClan.value = saved
                clanStore?.saveMyClan(saved)
            }

            _clanWarResult.value = com.example.data.ClanWarResult(
                clanAName = war.clanA.name,
                clanAEmblem = war.clanA.emblem,
                clanAThemeId = war.clanA.themeId,
                clanBName = war.clanB.name,
                clanBEmblem = war.clanB.emblem,
                clanBThemeId = war.clanB.themeId,
                finalScoreA = nextA,
                finalScoreB = nextB,
                winnerIsA = winnerIsA,
                mvpName = topStats.first().name,
                mvpClan = topStats.first().clanName,
                topPlayers = topStats,
                rewardCoins = rewardCoins,
                rewardGems = rewardGems,
                rewardTrophies = rewardTrophies,
                mmrDelta = mmrDelta,
                clanXpGain = clanXpGain
            )
            // Award series bonus to player account
            val accId = _activeAccountId.value
            if (accId != null) {
                viewModelScope.launch {
                    repository.awardMatchRewards(accId, rewardCoins, rewardGems, clanXpGain, 0, 0, mmrDelta, winnerIsA, emptyList())
                }
            }
        }
    }

    fun rematchClanWar() {
        val war = _activeClanWar.value ?: return
        _clanWarResult.value = null
        _activeClanWar.value = war.copy(
            scoreA = 0,
            scoreB = 0,
            roundNumber = 1,
            liveMatchKillsA = 0,
            liveMatchKillsB = 0,
            isActiveMatch = false
        )
        _currentScreen.value = AppScreen.CLAN_WAR
        soundManager.playClick()
    }

    fun dismissClanWarResultAndExit() {
        _clanWarResult.value = null
        _activeClanWar.value = null
        _currentScreen.value = AppScreen.CLAN
        soundManager.playClick()
    }

    fun leaveClanWarMatch() {
        _activeClanWar.value = _activeClanWar.value?.copy(isActiveMatch = false)
        _currentScreen.value = AppScreen.CLAN_WAR
    }

    fun leaveClanWarLobby() {
        _activeClanWar.value = null
        _clanWarResult.value = null
        _currentScreen.value = AppScreen.CLAN
    }

    class Factory(
        private val repository: SharkRepository,
        private val soundManager: SoundManager,
        private val cloudRepository: CloudRepository? = null,
        private val governancePrefs: com.example.data.GovernancePrefs? = null,
        private val clanStore: com.example.data.ClanStore? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SharkViewModel(repository, soundManager, cloudRepository, governancePrefs, clanStore) as T
        }
    }
}
