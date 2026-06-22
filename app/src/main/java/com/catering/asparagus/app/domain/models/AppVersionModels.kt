package com.catering.asparagus.app.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppVersionResponse(
    val success: Boolean,
    val data: AppVersionData? = null,
    val message: String? = null
)

@Serializable
data class AppVersionData(
    @SerialName("android_version") val androidVersion: String,
    @SerialName("ios_version") val iosVersion: String
)

sealed interface AppUpdateStatus {
    data object UpToDate : AppUpdateStatus
    data class ForceRequired(val requiredVersion: String) : AppUpdateStatus
}
