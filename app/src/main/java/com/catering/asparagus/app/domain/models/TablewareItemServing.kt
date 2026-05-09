package com.catering.asparagus.app.domain.models

/**
 * Same condition as the UI `when` that shows the "Входить у вартість" copy (no separate surcharge line).
 */
fun TablewareItem.showsIncludedInPriceLabel(): Boolean =
    priceG <= 0 && priceT <= 0

/**
 * Radio is hidden: explicit API flag, or when serving price is zero (no separate surcharge).
 */
fun TablewareItem.isServingIncludedInMealNoRadio(): Boolean =
    includedInPrice || showsIncludedInPriceLabel()

fun TablewareItem.isServingSelectable(): Boolean =
    !isServingIncludedInMealNoRadio()
