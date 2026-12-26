package com.example.vkapp.data.dto

data class AppDto(
    val id: String,
    val name: String,
    val description: String,
    val iconUrl: String,
    val category: String,
    val screenshots: List<String>? = null,
)