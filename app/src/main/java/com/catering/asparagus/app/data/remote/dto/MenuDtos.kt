package com.catering.asparagus.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MenuItemsResponseDto(
    val success: Boolean,
    val data: List<MenuItemDto> = emptyList(),
    val message: String? = null
)

@Serializable
data class MenuItemDto(
    val id: Int,
    val name: String,
    val description: String? = null,
    val dish_types_id: Int,
    val measures_id: Int,
    val cnt: Int,
    val price_g: Double = 0.0,
    val price_t: Double = 0.0,
    val img_url: String? = null,
    val weight: String? = null
)

@Serializable
data class TablewareResponseDto(
    val success: Boolean,
    val data: List<TablewareItemDto> = emptyList(),
    val message: String? = null
)

@Serializable
data class TablewareItemDto(
    val id: Int,
    val name: String,
    val price_g: Double = 0.0,
    val price_t: Double = 0.0,
    val included_in_price: Boolean = false
)
