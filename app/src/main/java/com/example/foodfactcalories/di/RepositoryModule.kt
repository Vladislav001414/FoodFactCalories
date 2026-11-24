package com.example.foodfactcalories.di

import com.example.foodfactcalories.data.repository.FoodDiaryRepositoryImpl
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFoodDiaryRepository(
        impl: FoodDiaryRepositoryImpl
    ): FoodDiaryRepository
}