package com.aadharshila.institute.data.config

import android.content.Context
import android.util.Log
import com.aadharshila.institute.BuildConfig

/**
 * Environment configuration loader.
 * Secrets are injected at build-time via BuildConfig generated from GitHub Secrets or local .env.
 * No secrets are bundled in application assets or committed to version control.
 */
object EnvConfig {
    private const val TAG = "EnvConfig"

    var firebaseApiKey: String = BuildConfig.FIREBASE_API_KEY
        private set
    var firebaseAuthDomain: String = BuildConfig.FIREBASE_AUTH_DOMAIN
        private set
    var firebaseDatabaseUrl: String = BuildConfig.FIREBASE_DATABASE_URL
        private set
    var firebaseProjectId: String = BuildConfig.FIREBASE_PROJECT_ID
        private set
    var firebaseStorageBucket: String = BuildConfig.FIREBASE_STORAGE_BUCKET
        private set
    var firebaseMessagingSenderId: String = BuildConfig.FIREBASE_MESSAGING_SENDER_ID
        private set
    var firebaseAppId: String = BuildConfig.FIREBASE_APP_ID
        private set
    var firebaseMeasurementId: String = BuildConfig.FIREBASE_MEASUREMENT_ID
        private set
    var instituteName: String = BuildConfig.INSTITUTE_NAME
        private set
    var instituteTagline: String = BuildConfig.INSTITUTE_TAGLINE
        private set
    var sessionMaxDays: Int = BuildConfig.SESSION_MAX_DAYS
        private set

    fun initialize(context: Context) {
        firebaseApiKey = BuildConfig.FIREBASE_API_KEY
        firebaseAuthDomain = BuildConfig.FIREBASE_AUTH_DOMAIN
        firebaseDatabaseUrl = BuildConfig.FIREBASE_DATABASE_URL
        firebaseProjectId = BuildConfig.FIREBASE_PROJECT_ID
        firebaseStorageBucket = BuildConfig.FIREBASE_STORAGE_BUCKET
        firebaseMessagingSenderId = BuildConfig.FIREBASE_MESSAGING_SENDER_ID
        firebaseAppId = BuildConfig.FIREBASE_APP_ID
        firebaseMeasurementId = BuildConfig.FIREBASE_MEASUREMENT_ID
        instituteName = BuildConfig.INSTITUTE_NAME.ifBlank { "AADHARSHILA" }
        instituteTagline = BuildConfig.INSTITUTE_TAGLINE.ifBlank { "IIT-JEE / NEET / FOUNDATION" }
        sessionMaxDays = if (BuildConfig.SESSION_MAX_DAYS > 0) BuildConfig.SESSION_MAX_DAYS else 15

        Log.i(TAG, "EnvConfig initialized for '$instituteName'")
    }
}
