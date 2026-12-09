package com.example.ternakku.ui.screens.katalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.toUserMessage
import com.example.ternakku.data.repository.KatalogRepository
import com.example.ternakku.ui.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class KatalogFilter(val label: String) {
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual")
}

data class KatalogUiState(
    val content: UiState<List<Hewan>> = UiState.Idle,
    val query: String = "",
    val filter: KatalogFilter = KatalogFilter.TERSEDIA,
    val isRefreshing: Boolean = false,
    val loggedOut: Boolean = false
) {
    /** Hasil pencarian (kata kunci) sebelum dipisah per kategori. */
    private val itemsByQuery: List<Hewan>
        get() {
            val items = (content as? UiState.Success)?.data ?: return emptyList()
            val keyword = query.trim()
            if (keyword.isBlank()) return items
            return items.filter { hewan ->
                hewan.nama.contains(keyword, ignoreCase = true) ||
                    hewan.jenis.contains(keyword, ignoreCase = true)
            }
        }

    /** Daftar hewan tersedia sesuai kata kunci (untuk tab Tersedia). */
    val tersediaItems: List<Hewan>
        get() = itemsByQuery.filter { it.isTersedia }

    /** Daftar hewan terjual sesuai kata kunci (untuk tab Terjual). */
    val terjualItems: List<Hewan>
        get() = itemsByQuery.filterNot { it.isTersedia }

    /** Daftar yang ditampilkan pada tab yang sedang aktif. */
    val visibleItems: List<Hewan>
        get() = when (filter) {
            KatalogFilter.TERSEDIA -> tersediaItems
            KatalogFilter.TERJUAL -> terjualItems
        }

    val totalItems: Int
        get() = (content as? UiState.Success)?.data?.size ?: 0

    val isFilterActive: Boolean
        get() = query.isNotBlank()
}

class KatalogViewModel(
    private val repository: KatalogRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    val username: StateFlow<String> = tokenManager.usernameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Pengguna")

    private var loadJob: Job? = null

    fun load() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            val adaData = _uiState.value.content is UiState.Success
            if (adaData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update { it.copy(content = UiState.Loading) }
            }

            try {
                val items = repository.getHewanList()
                _uiState.update {
                    it.copy(content = UiState.Success(items), isRefreshing = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(content = UiState.Error(e.toUserMessage()), isRefreshing = false)
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onFilterChange(filter: KatalogFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun resetFilter() {
        _uiState.update { it.copy(query = "") }
    }

    fun logout() {
        viewModelScope.launch {
            // Menghapus token membuat back stack diarahkan ulang ke Login.
            tokenManager.clearSession()
            _uiState.update { it.copy(loggedOut = true) }
        }
    }
}
