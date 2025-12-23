package msku.ceng.madlab.leaflink_one

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class MarketFragment : Fragment(R.layout.fragment_market) {

    private lateinit var adapter: MarketAdapter
    private val marketList = mutableListOf<Post>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. RecyclerView Tanımlama
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_market_list)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // 2. Adapter'ı Kurma (Tıklama mantığıyla birlikte)
        adapter = MarketAdapter(marketList) { clickedPost ->
            // Bir ilana tıklandığında ChatDetailFragment'a git
            val chatDetail = ChatDetailFragment()
            val bundle = Bundle()

            // Post modelindeki userName (email) bilgisini gönderiyoruz
            bundle.putString("receiverEmail", clickedPost.userName)
            bundle.putString("receiverName", clickedPost.userName?.split("@")?.get(0) ?: "User")

            chatDetail.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.main_container, chatDetail)
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = adapter

        // 3. Firebase'den Gerçek Verileri Dinleme
        val database = FirebaseDatabase.getInstance().getReference("market_items")
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                marketList.clear()
                for (data in snapshot.children) {
                    val item = data.getValue(Post::class.java)
                    if (item != null) {
                        marketList.add(item)
                    }
                }
                adapter.notifyDataSetChanged() // Listeyi güncelle
            }

            override fun onCancelled(error: DatabaseError) {
                // Hata durumunda burası çalışır
            }
        })
    }
}