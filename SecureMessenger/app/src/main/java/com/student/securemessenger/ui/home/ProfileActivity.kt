package com.student.securemessenger.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.student.securemessenger.data.local.SecureStorage
import com.student.securemessenger.data.remote.AuthHelper
import com.student.securemessenger.databinding.ActivityProfileBinding
import com.student.securemessenger.ui.auth.LoginActivity
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }

        loadProfileData()
        setupListeners()
    }

    private fun loadProfileData() {
        val userName = SecureStorage.getUserName()
        val userEmail = SecureStorage.getUserEmail()

        binding.etDisplayName.setText(userName)
        binding.etEmail.setText(userEmail)
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            saveProfile()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        binding.tvChangeAvatar.setOnClickListener {
            Toast.makeText(this, "📷 Avatar change coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfile() {
        val displayName = binding.etDisplayName.text.toString().trim()

        if (displayName.isEmpty()) {
            binding.tilDisplayName.error = "Display name is required"
            return
        }

        if (displayName.length < 2) {
            binding.tilDisplayName.error = "Display name too short"
            return
        }

        binding.tilDisplayName.error = null
        showLoading(true)

        lifecycleScope.launch {
            val result = AuthHelper.updateProfile(displayName)

            showLoading(false)

            result.onSuccess {
                Toast.makeText(this@ProfileActivity, "✅ Profile updated!", Toast.LENGTH_SHORT).show()
            }

            result.onFailure { exception ->
                Toast.makeText(this@ProfileActivity, "❌ Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("🚪 Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        showLoading(true)

        lifecycleScope.launch {
            AuthHelper.logout()

            showLoading(false)

            val intent = Intent(this@ProfileActivity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !show
        binding.btnLogout.isEnabled = !show
    }
}