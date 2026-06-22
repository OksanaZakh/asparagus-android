package com.catering.asparagus.app.data.repository

import com.catering.asparagus.app.data.local.SessionManager
import com.catering.asparagus.app.domain.serialization.isEnabledFlag
import com.catering.asparagus.app.data.mapper.toDomain
import com.catering.asparagus.app.data.remote.ApiException
import com.catering.asparagus.app.data.remote.ApiService
import com.catering.asparagus.app.di.BearerTokenClearer
import com.catering.asparagus.app.domain.models.*
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import com.catering.asparagus.app.domain.repository.SessionState
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber

class AsparagusRepositoryImpl(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
    private val ioDispatcher: CoroutineDispatcher,
    private val bearerTokenClearer: BearerTokenClearer
) : AsparagusRepository {

    // Now directly observing the persistent state
    override val sessionFlow: StateFlow<SessionState> = sessionManager.sessionState

    override suspend fun login(request: LoginRequest): Result<AuthResponse> = safeApiCall {
        val response = apiService.login(request)
        val authData = response.data
        val token = authData?.token
        val role = authData?.role
        
        if (!response.success || token.isNullOrBlank()) {
            val message = response.message ?: response.data?.message ?: "Login failed"
            return@safeApiCall Result.failure(IllegalStateException(message))
        }

        // Build complete session payload first, then persist once to avoid partial session states.
        var needsOnboarding: Boolean? = null
        if (UserRole.fromRaw(role) == UserRole.parent) {
            needsOnboarding = try {
                val eaters = apiService.getEatersListWithToken(token)
                eaters.data.isEmpty()
            } catch (e: Exception) {
                sessionManager.sessionState.value.needsChildOnboarding ?: true
            }
        }

        sessionManager.updateSession(
            token = token,
            userRole = role,
            onboarding = needsOnboarding
        )
        bearerTokenClearer.clearBearerToken()
        Result.success(response)
    }

    override suspend fun logout(): Result<Unit> = withContext(ioDispatcher) {
        try {
            apiService.logout()
        } catch (_: Exception) {
            // Best effort: try to invalidate token on server; ignore errors
        }
        bearerTokenClearer.clearBearerToken()
        sessionManager.clear()
        Result.success(Unit)
    }

    override suspend fun getSchoolInfo(): Result<SchoolInfoResponse> = safeApiCall {
        val response = apiService.getSchoolInfo()
        val school = response.data
        if (!response.success || school == null) {
            return@safeApiCall Result.failure(
                IllegalStateException(apiDetail(response.message, "Failed to get school info"))
            )
        }

        val needsOnboarding = resolveChildOnboardingNeeded()

        sessionManager.updateSession(
            policy = school.orderPolicy,
            school = school.name,
            onboarding = needsOnboarding
        )
        Result.success(response)
    }

    override suspend fun refreshChildOnboardingStatus(): Result<Boolean> = safeApiCall {
        if (sessionManager.sessionState.value.role != UserRole.parent) {
            return@safeApiCall Result.success(false)
        }
        val needsOnboarding = resolveChildOnboardingNeeded()
        if (needsOnboarding != null) {
            sessionManager.updateSession(onboarding = needsOnboarding)
        }
        Result.success(needsOnboarding ?: false)
    }

    /** Returns null when the eaters list cannot be fetched and the persisted flag should be kept. */
    private suspend fun resolveChildOnboardingNeeded(): Boolean? {
        if (sessionManager.sessionState.value.role != UserRole.parent) return null
        return try {
            apiService.getEatersList().data.isEmpty()
        } catch (e: Exception) {
            sessionManager.sessionState.value.needsChildOnboarding
        }
    }

    private suspend fun <T> safeApiCall(block: suspend () -> Result<T>): Result<T> = withContext(ioDispatcher) {
        try {
            val result = block()
            result.exceptionOrNull()?.let { invalidateSessionIfAuthError(it) }
            result
        } catch (e: kotlinx.serialization.SerializationException) {
            Timber.e(e, "Serialization error in safeApiCall")
            Result.failure(e)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Timber.e(e, "Unhandled exception in safeApiCall")
            invalidateSessionIfAuthError(e)
            Result.failure(e)
        }
    }

    private fun apiDetail(responseMessage: String?, fallback: String): String =
        responseMessage?.takeIf { it.isNotBlank() } ?: fallback

    private fun Throwable.authRelatedMessages(): Sequence<String?> = sequence {
        yield(message)
        if (this@authRelatedMessages is ApiException) {
            yield(errorBody?.message)
            yield(errorBody?.error?.message)
        }
        cause?.let { yieldAll(it.authRelatedMessages()) }
    }

    private fun isAuthTokenMissingMessage(text: String?): Boolean {
        if (text.isNullOrBlank()) return false
        val s = text.lowercase()
        return s.contains("no token provided") ||
            s.contains("token not provided") ||
            s.contains("invalid token") ||
            s.contains("missing token") ||
            (s.contains("jwt") && s.contains("expired"))
    }

    private suspend fun invalidateSessionIfAuthError(throwable: Throwable) {
        if (throwable is ApiException && throwable.status == HttpStatusCode.Unauthorized) {
            bearerTokenClearer.clearBearerToken()
            sessionManager.clear()
            return
        }
        if (throwable.authRelatedMessages().any { isAuthTokenMissingMessage(it) }) {
            bearerTokenClearer.clearBearerToken()
            sessionManager.clear()
        }
    }

    // Pass-through implementations
    override suspend fun register(request: RegisterRequest) = safeApiCall {
        val response = apiService.register(request)
        if (!response.success) {
            val message = response.message ?: response.data?.message ?: "Registration failed"
            return@safeApiCall Result.failure(IllegalStateException(message))
        }
        Result.success(response)
    }

    override suspend fun verifyEmail(request: VerifyRequest) = safeApiCall {
        val response = apiService.verifyEmail(request)
        if (!response.success) {
            val message = response.message ?: response.data?.message ?: "Email verification failed"
            return@safeApiCall Result.failure(IllegalStateException(message))
        }
        Result.success(response)
    }

    override suspend fun resendVerificationCode(request: ResendCodeRequest) = safeApiCall {
        val response = apiService.resendVerificationCode(request)
        if (!response.success) {
            return@safeApiCall Result.failure(
                IllegalStateException(apiDetail(response.message ?: response.data?.message, "Failed to resend verification code"))
            )
        }
        Result.success(Unit)
    }

    override suspend fun forgotPassword(request: ForgotPasswordRequest) = safeApiCall {
        val response = apiService.forgotPassword(request)
        if (!response.success) {
            return@safeApiCall Result.failure(
                IllegalStateException(apiDetail(response.message, "Failed to request password reset"))
            )
        }
        Result.success(Unit)
    }

    override suspend fun resetPassword(request: ResetPasswordRequest) = safeApiCall {
        val response = apiService.resetPassword(request)
        if (!response.success) {
            return@safeApiCall Result.failure(
                IllegalStateException(apiDetail(response.message, "Failed to reset password"))
            )
        }
        Result.success(Unit)
    }

    override suspend fun changePassword(request: ChangePasswordRequest) = safeApiCall {
        val response = apiService.changePassword(request)
        if (!response.success) {
            return@safeApiCall Result.failure(
                IllegalStateException(apiDetail(response.message, "Failed to change password"))
            )
        }
        Result.success(Unit)
    }

    override suspend fun getProfile() = safeApiCall {
        val response = apiService.getProfile()
        if (response.success && response.data != null) {
            sessionManager.updateSession(viewOrders = response.data.viewOrders.isEnabledFlag())
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get profile")))
        }
    }

    override suspend fun getEaterGroups() = safeApiCall {
        val response = apiService.getEaterGroups()
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get eater groups")))
        }
    }

    override suspend fun getEatersList() = safeApiCall {
        val response = apiService.getEatersList()
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get eaters list")))
        }
    }

    override suspend fun createEater(request: CreateEaterRequest, updateSession: Boolean) = safeApiCall {
        val response = apiService.createEater(request)
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to create eater")))
        }
    }

    override suspend fun updateEater(id: Int, request: UpdateEaterRequest) = safeApiCall {
        val response = apiService.updateEater(id, request)
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to update eater")))
        }
    }

    override suspend fun deleteEater(id: Int) = safeApiCall {
        apiService.deleteEater(id)
        Result.success(Unit)
    }

    override suspend fun unregister() = withContext(ioDispatcher) {
        try {
            apiService.unregister()
        } catch (_: Exception) {
            // Best effort: try to invalidate on server; proceed with local clear
        }
        bearerTokenClearer.clearBearerToken()
        sessionManager.clear()
        Result.success(Unit)
    }

    override suspend fun getDishGroups() = safeApiCall {
        val response = apiService.getDishGroups()
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get dish groups")))
        }
    }

    override suspend fun getMenuDates() = safeApiCall {
        val response = apiService.getMenuDates()
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get menu dates")))
        }
    }

    override suspend fun getMenuTypes() = safeApiCall {
        val response = apiService.getMenuTypes()
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get menu types")))
        }
    }

    override suspend fun getDishTypes() = safeApiCall {
        val response = apiService.getDishTypes()
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get dish types")))
        }
    }

    override suspend fun getDishMeasures() = safeApiCall {
        val response = apiService.getDishMeasures()
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get dish measures")))
        }
    }

    override suspend fun getMenuItems(date: String, menuTypeId: Int, ageGroupId: Int, eatingId: Int) = safeApiCall {
        val response = apiService.getMenuItems(date, menuTypeId, ageGroupId, eatingId)
        if (response.success) {
            Result.success(response.toDomain())
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get menu items")))
        }
    }

    override suspend fun getMenuParents(eaterId: Int) = safeApiCall {
        val response = apiService.getMenuParents(eaterId)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get menu parents")))
        }
    }

    override suspend fun getMenuAdmin() = safeApiCall {
        val response = apiService.getMenuAdmin()
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get admin menu")))
        }
    }

    override suspend fun getMenuSchoolAdmin() = safeApiCall {
        val response = apiService.getMenuSchoolAdmin()
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get school admin menu")))
        }
    }

    override suspend fun getTableware(date: String, menuTypeId: Int, eatingId: Int) = safeApiCall {
        val response = apiService.getTableware(date, menuTypeId, eatingId)
        if (response.success) {
            Result.success(response.toDomain())
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get tableware")))
        }
    }

    override suspend fun getParentsBalance() = safeApiCall {
        val response = apiService.getParentsBalance()
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get parents balance")))
        }
    }

    override suspend fun getStatOrders(startDate: String, endDate: String) = safeApiCall {
        val response = apiService.getStatOrders(startDate, endDate)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get orders statistics")))
        }
    }

    override suspend fun getParentAllOrders(date: String, eatingId: Int) = safeApiCall {
        val response = apiService.getParentAllOrders(date, eatingId)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get parent orders")))
        }
    }

    override suspend fun getAccountActions(page: Int, perPage: Int) = safeApiCall {
        val response = apiService.getAccountActions(page, perPage)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get account actions")))
        }
    }

    override suspend fun getActs(schoolId: Int, page: Int, perPage: Int) = safeApiCall {
        val response = apiService.getActs(schoolId, page, perPage)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get acts documents")))
        }
    }

    override suspend fun getInvoices(schoolId: Int, page: Int, perPage: Int) = safeApiCall {
        val response = apiService.getInvoices(schoolId, page, perPage)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get invoices documents")))
        }
    }

    override suspend fun getMenuDocuments(schoolId: Int, page: Int, perPage: Int) = safeApiCall {
        val response = apiService.getMenuDocuments(schoolId, page, perPage)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get menu documents")))
        }
    }

    override suspend fun getNotifications(page: Int, perPage: Int) = safeApiCall {
        val response = apiService.getNotifications(page, perPage)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to get notifications")))
        }
    }

    override suspend fun markNotificationsRead(ids: List<String>) = safeApiCall {
        val response = apiService.markNotificationsRead(NotificationsReadRequest(ids = ids))
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(IllegalStateException(apiDetail(response.message, "Failed to mark notifications read")))
        }
    }

    override suspend fun initLiqPayPayment(request: LiqPayInitRequest) = safeApiCall {
        val response = apiService.initLiqPayPayment(request)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(
                IllegalStateException(response.message ?: "LiqPay init failed")
            )
        }
    }

    override suspend fun getLiqPayPayment(id: Int) = safeApiCall {
        val response = apiService.getLiqPayPayment(id)
        if (response.success && response.data != null) {
            Result.success(response)
        } else {
            Result.failure(
                IllegalStateException(response.message ?: "Failed to get payment status")
            )
        }
    }

    override suspend fun createOrder(request: OrderRequest) = safeApiCall {
        val response = apiService.createOrder(request)
        if (response.success) Result.success(response) else Result.failure(IllegalStateException(response.message ?: "Failed to create order"))
    }

    override suspend fun createSchoolOrder(items: List<SchoolOrderItem>) = safeApiCall {
        val response = apiService.createSchoolOrder(items)
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(
                IllegalStateException(
                    response.data?.message ?: response.message ?: "Failed to create school order"
                )
            )
        }
    }

    override suspend fun parentsCancelOrder(request: ParentsCancelOrderRequest) = safeApiCall {
        val response = apiService.parentsCancelOrder(request)
        if (response.success) {
            Result.success(response)
        } else {
            Result.failure(
                IllegalStateException(
                    response.data?.message ?: response.message ?: "Failed to cancel order"
                )
            )
        }
    }
}
