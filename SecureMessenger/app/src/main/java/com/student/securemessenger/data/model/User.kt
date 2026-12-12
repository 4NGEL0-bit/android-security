package com.student.securemessenger.data.model

/**
 * 👤 User - Data class for user information
 *
 * Represents a user in the chat system.
 * Stored in Firebase Firestore under "users" collection.
 */
data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val lastSeen: Long = System.currentTimeMillis(),
    val isOnline: Boolean = false
) {

    /**
     * Convert to Map for Firebase
     */
    fun toMap(): Map<String, Any> {
        return mapOf(
            "uid" to uid,
            "email" to email,
            "displayName" to displayName,
            "avatarUrl" to avatarUrl,
            "createdAt" to createdAt,
            "lastSeen" to lastSeen,
            "isOnline" to isOnline
        )
    }

    companion object {
        /**
         * Create User from Firebase document
         */
        fun fromMap(map: Map<String, Any>): User {
            return User(
                uid = map["uid"] as? String ?: "",
                email = map["email"] as? String ?: "",
                displayName = map["displayName"] as? String ?: "",
                avatarUrl = map["avatarUrl"] as? String ?: "",
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
                lastSeen = map["lastSeen"] as? Long ?: System.currentTimeMillis(),
                isOnline = map["isOnline"] as? Boolean ?: false
            )
        }
    }
}