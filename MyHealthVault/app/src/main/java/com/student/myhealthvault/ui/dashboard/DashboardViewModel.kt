package com.student.healthvault.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.student.healthvault.data.model.UserProfile
import com.student.healthvault.data.prefs.UserProfileManager

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val profileManager = UserProfileManager(application)

    private val _userProfile = MutableLiveData<UserProfile>()
    val userProfile: LiveData<UserProfile> = _userProfile

    private val _isDataVisible = MutableLiveData<Boolean>(false)
    val isDataVisible: LiveData<Boolean> = _isDataVisible

    init {
        loadProfile()
    }

    fun loadProfile() {
        _userProfile.value = profileManager.getProfile()
    }

    fun incrementWater() {
        _userProfile.value = profileManager.incrementWaterIntake()
    }

    fun resetWater() {
        _userProfile.value = profileManager.resetWaterIntake()
    }

    fun toggleDataVisibility() {
        _isDataVisible.value = !(_isDataVisible.value ?: false)
    }

    fun getWaterProgress(): Int {
        val profile = _userProfile.value ?: return 0
        return if (profile.dailyWaterGoal > 0) {
            ((profile.currentWaterIntake.toFloat() / profile.dailyWaterGoal) * 100).toInt()
                .coerceAtMost(100)
        } else {
            0
        }
    }
}