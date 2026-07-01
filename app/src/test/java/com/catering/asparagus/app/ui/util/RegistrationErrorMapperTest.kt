package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.data.remote.ApiException
import com.catering.asparagus.app.domain.models.ErrorDetail
import com.catering.asparagus.app.domain.models.ErrorResponse
import io.ktor.http.HttpStatusCode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationErrorMapperTest {

    @Test
    fun shouldNavigateToEmailVerification_whenEmailAlreadyTakenInDetails_returnsTrue() {
        val error = apiException(
            status = HttpStatusCode.UnprocessableEntity,
            error = ErrorDetail(
                code = "VALIDATION_ERROR",
                message = "Invalid request data",
                details = mapOf("email" to listOf("The email has already been taken."))
            )
        )

        assertTrue(error.shouldNavigateToEmailVerification())
    }

    @Test
    fun shouldNavigateToEmailVerification_whenDuplicateEmailServerError_returnsTrue() {
        val error = apiException(
            status = HttpStatusCode.InternalServerError,
            error = ErrorDetail(
                code = "SERVER_ERROR",
                message = "SQLSTATE[23000]: Duplicate entry 'user@example.com' for key 'users_email_unique'"
            )
        )

        assertTrue(error.shouldNavigateToEmailVerification())
    }

    @Test
    fun shouldNavigateToEmailVerification_whenWeakPasswordValidation_returnsFalse() {
        val error = apiException(
            status = HttpStatusCode.UnprocessableEntity,
            error = ErrorDetail(
                code = "VALIDATION_ERROR",
                message = "Invalid request data",
                details = mapOf("password" to listOf("The password field must be at least 6 characters."))
            )
        )

        assertFalse(error.shouldNavigateToEmailVerification())
    }

    @Test
    fun shouldNavigateToEmailVerification_whenGenericServerError_returnsFalse() {
        val error = apiException(
            status = HttpStatusCode.InternalServerError,
            error = ErrorDetail(code = "SERVER_ERROR", message = "Something went wrong")
        )

        assertFalse(error.shouldNavigateToEmailVerification())
    }

    @Test
    fun shouldRetryRegistrationAsNonStaff_whenStaffEaterGroupNotConfigured_returnsTrue() {
        val error = apiException(
            status = HttpStatusCode.UnprocessableEntity,
            error = ErrorDetail(
                code = "VALIDATION_ERROR",
                message = "Staff eater group is not configured for this school"
            )
        )

        assertTrue(error.shouldRetryRegistrationAsNonStaff())
    }

    @Test
    fun shouldRetryRegistrationAsNonStaff_whenMessageInDetails_returnsTrue() {
        val error = apiException(
            status = HttpStatusCode.UnprocessableEntity,
            error = ErrorDetail(
                code = "VALIDATION_ERROR",
                message = "Invalid request data",
                details = mapOf(
                    "code" to listOf("Staff eater group is not configured for this school")
                )
            )
        )

        assertTrue(error.shouldRetryRegistrationAsNonStaff())
    }

    @Test
    fun shouldRetryRegistrationAsNonStaff_whenUnrelatedError_returnsFalse() {
        val error = apiException(
            status = HttpStatusCode.UnprocessableEntity,
            error = ErrorDetail(
                code = "VALIDATION_ERROR",
                message = "Invalid school code"
            )
        )

        assertFalse(error.shouldRetryRegistrationAsNonStaff())
    }

    private fun apiException(status: HttpStatusCode, error: ErrorDetail): ApiException =
        ApiException(
            status = status,
            message = error.message.orEmpty(),
            errorBody = ErrorResponse(success = false, error = error)
        )
}
