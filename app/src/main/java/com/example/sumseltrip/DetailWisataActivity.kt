package com.example.sumseltrip

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DetailWisataActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_wisata)

        // 1. TOMBOL KEMBALI
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack?.setOnClickListener {
            finish()
        }

        // 2. TOMBOL LIHAT TINGKAT KERAMAIAN
        val btnKeramaian = findViewById<Button>(R.id.btnKeramaian)
        btnKeramaian?.setOnClickListener {
            val intent = Intent(this, TingkatKeramaianActivity::class.java)
            startActivity(intent)
        }

        // 3. TOMBOL HUBUNGI WA - DEMPO HIGHLAND GLAMPING
        val btnHubungiGlamping = findViewById<Button>(R.id.btnHubungiGlamping)
        btnHubungiGlamping?.setOnClickListener {
            bukaWhatsApp(
                phone = "6283891501965",
                message = "Halo, saya ingin bertanya ketersediaan kamar di Dempo Highland Glamping."
            )
        }

        // 4. TOMBOL HUBUNGI WA - VILLA RUMAH TERBUKA
        val btnHubungiVilla = findViewById<Button>(R.id.btnHubungiVilla)
        btnHubungiVilla?.setOnClickListener {
            bukaWhatsApp(
                phone = "6283891501965",
                message = "Halo, saya ingin bertanya ketersediaan kamar di Villa Rumah Terbuka."
            )
        }
    }

    private fun bukaWhatsApp(phone: String, message: String) {
        try {
            val url = "https://api.whatsapp.com/send?phone=$phone&text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membuka WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}