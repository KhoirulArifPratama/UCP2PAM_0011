package com.example.ternakku.ui.screens.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.toUserMessage
import com.example.ternakku.data.repository.KatalogRepository
import com.example.ternakku.ui.util.Validators
import com.example.ternakku.ui.util.toTanggalInput
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FormField { NAMA, JENIS, HARGA, TANGGAL }

data class FormUiState(
    val hewanId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    val tanggalLahir: String = "",
    val status: String = Hewan.STATUS_TERSEDIA,
    val errors: Map<FormField, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val loadError: String? = null,
    val saveError: String? = null,
    val isSaved: Boolean = false
) {
    val isEdit: Boolean get() = hewanId != null
}

class FormViewModel(
    private val repository: KatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    private var loadedId: Int? = null

    /** Mengisi form dari data backend ketika mode edit. */
    fun load(id: Int) {
        if (loadedId == id) return
        loadedId = id

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            try {
                val hewan = repository.getHewanById(id)
                _uiState.update {
                    it.copy(
                        hewanId = hewan.id,
                        nama = hewan.nama,
                        jenis = hewan.jenis,
                        harga = hewan.harga.toString(),
                        tanggalLahir = hewan.tanggalLahir.orEmpty(),
                        status = hewan.status,
                        isLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, loadError = e.toUserMessage())
                }
            }
        }
    }

    fun retryLoad() {
        val id = _uiState.value.hewanId ?: loadedId ?: return
        loadedId = null
        load(id)
    }

    fun onNamaChange(value: String) = updateField(FormField.NAMA) { it.copy(nama = value) }
    fun onJenisChange(value: String) = updateField(FormField.JENIS) { it.copy(jenis = value) }
    fun onHargaChange(value: String) = updateField(FormField.HARGA) {
        it.copy(harga = value.filter { char -> char.isDigit() }.take(12))
    }
    fun onTanggalChange(value: String) = updateField(FormField.TANGGAL) {
        it.copy(tanggalLahir = value.toTanggalInput())
    }

    fun onStatusChange(status: String) {
        _uiState.update { it.copy(status = status, saveError = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val errors = buildMap {
            Validators.namaHewan(state.nama)?.let { put(FormField.NAMA, it) }
            Validators.jenisHewan(state.jenis)?.let { put(FormField.JENIS, it) }
            Validators.harga(state.harga)?.let { put(FormField.HARGA, it) }
            Validators.tanggalLahir(state.tanggalLahir)?.let { put(FormField.TANGGAL, it) }
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors, saveError = null) }
            return
        }

        val harga = state.harga.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val payload = Hewan(
            id = state.hewanId ?: 0,
            nama = state.nama.trim(),
            jenis = state.jenis.trim(),
            tanggalLahir = state.tanggalLahir.ifBlank { null },
            harga = harga,
            status = state.status,
            createdAt = null,
            updatedAt = null
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }
            try {
                if (state.hewanId != null) {
                    repository.updateHewan(state.hewanId, payload)
                } else {
                    repository.createHewan(payload)
                }
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, saveError = e.toUserMessage())
                }
            }
        }
    }

    fun clearSaveError() {
        _uiState.update { it.copy(saveError = null) }
    }

    private fun updateField(field: FormField, change: (FormUiState) -> FormUiState) {
        _uiState.update { state ->
            change(state).copy(
                errors = state.errors - field,
                saveError = null
            )
        }
    }
}
