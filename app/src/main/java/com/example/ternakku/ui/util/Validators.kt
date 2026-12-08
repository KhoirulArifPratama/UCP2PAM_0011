package com.example.ternakku.ui.util

import java.text.SimpleDateFormat
import java.util.Locale

/** Validasi yang sama dengan aturan backend + aturan form di aplikasi. */
object Validators {

    private val emailRegex = Regex("^[A-Za-z0-9+._%-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    fun username(value: String): String? = when {
        value.isBlank() -> "Username wajib diisi"
        value.length < 3 -> "Username minimal 3 karakter"
        value.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
        else -> null
    }

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi"
        !emailRegex.matches(value.trim()) -> "Format email tidak valid"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isBlank() -> "Password wajib diisi"
        value.length < 8 -> "Password minimal 8 karakter"
        else -> null
    }

    fun confirmPassword(password: String, confirmation: String): String? = when {
        confirmation.isBlank() -> "Konfirmasi password wajib diisi"
        password != confirmation -> "Konfirmasi password tidak sama"
        else -> null
    }

    fun namaHewan(value: String): String? =
        if (value.isBlank()) "Nama hewan wajib diisi" else null

    fun jenisHewan(value: String): String? =
        if (value.isBlank()) "Jenis hewan wajib diisi" else null

    fun harga(value: String): String? {
        if (value.isBlank()) return "Harga wajib diisi"
        val angka = value.filter { it.isDigit() }.toLongOrNull()
            ?: return "Harga harus berupa angka"
        return if (angka <= 0) "Harga harus lebih dari 0" else null
    }

    /** Tanggal boleh kosong, tetapi kalau diisi harus valid dengan format YYYY-MM-DD. */
    fun tanggalLahir(value: String): String? {
        if (value.isBlank()) return null
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}\$").matches(value)) {
            return "Gunakan format YYYY-MM-DD"
        }
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        return runCatching { format.parse(value) }.fold(
            onSuccess = { null },
            onFailure = { "Tanggal tidak valid" }
        )
    }
}
