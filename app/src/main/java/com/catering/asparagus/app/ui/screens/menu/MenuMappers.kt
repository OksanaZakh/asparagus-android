package com.catering.asparagus.app.ui.screens.menu

import android.util.Log
import com.catering.asparagus.app.domain.models.MenuDayItem
import com.catering.asparagus.app.domain.models.MenuItem
import com.catering.asparagus.app.domain.models.MenuSchoolAdminItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private const val TAG = "MenuMappers"

internal fun parseMenuDeadline(raw: String): LocalDateTime? {
    val formats = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    )
    for (fmt in formats) {
        try {
            return LocalDateTime.parse(raw, fmt)
        } catch (_: DateTimeParseException) { /* try next */ }
    }
    Log.w(TAG, "Could not parse deadline: $raw")
    return null
}

internal fun mapParentDayItemToMenuItem(
    dto: MenuDayItem,
    dishTypeId: Int,
    eatingPriceKopiykas: Int,
    dishTypePriceKopiykas: Int
): MenuItem {
    val (priceG, priceT) = if (eatingPriceKopiykas > 0) {
        eatingPriceKopiykas.toDouble() to 0.0
    } else {
        0.0 to dishTypePriceKopiykas.toDouble()
    }
    return MenuItem(
        id = dto.id,
        name = dto.name,
        description = dto.description.takeIf { it.isNotBlank() },
        dishTypesId = dishTypeId,
        measuresId = dto.measureId,
        cnt = dto.count.coerceAtLeast(1),
        priceG = priceG,
        priceT = priceT,
        imgUrl = dto.imgUrl,
        weight = null
    )
}

internal fun mapAdminSchoolItemToMenuItem(
    dto: MenuSchoolAdminItem,
    dishTypeId: Int,
    dishTypePriceKopiykas: Int
): MenuItem = MenuItem(
    id = dto.id,
    name = dto.name,
    description = dto.description.takeIf { it.isNotBlank() },
    dishTypesId = dishTypeId,
    measuresId = dto.measureId,
    cnt = dto.count.coerceAtLeast(1),
    priceG = 0.0,
    priceT = dishTypePriceKopiykas.toDouble(),
    imgUrl = dto.imgUrl,
    weight = null
)
