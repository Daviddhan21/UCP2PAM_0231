package com.ternakku.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ternakku.app.data.repository.AuthRepository
import com.ternakku.app.data.repository.NetworkResult
import com.ternakku.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _authState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val authState: StateFlow<UiState<String>> = _authState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _authState.value = UiState.Loading
            when (val res = authRepository.login(email, password)) {
                is NetworkResult.Success -> _authState.value = UiState.Success(res.data)
                is NetworkResult.Error -> _authState.value = UiState.Error(res.message)
            }
        }
    }

    fun register(nama: String, email: String, password: String) {
        if (nama.isBlank() || email.isBlank() || password.length < 6) {
            _authState.value = UiState.Error("Nama, email, dan password minimal 6 karakter wajib diisi")
            return
        }
        viewModelScope.launch {
            _authState.value = UiState.Loading
            when (val res = authRepository.register(nama, email, password)) {
                is NetworkResult.Success -> _authState.value = UiState.Success(res.data)
                is NetworkResult.Error -> _authState.value = UiState.Error(res.message)
            }
        }
    }

    fun resetState() {
        _authState.value = UiState.Idle
    }

    class Factory(private val repo: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repo) as T
        }
    }
}
