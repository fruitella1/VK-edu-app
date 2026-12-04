package com.example.vkapp.presentation.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.vkapp.R
import com.example.vkapp.presentation.screens.AppCardScreen
import com.example.vkapp.presentation.screens.AppListScreen
import com.example.vkapp.presentation.screens.InstalledAppsScreen
import com.example.vkapp.presentation.screens.WishlistScreen
import com.example.vkapp.presentation.state.AppDetailsUiState
import com.example.vkapp.presentation.state.AppListUiState
import com.example.vkapp.presentation.viewmodel.AppCardViewModel
import com.example.vkapp.presentation.viewmodel.AppListViewModel
import com.example.vkapp.presentation.viewmodel.InstalledAppsViewModel
import com.example.vkapp.presentation.viewmodel.WishlistViewModel

@Composable
fun AppNavigation(viewModel: AppListViewModel) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val installedAppsViewModel: InstalledAppsViewModel = hiltViewModel()
    val installedApps by installedAppsViewModel.apps.collectAsStateWithLifecycle()
    val installationProgress by
    installedAppsViewModel.installationProgress.collectAsStateWithLifecycle()

    val installedAppIds = remember(installedApps) {
        installedApps.map { it.id }.toSet()
    }

    fun openAppCard(appId: String) {
        navController.navigate("$APP_CARD_SCREEN/${Uri.encode(appId)}")
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentRoute == APP_LIST_SCREEN || currentRoute == WISHLIST_SCREEN) {
                BottomBarNavigation(navController = navController)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = APP_LIST_SCREEN,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable(route = APP_LIST_SCREEN) {
                AppListScreen(
                    onAppClick = { index ->
                        val app = (state as? AppListUiState.Success)
                            ?.apps
                            ?.getOrNull(index)

                        if (app != null) {
                            openAppCard(app.id)
                        }
                    },
                    onToolBarClick = viewModel::onToolBarClick,
                    onInstalledAppsClick = {
                        navController.navigate(INSTALLED_APPS_SCREEN) {
                            launchSingleTop = true
                        }
                    },
                    events = viewModel.events,
                    state = state,
                    installedAppIds = installedAppIds,
                    installationProgress = installationProgress,
                    onInstallClick = installedAppsViewModel::onInstallClick,
                    onUninstallClick = installedAppsViewModel::onUninstallClick,
                )
            }

            composable(route = WISHLIST_SCREEN) { wishlistEntry ->
                val wishlistViewModel: WishlistViewModel = hiltViewModel(wishlistEntry)
                val wishlistApps by wishlistViewModel.apps.collectAsStateWithLifecycle()

                WishlistScreen(
                    appList = wishlistApps,
                    onAppClick = ::openAppCard,
                    ratings = (state as? AppListUiState.Success)?.ratings.orEmpty(),
                )
            }

            composable(route = INSTALLED_APPS_SCREEN) {
                InstalledAppsScreen(
                    apps = installedApps,
                    onAppClick = ::openAppCard,
                    onUninstallClick = installedAppsViewModel::onUninstallClick,
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(
                route = APP_CARD_SCREEN_ROUTE,
                arguments = listOf(
                    navArgument(APP_ID) {
                        type = NavType.StringType
                    },
                ),
            ) { cardEntry ->
                val appCardViewModel: AppCardViewModel = hiltViewModel(cardEntry)
                val installState by appCardViewModel.installState.collectAsStateWithLifecycle()
                val appDetails by appCardViewModel.appDetails.collectAsStateWithLifecycle()

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    when (val details = appDetails) {
                        AppDetailsUiState.Loading -> CircularProgressIndicator()

                        AppDetailsUiState.NotFound ->
                            Text(stringResource(R.string.app_not_found))

                        AppDetailsUiState.Error ->
                            Text(stringResource(R.string.error_message))

                        is AppDetailsUiState.Content -> AppCardScreen(
                            appList = (state as? AppListUiState.Success)?.apps.orEmpty(),
                            appInfo = details.app,
                            installState = installState,
                            onInstallClick = appCardViewModel::onInstallClick,
                            onBackClick = { navController.popBackStack() },
                            onShowCaseClick = { navController.popBackStack() },
                            onWishListClick = appCardViewModel::onWishListClick,
                        )
                    }
                }
            }
        }
    }
}

internal const val APP_LIST_SCREEN = "AppListScreen"
internal const val WISHLIST_SCREEN = "WishlistScreen"
private const val INSTALLED_APPS_SCREEN = "InstalledAppsScreen"
private const val APP_CARD_SCREEN = "AppCardScreen"
private const val APP_ID = "appId"
private const val APP_CARD_SCREEN_ROUTE = "$APP_CARD_SCREEN/{$APP_ID}"