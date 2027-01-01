package com.example.foodfactcalories.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.foodfactcalories.data.local.datastore.NutrientsDataStore
import com.example.foodfactcalories.data.local.datastore.PersonalDetailsDataStore
import com.example.foodfactcalories.data.local.datastore.SettingsDataStore
import com.example.foodfactcalories.data.local.datastore.WaterDetailsDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {

        return PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile("Settings") }
        )
    }

    @Provides
    @Singleton
    fun provideTargetsDataStore(
        dataStore: DataStore<Preferences>
    ): NutrientsDataStore {
        return NutrientsDataStore(dataStore)
    }
    @Provides
    @Singleton
    fun provideWaterDataStore(
        dataStore: DataStore<Preferences>
    ): WaterDetailsDataStore {
        return WaterDetailsDataStore(dataStore)
    }
    @Provides
    @Singleton
    fun providePersonalDataStore(
        dataStore: DataStore<Preferences>
    ): PersonalDetailsDataStore {
        return PersonalDetailsDataStore(dataStore)
    }

    @Provides
    @Singleton
    fun provideSettingsDataStore(
        dataStore: DataStore<Preferences>
    ): SettingsDataStore {
        return SettingsDataStore(dataStore)
    }

}
