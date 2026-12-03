package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HomeActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // 1. KLIK KARTU DESTINASI POPULER
        findViewById<CardView>(R.id.cardPopulerDempo)?.setOnClickListener {
            bukaDetailWisata("gunung_dempo")
        }

        findViewById<CardView>(R.id.cardPopulerKemaro)?.setOnClickListener {
            bukaDetailWisata("pulau_kemaro")
        }

        // 2. LIHAT SEMUA DESTINASI -> HASIL PENCARIAN
        findViewById<TextView>(R.id.tvLihatSemuaDestinasi)?.setOnClickListener {
            startActivity(Intent(this, HasilPencarianActivity::class.java))
        }

        // 3. LIHAT SEMUA PEMANDU / PESAN PEMANDU
        findViewById<TextView>(R.id.tvLihatSemuaPemandu)?.setOnClickListener {
            startActivity(Intent(this, PemanduActivity::class.java))
        }

        findViewById<View>(R.id.btnPesanAndi)?.setOnClickListener {
            startActivity(Intent(this, PemanduActivity::class.java))
        }

        // Mengaktifkan navigasi global dan tombol pemandu mengambang secara otomatis
        setupGlobalNavigation(R.id.nav_home)
    }

    private fun bukaDetailWisata(wisataId: String) {
        val intent = Intent(this, DetailWisataActivity::class.java)
        intent.putExtra("WISATA_ID", wisataId)
        startActivity(intent)
    }
}
