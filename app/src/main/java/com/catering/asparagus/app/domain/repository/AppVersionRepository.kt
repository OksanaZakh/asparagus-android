package com.catering.asparagus.app.domain.repository

interface AppVersionRepository {
    suspend fun getMinimumAndroidVersion(): Result<String>
}
