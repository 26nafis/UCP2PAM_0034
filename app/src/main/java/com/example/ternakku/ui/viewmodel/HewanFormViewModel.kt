package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val hewanId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val sessionExpired: Boolean = false
)

class HewanFormViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanFormUiState())
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    fun loadForEdit(id: Int) {
        if (_uiState.value.hewanId == id && _uiState.value.isEditMode) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isEditMode = true, hewanId = id, errorMessage = null) }
            when (val result = hewanRepository.getHewanById(id)) {
                is ApiResult.Success -> {
                    val item = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nama = item.nama,
                            jenis = item.jenis,
                            tanggalLahir = item.tanggalLahir?.take(10) ?: "",
                            harga = item.harga.toString(),
                            status = item.status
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

    fun onNamaChange(value: String) = _uiState.update { it.copy(nama = value, errorMessage = null) }
    fun onJenisChange(value: String) = _uiState.update { it.copy(jenis = value, errorMessage = null) }
    fun onTanggalLahirChange(value: String) = _uiState.update { it.copy(tanggalLahir = value, errorMessage = null) }
    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(harga = digitsOnly, errorMessage = null) }
    }
    fun onStatusChange(value: String) = _uiState.update { it.copy(status = value, errorMessage = null) }

    fun submit() {
        val state = _uiState.value
        val nama = state.nama.trim()
        val jenis = state.jenis.trim()
        val hargaLong = state.harga.toLongOrNull()
        val tgl = state.tanggalLahir.trim()

        when {
            nama.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Nama hewan wajib diisi") }
                return
            }
            jenis.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Jenis hewan wajib diisi") }
                return
            }
            hargaLong == null || hargaLong <= 0L -> {
                _uiState.update { it.copy(errorMessage = "Harga harus berupa angka lebih dari 0") }
                return
            }
            tgl.isNotEmpty() && !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tgl) -> {
                _uiState.update { it.copy(errorMessage = "Format tanggal lahir harus YYYY-MM-DD (contoh: 2024-05-15)") }
                return
            }
        }

        val request = HewanRequest(
            nama = nama,
            jenis = jenis,
            tanggalLahir = tgl.ifEmpty { null },
            harga = hargaLong!!,
            status = state.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (state.isEditMode && state.hewanId != null) {
                hewanRepository.updateHewan(state.hewanId, request)
            } else {
                hewanRepository.createHewan(request)
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSaved = true) }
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
}
