package com.freefit.app.di

import android.content.Context
import androidx.room.Room
import com.freefit.app.data.local.FreeFitDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FreeFitDatabase {
        return Room.databaseBuilder(
            context,
            FreeFitDatabase::class.java,
            "freefit_db"
        )
        .fallbackToDestructiveMigration() // V1 to V2 migration
        .build()
    }

    @Provides
    @Singleton
    fun provideExerciseDao(db: FreeFitDatabase) = db.exerciseDao()

    @Provides
    @Singleton
    fun provideFoodDao(db: FreeFitDatabase) = db.foodDao()
}
