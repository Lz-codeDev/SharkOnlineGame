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
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MapsScreen
import com.example.ui.screens.RankedScreen
import com.example.ui.screens.RedeemCodeScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.AbyssVoid
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkOnlineTheme

class MainActivity : ComponentActivity() {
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
                    factory = SharkViewModel.Factory(app.repository, app.soundManager, app.cloudRepository)
                )
                SharkOnlineApp(vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (application as? SharkApplication)?.soundManager?.resumeMusic()
    }

    override fun onPause() {
        super.onPause()
        (application as? SharkApplication)?.soundManager?.pauseMusic()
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
                hostName = "${cr.hostName} ☁"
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
        (globalChat + cloudAsEntities).sortedBy { it.timestamp }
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
                onOpenAuth = { vm.navigate(AppScreen.AUTH) },
                onUpdateDisplayName = vm::updateDisplayName,
                onSaveBanner = vm::saveCustomBanner,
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
                onSaveStaffConfig = vm::saveStaffConfig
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
                remotePlayers = roomPlayers,
                selfUid = firebaseUid,
                onSyncPresence = vm::syncRoomPresence,
                onLeavePresence = vm::leaveOnlineRoomPresence,
                onMatchFinished = { coins, gems, xp, kills, bossKills, mmrDelta, won, consumed ->
                    vm.finishMatch(coins, gems, xp, kills, bossKills, mmrDelta, won, consumed)
                },
                onExit = { vm.navigate(AppScreen.MENU) }
            )
            AppScreen.SHOP -> ShopScreen(
                account = activeAccount,
                settings = settings,
                statusMessage = statusMsg,
                onBuyShark = vm::buyShark,
                onEquipShark = vm::equipShark,
                onUpgradeShark = vm::upgradeShark,
                onBuyCosmetic = vm::buyCosmetic,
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
}
