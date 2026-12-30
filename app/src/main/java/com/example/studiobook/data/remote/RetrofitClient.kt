package com.example.studiobook.data.remote

import com.example.studiobook.data.local.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Alamat REST API 0210_API_StudioBook via ADB reverse (adb reverse tcp:3000 tcp:3000)
    private const val BASE_URL = "http://127.0.0.1:3000/api/"

    private fun isPublicAuthEndpoint(path: String): Boolean {
        return path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh") ||
            path.endsWith("/auth/logout")
    }

    private fun createAuthInterceptor(tokenManager: TokenManager): Interceptor {
        return Interceptor { chain ->
            val original = chain.request()
            val requestBuilder = original.newBuilder()
                .header("Accept", "application/json")

            if (!isPublicAuthEndpoint(original.url.encodedPath)) {
                val token = runBlocking {
                    tokenManager.accessTokenFlow.firstOrNull()
                }
                if (!token.isNullOrBlank()) {
                    requestBuilder.header("Authorization", "Bearer $token")
                }
            }

            chain.proceed(requestBuilder.build())
        }
    }

    private fun createRefreshOnlyApiService(): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    private class TokenRefreshAuthenticator(
        private val tokenManager: TokenManager,
        private val refreshApi: ApiService,
        private val onSessionExpired: () -> Unit
    ) : Authenticator {

        override fun authenticate(route: Route?, response: Response): Request? {
            // Jangan retry pada endpoint auth atau jika sudah dicoba ulang
            if (isPublicAuthEndpoint(response.request.url.encodedPath)) {
                return null
            }
            if (responseCount(response) >= 2) {
                return null
            }

            synchronized(this) {
                val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()
                val currentToken = runBlocking { tokenManager.accessTokenFlow.firstOrNull() }

                // Jika thread lain sudah berhasil refresh token, langsung pakai token terbaru
                if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }

                val refreshToken = runBlocking { tokenManager.refreshTokenFlow.firstOrNull() }
                if (refreshToken.isNullOrBlank()) {
                    runBlocking { tokenManager.clearSession() }
                    onSessionExpired()
                    return null
                }

                return try {
                    val refreshRes = runBlocking {
                        refreshApi.refreshToken(RefreshTokenRequest(refreshToken))
                    }
                    val newSession = refreshRes.body()
                    if (refreshRes.isSuccessful && newSession != null && newSession.accessToken.isNotBlank()) {
                        runBlocking {
                            tokenManager.saveSession(
                                accessToken = newSession.accessToken,
                                refreshToken = newSession.refreshToken,
                                name = newSession.user.name,
                                email = newSession.user.email,
                                role = newSession.user.role,
                                userId = newSession.user.id
                            )
                        }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer ${newSession.accessToken}")
                            .build()
                    } else {
                        runBlocking { tokenManager.clearSession() }
                        onSessionExpired()
                        null
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }

        private fun responseCount(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }

    fun createApiService(
        tokenManager: TokenManager,
        onSessionExpired: () -> Unit = {}
    ): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val refreshApi = createRefreshOnlyApiService()

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(createAuthInterceptor(tokenManager))
            .authenticator(TokenRefreshAuthenticator(tokenManager, refreshApi, onSessionExpired))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
