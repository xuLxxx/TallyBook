package com.example.tallybook.data.remote.auth

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/sign-up")
    suspend fun signUp(@Body request: SignUpRequest): Response<ApiResponse<JsonElement>>

    @POST("auth/sign-in")
    suspend fun signIn(@Body request: SignInRequest): Response<ApiResponse<AuthTokenResponseDto>>
}

data class SignUpRequest(
    val email: String,
    val password: String,
    val displayName: String
)

data class SignInRequest(
    val email: String,
    val password: String
)

data class ApiResponse<T>(
    val code: Int,
    val success: Boolean,
    val message: String,
    val data: T?
)

data class ApiErrorResponse(
    val message: String?
)

data class AuthTokenResponseDto(
    val accessToken: String?,
    val expiresIn: Long?,
    val tokenType: String?,
    val user: PublicUserResponseDto?
)

data class PublicUserResponseDto(
    val id: String?,
    val email: String?,
    val displayName: String?
)
