package me.preonic.clearline.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import me.preonic.clearline.ui.screens.GoalsScreen
import me.preonic.clearline.ui.screens.HealthTimelineScreen
import me.preonic.clearline.ui.screens.HomeScreen
import me.preonic.clearline.ui.screens.JournalScreen
import me.preonic.clearline.ui.screens.LearnScreen
import me.preonic.clearline.ui.screens.OnboardingScreen
import me.preonic.clearline.ui.screens.SettingsScreen
import me.preonic.clearline.ui.screens.SosToolkitScreen
import me.preonic.clearline.ui.theme.WarmCoral
import me.preonic.clearline.ui.viewmodel.ClearlineUiEvent
import me.preonic.clearline.ui.viewmodel.ClearlineUiState
import me.preonic.clearline.ui.viewmodel.ClearlineViewModel

object ClearlineRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val HEALTH = "health"
    const val JOURNAL = "journal"
    const val GOALS = "goals"
    const val LEARN = "learn"
    const val SOS = "sos"
    const val SETTINGS = "settings"
}

private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val mainTabs = listOf(
    BottomTab(ClearlineRoutes.HOME, "Home", Icons.Default.Home),
    BottomTab(ClearlineRoutes.HEALTH, "Health", Icons.Default.Favorite),
    BottomTab(ClearlineRoutes.JOURNAL, "Journal", Icons.Default.Book),
    BottomTab(ClearlineRoutes.GOALS, "Goals", Icons.Default.EmojiEvents),
    BottomTab(ClearlineRoutes.LEARN, "Learn", Icons.Default.MenuBook)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClearlineAppShell(
    viewModel: ClearlineViewModel,
    uiState: ClearlineUiState,
    openSosDirectly: Boolean,
    onConsumedSosDeepLink: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var badgeDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ClearlineUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is ClearlineUiEvent.BadgeUnlocked -> badgeDialog = event.title to event.description
            }
        }
    }

    LaunchedEffect(openSosDirectly, uiState.preferences.profile.onboardingCompleted) {
        if (openSosDirectly && uiState.preferences.profile.onboardingCompleted) {
            navController.navigate(ClearlineRoutes.SOS) { launchSingleTop = true }
            onConsumedSosDeepLink()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isMainTab = mainTabs.any { it.route == currentRoute }

    val startDestination = if (uiState.preferences.profile.onboardingCompleted) {
        ClearlineRoutes.HOME
    } else {
        ClearlineRoutes.ONBOARDING
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (isMainTab) {
                TopAppBar(
                    title = {
                        Text(
                            text = mainTabs.firstOrNull { it.route == currentRoute }?.label ?: "Clearline",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate(ClearlineRoutes.SETTINGS) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Open Settings")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (isMainTab) {
                NavigationBar {
                    mainTabs.forEach { tab ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (isMainTab) {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(ClearlineRoutes.SOS) },
                    containerColor = WarmCoral,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Shield, contentDescription = "Open SOS Craving Toolkit") },
                    text = { Text("SOS") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ClearlineRoutes.ONBOARDING) {
                OnboardingScreen(
                    initialProfile = uiState.preferences.profile,
                    onAttachPhoto = viewModel::attachMotivationPhoto,
                    onComplete = { completedProfile ->
                        viewModel.saveProfile(completedProfile.copy(onboardingCompleted = true))
                        navController.navigate(ClearlineRoutes.HOME) {
                            popUpTo(ClearlineRoutes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(ClearlineRoutes.HOME) {
                HomeScreen(
                    uiState = uiState,
                    onCommitPledge = viewModel::commitDailyPledge,
                    onSaveEveningReflection = viewModel::saveEveningReflection,
                    onLogTaperSmoke = viewModel::logTaperSmoke,
                    onOpenHealth = { navController.navigate(ClearlineRoutes.HEALTH) },
                    onOpenSos = { navController.navigate(ClearlineRoutes.SOS) }
                )
            }
            composable(ClearlineRoutes.HEALTH) {
                HealthTimelineScreen(uiState = uiState)
            }
            composable(ClearlineRoutes.JOURNAL) {
                JournalScreen(
                    uiState = uiState,
                    onLogCraving = viewModel::logCraving,
                    onDeleteCraving = viewModel::deleteCraving,
                    onLogSingleSlip = viewModel::logSingleSlip,
                    onFullReset = viewModel::performFullReset,
                    onAddCustomTrigger = viewModel::addCustomTrigger
                )
            }
            composable(ClearlineRoutes.GOALS) {
                GoalsScreen(
                    uiState = uiState,
                    onAddReward = viewModel::addReward,
                    onToggleClaim = viewModel::toggleClaimReward,
                    onDeleteReward = viewModel::deleteReward
                )
            }
            composable(ClearlineRoutes.LEARN) {
                LearnScreen(
                    uiState = uiState,
                    onToggleRead = viewModel::toggleLessonRead,
                    onToggleBookmark = viewModel::toggleLessonBookmark,
                    onCompleteChallenge = viewModel::completeTodayChallenge
                )
            }
            composable(ClearlineRoutes.SOS) {
                SosToolkitScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onDefeatedCraving = { toolName ->
                        viewModel.logCraving(
                            intensity = 7,
                            triggers = listOf("SOS Emergency"),
                            mood = 3,
                            copingTool = toolName,
                            note = "Defeated craving using SOS Toolkit",
                            outcome = me.preonic.clearline.domain.model.CravingOutcome.RESISTED
                        )
                    }
                )
            }
            composable(ClearlineRoutes.SETTINGS) {
                SettingsScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onEditProfile = { navController.navigate(ClearlineRoutes.ONBOARDING) }
                )
            }
        }
    }

    badgeDialog?.let { (title, desc) ->
        AlertDialog(
            onDismissRequest = { badgeDialog = null },
            title = { Text("Achievement Unlocked") },
            text = { Text("$title\n\n$desc") },
            confirmButton = {
                TextButton(onClick = { badgeDialog = null }) { Text("Awesome") }
            }
        )
    }
}
