package com.example.tallybook.data.repository

import com.example.tallybook.data.remote.auth.AuthApi
import com.example.tallybook.domain.auth.AuthError
import com.example.tallybook.domain.auth.AuthException
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AuthRepositoryImplTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: AuthRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()

        val gson = GsonBuilder().create()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(AuthApi::class.java)

        repository = AuthRepositoryImpl(api, gson, server.url("/").toString())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun signUpUsesDocumentedPathAndRequestFields() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setBody("""{"code":201,"success":true,"message":"验证邮件已发送","data":null}""")
        )

        val message = repository.signUp(
            email = "person@example.com",
            password = "password123",
            displayName = "账本用户"
        )

        assertEquals("验证邮件已发送", message)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/auth/sign-up", request.path)
        val body = JsonParser.parseString(request.body.readUtf8()).asJsonObject
        assertEquals("person@example.com", body.get("email").asString)
        assertEquals("password123", body.get("password").asString)
        assertEquals("账本用户", body.get("displayName").asString)
    }

    @Test
    fun signInUsesDocumentedPathAndMapsTokenUser() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """{"code":200,"success":true,"message":"操作成功","data":{"accessToken":"access-token","expiresIn":3600,"tokenType":"bearer","user":{"id":"user-id","email":"person@example.com","displayName":"账本用户"}}}"""
                )
        )

        val session = repository.signIn("person@example.com", "password123")

        assertEquals("access-token", session.accessToken)
        assertEquals(3600L, session.expiresIn)
        assertEquals("bearer", session.tokenType)
        assertEquals("user-id", session.user.id)
        assertEquals("person@example.com", session.user.email)
        assertEquals("账本用户", session.user.displayName)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/auth/sign-in", request.path)
        val body = JsonParser.parseString(request.body.readUtf8()).asJsonObject
        assertEquals("person@example.com", body.get("email").asString)
        assertEquals("password123", body.get("password").asString)
    }

    @Test
    fun signInDisplaysMessageFromDocumentedErrorEnvelope() {
        server.enqueue(
            MockResponse()
                .setResponseCode(400)
                .setBody("""{"code":400,"success":false,"message":"账号或密码错误","data":null}""")
        )

        val exception = assertThrows(AuthException::class.java) {
            runBlocking { repository.signIn("person@example.com", "wrong-password") }
        }

        assertEquals("账号或密码错误", exception.message)
    }

    @Test
    fun missingApiBaseUrlFailsBeforeSendingCredentials() {
        val unconfiguredRepository = AuthRepositoryImpl(
            repositoryApi(),
            GsonBuilder().create(),
            ""
        )

        val exception = assertThrows(AuthException::class.java) {
            runBlocking { unconfiguredRepository.signIn("person@example.com", "password123") }
        }

        assertEquals(AuthError.API_NOT_CONFIGURED, exception.reason)
        assertEquals(0, server.requestCount)
    }

    private fun repositoryApi(): AuthApi = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .client(OkHttpClient())
        .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
        .build()
        .create(AuthApi::class.java)
}
