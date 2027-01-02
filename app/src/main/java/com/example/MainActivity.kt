package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameMode
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreatorPanelScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.IntroVideoScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MapsScreen
import com.example.ui.screens.MarineLabScreen
import com.example.ui.screens.RankedScreen
import com.example.ui.screens.RedeemCodeScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.AbyssVoid
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkOnlineTheme

class MainActivity : ComponentActivity() {
    private var activeVm: SharkViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        val app = application as SharkApplication
        com.example.updates.UpdateNotificationManager.ensureChannel(this)
        setContent {
            SharkOnlineTheme {
                val vm: SharkViewModel = viewModel(
                    factory = SharkViewModel.Factory(
                        app.repository,
                        app.soundManager,
                        app.cloudRepository,
                        com.example.data.GovernancePrefs(app),
                        com.example.data.ClanStore(app)
                    )
                )
                activeVm = vm
                SharkOnlineApp(vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (application as? SharkApplication)?.soundManager?.resumeMusic()
        activeVm?.setCloudPresence("ONLINE")
    }

    override fun onPause() {
        super.onPause()
        (application as? SharkApplication)?.soundManager?.pauseMusic()
        activeVm?.setCloudPresence("OFFLINE")
    }
}

@Composable
private fun SharkOnlineApp(vm: SharkViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val credentialManager = androidx.compose.runtime.remember(context) {
        androidx.credentials.CredentialManager.create(context)
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        com.example.firebase.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { vm.onCloudSignedIn() },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val screen by vm.currentScreen.collectAsStateWithLifecycle()
    val account by vm.currentAccount.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val allAccounts by vm.allAccounts.collectAsStateWithLifecycle()
    val promoCodes by vm.promoCodes.collectAsStateWithLifecycle()
    val reports by vm.reports.collectAsStateWithLifecycle()
    val globalChat by vm.globalChat.collectAsStateWithLifecycle()
    val teamChat by vm.teamChat.collectAsStateWithLifecycle()
    val staffChat by vm.staffChat.collectAsStateWithLifecycle()
    val rooms by vm.rooms.collectAsStateWithLifecycle()
    val cloudRooms by vm.cloudRooms.collectAsStateWithLifecycle()
    val cloudChat by vm.cloudChat.collectAsStateWithLifecycle()
    val cloudLeaderboard by vm.cloudLeaderboard.collectAsStateWithLifecycle()
    val cloudUsers by vm.cloudUsers.collectAsStateWithLifecycle()
    val cloudFriendRequests by vm.cloudFriendRequests.collectAsStateWithLifecycle()
    val viewedProfile by vm.viewedProfile.collectAsStateWithLifecycle()
    val firebaseUid by vm.firebaseUid.collectAsStateWithLifecycle()
    val firebaseEmail by vm.firebaseEmail.collectAsStateWithLifecycle()
    val availableUpdate by vm.availableUpdate.collectAsStateWithLifecycle()
    val isCloudConnected = !firebaseUid.isNullOrBlank()
    androidx.compose.runtime.LaunchedEffect(availableUpdate?.versionCode) {
        val upd = availableUpdate
        if (upd != null) {
            com.example.updates.UpdateNotificationManager.showUpdateNotification(
                context, upd.versionName, upd.notes, upd.downloadUrl
            )
        }
    }
    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val mode by vm.selectedMode.collectAsStateWithLifecycle()
    val biomeId by vm.selectedBiomeId.collectAsStateWithLifecycle()
    val staffConfig by vm.staffConfig.collectAsStateWithLifecycle()
    val roomPlayers by vm.activeRoomPlayers.collectAsStateWithLifecycle()
    val statusMsg by vm.statusMsg.collectAsStateWithLifecycle()
    val statusIsError by vm.statusIsError.collectAsStateWithLifecycle()
    val ownerTheme by vm.ownerTheme.collectAsStateWithLifecycle()
    val staffTheme by vm.staffTheme.collectAsStateWithLifecycle()
    val gmTheme by vm.gmTheme.collectAsStateWithLifecycle()
    val gemPromoEndsAtMs by vm.gemPromoEndsAtMs.collectAsStateWithLifecycle()
    val coOwnerCurrencyAllowed by vm.coOwnerCurrencyAllowed.collectAsStateWithLifecycle()
    val purchases by vm.purchases.collectAsStateWithLifecycle()
    val gmEvents by vm.gmEvents.collectAsStateWithLifecycle()
    val modHistory by vm.modHistory.collectAsStateWithLifecycle()
    val activeSanction by vm.activeSanction.collectAsStateWithLifecycle()
    val myClan by vm.myClan.collectAsStateWithLifecycle()
    val searchableClans by vm.searchableClans.collectAsStateWithLifecycle()
    val clanRequests by vm.clanRequests.collectAsStateWithLifecycle()
    val clanRooms by vm.clanRooms.collectAsStateWithLifecycle()
    val activeClanWar by vm.activeClanWar.collectAsStateWithLifecycle()
    val clanWarResult by vm.clanWarResult.collectAsStateWithLifecycle()
    val incomingWarChallenges by vm.incomingWarChallenges.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(globalChat) {
        globalChat.takeLast(15).forEach { msg ->
            if (msg.text.contains("[⚔CLANWAR|")) {
                vm.ingestIncomingWarChallengeFromChat(msg.text)
            }
        }
    }
    val profilePhotoUri by vm.effectiveProfilePhotoUri.collectAsStateWithLifecycle()

    val mergedRooms = androidx.compose.runtime.remember(rooms, cloudRooms) {
        val cloudAsEntities = cloudRooms.mapIndexed { idx, cr ->
            com.example.data.GameRoomEntity(
                id = -(idx + 1000),
                name = cr.name,
                region = cr.region,
                biomeId = cr.biomeId,
                mode = cr.mode,
                maxPlayers = cr.maxPlayers.toInt(),
                currentPlayers = cr.currentPlayers.toInt(),
                isPrivate = cr.visibility == "PRIVATE",
                roomCode = cr.roomCode,
                hostName = "${cr.hostName} ☁",
                matchType = cr.matchType.ifBlank { "DEATHMATCH" },
                cloudRoomId = cr.id
            )
        }
        cloudAsEntities + rooms
    }

    val mergedGlobalChat = androidx.compose.runtime.remember(globalChat, cloudChat) {
        val cloudAsEntities = cloudChat.mapIndexed { idx, cm ->
            com.example.data.ChatMessageEntity(
                id = -(idx + 1000),
                channel = "GLOBAL",
                serverId = cm.serverId,
                senderName = "${cm.senderName} ☁",
                senderRole = cm.senderRole,
                text = cm.text,
                isBroadcast = cm.broadcast,
                timestamp = cm.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            )
        }
        // Deduplicate local Room echoes that already exist as synced cloud messages
        val dedupedLocal = globalChat.filter { localMsg ->
            val localSender = localMsg.senderName.replace(" ☁", "").trim().lowercase()
            val localText = localMsg.text.trim().lowercase()
            val hasCloudDuplicate = cloudAsEntities.any { cloudMsg ->
                val cloudSender = cloudMsg.senderName.replace(" ☁", "").trim().lowercase()
                val cloudText = cloudMsg.text.trim().lowercase()
                localSender == cloudSender &&
                    localText == cloudText &&
                    kotlin.math.abs(localMsg.timestamp - cloudMsg.timestamp) < 120_000L
            }
            !hasCloudDuplicate
        }
        (dedupedLocal + cloudAsEntities).sortedBy { it.timestamp }
    }

    var showIntro by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    if (showIntro) {
        IntroVideoScreen(onFinished = { showIntro = false })
        return
    }

    val activeAccount = account
    if (activeAccount == null) {
        Box(modifier = Modifier.fillMaxSize().background(AbyssVoid), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = SharkCyan)
        }
        return
    }

    Crossfade(targetState = screen, label = "screen_transition") { current ->
        when (current) {
            AppScreen.MENU -> MainMenuScreen(
                account = activeAccount,
                settings = settings,
                onPlay = { vm.startGame(it) },
                onOpenShop = { vm.navigate(AppScreen.SHOP) },
                onOpenSharks = { vm.navigate(AppScreen.SHOP) },
                onOpenMaps = { vm.navigate(AppScreen.MAPS) },
                onOpenServers = { vm.navigate(AppScreen.SERVERS) },
                onOpenRanked = { vm.navigate(AppScreen.RANKED) },
                onOpenCodes = { vm.navigate(AppScreen.CODES) },
                onOpenChat = { vm.navigate(AppScreen.CHAT) },
                onOpenSettings = { vm.navigate(AppScreen.SETTINGS) },
                onOpenCreatorPanel = { vm.navigate(AppScreen.CREATOR) },
                onOpenStaffPanel = { vm.navigate(AppScreen.STAFF_PANEL) },
                onOpenGmPanel = { vm.navigate(AppScreen.GM_PANEL) },
                onOpenAuth = { vm.navigate(AppScreen.AUTH) },
                onOpenLab = { vm.navigate(AppScreen.LAB) },
                onOpenClan = { vm.navigate(AppScreen.CLAN) },
                myClan = myClan,
                onUpdateDisplayName = vm::updateDisplayName,
                onUpdateCountry = vm::updateCountry,
                onSaveBanner = vm::saveCustomBanner,
                profilePhotoUri = profilePhotoUri,
                onSaveProfilePhoto = vm::saveCustomProfilePhoto,
                onSelectOrBuyRankTitle = vm::selectOrBuyRankTitle,
                onClaimStreak = vm::claimDailyStreak,
                statusMessage = statusMsg,
                connectedEmail = firebaseEmail,
                onSignOut = {
                    com.example.firebase.signOutFromGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                        onComplete = { vm.onCloudSignedOut() }
                    )
                },
                availableUpdate = availableUpdate,
                onDismissUpdate = vm::dismissUpdateModal,
                staffConfig = staffConfig,
                onSaveStaffConfig = vm::saveStaffConfig,
                selfUid = firebaseUid,
                cloudFriendRequests = cloudFriendRequests,
                cloudUsers = cloudUsers,
                cloudLeaderboard = cloudLeaderboard,
                globalChat = mergedGlobalChat,
                allAccounts = allAccounts,
                onSendFriendRequest = vm::sendFriendRequest,
                onRespondFriendRequest = vm::respondFriendRequest,
                onCancelOrRemoveFriend = { reqId, fKey, _ -> vm.cancelOrRemoveFriendRequest(reqId, fKey) },
                onSendChat = { msg -> vm.sendChat("GLOBAL", msg, false) },
                onViewProfile = vm::openViewedProfile
            )
            AppScreen.GAME -> GameScreen(
                account = activeAccount,
                settings = settings,
                gameMode = mode,
                startBiomeId = biomeId,
                activeRoom = activeRoom,
                soundManager = vm.soundManager,
                staffConfig = staffConfig,
                onSaveStaffConfig = vm::saveStaffConfig,
                onSaveSettings = vm::saveSettings,
                remotePlayers = roomPlayers,
                selfUid = firebaseUid,
                onSyncPresence = vm::syncRoomPresence,
                onLeavePresence = vm::leaveOnlineRoomPresence,
                onMatchFinished = { coins, gems, xp, kills, bossKills, mmrDelta, won, consumed, barrelsBroken, cavesLooted, newDiscoveries ->
                    vm.finishMatch(
                        coins, gems, xp, kills, bossKills, mmrDelta, won, consumed,
                        barrelsBroken = barrelsBroken,
                        cavesLooted = cavesLooted,
                        newDiscoveries = newDiscoveries
                    )
                },
                onExit = {
                    if (activeClanWar != null) vm.leaveClanWarMatch() else vm.navigate(AppScreen.MENU)
                },
                activeClanWar = activeClanWar,
                clanWarResult = clanWarResult,
                onUpdateClanWarLiveKills = vm::updateClanWarLiveKills,
                onClanWarRoundFinished = vm::finishClanWarRound,
                onClanWarRematch = vm::rematchClanWar,
                onClanWarResultClose = vm::dismissClanWarResultAndExit
            )
            AppScreen.CLAN -> com.example.ui.screens.ClanScreen(
                lang = settings.language,
                playerName = activeAccount.displayName.ifBlank { activeAccount.username },
                myClan = myClan,
                availableClans = searchableClans,
                joinRequests = clanRequests,
                clanRooms = clanRooms,
                statusMessage = statusMsg,
                onCreateClan = vm::createClan,
                onJoinClan = vm::joinClan,
                onUpdateClan = vm::updateClan,
                onUpdateClanMedia = vm::updateClanMedia,
                onInviteMember = vm::inviteClanMember,
                onChangeRole = vm::changeClanMemberRole,
                onKickMember = vm::kickClanMember,
                onRespondRequest = vm::respondClanRequest,
                onRespondAllRequests = vm::respondAllClanRequests,
                onCreateClanRoom = vm::createClanRoom,
                onOpenClanWarLobby = { vm.openClanWarLobby() },
                onSendWarChallenge = vm::sendClanWarChallenge,
                incomingChallenges = incomingWarChallenges,
                onAcceptChallenge = vm::acceptClanWarChallenge,
                onRejectChallenge = vm::rejectClanWarChallenge,
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.CLAN_WAR -> {
                val war = activeClanWar
                if (war != null) {
                    com.example.ui.screens.ClanWarScreen(
                        lang = settings.language,
                        war = war,
                        onUpdateSettings = vm::updateClanWarSettings,
                        onSendWarChat = vm::sendClanWarChat,
                        onStartMatch = vm::startClanWarMatch,
                        onBack = vm::leaveClanWarLobby
                    )
                } else {
                    vm.navigate(AppScreen.CLAN)
                }
            }
            AppScreen.SHOP -> ShopScreen(
                account = activeAccount,
                settings = settings,
                statusMessage = statusMsg,
                onBuyShark = vm::buyShark,
                onEquipShark = vm::equipShark,
                onUpgradeShark = vm::upgradeShark,
                onBuyCosmetic = vm::buyCosmetic,
                onOpenLab = { vm.navigate(AppScreen.LAB) },
                firstPurchaseAvailable = purchases.none { it.accountId == activeAccount.id && it.status == "COMPLETED" },
                gemPromoActive = gemPromoEndsAtMs > System.currentTimeMillis(),
                gemPromoEndsAtMs = gemPromoEndsAtMs,
                spentTodayUsd = purchases.filter {
                    it.accountId == activeAccount.id && it.status == "COMPLETED" && it.timestamp >= System.currentTimeMillis() - 86_400_000L
                }.sumOf { it.priceUsd },
                myPurchases = purchases.filter { it.accountId == activeAccount.id },
                onPurchaseCurrencyPack = vm::purchaseCurrencyPack,
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.LAB -> MarineLabScreen(
                account = activeAccount,
                settings = settings,
                statusMessage = statusMsg,
                statusIsError = statusIsError,
                onUnlockOrEquipMutation = vm::unlockOrSelectMutation,
                onClaimAncientMegalodon = vm::claimAncientMegalodon,
                onClaimMissionShark = vm::claimMissionShark,
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.CODES -> RedeemCodeScreen(
                account = activeAccount,
                settings = settings,
                feedbackMessage = statusMsg,
                isError = statusIsError,
                onRedeem = vm::redeemCode,
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.MAPS -> MapsScreen(
                settings = settings,
                onSelectBiomeAndPlay = { vm.startGame(GameMode.SINGLE_PLAYER, it) },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.SERVERS -> ServersScreen(
                account = activeAccount,
                settings = settings,
                rooms = mergedRooms,
                statusMessage = statusMsg,
                isCloudConnected = isCloudConnected,
                staffConfig = staffConfig,
                onSaveStaffConfig = vm::saveStaffConfig,
                onCreateRoom = vm::createRoom,
                onJoinRoom = vm::joinRoomAndPlay,
                onDeleteRoom = vm::deleteRoom,
                onSelectServer = { id -> vm.saveSettings(settings.copy(activeServerId = id)) },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.RANKED -> RankedScreen(
                account = activeAccount,
                settings = settings,
                accounts = allAccounts,
                cloudLeaderboard = cloudLeaderboard,
                onViewProfile = vm::openViewedProfile,
                onPlayRanked = { vm.startGame(GameMode.RANKED) },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.CHAT -> ChatScreen(
                account = activeAccount,
                settings = settings,
                globalMessages = mergedGlobalChat,
                teamMessages = teamChat,
                isCloudConnected = isCloudConnected,
                onSendChat = vm::sendChat,
                onSubmitReport = vm::submitReport,
                onViewSenderProfile = { senderName, senderRole ->
                    val lb = cloudLeaderboard.firstOrNull {
                        it.displayName.equals(senderName, ignoreCase = true)
                    }
                    val cu = cloudUsers.firstOrNull {
                        it.displayName.equals(senderName, ignoreCase = true)
                    }
                    val local = allAccounts.firstOrNull {
                        it.displayName.equals(senderName, ignoreCase = true) ||
                            it.username.equals(senderName, ignoreCase = true)
                    }
                    when {
                        lb != null -> vm.openViewedProfile(
                            com.example.data.AccountEntity(
                                id = -1,
                                username = lb.userId.ifBlank { senderName }.take(18),
                                displayName = lb.displayName.ifBlank { senderName },
                                passwordHash = "",
                                passwordSalt = "",
                                role = lb.role.ifBlank { senderRole },
                                customTag = lb.customTag,
                                level = lb.level.toInt().coerceAtLeast(1),
                                xp = 0,
                                rankedMmr = lb.rankedMmr.toInt(),
                                wins = lb.wins.toInt(),
                                kills = lb.kills.toInt(),
                                bossKills = lb.bossKills.toInt(),
                                selectedSharkId = lb.selectedSharkId.ifBlank { "normal" },
                                selectedSkinId = lb.selectedSkinId,
                                selectedTrailId = lb.selectedTrailId,
                                selectedDecorId = lb.selectedDecorId,
                                selectedRankTitleId = lb.selectedRankTitleId,
                                bannerUnlocked = lb.bannerUnlocked,
                                bannerBase64 = lb.bannerBase64,
                                maskedEmail = lb.maskedEmail
                            ),
                            friendKey = lb.userId.ifBlank { senderName },
                            maskedEmail = lb.maskedEmail.takeIf { it.isNotBlank() }
                        )
                        cu != null -> vm.openViewedProfile(
                            com.example.data.AccountEntity(
                                id = -1,
                                username = cu.userId.ifBlank { senderName }.take(18),
                                displayName = cu.displayName.ifBlank { senderName },
                                passwordHash = "",
                                passwordSalt = "",
                                role = cu.role.ifBlank { senderRole },
                                customTag = cu.customTag,
                                level = cu.level.toInt().coerceAtLeast(1),
                                xp = 0,
                                rankedMmr = cu.rankedMmr.toInt(),
                                wins = cu.wins.toInt(),
                                kills = cu.kills.toInt(),
                                bossKills = cu.bossKills.toInt(),
                                selectedSharkId = cu.selectedSharkId.ifBlank { "normal" },
                                selectedSkinId = cu.selectedSkinId,
                                selectedTrailId = cu.selectedTrailId,
                                selectedDecorId = cu.selectedDecorId,
                                selectedRankTitleId = cu.selectedRankTitleId,
                                bannerUnlocked = cu.bannerUnlocked,
                                bannerBase64 = cu.bannerBase64,
                                maskedEmail = cu.maskedEmail
                            ),
                            friendKey = cu.userId.ifBlank { senderName },
                            maskedEmail = cu.maskedEmail.takeIf { it.isNotBlank() }
                        )
                        local != null -> vm.openViewedProfile(
                            local,
                            friendKey = local.username,
                            maskedEmail = local.maskedEmail.takeIf { it.isNotBlank() }
                        )
                        else -> vm.openViewedProfile(
                            com.example.data.AccountEntity(
                                id = -1,
                                username = senderName,
                                displayName = senderName,
                                passwordHash = "",
                                passwordSalt = "",
                                role = senderRole
                            ),
                            friendKey = senderName,
                            maskedEmail = null
                        )
                    }
                },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.SETTINGS -> SettingsScreen(
                settings = settings,
                onSaveSettings = vm::saveSettings,
                onRestartMusic = { vm.soundManager.restartAmbientMusic() },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.CREATOR -> CreatorPanelScreen(
                currentAccount = activeAccount,
                settings = settings,
                accounts = allAccounts,
                promoCodes = promoCodes,
                reports = reports,
                staffMessages = staffChat,
                statusMessage = statusMsg,
                statusIsError = statusIsError,
                isCloudConnected = isCloudConnected,
                onCreateCode = vm::createCode,
                onDeleteCode = vm::deleteCode,
                onStaffAction = vm::staffAction,
                onResolveReport = vm::resolveReport,
                onBroadcastGlobal = vm::broadcastGlobal,
                onPublishUpdate = vm::publishAppUpdate,
                onOpenCodes = { vm.navigate(AppScreen.CODES) },
                onOpenAuth = { vm.navigate(AppScreen.AUTH) },
                cloudUsers = cloudUsers,
                cloudLeaderboard = cloudLeaderboard,
                onCloudStaffAction = vm::creatorCloudAction,
                onViewProfile = vm::openViewedProfile,
                themeConfig = ownerTheme,
                gemPromoActive = gemPromoEndsAtMs > System.currentTimeMillis(),
                purchases = purchases,
                gmEvents = gmEvents,
                modHistory = modHistory,
                onUpdateTheme = { vm.updatePanelTheme("OWNER", it) },
                onResetTheme = { vm.resetPanelTheme("OWNER") },
                onToggleGemPromo24h = vm::toggleGemPromo24h,
                onRefundPurchase = vm::refundPurchase,
                onApproveOrRejectEvent = vm::approveOrRejectEvent,
                onClearModHistory = vm::clearModHistory,
                coOwnerCurrencyAllowed = coOwnerCurrencyAllowed,
                onToggleCoOwnerCurrency = vm::setCoOwnerCurrencyAllowed,
                selfUid = firebaseUid,
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.GM_PANEL -> com.example.ui.screens.GmPanelScreen(
                currentAccount = activeAccount,
                themeConfig = gmTheme,
                accounts = allAccounts,
                cloudUsers = cloudUsers,
                cloudLeaderboard = cloudLeaderboard,
                gmEvents = gmEvents,
                statusMessage = statusMsg,
                statusIsError = statusIsError,
                onExecuteAction = vm::executeModeratedAction,
                onProposeEvent = vm::proposeGmEvent,
                onUpdateTheme = { vm.updatePanelTheme("GM", it) },
                onResetTheme = { vm.resetPanelTheme("GM") },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.STAFF_PANEL -> com.example.ui.screens.StaffPanelScreen(
                currentAccount = activeAccount,
                themeConfig = staffTheme,
                accounts = allAccounts,
                cloudUsers = cloudUsers,
                cloudLeaderboard = cloudLeaderboard,
                gmEvents = gmEvents,
                modHistory = modHistory,
                statusMessage = statusMsg,
                statusIsError = statusIsError,
                onExecuteAction = vm::executeModeratedAction,
                onApproveOrRejectEvent = vm::approveOrRejectEvent,
                onUpdateTheme = { vm.updatePanelTheme("STAFF", it) },
                onResetTheme = { vm.resetPanelTheme("STAFF") },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.AUTH -> AuthScreen(
                settings = settings,
                feedback = statusMsg,
                isError = statusIsError,
                connectedEmail = firebaseEmail,
                onLogin = vm::login,
                onRegister = vm::register,
                onGoogleSignInSuccess = vm::onCloudSignedIn,
                onGoogleSignInError = vm::onCloudAuthError,
                onGoogleSignOut = {
                    com.example.firebase.signOutFromGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                        onComplete = { vm.onCloudSignedOut() }
                    )
                },
                onBack = { vm.navigate(AppScreen.MENU) }
            )
        }
    }

    // Global read-only profile modal when inspecting another player (from Ranked, Chat, Friends, or Creator Panel)
    val viewed = viewedProfile
    if (viewed != null) {
        val rawFriendTokens = activeAccount.friendsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val pendingSet = rawFriendTokens
            .filter { it.startsWith("pending:", ignoreCase = true) }
            .map { it.removePrefix("pending:").lowercase() }
            .toSet()
        val friendSet = rawFriendTokens
            .filterNot { it.startsWith("pending:", ignoreCase = true) }
            .map { it.lowercase() }
            .toSet()
        val keyLower = viewed.friendKey.lowercase()
        val matchingReq = cloudFriendRequests.firstOrNull {
            it.status != "REJECTED" && (it.fromUid == viewed.friendKey || it.toUid == viewed.friendKey)
        }
        val friendStatus = when {
            matchingReq?.status == "ACCEPTED" -> com.example.ui.components.FriendRelationStatus.ACCEPTED
            matchingReq?.status == "PENDING" && !firebaseUid.isNullOrBlank() && matchingReq.fromUid == firebaseUid -> com.example.ui.components.FriendRelationStatus.PENDING_OUT
            matchingReq?.status == "PENDING" && !firebaseUid.isNullOrBlank() && matchingReq.toUid == firebaseUid -> com.example.ui.components.FriendRelationStatus.PENDING_IN
            keyLower in pendingSet -> com.example.ui.components.FriendRelationStatus.PENDING_OUT
            keyLower == "sharkdev" && keyLower in friendSet -> com.example.ui.components.FriendRelationStatus.PENDING_OUT
            keyLower in friendSet -> com.example.ui.components.FriendRelationStatus.ACCEPTED
            else -> com.example.ui.components.FriendRelationStatus.NONE
        }
        val isFriend = friendStatus == com.example.ui.components.FriendRelationStatus.ACCEPTED
        val isSelf = viewed.account.username.equals(activeAccount.username, ignoreCase = true) ||
            (!firebaseUid.isNullOrBlank() && viewed.friendKey == firebaseUid)
        val offlineNotice = if (firebaseUid.isNullOrBlank() && !isSelf) {
            if (settings.language == "EN") {
                "Local view (not signed in with Google) • Sign in with Google to see real level, banner & online status."
            } else {
                "Vista local (sin Google) • Inicia sesión con Google para ver nivel, banner y estado real."
            }
        } else null
        com.example.ui.components.ProfileModal(
            account = viewed.account,
            lang = settings.language,
            feedbackMessage = statusMsg,
            offlineNotice = offlineNotice,
            isReadOnly = true,
            isFriend = isFriend,
            friendStatus = friendStatus,
            onToggleFriend = if (!isSelf) {
                {
                    when (friendStatus) {
                        com.example.ui.components.FriendRelationStatus.NONE ->
                            vm.sendFriendRequest(viewed.friendKey, viewed.account.displayName.ifBlank { viewed.account.username })
                        com.example.ui.components.FriendRelationStatus.PENDING_OUT,
                        com.example.ui.components.FriendRelationStatus.ACCEPTED ->
                            vm.cancelOrRemoveFriendRequest(matchingReq?.id.orEmpty(), viewed.friendKey)
                        com.example.ui.components.FriendRelationStatus.PENDING_IN ->
                            matchingReq?.id?.let { vm.respondFriendRequest(it, true) }
                    }
                }
            } else null,
            onAcceptFriend = if (friendStatus == com.example.ui.components.FriendRelationStatus.PENDING_IN && matchingReq != null) {
                { vm.respondFriendRequest(matchingReq.id, true) }
            } else null,
            onRejectFriend = if (friendStatus == com.example.ui.components.FriendRelationStatus.PENDING_IN && matchingReq != null) {
                { vm.respondFriendRequest(matchingReq.id, false) }
            } else null,
            maskedEmailOverride = viewed.maskedEmail,
            onDismiss = vm::closeViewedProfile
        )
    }

    // Global Big Sanction Modal (Mute, Warn, Kick, Suspend, Ban)
    val sanction = activeSanction ?: if (activeAccount.isBanned && !com.example.data.isOwnerRole(activeAccount.role)) {
        com.example.data.SanctionRecord.decode(activeAccount.banReason, "BAN")
    } else null
    if (sanction != null) {
        com.example.ui.components.SanctionOverlayModal(
            record = sanction,
            isBlockingBan = activeAccount.isBanned && !com.example.data.isOwnerRole(activeAccount.role),
            onDismiss = vm::dismissSanctionModal
        )
    }
}
