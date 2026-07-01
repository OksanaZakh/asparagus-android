package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.data.remote.ApiException
import io.ktor.http.HttpStatusCode

/**
 * Registration may succeed on the server while the client shows an error (timeout, HTTP 500 race).
 * Treat known "account already exists but pending verification" responses as success for navigation.
 */
fun Throwable.shouldNavigateToEmailVerification(): Boolean {
    val apiException = this as? ApiException ?: return false
    return apiException.isEmailAlreadyTakenConflict() || apiException.isDuplicateEmailServerError()
}

/**
 * Schools with admin policy may reject staff registration when no staff eater group exists.
 * Retry once as a regular parent when the API signals this configuration gap.
 */
fun Throwable.shouldRetryRegistrationAsNonStaff(): Boolean =
    registrationErrorMessages().any { it.indicatesStaffEaterGroupNotConfigured() }

private fun Throwable.registrationErrorMessages(): Sequence<String> {
    if (this is ApiException) {
        val detailMessages = errorBody?.error?.details?.values?.flatten().orEmpty()
        return sequenceOf(
            errorBody?.error?.message,
            errorBody?.message,
            message
        ).plus(detailMessages).filterNotNull()
    }
    return sequenceOf(message).filterNotNull()
}

private fun String.indicatesStaffEaterGroupNotConfigured(): Boolean {
    val normalized = lowercase()
    return normalized.contains("staff eater group") && normalized.contains("not configured")
}

private fun ApiException.isEmailAlreadyTakenConflict(): Boolean {
    if (status != HttpStatusCode.UnprocessableEntity) return false
    val emailErrors = errorBody?.error?.details?.get("email").orEmpty()
    if (emailErrors.any { it.indicatesEmailAlreadyTaken() }) return true
    return sequenceOf(errorBody?.error?.message, message)
        .any { it?.indicatesEmailAlreadyTaken() == true }
}

private fun ApiException.isDuplicateEmailServerError(): Boolean {
    if (status != HttpStatusCode.InternalServerError) return false
    val combined = sequenceOf(errorBody?.error?.message, message)
        .filterNotNull()
        .joinToString(" ")
        .lowercase()
    return combined.contains("duplicate entry") &&
        combined.contains("users_email_unique")
}

private fun String.indicatesEmailAlreadyTaken(): Boolean =
    contains("already been taken", ignoreCase = true) ||
        contains("вже зайнят", ignoreCase = true)
