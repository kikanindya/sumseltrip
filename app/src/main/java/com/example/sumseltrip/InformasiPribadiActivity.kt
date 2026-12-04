package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class InformasiPribadiActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_informasi_pribadi)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Tombol kembali di header
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // Tombol Batal
        findViewById<AppCompatButton>(R.id.btnBatal)?.setOnClickListener {
            finish()
        }

        // Tombol Simpan Perubahan -> kembali ke halaman Login (MainActivity)
        findViewById<AppCompatButton>(R.id.btnSimpanPerubahan)?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Hapus Akun
        findViewById<TextView>(R.id.tvHapusAkun)?.setOnClickListener {
            finish()
        }
    }
}
