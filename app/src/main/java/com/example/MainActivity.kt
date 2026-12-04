package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AdminPreferencesRepository
import com.example.data.local.YaHalyavaDatabase
import com.example.data.local.YaHalyavaRepository
import com.example.ui.PortalText
import com.example.ui.YaHalyavaViewModel
import com.example.ui.screens.AdminAuthScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.DealDetailScreen
import com.example.ui.screens.PortalHomeScreen
import com.example.ui.screens.SavedDealsScreen
import com.example.ui.theme.YaHalyavaTheme

object Routes {
    const val HOME = "portal_home"
    const val SAVED = "saved_deals"
    const val DETAIL = "deal_detail/{dealId}"
    const val ADMIN = "admin_panel"

    fun detail(dealId: Long): String = "deal_detail/$dealId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = YaHalyavaDatabase.getInstance(applicationContext)
        val repository = YaHalyavaRepository(db.dealDao(), db.adPlacementDao())
        val adminPrefs = AdminPreferencesRepository(applicationContext)

        setContent {
            YaHalyavaTheme {
                val vm: YaHalyavaViewModel = viewModel(
                    factory = YaHalyavaViewModel.Factory(repository, adminPrefs)
                )
                YaHalyavaApp(viewModel = vm)
            }
        }
    }
}

@Composable
fun YaHalyavaApp(viewModel: YaHalyavaViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredDeals by viewModel.filteredDeals.collectAsStateWithLifecycle()
    val featuredDeals by viewModel.featuredDeals.collectAsStateWithLifecycle()
    val bookmarkedDeals by viewModel.bookmarkedDeals.collectAsStateWithLifecycle()
    val activeAds by viewModel.activeAds.collectAsStateWithLifecycle()

    val isAdminAuthenticated by viewModel.isAdminAuthenticated.collectAsStateWithLifecycle()
    val adminEmail by viewModel.adminEmail.collectAsStateWithLifecycle()
    val authErrorKey by viewModel.authErrorKey.collectAsStateWithLifecycle()
    val recoveryState by viewModel.recoveryState.collectAsStateWithLifecycle()
    val allDealsAdmin by viewModel.allDealsForAdmin.collectAsStateWithLifecycle()
    val allAdsAdmin by viewModel.allAdsForAdmin.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in listOf(Routes.HOME, Routes.SAVED, Routes.ADMIN)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = currentRoute == Routes.HOME,
                            onClick = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                                    contentDescription = null
                                )
                            },
                            label = { Text(PortalText.tr(language, "Deals", "Акции")) },
                            modifier = Modifier.testTag("nav_home")
                        )
                        NavigationBarItem(
                            selected = currentRoute == Routes.SAVED,
                            onClick = {
                                navController.navigate(Routes.SAVED) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.SAVED) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            label = { Text(PortalText.tr(language, "Gemerkte", "Избранное")) },
                            modifier = Modifier.testTag("nav_saved")
                        )
                        NavigationBarItem(
                            selected = currentRoute == Routes.ADMIN,
                            onClick = {
                                navController.navigate(Routes.ADMIN) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.ADMIN) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null
                                )
                            },
                            label = { Text("Admin") },
                            modifier = Modifier.testTag("nav_admin")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationRailItem(
                            selected = currentRoute == Routes.HOME,
                            onClick = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                                    contentDescription = null
                                )
                            },
                            label = { Text(PortalText.tr(language, "Deals", "Акции")) }
                        )
                        NavigationRailItem(
                            selected = currentRoute == Routes.SAVED,
                            onClick = {
                                navController.navigate(Routes.SAVED) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.SAVED) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            label = { Text(PortalText.tr(language, "Gemerkte", "Избранное")) }
                        )
                        NavigationRailItem(
                            selected = currentRoute == Routes.ADMIN,
                            onClick = {
                                navController.navigate(Routes.ADMIN) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.ADMIN) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null
                                )
                            },
                            label = { Text("Admin") }
                        )
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        PortalHomeScreen(
                            language = language,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            deals = filteredDeals,
                            featuredDeals = featuredDeals,
                            activeAds = activeAds,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onCategorySelected = viewModel::selectCategory,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onDealClick = { deal ->
                                navController.navigate(Routes.detail(deal.id))
                            },
                            onBookmarkClick = viewModel::toggleBookmark,
                            onAdClick = { ad -> viewModel.recordAdClick(ad.id) },
                            onOpenAdmin = {
                                navController.navigate(Routes.ADMIN) {
                                    launchSingleTop = true
                                }
                            },
                            onShowMessage = viewModel::postStatusMessage
                        )
                    }

                    composable(Routes.SAVED) {
                        SavedDealsScreen(
                            language = language,
                            bookmarkedDeals = bookmarkedDeals,
                            onDealClick = { deal ->
                                navController.navigate(Routes.detail(deal.id))
                            },
                            onBookmarkClick = viewModel::toggleBookmark,
                            onShowMessage = viewModel::postStatusMessage
                        )
                    }

                    composable(
                        route = Routes.DETAIL,
                        arguments = listOf(navArgument("dealId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val dealId = backStackEntry.arguments?.getLong("dealId") ?: 0L
                        val deal by viewModel.observeDeal(dealId)
                            .collectAsStateWithLifecycle(initialValue = null)
                        DealDetailScreen(
                            deal = deal,
                            language = language,
                            activeAds = activeAds,
                            onBack = { navController.popBackStack() },
                            onViewRecorded = viewModel::recordDealView,
                            onBookmarkToggle = viewModel::toggleBookmark,
                            onAdClick = { ad -> viewModel.recordAdClick(ad.id) },
                            onShowMessage = viewModel::postStatusMessage
                        )
                    }

                    composable(Routes.ADMIN) {
                        if (!isAdminAuthenticated) {
                            AdminAuthScreen(
                                language = language,
                                registeredEmail = adminEmail,
                                authErrorKey = authErrorKey,
                                recoveryState = recoveryState,
                                onLogin = viewModel::loginAdmin,
                                onClearAuthError = viewModel::clearAuthError,
                                onStartRecovery = viewModel::startPasswordRecovery,
                                onConfirmRecovery = viewModel::confirmPasswordRecovery,
                                onResetRecovery = viewModel::resetRecoveryState,
                                onBack = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.HOME) { inclusive = true }
                                    }
                                }
                            )
                        } else {
                            AdminDashboardScreen(
                                language = language,
                                adminEmail = adminEmail,
                                deals = allDealsAdmin,
                                ads = allAdsAdmin,
                                onBackToPortal = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.HOME) { inclusive = true }
                                    }
                                },
                                onLogout = viewModel::logoutAdmin,
                                onSetLanguage = viewModel::setLanguage,
                                onSaveDeal = viewModel::saveDeal,
                                onDeleteDeal = viewModel::deleteDeal,
                                onSaveAd = viewModel::saveAd,
                                onDeleteAd = viewModel::deleteAd,
                                onChangePassword = viewModel::changeAdminPassword,
                                onUpdateEmail = viewModel::updateAdminEmail,
                                onShowMessage = viewModel::postStatusMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
