package com.catering.asparagus.app.domain.repository

import com.catering.asparagus.app.domain.models.*
import kotlinx.coroutines.flow.StateFlow

data class SessionState(
    val token: String? = null,
    /** User role from auth (`parent` / `admin`). Separate from school [orderPolicy]. */
    val userRole: String? = null,
    /** School order policy from `GET /school/info`. */
    val orderPolicy: String? = null,
    val schoolName: String? = null,
    val needsChildOnboarding: Boolean? = null,
    /** From `GET /auth/profile` — parent users may view all school orders when true. */
    val viewOrders: Boolean = false
) {
    val isAuthenticated: Boolean = token != null
    val role: UserRole? = UserRole.fromRaw(userRole) ?: UserRole.fromRaw(orderPolicy)
    val isAdmin: Boolean = role == UserRole.admin
    val isParent: Boolean = role == UserRole.parent
    val showsManagementTab: Boolean = isAdmin || viewOrders
}

interface AsparagusRepository {
    val sessionFlow: StateFlow<SessionState>

    suspend fun register(request: RegisterRequest): Result<AuthResponse>
    suspend fun login(request: LoginRequest): Result<AuthResponse>
    suspend fun verifyEmail(request: VerifyRequest): Result<AuthResponse>
    suspend fun resendVerificationCode(request: ResendCodeRequest): Result<Unit>
    suspend fun forgotPassword(request: ForgotPasswordRequest): Result<Unit>
    suspend fun resetPassword(request: ResetPasswordRequest): Result<Unit>
    suspend fun changePassword(request: ChangePasswordRequest): Result<Unit>
    suspend fun logout(): Result<Unit>
    suspend fun getProfile(): Result<UserProfileResponse>
    suspend fun getSchoolInfo(): Result<SchoolInfoResponse>
    /** Syncs [SessionState.needsChildOnboarding] with the server eaters list for parent users. */
    suspend fun refreshChildOnboardingStatus(): Result<Boolean>
    suspend fun getEatersList(): Result<EatersListResponse>
    suspend fun getEaterGroups(): Result<EaterGroupsResponse>
    /**
     * Creates eater and optionally updates session-derived onboarding flag.
     * Side effect is explicit via [updateSession].
     */
    suspend fun createEater(request: CreateEaterRequest, updateSession: Boolean = true): Result<EatersListResponse>
    suspend fun updateEater(id: Int, request: UpdateEaterRequest): Result<EatersListResponse>
    suspend fun deleteEater(id: Int): Result<Unit>
    suspend fun unregister(): Result<Unit>
    suspend fun getDishGroups(): Result<DishGroupsResponse>
    suspend fun getMenuDates(): Result<MenuDatesResponse>
    suspend fun getMenuTypes(): Result<MenuTypesResponse>
    suspend fun getDishTypes(): Result<DishTypesResponse>
    suspend fun getDishMeasures(): Result<DishMeasuresResponse>
    suspend fun getMenuItems(date: String, menuTypeId: Int, ageGroupId: Int, eatingId: Int): Result<MenuItemsResponse>
    suspend fun getMenuParents(eaterId: Int): Result<MenuParentsResponse>
    suspend fun getMenuAdmin(): Result<MenuParentsResponse>
    suspend fun getMenuSchoolAdmin(): Result<MenuSchoolAdminResponse>
    suspend fun getTableware(date: String, menuTypeId: Int, eatingId: Int): Result<TablewareResponse>
    suspend fun getParentsBalance(): Result<ParentsBalanceResponse>
    suspend fun getStatOrders(startDate: String, endDate: String): Result<StatOrdersResponse>
    suspend fun getParentAllOrders(date: String, eatingId: Int): Result<ParentAllOrdersResponse>
    suspend fun getAccountActions(page: Int, perPage: Int): Result<AccountActionResponse>
    suspend fun getActs(schoolId: Int, page: Int, perPage: Int): Result<ActDocumentsResponse>
    suspend fun getInvoices(schoolId: Int, page: Int, perPage: Int): Result<InvoiceDocumentsResponse>
    suspend fun getMenuDocuments(schoolId: Int, page: Int, perPage: Int): Result<MenuDocumentsResponse>
    suspend fun getNotifications(page: Int, perPage: Int): Result<NotificationsResponse>
    suspend fun markNotificationsRead(ids: List<String>): Result<NotificationsReadResponse>
    suspend fun initLiqPayPayment(request: LiqPayInitRequest): Result<LiqPayInitResponse>
    suspend fun getLiqPayPayment(id: Int): Result<LiqPayPaymentStatusResponse>
    suspend fun createOrder(request: OrderRequest): Result<OrderResponse>
    suspend fun createSchoolOrder(items: List<SchoolOrderItem>): Result<SchoolOrderResponse>
    suspend fun parentsCancelOrder(request: ParentsCancelOrderRequest): Result<ParentsCancelOrderResponse>
}
