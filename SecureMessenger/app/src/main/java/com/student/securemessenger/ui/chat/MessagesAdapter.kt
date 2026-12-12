package com.student.securemessenger.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.student.securemessenger.data.model.Message
import com.student.securemessenger.databinding.ItemMessageReceivedBinding
import com.student.securemessenger.databinding.ItemMessageSentBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessagesAdapter(
    private val currentUserId: String
) : ListAdapter<Pair<Message, String>, RecyclerView.ViewHolder>(MessageDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }

    override fun getItemViewType(position: Int): Int {
        val message = getItem(position).first
        return if (message.senderId == currentUserId) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_SENT -> {
                val binding = ItemMessageSentBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                SentMessageViewHolder(binding)
            }
            else -> {
                val binding = ItemMessageReceivedBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                ReceivedMessageViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val (message, decryptedContent) = getItem(position)

        when (holder) {
            is SentMessageViewHolder -> holder.bind(message, decryptedContent)
            is ReceivedMessageViewHolder -> holder.bind(message, decryptedContent)
        }
    }

    inner class SentMessageViewHolder(
        private val binding: ItemMessageSentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message, decryptedContent: String) {
            binding.tvMessage.text = decryptedContent
            binding.tvTimestamp.text = formatTime(message.timestamp)
        }
    }

    inner class ReceivedMessageViewHolder(
        private val binding: ItemMessageReceivedBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message, decryptedContent: String) {
            binding.tvSenderName.text = message.senderName
            binding.tvMessage.text = decryptedContent
            binding.tvTimestamp.text = formatTime(message.timestamp)
        }
    }

    private fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    class MessageDiffCallback : DiffUtil.ItemCallback<Pair<Message, String>>() {
        override fun areItemsTheSame(
            oldItem: Pair<Message, String>,
            newItem: Pair<Message, String>
        ): Boolean {
            return oldItem.first.messageId == newItem.first.messageId
        }

        override fun areContentsTheSame(
            oldItem: Pair<Message, String>,
            newItem: Pair<Message, String>
        ): Boolean {
            return oldItem == newItem
        }
    }
}