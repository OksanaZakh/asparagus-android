package com.catering.asparagus.data.remote

import com.catering.asparagus.domain.models.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class ApiService(
    private val client: HttpClient,
    private val baseUrl: String
) {
    private val authBaseUrl = "$baseUrl/auth"
    private val schoolBaseUrl = "$baseUrl/school"
    private val eatersBaseUrl = "$baseUrl/eaters"
    private val dishBaseUrl = "$baseUrl/dish"
    private val menuBaseUrl = "$baseUrl/menu"
    private val tablewareBaseUrl = "$baseUrl/tableware"

    suspend fun register(request: RegisterRequest): AuthResponse =
        post("$authBaseUrl/register", request)

    suspend fun login(request: LoginRequest): AuthResponse =
        post("$authBaseUrl/login", request)

    suspend fun verifyEmail(request: VerifyRequest): AuthResponse =
        post("$authBaseUrl/verify", request)

    suspend fun logout() {
        post<Unit>("$authBaseUrl/logout", body = null)
    }

    suspend fun getProfile(): UserProfileResponse =
        get("$authBaseUrl/profile")

    suspend fun getSchoolInfo(): SchoolInfoResponse =
        get("$schoolBaseUrl/info")

    suspend fun getEatersList(): EatersListResponse =
        get("$eatersBaseUrl/list")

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
        post<Unit>("$authBaseUrl/unregister", null)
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

    suspend fun getMenuItems(date: String, menuTypeId: Int, ageGroupId: Int, eatingId: Int): MenuItemsResponse =
        get("$menuBaseUrl/$date/$menuTypeId/$ageGroupId/$eatingId")

    suspend fun getTableware(date: String, menuTypeId: Int, eatingId: Int): TablewareResponse =
        get("$tablewareBaseUrl/$date/$menuTypeId/$eatingId")

    private suspend inline fun <reified T> get(url: String): T {
        val response = client.get(url)
        return handleResponse(response)
    }

    private suspend inline fun <reified T> post(url: String, body: Any?): T {
        val response = client.post(url) {
            contentType(ContentType.Application.Json)
            if (body != null) {
                setBody(body)
            }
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
        val message = error?.error?.message ?: error?.message ?: "Server error: ${response.status.value}"
        throw ApiException(response.status, message, error)
    }
}

class ApiException(
    val status: HttpStatusCode,
    override val message: String,
    val errorBody: ErrorResponse? = null
) : Exception(message)
