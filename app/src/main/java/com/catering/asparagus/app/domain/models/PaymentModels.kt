package com.catering.asparagus.app.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LiqPayInitRequest(
    val amount: String,
    val description: String,
    @SerialName("result_url") val resultUrl: String
)

@Serializable
data class LiqPayCheckoutPayload(
    val data: String,
    val signature: String,
    @SerialName("checkout_url") val checkoutUrl: String
)

@Serializable
data class LiqPayInitData(
    val id: Int,
    @SerialName("order_id") val orderId: String,
    val status: String,
    @SerialName("amount_minor") val amountMinor: Int? = null,
    val currency: String? = null,
    val provider: String? = null,
    val checkout: LiqPayCheckoutPayload
)

@Serializable
data class LiqPayInitResponse(
    val success: Boolean,
    val data: LiqPayInitData? = null,
    val message: String? = null
)

@Serializable
data class LiqPayPaymentStatusData(
    val id: Int,
    @SerialName("order_id") val orderId: String,
    val status: String,
    @SerialName("provider_status") val providerStatus: String? = null,
    @SerialName("amount_minor") val amountMinor: Int? = null,
    val currency: String? = null,
    @SerialName("confirmed_at") val confirmedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class LiqPayPaymentStatusResponse(
    val success: Boolean,
    val data: LiqPayPaymentStatusData? = null,
    val message: String? = null
)
