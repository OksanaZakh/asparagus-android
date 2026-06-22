package com.catering.asparagus.app.domain.usecases

import com.catering.asparagus.app.domain.models.*
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import com.catering.asparagus.app.domain.repository.SessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationsUseCasesTest {

    @Test
    fun getNotifications_delegatesToRepository() = runBlocking {
        val page = 1
        val perPage = 10
        val expected = NotificationsResponse(
            success = true,
            data = PagedData(
                items = emptyList(),
                pagination = Pagination(page, perPage, 0, 1, false)
            )
        )
        val repo = FakeNotificationsRepo(
            getResult = Result.success(expected)
        )
        val actual = GetNotificationsUseCase(repo)(page, perPage)
        assertTrue(actual.isSuccess)
        assertSame(expected, actual.getOrNull())
        assertEquals(page, repo.lastGetPage)
        assertEquals(perPage, repo.lastGetPerPage)
    }

    @Test
    fun markNotificationsRead_delegatesToRepository() = runBlocking {
        val ids = listOf("a", "b")
        val expected = NotificationsReadResponse(
            success = true,
            data = NotificationsReadData(updated = 2)
        )
        val repo = FakeNotificationsRepo(markResult = Result.success(expected))
        val actual = MarkNotificationsReadUseCase(repo)(ids)
        assertTrue(actual.isSuccess)
        assertSame(expected, actual.getOrNull())
        assertEquals(ids, repo.lastMarkIds)
    }
}

private class FakeNotificationsRepo(
    private val getResult: Result<NotificationsResponse>? = null,
    private val markResult: Result<NotificationsReadResponse>? = null
) : AsparagusRepository {
    override val sessionFlow: StateFlow<SessionState> = MutableStateFlow(SessionState())
    var lastGetPage: Int? = null
    var lastGetPerPage: Int? = null
    var lastMarkIds: List<String>? = null

    override suspend fun getNotifications(page: Int, perPage: Int): Result<NotificationsResponse> {
        lastGetPage = page
        lastGetPerPage = perPage
        return getResult ?: notImplemented()
    }

    override suspend fun markNotificationsRead(ids: List<String>): Result<NotificationsReadResponse> {
        lastMarkIds = ids
        return markResult ?: notImplemented()
    }

    override suspend fun register(request: RegisterRequest): Result<AuthResponse> = notImplemented()
    override suspend fun login(request: LoginRequest): Result<AuthResponse> = notImplemented()
    override suspend fun verifyEmail(request: VerifyRequest): Result<AuthResponse> = notImplemented()
    override suspend fun resendVerificationCode(request: ResendCodeRequest): Result<Unit> = notImplemented()
    override suspend fun forgotPassword(request: ForgotPasswordRequest): Result<Unit> = notImplemented()
    override suspend fun resetPassword(request: ResetPasswordRequest): Result<Unit> = notImplemented()
    override suspend fun changePassword(request: ChangePasswordRequest): Result<Unit> = notImplemented()
    override suspend fun logout(): Result<Unit> = notImplemented()
    override suspend fun getProfile(): Result<UserProfileResponse> = notImplemented()
    override suspend fun getSchoolInfo(): Result<SchoolInfoResponse> = notImplemented()
    override suspend fun refreshChildOnboardingStatus(): Result<Boolean> = notImplemented()
    override suspend fun getEatersList(): Result<EatersListResponse> = notImplemented()
    override suspend fun getEaterGroups(): Result<EaterGroupsResponse> = notImplemented()
    override suspend fun createEater(request: CreateEaterRequest, updateSession: Boolean): Result<EatersListResponse> =
        notImplemented()
    override suspend fun updateEater(id: Int, request: UpdateEaterRequest): Result<EatersListResponse> = notImplemented()
    override suspend fun deleteEater(id: Int): Result<Unit> = notImplemented()
    override suspend fun unregister(): Result<Unit> = notImplemented()
    override suspend fun getDishGroups(): Result<DishGroupsResponse> = notImplemented()
    override suspend fun getMenuDates(): Result<MenuDatesResponse> = notImplemented()
    override suspend fun getMenuTypes(): Result<MenuTypesResponse> = notImplemented()
    override suspend fun getDishTypes(): Result<DishTypesResponse> = notImplemented()
    override suspend fun getDishMeasures(): Result<DishMeasuresResponse> = notImplemented()
    override suspend fun getMenuItems(
        date: String,
        menuTypeId: Int,
        ageGroupId: Int,
        eatingId: Int
    ): Result<MenuItemsResponse> = notImplemented()
    override suspend fun getMenuParents(eaterId: Int): Result<MenuParentsResponse> = notImplemented()
    override suspend fun getMenuAdmin(): Result<MenuParentsResponse> = notImplemented()
    override suspend fun getMenuSchoolAdmin(): Result<MenuSchoolAdminResponse> = notImplemented()
    override suspend fun getTableware(date: String, menuTypeId: Int, eatingId: Int): Result<TablewareResponse> =
        notImplemented()
    override suspend fun getParentsBalance(): Result<ParentsBalanceResponse> = notImplemented()
    override suspend fun getStatOrders(startDate: String, endDate: String): Result<StatOrdersResponse> = notImplemented()
    override suspend fun getParentAllOrders(date: String, eatingId: Int): Result<ParentAllOrdersResponse> = notImplemented()
    override suspend fun getAccountActions(page: Int, perPage: Int): Result<AccountActionResponse> = notImplemented()
    override suspend fun getActs(schoolId: Int, page: Int, perPage: Int): Result<ActDocumentsResponse> = notImplemented()
    override suspend fun getInvoices(schoolId: Int, page: Int, perPage: Int): Result<InvoiceDocumentsResponse> =
        notImplemented()
    override suspend fun getMenuDocuments(schoolId: Int, page: Int, perPage: Int): Result<MenuDocumentsResponse> =
        notImplemented()
    override suspend fun initLiqPayPayment(request: LiqPayInitRequest): Result<LiqPayInitResponse> = notImplemented()
    override suspend fun getLiqPayPayment(id: Int): Result<LiqPayPaymentStatusResponse> = notImplemented()
    override suspend fun createOrder(request: OrderRequest): Result<OrderResponse> = notImplemented()
    override suspend fun createSchoolOrder(items: List<SchoolOrderItem>): Result<SchoolOrderResponse> = notImplemented()
    override suspend fun parentsCancelOrder(request: ParentsCancelOrderRequest): Result<ParentsCancelOrderResponse> =
        notImplemented()

    private fun <T> notImplemented(): Result<T> = Result.failure(NotImplementedError("Not used in this test"))
}
