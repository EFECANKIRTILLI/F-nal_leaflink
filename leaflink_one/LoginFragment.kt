package msku.ceng.madlab.leaflink_one

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment(R.layout.fragment_login) {
    private lateinit var auth: FirebaseAuth

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()

        val emailEt = view.findViewById<EditText>(R.id.et_login_email)
        val passwordEt = view.findViewById<EditText>(R.id.et_login_password)
        val loginBtn = view.findViewById<Button>(R.id.btn_login)
        val registerTv = view.findViewById<TextView>(R.id.tv_go_to_register)

        loginBtn.setOnClickListener {
            val email = emailEt.text.toString()
            val pass = passwordEt.text.toString()

            if (email.isNotEmpty() && pass.isNotEmpty()) {
                auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // 1. GÜNCELLEME: Alt menüyü (Bottom Navigation) tekrar görünür yapıyoruz
                        activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE

                        // 2. GÜNCELLEME: Giriş başarılı olunca HomeFragment'a yönlendiriyoruz
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.main_container, HomeFragment())
                            .commit()

                        Toast.makeText(context, "Hoş geldiniz!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Hata: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Lütfen alanları doldurun", Toast.LENGTH_SHORT).show()
            }
        }

        registerTv.setOnClickListener {
            // Register ekranına yönlendir
            parentFragmentManager.beginTransaction()
                .replace(R.id.main_container, RegisterFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}