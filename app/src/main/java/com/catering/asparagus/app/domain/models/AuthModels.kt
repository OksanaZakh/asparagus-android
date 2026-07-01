package com.catering.asparagus.app.domain.models

import com.catering.asparagus.app.domain.serialization.FlexibleBooleanSerializer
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
data class ResendCodeRequest(
    val email: String
)

@Serializable
data class ForgotPasswordRequest(
    val email: String
)

@Serializable
data class ResetPasswordRequest(
    val code: String,
    @SerialName("new_password") val newPassword: String
)

@Serializable
data class ChangePasswordRequest(
    val password: String,
    @SerialName("new_password") val newPassword: String
)

/** Відповідь на change-password: `data` може бути `[]` — поле не декодуємо, `ignoreUnknownKeys` його ігнорує. */
@Serializable
data class ChangePasswordResponse(
    val success: Boolean,
    val message: String? = null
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
    val message: String? = null,
    val details: Map<String, List<String>>? = null
)

@Serializable
data class UserProfileResponse(
    val success: Boolean,
    val data: UserProfile? = null,
    val message: String? = null
)

@Serializable
data class UserProfile(
    val id: Int,
    val name: String,
    val surname: String,
    val patronymic: String,
    val phone: String,
    /** May be null after password change or when the server clears pending email verification. */
    @SerialName("email_code") val emailCode: String? = null,
    val email: String,
    @SerialName("school_id") val schoolId: Int,
    val active: Int = 1,
    @SerialName("account_activity") val accountActivity: List<UserProfileAccountActivityItem> = emptyList(),
    val balance: Int = 0,
    @Serializable(with = FlexibleBooleanSerializer::class)
    @SerialName("view_orders") val viewOrders: Boolean? = null
)

@Serializable
data class UserProfileAccountActivityItem(
    val datetime: String,
    val description: String,
    val amount: Int
)

enum class UserRole(val raw: String) {
    admin("admin"),
    parent("parent");

    companion object {
        fun fromRaw(raw: String?): UserRole? = entries.firstOrNull { it.raw == raw }
    }
}

@Serializable
data class SchoolInfoResponse(
    val success: Boolean,
    val data: SchoolInfo? = null,
    val message: String? = null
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
    val data: List<Eater> = emptyList(),
    val message: String? = null
)

@Serializable
data class Eater(
    val id: Int,
    val name: String,
    val surname: String,
    val patronymic: String = "",
    @SerialName("eatergroup_id") val eaterGroupId: Int,
    @SerialName("menu_types_id") val menuTypesId: Int,
    val active: Boolean = true
)

/**
 * Staff eaters are those whose [Eater.eaterGroupId] matches a row from
 * `GET /api/v1/school/eater-groups` with [EaterGroup.staff] == 1.
 */
fun Eater.isInstitutionStaffEater(eaterGroups: List<EaterGroup>): Boolean =
    eaterGroups.any { it.id == eaterGroupId && it.staff == 1 }

@Serializable
data class EaterGroupsResponse(
    val success: Boolean,
    val data: List<EaterGroup> = emptyList(),
    val message: String? = null
)

@Serializable
data class EaterGroup(
    val id: Int,
    val name: String,
    @SerialName("school_id") val schoolId: Int,
    val staff: Int,
    @SerialName("age_groups_id") val ageGroupsId: Int? = null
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
    val data: List<DishGroup> = emptyList(),
    val message: String? = null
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
    val data: List<String> = emptyList(),
    val message: String? = null
)

// --- Menu Types ---

@Serializable
data class MenuTypesResponse(
    val success: Boolean,
    val data: List<MenuType> = emptyList(),
    val message: String? = null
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
    val data: List<DishType> = emptyList(),
    val message: String? = null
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
    val data: List<DishMeasure> = emptyList(),
    val message: String? = null
)

@Serializable
data class DishMeasure(
    val id: Int,
    val name: String
)

// --- Menu Items (dishes for a specific date/eater/eating) ---

data class MenuItemsResponse(
    val success: Boolean,
    val data: List<MenuItem> = emptyList(),
    val message: String? = null
)

