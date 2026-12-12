package com.student.securemessenger.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.student.securemessenger.core.security.CryptoManager
import com.student.securemessenger.data.local.SecureStorage
import com.student.securemessenger.data.remote.AuthHelper
import com.student.securemessenger.databinding.ActivitySignupBinding
import com.student.securemessenger.ui.home.HomeActivity
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SecureStorage.init(this)
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSignUp.setOnClickListener {
            val displayName = binding.etDisplayName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (validateInput(displayName, email, password, confirmPassword)) {
                performSignUp(displayName, email, password)
            }
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateInput(
        displayName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        if (displayName.isEmpty()) {
            binding.tilDisplayName.error = "Display name is required"
            return false
        }
        if (displayName.length < 2) {
            binding.tilDisplayName.error = "Display name too short"
            return false
        }
        binding.tilDisplayName.error = null

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Invalid email format"
            return false
        }
        binding.tilEmail.error = null

        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            return false
        }
        if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            return false
        }
        binding.tilPassword.error = null

        if (confirmPassword != password) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            return false
        }
        binding.tilConfirmPassword.error = null

        return true
    }

    private fun performSignUp(displayName: String, email: String, password: String) {
        showLoading(true)

        lifecycleScope.launch {
            val result = AuthHelper.signUp(email, password, displayName)

            result.onSuccess { user ->
                CryptoManager.testEncryption()
                showLoading(false)
                Toast.makeText(this@SignupActivity, "✅ Account created!", Toast.LENGTH_SHORT).show()
                navigateToHome()
            }

            result.onFailure { exception ->
                showLoading(false)
                Toast.makeText(this@SignupActivity, "❌ Signup failed: ${exception.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSignUp.isEnabled = !show
    }
}