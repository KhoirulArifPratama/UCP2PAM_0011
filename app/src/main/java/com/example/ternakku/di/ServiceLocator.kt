package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.KatalogRepository

/**
 * Dependency container sederhana (manual dependency injection).
 *
 * Dipakai supaya ViewModel tidak membuat Retrofit/DataStore sendiri-sendiri,
 * sehingga hanya ada satu instance HTTP client dan satu TokenManager.
 */
object ServiceLocator {

    private lateinit var appContext: Context

    // TokenManager hanya menyimpan application context, jadi bukan memory leak.
    @Suppress("StaticFieldLeak")
    lateinit var tokenManager: TokenManager
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var katalogRepository: KatalogRepository
        private set

    fun init(context: Context) {
        if (::tokenManager.isInitialized) return
        appContext = context.applicationContext

        tokenManager = TokenManager(appContext)
        val apiService = ApiClient.create(tokenManager)

        authRepository = AuthRepository(apiService)
        katalogRepository = KatalogRepository(apiService)
    }
}
