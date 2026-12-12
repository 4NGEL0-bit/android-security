package com.student.securemessenger.core.utils

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import java.io.File

/**
 * 🔍 RootDetector - Device Integrity Check
 *
 * Security Requirement D: Root Detection
 *
 * Checks if the device is rooted, which could compromise security.
 * A rooted device can:
 * - Access app's private data
 * - Bypass security controls
 * - Install malicious modules
 */
object RootDetector {

    private const val TAG = "RootDetector"

    /**
     * Main function: Check if device is rooted
     *
     * @return true if root detected, false if device appears clean
     */
    fun isDeviceRooted(context: Context): Boolean {
        Log.d(TAG, "🔍 Checking device root status...")

        val checks = listOf(
            checkRootBinaries(),
            checkRootPackages(context),
            checkSuExists(),
            checkBuildTags(),
            checkRWPaths()
        )

        val isRooted = checks.any { it }

        if (isRooted) {
            Log.w(TAG, "⚠️ ROOT DETECTED!")
        } else {
            Log.d(TAG, "✅ Device appears clean")
        }

        return isRooted
    }

    /**
     * Check 1: Look for common root binaries
     */
    private fun checkRootBinaries(): Boolean {
        for (path in Constants.ROOT_PATHS) {
            if (File(path).exists()) {
                Log.w(TAG, "⚠️ Found root binary: $path")
                return true
            }
        }
        return false
    }

    /**
     * Check 2: Look for root management apps
     */
    private fun checkRootPackages(context: Context): Boolean {
        val pm = context.packageManager

        for (packageName in Constants.ROOT_PACKAGES) {
            try {
                pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
                Log.w(TAG, "⚠️ Found root package: $packageName")
                return true
            } catch (e: PackageManager.NameNotFoundException) {
                // Package not found - good!
            }
        }
        return false
    }

    /**
     * Check 3: Try to run 'su' command
     */
    private fun checkSuExists(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val result = process.inputStream.bufferedReader().readText()
            val found = result.isNotEmpty()
            if (found) {
                Log.w(TAG, "⚠️ 'su' command found")
            }
            found
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Check 4: Check build tags for test-keys
     */
    private fun checkBuildTags(): Boolean {
        val buildTags = android.os.Build.TAGS
        val isTestKeys = buildTags != null && buildTags.contains("test-keys")
        if (isTestKeys) {
            Log.w(TAG, "⚠️ Build tags indicate test-keys")
        }
        return isTestKeys
    }

    /**
     * Check 5: Check if system paths are writable (shouldn't be on normal devices)
     */
    private fun checkRWPaths(): Boolean {
        val pathsToCheck = arrayOf(
            "/system",
            "/system/bin",
            "/system/sbin",
            "/system/xbin",
            "/vendor/bin",
            "/sbin"
        )

        for (path in pathsToCheck) {
            val file = File(path)
            if (file.exists() && file.canWrite()) {
                Log.w(TAG, "⚠️ Path is writable: $path")
                return true
            }
        }
        return false
    }

    /**
     * Get detailed root status for display
     */
    fun getRootStatusDetails(context: Context): RootStatus {
        val reasons = mutableListOf<String>()

        if (checkRootBinaries()) reasons.add("Root binaries found")
        if (checkRootPackages(context)) reasons.add("Root apps installed")
        if (checkSuExists()) reasons.add("SU command available")
        if (checkBuildTags()) reasons.add("Test-keys build")
        if (checkRWPaths()) reasons.add("System paths writable")

        return RootStatus(
            isRooted = reasons.isNotEmpty(),
            reasons = reasons
        )
    }

    /**
     * Data class for detailed root status
     */
    data class RootStatus(
        val isRooted: Boolean,
        val reasons: List<String>
    )
}