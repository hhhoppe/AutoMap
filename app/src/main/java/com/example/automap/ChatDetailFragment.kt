package com.example.automap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automap.data.ChatManager
import com.example.automap.data.model.Message
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatDetailFragment : Fragment() {

    private lateinit var messageAdapter: MessageAdapter
    private lateinit var chatId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val chatName = arguments?.getString("chatName") ?: "Чат"
        chatId = arguments?.getString("chatId") ?: "1" // Получаем ID чата

        view.findViewById<TextView>(R.id.tvChatTitle).text = chatName

        val rvMessages = view.findViewById<RecyclerView>(R.id.rvMessages)
        val etMessage = view.findViewById<EditText>(R.id.etMessage)
        val btnSend = view.findViewById<MaterialButton>(R.id.btnSend)

        val messagesList = ChatManager.getMessages(chatId)

        messageAdapter = MessageAdapter(messagesList)
        rvMessages.layoutManager = LinearLayoutManager(requireContext())
        rvMessages.adapter = messageAdapter

        if (messagesList.isNotEmpty()) {
            rvMessages.scrollToPosition(messagesList.size - 1)
        }

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                val newMessage = Message(
                    id = System.currentTimeMillis().toString(),
                    text = text,
                    time = currentTime,
                    isMine = true
                )

                ChatManager.addMessage(chatId, newMessage)

                messageAdapter.addMessage(newMessage)

                etMessage.text.clear()
                rvMessages.scrollToPosition(messageAdapter.itemCount - 1)
            }
        }

    }
}