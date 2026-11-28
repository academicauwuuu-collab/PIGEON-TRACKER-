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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.HealthLogDialog
import com.example.ui.components.NewReleaseDialog
import com.example.ui.components.PigeonEditorDialog
import com.example.ui.screens.FlightsScreen
import com.example.ui.screens.LoftScreen
import com.example.ui.screens.LoftToolsScreen
import com.example.ui.screens.PedigreeScreen
import com.example.ui.screens.PigeonDetailScreen
import com.example.ui.theme.IPigeonDataTheme

object IPigeonRoutes {
    const val ROUTE_LOFT = "loft"
    const val ROUTE_FLIGHTS = "flights"
    const val ROUTE_PEDIGREE = "pedigree"
    const val ROUTE_TOOLS = "tools"
    const val ROUTE_PIGEON_DETAIL = "pigeon_detail/{pigeonId}"

    fun detailRoute(pigeonId: Long) = "pigeon_detail/$pigeonId"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelItems = listOf(
    TopLevelNavItem(
        route = IPigeonRoutes.ROUTE_LOFT,
        label = "Loft",
        selectedIcon = Icons.Rounded.Pets,
        unselectedIcon = Icons.Outlined.Pets,
        testTag = "nav_tab_loft"
    ),
    TopLevelNavItem(
        route = IPigeonRoutes.ROUTE_FLIGHTS,
        label = "Flights",
        selectedIcon = Icons.Rounded.FlightTakeoff,
        unselectedIcon = Icons.Outlined.FlightTakeoff,
        testTag = "nav_tab_flights"
    ),
    TopLevelNavItem(
        route = IPigeonRoutes.ROUTE_PEDIGREE,
        label = "Pedigree",
        selectedIcon = Icons.Rounded.AccountTree,
        unselectedIcon = Icons.Outlined.AccountTree,
        testTag = "nav_tab_pedigree"
    ),
    TopLevelNavItem(
        route = IPigeonRoutes.ROUTE_TOOLS,
        label = "Tools",
        selectedIcon = Icons.Rounded.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_tab_tools"
    )
)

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
        val snackbarHostState = remember { SnackbarHostState() }

        val pigeons by viewModel.allPigeons.collectAsStateWithLifecycle()
        val filteredPigeons by viewModel.filteredPigeonsWithStats.collectAsStateWithLifecycle()
        val flights by viewModel.allFlights.collectAsStateWithLifecycle()
        val breedingPairs by viewModel.allBreedingPairs.collectAsStateWithLifecycle()
        val healthLogs by viewModel.allHealthLogs.collectAsStateWithLifecycle()
        val summary by viewModel.loftSummary.collectAsStateWithLifecycle()
        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
        val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
        val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

        // Dialog states
        var editingPigeon by remember { mutableStateOf<PigeonEntity?>(null) }
        var showPigeonEditor by remember { mutableStateOf(false) }

        var showReleaseDialog by remember { mutableStateOf(false) }
        var releasePreselectedBirdId by remember { mutableStateOf<Long?>(null) }

        var showPairDialog by remember { mutableStateOf(false) }
        var editingPair by remember { mutableStateOf<BreedingPairEntity?>(null) }

        var showHealthDialog by remember { mutableStateOf(false) }
        var healthPreselectedBird by remember { mutableStateOf<PigeonEntity?>(null) }

        var pedigreeFocusBirdId by remember { mutableStateOf<Long?>(null) }

        LaunchedEffect(Unit) {
            viewModel.snackbarEvents.collect { msg ->
                snackbarHostState.showSnackbar(msg)
            }
        }

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val isTopLevel = TopLevelItems.any { it.route == currentRoute }

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && isTopLevel) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TopLevelItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        if (item.route == IPigeonRoutes.ROUTE_FLIGHTS && summary.inFlightCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge { Text("${summary.inFlightCount}") }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentRoute == IPigeonRoutes.ROUTE_LOFT) {
                        FloatingActionButton(
                            onClick = {
                                editingPigeon = null
                                showPigeonEditor = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_pigeon")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add Pigeon")
                        }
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
                            TopLevelItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        if (item.route == IPigeonRoutes.ROUTE_FLIGHTS && summary.inFlightCount > 0) {
                                            BadgedBox(
                                                badge = { Badge { Text("${summary.inFlightCount}") } }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = IPigeonRoutes.ROUTE_LOFT
                        ) {
                            composable(IPigeonRoutes.ROUTE_LOFT) {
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
                                    onPigeonClick = { pigeonId ->
                                        navController.navigate(IPigeonRoutes.detailRoute(pigeonId))
                                    },
                                    onAddPigeonClick = {
                                        editingPigeon = null
                                        showPigeonEditor = true
                                    },
                                    onReleaseBirdsClick = {
                                        if (summary.inFlightCount > 0) {
                                            navigateTopLevel(IPigeonRoutes.ROUTE_FLIGHTS)
                                        } else {
                                            releasePreselectedBirdId = null
                                            showReleaseDialog = true
                                        }
                                    }
                                )
                            }

                            composable(IPigeonRoutes.ROUTE_FLIGHTS) {
                                FlightsScreen(
                                    pigeons = pigeons,
                                    flights = flights,
                                    loftProfile = loftProfile,
                                    onNewReleaseClick = {
                                        releasePreselectedBirdId = null
                                        showReleaseDialog = true
                                    },
                                    onClockArrival = viewModel::clockArrival,
                                    onDeleteFlight = viewModel::deleteFlight
                                )
                            }

                            composable(IPigeonRoutes.ROUTE_PEDIGREE) {
                                PedigreeScreen(
                                    pigeons = pigeons,
                                    breedingPairs = breedingPairs,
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
                                    onOpenPigeonDetail = { pigeonId ->
                                        navController.navigate(IPigeonRoutes.detailRoute(pigeonId))
                                    }
                                )
                            }

                            composable(IPigeonRoutes.ROUTE_TOOLS) {
                                LoftToolsScreen(
                                    loftProfile = loftProfile,
                                    summary = summary,
                                    healthLogs = healthLogs,
                                    onSaveLoftProfile = viewModel::updateLoftProfile,
                                    onAddHealthLogClick = {
                                        healthPreselectedBird = null
                                        showHealthDialog = true
                                    },
                                    onDeleteHealthLog = viewModel::deleteHealthLog,
                                    onGenerateBackupJson = viewModel::generateBackupJson,
                                    onGenerateFlightsCsv = viewModel::generateFlightsCsv,
                                    onImportBackupJson = viewModel::importBackupJson,
                                    onNotify = viewModel::notifyMessage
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
                                        navigateTopLevel(IPigeonRoutes.ROUTE_PEDIGREE)
                                    },
                                    onNavigateToPigeon = { targetId ->
                                        navController.navigate(IPigeonRoutes.detailRoute(targetId))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Modals
            if (showPigeonEditor) {
                PigeonEditorDialog(
                    initialPigeon = editingPigeon,
                    existingPigeons = pigeons,
                    onDismiss = { showPigeonEditor = false },
                    onPersistPhoto = viewModel::persistPickedPhoto,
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
