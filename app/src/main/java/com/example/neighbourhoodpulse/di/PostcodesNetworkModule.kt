package com.example.neighbourhoodpulse.di

import com.example.neighbourhoodpulse.data.remote.PostcodesApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object PostcodesNetworkModule {
    // Share the Retrofit service across ViewModels so requests reuse the HTTP client.
    @Provides
    @Singleton
    fun providePostcodesApi(): PostcodesApi {
        // Postcodes.io returns more fields than these response models need.
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl("https://api.postcodes.io/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(PostcodesApi::class.java)
    }
}
