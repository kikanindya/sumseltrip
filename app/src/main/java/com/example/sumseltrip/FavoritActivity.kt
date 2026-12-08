package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class FavoritActivity : BaseActivity() {

    private lateinit var rvFavorit: RecyclerView
    private lateinit var layoutEmptyFavorit: View
    private val wisataRepository = WisataRepository()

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
        layoutEmptyFavorit = findViewById(R.id.layoutEmptyFavorit)
        rvFavorit.layoutManager = LinearLayoutManager(this)

        setupGlobalNavigation(R.id.nav_favorit)
    }

    override fun onResume() {
        super.onResume()
        muatDataFavorit()
    }

    private fun muatDataFavorit() {
        lifecycleScope.launch {
            val favoriteWisataList = wisataRepository.getFavoriteWisata(this@FavoritActivity)

            if (favoriteWisataList.isEmpty()) {
                rvFavorit.visibility = View.GONE
                layoutEmptyFavorit.visibility = View.VISIBLE
            } else {
                rvFavorit.visibility = View.VISIBLE
                layoutEmptyFavorit.visibility = View.GONE

                val adapter = FavoritAdapter(favoriteWisataList) { destinasi ->
                    val intent = Intent(this@FavoritActivity, DetailWisataActivity::class.java)
                    intent.putExtra("WISATA_ID", destinasi.stableId())
                    intent.putExtra("EXTRA_WISATA_NAMA", destinasi.nama)
                    startActivity(intent)
                }
                rvFavorit.adapter = adapter
            }
        }
    }
}
