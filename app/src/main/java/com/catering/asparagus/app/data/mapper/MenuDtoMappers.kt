package com.catering.asparagus.app.data.mapper

import com.catering.asparagus.app.data.remote.dto.MenuItemDto
import com.catering.asparagus.app.data.remote.dto.MenuItemsResponseDto
import com.catering.asparagus.app.data.remote.dto.TablewareItemDto
import com.catering.asparagus.app.data.remote.dto.TablewareResponseDto
import com.catering.asparagus.app.domain.models.MenuItem
import com.catering.asparagus.app.domain.models.MenuItemsResponse
import com.catering.asparagus.app.domain.models.TablewareItem
import com.catering.asparagus.app.domain.models.TablewareResponse

fun MenuItemsResponseDto.toDomain(): MenuItemsResponse = MenuItemsResponse(
    success = success,
    data = data.map(MenuItemDto::toDomain),
    message = message
)

fun MenuItemDto.toDomain(): MenuItem = MenuItem(
    id = id,
    name = name,
    description = description,
    dishTypesId = dish_types_id,
    measuresId = measures_id,
    cnt = cnt,
    priceG = price_g,
    priceT = price_t,
    imgUrl = img_url,
    weight = weight
)

fun TablewareResponseDto.toDomain(): TablewareResponse = TablewareResponse(
    success = success,
    data = data.map(TablewareItemDto::toDomain),
    message = message
)

fun TablewareItemDto.toDomain(): TablewareItem = TablewareItem(
    id = id,
    name = name,
    priceG = price_g,
    priceT = price_t,
    includedInPrice = included_in_price
)
