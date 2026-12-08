package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etRegNama = findViewById<EditText>(R.id.etRegNama)
        val etRegEmail = findViewById<EditText>(R.id.etRegEmail)
        val etRegTelepon = findViewById<EditText>(R.id.etRegTelepon)
        val etRegPassword = findViewById<EditText>(R.id.etRegPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvMasuk = findViewById<TextView>(R.id.tvMasuk)

        btnRegister?.setOnClickListener {
            val nama = etRegNama.text.toString().trim()
            val email = etRegEmail.text.toString().trim()
            val telepon = etRegTelepon.text.toString().trim()
            val password = etRegPassword.text.toString().trim()

            // 1. Validasi Input Kosong
            if (nama.isEmpty()) {
                etRegNama.error = "Nama lengkap wajib diisi"
                etRegNama.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                etRegEmail.error = "Email wajib diisi"
                etRegEmail.requestFocus()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etRegEmail.error = "Format email tidak valid"
                etRegEmail.requestFocus()
                return@setOnClickListener
            }

            if (telepon.isEmpty()) {
                etRegTelepon.error = "Nomor telepon wajib diisi"
                etRegTelepon.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etRegPassword.error = "Password wajib diisi"
                etRegPassword.requestFocus()
                return@setOnClickListener
            }

            // 2. Validasi Password Ketat: minimal 6 karakter, wajib kombinasi huruf (isLetter) & angka (isDigit)
            val hasLetter = password.any { it.isLetter() }
            val hasDigit = password.any { it.isDigit() }

            if (password.length < 6 || !hasLetter || !hasDigit) {
                etRegPassword.error = "Password minimal 6 karakter dan wajib mengandung kombinasi huruf dan angka"
                etRegPassword.requestFocus()
                return@setOnClickListener
            }

            // Indikator loading / proses
            btnRegister.isEnabled = false
            Toast.makeText(this, "Mendaftarkan akun...", Toast.LENGTH_SHORT).show()

            lifecycleScope.launch {
                val result = authRepository.registerWithEmail(nama, email, password, telepon)
                if (result.isSuccess) {
                    // Sign out sesi sementara
                    authRepository.logout()

                    // Tampilkan AlertDialog Notifikasi Sukses
                    AlertDialog.Builder(this@RegisterActivity)
                        .setTitle("Registrasi Berhasil 🎉")
                        .setMessage("Akun Anda ($email) berhasil didaftarkan. Silakan login terlebih dahulu untuk melanjutkan.")
                        .setCancelable(false)
                        .setPositiveButton("Ke Halaman Login") { _, _ ->
                            pindahKeLogin(email)
                        }
                        .show()
                } else {
                    btnRegister.isEnabled = true
                    val pesanError = result.exceptionOrNull()?.localizedMessage ?: "Pendaftaran gagal. Silakan coba lagi."
                    Toast.makeText(this@RegisterActivity, pesanError, Toast.LENGTH_LONG).show()
                }
            }
        }

        tvMasuk?.setOnClickListener {
            finish()
        }
    }

    private fun pindahKeLogin(emailTerdaftar: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("registered_email", emailTerdaftar)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
