package msku.ceng.madlab.leaflink_one

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import java.util.*

class PlantsFragment : Fragment(R.layout.fragment_plants) {

    // 1. ADIM: Galeriden resim seçmek için motoru hazırla
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            // Bir resim seçildiğinde ekranda kısa bir bilgi verelim
            Toast.makeText(requireContext(), "Plant photo selected!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 2. ADIM: XML'deki butonları bul
        val btnAddPlant = view.findViewById<Button>(R.id.btn_add_plant)
        val btnSetReminder = view.findViewById<Button>(R.id.btn_set_reminder)

        // 3. ADIM: "Add Plants" butonuna tıklandığında GALERİ'yi aç
        btnAddPlant?.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // 4. ADIM: "Set Reminder" butonuna tıklandığında SAAT SEÇİCİ'yi aç
        btnSetReminder?.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePicker = TimePickerDialog(requireContext(), { _, selectedHour, selectedMinute ->
                // Saat seçildiğinde mesaj göster
                Toast.makeText(requireContext(), "Reminder set for $selectedHour:$selectedMinute!", Toast.LENGTH_LONG).show()
            }, hour, minute, true)

            timePicker.show()
        }
    }
}