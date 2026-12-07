package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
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
        // 1B. NAVIGASI CHIP RIWAYAT TERAKHIR -> HASIL PENCARIAN
        // ==========================================

        findViewById<android.view.View>(R.id.chipJembatanAmpera)?.setOnClickListener {
            bukaHasilPencarian("Jembatan Ampera")
        }

        findViewById<android.view.View>(R.id.chipGunungDempo)?.setOnClickListener {
            bukaHasilPencarian("Gunung Dempo")
        }

        findViewById<android.view.View>(R.id.chipKutoBesak)?.setOnClickListener {
            bukaHasilPencarian("Kuto Besak")
        }

        findViewById<android.view.View>(R.id.chipDanauRanau)?.setOnClickListener {
            bukaHasilPencarian("Danau Ranau")
        }

        findViewById<android.view.View>(R.id.chipPulauKemaro)?.setOnClickListener {
            bukaHasilPencarian("Pulau Kemaro")
        }

        // ==========================================
        // 2. KELOLA KLIK PENCARIAN -> HASIL PENCARIAN
        // ==========================================

        val etPencarian = findViewById<EditText>(R.id.etPencarian)
        val btnIkonCari = findViewById<ImageView>(R.id.btnIkonCari)

        fun lakukanPencarian() {
            val keyword = etPencarian?.text?.toString()?.trim() ?: ""
            bukaHasilPencarian(keyword)
        }

        btnIkonCari?.setOnClickListener {
            lakukanPencarian()
        }

        etPencarian?.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                lakukanPencarian()
                true
            } else {
                false
            }
        }

        // ==========================================
        // 0. TOP BAR ACTIONS
        // ==========================================

        findViewById<ImageView>(R.id.btnMenu)?.setOnClickListener {
            finish()
        }

        findViewById<ImageView>(R.id.btnNotification)?.setOnClickListener {
            android.widget.Toast.makeText(this, "Belum ada notifikasi baru", android.widget.Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageView>(R.id.ivProfile)?.setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        // ==========================================
        // 3. FLOATING CHATBOT AI -> ASISTEN AI PAGE
        // ==========================================

        findViewById<android.view.View>(R.id.fabChatbot)?.setOnClickListener {
            startActivity(Intent(this, AsistenAiActivity::class.java))
        }

        // ==========================================
        // 4. NAVIGASI BAWAH OTOMATIS
        // ==========================================

        setupGlobalNavigation(R.id.nav_jelajah)
    }

    // ==========================================
    // FUNGSI MEMBUKA HASIL PENCARIAN
    // ==========================================

    private fun bukaHasilPencarian(keyword: String) {
        val intent = Intent(this, HasilPencarianActivity::class.java)
        intent.putExtra("EXTRA_KEYWORD", keyword)
        startActivity(intent)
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
