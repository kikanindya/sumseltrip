package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import android.widget.ViewFlipper
import androidx.activity.enableEdgeToEdge
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class HomeActivity : BaseActivity() {

    private lateinit var bannerFlipper: ViewFlipper
    private lateinit var dot1: View
    private lateinit var dot2: View
    private lateinit var dot3: View
    private val wisataRepository = WisataRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Seed Cloud Firestore koleksi "wisata" jika masih kosong
        lifecycleScope.launch {
            wisataRepository.seedWisataIfEmpty()
        }

        // 1. TOP BAR ACTIONS
        findViewById<View>(R.id.btnProfileTop)?.setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        findViewById<View>(R.id.btnNotifTop)?.setOnClickListener {
            Toast.makeText(this, "Belum ada notifikasi baru", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnBackOrDrawer)?.setOnClickListener {
            startActivity(Intent(this, JelajahActivity::class.java))
        }

        // 2. BANNER SLIDER & CAROUSEL DOTS
        setupBannerSlider()

        // 3. KLIK KARTU DESTINASI POPULER
        findViewById<CardView>(R.id.cardPopulerDempo)?.setOnClickListener {
            bukaDetailWisata("gunung_dempo")
        }

        findViewById<CardView>(R.id.cardPopulerKemaro)?.setOnClickListener {
            bukaDetailWisata("pulau_kemaro")
        }

        // 4. LIHAT SEMUA DESTINASI POPULER -> DESTINASI POPULER PAGE
        findViewById<TextView>(R.id.tvLihatSemuaDestinasi)?.setOnClickListener {
            startActivity(Intent(this, DestinasiPopulerActivity::class.java))
        }

        // 5. LIHAT SEMUA PEMANDU / PESAN PEMANDU
        findViewById<TextView>(R.id.tvLihatSemuaPemandu)?.setOnClickListener {
            startActivity(Intent(this, PemanduActivity::class.java))
        }

        findViewById<View>(R.id.btnPesanAndi)?.setOnClickListener {
            startActivity(Intent(this, PemanduActivity::class.java))
        }

        findViewById<View>(R.id.btnPesanSiti)?.setOnClickListener {
            startActivity(Intent(this, PemanduActivity::class.java))
        }

        // 6. FLOATING CHATBOT AI -> ASISTEN AI PAGE
        findViewById<FloatingActionButton>(R.id.fabChatbot)?.setOnClickListener {
            startActivity(Intent(this, AsistenAiActivity::class.java))
        }

        // Mengaktifkan navigasi global dan tombol pemandu mengambang
        setupGlobalNavigation(R.id.nav_home)
    }

    private fun setupBannerSlider() {
        bannerFlipper = findViewById(R.id.bannerFlipper)
        dot1 = findViewById(R.id.dot1)
        dot2 = findViewById(R.id.dot2)
        dot3 = findViewById(R.id.dot3)

        findViewById<View>(R.id.bannerKebunTeh)?.setOnClickListener {
            bukaDetailWisata("kebun_teh")
        }

        findViewById<View>(R.id.bannerDanauRanau)?.setOnClickListener {
            bukaDetailWisata("danau_ranau")
        }

        fun updateDots(position: Int) {
            val dots = listOf(dot1, dot2, dot3)
            dots.forEachIndexed { index, view ->
                val params = view.layoutParams
                if (index == position) {
                    params.width = (20 * resources.displayMetrics.density).toInt()
                    view.backgroundTintList = ContextCompat.getColorStateList(this, R.color.bottom_nav_color)
                } else {
                    params.width = (6 * resources.displayMetrics.density).toInt()
                    view.backgroundTintList = ContextCompat.getColorStateList(this, android.R.color.darker_gray)
                }
                view.layoutParams = params
            }
        }

        bannerFlipper.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateDots(bannerFlipper.displayedChild)
        }
    }

    private fun bukaDetailWisata(wisataId: String) {
        val intent = Intent(this, DetailWisataActivity::class.java)
        intent.putExtra("WISATA_ID", wisataId)
        startActivity(intent)
    }
}
