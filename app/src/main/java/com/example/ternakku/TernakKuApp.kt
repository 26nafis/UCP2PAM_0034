package com.example.ternakku

import android.app.Application
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class AppContainer(application: Application) {
    val sessionManager: SessionManager = SessionManager(application.applicationContext)
    val retrofitClient: RetrofitClient = RetrofitClient(sessionManager)
    val authRepository: AuthRepository = AuthRepository(retrofitClient, sessionManager)
    val hewanRepository: HewanRepository = HewanRepository(retrofitClient, sessionManager)
}

class TernakKuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
