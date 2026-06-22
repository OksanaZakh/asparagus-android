package com.catering.asparagus.app.di

import com.catering.asparagus.app.data.repository.AppVersionRepositoryImpl
import com.catering.asparagus.app.domain.repository.AppVersionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppVersionModule {

    @Binds
    @Singleton
    abstract fun bindAppVersionRepository(
        impl: AppVersionRepositoryImpl
    ): AppVersionRepository
}
