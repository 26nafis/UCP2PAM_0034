package com.example.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loginSuccess: Boolean = false,
    val registerSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val baseUrl: StateFlow<String> = sessionManager.baseUrl

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email wajib diisi") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Password wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = authRepository.login(trimmedEmail, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginSuccess = true,
                            successMessage = result.message ?: "Login berhasil"
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        val trimmedUser = username.trim()
        val trimmedEmail = email.trim()

        when {
            trimmedUser.length < 3 -> {
                _uiState.update { it.copy(errorMessage = "Username minimal 3 karakter") }
                return
            }
            trimmedUser.contains(" ") -> {
                _uiState.update { it.copy(errorMessage = "Username tidak boleh mengandung spasi") }
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
                return
            }
            password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "Password minimal 8 karakter") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = authRepository.register(trimmedUser, trimmedEmail, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = true,
                            successMessage = result.message ?: "Registrasi berhasil! Silakan login."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun updateBaseUrl(url: String) {
        sessionManager.setBaseUrl(url)
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                loginSuccess = false,
                registerSuccess = false
            )
        }
    }
}
