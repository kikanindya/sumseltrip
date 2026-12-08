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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class DestinasiPopulerActivity : BaseActivity() {

    private lateinit var rvDestinasiPopuler: RecyclerView
    private lateinit var adapter: DestinasiPopulerAdapter
    private lateinit var etSearchKeyword: EditText
    private val wisataRepository = WisataRepository()

    private var currentWisataList = mutableListOf<DestinasiModel>()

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
            listDestinasi = currentWisataList,
            favoriteIds = emptySet(),
            onItemClick = { destinasi ->
                bukaDetailWisata(destinasi.stableId())
            },
            onFavoriteClick = { destinasi, _ ->
                lifecycleScope.launch {
                    val isFav = wisataRepository.toggleFavorite(this@DestinasiPopulerActivity, destinasi)
                    val favIds = wisataRepository.getFavoriteIds(this@DestinasiPopulerActivity)
                    adapter.updateFavoriteIds(favIds)
                    val msg = if (isFav) "Ditambahkan ke Favorit ❤️" else "Dihapus dari Favorit"
                    Toast.makeText(this@DestinasiPopulerActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }
        )
        rvDestinasiPopuler.adapter = adapter

        // 5. GLOBAL NAVIGATION BAWAH
        setupGlobalNavigation(R.id.nav_home)
    }

    override fun onResume() {
        super.onResume()
        muatDataWisata()
    }

    private fun muatDataWisata() {
        lifecycleScope.launch {
            val result = wisataRepository.getAllWisata()
            val list = result.getOrDefault(wisataRepository.masterDestinasiList)
            currentWisataList.clear()
            currentWisataList.addAll(list)

            val favIds = wisataRepository.getFavoriteIds(this@DestinasiPopulerActivity)
            adapter.updateData(currentWisataList, favIds)
        }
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
