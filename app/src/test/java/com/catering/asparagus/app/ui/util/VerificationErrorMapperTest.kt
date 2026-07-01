package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.R
import com.catering.asparagus.app.data.remote.ApiException
import com.catering.asparagus.app.domain.models.ErrorDetail
import com.catering.asparagus.app.domain.models.ErrorResponse
import io.ktor.http.HttpStatusCode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VerificationErrorMapperTest {

    @Test
    fun isAlreadyVerifiedAccountError_whenNotFoundWithVerifiedMessage_returnsTrue() {
        val error = apiException(
            status = HttpStatusCode.NotFound,
            error = ErrorDetail(
                code = "NOT_FOUND",
                message = "User not found or already verified"
            )
        )

        assertTrue(error.isAlreadyVerifiedAccountError())
    }

    @Test
    fun isAlreadyVerifiedAccountError_whenExplicitCode_returnsTrue() {
        val error = apiException(
            status = HttpStatusCode.NotFound,
            error = ErrorDetail(
                code = "EMAIL_ALREADY_VERIFIED",
                message = "Email already verified"
            )
        )

        assertTrue(error.isAlreadyVerifiedAccountError())
    }

    @Test
    fun isAlreadyVerifiedAccountError_whenUserNotFound_returnsFalse() {
        val error = apiException(
            status = HttpStatusCode.NotFound,
            error = ErrorDetail(
                code = "NOT_FOUND",
                message = "User not found"
            )
        )

        assertFalse(error.isAlreadyVerifiedAccountError())
    }

    @Test
    fun toResendVerificationUiText_whenAlreadyVerified_usesDedicatedMessage() {
        val error = apiException(
            status = HttpStatusCode.NotFound,
            error = ErrorDetail(
                code = "NOT_FOUND",
                message = "User not found or already verified"
            )
        )

        val uiText = error.toResendVerificationUiText()

        assertTrue(uiText is UiText.StringResource)
        assertTrue((uiText as UiText.StringResource).resId == R.string.auth_resend_verification_already_registered)
    }

    private fun apiException(status: HttpStatusCode, error: ErrorDetail): ApiException =
        ApiException(
            status = status,
            message = error.message.orEmpty(),
            errorBody = ErrorResponse(success = false, error = error)
        )
}
