package com.ternakku.app.data.repository

import com.ternakku.app.data.local.TokenManager
import com.ternakku.app.data.model.LoginRequest
import com.ternakku.app.data.model.RegisterRequest
import com.ternakku.app.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): NetworkResult<String> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.resolveToken()
                if (!token.isNullOrBlank()) {
                    val user = body.data?.user
                    tokenManager.saveSession(token, user?.username, user?.email ?: email.trim())
                    NetworkResult.Success(body.message ?: "Login berhasil")
                } else {
                    NetworkResult.Error("Token JWT tidak ditemukan pada response server")
                }
            } else {
                val msg = parseErrorMessage(response, "Email atau password salah (${response.code()})")
                NetworkResult.Error(msg)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun register(username: String, email: String, password: String): NetworkResult<String> {
        return try {
            val response = apiService.register(RegisterRequest(username.trim(), email.trim(), password))
            if (response.isSuccessful) {
                val body = response.body()
                NetworkResult.Success(body?.message ?: "Registrasi berhasil, silakan login")
            } else {
                val msg = parseErrorMessage(response, "Registrasi gagal (${response.code()})")
                NetworkResult.Error(msg)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    fun logout() {
        tokenManager.clearSession()
    }
}