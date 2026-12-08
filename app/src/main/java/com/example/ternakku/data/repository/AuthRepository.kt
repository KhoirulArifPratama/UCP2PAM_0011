package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Session
import com.example.ternakku.data.remote.ApiException
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.apiCall
import com.example.ternakku.data.remote.dto.LoginRequest
import com.example.ternakku.data.remote.dto.RegisterRequest

class AuthRepository(private val api: ApiService) {

    /** Authentication: verifikasi kredensial lalu terima JWT dari backend. */
    suspend fun login(email: String, password: String): Session = apiCall {
        val response = api.login(LoginRequest(email = email.trim(), password = password))

        if (response.token.isBlank()) {
            throw ApiException("Login gagal: token tidak diterima dari server.")
        }

        Session(
            token = response.token,
            userId = response.user.id,
            username = response.user.username.ifBlank { email.substringBefore("@") }
        )
    }

    suspend fun register(username: String, email: String, password: String): String = apiCall {
        val response = api.register(
            RegisterRequest(
                username = username.trim(),
                email = email.trim(),
                password = password
            )
        )
        response.message ?: "Registrasi berhasil"
    }
}
