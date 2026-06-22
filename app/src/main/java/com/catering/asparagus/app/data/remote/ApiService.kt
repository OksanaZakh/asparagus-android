package com.catering.asparagus.app.data.remote

import android.content.Context
import com.catering.asparagus.app.R
import com.catering.asparagus.app.data.remote.dto.MenuItemsResponseDto
import com.catering.asparagus.app.data.remote.dto.TablewareResponseDto
import com.catering.asparagus.app.domain.models.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class ApiService(
    private val client: HttpClient,
    private val baseUrl: String,
    private val context: Context
) {
    private val authBaseUrl = "$baseUrl/auth"
    private val schoolBaseUrl = "$baseUrl/school"
    private val eatersBaseUrl = "$baseUrl/eaters"
    private val dishBaseUrl = "$baseUrl/dish"
    private val menuBaseUrl = "$baseUrl/menu"
    private val menuV2BaseUrl = baseUrl.replace("/v1", "/v2") + "/menu"
    private val tablewareBaseUrl = "$baseUrl/tableware"
    private val orderBaseUrl = "$baseUrl/order"
    private val paymentsBaseUrl = "$baseUrl/payments"
    private val statV2BaseUrl = baseUrl.replace("/v1", "/v2") + "/stat"
    private val accountBaseUrl = "$baseUrl/account"
    private val actsBaseUrl = "$baseUrl/acts"
    private val invoicesBaseUrl = "$baseUrl/invoices"
    private val menuDocumentsBaseUrl = "$baseUrl/menu_documents"
    private val notificationsBaseUrl = "$baseUrl/notifications"

    suspend fun register(request: RegisterRequest): AuthResponse =
        post("$authBaseUrl/register", request)

    suspend fun login(request: LoginRequest): AuthResponse =
        post("$authBaseUrl/login", request)

    suspend fun verifyEmail(request: VerifyRequest): AuthResponse =
        post("$authBaseUrl/verify", request)

    suspend fun resendVerificationCode(request: ResendCodeRequest): AuthResponse =
        post("$authBaseUrl/resend-code", request)

    suspend fun changePassword(request: ChangePasswordRequest): ChangePasswordResponse =
        post("$authBaseUrl/change-password", request)

    suspend fun forgotPassword(request: ForgotPasswordRequest): ChangePasswordResponse =
        post("$authBaseUrl/forgot-password", request)

    suspend fun resetPassword(request: ResetPasswordRequest): ChangePasswordResponse =
        post("$authBaseUrl/reset-password", request)

    suspend fun logout() {
        post<Unit>("$authBaseUrl/logout", body = null)
    }

    suspend fun getAppVersion(): AppVersionResponse =
        get("$baseUrl/version")

    suspend fun getProfile(): UserProfileResponse =
        get("$authBaseUrl/profile")

    suspend fun getSchoolInfo(): SchoolInfoResponse =
        get("$schoolBaseUrl/info")

    suspend fun getEatersList(): EatersListResponse =
        get("$eatersBaseUrl/list")

    suspend fun getEatersListWithToken(token: String): EatersListResponse =
        get("$eatersBaseUrl/list") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }

    suspend fun getEaterGroups(): EaterGroupsResponse =
        get("$schoolBaseUrl/eater-groups")

    suspend fun createEater(request: CreateEaterRequest): EatersListResponse =
        post("$eatersBaseUrl/create", request)

    suspend fun updateEater(id: Int, request: UpdateEaterRequest): EatersListResponse =
        post("$eatersBaseUrl/$id/update", request)

    suspend fun deleteEater(id: Int) {
        post<Unit>("$eatersBaseUrl/$id/delete", null)
    }

    suspend fun unregister() {
        val response = client.post("$authBaseUrl/unregister") {
            header(HttpHeaders.Accept, "application/json")
        }
        return handleResponse(response)
    }

    suspend fun getDishGroups(): DishGroupsResponse =
        get("$dishBaseUrl/groups")

    suspend fun getMenuDates(): MenuDatesResponse =
        get("$menuBaseUrl/dates")

    suspend fun getMenuTypes(): MenuTypesResponse =
        get("$menuBaseUrl/types")

    suspend fun getDishTypes(): DishTypesResponse =
        get("$dishBaseUrl/types")

    suspend fun getDishMeasures(): DishMeasuresResponse =
        get("$dishBaseUrl/measures")

    suspend fun getMenuItems(date: String, menuTypeId: Int, ageGroupId: Int, eatingId: Int): MenuItemsResponseDto =
        get("$menuBaseUrl/$date/$menuTypeId/$ageGroupId/$eatingId")

    suspend fun getMenuParents(eaterId: Int): MenuParentsResponse =
        get("$menuV2BaseUrl/parents/$eaterId")

    /** Single request for admin menu (same structure as parents). */
    suspend fun getMenuAdmin(): MenuParentsResponse =
        get("$menuV2BaseUrl/admin")

    /** Single request for school menu for admin role: GET /api/v2/menu/school. */
    suspend fun getMenuSchoolAdmin(): MenuSchoolAdminResponse =
        get("$menuV2BaseUrl/school")

    suspend fun getTableware(date: String, menuTypeId: Int, eatingId: Int): TablewareResponseDto =
        get("$tablewareBaseUrl/$date/$menuTypeId/$eatingId")

    suspend fun getParentsBalance(): ParentsBalanceResponse =
        get("$orderBaseUrl/parents-balance")

    suspend fun initLiqPayPayment(request: LiqPayInitRequest): LiqPayInitResponse =
        post("$paymentsBaseUrl/liqpay/init", request)

    suspend fun getLiqPayPayment(id: Int): LiqPayPaymentStatusResponse =
        get("$paymentsBaseUrl/liqpay/$id")

    suspend fun getStatOrders(startDate: String, endDate: String): StatOrdersResponse =
        get("$statV2BaseUrl/orders/$startDate/$endDate")

    suspend fun getParentAllOrders(date: String, eatingId: Int): ParentAllOrdersResponse =
        get("$orderBaseUrl/get/parents/$date/all/$eatingId")

    suspend fun getAccountActions(page: Int, perPage: Int): AccountActionResponse =
        get("$accountBaseUrl/actions/$page/$perPage")

    suspend fun getActs(schoolId: Int, page: Int, perPage: Int): ActDocumentsResponse =
        get("$actsBaseUrl/$schoolId/$page/$perPage")

    suspend fun getInvoices(schoolId: Int, page: Int, perPage: Int): InvoiceDocumentsResponse =
        get("$invoicesBaseUrl/$schoolId/$page/$perPage")

    suspend fun getMenuDocuments(schoolId: Int, page: Int, perPage: Int): MenuDocumentsResponse =
        get("$menuDocumentsBaseUrl/$schoolId/$page/$perPage")

    suspend fun getNotifications(page: Int, perPage: Int): NotificationsResponse =
        get("$notificationsBaseUrl/$page/$perPage")

    suspend fun markNotificationsRead(request: NotificationsReadRequest): NotificationsReadResponse =
        post("$notificationsBaseUrl/read", request)

    /** Parent order: POST /api/v1/order/parents with eater_id + menu_point_id items. */
    suspend fun createOrder(request: OrderRequest): OrderResponse =
        post("$orderBaseUrl/parents", request)

    /** School admin order: POST /api/v1/order/school with menu_point_id + count items. */
    suspend fun createSchoolOrder(items: List<SchoolOrderItem>): SchoolOrderResponse =
        post("$orderBaseUrl/school", items)

    /** Cancel parent orders before deadline: POST /api/v1/order/parents-cancel */
    suspend fun parentsCancelOrder(request: ParentsCancelOrderRequest): ParentsCancelOrderResponse =
        post("$orderBaseUrl/parents-cancel", request)

    private suspend inline fun <reified T> get(url: String): T {
        val response = client.get(url)
        return handleResponse(response)
    }

    private suspend inline fun <reified T> get(
        url: String,
        crossinline builder: HttpRequestBuilder.() -> Unit
    ): T {
        val response = client.get(url, builder)
        return handleResponse(response)
    }

    private suspend inline fun <reified T> post(
        url: String,
        body: Any?,
        crossinline builder: HttpRequestBuilder.() -> Unit = {}
    ): T {
        val response = client.post(url) {
            contentType(ContentType.Application.Json)
            if (body != null) {
                setBody(body)
            }
            builder()
        }
        return handleResponse(response)
    }

    private suspend inline fun <reified T> handleResponse(response: io.ktor.client.statement.HttpResponse): T {
        if (response.status.value in 200..299) {
            if (T::class == Unit::class) {
                @Suppress("UNCHECKED_CAST")
                return Unit as T
            }
            return response.body()
        }
        val error = runCatching { response.body<ErrorResponse>() }.getOrNull()
        val message = error?.error?.message ?: error?.message ?: context.getString(R.string.error_server_with_code, response.status.value)
        throw ApiException(response.status, message, error)
    }
}

class ApiException(
    val status: HttpStatusCode,
    override val message: String,
    val errorBody: ErrorResponse? = null
) : Exception(message)
