package com.catering.asparagus.app.ui.util

import com.catering.asparagus.app.data.remote.ApiException
import com.catering.asparagus.app.domain.models.ErrorDetail
import com.catering.asparagus.app.domain.models.ErrorResponse
import io.ktor.http.HttpStatusCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThrowableUiTextMapperTest {

    @Test
    fun toUiText_whenValidationDetailsPresent_usesFieldMessages() {
        val error = ApiException(
            status = HttpStatusCode.UnprocessableEntity,
            message = "Invalid request data",
            errorBody = ErrorResponse(
                success = false,
                error = ErrorDetail(
                    code = "VALIDATION_ERROR",
                    message = "Invalid request data",
                    details = mapOf(
                        "password" to listOf("The password field must be at least 6 characters.")
                    )
                )
            )
        )

        val uiText = error.toUiText()

        assertEquals(
            "The password field must be at least 6 characters.",
            (uiText as UiText.DynamicString).value
        )
    }

    @Test
    fun toUiText_whenSqlDuplicateError_usesGenericServerMessageResource() {
        val error = ApiException(
            status = HttpStatusCode.InternalServerError,
            message = "SQLSTATE[23000]: Duplicate entry for key 'users_email_unique'",
            errorBody = ErrorResponse(
                success = false,
                error = ErrorDetail(
                    code = "SERVER_ERROR",
                    message = "SQLSTATE[23000]: Duplicate entry for key 'users_email_unique'"
                )
            )
        )

        val uiText = error.toUiText()

        assertTrue(uiText is UiText.StringResource)
    }
}
