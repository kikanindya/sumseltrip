package com.example.sumseltrip

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetailRencanaActivity : AppCompatActivity() {

    private lateinit var cvDay1: CardView
    private lateinit var cvDay2: CardView
    private lateinit var cvDay3: CardView
    private lateinit var cvDay4: CardView

    private lateinit var tvDay1Header: TextView
    private lateinit var tvDay1Title: TextView
    private lateinit var tvDay1Sub: TextView

    private lateinit var tvDay2Header: TextView
    private lateinit var tvDay2Title: TextView
    private lateinit var tvDay2Sub: TextView

    private lateinit var tvDay3Header: TextView
    private lateinit var tvDay3Title: TextView
    private lateinit var tvDay3Sub: TextView

    private lateinit var tvDay4Header: TextView
    private lateinit var tvDay4Title: TextView
    private lateinit var tvDay4Sub: TextView

    private lateinit var tvActivitiesHeaderTitle: TextView
    private lateinit var tvActivitiesHeaderDate: TextView

    private var selectedDay = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_rencana)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainDetailRencana)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val headerBar = findViewById<View>(R.id.headerBar)
            headerBar?.setPadding(
                headerBar.paddingLeft,
                systemBars.top,
                headerBar.paddingRight,
                headerBar.paddingBottom
            )
            insets
        }

        initViews()
        setupDataFromIntent()
        setupListeners()
        updateDayTabsUI()
    }

    private fun initViews() {
        findViewById<ImageView>(R.id.btnBackDetailRencana)?.setOnClickListener {
            finish()
        }

        cvDay1 = findViewById(R.id.cvDay1)
        cvDay2 = findViewById(R.id.cvDay2)
        cvDay3 = findViewById(R.id.cvDay3)
        cvDay4 = findViewById(R.id.cvDay4)

        tvDay1Header = findViewById(R.id.tvDay1Header)
        tvDay1Title = findViewById(R.id.tvDay1Title)
        tvDay1Sub = findViewById(R.id.tvDay1Sub)

        tvDay2Header = findViewById(R.id.tvDay2Header)
        tvDay2Title = findViewById(R.id.tvDay2Title)
        tvDay2Sub = findViewById(R.id.tvDay2Sub)

        tvDay3Header = findViewById(R.id.tvDay3Header)
        tvDay3Title = findViewById(R.id.tvDay3Title)
        tvDay3Sub = findViewById(R.id.tvDay3Sub)

        tvDay4Header = findViewById(R.id.tvDay4Header)
        tvDay4Title = findViewById(R.id.tvDay4Title)
        tvDay4Sub = findViewById(R.id.tvDay4Sub)

        tvActivitiesHeaderTitle = findViewById(R.id.tvActivitiesHeaderTitle)
        tvActivitiesHeaderDate = findViewById(R.id.tvActivitiesHeaderDate)
    }

    private fun setupDataFromIntent() {
        val totalBudget = intent.getStringExtra("EXTRA_TOTAL_BUDGET") ?: "Rp 4.700.000"
        val tripDate = intent.getStringExtra("EXTRA_TANGGAL") ?: "24 Mar – 27 Mar 2026"
        val guests = intent.getStringExtra("EXTRA_GUESTS") ?: "2 Dewasa, 1 Anak"
        val transport = intent.getStringExtra("EXTRA_TRANSPORT") ?: "Garuda / Batik Air PP"

        val tvBudgetValue = findViewById<TextView>(R.id.tvBudgetValue)
        val tvOriginalBudgetValue = findViewById<TextView>(R.id.tvOriginalBudgetValue)
        val tvTripDateGuests = findViewById<TextView>(R.id.tvTripDateGuests)
        val tvTransportTitle = findViewById<TextView>(R.id.tvTransportTitle)

        tvOriginalBudgetValue?.paintFlags = (tvOriginalBudgetValue?.paintFlags ?: 0) or Paint.STRIKE_THRU_TEXT_FLAG

        if (tvBudgetValue != null) tvBudgetValue.text = totalBudget
        if (tvTripDateGuests != null) tvTripDateGuests.text = "$tripDate • $guests"
        if (tvTransportTitle != null) tvTransportTitle.text = transport
    }

    private fun setupListeners() {
        cvDay1.setOnClickListener {
            selectedDay = 1
            updateDayTabsUI()
        }

        cvDay2.setOnClickListener {
            selectedDay = 2
            updateDayTabsUI()
        }

        cvDay3.setOnClickListener {
            selectedDay = 3
            updateDayTabsUI()
        }

        cvDay4.setOnClickListener {
            selectedDay = 4
            updateDayTabsUI()
        }

        findViewById<ImageView>(R.id.btnShareRencana)?.setOnClickListener {
            shareItinerary()
        }

        findViewById<ImageView>(R.id.btnDownloadPdf)?.setOnClickListener {
            Toast.makeText(this, "📄 Unduh PDF Rencana Perjalanan dimulai...", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnChipSimpan)?.setOnClickListener {
            Toast.makeText(this, "📌 Rencana perjalanan berhasil disimpan!", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnChipUnduh)?.setOnClickListener {
            Toast.makeText(this, "📄 Menyiapkan unduhan PDF itinerary...", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnChipKirim)?.setOnClickListener {
            shareItinerary()
        }

        findViewById<Button>(R.id.btnChatGuide)?.setOnClickListener {
            val intent = Intent(this, ChatbotActivity::class.java)
            startActivity(intent)
        }

        findViewById<TextView>(R.id.btnNavAct1)?.setOnClickListener {
            openMaps("LRT Stasiun Bandara Palembang")
        }

        findViewById<TextView>(R.id.btnMapAct3)?.setOnClickListener {
            openMaps("Pempek Candy Riverside Palembang")
        }

        findViewById<TextView>(R.id.btnMapAct4)?.setOnClickListener {
            openMaps("Jembatan Ampera Palembang")
        }

        findViewById<Button>(R.id.btnEditRute)?.setOnClickListener {
            Toast.makeText(this, "⚡ Membuka mode penyesuaian rute AI...", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateDayTabsUI() {
        val activeBg = androidx.core.content.ContextCompat.getColor(this, R.color.navy_card)
        val inactiveBg = androidx.core.content.ContextCompat.getColor(this, R.color.bg_card)

        val activeHeaderColor = Color.parseColor("#FFBF0C")
        val inactiveHeaderColor = androidx.core.content.ContextCompat.getColor(this, R.color.text_muted)

        val activeTitleColor = Color.WHITE
        val inactiveTitleColor = androidx.core.content.ContextCompat.getColor(this, R.color.text_primary)

        val activeSubColor = Color.parseColor("#B0BEC5")
        val inactiveSubColor = androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary)

        // Reset all tabs
        setDayTabStyle(cvDay1, tvDay1Header, tvDay1Title, tvDay1Sub, false, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
        setDayTabStyle(cvDay2, tvDay2Header, tvDay2Title, tvDay2Sub, false, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
        setDayTabStyle(cvDay3, tvDay3Header, tvDay3Title, tvDay3Sub, false, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
        setDayTabStyle(cvDay4, tvDay4Header, tvDay4Title, tvDay4Sub, false, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)

        when (selectedDay) {
            1 -> {
                setDayTabStyle(cvDay1, tvDay1Header, tvDay1Title, tvDay1Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 1: Kedatangan & Sunset Musi"
                tvActivitiesHeaderDate.text = "Senin, 24 Mar"
            }
            2 -> {
                setDayTabStyle(cvDay2, tvDay2Header, tvDay2Title, tvDay2Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 2: Sriwijaya & Candi Tour"
                tvActivitiesHeaderDate.text = "Selasa, 25 Mar"
            }
            3 -> {
                setDayTabStyle(cvDay3, tvDay3Header, tvDay3Title, tvDay3Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 3: Pempek & Sentra Songket"
                tvActivitiesHeaderDate.text = "Rabu, 26 Mar"
            }
            4 -> {
                setDayTabStyle(cvDay4, tvDay4Header, tvDay4Title, tvDay4Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 4: Benteng & Pulang CGK"
                tvActivitiesHeaderDate.text = "Kamis, 27 Mar"
            }
        }
    }

    private fun setDayTabStyle(
        card: CardView,
        header: TextView,
        title: TextView,
        sub: TextView,
        isActive: Boolean,
        activeBg: Int,
        inactiveBg: Int,
        activeHeaderColor: Int,
        inactiveHeaderColor: Int,
        activeTitleColor: Int,
        inactiveTitleColor: Int,
        activeSubColor: Int,
        inactiveSubColor: Int
    ) {
        card.setCardBackgroundColor(if (isActive) activeBg else inactiveBg)
        card.cardElevation = if (isActive) 6f else 2f
        header.setTextColor(if (isActive) activeHeaderColor else inactiveHeaderColor)
        title.setTextColor(if (isActive) activeTitleColor else inactiveTitleColor)
        sub.setTextColor(if (isActive) activeSubColor else inactiveSubColor)
    }

    private fun shareItinerary() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "✨ Rencana Perjalanan SumselTrip AI\n\nRute: CGK ➔ PLM\nBudget: Rp 4.700.000 (4H3M)\nAktivitas: Pesona Sungai Musi, Pempek Riverside, Sunset Ampera!\n\nLihat selengkapnya di aplikasi SumselTrip."
            )
        }
        startActivity(Intent.createChooser(shareIntent, "Bagikan Rencana Perjalanan"))
    }

    private fun openMaps(query: String) {
        try {
            val gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(query)))
                startActivity(browserIntent)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Membuka lokasi: $query", Toast.LENGTH_SHORT).show()
        }
    }
}
