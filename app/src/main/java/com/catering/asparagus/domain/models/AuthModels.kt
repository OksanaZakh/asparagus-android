package com.catering.asparagus.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val name: String,
    val surname: String,
    val patronymic: String,
    val phone: String,
    val code: String,
    @SerialName("is_staff") val isStaff: Int,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class VerifyRequest(
    val email: String,
    val code: String
)

@Serializable
data class AuthResponse(
    val success: Boolean,
    val data: AuthData? = null,
    val message: String? = null
)

@Serializable
data class AuthData(
    val token: String? = null,
    val role: String? = null,
    val message: String? = null
)

@Serializable
data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: Map<String, List<String>>? = null,
    val error: ErrorDetail? = null
)

@Serializable
data class ErrorDetail(
    val code: String? = null,
    val message: String? = null
)

@Serializable
data class UserProfileResponse(
    val success: Boolean,
    val data: UserProfile
)

@Serializable
data class UserProfile(
    val id: Int,
    val name: String,
    val surname: String,
    val patronymic: String,
    val phone: String,
    @SerialName("email_code") val emailCode: String,
    val email: String,
    @SerialName("school_id") val schoolId: Int
)

enum class UserRole(val raw: String) {
    admin("admin"),
    parent("parent")
}

@Serializable
data class SchoolInfoResponse(
    val success: Boolean,
    val data: SchoolInfo
)

@Serializable
data class SchoolInfo(
    val id: Int,
    @SerialName("organization_id") val organizationId: Int? = null,
    val name: String,
    val code: String,
    val phone: String? = null,
    @SerialName("order_policy") val orderPolicy: String,
    @SerialName("price_policy") val pricePolicy: String? = null,
    val pack: Int? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class EatersListResponse(
    val success: Boolean,
    val data: List<Eater>
)

@Serializable
data class Eater(
    val id: Int,
    val name: String,
    val surname: String,
    val patronymic: String? = null,
    @SerialName("menu_types_id") val menuTypesId: Int,
    @SerialName("user_id") val userId: Int,
    @SerialName("eatergroup_id") val eaterGroupId: Int
)

@Serializable
data class EaterGroupsResponse(
    val success: Boolean,
    val data: List<EaterGroup>
)

@Serializable
data class EaterGroup(
    val id: Int,
    val name: String,
    @SerialName("school_id") val schoolId: Int,
    val staff: Int
)

@Serializable
data class CreateEaterRequest(
    val name: String,
    val surname: String,
    val patronymic: String,
    @SerialName("eatergroup_id") val eaterGroupId: Int,
    @SerialName("menu_types_id") val menuTypesId: Int
)

@Serializable
data class UpdateEaterRequest(
    val name: String,
    val surname: String,
    val patronymic: String,
    @SerialName("eatergroup_id") val eaterGroupId: Int,
    @SerialName("menu_types_id") val menuTypesId: Int
)

// --- Dish Groups ---

@Serializable
data class DishGroupsResponse(
    val success: Boolean,
    val data: List<DishGroup>
)

@Serializable
data class DishGroup(
    val id: Int,
    val name: String,
    val ord: Int
)

// --- Menu Dates ---

@Serializable
data class MenuDatesResponse(
    val success: Boolean,
    val data: List<String>
)

// --- Menu Types ---

@Serializable
data class MenuTypesResponse(
    val success: Boolean,
    val data: List<MenuType>
)

@Serializable
data class MenuType(
    val id: Int,
    val name: String,
    val ord: Int
)

// --- Dish Types ---

@Serializable
data class DishTypesResponse(
    val success: Boolean,
    val data: List<DishType>
)

@Serializable
data class DishType(
    val id: Int,
    val name: String,
    val ord: Int,
    val required: Int
)

// --- Dish Measures ---

@Serializable
data class DishMeasuresResponse(
    val success: Boolean,
    val data: List<DishMeasure>
)

@Serializable
data class DishMeasure(
    val id: Int,
    val name: String
)

// --- Menu Items (dishes for a specific date/eater/eating) ---

@Serializable
data class MenuItemsResponse(
    val success: Boolean,
    val data: List<MenuItem>
)

@Serializable
data class MenuItem(
    val id: Int,
    val name: String,
    val description: String? = null,
    @SerialName("dish_types_id") val dishTypesId: Int,
    @SerialName("measures_id") val measuresId: Int,
    val cnt: Int,
    /** Price (e.g. in kopiykas or UAH). If non-zero: price per complex (same for all items in the meal). */
    @SerialName("price_g") val priceG: Double = 0.0,
    /** Price (e.g. in kopiykas or UAH). If non-zero: price per dish group; meal price = sum of selected groups. */
    @SerialName("price_t") val priceT: Double = 0.0,
    @SerialName("img_url") val imgUrl: String? = null
)

// --- Tableware (packaging / serving for a specific date/eater/eating) ---

@Serializable
data class TablewareResponse(
    val success: Boolean,
    val data: List<TablewareItem>
)

@Serializable
data class TablewareItem(
    val id: Int,
    val name: String,
    @SerialName("price_g") val priceG: Double = 0.0,
    @SerialName("price_t") val priceT: Double = 0.0
)
