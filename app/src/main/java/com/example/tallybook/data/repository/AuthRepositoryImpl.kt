package com.example.tallybook.data.repository

import com.example.tallybook.data.remote.auth.ApiErrorResponse
import com.example.tallybook.data.remote.auth.AuthApi
import com.example.tallybook.data.remote.auth.SignInRequest
import com.example.tallybook.data.remote.auth.SignUpRequest
import com.example.tallybook.domain.auth.AuthError
import com.example.tallybook.domain.auth.AuthException
import com.example.tallybook.domain.auth.AuthRepository
import com.example.tallybook.domain.auth.AuthSession
import com.example.tallybook.domain.auth.AuthenticatedUser
import com.google.gson.Gson
import com.google.gson.JsonParseException
import javax.inject.Inject
import javax.inject.Named
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val gson: Gson,
    @param:Named("apiBaseUrl") private val apiBaseUrl: String
) : AuthRepository {
    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): String? {
        requireConfiguredApi()
        val response = api.signUp(SignUpRequest(email, password, displayName))
        val body = response.body()

        if (!response.isSuccessful) {
            throw apiError(response.errorBody()?.string())
        }
        if (body == null) {
            throw AuthException(AuthError.EMPTY_RESPONSE)
        }
        if (!body.success) {
            throw AuthException(
                AuthError.SIGN_UP_FAILED,
                body.message.takeIf(String::isNotBlank)
            )
        }
        return body.message.takeIf(String::isNotBlank)
    }

    override suspend fun signIn(email: String, password: String): AuthSession {
        requireConfiguredApi()
        val response = api.signIn(SignInRequest(email, password))
        val body = response.body()

        if (!response.isSuccessful) {
            throw apiError(response.errorBody()?.string())
        }
        if (body == null) {
            throw AuthException(AuthError.EMPTY_RESPONSE)
        }
        if (!body.success) {
            throw AuthException(
                AuthError.SIGN_IN_FAILED,
                body.message.takeIf(String::isNotBlank)
            )
        }

        val token = body.data ?: throw AuthException(AuthError.TOKEN_MISSING)
        if (token.accessToken.isNullOrBlank()) {
            throw AuthException(AuthError.ACCESS_TOKEN_INVALID)
        }
        val expiresIn = token.expiresIn?.takeIf { it > 0 }
            ?: throw AuthException(AuthError.TOKEN_EXPIRY_INVALID)
        val tokenType = token.tokenType?.takeIf(String::isNotBlank)
            ?: throw AuthException(AuthError.TOKEN_TYPE_INVALID)
        val user = token.user ?: throw AuthException(AuthError.USER_MISSING)
        val userId = user.id?.takeIf(String::isNotBlank)
            ?: throw AuthException(AuthError.USER_INVALID)

        return AuthSession(
            accessToken = token.accessToken,
            expiresIn = expiresIn,
            tokenType = tokenType,
            user = AuthenticatedUser(
                id = userId,
                email = user.email,
                displayName = user.displayName
            )
        )
    }

    private fun requireConfiguredApi() {
        if (apiBaseUrl.isBlank()) {
            throw AuthException(AuthError.API_NOT_CONFIGURED)
        }
        if (apiBaseUrl.toHttpUrlOrNull() == null) {
            throw AuthException(AuthError.API_URL_INVALID)
        }
    }

    private fun apiError(errorBody: String?): AuthException {
        val serverMessage = try {
            errorBody?.let { gson.fromJson(it, ApiErrorResponse::class.java)?.message }
        } catch (exception: JsonParseException) {
            throw AuthException(AuthError.INVALID_ERROR_RESPONSE, cause = exception)
        }

        return AuthException(
            AuthError.REQUEST_FAILED,
            serverMessage?.takeIf(String::isNotBlank)
        )
    }
}
