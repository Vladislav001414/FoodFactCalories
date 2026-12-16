package com.example.foodfactcalories.di

import com.example.foodfactcalories.BuildConfig
import com.example.foodfactcalories.data.local.dao.ScannedFoodDao
import com.example.foodfactcalories.data.remote.OpenFoodFactsApi
import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.data.repository.BarcodeRepositoryImpl
import com.example.foodfactcalories.data.repository.FoodRepositoryImpl
import com.example.foodfactcalories.domain.repository.BarcodeRepository
import com.example.foodfactcalories.domain.repository.FoodRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Named
import jakarta.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class) // Модуль будет жить всё время, пока открыто приложение
object NetworkModule {



    @Provides
    @Singleton
    fun provideConverterFactory(): Converter.Factory {
        return GsonConverterFactory.create()
    }
    @Provides
    @Singleton
    @Named("SpoonacularApi")
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val originalUrl = originalRequest.url

                // Автоматически прикрепляем ваш API-ключ из local.properties к КАЖДОМУ запросу в приложении
                val urlWithKey = originalUrl.newBuilder()
                    .addQueryParameter("apiKey", BuildConfig.SPOONACULAR_API_KEY)
                    .build()

                val newRequest = originalRequest.newBuilder()
                    .url(urlWithKey)
                    .build()

                chain.proceed(newRequest)
            }
            .build()
    }

    @Provides
    @Singleton
    @Named("OpenFoodFactsApi")
    fun provideOffOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder().build()
    }

    @Provides
    @Singleton
    fun provideSpoonacularApi(@Named("SpoonacularApi") okHttpClient: OkHttpClient, converterFactory: Converter.Factory): SpoonacularApi {
        return Retrofit.Builder()
            // Вот здесь задается ГЛАВНЫЙ базовый URL сервера!
            .baseUrl("https://api.spoonacular.com/")
            .client(okHttpClient)
            // Конвертер Gson автоматически берет текст JSON и превращает в ваши DTO-классы
            .addConverterFactory(converterFactory)
            .build()
            .create(SpoonacularApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOffRetrofit(@Named("OpenFoodFactsApi") okHttpClient: OkHttpClient, converterFactory: Converter.Factory): OpenFoodFactsApi {
        return Retrofit.Builder()
            .baseUrl("https://openfoodfacts.org")
            .client(okHttpClient)
            .addConverterFactory(converterFactory)
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFoodRepository(api: SpoonacularApi): FoodRepository {
        return FoodRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideBarcodeRepository(barcodeApi: OpenFoodFactsApi, scannedFoodDao: ScannedFoodDao): BarcodeRepository {
        return BarcodeRepositoryImpl(barcodeApi, scannedFoodDao)
    }
}