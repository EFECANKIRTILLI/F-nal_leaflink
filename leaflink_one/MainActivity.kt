package msku.ceng.madlab.leaflink_one

import android.os.Bundle
import android.view.View // Görünürlük ayarı için gerekli
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        val auth = FirebaseAuth.getInstance()

        // UYGULAMA İLK AÇILDIĞINDA
        if (savedInstanceState == null) {
            if (auth.currentUser == null) {
                // Giriş yapılmamış: Menüyü gizle ve Login'e gönder
                bottomNav.visibility = View.GONE
                loadFragment(LoginFragment())
            } else {
                // Giriş yapılmış: Menüyü göster ve Home'a gönder
                bottomNav.visibility = View.VISIBLE
                loadFragment(HomeFragment())
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_leaf -> PlantsFragment()
                R.id.nav_add -> AddPostFragment()
                R.id.nav_chat -> ChatFragment()
                R.id.nav_market -> MarketFragment()
                else -> HomeFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_container, fragment)
            .commit()
    }
}