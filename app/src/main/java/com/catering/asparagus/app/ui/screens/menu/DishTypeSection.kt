package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.MenuItem

/**
 * Groups menu items by their dish type, with selection support.
 * When a dish type has multiple items, user can choose one.
 */
data class DishTypeSection(
    val dishType: DishType,
    val items: List<MenuItem>,
    val selectedItemId: Int? = null,
    /** School admin: quantities in this section count as "complex" portions for age-group meal pricing. */
    val countsTowardComplex: Boolean = false
)
