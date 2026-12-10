package com.example.tallybook.domain.auth

enum class AuthFieldError {
    EMAIL_REQUIRED,
    EMAIL_INVALID,
    EMAIL_TOO_LONG,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    DISPLAY_NAME_REQUIRED,
    DISPLAY_NAME_TOO_LONG
}

data class AuthFormErrors(
    val email: AuthFieldError? = null,
    val password: AuthFieldError? = null,
    val displayName: AuthFieldError? = null
) {
    val isValid: Boolean
        get() = email == null && password == null && displayName == null
}

object AuthInputValidator {
    private val emailPattern = Regex(
        """^(?:[A-Za-z0-9_'+\-]+\.)*[A-Za-z0-9_'+\-]*[A-Za-z0-9_+-]@(?:[A-Za-z0-9][A-Za-z0-9\-]*\.)+[A-Za-z]{2,}$"""
    )

    fun validate(
        isRegistration: Boolean,
        email: String,
        password: String,
        displayName: String
    ): AuthFormErrors {
        val normalizedEmail = email.trim()
        val normalizedDisplayName = displayName.trim()

        return AuthFormErrors(
            email = when {
                normalizedEmail.isEmpty() -> AuthFieldError.EMAIL_REQUIRED
                normalizedEmail.length > 254 -> AuthFieldError.EMAIL_TOO_LONG
                !emailPattern.matches(normalizedEmail) -> AuthFieldError.EMAIL_INVALID
                else -> null
            },
            password = when {
                password.isEmpty() -> AuthFieldError.PASSWORD_REQUIRED
                password.length > 72 -> AuthFieldError.PASSWORD_TOO_LONG
                isRegistration && password.length < 8 -> AuthFieldError.PASSWORD_TOO_SHORT
                else -> null
            },
            displayName = if (!isRegistration) {
                null
            } else {
                when {
                    normalizedDisplayName.isEmpty() -> AuthFieldError.DISPLAY_NAME_REQUIRED
                    normalizedDisplayName.length > 80 -> AuthFieldError.DISPLAY_NAME_TOO_LONG
                    else -> null
                }
            }
        )
    }
}
