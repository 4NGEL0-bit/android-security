package com.student.securemessenger.data.model

/**
 * 💬 Message - Data class for chat messages
 *
 * IMPORTANT: The 'content' field stores ENCRYPTED text!
 * Plain text is NEVER stored in Firebase.
 *
 * Stored in Firebase Firestore under "chats/{chatId}/messages" collection.
 */
data class Message(
    val messageId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val content: String = "",           // ⚠️ ENCRYPTED CONTENT
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val messageType: String = TYPE_TEXT
) {

    companion object {
        const val TYPE_TEXT = "text"
        const val TYPE_IMAGE = "image"
        const val TYPE_FILE = "file"

        /**
         * Create Message from Firebase document
         */
        fun fromMap(map: Map<String, Any>, messageId: String): Message {
            return Message(
                messageId = messageId,
                senderId = map["senderId"] as? String ?: "",
                senderName = map["senderName"] as? String ?: "",
                content = map["content"] as? String ?: "",
                timestamp = map["timestamp"] as? Long ?: System.currentTimeMillis(),
                isRead = map["isRead"] as? Boolean ?: false,
                messageType = map["messageType"] as? String ?: TYPE_TEXT
            )
        }
    }

    /**
     * Convert to Map for Firebase
     */
    fun toMap(): Map<String, Any> {
        return mapOf(
            "senderId" to senderId,
            "senderName" to senderName,
            "content" to content,           // Already encrypted before calling this!
            "timestamp" to timestamp,
            "isRead" to isRead,
            "messageType" to messageType
        )
    }
}

/**
 * 🗨️ Chat - Represents a chat room/conversation
 */
data class Chat(
    val chatId: String = "",
    val participants: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",       // ⚠️ ENCRYPTED
    val lastMessageTime: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
) {

    /**
     * Convert to Map for Firebase
     */
    fun toMap(): Map<String, Any> {
        return mapOf(
            "chatId" to chatId,
            "participants" to participants,
            "participantNames" to participantNames,
            "lastMessage" to lastMessage,
            "lastMessageTime" to lastMessageTime,
            "createdAt" to createdAt
        )
    }

    companion object {
        /**
         * Create Chat from Firebase document
         */
        fun fromMap(map: Map<String, Any>, chatId: String): Chat {
            @Suppress("UNCHECKED_CAST")
            return Chat(
                chatId = chatId,
                participants = map["participants"] as? List<String> ?: emptyList(),
                participantNames = map["participantNames"] as? Map<String, String> ?: emptyMap(),
                lastMessage = map["lastMessage"] as? String ?: "",
                lastMessageTime = map["lastMessageTime"] as? Long ?: System.currentTimeMillis(),
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis()
            )
        }
    }
}