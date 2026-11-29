package com.aadharshila.institute

import android.app.Application
import com.aadharshila.institute.data.config.EnvConfig
import com.aadharshila.institute.data.local.SessionManager
import com.aadharshila.institute.data.remote.FirebaseService

class AadharshilaApp : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var firebaseService: FirebaseService
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // 1. Initialize environment variables and secrets (.env + BuildConfig)
        EnvConfig.initialize(this)

        // 2. Initialize Session Manager (15-day persistence, role security)
        sessionManager = SessionManager(this)

        // 3. Initialize Firebase Realtime Database Client
        firebaseService = FirebaseService(EnvConfig.firebaseDatabaseUrl)
    }

    companion object {
        lateinit var instance: AadharshilaApp
            private set
    }
}
