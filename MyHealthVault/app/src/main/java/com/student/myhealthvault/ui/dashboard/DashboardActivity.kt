package com.student.healthvault.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.student.healthvault.R
import com.student.healthvault.service.HydrationScheduler
import com.student.healthvault.ui.profile.ProfileActivity

class DashboardActivity : AppCompatActivity() {

    private lateinit var viewModel: DashboardViewModel

    private lateinit var textViewName: TextView
    private lateinit var textViewAge: TextView
    private lateinit var textViewWeight: TextView
    private lateinit var textViewBloodType: TextView
    private lateinit var textViewWaterCount: TextView
    private lateinit var textViewWaterGoal: TextView
    private lateinit var progressBarWater: ProgressBar
    private lateinit var buttonDrinkWater: Button
    private lateinit var buttonResetWater: Button
    private lateinit var buttonEditProfile: Button
    private lateinit var buttonToggleVisibility: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContentView(R.layout.activity_dashboard)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]

        initViews()
        setupObservers()
        setupClickListeners()

        HydrationScheduler.scheduleReminder(this, 1)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadProfile()
    }

    private fun initViews() {
        textViewName = findViewById(R.id.textViewName)
        textViewAge = findViewById(R.id.textViewAge)
        textViewWeight = findViewById(R.id.textViewWeight)
        textViewBloodType = findViewById(R.id.textViewBloodType)
        textViewWaterCount = findViewById(R.id.textViewWaterCount)
        textViewWaterGoal = findViewById(R.id.textViewWaterGoal)
        progressBarWater = findViewById(R.id.progressBarWater)
        buttonDrinkWater = findViewById(R.id.buttonDrinkWater)
        buttonResetWater = findViewById(R.id.buttonResetWater)
        buttonEditProfile = findViewById(R.id.buttonEditProfile)
        buttonToggleVisibility = findViewById(R.id.buttonToggleVisibility)
    }

    private fun setupObservers() {
        viewModel.userProfile.observe(this) { profile ->
            textViewName.text = if (profile.name.isNotEmpty()) {
                "Welcome, ${profile.name}!"
            } else {
                "Welcome! Set up your profile"
            }

            updateSensitiveData(viewModel.isDataVisible.value ?: false)

            textViewWaterCount.text = "${profile.currentWaterIntake}"
            textViewWaterGoal.text = "/ ${profile.dailyWaterGoal} cups"
            progressBarWater.progress = viewModel.getWaterProgress()
        }

        viewModel.isDataVisible.observe(this) { isVisible ->
            updateSensitiveData(isVisible)
            updateVisibilityIcon(isVisible)
        }
    }

    private fun updateSensitiveData(isVisible: Boolean) {
        val profile = viewModel.userProfile.value ?: return

        if (isVisible) {
            textViewAge.text = "Age: ${profile.age} years"
            textViewWeight.text = "Weight: ${profile.weight} kg"
            textViewBloodType.text = "Blood Type: ${profile.bloodType}"
        } else {
            textViewAge.text = "Age: *** years"
            textViewWeight.text = "Weight: *** kg"
            textViewBloodType.text = "Blood Type: ***"
        }
    }

    private fun updateVisibilityIcon(isVisible: Boolean) {
        val iconRes = if (isVisible) {
            R.drawable.ic_visibility_off
        } else {
            R.drawable.ic_visibility
        }
        buttonToggleVisibility.setImageResource(iconRes)
    }

    private fun setupClickListeners() {
        buttonDrinkWater.setOnClickListener {
            viewModel.incrementWater()
            Toast.makeText(this, "💧 Great! Stay hydrated!", Toast.LENGTH_SHORT).show()
        }

        buttonResetWater.setOnClickListener {
            viewModel.resetWater()
            Toast.makeText(this, "Water intake reset!", Toast.LENGTH_SHORT).show()
        }

        buttonEditProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        buttonToggleVisibility.setOnClickListener {
            viewModel.toggleDataVisibility()
        }
    }
}