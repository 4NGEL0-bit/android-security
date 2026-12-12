package com.student.securemessenger.data.remote

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.student.securemessenger.core.security.CryptoManager
import com.student.securemessenger.core.utils.Constants
import com.student.securemessenger.data.model.Chat
import com.student.securemessenger.data.model.Message
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * 💬 ChatService - Firebase Firestore Chat Manager
 *
 * Handles sending and receiving encrypted messages.
 *
 * 🔐 SECURITY: All messages are ENCRYPTED before sending to Firebase
 *              and DECRYPTED after receiving from Firebase.
 *
 * Security Requirement A: Client-Side Encryption
 */
object ChatService {

    private const val TAG = "ChatService"

    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    // Store active listeners for cleanup
    private val activeListeners = mutableListOf<ListenerRegistration>()

    // ==================== CHAT MANAGEMENT ====================

    /**
     * Create a new chat between two users
     */
    suspend fun createChat(
        currentUserId: String,
        currentUserName: String,
        otherUserId: String,
        otherUserName: String
    ): Result<Chat> {
        return try {
            Log.d(TAG, "💬 Creating new chat between $currentUserId and $otherUserId")

            // Check if chat already exists
            val existingChat = findExistingChat(currentUserId, otherUserId)
            if (existingChat != null) {
                Log.d(TAG, "✅ Chat already exists: ${existingChat.chatId}")
                return Result.success(existingChat)
            }

            // Create new chat document
            val chatRef = firestore.collection(Constants.COLLECTION_CHATS).document()

            val chat = Chat(
                chatId = chatRef.id,
                participants = listOf(currentUserId, otherUserId),
                participantNames = mapOf(
                    currentUserId to currentUserName,
                    otherUserId to otherUserName
                ),
                lastMessage = "",
                lastMessageTime = System.currentTimeMillis(),
                createdAt = System.currentTimeMillis()
            )

            chatRef.set(chat.toMap()).await()

            Log.d(TAG, "✅ Chat created: ${chat.chatId}")
            Result.success(chat)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to create chat: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Find existing chat between two users
     */
    private suspend fun findExistingChat(userId1: String, userId2: String): Chat? {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_CHATS)
                .whereArrayContains("participants", userId1)
                .get()
                .await()

            snapshot.documents.firstOrNull { doc ->
                val participants = doc.get("participants") as? List<*>
                participants?.contains(userId2) == true
            }?.let { doc ->
                Chat.fromMap(doc.data ?: emptyMap(), doc.id)
            }

        } catch (e: Exception) {
            Log.e(TAG, "❌ Error finding chat: ${e.message}")
            null
        }
    }

    /**
     * Get all chats for a user
     */
    suspend fun getChatsForUser(userId: String): Result<List<Chat>> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_CHATS)
                .whereArrayContains("participants", userId)
                .orderBy("lastMessageTime", Query.Direction.DESCENDING)
                .get()
                .await()

            val chats = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { Chat.fromMap(it, doc.id) }
            }

            Log.d(TAG, "✅ Fetched ${chats.size} chats")
            Result.success(chats)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get chats: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Listen to chats in real-time
     */
    fun listenToChats(userId: String): Flow<List<Chat>> = callbackFlow {
        val listener = firestore.collection(Constants.COLLECTION_CHATS)
            .whereArrayContains("participants", userId)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "❌ Chat listener error: ${error.message}")
                    return@addSnapshotListener
                }

                val chats = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Chat.fromMap(it, doc.id) }
                } ?: emptyList()

                trySend(chats)
            }

        activeListeners.add(listener)

        awaitClose {
            listener.remove()
            activeListeners.remove(listener)
        }
    }

    // ==================== MESSAGE MANAGEMENT ====================

    /**
     * 🔐 Send an ENCRYPTED message
     *
     * IMPORTANT: The message is encrypted BEFORE sending to Firebase!
     */
    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        plainTextContent: String
    ): Result<Message> {
        return try {
            Log.d(TAG, "📤 Sending encrypted message...")

            // 🔐 ENCRYPT the message BEFORE sending!
            val encryptedContent = CryptoManager.encrypt(plainTextContent)
                ?: return Result.failure(Exception("Encryption failed"))

            Log.d(TAG, "🔒 Message encrypted: ${encryptedContent.take(50)}...")

            // Create message document
            val messageRef = firestore.collection(Constants.COLLECTION_CHATS)
                .document(chatId)
                .collection(Constants.COLLECTION_MESSAGES)
                .document()

            val message = Message(
                messageId = messageRef.id,
                senderId = senderId,
                senderName = senderName,
                content = encryptedContent,  // ⚠️ ENCRYPTED!
                timestamp = System.currentTimeMillis(),
                isRead = false
            )

            // Save to Firestore
            messageRef.set(message.toMap()).await()

            // Update chat's last message (also encrypted)
            firestore.collection(Constants.COLLECTION_CHATS)
                .document(chatId)
                .update(
                    mapOf(
                        "lastMessage" to encryptedContent,
                        "lastMessageTime" to message.timestamp
                    )
                )
                .await()

            Log.d(TAG, "✅ Encrypted message sent: ${message.messageId}")
            Result.success(message)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to send message: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 🔐 Get messages and DECRYPT them
     */
    suspend fun getMessages(chatId: String): Result<List<Pair<Message, String>>> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_CHATS)
                .document(chatId)
                .collection(Constants.COLLECTION_MESSAGES)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .get()
                .await()

            val messagesWithDecrypted = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { data ->
                    val message = Message.fromMap(data, doc.id)

                    // 🔓 DECRYPT the message
                    val decryptedContent = CryptoManager.decrypt(message.content)
                        ?: "[Decryption failed]"

                    Pair(message, decryptedContent)
                }
            }

            Log.d(TAG, "✅ Fetched and decrypted ${messagesWithDecrypted.size} messages")
            Result.success(messagesWithDecrypted)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get messages: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 🔐 Listen to messages in real-time (with decryption)
     */
    fun listenToMessages(chatId: String): Flow<List<Pair<Message, String>>> = callbackFlow {
        val listener = firestore.collection(Constants.COLLECTION_CHATS)
            .document(chatId)
            .collection(Constants.COLLECTION_MESSAGES)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "❌ Message listener error: ${error.message}")
                    return@addSnapshotListener
                }

                val messagesWithDecrypted = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { data ->
                        val message = Message.fromMap(data, doc.id)

                        // 🔓 DECRYPT the message
                        val decryptedContent = CryptoManager.decrypt(message.content)
                            ?: "[Decryption failed]"

                        Pair(message, decryptedContent)
                    }
                } ?: emptyList()

                trySend(messagesWithDecrypted)
            }

        activeListeners.add(listener)

        awaitClose {
            listener.remove()
            activeListeners.remove(listener)
        }
    }

    /**
     * Mark messages as read
     */
    suspend fun markMessagesAsRead(chatId: String, messageIds: List<String>) {
        try {
            val batch = firestore.batch()

            messageIds.forEach { messageId ->
                val ref = firestore.collection(Constants.COLLECTION_CHATS)
                    .document(chatId)
                    .collection(Constants.COLLECTION_MESSAGES)
                    .document(messageId)

                batch.update(ref, "isRead", true)
            }

            batch.commit().await()
            Log.d(TAG, "✅ Marked ${messageIds.size} messages as read")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to mark messages as read: ${e.message}")
        }
    }

    /**
     * Clean up all listeners
     */
    fun removeAllListeners() {
        activeListeners.forEach { it.remove() }
        activeListeners.clear()
        Log.d(TAG, "🧹 All listeners removed")
    }
}