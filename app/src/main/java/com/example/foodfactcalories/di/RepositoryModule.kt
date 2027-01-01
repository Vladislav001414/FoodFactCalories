package com.example.foodfactcalories.di

import com.example.foodfactcalories.data.notification.WorkManagerWaterScheduler
import com.example.foodfactcalories.data.repository.FoodDiaryRepositoryImpl
import com.example.foodfactcalories.data.repository.NutrientStatisticRepositoryImpl
import com.example.foodfactcalories.data.repository.NutrientsDataStoreRepositoryImpl
import com.example.foodfactcalories.data.repository.PersonalDataStoreRepositoryImpl
import com.example.foodfactcalories.data.repository.ScannedFoodRepositoryImpl
import com.example.foodfactcalories.data.repository.SettingsDataStoreRepositoryImpl
import com.example.foodfactcalories.data.repository.WaterDataStoreRepositoryImpl
import com.example.foodfactcalories.data.repository.WaterRepositoryImpl
import com.example.foodfactcalories.data.repository.WaterStatisticRepositoryImpl
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.repository.NutrientsDataStoreRepository
import com.example.foodfactcalories.domain.repository.NutrientsStatisticRepository
import com.example.foodfactcalories.domain.repository.PersonalDataStoreRepository
import com.example.foodfactcalories.domain.repository.ScannedFoodRepository
import com.example.foodfactcalories.domain.repository.SettingsDataStoreRepository
import com.example.foodfactcalories.domain.repository.WaterDataStoreRepository
import com.example.foodfactcalories.domain.repository.WaterReminderRepository
import com.example.foodfactcalories.domain.repository.WaterRepository
import com.example.foodfactcalories.domain.repository.WaterStatisticRepository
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

    @Binds
    @Singleton
    abstract fun bindNutrientsStatisticRepository(
        impl: NutrientStatisticRepositoryImpl
    ): NutrientsStatisticRepository

    @Binds
    @Singleton
    abstract fun bindNutrientsDataStoreRepository(
        impl: NutrientsDataStoreRepositoryImpl
    ): NutrientsDataStoreRepository

    @Binds
    @Singleton
    abstract fun bindPersonalDataStoreRepository(
        impl: PersonalDataStoreRepositoryImpl
    ): PersonalDataStoreRepository

    @Binds
    @Singleton
    abstract fun bindWaterDataStoreRepository(
        impl:  WaterDataStoreRepositoryImpl
    ): WaterDataStoreRepository

    @Binds
    @Singleton
    abstract fun bindWaterRepository(
        impl: WaterRepositoryImpl
    ): WaterRepository

    @Binds
    @Singleton
    abstract fun bindWaterStatisticRepository(
        impl: WaterStatisticRepositoryImpl
    ): WaterStatisticRepository

    @Binds
    @Singleton
    abstract fun bindScannedFoodRepository(
        impl: ScannedFoodRepositoryImpl
    ): ScannedFoodRepository

    @Binds
    @Singleton
    abstract fun bindWaterReminderRepository(
        impl: WorkManagerWaterScheduler
    ): WaterReminderRepository

    @Binds
    @Singleton
    abstract fun bindSettingsDataStoreRepository(
        impl: SettingsDataStoreRepositoryImpl
    ): SettingsDataStoreRepository

}