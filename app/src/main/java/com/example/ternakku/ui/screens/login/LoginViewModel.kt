package com.example.ternakku.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.Session
import com.example.ternakku.data.remote.toUserMessage
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.ui.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Session>>(UiState.Idle)
    val uiState: StateFlow<UiState<Session>> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (_uiState.value is UiState.Loading) return

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val session = authRepository.login(email, password)
                tokenManager.saveSession(session)
                _uiState.value = UiState.Success(session)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.toUserMessage())
            }
        }
    }

    fun clearError() {
        if (_uiState.value is UiState.Error) {
            _uiState.value = UiState.Idle
        }
    }
}
