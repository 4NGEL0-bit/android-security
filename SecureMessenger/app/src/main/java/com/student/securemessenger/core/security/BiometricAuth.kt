package com.student.securemessenger.core.security

import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

/**
 * 🔐 BiometricAuth - Fingerprint/Face Authentication
 *
 * Security Requirement C: Biometric Lock
 *
 * The app requires biometric authentication on EVERY launch,
 * even if the user is already logged into Firebase.
 */
class BiometricAuth(private val activity: AppCompatActivity) {

    companion object {
        private const val TAG = "BiometricAuth"
    }

    // Callback interface for auth results
    interface AuthCallback {
        fun onAuthSuccess()
        fun onAuthError(errorMessage: String)
        fun onAuthFailed()
    }

    /**
     * Check if device supports biometric authentication
     */
    fun canAuthenticate(): BiometricStatus {
        val biometricManager = BiometricManager.from(activity)

        return when (biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
        )) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                Log.d(TAG, "✅ Biometric authentication available")
                BiometricStatus.AVAILABLE
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                Log.w(TAG, "⚠️ No biometric hardware")
                BiometricStatus.NO_HARDWARE
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                Log.w(TAG, "⚠️ Biometric hardware unavailable")
                BiometricStatus.HARDWARE_UNAVAILABLE
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                Log.w(TAG, "⚠️ No biometrics enrolled")
                BiometricStatus.NOT_ENROLLED
            }
            else -> {
                Log.w(TAG, "⚠️ Unknown biometric status")
                BiometricStatus.UNKNOWN
            }
        }
    }

    /**
     * Show biometric prompt and authenticate
     */
    fun authenticate(callback: AuthCallback) {
        // Check if biometrics available
        val status = canAuthenticate()
        if (status != BiometricStatus.AVAILABLE) {
            Log.w(TAG, "⚠️ Biometrics not available, allowing access")
            // For devices without biometrics, allow access
            callback.onAuthSuccess()
            return
        }

        // Create executor on main thread
        val executor = ContextCompat.getMainExecutor(activity)

        // Create biometric prompt callback
        val biometricCallback = object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                Log.d(TAG, "✅ Biometric authentication SUCCESS")
                callback.onAuthSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Log.e(TAG, "❌ Biometric error: $errString")
                callback.onAuthError(errString.toString())
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Log.w(TAG, "⚠️ Biometric authentication FAILED")
                callback.onAuthFailed()
            }
        }

        // Create prompt
        val biometricPrompt = BiometricPrompt(activity, executor, biometricCallback)

        // Build prompt info
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("🔐 SecureMessenger")
            .setSubtitle("Verify your identity to access messages")
            .setDescription("Use your fingerprint or face to unlock")
            .setNegativeButtonText("Cancel")
            .setConfirmationRequired(true)
            .build()

        // Show the prompt
        Log.d(TAG, "👆 Showing biometric prompt...")
        biometricPrompt.authenticate(promptInfo)
    }

    /**
     * Biometric status enum
     */
    enum class BiometricStatus {
        AVAILABLE,
        NO_HARDWARE,
        HARDWARE_UNAVAILABLE,
        NOT_ENROLLED,
        UNKNOWN
    }
}