package com.example.foodfactcalories.di

import com.example.foodfactcalories.BuildConfig
import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.data.repository.FoodRepositoryImpl
import com.example.foodfactcalories.domain.layer.FoodRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class) // Модуль будет жить всё время, пока открыто приложение
object NetworkModule {

    @Provides
    @Singleton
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
    fun provideSpoonacularApi(okHttpClient: OkHttpClient): SpoonacularApi {
        return Retrofit.Builder()
            // Вот здесь задается ГЛАВНЫЙ базовый URL сервера!
            .baseUrl("https://api.spoonacular.com/")
            .client(okHttpClient)
            // Конвертер Gson автоматически берет текст JSON и превращает в ваши DTO-классы
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpoonacularApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFoodRepository(api: SpoonacularApi): FoodRepository {
        // Говорим Hilt: «Когда кто-то (например ViewModel) попросит интерфейс FoodRepository,
        // создай и отдай ему класс FoodRepositoryImpl, вкинув туда готовый SpoonacularApi»
        return FoodRepositoryImpl(api)
    }
}