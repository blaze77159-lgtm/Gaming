package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutBlaze
import com.example.data.AdminRepository
import com.example.data.BlazeRepository
import com.example.data.OnboardingPrefs
import com.example.data.SocialRepository
import com.example.data.UserRole
import com.example.ui.screens.BlazeAuthScreen
import com.example.ui.screens.BlazeOnboardingScreen
import com.example.ui.screens.BlazeSplashScreen
import com.example.ui.screens.GameLibraryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OwnerAdminDashboardScreen
import com.example.ui.screens.ProfileAndStatsScreen
import com.example.ui.screens.SocialHubScreen
import com.example.ui.screens.TopUpStoreScreen
import com.example.ui.theme.BlazeGamingTheme
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBlack
import com.example.viewmodel.BlazePlayerViewModel
import com.example.viewmodel.OwnerAdminViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlazeGamingTheme {
                BlazeAppRoot()
            }
        }
    }
}

private enum class AppDest(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    GAMES("Games", Icons.Default.SportsEsports),
    HUB("Hub", Icons.Default.Forum),
    STORE("Store", Icons.Default.Storefront),
    PROFILE("Profile", Icons.Default.Person),
    ADMIN("Admin", Icons.Default.AdminPanelSettings),
}

@Composable
private fun BlazeAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { OnboardingPrefs(context.applicationContext) }
    val onboardingDone by prefs.isOnboardingCompleted.collectAsStateWithLifecycle(initialValue = null)

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    when {
        showSplash || onboardingDone == null -> {
            BlazeSplashScreen(onFinished = { showSplash = false })
        }
        onboardingDone == false -> {
            BlazeOnboardingScreen(
                onComplete = { scope.launch { prefs.markOnboardingCompleted() } }
            )
        }
        currentUser == null -> {
            BlazeAuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
        else -> {
            val uid = currentUser!!.uid
            key(uid) {
                AuthenticatedBlazeShell(currentUserId = uid)
            }
        }
    }
}

