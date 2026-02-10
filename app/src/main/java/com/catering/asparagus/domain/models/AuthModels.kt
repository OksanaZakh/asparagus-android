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
    val name: String,
    val code: String,
    @SerialName("order_policy") val orderPolicy: String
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
    val patronymic: String,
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
    val patronymic: String? = null,
    @SerialName("eatergroup_id") val eaterGroupId: Int,
    @SerialName("menu_types_id") val menuTypesId: Int
)
