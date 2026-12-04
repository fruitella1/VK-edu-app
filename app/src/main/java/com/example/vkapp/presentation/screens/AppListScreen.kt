package com.example.vkapp.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.vkapp.R
import com.example.vkapp.presentation.events.AppListEvent
import com.example.vkapp.presentation.items.AppListItem
import com.example.vkapp.presentation.state.AppListUiState
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    onAppClick: (Int) -> Unit,
    onToolBarClick: () -> Unit,
    onInstalledAppsClick: () -> Unit,
    events: Flow<AppListEvent>,
    state: AppListUiState,
    installedAppIds: Set<String>,
    installationProgress: Map<String, Int>,
    onInstallClick: (String) -> Unit,
    onUninstallClick: (String) -> Unit,
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val snackBarText = stringResource(R.string.snack_bar_text)

    LaunchedEffect(events, snackBarText) {
        events.collect {
            snackBarHostState.showSnackbar(snackBarText)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.vk_app_catalog))
                },
                navigationIcon = {
                    Image(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        painter = painterResource(R.drawable.vk_icon),
                        contentDescription = stringResource(R.string.apps_catalog),
                    )
                },
                actions = {
                    IconButton(onClick = onInstalledAppsClick) {
                        Icon(
                            imageVector = Icons.Filled.Apps,
                            contentDescription = stringResource(R.string.installed_apps_title),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.clickable(onClick = onToolBarClick),
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState)
        },
    ) { paddingValues ->
        when (state) {
            is AppListUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.padding(paddingValues),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(state.apps, key = { _, app -> app.id }) { index, app ->
                        val progress = installationProgress[app.id]
                        val canUninstall = progress == null && app.id in installedAppIds

                        AppListItem(
                            onClick = { onAppClick(index) },
                            app = app,
                            rating = state.ratings[app.id],
                            action = {
                                val icon = when {
                                    progress == 100 -> Icons.Filled.HourglassEmpty
                                    progress != null -> Icons.Filled.Close
                                    canUninstall -> Icons.Filled.Delete
                                    else -> Icons.Filled.Download
                                }

                                val description = when {
                                    progress == 100 ->
                                        stringResource(R.string.install_finishing)

                                    progress != null ->
                                        stringResource(R.string.install_in_progress, progress)

                                    canUninstall ->
                                        stringResource(R.string.uninstall_app, app.name)

                                    else ->
                                        stringResource(R.string.not_installed_app)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (progress != null && progress < 100) {
                                        Text(
                                            text = "$progress%",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }

                                    IconButton(
                                        enabled = progress != 100,
                                        onClick = {
                                            if (canUninstall) {
                                                onUninstallClick(app.id)
                                            } else {
                                                onInstallClick(app.id)
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = description,
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            }

            AppListUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.loading_text),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(modifier = Modifier.width(200.dp))
                    }
                }
            }

            is AppListUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = stringResource(R.string.error_message),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }
        }
    }
}