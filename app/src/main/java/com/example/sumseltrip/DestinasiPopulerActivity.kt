package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DestinasiPopulerActivity : BaseActivity() {

    private lateinit var rvDestinasiPopuler: RecyclerView
    private lateinit var adapter: DestinasiPopulerAdapter
    private lateinit var etSearchKeyword: EditText

    private val masterDestinasiList = listOf(
        DestinasiModel("kebun_teh", "Kebun Teh Dempo", "📍 Pagar Alam", "★ 4.9", "Wisata Alam", R.drawable.img_gunung_dempo, "Populer", "Rp 25rb"),
        DestinasiModel("danau_shuji", "Danau Shuji", "📍 Muara Enim", "★ 4.7", "Wisata Air", R.drawable.img_danau_shuji, "Terlaris", "Rp 5.000"),
        DestinasiModel("pulau_kemaro", "Pulau Kemaro", "📍 Palembang", "★ 4.5", "Sejarah & Budaya", R.drawable.img_pulau_kemaro, "Warisan", "Gratis"),
        DestinasiModel("curup_maung", "Air Terjun Curup Maung", "📍 Lahat", "★ 4.7", "Petualangan", R.drawable.img_curup_maung, "Terlaris", "Rp 30rb"),
        DestinasiModel("bukit_besak", "Bukit Besak", "📍 Lahat", "★ 4.9", "Wisata Alam", R.drawable.img_bukit_besak, null, "Gratis"),
        DestinasiModel("danau_ranau", "Danau Ranau", "📍 OKU Selatan", "★ 4.9", "Danau & Gunung", R.drawable.img_danau_ranau, "Populer", "Rp 10.000"),
        DestinasiModel("gunung_dempo", "Kawah Gunung Dempo", "📍 Pagar Alam", "★ 4.9", "Destinasi Populer", R.drawable.img_gunung_dempo, "Populer", "Rp 15.000"),
        DestinasiModel("taman_nasional_sembilang", "Taman Nasional Sembilang", "📍 Banyuasin", "★ 4.9", "Konservasi Alam", R.drawable.img_danau_shuji, "Konservasi", "Rp 15.000")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_destinasi_populer)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // 1. TOMBOL BACK & ACTION TOP BAR
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.btnProfileTop)?.setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        findViewById<View>(R.id.btnNotifTop)?.setOnClickListener {
            Toast.makeText(this, "Belum ada notifikasi baru", Toast.LENGTH_SHORT).show()
        }

        // 2. HERO CARD DANAU RANAU
        findViewById<CardView>(R.id.cardHeroDanauRanau)?.setOnClickListener {
            bukaDetailWisata("danau_ranau")
        }

        findViewById<View>(R.id.btnJelajahiSekarang)?.setOnClickListener {
            bukaDetailWisata("danau_ranau")
        }

        // 3. SEARCH BAR
        etSearchKeyword = findViewById(R.id.etSearchKeyword)
        findViewById<ImageView>(R.id.btnIkonCari)?.setOnClickListener {
            lakukanPencarian()
        }

        etSearchKeyword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                lakukanPencarian()
                true
            } else {
                false
            }
        }

        // 4. RECYCLERVIEW DESTINASI POPULER (GRID 2 KOLOM)
        rvDestinasiPopuler = findViewById(R.id.rvDestinasiPopuler)
        rvDestinasiPopuler.layoutManager = GridLayoutManager(this, 2)
        adapter = DestinasiPopulerAdapter(
            listDestinasi = masterDestinasiList,
            onItemClick = { destinasi ->
                bukaDetailWisata(destinasi.id)
            },
            onFavoriteClick = { destinasi, position ->
                val isFav = FavoritManager.toggleFavorite(this, destinasi.id)
                adapter.notifyItemChanged(position)
                val msg = if (isFav) "Ditambahkan ke Favorit ❤️" else "Dihapus dari Favorit"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )
        rvDestinasiPopuler.adapter = adapter

        // 5. GLOBAL NAVIGATION BAWAH
        setupGlobalNavigation(R.id.nav_home)
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
    }

    private fun lakukanPencarian() {
        val keyword = etSearchKeyword.text.toString().trim()
        val intent = Intent(this, HasilPencarianActivity::class.java)
        intent.putExtra("EXTRA_KEYWORD", keyword)
        startActivity(intent)
    }

    private fun bukaDetailWisata(wisataId: String) {
        val intent = Intent(this, DetailWisataActivity::class.java)
        intent.putExtra("WISATA_ID", wisataId)
        startActivity(intent)
    }
}
