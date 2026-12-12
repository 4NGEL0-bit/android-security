package com.student.securemessenger.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.student.securemessenger.core.security.BiometricAuth
import com.student.securemessenger.core.utils.RootDetector
import com.student.securemessenger.data.local.SecureStorage
import com.student.securemessenger.data.remote.AuthHelper
import com.student.securemessenger.databinding.ActivityLoginBinding
import com.student.securemessenger.ui.home.HomeActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var biometricAuth: BiometricAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SecureStorage.init(this)
        biometricAuth = BiometricAuth(this)

        checkRootStatus()
        checkExistingSession()
        setupListeners()
    }

    private fun checkRootStatus() {
        if (RootDetector.isDeviceRooted(this)) {
            AlertDialog.Builder(this)
                .setTitle("⚠️ Security Warning")
                .setMessage("This device appears to be rooted. Your data may be at risk.")
                .setPositiveButton("I Understand") { dialog, _ -> dialog.dismiss() }
                .setNegativeButton("Exit App") { _, _ -> finish() }
                .setCancelable(false)
                .show()
        }
    }

    private fun checkExistingSession() {
        if (AuthHelper.isAuthenticated() && SecureStorage.isLoggedIn()) {
            authenticateWithBiometrics()
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (validateInput(email, password)) {
                performLogin(email, password)
            }
        }

        binding.tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            return false
        }
        binding.tilEmail.error = null

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Invalid email format"
            return false
        }
        binding.tilEmail.error = null

        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            return false
        }
        binding.tilPassword.error = null

        if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            return false
        }
        binding.tilPassword.error = null

        return true
    }

    private fun performLogin(email: String, password: String) {
        showLoading(true)

        lifecycleScope.launch {
            val result = AuthHelper.login(email, password)

            result.onSuccess { user ->
                showLoading(false)
                Toast.makeText(this@LoginActivity, "✅ Welcome back, ${user.displayName}!", Toast.LENGTH_SHORT).show()
                authenticateWithBiometrics()
            }

            result.onFailure { exception ->
                showLoading(false)
                Toast.makeText(this@LoginActivity, "❌ Login failed: ${exception.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun authenticateWithBiometrics() {
        biometricAuth.authenticate(object : BiometricAuth.AuthCallback {
            override fun onAuthSuccess() {
                Toast.makeText(this@LoginActivity, "🔓 Biometric verified!", Toast.LENGTH_SHORT).show()
                navigateToHome()
            }

            override fun onAuthError(errorMessage: String) {
                if (biometricAuth.canAuthenticate() != BiometricAuth.BiometricStatus.AVAILABLE) {
                    navigateToHome()
                } else {
                    Toast.makeText(this@LoginActivity, "❌ $errorMessage", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onAuthFailed() {
                Toast.makeText(this@LoginActivity, "👆 Try again", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
    }
}