data class MenuItem(
    val id: Int,
    val name: String,
    val description: String? = null,
    val dishTypesId: Int,
    val measuresId: Int,
    val cnt: Int,
    /** Price (e.g. in kopiykas or UAH). If non-zero: price per complex (same for all items in the meal). */
    val priceG: Double = 0.0,
    /** Price (e.g. in kopiykas or UAH). If non-zero: price per dish group; meal price = sum of selected groups. */
    val priceT: Double = 0.0,
    val imgUrl: String? = null,
    /** Optional weight string from API v2 (e.g. "100 г"). When set, UI can show this instead of cnt + measure. */
    val weight: String? = null
)

// --- Tableware (packaging / serving for a specific date/eater/eating) ---

data class TablewareResponse(
    val success: Boolean,
    val data: List<TablewareItem> = emptyList(),
    val message: String? = null
)

data class TablewareItem(
    val id: Int,
    val name: String,
    val priceG: Double = 0.0,
    val priceT: Double = 0.0,
    val includedInPrice: Boolean = false
)


@Serializable
data class MenuParentsResponse(
    val success: Boolean,
    val data: MenuParentsData? = null,
    val message: String? = null
)

@Serializable
data class MenuParentsData(
    val eater: MenuParentsEater,
    @SerialName("age_groups") val ageGroups: List<MenuParentsAgeGroup> = emptyList(),
    @SerialName("menu_types") val menuTypes: List<MenuParentsMenuType> = emptyList(),
    @SerialName("dish_groups") val dishGroups: List<MenuParentsDishGroup> = emptyList(),
    @SerialName("dish_types") val dishTypes: List<MenuParentsDishType> = emptyList(),
    val measures: List<MenuParentsMeasure> = emptyList(),
    val days: List<MenuDay>
)

@Serializable
data class MenuParentsEater(
    val id: Int,
    val name: String,
    val surname: String = "",
    val patronymic: String = "",
    @SerialName("age_group_id") val ageGroupId: Int,
    @SerialName("menu_type_id") val menuTypeId: Int,
    @SerialName("school_name") val schoolName: String = "",
    @SerialName("eater_group_id") val eaterGroupId: Int = 0,
    @SerialName("eater_group_name") val eaterGroupName: String = ""
)

@Serializable
data class MenuParentsAgeGroup(
    val id: Int,
    val name: String,
    val staff: Int = 0
)

@Serializable
data class MenuParentsMenuType(
    val id: Int,
    val name: String
)

@Serializable
data class MenuParentsDishGroup(
    val id: Int,
    val name: String
)

@Serializable
data class MenuParentsDishType(
    val id: Int,
    val name: String
)

@Serializable
data class MenuParentsMeasure(
    val id: Int,
    val name: String
)

@Serializable
data class MenuDay(
    val date: String,
    val eatings: List<MenuDayEating> = emptyList()
)

@Serializable
data class MenuDayEating(
    @SerialName("eating_id") val eatingId: Int,
    val price: Int,
    val deadline: String? = null,
    @SerialName("dish_types") val dishTypes: List<MenuDayDishType> = emptyList()
)

@Serializable
data class MenuDayDishType(
    @SerialName("dish_type_id") val dishTypeId: Int,
    val items: List<MenuDayItem> = emptyList(),
    val price: Int = 0,
    @SerialName("required_dish_type") val requiredDishType: Int = 0
)

@Serializable
data class MenuDayItem(
    val id: Int,
    val name: String,
    val description: String = "",
    val count: Int = 0,
    @SerialName("measure_id") val measureId: Int = 0,
    @SerialName("img_url") val imgUrl: String? = null,
    val ordered: Boolean = false
)

@Serializable
data class MenuSchoolAdminResponse(
    val success: Boolean,
    val data: MenuSchoolAdminData? = null,
    val message: String? = null
)

@Serializable
data class MenuSchoolAdminData(
    @SerialName("age_groups") val ageGroups: List<MenuParentsAgeGroup> = emptyList(),
    @SerialName("menu_types") val menuTypes: List<MenuParentsMenuType> = emptyList(),
    @SerialName("dish_groups") val dishGroups: List<MenuParentsDishGroup> = emptyList(),
    @SerialName("dish_types") val dishTypes: List<MenuParentsDishType> = emptyList(),
    val measures: List<MenuParentsMeasure> = emptyList(),
    val days: List<MenuSchoolAdminDay> = emptyList()
)

@Serializable
data class MenuSchoolAdminDay(
    val date: String,
    val eatings: List<MenuSchoolAdminEating> = emptyList()
)

@Serializable
data class MenuSchoolAdminEating(
    @SerialName("eating_id") val eatingId: Int,
    val deadline: String? = null,
    @SerialName("menu_types") val menuTypes: List<MenuSchoolAdminMenuType> = emptyList()
)

