package com.example.sumseltrip

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlinx.coroutines.launch

class ProfilActivity : BaseActivity() {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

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

        // Notifikasi & Privasi serta Pusat Bantuan
        findViewById<LinearLayout>(R.id.itemNotifikasiPrivasi)?.setOnClickListener(null)
        findViewById<LinearLayout>(R.id.itemPusatBantuan)?.setOnClickListener(null)

        // Keluar Akun
        findViewById<AppCompatButton>(R.id.btnKeluarAkun)?.setOnClickListener {
            authRepository.logout()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        setupGlobalNavigation(R.id.nav_profil)
    }

    override fun onResume() {
        super.onResume()
        muatDataProfilLive()
    }

    private fun muatDataProfilLive() {
        val tvUsername = findViewById<TextView>(R.id.tvUsername)
        val tvRole = findViewById<TextView>(R.id.tvRole)
        val tvMemberId = findViewById<TextView>(R.id.tvMemberId)
        val ivProfilAvatar = findViewById<ImageView>(R.id.ivProfilAvatar)

        val currentUid = authRepository.getCurrentUserUid()
        if (currentUid != null) {
            lifecycleScope.launch {
                val result = userRepository.getUserProfile(currentUid)
                if (result.isSuccess) {
                    val profile = result.getOrNull()
                    if (profile != null) {
                        if (profile.nama.isNotEmpty()) {
                            tvUsername?.text = profile.nama
                        }
                        tvRole?.text = if (profile.noHp.isNotEmpty()) profile.noHp else "Umum"
                        tvMemberId?.text = "ID: ${profile.uid.take(8).uppercase()}"

                        // Tampilkan foto profil terbaru jika ada
                        if (profile.photoUrl.isNotEmpty()) {
                            try {
                                ivProfilAvatar?.setImageURI(Uri.parse(profile.photoUrl))
                                ivProfilAvatar?.imageTintList = null
                            } catch (_: Exception) {}
                        }
                    }
                }
            }
        }
    }
}
