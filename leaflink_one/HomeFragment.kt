package msku.ceng.madlab.leaflink_one

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var adapter: PostAdapter
    private val postList = mutableListOf<Post>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. RecyclerView Ayarları
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_home_posts)
        recyclerView.layoutManager = LinearLayoutManager(context)

        adapter = PostAdapter(postList)
        recyclerView.adapter = adapter

        // 2. Firebase'den Verileri Dinleme
        val database = FirebaseDatabase.getInstance().getReference("home_posts")

        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                postList.clear()
                for (postSnapshot in snapshot.children) {
                    // Firebase'deki veriyi Post modeline dönüştür
                    val post = postSnapshot.getValue(Post::class.java)
                    if (post != null) {
                        postList.add(post)
                    }
                }
                postList.reverse() // En yeni postu en üstte göstermek için
                adapter.notifyDataSetChanged() // Adapter'a verinin değiştiğini haber ver
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Veri yüklenemedi: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })

        // 3. Mevcut Logout Butonu Mantığın
        val logoutBtn = view.findViewById<Button>(R.id.btn_logout)
        logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            parentFragmentManager.beginTransaction()
                .replace(R.id.main_container, LoginFragment())
                .commit()
        }
    }
}