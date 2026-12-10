package com.example.neighbourhoodpulse.di

import com.example.neighbourhoodpulse.data.repository.RealPostcodeRepository
import com.example.neighbourhoodpulse.domain.postcode.PostcodeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class PostcodeRepositoryModule {
    // Hilt supplies this implementation whenever a ViewModel asks for PostcodeRepository.
    @Binds
    @ViewModelScoped
    abstract fun bindPostcodeRepository(repository: RealPostcodeRepository): PostcodeRepository
}
