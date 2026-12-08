package com.example.ternakku.ui.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.Session
import com.example.ternakku.data.remote.toUserMessage
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val success: Session? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    /**
     * Register lalu otomatis login supaya user tidak perlu mengetik ulang.
     * Backend register mengembalikan data user, sedangkan token baru diterbitkan
     * oleh endpoint login.
     */
    fun register(username: String, email: String, password: String) {
        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                authRepository.register(username, email, password)
                val session = authRepository.login(email, password)
                tokenManager.saveSession(session)
                _uiState.update { it.copy(isSubmitting = false, success = session) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.toUserMessage()) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
