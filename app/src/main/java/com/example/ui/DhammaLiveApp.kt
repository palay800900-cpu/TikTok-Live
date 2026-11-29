package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.SettingsInputAntenna
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.DhammaHallStage
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.StreamLogScreen
import com.example.ui.theme.LocalDhammaColors
import com.example.viewmodel.LiveViewModel

const val ROUTE_STAGE = "stage"
const val ROUTE_ANALYTICS = "analytics"
const val ROUTE_STREAM_LOG = "stream_log"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun DhammaLiveApp(
    viewModel: LiveViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_STAGE
    val colors = LocalDhammaColors.current

    val destinations = listOf(
        NavDestination(
            route = ROUTE_STAGE,
            labelRes = R.string.nav_live_hall,
            selectedIcon = Icons.Filled.LiveTv,
            unselectedIcon = Icons.Outlined.LiveTv,
            testTag = "nav_tab_stage"
        ),
        NavDestination(
            route = ROUTE_ANALYTICS,
            labelRes = R.string.nav_analytics,
            selectedIcon = Icons.Filled.Analytics,
            unselectedIcon = Icons.Outlined.Analytics,
            testTag = "nav_tab_analytics"
        ),
        NavDestination(
            route = ROUTE_STREAM_LOG,
            labelRes = R.string.nav_stream_log,
            selectedIcon = Icons.Filled.SettingsInputAntenna,
            unselectedIcon = Icons.Outlined.SettingsInputAntenna,
            testTag = "nav_tab_stream_log"
        )
    )

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = colors.teakDeepest,
            bottomBar = {
                if (!useRail && !(currentRoute == ROUTE_STAGE && uiState.cleanStageMode)) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = colors.teakDeepest,
                        contentColor = colors.goldPale
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (dest.route == ROUTE_ANALYTICS && uiState.stats.totalGifts > 0) {
                                                Badge(containerColor = colors.giftRose) {
                                                    Text("${uiState.stats.totalGifts}")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.teakDeepest,
                                    selectedTextColor = colors.goldLight,
                                    indicatorColor = colors.goldRadiant,
                                    unselectedIconColor = colors.goldPale.copy(alpha = 0.68f),
                                    unselectedTextColor = colors.goldPale.copy(alpha = 0.68f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !(currentRoute == ROUTE_STAGE && uiState.cleanStageMode)) {
                    NavigationRail(
                        containerColor = colors.teakDeepest,
                        contentColor = colors.goldPale
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.teakDeepest,
                                    selectedTextColor = colors.goldLight,
                                    indicatorColor = colors.goldRadiant,
                                    unselectedIconColor = colors.goldPale.copy(alpha = 0.68f),
                                    unselectedTextColor = colors.goldPale.copy(alpha = 0.68f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_STAGE,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_STAGE) {
                        DhammaHallStage(
                            uiState = uiState,
                            onSimulateEvent = viewModel::simulateEvent,
                            onManualSubmit = viewModel::submitManualViewer,
                            onToggleControls = viewModel::toggleControlsOverlay,
                            onToggleCleanStage = viewModel::toggleCleanStageMode,
                            onToggleChime = viewModel::setChimeEnabled,
                            onToggleDemoMode = viewModel::toggleAutoDemoStream,
                            onClearHall = viewModel::clearHall
                        )
                    }
                    composable(ROUTE_ANALYTICS) {
                        AnalyticsScreen(
                            uiState = uiState,
                            onResetStats = viewModel::resetStatistics
                        )
                    }
                    composable(ROUTE_STREAM_LOG) {
                        StreamLogScreen(
                            uiState = uiState,
                            onConnect = viewModel::connect,
                            onDisconnect = viewModel::disconnect,
                            onToggleAutoReconnect = viewModel::setAutoReconnect,
                            onToggleChime = viewModel::setChimeEnabled,
                            onToggleDemoMode = viewModel::toggleAutoDemoStream,
                            onSelectFilter = viewModel::setEventFilter
                        )
                    }
                }
            }
        }
    }
}
