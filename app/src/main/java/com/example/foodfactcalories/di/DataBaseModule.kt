package com.example.foodfactcalories.di

import android.content.Context
import androidx.room3.Room
import com.example.foodfactcalories.data.local.dao.CachedProductDao
import com.example.foodfactcalories.data.local.dao.FoodDao
import com.example.foodfactcalories.data.local.dao.NutrientStatisticDao
import com.example.foodfactcalories.data.local.dao.ScannedFoodDao
import com.example.foodfactcalories.data.local.dao.WaterDao
import com.example.foodfactcalories.data.local.dao.WaterStatisticDao
import com.example.foodfactcalories.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideFoodDao(database: AppDatabase): FoodDao {
        return database.foodDao()
    }

    @Provides
    fun provideNutrientsDao(database: AppDatabase): NutrientStatisticDao{
        return database.nutrientStatisticDao()
    }

    @Provides
    fun provideWaterDao(database: AppDatabase): WaterDao {
        return database.waterDao()
    }
    @Provides
    fun provideWaterStatisticDao(database: AppDatabase): WaterStatisticDao {
        return database.waterStatisticDao()
    }

    @Provides
    fun provideScannedFoodDao(database: AppDatabase): ScannedFoodDao {
        return database.scannedFoodDao()
    }

    @Provides
    fun provideCachedProductDao(database: AppDatabase): CachedProductDao {
        return database.cachedProductDao()
    }
}