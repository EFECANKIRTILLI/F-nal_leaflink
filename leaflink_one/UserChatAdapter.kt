package msku.ceng.madlab.leaflink_one

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UserChatAdapter(
    private val userList: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<UserChatAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val userName: TextView = view.findViewById(android.R.id.text1) // Basit Android listesi kullanıyoruz
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val email = userList[position]
        holder.userName.text = email.replace("_", ".")
        holder.itemView.setOnClickListener { onClick(email) }
    }

    override fun getItemCount() = userList.size
}