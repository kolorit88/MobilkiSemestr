package com.example.tasks.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "holiday_images")
data class HolidayImage(
    @PrimaryKey
    val id: String,
    val url: String,
    val title: String,
    val description: String? = null,
    val category: String = "new_year",
    val cachedDate: Long = System.currentTimeMillis()
)