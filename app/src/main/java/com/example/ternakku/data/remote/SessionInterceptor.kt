package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Mendeteksi token yang ditolak backend.
 *
 * Backend TernakKu memakai:
 * - 401 saat header Authorization tidak ada
 * - 403 saat token tidak valid / kedaluwarsa
 *
 * Kalau salah satu terjadi pada endpoint terproteksi, sesi lokal dibersihkan
 * dan UI akan diarahkan kembali ke Login.
 */
class SessionInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val isProtectedEndpoint = !request.url.encodedPath.contains("/auth/")
        val tokenRejected = response.code == 401 || response.code == 403

        if (isProtectedEndpoint && tokenRejected) {
            runBlocking { tokenManager.clearSession() }
            tokenManager.notifySessionExpired()
        }

        return response
    }
}
