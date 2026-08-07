package com.freefit.app.domain.model

data class Food(
    val id: String,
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
    val isFavorite: Boolean = false
)
