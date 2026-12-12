package com.student.securemessenger.ui.chat

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.student.securemessenger.core.utils.Constants
import com.student.securemessenger.data.local.SecureStorage
import com.student.securemessenger.data.remote.AuthHelper
import com.student.securemessenger.data.remote.ChatService
import com.student.securemessenger.databinding.ActivityChatBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var messagesAdapter: MessagesAdapter

    private var chatId: String = ""
    private var otherUserName: String = ""
    private var currentUserId: String = ""
    private var currentUserName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        chatId = intent.getStringExtra(Constants.EXTRA_CHAT_ID) ?: ""
        otherUserName = intent.getStringExtra(Constants.EXTRA_USER_NAME) ?: "Chat"

        currentUserId = AuthHelper.getCurrentUserId() ?: ""
        currentUserName = SecureStorage.getUserName().ifEmpty { "Me" }

        setupToolbar()
        setupRecyclerView()
        setupSendButton()
        loadMessages()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = otherUserName
            subtitle = "🔒 Encrypted"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        messagesAdapter = MessagesAdapter(currentUserId)

        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity).apply {
                stackFromEnd = true
            }
            adapter = messagesAdapter
        }
    }

    private fun setupSendButton() {
        binding.btnSend.setOnClickListener {
            val messageText = binding.etMessage.text.toString().trim()

            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
            }
        }
    }

    private fun loadMessages() {
        showLoading(true)

        lifecycleScope.launch {
            ChatService.listenToMessages(chatId).collectLatest { messagesWithDecrypted ->
                showLoading(false)

                messagesAdapter.submitList(messagesWithDecrypted)

                if (messagesWithDecrypted.isNotEmpty()) {
                    binding.rvMessages.scrollToPosition(messagesWithDecrypted.size - 1)
                }
            }
        }
    }

    private fun sendMessage(plainText: String) {
        binding.etMessage.text?.clear()

        lifecycleScope.launch {
            val result = ChatService.sendMessage(
                chatId = chatId,
                senderId = currentUserId,
                senderName = currentUserName,
                plainTextContent = plainText
            )

            result.onFailure { exception ->
                Toast.makeText(
                    this@ChatActivity,
                    "❌ Failed to send: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
                binding.etMessage.setText(plainText)
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
        ChatService.removeAllListeners()
    }
}