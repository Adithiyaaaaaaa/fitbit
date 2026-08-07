package com.freefit.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryName: String?,
    val bodyPartName: String?,
    val difficulty: String,
    val thumbnailUrl: String?,
    val isFavorite: Boolean = false,
    val lastViewedAt: Long? = null
)
