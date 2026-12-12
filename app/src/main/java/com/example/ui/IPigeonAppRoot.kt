package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.preferences.ThemeMode
import com.example.ui.components.BreedingPairDialog
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.FloatingTabItem
import com.example.ui.components.HealthLogDialog
import com.example.ui.components.NatureBackdrop
import com.example.ui.components.NewReleaseDialog
import com.example.ui.components.PigeonEditorDialog
import com.example.ui.components.StatusToastBanner
import com.example.ui.components.ToastNotice
import com.example.ui.screens.BackupAndSyncScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.FlightsScreen
import com.example.ui.screens.FriendlyRacesScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoftDuelsScreen
import com.example.ui.screens.LoftPerformanceScreen
import com.example.ui.screens.LoftProfileScreen
import com.example.ui.screens.LoftScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.OwnerProAdminScreen
import com.example.ui.screens.PedigreeScreen
import com.example.ui.screens.PigeonDetailScreen
import com.example.ui.screens.RacingTeamsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SpeedCalculatorScreen
import com.example.ui.screens.TrophyCabinetScreen
import com.example.ui.theme.IPigeonDataTheme
import kotlinx.coroutines.delay

object IPigeonRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_CALENDAR = "calendar"
    const val ROUTE_NOTES = "notes"
    const val ROUTE_LOFT_PROFILE = "loft_profile"

    const val ROUTE_MY_PIGEONS = "my_pigeons"
    const val ROUTE_PIGEON_DETAIL = "pigeon_detail/{pigeonId}"
    const val ROUTE_PEDIGREE = "pedigree"
    const val ROUTE_TRAININGS = "trainings"
    const val ROUTE_PERFORMANCE = "loft_performance"
    const val ROUTE_TEAMS = "racing_teams"
    const val ROUTE_FRIENDS = "friends"
    const val ROUTE_FRIENDLY_RACES = "friendly_races"
    const val ROUTE_LOFT_DUELS = "loft_duels"
    const val ROUTE_MARKETPLACE = "marketplace"
    const val ROUTE_CALCULATOR = "speed_calculator"
    const val ROUTE_BACKUP = "backup"
    const val ROUTE_REPORTS = "reports"
    const val ROUTE_PRO_ADMIN = "pro_admin"
    const val ROUTE_AWARDS = "awards"

    fun detailRoute(pigeonId: Long) = "pigeon_detail/$pigeonId"
}

