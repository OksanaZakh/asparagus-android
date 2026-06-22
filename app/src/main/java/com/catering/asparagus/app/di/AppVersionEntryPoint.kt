package com.catering.asparagus.app.di

import com.catering.asparagus.app.lifecycle.AppVersionChecker
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppVersionEntryPoint {
    fun appVersionChecker(): AppVersionChecker
}
