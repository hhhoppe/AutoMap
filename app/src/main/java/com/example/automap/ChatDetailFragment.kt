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
import com.example.automap.data.model.Message
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatDetailFragment : Fragment() {

    private lateinit var messageAdapter: MessageAdapter
    private val messagesList = mutableListOf<Message>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val chatName = arguments?.getString("chatName") ?: "Чат"
        view.findViewById<TextView>(R.id.tvChatTitle).text = chatName

        val rvMessages = view.findViewById<RecyclerView>(R.id.rvMessages)
        val etMessage = view.findViewById<EditText>(R.id.etMessage)
        val btnSend = view.findViewById<MaterialButton>(R.id.btnSend)

        messagesList.add(Message("1", "Привет! Как дела?", "12:00", false))
        messagesList.add(Message("2", "Привет! Отлично, готовлюсь к сходке", "12:02", true))
        messagesList.add(Message("3", "Круто, во сколько собираемся?", "12:03", false))

        messageAdapter = MessageAdapter(messagesList)
        rvMessages.layoutManager = LinearLayoutManager(requireContext())
        rvMessages.adapter = messageAdapter

        rvMessages.scrollToPosition(messagesList.size - 1)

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

                messageAdapter.addMessage(newMessage)
                etMessage.text.clear()

                rvMessages.scrollToPosition(messageAdapter.itemCount - 1)
            }
        }
    }
}