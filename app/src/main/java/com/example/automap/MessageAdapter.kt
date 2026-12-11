package com.example.automap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import com.example.automap.data.model.Message

class MessageAdapter(private val messages: MutableList<Message>) : RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    class MessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.tvMessageText)
        val time: TextView = view.findViewById(R.id.tvMessageTime)
        val container: ConstraintLayout = view as ConstraintLayout
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        holder.text.text = message.text
        holder.time.text = message.time

        val constraintSet = ConstraintSet()
        constraintSet.clone(holder.container)

        if (message.isMine) {
            holder.text.setBackgroundColor(android.graphics.Color.parseColor("#DCF8C6"))
            constraintSet.connect(holder.text.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
            constraintSet.connect(holder.time.id, ConstraintSet.END, holder.text.id, ConstraintSet.END)
        } else {
            holder.text.setBackgroundColor(android.graphics.Color.WHITE)
            constraintSet.connect(holder.text.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            constraintSet.connect(holder.time.id, ConstraintSet.START, holder.text.id, ConstraintSet.START)
        }

        constraintSet.applyTo(holder.container)
    }

    override fun getItemCount() = messages.size

    fun addMessage(message: Message) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}