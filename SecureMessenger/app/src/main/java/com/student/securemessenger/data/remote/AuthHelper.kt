package com.student.securemessenger.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.student.securemessenger.core.utils.Constants
import com.student.securemessenger.data.local.SecureStorage
import com.student.securemessenger.data.model.User
import kotlinx.coroutines.tasks.await

/**
 * 🔐 AuthHelper - Firebase Authentication Manager
 *
 * Handles user signup, login, and logout.
 * Also manages user profile in Firestore.
 */
object AuthHelper {

    private const val TAG = "AuthHelper"

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    /**
     * Get current Firebase user
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    /**
     * Check if user is authenticated
     */
    fun isAuthenticated(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Sign up with email and password
     *
     * @return Result with User on success, Exception on failure
     */
    suspend fun signUp(email: String, password: String, displayName: String): Result<User> {
        return try {
            Log.d(TAG, "📝 Signing up user: $email")

            // Create user in Firebase Auth
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Failed to create user"))

            // Create user profile
            val user = User(
                uid = firebaseUser.uid,
                email = email,
                displayName = displayName,
                createdAt = System.currentTimeMillis(),
                lastSeen = System.currentTimeMillis(),
                isOnline = true
            )

            // Save to Firestore
            firestore.collection(Constants.COLLECTION_USERS)
                .document(firebaseUser.uid)
                .set(user.toMap())
                .await()

            // Save to local secure storage
            SecureStorage.saveUserEmail(email)
            SecureStorage.saveUserName(displayName)
            SecureStorage.setLoggedIn(true)

            Log.d(TAG, "✅ User signed up successfully: ${user.uid}")
            Result.success(user)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Sign up failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Login with email and password
     *
     * @return Result with User on success, Exception on failure
     */
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            Log.d(TAG, "🔑 Logging in user: $email")

            // Sign in with Firebase Auth
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Failed to login"))

            // Get user profile from Firestore
            val document = firestore.collection(Constants.COLLECTION_USERS)
                .document(firebaseUser.uid)
                .get()
                .await()

            val user = if (document.exists()) {
                User.fromMap(document.data ?: emptyMap())
            } else {
                // Create profile if doesn't exist (shouldn't happen normally)
                User(
                    uid = firebaseUser.uid,
                    email = email,
                    displayName = email.substringBefore("@")
                )
            }

            // Update online status
            updateOnlineStatus(true)

            // Save to local secure storage
            SecureStorage.saveUserEmail(user.email)
            SecureStorage.saveUserName(user.displayName)
            SecureStorage.setLoggedIn(true)

            Log.d(TAG, "✅ User logged in successfully: ${user.uid}")
            Result.success(user)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Login failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Logout current user
     */
    suspend fun logout() {
        try {
            Log.d(TAG, "🚪 Logging out user")

            // Update online status before logout
            updateOnlineStatus(false)

            // Sign out from Firebase
            auth.signOut()

            // Clear local storage
            SecureStorage.clearAll()

            Log.d(TAG, "✅ User logged out successfully")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Logout error: ${e.message}")
        }
    }

    /**
     * Update user's online status
     */
    suspend fun updateOnlineStatus(isOnline: Boolean) {
        try {
            val userId = getCurrentUserId() ?: return

            firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .update(
                    mapOf(
                        "isOnline" to isOnline,
                        "lastSeen" to System.currentTimeMillis()
                    )
                )
                .await()

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to update online status: ${e.message}")
        }
    }

    /**
     * Update user profile
     */
    suspend fun updateProfile(displayName: String, avatarUrl: String = ""): Result<Unit> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.failure(Exception("User not authenticated"))

            val updates = mutableMapOf<String, Any>(
                "displayName" to displayName,
                "lastSeen" to System.currentTimeMillis()
            )

            if (avatarUrl.isNotEmpty()) {
                updates["avatarUrl"] = avatarUrl
            }

            firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .update(updates)
                .await()

            // Update local storage
            SecureStorage.saveUserName(displayName)
            if (avatarUrl.isNotEmpty()) {
                SecureStorage.saveUserAvatar(avatarUrl)
            }

            Log.d(TAG, "✅ Profile updated successfully")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to update profile: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Get user by ID
     */
    suspend fun getUserById(userId: String): Result<User> {
        return try {
            val document = firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .get()
                .await()

            if (document.exists()) {
                val user = User.fromMap(document.data ?: emptyMap())
                Result.success(user)
            } else {
                Result.failure(Exception("User not found"))
            }

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get user: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Get all users (for starting new chats)
     */
    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            val currentUserId = getCurrentUserId() ?: ""

            val snapshot = firestore.collection(Constants.COLLECTION_USERS)
                .get()
                .await()

            val users = snapshot.documents
                .filter { it.id != currentUserId }  // Exclude current user
                .mapNotNull { doc ->
                    doc.data?.let { User.fromMap(it) }
                }

            Log.d(TAG, "✅ Fetched ${users.size} users")
            Result.success(users)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get users: ${e.message}")
            Result.failure(e)
        }
    }
}