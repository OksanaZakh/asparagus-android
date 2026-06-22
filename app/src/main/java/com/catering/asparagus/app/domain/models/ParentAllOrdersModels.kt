package com.catering.asparagus.app.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParentAllOrdersResponse(
    val success: Boolean,
    val data: ParentAllOrdersData? = null,
    val message: String? = null
)

@Serializable
data class ParentAllOrdersData(
    val eaters: List<ParentAllOrdersEater> = emptyList(),
    @SerialName("eater-groups") val eaterGroups: List<ParentAllOrdersEaterGroup> = emptyList(),
    val orders: List<ParentAllOrdersEntry> = emptyList()
)

@Serializable
data class ParentAllOrdersEater(
    val id: Int,
    val name: String,
    val surname: String,
    val patronymic: String = "",
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("eatergroup_id") val eaterGroupId: Int,
    @SerialName("menu_types_id") val menuTypesId: Int? = null,
    val active: Int? = null
)

@Serializable
data class ParentAllOrdersEaterGroup(
    val id: Int,
    val name: String,
    @SerialName("school_id") val schoolId: Int? = null,
    @SerialName("age_groups_id") val ageGroupsId: Int? = null,
    val staff: Int? = null
)

@Serializable
data class ParentAllOrdersEntry(
    @SerialName("eater_id") val eaterId: Int,
    val order: List<ParentAllOrderItem> = emptyList()
)

@Serializable
data class ParentAllOrderItem(
    @SerialName("menu_point_id") val menuPointId: Int? = null,
    val type: String,
    @SerialName("dish_type_id") val dishTypeId: Int? = null,
    @SerialName("dish_type_name") val dishTypeName: String? = null,
    @SerialName("dish_name") val dishName: String? = null,
    @SerialName("tableware_id") val tablewareId: Int? = null,
    @SerialName("tableware_name") val tablewareName: String? = null,
    @SerialName("img_url") val imgUrl: String? = null
)
