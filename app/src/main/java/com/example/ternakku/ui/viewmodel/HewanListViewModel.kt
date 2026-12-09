package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val isLoading: Boolean = false,
    val items: List<HewanDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = null, // null = Semua, "tersedia", "terjual"
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val sessionExpired: Boolean = false
) {
    val totalCount: Int get() = items.size
    val tersediaCount: Int get() = items.count { it.status.equals("tersedia", ignoreCase = true) }
    val terjualCount: Int get() = items.count { it.status.equals("terjual", ignoreCase = true) }
}

class HewanListViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    val session = sessionManager.session

    private var searchJob: Job? = null

    init {
        loadHewan()
    }

    fun loadHewan(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }
            val current = _uiState.value
            when (val result = hewanRepository.getAllHewan(current.searchQuery, current.selectedStatus)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = result.data,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sessionExpired = true,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadHewan(showLoading = false)
        }
    }

    fun onStatusFilterChange(status: String?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadHewan()
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = hewanRepository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            infoMessage = result.message ?: "Data hewan berhasil dihapus"
                        )
                    }
                    loadHewan(showLoading = false)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sessionExpired = true,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
