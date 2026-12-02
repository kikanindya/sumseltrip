package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class JelajahActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_jelajah)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // ==========================================
        // 1. NAVIGASI KARTU WISATA -> DETAIL WISATA
        // ==========================================

        val cardKebunTeh = findViewById<CardView>(R.id.cardKebunTeh)
        val cardPulauKemaro = findViewById<CardView>(R.id.cardPulauKemaro)
        val cardBukitBesak = findViewById<CardView>(R.id.cardBukitBesak)
        val cardCurupMaung = findViewById<CardView>(R.id.cardCurupMaung)

        cardKebunTeh?.setOnClickListener {
            bukaDetailWisata("kebun_teh")
        }

        cardPulauKemaro?.setOnClickListener {
            bukaDetailWisata("pulau_kemaro")
        }

        cardBukitBesak?.setOnClickListener {
            bukaDetailWisata("bukit_besak")
        }

        cardCurupMaung?.setOnClickListener {
            bukaDetailWisata("curup_maung")
        }

        // ==========================================
        // 1B. NAVIGASI CHIP RIWAYAT TERAKHIR
        // ==========================================

        findViewById<android.view.View>(R.id.chipGunungDempo)?.setOnClickListener {
            bukaDetailWisata("gunung_dempo")
        }

        findViewById<android.view.View>(R.id.chipDanauRanau)?.setOnClickListener {
            bukaDetailWisata("danau_ranau")
        }

        findViewById<android.view.View>(R.id.chipPulauKemaro)?.setOnClickListener {
            bukaDetailWisata("pulau_kemaro")
        }

        // ==========================================
        // 2. KELOLA KLIK PENCARIAN -> HASIL PENCARIAN
        // ==========================================

        val etPencarian = findViewById<EditText>(R.id.etPencarian)
        val btnIkonCari = findViewById<ImageView>(R.id.btnIkonCari)

        btnIkonCari?.setOnClickListener {
            val keyword = etPencarian?.text.toString()

            val intent = Intent(this, HasilPencarianActivity::class.java)
            intent.putExtra("EXTRA_KEYWORD", keyword)
            startActivity(intent)
        }

        // ==========================================
        // 3. NAVIGASI BAWAH OTOMATIS
        // ==========================================

        setupGlobalNavigation(R.id.nav_jelajah)
    }

    // ==========================================
    // FUNGSI MEMBUKA DETAIL WISATA
    // ==========================================

    private fun bukaDetailWisata(wisataId: String) {
        val intent = Intent(this, DetailWisataActivity::class.java)
        intent.putExtra("WISATA_ID", wisataId)
        startActivity(intent)
    }
}