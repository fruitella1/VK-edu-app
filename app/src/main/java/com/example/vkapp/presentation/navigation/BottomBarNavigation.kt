package com.example.vkapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.vkapp.R

@Composable
fun BottomBarNavigation(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            icon = {
                Icon(Icons.Default.Apps, contentDescription = null)
            },
            label = { Text(stringResource(R.string.catalog_tab)) },
            selected = currentRoute == APP_LIST_SCREEN,
            onClick = {
                if (currentRoute != APP_LIST_SCREEN) {
                    navController.navigateToTab(APP_LIST_SCREEN)
                }
            },
        )

        NavigationBarItem(
            icon = {
                Icon(Icons.Default.Favorite, contentDescription = null)
            },
            label = { Text(stringResource(R.string.wishlist_title)) },
            selected = currentRoute == WISHLIST_SCREEN,
            onClick = {
                if (currentRoute != WISHLIST_SCREEN) {
                    navController.navigateToTab(WISHLIST_SCREEN)
                }
            },
        )
    }
}

private fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}