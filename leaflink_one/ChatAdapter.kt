package msku.ceng.madlab.leaflink_one

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messageList: List<Message>, private val myEmail: String) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val messageText: TextView = view.findViewById(R.id.tv_message_text)
        val layout: LinearLayout = view as LinearLayout
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messageList[position]
        holder.messageText.text = message.messageText

        // Eğer mesajı ben attıysam sağa yasla, karşı taraf attıysa sola yasla
        if (message.senderId == myEmail) {
            holder.layout.gravity = Gravity.END
            holder.messageText.setBackgroundResource(android.R.drawable.edit_text)
        } else {
            holder.layout.gravity = Gravity.START
            holder.messageText.setBackgroundResource(android.R.drawable.btn_default)
        }
    }

    override fun getItemCount() = messageList.size
}