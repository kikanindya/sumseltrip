package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritActivity : BaseActivity() {

    private lateinit var rvFavorit: RecyclerView

    private val masterDestinasiList = listOf(
        DestinasiModel("gunung_dempo", "Kawah Gunung Dempo", "📍 Kota Pagar Alam", "★ 4.9", "DESTINASI POPULER", R.drawable.img_gunung_dempo),
        DestinasiModel("bukit_serelo", "Bukit Serelo", "📍 Kabupaten Lahat", "★ 4.6", "WISATA ALAM", R.drawable.img_bukit_serelo),
        DestinasiModel("danau_ranau", "Danau Ranau", "📍 Kabupaten OKU Selatan", "★ 4.9", "DANAU & PEGUNUNGAN", R.drawable.img_danau_ranau),
        DestinasiModel("danau_shuji", "Danau Shuji", "📍 Muara Enim", "★ 4.7", "WISATA AIR", R.drawable.img_danau_shuji),
        DestinasiModel("pulau_kemaro", "Pulau Kemaro", "📍 Kota Palembang", "★ 4.5", "SEJARAH & BUDAYA", R.drawable.img_pulau_kemaro),
        DestinasiModel("bukit_besak", "Bukit Besak", "📍 Kabupaten Lahat", "★ 4.9", "WISATA ALAM", R.drawable.img_bukit_besak),
        DestinasiModel("kebun_teh", "Kebun Teh", "📍 Kota Pagar Alam", "★ 4.9", "DESTINASI POPULER", R.drawable.img_gunung_dempo),
        DestinasiModel("curup_maung", "Curup Maung", "📍 Kabupaten Lahat", "★ 4.7", "AIR TERJUN", R.drawable.img_curup_maung),
        DestinasiModel("taman_nasional_sembilang", "Taman Nasional Sembilang", "📍 Banyuasin, Sumatera Selatan", "★ 4.9", "WISATA ALAM", R.drawable.img_danau_shuji)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorit)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        rvFavorit = findViewById(R.id.rvFavorit)
        rvFavorit.layoutManager = LinearLayoutManager(this)

        setupGlobalNavigation(R.id.nav_favorit)
    }

    override fun onResume() {
        super.onResume()
        muatDataFavorit()
    }

    private fun muatDataFavorit() {
        val filteredList = masterDestinasiList.filter { destinasi ->
            FavoritManager.isFavorite(this, destinasi.id)
        }

        val adapter = FavoritAdapter(filteredList) { destinasi ->
            val intent = Intent(this, DetailWisataActivity::class.java)
            intent.putExtra("WISATA_ID", destinasi.id)
            intent.putExtra("EXTRA_WISATA_NAMA", destinasi.nama)
            startActivity(intent)
        }
        rvFavorit.adapter = adapter
    }
}
