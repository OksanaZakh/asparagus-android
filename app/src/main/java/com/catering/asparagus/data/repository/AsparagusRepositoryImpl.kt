package com.catering.asparagus.data.repository

import com.catering.asparagus.data.local.SessionManager
import com.catering.asparagus.data.remote.ApiService
import com.catering.asparagus.domain.models.*
import com.catering.asparagus.domain.repository.AsparagusRepository
import com.catering.asparagus.domain.repository.SessionState
import kotlinx.coroutines.flow.StateFlow

class AsparagusRepositoryImpl(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) : AsparagusRepository {

    // Now directly observing the persistent state
    override val sessionFlow: StateFlow<SessionState> = sessionManager.sessionState

    override suspend fun login(request: LoginRequest): Result<AuthResponse> = safeApiCall {
        apiService.login(request).also { response ->
            response.data.token?.let { sessionManager.updateSession(token = it) }
        }
    }

    override suspend fun logout(): Result<Unit> = safeApiCall {
        apiService.logout()
        sessionManager.clear()
    }

    override suspend fun getSchoolInfo(): Result<SchoolInfoResponse> = safeApiCall {
        val response = apiService.getSchoolInfo()
        val policy = response.data.orderPolicy
        
        var needsOnboarding: Boolean? = null
        if (policy == UserRole.parent.raw) {
            val eaters = apiService.getEatersList()
            needsOnboarding = eaters.data.isEmpty()
        }

        sessionManager.updateSession(
            policy = policy,
            school = response.data.name,
            onboarding = needsOnboarding
        )
        response
    }

    private suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: kotlinx.serialization.SerializationException) {
        // Log serialization errors specifically to help debug backend changes
        println("Serialization Error: ${e.message}")
        Result.failure(e)
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        Result.failure(e)
    }

    // Pass-through implementations
    override suspend fun register(request: RegisterRequest) = safeApiCall { apiService.register(request) }
    override suspend fun verifyEmail(request: VerifyRequest) = safeApiCall { apiService.verifyEmail(request) }
    override suspend fun getProfile() = safeApiCall { apiService.getProfile() }
    override suspend fun getEaterGroups() = safeApiCall { apiService.getEaterGroups() }
    
    override suspend fun getEatersList() = safeApiCall {
        apiService.getEatersList().also { 
            sessionManager.updateSession(onboarding = it.data.isEmpty())
        }
    }

    override suspend fun createEater(request: CreateEaterRequest) = safeApiCall { 
        apiService.createEater(request).also { 
            sessionManager.updateSession(onboarding = it.data.isEmpty())
        }
    }
}
