package com.student.healthvault.data.prefs

import android.content.Context
import com.google.gson.Gson
import com.student.healthvault.core.SecurityManager
import com.student.healthvault.data.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserProfileManager(context: Context) {

    private val prefs = SecurityManager.getEncryptedPrefs(context)
    private val gson = Gson()

    companion object {
        private const val KEY_USER_PROFILE = "user_profile"
    }

    fun saveProfile(profile: UserProfile) {
        val json = gson.toJson(profile)
        prefs.edit().putString(KEY_USER_PROFILE, json).apply()
    }

    fun getProfile(): UserProfile {
        val json = prefs.getString(KEY_USER_PROFILE, null)
        return if (json != null) {
            gson.fromJson(json, UserProfile::class.java)
        } else {
            UserProfile()
        }
    }

    fun incrementWaterIntake(): UserProfile {
        val profile = getProfile()
        val today = getCurrentDate()

        val updatedProfile = if (profile.lastResetDate != today) {
            // New day, reset counter
            profile.copy(
                currentWaterIntake = 1,
                lastResetDate = today
            )
        } else {
            profile.copy(
                currentWaterIntake = profile.currentWaterIntake + 1
            )
        }

        saveProfile(updatedProfile)
        return updatedProfile
    }

    fun resetWaterIntake(): UserProfile {
        val profile = getProfile()
        val updatedProfile = profile.copy(
            currentWaterIntake = 0,
            lastResetDate = getCurrentDate()
        )
        saveProfile(updatedProfile)
        return updatedProfile
    }

    fun updateWaterGoal(goal: Int): UserProfile {
        val profile = getProfile()
        val updatedProfile = profile.copy(dailyWaterGoal = goal)
        saveProfile(updatedProfile)
        return updatedProfile
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}