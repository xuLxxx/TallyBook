package com.example.tallybook.domain.auth

interface AuthRepository {
    suspend fun signUp(email: String, password: String, displayName: String): String?

    suspend fun signIn(email: String, password: String): AuthSession
}

data class AuthSession(
    val accessToken: String,
    val expiresIn: Long,
    val tokenType: String,
    val user: AuthenticatedUser
)

data class AuthenticatedUser(
    val id: String,
    val email: String?,
    val displayName: String?
)

enum class AuthError {
    API_NOT_CONFIGURED,
    API_URL_INVALID,
    EMPTY_RESPONSE,
    SIGN_UP_FAILED,
    SIGN_IN_FAILED,
    REQUEST_FAILED,
    INVALID_ERROR_RESPONSE,
    TOKEN_MISSING,
    ACCESS_TOKEN_INVALID,
    TOKEN_EXPIRY_INVALID,
    TOKEN_TYPE_INVALID,
    USER_MISSING,
    USER_INVALID
}

class AuthException(
    val reason: AuthError,
    val serverMessage: String? = null,
    cause: Throwable? = null
) : Exception(serverMessage, cause)
