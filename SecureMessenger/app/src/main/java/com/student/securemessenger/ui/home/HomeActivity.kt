package com.student.securemessenger.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.student.securemessenger.R
import com.student.securemessenger.core.utils.Constants
import com.student.securemessenger.data.local.SecureStorage
import com.student.securemessenger.data.model.Chat
import com.student.securemessenger.data.model.User
import com.student.securemessenger.data.remote.AuthHelper
import com.student.securemessenger.data.remote.ChatService
import com.student.securemessenger.databinding.ActivityHomeBinding
import com.student.securemessenger.ui.chat.ChatActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var chatsAdapter: ChatsAdapter
    private var currentUserId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        currentUserId = AuthHelper.getCurrentUserId() ?: ""

        setupRecyclerView()
        setupFab()
        loadChats()
    }

    private fun setupRecyclerView() {
        chatsAdapter = ChatsAdapter(currentUserId) { chat ->
            openChat(chat)
        }

        binding.rvChats.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = chatsAdapter
        }
    }

    private fun setupFab() {
        binding.fabNewChat.setOnClickListener {
            showNewChatDialog()
        }
    }

    private fun loadChats() {
        showLoading(true)

        lifecycleScope.launch {
            ChatService.listenToChats(currentUserId).collectLatest { chats ->
                showLoading(false)

                if (chats.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvChats.visibility = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvChats.visibility = View.VISIBLE
                    chatsAdapter.submitList(chats)
                }
            }
        }
    }

    private fun showNewChatDialog() {
        showLoading(true)

        lifecycleScope.launch {
            val result = AuthHelper.getAllUsers()
            showLoading(false)

            result.onSuccess { users ->
                if (users.isEmpty()) {
                    Toast.makeText(this@HomeActivity, "No other users found", Toast.LENGTH_SHORT).show()
                    return@onSuccess
                }

                val userNames = users.map { it.displayName }.toTypedArray()

                AlertDialog.Builder(this@HomeActivity)
                    .setTitle("💬 Start New Chat")
                    .setItems(userNames) { _, which ->
                        startNewChat(users[which])
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }

            result.onFailure { exception ->
                Toast.makeText(this@HomeActivity, "❌ Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startNewChat(otherUser: User) {
        showLoading(true)

        val currentUserName = SecureStorage.getUserName().ifEmpty { "Me" }

        lifecycleScope.launch {
            val result = ChatService.createChat(
                currentUserId = currentUserId,
                currentUserName = currentUserName,
                otherUserId = otherUser.uid,
                otherUserName = otherUser.displayName
            )

            showLoading(false)

            result.onSuccess { chat ->
                openChat(chat)
            }

            result.onFailure { exception ->
                Toast.makeText(this@HomeActivity, "❌ Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openChat(chat: Chat) {
        val otherUserName = chat.participantNames.entries
            .firstOrNull { it.key != currentUserId }?.value ?: "Chat"

        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra(Constants.EXTRA_CHAT_ID, chat.chatId)
            putExtra(Constants.EXTRA_USER_NAME, otherUserName)
        }
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                startActivity(Intent(this, ProfileActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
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