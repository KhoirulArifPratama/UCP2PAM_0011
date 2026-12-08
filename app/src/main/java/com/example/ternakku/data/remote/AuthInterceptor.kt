package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menyisipkan header `Authorization: Bearer <token>` pada setiap request
 * yang membutuhkan autentikasi.
 *
 * Endpoint /auth/login dan /auth/register sengaja dilewati supaya token lama
 * yang mungkin sudah kedaluwarsa tidak ikut terkirim.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isAuthEndpoint = request.url.encodedPath.contains("/auth/")

        val token = if (isAuthEndpoint) null else runBlocking { tokenManager.getToken() }

        val newRequest = if (!token.isNullOrBlank() && request.header(HEADER) == null) {
            request.newBuilder()
                .header(HEADER, "Bearer $token")
                .build()
        } else {
            request
        }

        return chain.proceed(newRequest)
    }

    private companion object {
        const val HEADER = "Authorization"
    }
}