@Composable
private fun AuthenticatedBlazeShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val playerVm: BlazePlayerViewModel = viewModel(
        key = "player_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                BlazePlayerViewModel(BlazeRepository(db), SocialRepository(db), currentUserId)
            }
        },
    )

    val bootstrapping by playerVm.bootstrapping.collectAsStateWithLifecycle()
    val userRole by playerVm.userRole.collectAsStateWithLifecycle()
    val user by playerVm.currentUser.collectAsStateWithLifecycle()
    val settings by playerVm.appSettings.collectAsStateWithLifecycle()
    val games by playerVm.games.collectAsStateWithLifecycle()
    val publicPlayers by playerVm.publicPlayers.collectAsStateWithLifecycle()
    val publicProfiles by playerVm.publicGameProfiles.collectAsStateWithLifecycle()
    val myProfiles by playerVm.myGameProfiles.collectAsStateWithLifecycle()
    val communities by playerVm.communities.collectAsStateWithLifecycle()
    val activeChannelId by playerVm.activeChannelId.collectAsStateWithLifecycle()
    val channelMessages by playerVm.channelMessages.collectAsStateWithLifecycle()
    val friendships by playerVm.friendships.collectAsStateWithLifecycle()
    val dmThreads by playerVm.dmThreads.collectAsStateWithLifecycle()
    val activeDmThread by playerVm.activeDmThread.collectAsStateWithLifecycle()
    val dmMessages by playerVm.dmMessages.collectAsStateWithLifecycle()
    val callRooms by playerVm.callRooms.collectAsStateWithLifecycle()
    val activeCallId by playerVm.activeCallRoomId.collectAsStateWithLifecycle()
    val myOrders by playerVm.myOrders.collectAsStateWithLifecycle()
    val notifications by playerVm.notifications.collectAsStateWithLifecycle()
    val myReports by playerVm.myReports.collectAsStateWithLifecycle()
    val bannerMessage by playerVm.bannerMessage.collectAsStateWithLifecycle()

    // Admin tab is STRICTLY hidden and unsubscribed unless verified server role == OWNER_ADMIN
    val navItems = remember(userRole) {
        if (userRole == UserRole.OWNER_ADMIN) {
            listOf(AppDest.HOME, AppDest.GAMES, AppDest.HUB, AppDest.STORE, AppDest.PROFILE, AppDest.ADMIN)
        } else {
            listOf(AppDest.HOME, AppDest.GAMES, AppDest.HUB, AppDest.STORE, AppDest.PROFILE)
        }
    }

    var currentDest by remember { mutableStateOf(AppDest.HOME) }
    var hubTab by remember { mutableIntStateOf(0) }
    var profileTab by remember { mutableIntStateOf(0) }
    var storeGameId by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            playerVm.clearBanner()
        }
    }

    if (currentDest != AppDest.HOME) {
        BackHandler { currentDest = AppDest.HOME }
    }

    if (bootstrapping) {
        Box(
            modifier = Modifier.fillMaxSize().background(VoidBlack),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = NeonPurple)
        }
        return
    }

    val performSignOut: () -> Unit = {
        signOutBlaze(credentialManager, scope)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            containerColor = VoidBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianCard,
                        contentColor = TextPrimary,
                    )
                }
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { dest ->
                            NavigationBarItem(
                                selected = currentDest == dest,
                                onClick = { currentDest = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = NeonPurple.copy(alpha = 0.22f),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        navItems.forEach { dest ->
                            NavigationRailItem(
                                selected = currentDest == dest,
                                onClick = { currentDest = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = NeonPurple.copy(alpha = 0.22f),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                ),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentDest) {
                        AppDest.HOME -> HomeDashboardScreen(
                            user = user,
                            settings = settings,
                            games = games,
                            communities = communities,
                            callRooms = callRooms,
                            notificationCount = notifications.size,
                            onNavigateGames = { currentDest = AppDest.GAMES },
                            onNavigateHub = { tab -> hubTab = tab; currentDest = AppDest.HUB },
                            onNavigateStore = { currentDest = AppDest.STORE },
                            onNavigateProfileStats = { profileTab = 1; currentDest = AppDest.PROFILE },
                            onOpenNotifications = { profileTab = 3; currentDest = AppDest.PROFILE },
                            onSelectGameChannel = { g ->
                                playerVm.selectChannel("game_${g.id}", "GAME", g.title)
                                hubTab = 0
                                currentDest = AppDest.HUB
                            },
                            onJoinCall = { room ->
                                playerVm.joinCallRoom(room)
                                hubTab = 4
                                currentDest = AppDest.HUB
                            },
                        )

                        AppDest.GAMES -> GameLibraryScreen(
                            games = games,
                            favoriteGameIds = user?.favoriteGames ?: emptyList(),
                            onToggleFavorite = playerVm::toggleFavoriteGame,
                            onOpenGameChat = { g ->
                                playerVm.selectChannel("game_${g.id}", "GAME", g.title)
                                hubTab = 0
                                currentDest = AppDest.HUB
                            },
                            onOpenTopUp = { g ->
                                storeGameId = g.id
                                currentDest = AppDest.STORE
                            },
                            onSaveGameProfile = playerVm::saveGameProfile,
                        )

                        AppDest.HUB -> SocialHubScreen(
                            currentUserId = currentUserId,
                            initialTab = hubTab,
                            onTabChange = { hubTab = it },
                            activeChannelId = activeChannelId,
                            games = games,
                            channelMessages = channelMessages,
                            communities = communities,
                            publicPlayers = publicPlayers,
                            friendships = friendships,
                            dmThreads = dmThreads,
                            activeDmThread = activeDmThread,
                            dmMessages = dmMessages,
                            callRooms = callRooms,
                            activeCallRoomId = activeCallId,
                            onSelectChannel = playerVm::selectChannel,
                            onSendChannelMessage = playerVm::sendChannelMessage,
                            onToggleReaction = playerVm::toggleReaction,
                            onReportTarget = { type, id, reason ->
                                playerVm.submitReport(type, id, reason, "Submitted from Social Hub")
                            },
                            onCreateCommunity = playerVm::createCommunity,
                            onToggleJoinCommunity = playerVm::toggleJoinCommunity,
                            onSendFriendRequest = playerVm::sendFriendRequest,
                            onRespondFriendship = playerVm::respondFriendship,
                            onStartDm = { player -> playerVm.startDirectMessage(player) },
                            onSelectDmThread = playerVm::openDmThread,
                            onSendDm = playerVm::sendDm,
                            onCreateCallRoom = playerVm::createCallRoom,
                            onJoinCallRoom = playerVm::joinCallRoom,
                            onToggleMute = playerVm::toggleCallMute,
                            onToggleCamera = playerVm::toggleCallCamera,
                            onLeaveCall = playerVm::leaveCallRoom,
                        )

                        AppDest.STORE -> TopUpStoreScreen(
                            games = games,
                            topUpEnabled = settings.topUpEnabled,
                            orders = myOrders,
                            preselectedGameId = storeGameId,
                            onPlaceOrder = { g, uid, pkg, method ->
                                playerVm.placeTopUpOrder(g, uid, pkg, method)
                            },
                            onCancelOrder = playerVm::cancelOrder,
                            onSupportOrder = { order ->
                                playerVm.submitReport(
                                    "TOPUP_ORDER",
                                    order.id,
                                    "Top-Up Order Help (${order.gameTitle})",
                                    "Order ${order.packageLabel} for UID ${order.playerGameUid} status: ${order.status}",
                                )
                                profileTab = 4
                                currentDest = AppDest.PROFILE
                            },
                        )

                        AppDest.PROFILE -> ProfileAndStatsScreen(
                            user = user,
                            userRole = userRole,
                            games = games,
                            myGameProfiles = myProfiles,
                            publicProfiles = publicProfiles,
                            publicPlayers = publicPlayers,
                            notifications = notifications,
                            myReports = myReports,
                            initialTab = profileTab,
                            onUpdateProfile = playerVm::updateProfile,
                            onSubmitReport = playerVm::submitReport,
                            onSignOut = performSignOut,
                        )

                        AppDest.ADMIN -> {
                            if (userRole == UserRole.OWNER_ADMIN) {
                                OwnerAdminHost(
                                    currentUserId = currentUserId,
                                    communities = communities,
                                    settings = settings,
                                    snackbarHostState = snackbarHostState,
                                )
                            } else {
                                // Defensive fallback: normal players can never render admin UI
                                currentDest = AppDest.HOME
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerAdminHost(
    currentUserId: String,
    communities: List<com.example.data.Community>,
    settings: com.example.data.AppSettings,
    snackbarHostState: SnackbarHostState,
) {
    val adminVm: OwnerAdminViewModel = viewModel(
        key = "owner_admin_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                OwnerAdminViewModel(AdminRepository(db))
            }
        },
    )
    val users by adminVm.allUsers.collectAsStateWithLifecycle()
    val games by adminVm.allGames.collectAsStateWithLifecycle()
    val orders by adminVm.allOrders.collectAsStateWithLifecycle()
    val reports by adminVm.allReports.collectAsStateWithLifecycle()
    val events by adminVm.activityEvents.collectAsStateWithLifecycle()
    val banner by adminVm.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(banner) {
        val msg = banner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            adminVm.clearBanner()
        }
    }

    OwnerAdminDashboardScreen(
        users = users,
        games = games,
        communities = communities,
        orders = orders,
        reports = reports,
        events = events,
        settings = settings,
        onSeedGames = adminVm::seedDefaultGames,
        onSaveGame = adminVm::saveGame,
        onSetUserStatus = adminVm::setUserStatus,
        onResolveReport = adminVm::resolveReport,
        onReconcileOrder = adminVm::reconcileOrder,
        onSendAnnouncement = adminVm::sendAnnouncement,
        onSaveSettings = adminVm::saveSettings,
    )
}
