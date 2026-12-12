package com.student.securemessenger

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.student.securemessenger.data.local.SecureStorage

/**
 * 🔐 MyApp - Application Class
 *
 * Initializes all security components before any Activity starts.
 */
class MyApp : Application() {

    companion object {
        private const val TAG = "SecureMessenger"

        lateinit var instance: MyApp
            private set
    }

    override fun onCreate() {
        super.onCreate()

        // Store instance
        instance = this

        // Initialize Firebase
        initializeFirebase()

        // Initialize Secure Storage
        initializeSecureStorage()

        Log.d(TAG, "🚀 SecureMessenger App Started")
    }

    private fun initializeFirebase() {
        try {
            FirebaseApp.initializeApp(this)
            Log.d(TAG, "✅ Firebase initialized")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Firebase init failed: ${e.message}")
        }
    }

    private fun initializeSecureStorage() {
        try {
            SecureStorage.init(this)
            Log.d(TAG, "✅ SecureStorage initialized")
        } catch (e: Exception) {
            Log.e(TAG, "❌ SecureStorage init failed: ${e.message}")
        }
    }
}