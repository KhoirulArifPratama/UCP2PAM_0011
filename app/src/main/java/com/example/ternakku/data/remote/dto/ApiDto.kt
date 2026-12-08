package com.example.ternakku.data.remote.dto

import com.google.gson.annotations.SerializedName

// ===== Auth =====

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    val id: String = "",
    val username: String = "",
    val email: String? = null
)

/** Response POST /api/v1/auth/login -> { message, token, user } */
data class LoginResponse(
    val message: String? = null,
    val token: String = "",
    val user: UserDto = UserDto()
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

/** Response POST /api/v1/auth/register -> { message, data } */
data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null
)

// ===== Hewan (Katalog) =====

/**
 * Model sesuai tabel Katalog/Hewan di backend Sequelize:
 * id, nama, jenis, tanggal_lahir (DATEONLY), harga, status (tersedia|terjual).
 */
data class HewanDto(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Long = 0L,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Long,
    val status: String
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<HewanDto> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: HewanDto = HewanDto()
)

data class DeleteResponse(
    val success: Boolean = false,
    val message: String? = null
)
