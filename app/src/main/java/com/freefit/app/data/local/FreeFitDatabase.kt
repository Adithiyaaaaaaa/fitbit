package com.freefit.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.freefit.app.data.local.entities.UserEntity
import com.freefit.app.data.local.entities.ExerciseEntity
import com.freefit.app.data.local.entities.FoodEntity
import com.freefit.app.data.local.dao.ExerciseDao
import com.freefit.app.data.local.dao.FoodDao

@Database(
    entities = [UserEntity::class, ExerciseEntity::class, FoodEntity::class],
    version = 3,
    exportSchema = false
)
abstract class FreeFitDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun foodDao(): FoodDao
}
