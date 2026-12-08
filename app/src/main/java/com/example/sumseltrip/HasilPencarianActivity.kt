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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class HasilPencarianActivity : BaseActivity() {

    private lateinit var etSearchKeyword: EditText
    private lateinit var btnClearSearch: ImageView
    private lateinit var tvHasilCount: TextView
    private lateinit var rvHasilPencarian: RecyclerView
    private lateinit var layoutEmptyState: View
    private lateinit var adapter: HasilPencarianAdapter

    private val wisataRepository = WisataRepository()
    private var currentWisataList = mutableListOf<DestinasiModel>()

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
            listDestinasi = currentWisataList,
            favoriteIds = emptySet(),
            onItemClick = { destinasi ->
                val intent = Intent(this, DetailWisataActivity::class.java)
                intent.putExtra("WISATA_ID", destinasi.stableId())
                intent.putExtra("EXTRA_WISATA_NAMA", destinasi.nama)
                startActivity(intent)
            },
            onFavoriteClick = { destinasi, _ ->
                lifecycleScope.launch {
                    val isFav = wisataRepository.toggleFavorite(this@HasilPencarianActivity, destinasi)
                    val favIds = wisataRepository.getFavoriteIds(this@HasilPencarianActivity)
                    adapter.updateFavoriteIds(favIds)
                    val msg = if (isFav) "Ditambahkan ke Favorit ❤️" else "Dihapus dari Favorit"
                    Toast.makeText(this@HasilPencarianActivity, msg, Toast.LENGTH_SHORT).show()
                }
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

        // 5. CHATBOT FAB -> ASISTEN AI PAGE
        findViewById<View>(R.id.fabChatbot)?.setOnClickListener {
            startActivity(Intent(this, AsistenAiActivity::class.java))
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
        filterDestinasi(etSearchKeyword.text.toString().trim())
    }

    // FUNGSI MEMFILTER DESTINASI SESUAI KATA KUNCI
    private fun filterDestinasi(query: String) {
        lifecycleScope.launch {
            val result = wisataRepository.searchWisata(query)
            val filteredList = result.getOrDefault(emptyList())

            val favIds = wisataRepository.getFavoriteIds(this@HasilPencarianActivity)

            adapter.updateData(filteredList, favIds)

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
}
