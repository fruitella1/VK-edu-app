package com.example.vkapp.domain.model

data class AppInfo(
    val id: String,
    val name: String,
    val description: String,
    val iconUrl: String,
    val category: String,
    val isInWishList: Boolean = false,
    val isInstalled: Boolean = false,
    val screenshots: List<String> = emptyList(),
)