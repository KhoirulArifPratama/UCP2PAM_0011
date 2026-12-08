package com.example.ternakku.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.toUserMessage
import com.example.ternakku.data.repository.KatalogRepository
import com.example.ternakku.ui.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val hewan: UiState<Hewan> = UiState.Idle,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
    val isDeleted: Boolean = false
)

class DetailViewModel(
    private val repository: KatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun load(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(hewan = UiState.Loading, deleteError = null) }
            try {
                val hewan = repository.getHewanById(id)
                _uiState.update { it.copy(hewan = UiState.Success(hewan)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(hewan = UiState.Error(e.toUserMessage())) }
            }
        }
    }

    fun delete(id: Int) {
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteError = null) }
            try {
                repository.deleteHewan(id)
                _uiState.update { it.copy(isDeleting = false, isDeleted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isDeleting = false, deleteError = e.toUserMessage())
                }
            }
        }
    }

    fun clearDeleteError() {
        _uiState.update { it.copy(deleteError = null) }
    }
}
