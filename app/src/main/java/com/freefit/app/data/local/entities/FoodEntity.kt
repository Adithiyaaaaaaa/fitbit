package com.freefit.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val barcode: String?,
    val calories: Float,
    val protein: Float,
    val carbs: Float,
    val fats: Float,
    val servingSize: String,
    val fiber: Float,
    val sugar: Float,
    val sodium: Float,
    val potassium: Float,
    val isFavorite: Boolean = false,
    val lastUsedAt: Long? = null
)
