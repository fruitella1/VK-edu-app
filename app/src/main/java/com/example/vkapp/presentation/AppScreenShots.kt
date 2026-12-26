package com.example.vkapp.presentation

import androidx.annotation.DrawableRes
import com.example.vkapp.R
import com.example.vkapp.domain.model.AppInfo

data class AppScreenshot(
    val key: String,
    @DrawableRes val imageRes: Int?
)

fun AppInfo.screenshots(): List<AppScreenshot> {
    return when (id) {

        // QuickNote
        "fa2e31b8-1234-4cf7-9914-108a170a1b01" -> listOf(
            AppScreenshot("note_1", R.drawable.screenshot_note_1),
            AppScreenshot("note_2", R.drawable.screenshot_note_2),
            AppScreenshot("note_3", R.drawable.screenshot_note_3),
            AppScreenshot("note_4", R.drawable.screenshot_note_4),
        )

        // Calmalist
        "82ea6f63-2b2a-43e1-b54c-ec62e6e27229" -> listOf(
            AppScreenshot("calm_1", R.drawable.screenshot_calm_1),
        )

        // FitRiver
        "c6f64035-c432-4aad-a550-a1dac2d3b047" -> emptyList()

        // TaskLoop — проверка ошибки загрузки
        "d22b7cda-2d36-4ebd-bfa3-be58770fa455" -> listOf(
            AppScreenshot("error_1", null),
        )

        else -> emptyList()
    }
}