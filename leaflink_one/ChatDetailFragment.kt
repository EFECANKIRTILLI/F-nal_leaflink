package msku.ceng.madlab.leaflink_one

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ChatDetailFragment : Fragment(R.layout.fragment_chat_detail) {

    private val myEmail by lazy {
        FirebaseAuth.getInstance().currentUser?.email?.replace(".", "_") ?: "anonymous"
    }
    private var receiverEmail: String = ""
    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<Message>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Verileri Al ve Hazırla
        val receiverName = arguments?.getString("receiverName") ?: "User"
        val receiverEmailRaw = arguments?.getString("receiverEmail") ?: ""
        receiverEmail = receiverEmailRaw.replace(".", "_")
        val chatID = if (myEmail < receiverEmail) "${myEmail}_${receiverEmail}" else "${receiverEmail}_${myEmail}"

        // 2. XML Elemanlarını Bağla
        val tvHeader = view.findViewById<TextView>(R.id.tv_chat_name)
        tvHeader?.text = "Chatting with $receiverName"
        val etMessage = view.findViewById<EditText>(R.id.et_chat_message)
        val btnSend = view.findViewById<ImageView>(R.id.btn_send_message)

        // 3. RecyclerView ve Adapter Kurulumu
        val rvMessages = view.findViewById<RecyclerView>(R.id.rv_chat_messages)
        chatAdapter = ChatAdapter(messageList, myEmail)
        rvMessages.layoutManager = LinearLayoutManager(requireContext())
        rvMessages.adapter = chatAdapter

        // 4. FIREBASE'DEN MESAJLARI ANLIK DİNLE (Gelen Mesajlar Buraya Düşer)
        val chatRef = FirebaseDatabase.getInstance().getReference("Chats").child(chatID)
        chatRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messageList.clear()
                for (data in snapshot.children) {
                    val msg = data.getValue(Message::class.java)
                    msg?.let { messageList.add(it) }
                }
                chatAdapter.notifyDataSetChanged()

                // Mesaj gelince listeyi en alta kaydır
                if (messageList.isNotEmpty()) {
                    rvMessages.scrollToPosition(messageList.size - 1)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Hata: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })

        // 5. MESAJ GÖNDERME BUTONU
        btnSend?.setOnClickListener {
            val msgText = etMessage?.text.toString().trim()

            if (msgText.isNotEmpty()) {
                val messageId = chatRef.push().key ?: return@setOnClickListener
                val messageData = Message(myEmail, receiverEmail, msgText, System.currentTimeMillis())

                chatRef.child(messageId).setValue(messageData).addOnSuccessListener {
                    etMessage?.text?.clear()
                }

                // Sohbet Listesi (4. Buton) için kayıt oluştur
                val userChatRef = FirebaseDatabase.getInstance().getReference("UserChats")
                userChatRef.child(myEmail).child(receiverEmail).setValue(true)
                userChatRef.child(receiverEmail).child(myEmail).setValue(true)

            } else {
                Toast.makeText(requireContext(), "Lütfen bir mesaj yazın!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}