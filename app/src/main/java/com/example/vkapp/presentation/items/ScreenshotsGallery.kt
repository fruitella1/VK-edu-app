package com.example.vkapp.presentation.items

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.vkapp.R
import com.example.vkapp.presentation.AppScreenshot
import com.example.vkapp.presentation.screens.ScreenshotViewer

@Composable
fun ScreenshotGallery(
    appId: String,
    screenshots: List<AppScreenshot>,
) {
    if (screenshots.isEmpty()) return

    var selectedIndex by rememberSaveable(appId) {
        mutableStateOf<Int?>(null)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.screenshot_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(
                items = screenshots,
                key = { _, screenshot -> screenshot.key }
            ) { index, screenshot ->

                Box(
                    modifier = Modifier
                        .size(
                            width = 120.dp,
                            height = 220.dp
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable {
                            selectedIndex = index
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (screenshot.imageRes != null) {
                        AsyncImage(
                            model = screenshot.imageRes,
                            contentDescription = stringResource(
                                R.string.screenshot_open,
                                index + 1
                            ),
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.BrokenImage,
                            contentDescription = stringResource(
                                R.string.screenshot_error
                            ),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }
    }

    val index = selectedIndex ?: return

    if (index in screenshots.indices) {
        ScreenshotViewer(
            screenshots = screenshots,
            currentIndex = index,
            onIndexChange = { selectedIndex = it },
            onClose = { selectedIndex = null }
        )
    }
}