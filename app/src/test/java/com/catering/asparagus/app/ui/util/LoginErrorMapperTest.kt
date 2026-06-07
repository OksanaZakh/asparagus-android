package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.data.remote.ApiException
import com.catering.asparagus.app.domain.models.ErrorDetail
import com.catering.asparagus.app.domain.models.ErrorResponse
import io.ktor.http.HttpStatusCode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginErrorMapperTest {

    @Test
    fun shouldNavigateToEmailVerificationFromLogin_whenAuthUnauthenticated_returnsFalse() {
        val error = loginApiException(
            code = "AUTH_UNAUTHENTICATED",
            message = "Invalid credentials"
        )

        assertFalse(error.shouldNavigateToEmailVerificationFromLogin())
    }

    @Test
    fun shouldNavigateToEmailVerificationFromLogin_whenEmailNotVerified_returnsTrue() {
        val error = loginApiException(
            status = HttpStatusCode.Forbidden,
            code = "EMAIL_NOT_VERIFIED",
            message = "Email is not verified"
        )

        assertTrue(error.shouldNavigateToEmailVerificationFromLogin())
    }

    @Test
    fun shouldNavigateToEmailVerificationFromLogin_whenForbiddenWithoutEmailCode_returnsFalse() {
        val error = ApiException(
            status = HttpStatusCode.Forbidden,
            message = "Forbidden",
            errorBody = ErrorResponse(
                success = false,
                error = ErrorDetail(code = "AUTH_FORBIDDEN", message = "Forbidden")
            )
        )

        assertFalse(error.shouldNavigateToEmailVerificationFromLogin())
    }

    @Test
    fun shouldNavigateToEmailVerificationFromLogin_whenNetworkError_returnsFalse() {
        assertFalse(IllegalStateException("timeout").shouldNavigateToEmailVerificationFromLogin())
    }

    private fun loginApiException(
        code: String,
        message: String,
        status: HttpStatusCode = HttpStatusCode.Unauthorized
    ): ApiException =
        ApiException(
            status = status,
            message = message,
            errorBody = ErrorResponse(
                success = false,
                error = ErrorDetail(code = code, message = message)
            )
        )
}
