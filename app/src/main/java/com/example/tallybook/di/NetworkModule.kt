package com.example.tallybook.di

import com.example.tallybook.BuildConfig
import com.example.tallybook.data.remote.auth.AuthApi
import com.example.tallybook.data.repository.AuthRepositoryImpl
import com.example.tallybook.domain.auth.AuthRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthRepositoryBindingModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(implementation: AuthRepositoryImpl): AuthRepository
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    @Named("apiBaseUrl")
    fun provideApiBaseUrl(): String = BuildConfig.AUTH_API_BASE_URL

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder().build()

    @Provides
    @Singleton
    fun provideAuthApi(
        client: OkHttpClient,
        gson: Gson,
        @Named("apiBaseUrl") apiBaseUrl: String
    ): AuthApi {
        val configuredBaseUrl = apiBaseUrl
            .takeIf(String::isNotBlank)
            ?.let { if (it.endsWith('/')) it else "$it/" }
            ?.toHttpUrlOrNull()
            ?: "https://invalid.invalid/".toHttpUrl()

        return Retrofit.Builder()
            .baseUrl(configuredBaseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(AuthApi::class.java)
    }
}
