package com.ternakku.app.data.repository

import org.json.JSONObject
import retrofit2.Response

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val isUnauthorized: Boolean = false) : NetworkResult<Nothing>()
}

fun <T> parseErrorMessage(response: Response<T>, fallback: String): String {
    return try {
        val raw = response.errorBody()?.string()
        if (!raw.isNullOrBlank()) {
            val json = JSONObject(raw)
            json.optString("message").ifBlank { fallback }
        } else {
            fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
