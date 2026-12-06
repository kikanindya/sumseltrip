package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.switchmaterial.SwitchMaterial

class ProfilActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profil)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Tombol kembali di header
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // Navigasi ke Informasi Pribadi
        findViewById<LinearLayout>(R.id.itemInformasiPribadi)?.setOnClickListener {
            startActivity(Intent(this, InformasiPribadiActivity::class.java))
        }

        // Mode Gelap Switch
        val switchDarkMode = findViewById<SwitchMaterial>(R.id.switchDarkMode)
        val prefs = getSharedPreferences("settings_prefs", MODE_PRIVATE)
        val isDark = prefs.getBoolean("dark_mode", false)
        switchDarkMode?.isChecked = isDark

        switchDarkMode?.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        // Notifikasi & Privasi serta Pusat Bantuan tidak diarahkan ke mana-mana
        findViewById<LinearLayout>(R.id.itemNotifikasiPrivasi)?.setOnClickListener(null)
        findViewById<LinearLayout>(R.id.itemPusatBantuan)?.setOnClickListener(null)

        // Keluar Akun mengarahkan ke halaman login awal (MainActivity)
        findViewById<AppCompatButton>(R.id.btnKeluarAkun)?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        setupGlobalNavigation(R.id.nav_profil)
    }
}
