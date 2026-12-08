package com.example.ternakku.data.remote

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Exception yang membawa pesan siap tampil di UI. */
class ApiException(
    override val message: String,
    val code: Int? = null
) : Exception(message)

/**
 * Wrapper untuk semua pemanggilan API:
 * - membaca pesan error dari body JSON backend ({ message } atau { errors: [{ msg }] })
 * - menerjemahkan error jaringan menjadi pesan yang ramah pengguna
 * - tidak menelan CancellationException (penting untuk coroutine)
 */
suspend fun <T> apiCall(block: suspend () -> T): T {
    return try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        throw ApiException(parseHttpError(e), e.code())
    } catch (e: SocketTimeoutException) {
        throw ApiException("Koneksi ke server terlalu lama (timeout). Periksa jaringan Anda.")
    } catch (e: UnknownHostException) {
        throw ApiException("Server tidak ditemukan. Pastikan backend berjalan dan base URL benar.")
    } catch (e: ConnectException) {
        throw ApiException("Gagal terhubung ke server. Pastikan backend TernakKu sudah dijalankan.")
    } catch (e: IOException) {
        throw ApiException("Tidak ada koneksi internet atau server tidak dapat dihubungi.")
    }
}

private fun parseHttpError(e: HttpException): String {
    val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()

    if (!body.isNullOrBlank()) {
        runCatching {
            val json = JsonParser.parseString(body).asJsonObject
            val message = json.get("message")
                ?.takeIf { !it.isJsonNull }
                ?.asString
            if (!message.isNullOrBlank()) return message

            val firstError = json.getAsJsonArray("errors")
                ?.firstOrNull()
                ?.asJsonObject
                ?.get("msg")
                ?.asString
            if (!firstError.isNullOrBlank()) return firstError
        }
    }

    return when (e.code()) {
        400 -> "Data yang dikirim tidak valid."
        401 -> "Sesi Anda tidak valid. Silakan login kembali."
        403 -> "Akses ditolak. Token tidak valid atau sudah kedaluwarsa."
        404 -> "Data yang diminta tidak ditemukan."
        409 -> "Data sudah ada (duplikat)."
        500 -> "Terjadi kesalahan pada server. Coba lagi nanti."
        else -> "Permintaan gagal (HTTP ${e.code()})."
    }
}

fun Throwable.toUserMessage(): String = when (this) {
    is ApiException -> message
    else -> message ?: "Terjadi kesalahan yang tidak terduga."
}
