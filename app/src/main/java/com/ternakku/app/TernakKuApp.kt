package com.ternakku.app

import android.app.Application
import com.ternakku.app.data.local.TokenManager
import com.ternakku.app.data.remote.ApiConfig
import com.ternakku.app.data.repository.AuthRepository
import com.ternakku.app.data.repository.KatalogRepository

class TernakKuApp : Application() {
    lateinit var tokenManager: TokenManager
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var katalogRepository: KatalogRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(this)
        val apiService = ApiConfig.createApiService(tokenManager)
        authRepository = AuthRepository(apiService, tokenManager)
        katalogRepository = KatalogRepository(apiService, tokenManager)
    }
}
