package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseListDto(
    val id: String,
    val name: String,
    val difficulty: String,
    val exercise_type: String,
    val thumbnail_url: String? = null,
    val category_name: String? = null,
    val body_part_name: String? = null
)

@Serializable
data class ExerciseDetailDto(
    val id: String,
    val name: String,
    val difficulty: String,
    val exercise_type: String,
    val thumbnail_url: String? = null,
    val category_name: String? = null,
    val body_part_name: String? = null,
    val description: String? = null,
    val instructions: List<InstructionDto>,
    val media: List<MediaDto>,
    val target_muscles: List<NamedEntityDto>,
    val equipment: List<NamedEntityDto>
)

@Serializable
data class InstructionDto(val language: String, val content: String)

@Serializable
data class MediaDto(val media_type: String, val file_path: String, val is_thumbnail: Boolean)

@Serializable
data class NamedEntityDto(val id: String, val name: String)