@Serializable
data class MenuSchoolAdminMenuType(
    @SerialName("menu_type_id") val menuTypeId: Int,
    @SerialName("age_groups") val ageGroups: List<MenuSchoolAdminAgeGroup> = emptyList(),
    val tableware: List<MenuSchoolAdminTableware> = emptyList()
)

@Serializable
data class MenuSchoolAdminAgeGroup(
    @SerialName("age_group_id") val ageGroupId: Int,
    val price: Int = 0,
    @SerialName("dish_types") val dishTypes: List<MenuSchoolAdminDishType> = emptyList()
)

@Serializable
data class MenuSchoolAdminTableware(
    val id: Int,
    @SerialName("tableware_id") val tablewareId: Int,
    val name: String,
    val ordered: Int = 0,
    /** 1 = included in pairing/meal cost — no radio selection in UI. */
    @SerialName("included_in_price") val includedInPrice: Int = 0
)

@Serializable
data class MenuSchoolAdminDishType(
    @SerialName("dish_type_id") val dishTypeId: Int,
    val items: List<MenuSchoolAdminItem> = emptyList(),
    val price: Int = 0,
    @SerialName("required_dish_type") val requiredDishType: Int = 0,
    /** 1 = dish type counts toward "complex" portions for age-group pricing ([MenuSchoolAdminAgeGroup.price]). */
    @SerialName("is_main") val isMain: Int = 0
)

@Serializable
data class MenuSchoolAdminItem(
    val id: Int,
    val name: String,
    val description: String = "",
    val count: Int = 0,
    @SerialName("measure_id") val measureId: Int = 0,
    @SerialName("img_url") val imgUrl: String? = null,
    /** API returns 0/1 for admin payload. */
    val ordered: Int = 0
)

@Serializable
data class ParentsBalanceData(
    val balance: Int
)

@Serializable
data class ParentsBalanceResponse(
    val success: Boolean,
    val data: ParentsBalanceData? = null,
    val message: String? = null
)

@Serializable
data class OrderRequestItem(
    @SerialName("menu_point_id") val menuPointId: Int
)

@Serializable
data class OrderRequest(
    @SerialName("eater_id") val eaterId: Int,
    val items: List<OrderRequestItem>
)

@Serializable
data class OrderResponse(
    val success: Boolean,
    val message: String? = null
)

@Serializable
data class SchoolOrderItem(
    @SerialName("menu_point_id") val menuPointId: Int,
    val count: Int
)

@Serializable
data class SchoolOrderResponseData(
    val message: String
)

@Serializable
data class SchoolOrderResponse(
    val success: Boolean,
    val data: SchoolOrderResponseData? = null,
    val message: String? = null
)

/** POST /api/v1/order/parents-cancel — cancel parent orders for given date/meal slots. */
@Serializable
data class ParentsCancelOrderItem(
    val date: String,
    @SerialName("eating_id") val eatingId: Int
)

@Serializable
data class ParentsCancelOrderRequest(
    @SerialName("eater_id") val eaterId: Int,
    val items: List<ParentsCancelOrderItem>
)

@Serializable
data class ParentsCancelOrderData(
    val message: String
)

@Serializable
data class ParentsCancelOrderResponse(
    val success: Boolean,
    val data: ParentsCancelOrderData? = null,
    val message: String? = null
)

@Serializable
data class StatOrdersResponse(
    val success: Boolean,
    val data: StatOrdersData? = null,
    val message: String? = null
)

@Serializable
data class StatOrdersData(
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String,
    @SerialName("age_groups") val ageGroups: List<MenuParentsAgeGroup> = emptyList(),
    @SerialName("menu_types") val menuTypes: List<MenuParentsMenuType> = emptyList(),
    @SerialName("dish_groups") val dishGroups: List<MenuParentsDishGroup> = emptyList(),
    @SerialName("dish_types") val dishTypes: List<MenuParentsDishType> = emptyList(),
    val measures: List<MenuParentsMeasure> = emptyList(),
    val eatings: List<StatOrdersEating> = emptyList(),
    val days: List<StatOrdersDay> = emptyList(),
)

@Serializable
data class StatOrdersDay(
    val date: String,
    val eatings: List<StatOrdersEating> = emptyList(),
)