@Composable
fun IPigeonAppRoot(viewModel: IPigeonViewModel) {
    val loftProfile by viewModel.loftProfile.collectAsStateWithLifecycle()
    val useDarkTheme = when (loftProfile.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    IPigeonDataTheme(darkTheme = useDarkTheme) {
        val navController = rememberNavController()

        val pigeons by viewModel.allPigeons.collectAsStateWithLifecycle()
        val filteredPigeons by viewModel.filteredPigeonsWithStats.collectAsStateWithLifecycle()
        val flights by viewModel.allFlights.collectAsStateWithLifecycle()
        val breedingPairs by viewModel.allBreedingPairs.collectAsStateWithLifecycle()
        val events by viewModel.allCalendarEvents.collectAsStateWithLifecycle()
        val notes by viewModel.allNotes.collectAsStateWithLifecycle()
        val teams by viewModel.allTeams.collectAsStateWithLifecycle()
        val friends by viewModel.allFriends.collectAsStateWithLifecycle()
        val friendlyRaces by viewModel.allFriendlyRaces.collectAsStateWithLifecycle()
        val loftDuels by viewModel.allLoftDuels.collectAsStateWithLifecycle()
        val listings by viewModel.allMarketListings.collectAsStateWithLifecycle()
        val marketMessages by viewModel.allMarketMessages.collectAsStateWithLifecycle()
        val awards by viewModel.allAwards.collectAsStateWithLifecycle()
        val accounts by viewModel.allAccounts.collectAsStateWithLifecycle()
        val promoCodes by viewModel.allPromoCodes.collectAsStateWithLifecycle()
        val bugReports by viewModel.allBugReports.collectAsStateWithLifecycle()

        val summary by viewModel.loftSummary.collectAsStateWithLifecycle()
        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
        val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
        val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
        val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

        var editingPigeon by remember { mutableStateOf<PigeonEntity?>(null) }
        var showPigeonEditor by remember { mutableStateOf(false) }
        var showReleaseDialog by remember { mutableStateOf(false) }
        var releasePreselectedBirdId by remember { mutableStateOf<Long?>(null) }
        var showPairDialog by remember { mutableStateOf(false) }
        var editingPair by remember { mutableStateOf<BreedingPairEntity?>(null) }
        var showHealthDialog by remember { mutableStateOf(false) }
        var healthPreselectedBird by remember { mutableStateOf<PigeonEntity?>(null) }
        var pedigreeFocusBirdId by remember { mutableStateOf<Long?>(null) }

        var activeToast by remember { mutableStateOf<ToastNotice?>(null) }
        LaunchedEffect(Unit) {
            viewModel.toastEvents.collect { notice ->
                activeToast = notice
            }
        }
        LaunchedEffect(activeToast?.id) {
            if (activeToast != null) {
                delay(2800L)
                activeToast = null
            }
        }

        val topTabs = remember(loftProfile.hasGps) {
            listOf(
                FloatingTabItem(IPigeonRoutes.ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
                FloatingTabItem(IPigeonRoutes.ROUTE_CALENDAR, "Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
                FloatingTabItem(IPigeonRoutes.ROUTE_NOTES, "Notes", Icons.Rounded.NoteAlt, Icons.Outlined.NoteAlt),
                FloatingTabItem(
                    route = IPigeonRoutes.ROUTE_LOFT_PROFILE,
                    label = "Loft",
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    showOrangeDot = !loftProfile.hasGps
                )
            )
        }

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val isTopLevel = topTabs.any { it.route == currentRoute }

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        fun openFeature(featureId: String) {
            when (featureId) {
                "my_pigeons" -> navController.navigate(IPigeonRoutes.ROUTE_MY_PIGEONS)
                "marketplace" -> navController.navigate(IPigeonRoutes.ROUTE_MARKETPLACE)
                "loft_duels" -> navController.navigate(IPigeonRoutes.ROUTE_LOFT_DUELS)
                "friendly_races" -> navController.navigate(IPigeonRoutes.ROUTE_FRIENDLY_RACES)
                "friends" -> navController.navigate(IPigeonRoutes.ROUTE_FRIENDS)
                "teams" -> navController.navigate(IPigeonRoutes.ROUTE_TEAMS)
                "trainings", "clocking" -> navController.navigate(IPigeonRoutes.ROUTE_TRAININGS)
                "pedigree" -> navController.navigate(IPigeonRoutes.ROUTE_PEDIGREE)
                "backup" -> navController.navigate(IPigeonRoutes.ROUTE_BACKUP)
                "calculator" -> navController.navigate(IPigeonRoutes.ROUTE_CALCULATOR)
                "reports" -> navController.navigate(IPigeonRoutes.ROUTE_REPORTS)
                "performance" -> navController.navigate(IPigeonRoutes.ROUTE_PERFORMANCE)
            }
        }

        NatureBackdrop(darkTheme = useDarkTheme) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useNavRail && isTopLevel) {
                            FloatingBottomNavBar(
                                tabs = topTabs,
                                currentRoute = currentRoute,
                                onSelect = ::navigateTopLevel
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail && isTopLevel) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                Spacer(Modifier.weight(0.2f))
                                topTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            if (tab.showOrangeDot) {
                                                BadgedBox(badge = { Badge() }) {
                                                    Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                                }
                                            } else {
                                                Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                            }
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            NavHost(
                                navController = navController,
                                startDestination = IPigeonRoutes.ROUTE_HOME
                            ) {
                                composable(IPigeonRoutes.ROUTE_HOME) {
                                    HomeScreen(
                                        loftProfile = loftProfile,
                                        summary = summary,
                                        events = events,
                                        notes = notes,
                                        flights = flights,
                                        isLoading = isLoading,
                                        onOpenLoftProfile = { navigateTopLevel(IPigeonRoutes.ROUTE_LOFT_PROFILE) },
                                        onOpenLoftGpsSetup = { navigateTopLevel(IPigeonRoutes.ROUTE_LOFT_PROFILE) },
                                        onOpenCalendar = { navigateTopLevel(IPigeonRoutes.ROUTE_CALENDAR) },
                                        onOpenFeature = ::openFeature
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_CALENDAR) {
                                    CalendarScreen(
                                        events = events,
                                        onSaveEvent = viewModel::saveCalendarEvent,
                                        onDeleteEvent = viewModel::deleteCalendarEvent
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_NOTES) {
                                    NotesScreen(
                                        notes = notes,
                                        pigeons = pigeons,
                                        onPersistPhoto = { uri -> viewModel.persistPickedPhoto(uri, "note_photos") },
                                        onCreateCameraUri = viewModel::createCameraTempUri,
                                        onSaveNote = viewModel::saveNote,
                                        onDeleteNote = viewModel::deleteNote,
                                        onNotifyError = viewModel::notifyError
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_LOFT_PROFILE) {
                                    LoftProfileScreen(
                                        loftProfile = loftProfile,
                                        summary = summary,
                                        pigeons = pigeons,
                                        awards = awards,
                                        accounts = accounts,
                                        onSaveLoftProfile = viewModel::updateLoftProfile,
                                        onOpenTrophyCabinet = { navController.navigate(IPigeonRoutes.ROUTE_AWARDS) },
                                        onOpenBackupSync = { navController.navigate(IPigeonRoutes.ROUTE_BACKUP) },
                                        onOpenOwnerProAdmin = { navController.navigate(IPigeonRoutes.ROUTE_PRO_ADMIN) },
                                        onRedeemProCode = viewModel::redeemPromoCode,
                                        onRecordReferral = viewModel::recordReferralEarn,
                                        onSwitchAccount = viewModel::switchToAccount,
                                        onCreateAccount = viewModel::saveAndSwitchAccount,
                                        onSubmitBugReport = viewModel::submitBugReport,
                                        onLogOut = viewModel::logOut,
                                        onSignBackIn = viewModel::signBackIn,
                                        onNotifySuccess = viewModel::notifySuccess,
                                        onNotifyError = viewModel::notifyError
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_MY_PIGEONS) {
                                    LoftScreen(
                                        loftProfile = loftProfile,
                                        summary = summary,
                                        pigeons = filteredPigeons,
                                        searchQuery = searchQuery,
                                        statusFilter = statusFilter,
                                        sortOrder = sortOrder,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onStatusFilterChange = viewModel::setStatusFilter,
                                        onSortOrderChange = viewModel::setSortOrder,
                                        onPigeonClick = { pid -> navController.navigate(IPigeonRoutes.detailRoute(pid)) },
                                        onAddPigeonClick = {
                                            editingPigeon = null
                                            showPigeonEditor = true
                                        },
                                        onReleaseBirdsClick = {
                                            if (summary.inFlightCount > 0) {
                                                navController.navigate(IPigeonRoutes.ROUTE_TRAININGS)
                                            } else {
                                                releasePreselectedBirdId = null
                                                showReleaseDialog = true
                                            }
                                        },
                                        onImportBloodlineJson = viewModel::importBackupJson,
                                        onNotifyError = viewModel::notifyError,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(
                                    route = IPigeonRoutes.ROUTE_PIGEON_DETAIL,
                                    arguments = listOf(navArgument("pigeonId") { type = NavType.LongType })
                                ) { backStackEntry ->
                                    val pigeonId = backStackEntry.arguments?.getLong("pigeonId") ?: 0L
                                    val pigeon by viewModel.observePigeon(pigeonId)
                                        .collectAsStateWithLifecycle(initialValue = pigeons.find { it.id == pigeonId })
                                    val birdFlights by viewModel.observeFlightsForPigeon(pigeonId)
                                        .collectAsStateWithLifecycle(initialValue = emptyList())
                                    val birdHealth by viewModel.observeHealthLogsForPigeon(pigeonId)
                                        .collectAsStateWithLifecycle(initialValue = emptyList())

                                    PigeonDetailScreen(
                                        pigeon = pigeon,
                                        allPigeons = pigeons,
                                        flights = birdFlights,
                                        healthLogs = birdHealth,
                                        loftProfile = loftProfile,
                                        onBack = { navController.popBackStack() },
                                        onEditClick = { bird ->
                                            editingPigeon = bird
                                            showPigeonEditor = true
                                        },
                                        onDeleteConfirm = { bird ->
                                            viewModel.deletePigeon(bird)
                                            navController.popBackStack()
                                        },
                                        onLogFlightClick = { bird ->
                                            releasePreselectedBirdId = bird.id
                                            showReleaseDialog = true
                                        },
                                        onLogHealthClick = { bird ->
                                            healthPreselectedBird = bird
                                            showHealthDialog = true
                                        },
                                        onClockArrival = viewModel::clockArrival,
                                        onOpenPedigree = { id ->
                                            pedigreeFocusBirdId = id
                                            navController.navigate(IPigeonRoutes.ROUTE_PEDIGREE)
                                        },
                                        onNavigateToPigeon = { targetId ->
                                            navController.navigate(IPigeonRoutes.detailRoute(targetId))
                                        }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_PEDIGREE) {
                                    PedigreeScreen(
                                        pigeons = pigeons,
                                        breedingPairs = breedingPairs,
                                        loftProfile = loftProfile,
                                        initialPigeonId = pedigreeFocusBirdId,
                                        onAddPairClick = {
                                            editingPair = null
                                            showPairDialog = true
                                        },
                                        onEditPairClick = { pair ->
                                            editingPair = pair
                                            showPairDialog = true
                                        },
                                        onDeletePairClick = viewModel::deleteBreedingPair,
                                        onOpenPigeonDetail = { pid -> navController.navigate(IPigeonRoutes.detailRoute(pid)) },
                                        onNotifySuccess = viewModel::notifySuccess,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_TRAININGS) {
                                    FlightsScreen(
                                        pigeons = pigeons,
                                        flights = flights,
                                        loftProfile = loftProfile,
                                        onNewReleaseClick = {
                                            releasePreselectedBirdId = null
                                            showReleaseDialog = true
                                        },
                                        onClockArrival = viewModel::clockArrival,
                                        onClockByRing = viewModel::clockArrivalByRing,
                                        onDeleteFlight = viewModel::deleteFlight,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_PERFORMANCE) {
                                    LoftPerformanceScreen(
                                        pigeons = pigeons,
                                        flights = flights,
                                        onStartTrainingClick = { navController.navigate(IPigeonRoutes.ROUTE_TRAININGS) },
                                        onOpenPigeonDetail = { pid -> navController.navigate(IPigeonRoutes.detailRoute(pid)) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_TEAMS) {
                                    RacingTeamsScreen(
                                        teams = teams,
                                        pigeons = pigeons,
                                        onSaveTeam = viewModel::saveTeam,
                                        onDeleteTeam = viewModel::deleteTeam,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_FRIENDS) {
                                    FriendsScreen(
                                        friends = friends,
                                        onAddFriend = viewModel::addFriendRequest,
                                        onUpdateFriendStatus = viewModel::updateFriendStatus,
                                        onRemoveFriend = viewModel::removeFriend,
                                        onOpenFriendlyRaces = { navController.navigate(IPigeonRoutes.ROUTE_FRIENDLY_RACES) },
                                        onOpenLoftDuels = { navController.navigate(IPigeonRoutes.ROUTE_LOFT_DUELS) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_FRIENDLY_RACES) {
                                    FriendlyRacesScreen(
                                        races = friendlyRaces,
                                        pigeons = pigeons,
                                        loftProfile = loftProfile,
                                        onSaveRace = viewModel::saveFriendlyRace,
                                        onJoinByCode = viewModel::joinFriendlyRaceByCode,
                                        onDeleteRace = viewModel::deleteFriendlyRace,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_LOFT_DUELS) {
                                    LoftDuelsScreen(
                                        duels = loftDuels,
                                        friends = friends,
                                        pigeons = pigeons,
                                        onSaveDuel = viewModel::saveLoftDuel,
                                        onClockDuelArrival = viewModel::clockDuelArrival,
                                        onDeleteDuel = viewModel::deleteLoftDuel,
                                        onOpenFriends = { navController.navigate(IPigeonRoutes.ROUTE_FRIENDS) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_MARKETPLACE) {
                                    MarketplaceScreen(
                                        listings = listings,
                                        messages = marketMessages,
                                        pigeons = pigeons,
                                        loftProfile = loftProfile,
                                        onSaveListing = viewModel::saveMarketplaceListing,
                                        onToggleSold = viewModel::toggleListingSold,
                                        onDeleteListing = viewModel::deleteMarketplaceListing,
                                        onSendMessage = viewModel::sendMarketplaceMessage,
                                        onOpenGpsSettings = { navigateTopLevel(IPigeonRoutes.ROUTE_LOFT_PROFILE) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_CALCULATOR) {
                                    SpeedCalculatorScreen(onBack = { navController.popBackStack() })
                                }

                                composable(IPigeonRoutes.ROUTE_BACKUP) {
                                    BackupAndSyncScreen(
                                        loftProfile = loftProfile,
                                        summary = summary,
                                        onSyncNow = viewModel::syncCloudNow,
                                        onGenerateBackupJson = viewModel::generateBackupJson,
                                        onGenerateFlightsCsv = viewModel::generateFlightsCsv,
                                        onImportBackupJson = viewModel::importBackupJson,
                                        onRecordBackupTimestamp = viewModel::recordBackupTimestamp,
                                        onNotifySuccess = viewModel::notifySuccess,
                                        onNotifyError = viewModel::notifyError,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_REPORTS) {
                                    ReportsScreen(
                                        loftProfile = loftProfile,
                                        summary = summary,
                                        pigeons = pigeons,
                                        flights = flights,
                                        listings = listings,
                                        onGenerateFlightsCsv = viewModel::generateFlightsCsv,
                                        onNotifySuccess = viewModel::notifySuccess,
                                        onNotifyError = viewModel::notifyError,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_PRO_ADMIN) {
                                    OwnerProAdminScreen(
                                        loftProfile = loftProfile,
                                        promoCodes = promoCodes,
                                        bugReports = bugReports,
                                        onSetPremiumMode = viewModel::setPremiumMode,
                                        onGenerateCode = viewModel::generatePromoCode,
                                        onToggleRevokeCode = viewModel::toggleRevokePromoCode,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(IPigeonRoutes.ROUTE_AWARDS) {
                                    TrophyCabinetScreen(
                                        awards = awards,
                                        onPersistPhoto = { uri -> viewModel.persistPickedPhoto(uri, "award_photos") },
                                        onSaveAward = viewModel::saveAward,
                                        onDeleteAward = viewModel::deleteAward,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }

                // Green/Red Toast overlay
                StatusToastBanner(
                    toast = activeToast,
                    onDismiss = { activeToast = null },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                )

                // Modals
                if (showPigeonEditor) {
                    PigeonEditorDialog(
                        initialPigeon = editingPigeon,
                        existingPigeons = pigeons,
                        onDismiss = { showPigeonEditor = false },
                        onPersistPhoto = { uri -> viewModel.persistPickedPhoto(uri) },
                        onSave = viewModel::savePigeon
                    )
                }

                if (showReleaseDialog) {
                    NewReleaseDialog(
                        pigeons = pigeons,
                        loftProfile = loftProfile,
                        preselectedPigeonId = releasePreselectedBirdId,
                        onDismiss = { showReleaseDialog = false },
                        onRelease = viewModel::releaseBirds
                    )
                }

                if (showPairDialog) {
                    BreedingPairDialog(
                        initialPair = editingPair,
                        pigeons = pigeons,
                        onDismiss = { showPairDialog = false },
                        onSave = viewModel::saveBreedingPair
                    )
                }

                if (showHealthDialog) {
                    HealthLogDialog(
                        pigeons = pigeons,
                        preselectedPigeon = healthPreselectedBird,
                        onDismiss = { showHealthDialog = false },
                        onSave = viewModel::saveHealthLog
                    )
                }
            }
        }
    }
}
