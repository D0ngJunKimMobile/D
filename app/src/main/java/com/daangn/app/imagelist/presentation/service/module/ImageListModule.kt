package com.daangn.app.imagelist.presentation.service.module

import com.daangn.app.imagelist.presentation.service.repository.ImageListRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object ImageListModule {

    @Provides
    fun provideRepository() = ImageListRepository()
}