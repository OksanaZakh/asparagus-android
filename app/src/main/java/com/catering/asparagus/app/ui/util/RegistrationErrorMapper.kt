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
