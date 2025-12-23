package msku.ceng.madlab.leaflink_one

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private lateinit var auth: FirebaseAuth

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()

        val emailEt = view.findViewById<EditText>(R.id.et_reg_email) // Buradaki ID'lerin XML ile aynı olduğuna emin ol
        val passwordEt = view.findViewById<EditText>(R.id.et_reg_password)
        val registerBtn = view.findViewById<Button>(R.id.btn_register)

        registerBtn.setOnClickListener {
            val email = emailEt.text.toString()
            val pass = passwordEt.text.toString()

            if (email.isNotEmpty() && pass.length >= 6) {
                auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(context, "Kayıt Başarılı! Şimdi Giriş Yapın.", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.main_container, LoginFragment())
                            .commit()
                    } else {
                        Toast.makeText(context, "Kayıt Hatası: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Şifre en az 6 karakter olmalı!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}