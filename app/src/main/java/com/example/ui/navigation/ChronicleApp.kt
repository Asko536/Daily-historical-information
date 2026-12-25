package com.example.ui.navigation

import android.net.Uri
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SurpriseDetailScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.viewmodel.ChronicleViewModel

const val ROUTE_TODAY = "today"
const val ROUTE_EXPLORE = "explore"
const val ROUTE_SAVED = "saved"
const val ROUTE_DETAIL_PATTERN = "detail/{surpriseId}"

fun detailRoute(surpriseId: String): String = "detail/${Uri.encode(surpriseId)}"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    NavDestination(
        route = ROUTE_TODAY,
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_today",
    ),
    NavDestination(
        route = ROUTE_EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_explore",
    ),
    NavDestination(
        route = ROUTE_SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_tab_saved",
    ),
)

@Composable
fun ChronicleApp(viewModel: ChronicleViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute in setOf(ROUTE_TODAY, ROUTE_EXPLORE, ROUTE_SAVED)

    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    var showSettings by remember { mutableStateOf(false) }

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val unlockedCount by viewModel.unlockedCount.collectAsStateWithLifecycle()
    val bookmarkedCount by viewModel.bookmarkedCount.collectAsStateWithLifecycle()

    val featuredSurprise by viewModel.featuredSurprise.collectAsStateWithLifecycle()
    val isTodayRevealed by viewModel.isTodayRevealed.collectAsStateWithLifecycle()
    val todayStatus by viewModel.todayStatus.collectAsStateWithLifecycle()
    val todayCategory by viewModel.todayCategoryFilter.collectAsStateWithLifecycle()
    val todayOtherSurprises by viewModel.todayFilteredSurprises.collectAsStateWithLifecycle()

    val exploreDate by viewModel.exploreDate.collectAsStateWithLifecycle()
    val exploreStatus by viewModel.exploreStatus.collectAsStateWithLifecycle()
    val exploreCategory by viewModel.exploreCategoryFilter.collectAsStateWithLifecycle()
    val exploreQuery by viewModel.exploreQuery.collectAsStateWithLifecycle()
    val exploreSurprises by viewModel.exploreFilteredSurprises.collectAsStateWithLifecycle()

    val allBookmarked by viewModel.allBookmarked.collectAsStateWithLifecycle()
    val filteredBookmarked by viewModel.filteredBookmarked.collectAsStateWithLifecycle()
    val savedQuery by viewModel.savedQuery.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMessage) {
        val message = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelChrome && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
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
                if (showTopLevelChrome && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_TODAY,
                    ) {
                        composable(ROUTE_TODAY) {
                            TodayScreen(
                                dateHeader = viewModel.todayFormattedHeader,
                                featuredSurprise = featuredSurprise,
                                isRevealed = isTodayRevealed,
                                streakCount = prefs.currentStreak,
                                status = todayStatus,
                                selectedCategory = todayCategory,
                                otherSurprises = todayOtherSurprises,
                                onBreakSeal = { viewModel.breakTodaySeal() },
                                onDrawAnother = { viewModel.drawAnotherSurprise() },
                                onRefresh = { viewModel.refreshToday(forceRefresh = true) },
                                onOpenSettings = { showSettings = true },
                                onSelectCategory = { viewModel.selectTodayCategory(it) },
                                onOpenDetail = { id -> navController.navigate(detailRoute(id)) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                            )
                        }

                        composable(ROUTE_EXPLORE) {
                            ExploreScreen(
                                selectedDate = exploreDate,
                                status = exploreStatus,
                                surprises = exploreSurprises,
                                selectedCategory = exploreCategory,
                                searchQuery = exploreQuery,
                                onShiftDate = { viewModel.shiftExploreDate(it) },
                                onSelectDate = { viewModel.selectExploreDate(it) },
                                onRetry = { viewModel.refreshExploreDate() },
                                onSelectCategory = { viewModel.selectExploreCategory(it) },
                                onUpdateQuery = { viewModel.updateExploreQuery(it) },
                                onOpenDetail = { id -> navController.navigate(detailRoute(id)) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                            )
                        }

                        composable(ROUTE_SAVED) {
                            SavedScreen(
                                streakCount = prefs.currentStreak,
                                unlockedCount = unlockedCount,
                                bookmarkedCount = bookmarkedCount,
                                savedSurprises = filteredBookmarked,
                                hasAnyBookmarks = allBookmarked.isNotEmpty(),
                                searchQuery = savedQuery,
                                onUpdateQuery = { viewModel.updateSavedQuery(it) },
                                onOpenSettings = { showSettings = true },
                                onGoToToday = { navigateToTab(ROUTE_TODAY) },
                                onOpenDetail = { id -> navController.navigate(detailRoute(id)) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                            )
                        }

                        composable(
                            route = ROUTE_DETAIL_PATTERN,
                            arguments = listOf(navArgument("surpriseId") { type = NavType.StringType }),
                        ) { entry ->
                            val rawId = entry.arguments?.getString("surpriseId").orEmpty()
                            val surpriseId = Uri.decode(rawId)
                            val detailFlow = remember(surpriseId) { viewModel.observeSurpriseById(surpriseId) }
                            val surprise by detailFlow.collectAsStateWithLifecycle(initialValue = null)

                            LaunchedEffect(surpriseId) {
                                if (surpriseId.isNotEmpty()) {
                                    viewModel.markDetailViewed(surpriseId)
                                }
                            }

                            SurpriseDetailScreen(
                                surprise = surprise,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            currentThemeMode = prefs.themeMode,
            onSelectTheme = { viewModel.setThemeMode(it) },
            onClearCache = { viewModel.clearBrowseCache() },
            onDismiss = { showSettings = false },
        )
    }
}
