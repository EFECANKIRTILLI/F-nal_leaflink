package msku.ceng.madlab.leaflink_one

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage // Storage kütüphanesini ekledik

class AddPostFragment : Fragment(R.layout.fragment_add_post) {

    private var imageUri: Uri? = null // Seçilen resmin yolunu burada tutacağız

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageUri = it // Seçilen resmi değişkene ata
            view?.findViewById<ImageView>(R.id.img_post_preview)?.setImageURI(it)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnCancel = view.findViewById<TextView>(R.id.btn_cancel)
        val btnShare = view.findViewById<TextView>(R.id.btn_share)
        val imgPreview = view.findViewById<ImageView>(R.id.img_post_preview)
        val etPlantName = view.findViewById<EditText>(R.id.et_plant_name)
        val etDescription = view.findViewById<EditText>(R.id.et_post_description)

        imgPreview?.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnCancel?.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.main_container, HomeFragment())
                .commit()
        }

        btnShare?.setOnClickListener {
            val name = etPlantName?.text.toString().trim()
            val desc = etDescription?.text.toString().trim()

            if (name.isNotEmpty() && desc.isNotEmpty()) {
                showSelectionDialog(name, desc)
            } else {
                Toast.makeText(requireContext(), "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showSelectionDialog(name: String, desc: String) {
        val options = arrayOf("Home (Feed/Help)", "Market (Swap/Sale)")
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Nerede paylaşmak istersiniz?")

        builder.setItems(options) { _, which ->
            val targetNode = if (which == 0) "home_posts" else "market_items"
            val targetFragment = if (which == 0) HomeFragment() else MarketFragment()

            // Resim varsa önce yükle, yoksa direkt kaydet
            if (imageUri != null) {
                uploadImageAndSavePost(name, desc, targetNode, targetFragment)
            } else {
                saveToFirebase(name, desc, "", targetNode, targetFragment)
            }
        }
        builder.setNegativeButton("İptal", null)
        builder.show()
    }

    // 1. AŞAMA: Resmi Storage'a Yükle ve Linkini Al
    private fun uploadImageAndSavePost(name: String, desc: String, node: String, fragment: Fragment) {
        val storageRef = FirebaseStorage.getInstance().getReference("post_images/${System.currentTimeMillis()}")

        storageRef.putFile(imageUri!!).addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                // Resim linki başarıyla alındı, şimdi database'e kaydet
                saveToFirebase(name, desc, downloadUri.toString(), node, fragment)
            }
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Resim yüklenemedi!", Toast.LENGTH_SHORT).show()
        }
    }

    // 2. AŞAMA: Tüm Verileri Realtime Database'e Kaydet
    private fun saveToFirebase(name: String, desc: String, imageUrl: String, node: String, fragment: Fragment) {
        val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "Anonymous"
        val database = FirebaseDatabase.getInstance().getReference(node)
        val postId = database.push().key ?: return

        val newPost = Post(postId, name, userEmail, desc, imageUrl)

        database.child(postId).setValue(newPost).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(requireContext(), "Başarıyla paylaşıldı!", Toast.LENGTH_SHORT).show()
                parentFragmentManager.beginTransaction()
                    .replace(R.id.main_container, fragment)
                    .commit()
            }
        }
    }
}