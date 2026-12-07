package com.example.sumseltrip

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class InformasiPribadiActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_informasi_pribadi)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etNamaLengkap = findViewById<EditText>(R.id.etNamaLengkap)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNomorTelepon = findViewById<EditText>(R.id.etNomorTelepon)
        val btnSimpanPerubahan = findViewById<AppCompatButton>(R.id.btnSimpanPerubahan)
        val btnBatal = findViewById<AppCompatButton>(R.id.btnBatal)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvHapusAkun = findViewById<TextView>(R.id.tvHapusAkun)

        // Load data profil live dari Firestore
        val uid = authRepository.getCurrentUserUid()
        if (uid != null) {
            lifecycleScope.launch {
                val result = userRepository.getUserProfile(uid)
                if (result.isSuccess) {
                    val profile = result.getOrNull()
                    if (profile != null) {
                        etNamaLengkap?.setText(profile.nama)
                        etEmail?.setText(profile.email)
                        etNomorTelepon?.setText(profile.noHp)
                    }
                }
            }
        }

        // Simpan Perubahan ke Firestore
        btnSimpanPerubahan?.setOnClickListener {
            val namaBaru = etNamaLengkap?.text.toString().trim()
            val emailBaru = etEmail?.text.toString().trim()
            val teleponBaru = etNomorTelepon?.text.toString().trim()

            if (namaBaru.isEmpty()) {
                etNamaLengkap?.error = "Nama lengkap wajib diisi"
                etNamaLengkap?.requestFocus()
                return@setOnClickListener
            }

            if (uid != null) {
                btnSimpanPerubahan.isEnabled = false
                Toast.makeText(this, "Menyimpan perubahan...", Toast.LENGTH_SHORT).show()

                lifecycleScope.launch {
                    val updateResult = userRepository.updateUserProfile(uid, namaBaru, emailBaru, teleponBaru)
                    if (updateResult.isSuccess) {
                        Toast.makeText(this@InformasiPribadiActivity, "Informasi pribadi berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        btnSimpanPerubahan.isEnabled = true
                        Toast.makeText(this@InformasiPribadiActivity, "Gagal memperbarui profil.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnBack?.setOnClickListener { finish() }
        btnBatal?.setOnClickListener { finish() }
        tvHapusAkun?.setOnClickListener { finish() }
    }
}
