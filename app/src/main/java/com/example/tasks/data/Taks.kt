package com.example.tasks.data
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val date: Long,
    val time: String,
    val holidayImageUrl: String? = null,
    val isCompleted: Boolean = false
)