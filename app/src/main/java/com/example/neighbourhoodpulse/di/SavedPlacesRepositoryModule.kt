package com.example.neighbourhoodpulse.di

import com.example.neighbourhoodpulse.data.repository.SavedPlacesRepositoryImpl
import com.example.neighbourhoodpulse.domain.postcode.SavedPlacesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SavedPlacesRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindSavedPlacesRepository(repository: SavedPlacesRepositoryImpl): SavedPlacesRepository
}
