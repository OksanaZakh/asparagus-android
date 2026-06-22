package com.catering.asparagus.app.domain.usecases

import com.catering.asparagus.app.domain.models.AppUpdateStatus
import com.catering.asparagus.app.domain.repository.AppVersionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckAppVersionUseCaseTest {

    @Test
    fun invoke_repositoryFailure_returnsFailure() = runBlocking {
        val useCase = CheckAppVersionUseCase(FakeAppVersionRepository(Result.failure(RuntimeException("offline"))))

        assertTrue(useCase().isFailure)
    }

    @Test
    fun invoke_currentVersionBehindRequired_returnsForceRequired() = runBlocking {
        val useCase = CheckAppVersionUseCase(FakeAppVersionRepository(Result.success("2.0.0")))

        assertEquals(AppUpdateStatus.ForceRequired("2.0.0"), useCase().getOrThrow())
    }

    @Test
    fun invoke_currentVersionMeetsRequired_returnsUpToDate() = runBlocking {
        val useCase = CheckAppVersionUseCase(FakeAppVersionRepository(Result.success("0.0.1")))

        assertEquals(AppUpdateStatus.UpToDate, useCase().getOrThrow())
    }
}

private class FakeAppVersionRepository(
    private val versionResult: Result<String>
) : AppVersionRepository {
    override suspend fun getMinimumAndroidVersion(): Result<String> = versionResult
}
