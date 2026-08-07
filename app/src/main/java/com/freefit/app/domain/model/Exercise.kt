package com.freefit.app.domain.model

data class Exercise(
    val id: String,
    val name: String,
    val categoryName: String?,
    val bodyPartName: String?,
    val difficulty: String,
    val thumbnailUrl: String?,
    val isFavorite: Boolean = false
)

data class ExerciseDetail(
    val id: String,
    val name: String,
    val description: String?,
    val instructions: List<String>,
    val gifUrl: String?,
    val muscles: List<String>,
    val equipment: List<String>,
    val isFavorite: Boolean
)
