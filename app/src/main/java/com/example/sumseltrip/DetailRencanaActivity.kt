package com.example.sumseltrip

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class DetailRencanaActivity : AppCompatActivity() {

    private lateinit var cvDay1: CardView
    private lateinit var cvDay2: CardView
    private lateinit var cvDay3: CardView
    private lateinit var cvDay4: CardView

    private val wisataRepository = WisataRepository()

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
    private var destinationName = "Palembang"
    private var originName = "Jakarta"
    private var transportName = "Pesawat PP"
    private var penginapanType = "Hotel Berbintang"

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
        transportName = intent.getStringExtra("EXTRA_TRANSPORT") ?: "Pesawat PP"
        originName = intent.getStringExtra("EXTRA_ORIGIN") ?: "Jakarta"
        destinationName = intent.getStringExtra("EXTRA_DESTINATION") ?: "Palembang"
        val duration = intent.getStringExtra("EXTRA_DURATION") ?: "3 Malam"
        penginapanType = intent.getStringExtra("EXTRA_PENGINAPAN") ?: "Hotel Berbintang"
        val budgetTarget = intent.getStringExtra("EXTRA_BUDGET_TARGET") ?: ""
        val seasonNote = intent.getStringExtra("EXTRA_SEASON_NOTE") ?: ""

        val tvBudgetValue = findViewById<TextView>(R.id.tvBudgetValue)
        val tvOriginalBudgetValue = findViewById<TextView>(R.id.tvOriginalBudgetValue)
        val tvTripDateGuests = findViewById<TextView>(R.id.tvTripDateGuests)
        val tvCodeOrigin = findViewById<TextView>(R.id.tvCodeOrigin)
        val tvCodeDestination = findViewById<TextView>(R.id.tvCodeDestination)
        val tvBadgeItinerary = findViewById<TextView>(R.id.tvBadgeItinerary)
        val tvHeaderTitle = findViewById<TextView>(R.id.tvHeaderTitle)
        val tvHotelTitle = findViewById<TextView>(R.id.tvHotelTitle)
        val tvHotelDetails = findViewById<TextView>(R.id.tvHotelDetails)
        val tvSmartRouteTitle = findViewById<TextView>(R.id.tvSmartRouteTitle)
        val tvSmartRouteTip = findViewById<TextView>(R.id.tvSmartRouteTip)

        tvOriginalBudgetValue?.paintFlags = (tvOriginalBudgetValue?.paintFlags ?: 0) or Paint.STRIKE_THRU_TEXT_FLAG

        if (tvBudgetValue != null) tvBudgetValue.text = totalBudget
        if (tvOriginalBudgetValue != null && budgetTarget.isNotEmpty()) tvOriginalBudgetValue.text = "Target: Rp $budgetTarget"
        if (tvTripDateGuests != null) tvTripDateGuests.text = "$tripDate • $guests • $duration"

        if (tvCodeOrigin != null) {
            tvCodeOrigin.text = originName.take(3).uppercase()
        }
        if (tvCodeDestination != null) {
            tvCodeDestination.text = destinationName.take(3).uppercase()
        }
        if (tvBadgeItinerary != null) {
            tvBadgeItinerary.text = "AI Curated Itinerary • $duration • $transportName"
        }
        if (tvHeaderTitle != null) tvHeaderTitle.text = "Rencana: $destinationName"

        if (tvHotelTitle != null) {
            tvHotelTitle.text = "$penginapanType di $destinationName"
        }
        if (tvHotelDetails != null) {
            tvHotelDetails.text = "Akomodasi terpilih di wilayah $destinationName dengan fasilitas nyaman dan strategis."
        }
        if (tvSmartRouteTitle != null) {
            tvSmartRouteTitle.text = "Rute Pintar Perjalanan $originName ➔ $destinationName"
        }
        if (tvSmartRouteTip != null) {
            tvSmartRouteTip.text = "Tips AI: Pastikan reservasi tempat dan tiket transportasi $transportName dilakukan lebih awal untuk estimasi budget $totalBudget."
        }

        if (seasonNote.isNotEmpty()) {
            Toast.makeText(this, seasonNote, Toast.LENGTH_LONG).show()
        }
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
            lifecycleScope.launch {
                val totalBudget = intent.getStringExtra("EXTRA_TOTAL_BUDGET") ?: "Rp 4.700.000"
                val tripDate = intent.getStringExtra("EXTRA_TANGGAL") ?: "24 Mar – 27 Mar 2026"
                val guests = intent.getStringExtra("EXTRA_GUESTS") ?: "2 Dewasa, 1 Anak"
                val transport = intent.getStringExtra("EXTRA_TRANSPORT") ?: "Pesawat PP"
                val tujuan = intent.getStringExtra("EXTRA_DESTINATION") ?: "Palembang"

                val uid = wisataRepository.getCurrentUserUid()
                if (uid == null) {
                    Toast.makeText(this@DetailRencanaActivity, "Silakan login terlebih dahulu untuk menyimpan jadwal.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                Toast.makeText(this@DetailRencanaActivity, "Menyimpan jadwal ke Cloud...", Toast.LENGTH_SHORT).show()
                val result = wisataRepository.saveItinerary(totalBudget, tripDate, guests, transport, tujuan)
                if (result.isSuccess) {
                    AlertDialog.Builder(this@DetailRencanaActivity)
                        .setTitle("Jadwal Tersimpan 🎉")
                        .setMessage("Rencana perjalanan berhasil disimpan ke akun Cloud Anda!")
                        .setPositiveButton("OK", null)
                        .show()
                } else {
                    val err = result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan jadwal."
                    Toast.makeText(this@DetailRencanaActivity, "Gagal simpan: $err", Toast.LENGTH_LONG).show()
                }
            }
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
            openMaps("Wisata $destinationName Sumatera Selatan")
        }

        findViewById<TextView>(R.id.btnMapAct3)?.setOnClickListener {
            openMaps("Kuliner Khas $destinationName")
        }

        findViewById<TextView>(R.id.btnMapAct4)?.setOnClickListener {
            openMaps("Pusat Oleh-oleh $destinationName")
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

        // Update Tab sub-titles dynamically based on destination
        tvDay1Header.text = "HARI 1"
        tvDay1Title.text = "Kedatangan & Check-in"
        tvDay1Sub.text = destinationName

        tvDay2Header.text = "HARI 2"
        tvDay2Title.text = "Eksplorasi Utama"
        tvDay2Sub.text = destinationName

        tvDay3Header.text = "HARI 3"
        tvDay3Title.text = "Wisata Alam & Kuliner"
        tvDay3Sub.text = destinationName

        tvDay4Header.text = "HARI 4"
        tvDay4Title.text = "Oleh-oleh & Pulang"
        tvDay4Sub.text = originName

        when (selectedDay) {
            1 -> {
                setDayTabStyle(cvDay1, tvDay1Header, tvDay1Title, tvDay1Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 1: Perjalanan & Kedatangan di $destinationName"
                tvActivitiesHeaderDate.text = "Hari Pertama"
            }
            2 -> {
                setDayTabStyle(cvDay2, tvDay2Header, tvDay2Title, tvDay2Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 2: Eksplorasi Destinasi Utama $destinationName"
                tvActivitiesHeaderDate.text = "Hari Kedua"
            }
            3 -> {
                setDayTabStyle(cvDay3, tvDay3Header, tvDay3Title, tvDay3Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 3: Petualangan Alam & Kuliner Khas $destinationName"
                tvActivitiesHeaderDate.text = "Hari Ketiga"
            }
            4 -> {
                setDayTabStyle(cvDay4, tvDay4Header, tvDay4Title, tvDay4Sub, true, activeBg, inactiveBg, activeHeaderColor, inactiveHeaderColor, activeTitleColor, inactiveTitleColor, activeSubColor, inactiveSubColor)
                tvActivitiesHeaderTitle.text = "Aktivitas Hari 4: Berburu Oleh-oleh & Kepulangan ke $originName"
                tvActivitiesHeaderDate.text = "Hari Terakhir"
            }
        }

        populateDynamicActivities(destinationName, selectedDay)
    }

    private fun populateDynamicActivities(destinasi: String, day: Int) {
        val cardAct1 = findViewById<CardView>(R.id.cardAct1)
        val cardAct2 = findViewById<CardView>(R.id.cardAct2)
        val cardAct3 = findViewById<CardView>(R.id.cardAct3)
        val cardAct4 = findViewById<CardView>(R.id.cardAct4)

        fun updateCardDetailed(
            card: CardView?,
            time: String,
            tag: String,
            title: String,
            desc: String,
            costText: String
        ) {
            if (card == null) return
            val textViews = card.findTextViews()
            if (textViews.size >= 5) {
                textViews[0].text = time
                textViews[1].text = tag
                textViews[2].text = title
                textViews[3].text = desc
                textViews[4].text = costText
            } else if (textViews.size >= 4) {
                textViews[0].text = time
                textViews[1].text = tag
                textViews[2].text = title
                textViews[3].text = desc
            }
        }

        when (day) {
            1 -> {
                val transportCostLabel = "Transportasi: $transportName ($originName ➔ $destinasi)"
                val checkinCostLabel = "Akomodasi: $penginapanType Terkonfirmasi"
                val kulinerCostLabel = "Kuliner: Estimasi Rp 75.000 / orang"

                updateCardDetailed(cardAct1, "08:00 WIB", "Perjalanan", "Berangkat dari $originName", "Perjalanan menggunakan $transportName menuju wilayah $destinasi, Sumatera Selatan.", transportCostLabel)
                updateCardDetailed(cardAct2, "13:00 WIB", "Check-in", "Tiba & Check-in Akomodasi", "Penyambutan lokal di $destinasi dan proses check-in di $penginapanType.", checkinCostLabel)
                updateCardDetailed(cardAct3, "16:00 WIB", "Wisata Sore", "Eksplorasi Santai Sore Hari", "Menikmati pemandangan sore pertama dan suasana sekitar pusat $destinasi.", "Tiket masuk / Free")
                updateCardDetailed(cardAct4, "19:00 WIB", "Makan Malam", "Makan Malam Menu Khas Lokal", "Menikmati santap malam bersama di restoran pilihan terbaik di $destinasi.", kulinerCostLabel)
            }
            2 -> {
                updateCardDetailed(cardAct1, "08:30 WIB", "Eksplorasi", "Kunjungan Destinasi Utama $destinasi", "Mengunjungi spot utama dan landmark terkenal di $destinasi dengan pendampingan tour guide lokal.", "Tiket & Guide")
                updateCardDetailed(cardAct2, "12:30 WIB", "Makan Siang", "Wisata Kuliner Siang", "Menikmati hidangan lezat dan khas daerah setempat.", "Estimasi: Rp 100.000")
                updateCardDetailed(cardAct3, "15:30 WIB", "Spot Foto", "Sesi Foto & Panorama Alam", "Mengabadikan momen terbaik di spot foto terindah di $destinasi.", "Spot foto utama")
                updateCardDetailed(cardAct4, "19:30 WIB", "Malam Hari", "Santap Malam & Istirahat", "Menikmati suasana malam yang tenang di penginapan.", "Akomodasi")
            }
            3 -> {
                updateCardDetailed(cardAct1, "08:00 WIB", "Petualangan", "Petualangan Alam & Wisata Outdoor", "Menjelajahi keindahan alam terbuka, air terjun, atau perbukitan sekitar $destinasi.", "Aktivitas Outdoor")
                updateCardDetailed(cardAct2, "12:00 WIB", "Istirahat", "Makan Siang Tradisional", "Santap siang santai di restoran bernuansa alam.", "Estimasi: Rp 90.000")
                updateCardDetailed(cardAct3, "15:00 WIB", "Rekreasi", "Wahana & Santai Sore", "Bersantai menikmati udara segar dan fasilitas rekreasi di $destinasi.", "Tiket wahana")
                updateCardDetailed(cardAct4, "19:30 WIB", "Malam Keakraban", "Malam Keakraban & Acara Bebas", "Makan malam santai bersama keluarga atau rombongan.", "Kuliner malam")
            }
            4 -> {
                updateCardDetailed(cardAct1, "08:00 WIB", "Persiapan", "Sarapan & Check-out", "Sarapan pagi di akomodasi, packing bagasi, dan proses check-out hotel.", "Selesai akomodasi")
                updateCardDetailed(cardAct2, "10:00 WIB", "Oleh-oleh", "Berburu Souvenir & Khas $destinasi", "Membeli oleh-oleh dan suvenir khas daerah untuk dibawa pulang ke $originName.", "Belanja oleh-oleh")
                updateCardDetailed(cardAct3, "13:00 WIB", "Kepulangan", "Perjalanan Pulang ke $originName", "Menuju stasiun/bandara keberangkatan menggunakan $transportName.", "Transportasi pulang")
                updateCardDetailed(cardAct4, "18:00 WIB", "Tiba", "Tiba Kembali di $originName", "Perjalanan liburan SumselTrip selesai dengan selamat dan berkesan.", "Selesai")
            }
        }
    }

    private fun ViewGroup.findTextViews(): List<TextView> {
        val list = mutableListOf<TextView>()
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child is TextView) {
                list.add(child)
            } else if (child is ViewGroup) {
                list.addAll(child.findTextViews())
            }
        }
        return list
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
        val totalBudget = intent.getStringExtra("EXTRA_TOTAL_BUDGET") ?: "Rp 4.700.000"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "✨ Rencana Perjalanan SumselTrip AI\n\nTujuan: $destinationName\nAsal: $originName\nTotal Estimasi Budget: $totalBudget\n\nDisusun otomatis oleh Asisten AI SumselTrip."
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
