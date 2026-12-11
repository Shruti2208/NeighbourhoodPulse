package com.example.neighbourhoodpulse.di

import com.example.neighbourhoodpulse.data.repository.CrimeRepositoryImpl
import com.example.neighbourhoodpulse.domain.crime.CrimeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class CrimeRepositoryModule {//ts @Binds rule tells Hilt that when a ViewModel asks for the CrimeRepository interface, it should receive a CrimeRepositoryImpl.
    @Binds
    @ViewModelScoped
    abstract fun bindCrimeRepository(repository: CrimeRepositoryImpl): CrimeRepository
}
