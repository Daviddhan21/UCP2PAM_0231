package com.ternakku.app.ui.katalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ternakku.app.data.model.KatalogDto
import com.ternakku.app.data.model.KatalogRequest
import com.ternakku.app.data.repository.AuthRepository
import com.ternakku.app.data.repository.KatalogRepository
import com.ternakku.app.data.repository.NetworkResult
import com.ternakku.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KatalogViewModel(
    private val katalogRepository: KatalogRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<UiState<List<KatalogDto>>>(UiState.Idle)
    val listState: StateFlow<UiState<List<KatalogDto>>> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow<UiState<KatalogDto>>(UiState.Idle)
    val detailState: StateFlow<UiState<KatalogDto>> = _detailState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun loadKatalog(query: String = _searchQuery.value) {
        _searchQuery.value = query
        viewModelScope.launch {
            _listState.value = UiState.Loading
            when (val res = katalogRepository.getAll(query)) {
                is NetworkResult.Success -> _listState.value = UiState.Success(res.data)
                is NetworkResult.Error -> _listState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            when (val res = katalogRepository.getById(id)) {
                is NetworkResult.Success -> _detailState.value = UiState.Success(res.data)
                is NetworkResult.Error -> _detailState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun saveKatalog(
        editId: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaStr: String,
        status: String
    ) {
        val harga = hargaStr.toLongOrNull()

        if (nama.isBlank() || jenis.isBlank() || tanggalLahir.isBlank() || harga == null || status.isBlank()) {
            _actionState.value = UiState.Error("Lengkapi seluruh data dengan format yang valid")
            return
        }

        val request = KatalogRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim(),
            harga = harga,
            status = status.trim().lowercase()
        )

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val res = if (editId == null) {
                katalogRepository.create(request)
            } else {
                katalogRepository.update(editId, request)
            }
            when (res) {
                is NetworkResult.Success -> {
                    _actionState.value = UiState.Success(
                        if (editId == null) "Data ternak berhasil ditambahkan" else "Data ternak berhasil diperbarui"
                    )
                    loadKatalog()
                }
                is NetworkResult.Error -> {
                    _actionState.value = UiState.Error(res.message, res.isUnauthorized)
                }
            }
        }
    }

    fun deleteKatalog(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val res = katalogRepository.delete(id)) {
                is NetworkResult.Success -> {
                    _actionState.value = UiState.Success(res.data)
                    loadKatalog()
                }
                is NetworkResult.Error -> {
                    _actionState.value = UiState.Error(res.message, res.isUnauthorized)
                }
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    fun logout() {
        authRepository.logout()
    }

    class Factory(
        private val katalogRepo: KatalogRepository,
        private val authRepo: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KatalogViewModel(katalogRepo, authRepo) as T
        }
    }
}