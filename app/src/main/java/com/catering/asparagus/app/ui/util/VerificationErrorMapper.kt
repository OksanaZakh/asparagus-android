package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.R
import com.catering.asparagus.app.data.remote.ApiException
import io.ktor.http.HttpStatusCode

fun Throwable.isAlreadyVerifiedAccountError(): Boolean {
    val apiException = this as? ApiException ?: return false
    if (apiException.status != HttpStatusCode.NotFound) return false

    val errorCode = apiException.errorBody?.error?.code
    if (errorCode == "ALREADY_VERIFIED" || errorCode == "EMAIL_ALREADY_VERIFIED") return true

    return sequenceOf(
        apiException.errorBody?.error?.message,
        apiException.errorBody?.message,
        apiException.message
    ).any { it?.indicatesAlreadyVerifiedAccount() == true }
}

fun Throwable.toResendVerificationUiText(): UiText {
    if (isAlreadyVerifiedAccountError()) {
        return UiText.StringResource(R.string.auth_resend_verification_already_registered)
    }
    return toUiText()
}

private fun String.indicatesAlreadyVerifiedAccount(): Boolean {
    val normalized = lowercase()
    return normalized.contains("already verified") ||
        normalized.contains("вже підтвердж") ||
        (normalized.contains("not found") && normalized.contains("verified"))
}
