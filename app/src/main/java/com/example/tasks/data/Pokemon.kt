// Pokemon.kt
package com.example.tasks.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon")
data class Pokemon(
    @PrimaryKey
    val id: Int,
    val name: String,
    val spriteUrl: String,
    val cachedDate: Long = System.currentTimeMillis(),
    val height: Int? = null,
    val weight: Int? = null,
)