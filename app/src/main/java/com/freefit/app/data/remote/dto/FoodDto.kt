package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class FoodDto(
    val id: String,
    val name: String,
    val barcode: String? = null,
    val calories: Float,
    val protein: Float,
    val carbs: Float,
    val fats: Float,
    val serving_size: String,
    val fiber: Float = 0f,
    val sugar: Float = 0f,
    val sodium: Float = 0f,
    val potassium: Float = 0f
)
