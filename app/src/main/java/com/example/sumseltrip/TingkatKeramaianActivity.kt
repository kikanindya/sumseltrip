package com.example.sumseltrip

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TingkatKeramaianActivity : AppCompatActivity() {

    private lateinit var wisataId: String

    data class CommentItem(
        val nama: String,
        val waktu: String,
        val isi: String,
        val avatarRes: Int
    )

    data class KeramaianData(
        val judul: String,
        val lokasi: String,
        val rating: String,
        val imageRes: Int,
        val kondisiStatus: String,
        val statusColorInt: Int,
        val indicatorColorInt: Int,
        val pengunjungCount: String,
        val saranWaktu: String,
        val saranDeskripsi: String,
        val komentar1: CommentItem,
        val komentar2: CommentItem,
        val trendPoints: FloatArray = floatArrayOf(0.70f, 0.40f, 0.45f, 0.25f, 0.15f, 0.45f, 0.50f)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tingkat_keramaian)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainKeramaian)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val topBar = findViewById<View>(R.id.topBarKeramaian)
            topBar?.setPadding(
                topBar.paddingLeft,
                systemBars.top,
                topBar.paddingRight,
                topBar.paddingBottom
            )
            val params = topBar?.layoutParams
            if (params != null) {
                val density = resources.displayMetrics.density
                params.height = (56 * density).toInt() + systemBars.top
                topBar.layoutParams = params
            }
            insets
        }

        val rawId = intent.getStringExtra("WISATA_ID") ?: intent.getStringExtra("EXTRA_WISATA_NAMA")
        wisataId = normalizeWisataId(rawId)

        findViewById<ImageView>(R.id.btnBackKeramaian)?.setOnClickListener {
            finish()
        }

        findViewById<ImageView>(R.id.btnPemanduHeader)?.setOnClickListener {
            val intent = Intent(this, PemanduActivity::class.java)
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.btnRobotAi)?.setOnClickListener {
            Toast.makeText(this, "Fitur Asisten AI Keramaian aktif!", Toast.LENGTH_SHORT).show()
        }

        setupKontribusiButtons()
        tampilkanDataKeramaian()
    }

    private fun normalizeWisataId(rawId: String?): String {
        if (rawId == null) return "kebun_teh"
        val lower = rawId.lowercase().trim()
        return when {
            lower.contains("besak") -> "bukit_besak"
            lower.contains("shuji") -> "danau_shuji"
            lower.contains("dempo") || lower == "1" -> "gunung_dempo"
            lower.contains("teh") -> "kebun_teh"
            lower.contains("kemaro") || lower == "5" -> "pulau_kemaro"
            lower.contains("maung") -> "curup_maung"
            lower.contains("ranau") || lower == "3" -> "danau_ranau"
            lower.contains("sembilang") -> "taman_nasional_sembilang"
            else -> "kebun_teh"
        }
    }

    private fun setupKontribusiButtons() {
        val btnSepi = findViewById<TextView>(R.id.btnKontribusiSepi)
        val btnSedang = findViewById<TextView>(R.id.btnKontribusiSedang)
        val btnRamai = findViewById<TextView>(R.id.btnKontribusiRamai)
        val btnSangatRamai = findViewById<TextView>(R.id.btnKontribusiSangatRamai)

        val buttons = listOf(
            btnSepi to "Sepi",
            btnSedang to "Sedang",
            btnRamai to "Ramai",
            btnSangatRamai to "Sangat Ramai"
        )

        fun highlightSelected(selectedBtn: TextView?) {
            buttons.forEach { (btn, _) ->
                if (btn == selectedBtn) {
                    btn?.setBackgroundResource(R.drawable.bg_button_yellow)
                    btn?.setTextColor("#0F172A".toColorInt())
                } else {
                    btn?.setBackgroundResource(R.drawable.bg_badge_yellow_soft)
                    btn?.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.text_tip_box))
                }
            }
        }

        buttons.forEach { (btn, statusText) ->
            btn?.setOnClickListener {
                highlightSelected(btn)
                Toast.makeText(
                    this,
                    "Terima kasih! Laporan kondisi '$statusText' berhasil dikirim.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun tampilkanDataKeramaian() {
        val data = when (wisataId) {
            "kebun_teh" -> KeramaianData(
                judul = "Kebun Teh Pagar Alam",
                lokasi = "📍 Pagar Alam, Sumatera Selatan",
                rating = "⭐ 4.9",
                imageRes = R.drawable.img_gunung_dempo,
                kondisiStatus = "Sedang",
                statusColorInt = "#D97706".toColorInt(),
                indicatorColorInt = "#FFB74D".toColorInt(),
                pengunjungCount = "~1,240 Pengunjung",
                saranWaktu = "✨ 06:00 AM",
                saranDeskripsi = "Paling Sepi & Sejuk",
                komentar1 = CommentItem(
                    nama = "Siti Rahma",
                    waktu = "10 menit yang lalu",
                    isi = "\"Antrian di pos retribusi cukup lancar, tapi di area spot foto utama mulai ramai pengunjung. Sebaiknya datang sebelum jam 8 pagi untuk menikmati kabut tipis.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                ),
                komentar2 = CommentItem(
                    nama = "Budi Santoso",
                    waktu = "45 menit yang lalu",
                    isi = "\"Udara pagi sangat sejuk dan segar. Pengunjung masih tingkat sedang, sangat nyaman untuk jalan-jalan santai dan foto-foto bersama keluarga.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                )
            )
            "bukit_besak" -> KeramaianData(
                judul = "Bukit Besak Lahat",
                lokasi = "📍 Lahat, Sumatera Selatan",
                rating = "⭐ 4.9",
                imageRes = R.drawable.img_bukit_besak,
                kondisiStatus = "Sepi",
                statusColorInt = "#16A34A".toColorInt(),
                indicatorColorInt = "#4ADE80".toColorInt(),
                pengunjungCount = "~450 Pengunjung",
                saranWaktu = "✨ 05:30 AM",
                saranDeskripsi = "Sunrise & Lautan Awan",
                komentar1 = CommentItem(
                    nama = "Rian Kurniawan",
                    waktu = "20 menit yang lalu",
                    isi = "\"Area camping puncak masih tergolong sepi pagi ini. Jalur pendakian lancar dan pemandangan lautan awannya sangat jernih.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                ),
                komentar2 = CommentItem(
                    nama = "Maya Sari",
                    waktu = "1 jam yang lalu",
                    isi = "\"Pemandangan alam dari puncak Bukit Besak indah sekali. Pengunjung belum begitu padat sehingga suasana mendaki sangat tenang.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                )
            )
            "danau_shuji" -> KeramaianData(
                judul = "Danau Shuji",
                lokasi = "📍 Muara Enim, Sumatera Selatan",
                rating = "⭐ 4.7",
                imageRes = R.drawable.img_danau_shuji,
                kondisiStatus = "Sedang",
                statusColorInt = "#D97706".toColorInt(),
                indicatorColorInt = "#FFB74D".toColorInt(),
                pengunjungCount = "~980 Pengunjung",
                saranWaktu = "✨ 08:00 AM",
                saranDeskripsi = "Paling Sepi & Rindang",
                komentar1 = CommentItem(
                    nama = "Andi Saputra",
                    waktu = "15 menit yang lalu",
                    isi = "\"Penyewaan saung dan perahu air cukup ramai lancar. Disarankan datang lebih pagi untuk mendapatkan saung di pinggir danau.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                ),
                komentar2 = CommentItem(
                    nama = "Dewi Lestari",
                    waktu = "50 menit yang lalu",
                    isi = "\"Suasana sekitar danau sangat menenangkan. Keramaian pengunjung masih tingkat sedang dan area spot foto masih leluasa.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                )
            )
            "gunung_dempo" -> KeramaianData(
                judul = "Gunung Dempo",
                lokasi = "📍 Pagar Alam, Sumatera Selatan",
                rating = "⭐ 4.9",
                imageRes = R.drawable.img_gunung_dempo,
                kondisiStatus = "Ramai",
                statusColorInt = "#EA580C".toColorInt(),
                indicatorColorInt = "#FB923C".toColorInt(),
                pengunjungCount = "~1,850 Pendaki",
                saranWaktu = "✨ 07:00 AM",
                saranDeskripsi = "Waktu Awal Pendakian",
                komentar1 = CommentItem(
                    nama = "Rizky Darmawan",
                    waktu = "30 menit yang lalu",
                    isi = "\"Pos pemeriksaan Kampung IV mulai dipadati rombongan pendaki. Jalur pendakian ramai dan pastikan surat kesehatan sudah siap.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                ),
                komentar2 = CommentItem(
                    nama = "Siti Aminah",
                    waktu = "1 jam yang lalu",
                    isi = "\"Jalur menuju Shelter 2 cukup banyak grup pendaki. Suasana cerah namun suhu udara puncak terasa sangat dingin.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                )
            )
            "pulau_kemaro" -> KeramaianData(
                judul = "Pulau Kemaro",
                lokasi = "📍 1 Ilir, Palembang, Sumatera Selatan",
                rating = "⭐ 4.5",
                imageRes = R.drawable.img_pulau_kemaro,
                kondisiStatus = "Sedang",
                statusColorInt = "#D97706".toColorInt(),
                indicatorColorInt = "#FFB74D".toColorInt(),
                pengunjungCount = "~750 Pengunjung",
                saranWaktu = "✨ 09:00 AM",
                saranDeskripsi = "Penyeberangan Lancar",
                komentar1 = CommentItem(
                    nama = "Hendra Kurniawan",
                    waktu = "25 menit yang lalu",
                    isi = "\"Penyeberangan perahu ketek di dermaga BKB lancar. Area Pagoda 9 lantai mulai ramai wisatawan tapi tetap tertib.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                ),
                komentar2 = CommentItem(
                    nama = "Maya Sari",
                    waktu = "2 jam yang lalu",
                    isi = "\"Angin di tengah Sungai Musi terasa sejuk. Pohon Cinta dan Klenteng Hok Tjing Rio sangat bagus untuk foto budaya.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                )
            )
            "curup_maung" -> KeramaianData(
                judul = "Curup Maung",
                lokasi = "📍 Lahat, Sumatera Selatan",
                rating = "⭐ 4.9",
                imageRes = R.drawable.img_curup_maung,
                kondisiStatus = "Sepi",
                statusColorInt = "#16A34A".toColorInt(),
                indicatorColorInt = "#4ADE80".toColorInt(),
                pengunjungCount = "~320 Pengunjung",
                saranWaktu = "✨ 08:30 AM",
                saranDeskripsi = "Trekking Nyaman & Segar",
                komentar1 = CommentItem(
                    nama = "Susi Susanti",
                    waktu = "40 menit yang lalu",
                    isi = "\"Jalur trekking ke dasar air terjun relatif sepi pagi ini. Gemuruh air terjun tirainya sungguh menakjubkan dan udaranya segar.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                ),
                komentar2 = CommentItem(
                    nama = "Bambang Perkasa",
                    waktu = "1.5 jam yang lalu",
                    isi = "\"Air sungai jernih dan tebing hijaunya sangat indah. Belum terlalu ramai orang sehingga pas untuk ambil video dan foto drone.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                )
            )
            "danau_ranau" -> KeramaianData(
                judul = "Danau Ranau",
                lokasi = "📍 OKU Selatan, Sumatera Selatan",
                rating = "⭐ 4.9",
                imageRes = R.drawable.img_danau_ranau,
                kondisiStatus = "Sedang",
                statusColorInt = "#D97706".toColorInt(),
                indicatorColorInt = "#FFB74D".toColorInt(),
                pengunjungCount = "~1,120 Pengunjung",
                saranWaktu = "✨ 07:00 AM",
                saranDeskripsi = "Danau Tenang & Bebas Ombak",
                komentar1 = CommentItem(
                    nama = "Sarah Alamsyah",
                    waktu = "12 menit yang lalu",
                    isi = "\"Penyeberangan perahu motor ke Pulau Marisa dan pemandian air panas teratur. Pemandangan Gunung Seminung terlihat gagah tanpa kabut.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                ),
                komentar2 = CommentItem(
                    nama = "Rian Dewangga",
                    waktu = "1 jam yang lalu",
                    isi = "\"Wahana air jetski dan banana boat ramai diminati pengunjung. Suasana pinggir danau sangat cocok untuk bersantai keluarga.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                )
            )
            "taman_nasional_sembilang" -> KeramaianData(
                judul = "Taman Nasional Sembilang",
                lokasi = "📍 Banyuasin, Sumatera Selatan",
                rating = "⭐ 4.9",
                imageRes = R.drawable.img_danau_shuji,
                kondisiStatus = "Sepi",
                statusColorInt = "#16A34A".toColorInt(),
                indicatorColorInt = "#4ADE80".toColorInt(),
                pengunjungCount = "~180 Pengunjung",
                saranWaktu = "✨ 06:30 AM",
                saranDeskripsi = "Pasang Perahu & Birdwatching",
                komentar1 = CommentItem(
                    nama = "Raka Pratama",
                    waktu = "18 menit yang lalu",
                    isi = "\"Susur kanal perahu di lorong mangrove alami sangat tenang pagi ini. Burung-burung pesisir migran mulai bermunculan di rawa.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                ),
                komentar2 = CommentItem(
                    nama = "Basuki",
                    waktu = "2 jam yang lalu",
                    isi = "\"Suasana zona konservasi sepi dan asri. Udara pesisir segar, sangat pas didampingi petugas balai atau guide lokal.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                )
            )
            else -> KeramaianData(
                judul = "Kebun Teh Pagar Alam",
                lokasi = "📍 Pagar Alam, Sumatera Selatan",
                rating = "⭐ 4.9",
                imageRes = R.drawable.img_gunung_dempo,
                kondisiStatus = "Sedang",
                statusColorInt = "#D97706".toColorInt(),
                indicatorColorInt = "#FFB74D".toColorInt(),
                pengunjungCount = "~1,240 Pengunjung",
                saranWaktu = "✨ 06:00 AM",
                saranDeskripsi = "Paling Sepi & Sejuk",
                komentar1 = CommentItem(
                    nama = "Siti Rahma",
                    waktu = "10 menit yang lalu",
                    isi = "\"Antrian di pos retribusi cukup lancar, tapi di area spot foto utama mulai ramai pengunjung. Sebaiknya datang sebelum jam 8 pagi.\"",
                    avatarRes = R.drawable.img_pemandu_siti
                ),
                komentar2 = CommentItem(
                    nama = "Budi Santoso",
                    waktu = "45 menit yang lalu",
                    isi = "\"Udara pagi sangat sejuk dan segar. Pengunjung masih tingkat sedang, sangat nyaman untuk jalan-jalan santai.\"",
                    avatarRes = R.drawable.img_pemandu_andi
                )
            )
        }

        // 1. Populasi Hero Card
        findViewById<ImageView>(R.id.imgHeaderWisata)?.setImageResource(data.imageRes)
        findViewById<TextView>(R.id.tvJudulWisata)?.text = data.judul
        findViewById<TextView>(R.id.tvLokasiWisata)?.text = data.lokasi
        findViewById<TextView>(R.id.tvRatingWisata)?.text = data.rating

        // 2. Populasi Kondisi & Saran
        findViewById<TextView>(R.id.tvKondisiStatus)?.apply {
            text = data.kondisiStatus
            setTextColor(data.statusColorInt)
        }
        findViewById<TextView>(R.id.tvPengunjungCount)?.text = data.pengunjungCount
        findViewById<View>(R.id.viewStatusIndicator)?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(data.indicatorColorInt)
        }

        findViewById<TextView>(R.id.tvSaranWaktu)?.text = data.saranWaktu
        findViewById<TextView>(R.id.tvSaranDeskripsi)?.text = data.saranDeskripsi

        // 3. Populasi Komentar Terkini
        val k1 = data.komentar1
        findViewById<ImageView>(R.id.imgAvatarKomentar1)?.setImageResource(k1.avatarRes)
        findViewById<TextView>(R.id.tvNamaKomentar1)?.text = k1.nama
        findViewById<TextView>(R.id.tvWaktuKomentar1)?.text = k1.waktu
        findViewById<TextView>(R.id.tvIsiKomentar1)?.text = k1.isi

        val k2 = data.komentar2
        findViewById<ImageView>(R.id.imgAvatarKomentar2)?.setImageResource(k2.avatarRes)
        findViewById<TextView>(R.id.tvNamaKomentar2)?.text = k2.nama
        findViewById<TextView>(R.id.tvWaktuKomentar2)?.text = k2.waktu
        findViewById<TextView>(R.id.tvIsiKomentar2)?.text = k2.isi

        // 4. Populasi Tren Keramaian Chart
        findViewById<CrowdChartView>(R.id.crowdChartView)?.setPoints(data.trendPoints)
    }
}
