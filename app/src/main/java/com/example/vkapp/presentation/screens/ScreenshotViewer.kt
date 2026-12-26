package com.example.vkapp.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.vkapp.R
import com.example.vkapp.presentation.AppScreenshot

@Composable
fun ScreenshotViewer(
    screenshots: List<AppScreenshot>,
    currentIndex: Int,
    onIndexChange: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val screenshot = screenshots.getOrNull(currentIndex) ?: return

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .safeDrawingPadding()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.screenshot_count,
                        currentIndex + 1,
                        screenshots.size
                    ),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )

                TextButton(onClick = onClose) {
                    Text(
                        text = stringResource(
                            R.string.screenshot_close
                        ),
                        color = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                key(screenshot.key) {
                    var isLoading by remember {
                        mutableStateOf(screenshot.imageRes != null)
                    }

                    var isError by remember {
                        mutableStateOf(screenshot.imageRes == null)
                    }

                    if (screenshot.imageRes != null) {
                        AsyncImage(
                            model = screenshot.imageRes,
                            contentDescription = stringResource(
                                R.string.screenshot_count,
                                currentIndex + 1,
                                screenshots.size
                            ),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            onSuccess = {
                                isLoading = false
                            },
                            onError = {
                                isLoading = false
                                isError = true
                            }
                        )
                    }

                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White
                        )
                    }

                    if (isError) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BrokenImage,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )

                            Text(
                                text = stringResource(
                                    R.string.screenshot_error
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    enabled = currentIndex > 0,
                    onClick = {
                        onIndexChange(currentIndex - 1)
                    }
                ) {
                    Text(
                        text = stringResource(
                            R.string.screenshot_previous
                        )
                    )
                }

                Button(
                    modifier = Modifier.weight(1f),
                    enabled = currentIndex < screenshots.lastIndex,
                    onClick = {
                        onIndexChange(currentIndex + 1)
                    }
                ) {
                    Text(
                        text = stringResource(
                            R.string.screenshot_next
                        )
                    )
                }
            }
        }
    }
}