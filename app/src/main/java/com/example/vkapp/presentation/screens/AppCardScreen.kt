package com.example.vkapp.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.vkapp.R
import com.example.vkapp.domain.model.AppInfo
import com.example.vkapp.presentation.items.AppListItem
import com.example.vkapp.presentation.items.ScreenshotGallery
import com.example.vkapp.presentation.screenshots
import com.example.vkapp.presentation.state.InstallState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCardScreen(
    appList: List<AppInfo>,
    appInfo: AppInfo,
    installState: InstallState,
    onInstallClick: () -> Unit,
    onBackClick: () -> Unit = {},
    onShowCaseClick: (AppInfo) -> Unit = {},
    onWishListClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.about_app)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onWishListClick) {
                        Icon(
                            imageVector = if (appInfo.isInWishList) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = stringResource(
                                R.string.add_to_wishlist
                            ),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard(
                app = appInfo,
                installState = installState,
                onInstallClick = onInstallClick,
            )

            ScreenshotGallery(
                appId = appInfo.id,
                screenshots = appInfo.screenshots(),
            )

            AppListShowCase(
                appList = appList,
                onAppClick = onShowCaseClick,
            )
        }
    }
}

@Composable
fun AppListShowCase(
    appList: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit = {},
) {
    val chunks = appList.chunked(3)

    val pagerState = rememberPagerState(
        pageCount = { chunks.size }
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.showcase),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 20.sp,
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            ShowCaseItem(
                onClick = onAppClick,
                chunk = chunks[page],
            )
        }
    }
}

@Composable
fun ShowCaseItem(
    onClick: (AppInfo) -> Unit,
    chunk: List<AppInfo>,
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        chunk.forEach { app ->
            AppListItem(
                onClick = onClick,
                app = app
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }
    }
}

@Composable
fun AppCard(
    app: AppInfo,
    installState: InstallState,
    onInstallClick: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = app.iconUrl,
                    contentDescription = app.description,
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Crop,
                )

                Spacer(
                    modifier = Modifier.width(14.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = app.name,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.titleMedium,
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = app.category,
                        fontWeight = FontWeight.Light,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = app.description,
                fontWeight = FontWeight.Light,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Button(
                onClick = onInstallClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = when (installState) {
                    InstallState.NotInstalled -> true

                    is InstallState.Installing ->
                        installState.progress < 100

                    InstallState.Installed -> false
                },
            ) {
                Text(
                    text = when (installState) {
                        InstallState.NotInstalled ->
                            stringResource(R.string.not_installed_app)

                        is InstallState.Installing -> {
                            if (installState.progress == 100) {
                                stringResource(
                                    R.string.install_finishing
                                )
                            } else {
                                stringResource(
                                    R.string.install_in_progress,
                                    installState.progress,
                                )
                            }
                        }

                        InstallState.Installed ->
                            stringResource(R.string.installed_app)
                    },
                )
            }
        }
    }
}