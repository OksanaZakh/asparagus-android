package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.MenuItem

/** Required sections ([DishType.required] == 1) must have a selected item when non-empty. */
internal fun isParentMealSelectionComplete(sections: List<DishTypeSection>): Boolean =
    sections.all { section ->
        if (section.dishType.required != 1) true
        else section.items.isEmpty() || section.selectedItemId != null
    }

/** Only explicitly selected dishes; optional sections with no selection contribute nothing. */
internal fun selectedParentMenuItems(sections: List<DishTypeSection>): List<MenuItem> =
    sections.mapNotNull { section ->
        val id = section.selectedItemId ?: return@mapNotNull null
        section.items.find { it.id == id }
    }
