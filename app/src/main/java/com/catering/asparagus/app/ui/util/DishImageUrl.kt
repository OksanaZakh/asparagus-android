package com.catering.asparagus.app.ui.util

private const val ASPARAGUS_ORIGIN = "https://app.asparagus-food.com"

/**
 * Absolute URL for a dish photo. API may return JSON-escaped paths like
 * `\/storage\/obolon\/dishes\/….png` (decoded to `/storage/obolon/dishes/….png`)
 * or a path without the leading `/storage` segment.
 */
fun dishImageAbsoluteUrl(imgUrl: String?): String? {
    if (imgUrl.isNullOrBlank()) return null
    var path = imgUrl.trim()
    if (path.isEmpty()) return null
    path = path.replace("\\/", "/")
    path = path.removePrefix("/")
    if (path.isEmpty()) return null
    return if (path.startsWith("storage/")) {
        "$ASPARAGUS_ORIGIN/$path"
    } else {
        "$ASPARAGUS_ORIGIN/storage/$path"
    }
}
