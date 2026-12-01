package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorit)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Setup RecyclerView Favorit
        val rvFavorit = findViewById<RecyclerView>(R.id.rvFavorit)
        rvFavorit.layoutManager = LinearLayoutManager(this)

        val listFavorit = listOf(
            DestinasiModel(
                id = "1",
                nama = "Kawah Gunung Dempo",
                lokasi = "📍 Kota Pagar Alam",
                rating = "★ 4.9",
                kategori = "DESTINASI POPULER",
                imageResId = R.drawable.img_gunung_dempo
            ),
            DestinasiModel(
                id = "2",
                nama = "Bukit Serelo",
                lokasi = "📍 Kabupaten Lahat",
                rating = "★ 4.6",
                kategori = "WISATA ALAM",
                imageResId = R.drawable.img_bukit_serelo
            ),
            DestinasiModel(
                id = "3",
                nama = "Danau Ranau",
                lokasi = "📍 Kabupaten OKU Selatan",
                rating = "★ 4.8",
                kategori = "DANAU & PEGUNUNGAN",
                imageResId = R.drawable.img_danau_ranau
            ),
            DestinasiModel(
                id = "4",
                nama = "Danau Shuji",
                lokasi = "📍 Muara Enim",
                rating = "★ 4.7",
                kategori = "WISATA AIR",
                imageResId = R.drawable.img_danau_shuji
            ),
            DestinasiModel(
                id = "5",
                nama = "Pulau Kemaro",
                lokasi = "📍 Kota Palembang",
                rating = "★ 4.5",
                kategori = "SEJARAH & BUDAYA",
                imageResId = R.drawable.img_pulau_kemaro
            )
        )

        val adapter = FavoritAdapter(listFavorit) { destinasi ->
            val intent = Intent(this, DetailWisataActivity::class.java)
            intent.putExtra("EXTRA_WISATA_NAMA", destinasi.nama)
            startActivity(intent)
        }
        rvFavorit.adapter = adapter

        setupGlobalNavigation(R.id.nav_favorit)
    }
}
