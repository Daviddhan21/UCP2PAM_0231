package com.ternakku.app.data.repository

import com.ternakku.app.data.local.TokenManager
import com.ternakku.app.data.model.KatalogDto
import com.ternakku.app.data.model.KatalogRequest
import com.ternakku.app.data.remote.ApiService

class KatalogRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private fun handleUnauthorized(code: Int): NetworkResult.Error {
        if (code == 401 || code == 403) {
            tokenManager.clearSession()
            return NetworkResult.Error("Sesi berakhir atau tidak terotorisasi. Silakan login kembali.", isUnauthorized = true)
        }
        return NetworkResult.Error("Terjadi kesalahan server ($code)")
    }

    suspend fun getAll(search: String? = null): NetworkResult<List<KatalogDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getKatalog(query)
            if (response.isSuccessful) {
                NetworkResult.Success(response.body()?.data ?: emptyList())
            } else if (response.code() == 401 || response.code() == 403) {
                handleUnauthorized(response.code())
            } else {
                NetworkResult.Error(parseErrorMessage(response, "Gagal memuat katalog (${response.code()})"))
            }
        } catch (e: Exception) {
            NetworkResult.Error("Koneksi bermasalah: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun getById(id: Int): NetworkResult<KatalogDto> {
        return try {
            val response = apiService.getKatalogById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) NetworkResult.Success(item)
                else NetworkResult.Error("Data ternak tidak ditemukan")
            } else if (response.code() == 401 || response.code() == 403) {
                handleUnauthorized(response.code())
            } else {
                NetworkResult.Error(parseErrorMessage(response, "Gagal memuat detail (${response.code()})"))
            }
        } catch (e: Exception) {
            NetworkResult.Error("Koneksi bermasalah: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun create(request: KatalogRequest): NetworkResult<KatalogDto> {
        return try {
            val response = apiService.createKatalog(request)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) NetworkResult.Success(item)
                else NetworkResult.Success(
                    KatalogDto(
                        nama = request.nama,
                        jenis = request.jenis,
                        tanggalLahir = request.tanggalLahir,
                        harga = request.harga,
                        status = request.status
                    )
                )
            } else if (response.code() == 401 || response.code() == 403) {
                handleUnauthorized(response.code())
            } else {
                NetworkResult.Error(parseErrorMessage(response, "Gagal menambah ternak (${response.code()})"))
            }
        } catch (e: Exception) {
            NetworkResult.Error("Koneksi bermasalah: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun update(id: Int, request: KatalogRequest): NetworkResult<KatalogDto> {
        return try {
            val response = apiService.updateKatalog(id, request)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) NetworkResult.Success(item)
                else NetworkResult.Success(
                    KatalogDto(
                        id = id,
                        nama = request.nama,
                        jenis = request.jenis,
                        tanggalLahir = request.tanggalLahir,
                        harga = request.harga,
                        status = request.status
                    )
                )
            } else if (response.code() == 401 || response.code() == 403) {
                handleUnauthorized(response.code())
            } else {
                NetworkResult.Error(parseErrorMessage(response, "Gagal memperbarui ternak (${response.code()})"))
            }
        } catch (e: Exception) {
            NetworkResult.Error("Koneksi bermasalah: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun delete(id: Int): NetworkResult<String> {
        return try {
            val response = apiService.deleteKatalog(id)
            if (response.isSuccessful) {
                NetworkResult.Success(response.body()?.message ?: "Data ternak berhasil dihapus")
            } else if (response.code() == 401 || response.code() == 403) {
                handleUnauthorized(response.code())
            } else {
                NetworkResult.Error(parseErrorMessage(response, "Gagal menghapus ternak (${response.code()})"))
            }
        } catch (e: Exception) {
            NetworkResult.Error("Koneksi bermasalah: ${e.localizedMessage ?: "Unknown error"}")
        }
    }
}