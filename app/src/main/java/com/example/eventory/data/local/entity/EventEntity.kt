package com.example.eventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val name: String,
    val mediaCover: String,
    val isFavorite: Boolean = false,
    val type: String
)