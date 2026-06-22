package com.catering.asparagus.app.data.repository

import com.catering.asparagus.app.data.remote.ApiService
import com.catering.asparagus.app.domain.repository.AppVersionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AppVersionRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val ioDispatcher: CoroutineDispatcher
) : AppVersionRepository {

    override suspend fun getMinimumAndroidVersion(): Result<String> = withContext(ioDispatcher) {
        try {
            val response = apiService.getAppVersion()
            val version = response.data?.androidVersion
            if (!response.success || version.isNullOrBlank()) {
                Result.failure(
                    IllegalStateException(response.message ?: "Failed to get app version")
                )
            } else {
                Result.success(version)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
