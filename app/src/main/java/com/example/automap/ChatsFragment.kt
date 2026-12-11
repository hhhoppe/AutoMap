package com.example.automap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController

class ChatsFragment : Fragment() {

    private val viewModel: ChatsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val chats = viewModel.getChats()
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvChats)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        recyclerView.adapter = ChatAdapter(chats) { selectedChat ->
            val bundle = Bundle().apply {
                putString("chatName", selectedChat.userName)
                putString("chatId", selectedChat.id)
            }
            findNavController().navigate(R.id.chatDetailFragment, bundle)
        }
    }
}