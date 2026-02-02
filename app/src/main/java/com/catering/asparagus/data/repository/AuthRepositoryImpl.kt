package com.catering.asparagus.data.repository

import com.catering.asparagus.data.local.TokenStorage
import com.catering.asparagus.data.remote.ApiService
import com.catering.asparagus.domain.models.*
import com.catering.asparagus.domain.repository.AuthRepository
import com.catering.asparagus.domain.repository.SessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AuthRepositoryImpl(
    private val apiService: ApiService,
    private val tokenStorage: TokenStorage,
    appScope: CoroutineScope
) : AuthRepository {

    // Internal state for school info, which is fetched after login
    private val _schoolInfo = MutableStateFlow<Pair<String?, String?>>(null to null)

    // Internal state for onboarding status
    private val _needsOnboarding = MutableStateFlow<Boolean?>(null)

    override val sessionFlow: StateFlow<SessionState> = tokenStorage.tokenFlow
        .combine(_schoolInfo) { token, schoolInfo ->
            token to schoolInfo
        }
        .combine(_needsOnboarding) { (token, schoolInfo), needsOnboarding ->
            SessionState(
                token = token,
                orderPolicy = schoolInfo.first,
                schoolName = schoolInfo.second,
                needsChildOnboarding = needsOnboarding
            )
        }
        .stateIn(appScope, SharingStarted.Eagerly, SessionState())

    override suspend fun register(request: RegisterRequest): Result<AuthResponse> = runCatching {
        apiService.register(request)
    }

    override suspend fun login(request: LoginRequest): Result<AuthResponse> = runCatching {
        val response = apiService.login(request)
        response.data.token?.let { tokenStorage.saveToken(it) }
        response
    }

    override suspend fun verifyEmail(request: VerifyRequest): Result<AuthResponse> = runCatching {
        val response = apiService.verifyEmail(request)
        response.data.token?.let { tokenStorage.saveToken(it) }
        response
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        apiService.logout()
        tokenStorage.clearToken()
        _schoolInfo.value = null to null
        _needsOnboarding.value = null
    }

    override suspend fun getProfile(): Result<UserProfileResponse> = runCatching {
        apiService.getProfile()
    }

    override suspend fun getSchoolInfo(): Result<SchoolInfoResponse> = runCatching {
        val response = apiService.getSchoolInfo()
        _schoolInfo.value = response.data.orderPolicy to response.data.name
        
        // If it's a parent, we might need to check onboarding status
        if (response.data.orderPolicy == UserRole.parent.raw) {
            getEatersList().onSuccess { eaters ->
                _needsOnboarding.value = eaters.data.isEmpty()
            }
        } else {
            _needsOnboarding.value = false
        }
        
        response
    }

    override suspend fun getEatersList(): Result<EatersListResponse> = runCatching {
        val response = apiService.getEatersList()
        _needsOnboarding.value = response.data.isEmpty()
        response
    }

    override suspend fun getEaterGroups(): Result<EaterGroupsResponse> = runCatching {
        apiService.getEaterGroups()
    }

    override suspend fun createEater(request: CreateEaterRequest): Result<EatersListResponse> = runCatching {
        apiService.createEater(request)
    }
}
