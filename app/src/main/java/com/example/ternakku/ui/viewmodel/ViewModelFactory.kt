package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.AppContainer

class ViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(container.authRepository, container.sessionManager) as T
            }
            modelClass.isAssignableFrom(HewanListViewModel::class.java) -> {
                HewanListViewModel(
                    container.hewanRepository,
                    container.authRepository,
                    container.sessionManager
                ) as T
            }
            modelClass.isAssignableFrom(HewanDetailViewModel::class.java) -> {
                HewanDetailViewModel(container.hewanRepository) as T
            }
            modelClass.isAssignableFrom(HewanFormViewModel::class.java) -> {
                HewanFormViewModel(container.hewanRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
