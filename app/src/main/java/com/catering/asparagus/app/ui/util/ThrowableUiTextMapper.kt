package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.R
import com.catering.asparagus.app.data.remote.ApiException
import io.ktor.http.HttpStatusCode
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toUiText(): UiText {
    if (this is ApiException) {
        val backendMessage = errorBody?.message ?: errorBody?.error?.message
        val normalizedBackendMessage = backendMessage?.trim()
        if (!normalizedBackendMessage.isNullOrEmpty() && !normalizedBackendMessage.isLikelyTechnicalError()) {
            return UiText.DynamicString(normalizedBackendMessage)
        }

        return when (status) {
            HttpStatusCode.Unauthorized -> UiText.StringResource(R.string.error_unauthorized)
            HttpStatusCode.Forbidden -> UiText.StringResource(R.string.error_forbidden)
            HttpStatusCode.NotFound -> UiText.StringResource(R.string.error_not_found)
            HttpStatusCode.RequestTimeout -> UiText.StringResource(R.string.error_timeout)
            HttpStatusCode.InternalServerError,
            HttpStatusCode.BadGateway,
            HttpStatusCode.ServiceUnavailable,
            HttpStatusCode.GatewayTimeout -> UiText.StringResource(R.string.error_server)
            else -> UiText.StringResource(R.string.error_unknown)
        }
    }

    return when (this) {
        is ConnectException,
        is UnknownHostException -> UiText.StringResource(R.string.error_network)
        is SocketTimeoutException -> UiText.StringResource(R.string.error_timeout)
        is IOException -> UiText.StringResource(R.string.error_network)
        else -> {
            val normalizedMessage = message?.trim()
            if (!normalizedMessage.isNullOrEmpty() && !normalizedMessage.isLikelyTechnicalError()) {
                UiText.DynamicString(normalizedMessage)
            } else {
                UiText.StringResource(R.string.error_unknown)
            }
        }
    }
}

private fun String.isLikelyTechnicalError(): Boolean {
    val normalized = lowercase()
    return normalized.contains("exception") ||
        normalized.contains("failed to") ||
        normalized.contains("jwt") ||
        normalized.contains("token") ||
        normalized.contains("http") ||
        normalized.contains("socket") ||
        normalized.contains("timeout") ||
        normalized.contains("serialization")
}
