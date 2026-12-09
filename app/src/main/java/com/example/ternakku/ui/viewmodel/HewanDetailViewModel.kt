package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val isLoading: Boolean = false,
    val hewan: HewanDto? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isDeleted: Boolean = false,
    val sessionExpired: Boolean = false
)

class HewanDetailViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = hewanRepository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, hewan = result.data) }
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

    fun toggleStatus() {
        val current = _uiState.value.hewan ?: return
        val nextStatus = if (current.status.equals("tersedia", ignoreCase = true)) "terjual" else "tersedia"
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = HewanRequest(
                nama = current.nama,
                jenis = current.jenis,
                tanggalLahir = current.tanggalLahir,
                harga = current.harga,
                status = nextStatus
            )
            when (val result = hewanRepository.updateHewan(current.id, request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hewan = result.data,
                            infoMessage = "Status diubah menjadi ${nextStatus.replaceFirstChar { c -> c.uppercase() }}"
                        )
                    }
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

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = hewanRepository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isDeleted = true) }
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

    fun clearMessages() {
        _uiState.update { it.copy(infoMessage = null, errorMessage = null) }
    }
}
