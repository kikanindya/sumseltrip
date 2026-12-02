package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HasilPencarianActivity : BaseActivity() {

    private lateinit var etSearchKeyword: EditText
    private lateinit var btnClearSearch: ImageView
    private lateinit var tvHasilCount: TextView
    private lateinit var rvHasilPencarian: RecyclerView
    private lateinit var layoutEmptyState: View
    private lateinit var adapter: HasilPencarianAdapter

    private val masterDestinasiList = listOf(
        DestinasiModel("kampung_warna", "Kampung Warna-Warni", "📍 Lubuk Linggau Barat", "★ 4.9", "Lubuk Linggau", R.drawable.img_kampung_warna, "Populer", "Gratis"),
        DestinasiModel("taman_bunga", "Taman Bunga Teletubbies", "📍 Lubuk Linggau", "★ 4.7", "Lubuk Linggau", R.drawable.img_taman_bunga, "Terlaris", "Rp 10.000"),
        DestinasiModel("taman_kurma", "Taman Kurma", "📍 Lubuk Linggau", "★ 4.5", "Lubuk Linggau", R.drawable.img_taman_kurma, null, "Gratis"),
        DestinasiModel("museum_sriwijaya", "Museum Sriwijaya", "📍 Lubuk Linggau", "★ 4.5", "Lubuk Linggau", R.drawable.img_museum_sriwijaya, null, "Rp 5.000"),
        DestinasiModel("gunung_dempo", "Kawah Gunung Dempo", "📍 Kota Pagar Alam", "★ 4.9", "DESTINASI POPULER", R.drawable.img_gunung_dempo, "Populer", "Rp 15.000"),
        DestinasiModel("bukit_serelo", "Bukit Serelo", "📍 Kabupaten Lahat", "★ 4.6", "WISATA ALAM", R.drawable.img_bukit_serelo, null, "Gratis"),
        DestinasiModel("danau_ranau", "Danau Ranau", "📍 Kabupaten OKU Selatan", "★ 4.9", "DANAU & PEGUNUNGAN", R.drawable.img_danau_ranau, "Populer", "Rp 10.000"),
        DestinasiModel("danau_shuji", "Danau Shuji", "📍 Muara Enim", "★ 4.7", "WISATA AIR", R.drawable.img_danau_shuji, "Terlaris", "Rp 5.000"),
        DestinasiModel("pulau_kemaro", "Pulau Kemaro", "📍 Kota Palembang", "★ 4.5", "SEJARAH & BUDAYA", R.drawable.img_pulau_kemaro, "Warisan", "Gratis"),
        DestinasiModel("bukit_besak", "Bukit Besak", "📍 Kabupaten Lahat", "★ 4.9", "WISATA ALAM", R.drawable.img_bukit_besak, null, "Gratis"),
        DestinasiModel("kebun_teh", "Kebun Teh Pagar Alam", "📍 Kota Pagar Alam", "★ 4.9", "DESTINASI POPULER", R.drawable.img_gunung_dempo, "Populer", "Gratis"),
        DestinasiModel("curup_maung", "Curup Maung", "📍 Kabupaten Lahat", "★ 4.7", "AIR TERJUN", R.drawable.img_curup_maung, "Terlaris", "Rp 10.000"),
        DestinasiModel("taman_nasional_sembilang", "Taman Nasional Sembilang", "📍 Banyuasin, Sumatera Selatan", "★ 4.9", "WISATA ALAM", R.drawable.img_danau_shuji, "Konservasi", "Rp 15.000")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_hasil_pencarian)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        etSearchKeyword = findViewById(R.id.etSearchKeyword)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        tvHasilCount = findViewById(R.id.tvHasilCount)
        rvHasilPencarian = findViewById(R.id.rvHasilPencarian)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)

        // 1. TOMBOL BACK
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // 2. RECYCLERVIEW SETUP (GRID 2 KOLOM)
        rvHasilPencarian.layoutManager = GridLayoutManager(this, 2)
        adapter = HasilPencarianAdapter(
            listDestinasi = masterDestinasiList,
            onItemClick = { destinasi ->
                val intent = Intent(this, DetailWisataActivity::class.java)
                intent.putExtra("WISATA_ID", destinasi.id)
                intent.putExtra("EXTRA_WISATA_NAMA", destinasi.nama)
                startActivity(intent)
            },
            onFavoriteClick = { destinasi, position ->
                val isFav = FavoritManager.toggleFavorite(this, destinasi.id)
                adapter.notifyItemChanged(position)
                val msg = if (isFav) "Ditambahkan ke Favorit ❤️" else "Dihapus dari Favorit"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )
        rvHasilPencarian.adapter = adapter

        // 3. EVENT HAPUS PENCARIAN
        btnClearSearch.setOnClickListener {
            etSearchKeyword.setText("")
        }

        // 4. EVENT FILTER
        findViewById<View>(R.id.btnFilter)?.setOnClickListener {
            Toast.makeText(this, "Fitur Filter diterapkan", Toast.LENGTH_SHORT).show()
        }

        // 5. CHATBOT FAB
        findViewById<View>(R.id.fabChatbot)?.setOnClickListener {
            Toast.makeText(this, "Asisten AI SumselTrip siap membantu Anda!", Toast.LENGTH_SHORT).show()
        }

        // 6. AUTO-FILTER SAAT PENGGUNA MENGETIK
        etSearchKeyword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                filterDestinasi(query)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // IME Action Search handler (tombol Cari di keyboard)
        etSearchKeyword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                filterDestinasi(etSearchKeyword.text.toString().trim())
                true
            } else {
                false
            }
        }

        // 7. TERIMA KATA KUNCI DARI JELAJAH ACTIVITY
        val initialKeyword = intent.getStringExtra("EXTRA_KEYWORD") ?: ""
        if (initialKeyword.isNotEmpty()) {
            etSearchKeyword.setText(initialKeyword)
            etSearchKeyword.setSelection(initialKeyword.length)
        } else {
            filterDestinasi("")
        }

        // 8. NAVIGASI BAWAH GLOBAL
        setupGlobalNavigation(R.id.nav_jelajah)
    }

    override fun onResume() {
        super.onResume()
        // Refresh status favorit di item
        adapter.notifyDataSetChanged()
    }

    // FUNGSI MEMFILTER DESTINASI SESUAI KATA KUNCI
    private fun filterDestinasi(query: String) {
        val filteredList = if (query.isEmpty()) {
            masterDestinasiList
        } else {
            masterDestinasiList.filter { destinasi ->
                destinasi.nama.contains(query, ignoreCase = true) ||
                        destinasi.lokasi.contains(query, ignoreCase = true) ||
                        destinasi.kategori.contains(query, ignoreCase = true)
            }
        }

        adapter.updateData(filteredList)

        if (query.isNotEmpty()) {
            tvHasilCount.text = "Menampilkan ${filteredList.size} hasil untuk \"$query\""
        } else {
            tvHasilCount.text = "Menampilkan ${filteredList.size} destinasi"
        }

        if (filteredList.isEmpty()) {
            rvHasilPencarian.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            rvHasilPencarian.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }
    }
}
