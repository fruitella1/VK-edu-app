package com.example.vkapp.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson

class ScreenshotConverter {

    private val gson = Gson()

    @TypeConverter
    fun fromScreenshots(screenshots: List<String>): String {
        return gson.toJson(screenshots)
    }

    @TypeConverter
    fun toScreenshots(json: String): List<String> {
        return gson.fromJson(
            json,
            Array<String>::class.java
        ).toList()
    }
}