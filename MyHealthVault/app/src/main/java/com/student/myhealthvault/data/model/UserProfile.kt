package com.student.healthvault.data.model

data class UserProfile(
    val name: String = "",
    val age: Int = 0,
    val weight: Float = 0f,
    val bloodType: String = "",
    val dailyWaterGoal: Int = 8,
    val currentWaterIntake: Int = 0,
    val lastResetDate: String = ""
)