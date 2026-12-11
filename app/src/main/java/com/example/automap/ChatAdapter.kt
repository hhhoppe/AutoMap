package com.example.automap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automap.data.model.Chat
import com.example.automap.utils.AvatarUtils

class ChatAdapter(
    private val chats: List<Chat>,
    private val onChatClick: (Chat) -> Unit) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvChatName)
        val message: TextView = view.findViewById(R.id.tvChatLastMessage)
        val time: TextView = view.findViewById(R.id.tvChatTime)
        val unread: TextView = view.findViewById(R.id.tvUnreadCount)
        val avatar: android.widget.ImageView = view.findViewById(R.id.ivChatAvatar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chat = chats[position]
        holder.name.text = chat.userName
        holder.message.text = chat.lastMessage
        holder.time.text = chat.time

        val bitmap = AvatarUtils.createAvatarBitmap(chat.userName)
        holder.avatar.setImageBitmap(bitmap)

        if (chat.unreadCount > 0) {
            holder.unread.visibility = View.VISIBLE
            holder.unread.text = chat.unreadCount.toString()
        } else {
            holder.unread.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onChatClick(chat)
        }
    }

    override fun getItemCount() = chats.size
}