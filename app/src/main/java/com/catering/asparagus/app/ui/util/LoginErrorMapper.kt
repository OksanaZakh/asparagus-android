package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.data.remote.ApiException
import io.ktor.http.HttpStatusCode

private val EMAIL_VERIFICATION_LOGIN_ERROR_CODES = setOf(
    "AUTH_EMAIL_NOT_VERIFIED",
    "EMAIL_NOT_VERIFIED",
    "AUTH_EMAIL_NOT_CONFIRMED",
    "EMAIL_NOT_CONFIRMED"
)

/**
 * Route to email verification when the backend explicitly signals an unconfirmed email
 * (e.g. HTTP 403 / EMAIL_NOT_VERIFIED). Generic AUTH_UNAUTHENTICATED stays on the login screen.
 */
fun Throwable.shouldNavigateToEmailVerificationFromLogin(): Boolean {
    val apiException = this as? ApiException ?: return false

    val errorCode = apiException.errorBody?.error?.code
    if (errorCode in EMAIL_VERIFICATION_LOGIN_ERROR_CODES) return true

    if (apiException.status != HttpStatusCode.Unauthorized &&
        apiException.status != HttpStatusCode.Forbidden
    ) {
        return false
    }

    val combinedMessage = sequenceOf(
        apiException.errorBody?.error?.message,
        apiException.errorBody?.message,
        apiException.message
    ).filterNotNull().joinToString(" ")

    return combinedMessage.indicatesEmailVerificationRequired()
}

private fun String.indicatesEmailVerificationRequired(): Boolean {
    val normalized = lowercase()
    return normalized.contains("confirm your email") ||
        normalized.contains("email not verified") ||
        normalized.contains("email not confirmed") ||
        normalized.contains("must confirm") ||
        normalized.contains("підтверд") && normalized.contains("email")
}
