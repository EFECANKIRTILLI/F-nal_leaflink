package msku.ceng.madlab.leaflink_one

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ChatFragment : Fragment(R.layout.fragment_chat) {

    private lateinit var adapter: UserChatAdapter // Birazdan oluşturacağız
    private val chatList = mutableListOf<String>() // Konuştuğumuz kişilerin mailleri
    private val myEmail by lazy { FirebaseAuth.getInstance().currentUser?.email?.replace(".", "_") ?: "" }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_chat_list)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = UserChatAdapter(chatList) { clickedUserEmail ->
            // Listeden birine tıklayınca onunla olan mesaj ekranını aç
            val fragment = ChatDetailFragment()
            val bundle = Bundle()
            bundle.putString("receiverEmail", clickedUserEmail.replace("_", "."))
            bundle.putString("receiverName", clickedUserEmail.split("_")[0])
            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.main_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = adapter

        // Firebase'den kimlerle mesajlaştığımı çekiyorum
        val ref = FirebaseDatabase.getInstance().getReference("UserChats").child(myEmail)
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                chatList.clear()
                for (data in snapshot.children) {
                    data.key?.let { chatList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}