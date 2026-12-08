package com.example.ternakku.data.model

import com.example.ternakku.data.remote.dto.HewanDto
import com.example.ternakku.data.remote.dto.HewanRequest

/** Model domain yang dipakai UI (bebas dari detail JSON/Retrofit). */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: String?,
    val harga: Long,
    val status: String,
    val createdAt: String?,
    val updatedAt: String?
) {
    val isTersedia: Boolean
        get() = status.equals(STATUS_TERSEDIA, ignoreCase = true)

    companion object {
        const val STATUS_TERSEDIA = "tersedia"
        const val STATUS_TERJUAL = "terjual"
    }
}

fun HewanDto.toModel(): Hewan = Hewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
    harga = harga,
    status = status.ifBlank { Hewan.STATUS_TERSEDIA },
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Hewan.toRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
    harga = harga,
    status = status
)
