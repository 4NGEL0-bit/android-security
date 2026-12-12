package com.student.healthvault.ui.profile

import android.os.Bundle
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.student.healthvault.R
import com.student.healthvault.data.model.UserProfile
import com.student.healthvault.data.prefs.UserProfileManager

class ProfileActivity : AppCompatActivity() {

    private lateinit var profileManager: UserProfileManager

    // Views
    private lateinit var editTextName: EditText
    private lateinit var editTextAge: EditText
    private lateinit var editTextWeight: EditText
    private lateinit var spinnerBloodType: Spinner
    private lateinit var seekBarWaterGoal: SeekBar
    private lateinit var textViewWaterGoalValue: TextView
    private lateinit var buttonSave: Button
    private lateinit var buttonBack: Button

    private val bloodTypes = arrayOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔒 SECURITY: Prevent screenshots and hide from recent apps
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContentView(R.layout.activity_profile)

        profileManager = UserProfileManager(this)

        initViews()
        setupSpinner()
        setupSeekBar()
        loadExistingProfile()
        setupClickListeners()
    }

    private fun initViews() {
        editTextName = findViewById(R.id.editTextName)
        editTextAge = findViewById(R.id.editTextAge)
        editTextWeight = findViewById(R.id.editTextWeight)
        spinnerBloodType = findViewById(R.id.spinnerBloodType)
        seekBarWaterGoal = findViewById(R.id.seekBarWaterGoal)
        textViewWaterGoalValue = findViewById(R.id.textViewWaterGoalValue)
        buttonSave = findViewById(R.id.buttonSave)
        buttonBack = findViewById(R.id.buttonBack)
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, bloodTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerBloodType.adapter = adapter
    }

    private fun setupSeekBar() {
        seekBarWaterGoal.max = 15
        seekBarWaterGoal.progress = 8
        textViewWaterGoalValue.text = "8 cups"

        seekBarWaterGoal.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val goal = progress.coerceAtLeast(1)
                textViewWaterGoalValue.text = "$goal cups"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun loadExistingProfile() {
        val profile = profileManager.getProfile()

        if (profile.name.isNotEmpty()) {
            editTextName.setText(profile.name)
            editTextAge.setText(profile.age.toString())
            editTextWeight.setText(profile.weight.toString())

            val bloodTypeIndex = bloodTypes.indexOf(profile.bloodType)
            if (bloodTypeIndex >= 0) {
                spinnerBloodType.setSelection(bloodTypeIndex)
            }

            seekBarWaterGoal.progress = profile.dailyWaterGoal
            textViewWaterGoalValue.text = "${profile.dailyWaterGoal} cups"
        }
    }

    private fun setupClickListeners() {
        buttonSave.setOnClickListener {
            saveProfile()
        }

        buttonBack.setOnClickListener {
            finish()
        }
    }

    private fun saveProfile() {
        val name = editTextName.text.toString().trim()
        val ageText = editTextAge.text.toString().trim()
        val weightText = editTextWeight.text.toString().trim()
        val bloodType = spinnerBloodType.selectedItem.toString()
        val waterGoal = seekBarWaterGoal.progress.coerceAtLeast(1)

        // 🔒 SECURITY: Input validation
        if (name.isEmpty()) {
            editTextName.error = "Name cannot be empty"
            editTextName.requestFocus()
            return
        }

        if (ageText.isEmpty()) {
            editTextAge.error = "Age is required"
            editTextAge.requestFocus()
            return
        }

        val age = ageText.toIntOrNull()
        if (age == null || age <= 0 || age > 150) {
            editTextAge.error = "Please enter a valid age"
            editTextAge.requestFocus()
            return
        }

        if (weightText.isEmpty()) {
            editTextWeight.error = "Weight is required"
            editTextWeight.requestFocus()
            return
        }

        val weight = weightText.toFloatOrNull()
        if (weight == null || weight <= 0 || weight > 500) {
            editTextWeight.error = "Please enter a valid weight"
            editTextWeight.requestFocus()
            return
        }

        // Get existing profile to preserve water intake data
        val existingProfile = profileManager.getProfile()

        // Create updated profile
        val profile = UserProfile(
            name = name,
            age = age,
            weight = weight,
            bloodType = bloodType,
            dailyWaterGoal = waterGoal,
            currentWaterIntake = existingProfile.currentWaterIntake,
            lastResetDate = existingProfile.lastResetDate
        )

        // Save encrypted
        profileManager.saveProfile(profile)

        Toast.makeText(this, "✅ Profile saved securely!", Toast.LENGTH_SHORT).show()
        finish()
    }
}