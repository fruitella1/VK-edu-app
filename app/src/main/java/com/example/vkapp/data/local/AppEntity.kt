package com.example.vkapp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_table")
data class AppEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val iconUrl: String,
    val category: String,
    val isInWishlist: Boolean = false,

    @ColumnInfo(defaultValue = "0")
    val isInstalled: Boolean = false,

    @ColumnInfo(defaultValue = "'[]'")
    val screenshots: List<String> = emptyList(),
)