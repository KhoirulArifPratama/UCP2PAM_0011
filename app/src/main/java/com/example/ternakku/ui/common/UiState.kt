package com.example.ternakku.ui.common

/**
 * State standar untuk setiap layar.
 * - Idle: belum ada request
 * - Loading: request sedang berjalan
 * - Success: request berhasil, membawa data
 * - Error: request gagal, membawa pesan yang siap ditampilkan
 */
sealed interface UiState<out T> {

    data object Idle : UiState<Nothing>

    data object Loading : UiState<Nothing>

    data class Success<T>(val data: T) : UiState<T>

    data class Error(val message: String) : UiState<Nothing>
}