@Serializable
data class StatOrdersEating(
    @SerialName("eating_id") val eatingId: Int,
    @SerialName("menu_types") val menuTypes: List<StatOrdersMenuType> = emptyList()
)

@Serializable
data class StatOrdersMenuType(
    @SerialName("menu_type_id") val menuTypeId: Int,
    @SerialName("age_groups") val ageGroups: List<StatOrdersAgeGroup> = emptyList(),
    val tableware: List<StatOrdersTableware> = emptyList()
)

@Serializable
data class StatOrdersAgeGroup(
    @SerialName("age_group_id") val ageGroupId: Int,
    val price: Int = 0,
    @SerialName("dish_types") val dishTypes: List<StatOrdersDishType> = emptyList()
)

@Serializable
data class StatOrdersDishType(
    @SerialName("dish_type_id") val dishTypeId: Int,
    @SerialName("required_dish_type") val requiredDishType: Int = 0,
    val items: List<StatOrdersItem> = emptyList(),
    val price: Int = 0,
    @SerialName("is_main") val isMain: Int = 0
)

@Serializable
data class StatOrdersItem(
    val id: Int,
    val name: String,
    val description: String = "",
    val count: Int = 0,
    @SerialName("measure_id") val measureId: Int = 0,
    @SerialName("img_url") val imgUrl: String? = null,
    val ordered: Int = 0
)

@Serializable
data class StatOrdersTableware(
    val id: Int? = null,
    @SerialName("tableware_id") val tablewareId: Int? = null,
    val name: String = "",
    val ordered: Int = 0,
    @SerialName("included_in_price") val includedInPrice: Int = 0
)

@Serializable
data class Pagination(
    val page: Int,
    @SerialName("per_page") val perPage: Int,
    val total: Int,
    @SerialName("last_page") val lastPage: Int,
    @SerialName("has_more") val hasMore: Boolean
)

@Serializable
data class PagedData<T>(
    val items: List<T> = emptyList(),
    val pagination: Pagination
)

@Serializable
data class AccountActionResponse(
    val success: Boolean,
    val data: PagedData<AccountActionItem>? = null,
    val message: String? = null
)

@Serializable
data class AccountActionItem(
    val datetime: String,
    val description: String,
    val amount: Int
)

@Serializable
data class ActDocumentsResponse(
    val success: Boolean,
    val data: PagedData<ActDocumentItem>? = null,
    val message: String? = null
)

@Serializable
data class ActDocumentItem(
    val id: Int,
    @SerialName("school_id") val schoolId: Int,
    val num: String,
    @SerialName("date_start") val dateStart: String,
    @SerialName("date_end") val dateEnd: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("file_url") val fileUrl: String
)

@Serializable
data class InvoiceDocumentsResponse(
    val success: Boolean,
    val data: PagedData<InvoiceDocumentItem>? = null,
    val message: String? = null
)

@Serializable
data class InvoiceDocumentItem(
    val id: Int,
    @SerialName("school_id") val schoolId: Int,
    val num: String,
    @SerialName("date_start") val dateStart: String,
    @SerialName("date_end") val dateEnd: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("file_url") val fileUrl: String
)

@Serializable
data class MenuDocumentsResponse(
    val success: Boolean,
    val data: PagedData<MenuDocumentItem>? = null,
    val message: String? = null
)

@Serializable
data class MenuDocumentItem(
    val id: Int,
    @SerialName("school_id") val schoolId: Int,
    @SerialName("menu_type_id") val menuTypeId: Int,
    @SerialName("date_start") val dateStart: String,
    @SerialName("date_end") val dateEnd: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("file_url") val fileUrl: String
)

/** GET /api/v1/notifications/{page}/{per_page} */
@Serializable
data class NotificationItem(
    val id: String,
    val datetime: String,
    val title: String,
    val body: String,
    val read: Boolean,
    @SerialName("event_code") val eventCode: String = "",
    @SerialName("event_id") val eventId: Int = 0
)

@Serializable
data class NotificationsResponse(
    val success: Boolean,
    val data: PagedData<NotificationItem>? = null,
    val message: String? = null
)

/** POST /api/v1/notifications/read */
@Serializable
data class NotificationsReadRequest(
    val ids: List<String>
)

@Serializable
data class NotificationsReadData(
    val updated: Int
)

@Serializable
data class NotificationsReadResponse(
    val success: Boolean,
    val data: NotificationsReadData? = null,
    val message: String? = null
)
