package com.example.tallybook.domain.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthInputValidatorTest {
    @Test
    fun registrationRequiresFieldsAndEnforcesSwaggerLimits() {
        val errors = AuthInputValidator.validate(
            isRegistration = true,
            email = " ",
            password = "short",
            displayName = " "
        )

        assertEquals(AuthFieldError.EMAIL_REQUIRED, errors.email)
        assertEquals(AuthFieldError.PASSWORD_TOO_SHORT, errors.password)
        assertEquals(AuthFieldError.DISPLAY_NAME_REQUIRED, errors.displayName)
    }

    @Test
    fun validRegistrationAcceptsSwaggerMaximumLengths() {
        val email = "a".repeat(242) + "@example.com"
        val password = "p".repeat(72)
        val displayName = "n".repeat(80)

        val errors = AuthInputValidator.validate(
            isRegistration = true,
            email = email,
            password = password,
            displayName = displayName
        )

        assertTrue(errors.isValid)
    }

    @Test
    fun loginAllowsAnyNonEmptyPasswordUpToSwaggerMaximum() {
        val errors = AuthInputValidator.validate(
            isRegistration = false,
            email = "person@example.com",
            password = "p",
            displayName = ""
        )

        assertTrue(errors.isValid)
    }

    @Test
    fun emailMustMatchDocumentedPattern() {
        val errors = AuthInputValidator.validate(
            isRegistration = false,
            email = "invalid@localhost",
            password = "p",
            displayName = ""
        )

        assertEquals(AuthFieldError.EMAIL_INVALID, errors.email)
    }
}
