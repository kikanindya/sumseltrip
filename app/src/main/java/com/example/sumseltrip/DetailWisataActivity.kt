package com.example.sumseltrip

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetailWisataActivity : AppCompatActivity() {

    private lateinit var wisataId: String

    data class ReviewItem(
        val inisial: String,
        val nama: String,
        val waktu: String,
        val isi: String,
        val photos: List<Int> = emptyList(),
        val like: String = "👍 24"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_wisata)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val btnBack = findViewById<View>(R.id.btnBack)
            val btnFavorite = findViewById<View>(R.id.btnFavorite)

            val density = resources.displayMetrics.density
            val initialMargin = (20 * density).toInt()
            (btnBack?.layoutParams as? ViewGroup.MarginLayoutParams)?.topMargin = systemBars.top + initialMargin
            (btnFavorite?.layoutParams as? ViewGroup.MarginLayoutParams)?.topMargin = systemBars.top + initialMargin

            insets
        }

        val rawId = intent.getStringExtra("WISATA_ID") ?: intent.getStringExtra("EXTRA_WISATA_NAMA")
        wisataId = normalizeWisataId(rawId)

        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        setupFavoriteButton()
        tampilkanDetailWisata()

        findViewById<Button>(R.id.btnKeramaian)?.setOnClickListener {
            val intent = Intent(this, TingkatKeramaianActivity::class.java)
            intent.putExtra("WISATA_ID", wisataId)
            startActivity(intent)
        }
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
            lower.contains("serelo") || lower == "2" -> "bukit_serelo"
            lower.contains("sembilang") -> "taman_nasional_sembilang"
            else -> "kebun_teh"
        }
    }

    private fun setupFavoriteButton() {
        val btnFavorite = findViewById<View>(R.id.btnFavorite)
        val ivFavorite = findViewById<ImageView>(R.id.ivFavorite)

        fun updateFavoriteUI(isFav: Boolean) {
            if (isFav) {
                ivFavorite?.setImageResource(R.drawable.ic_heart_filled)
                ivFavorite?.imageTintList = ColorStateList.valueOf("#EF4444".toColorInt())
            } else {
                ivFavorite?.setImageResource(R.drawable.ic_heart_outline)
                ivFavorite?.imageTintList = ColorStateList.valueOf(Color.WHITE)
            }
        }

        var isFav = FavoritManager.isFavorite(this, wisataId)
        updateFavoriteUI(isFav)

        val toggleAction = View.OnClickListener {
            isFav = FavoritManager.toggleFavorite(this, wisataId)
            updateFavoriteUI(isFav)
            val msg = if (isFav) "Berhasil ditambahkan ke Favorit ❤️" else "Dihapus dari Favorit"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        btnFavorite?.setOnClickListener(toggleAction)
        ivFavorite?.setOnClickListener(toggleAction)
    }

    private fun tampilkanDetailWisata() {
        when (wisataId) {
            "kebun_teh" -> tampilkanKebunTeh()
            "bukit_besak" -> tampilkanBukitBesak()
            "danau_shuji" -> tampilkanDanauShuji()
            "gunung_dempo" -> tampilkanGunungDempo()
            "pulau_kemaro" -> tampilkanPulauKemaro()
            "curup_maung" -> tampilkanCurupMaung()
            "danau_ranau" -> tampilkanDanauRanau()
            "bukit_serelo" -> tampilkanBukitSerelo()
            "taman_nasional_sembilang" -> tampilkanTamanNasionalSembilang()
            else -> tampilkanKebunTeh()
        }
    }

    // ==========================================
    // 1. KEBUN TEH
    // ==========================================
    private fun tampilkanKebunTeh() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_gunung_dempo)

        isiInformasi(
            rating = "★ 4.9 (1.2k Review)",
            judul = "Kebun Teh",
            lokasi = "📍 Pagar Alam, Sumatera Selatan",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ Rp5.000 - Rp20.000",
            deskripsi = "Kebun Teh Pagar Alam merupakan perkebunan teh luas di kaki Gunung Dempo dengan pemandangan hijau yang indah dan udara sejuk. Tempat ini cocok untuk bersantai, berfoto, dan menikmati suasana alam yang asri.",
            infoKiri = "✔ Konfirmasi instan\nE-tiket langsung aktif",
            infoKanan = "🛡 Non-refundable\nSesudah hari ditukar",
            tips = "Dianjurkan datang saat pagi hari sebelum pukul 08.00 untuk menikmati panorama kabut tipis dan udara sejuk lereng Gunung Dempo."
        )

        isiPenginapan(
            nama1 = "Dempo Highland Glamping", lokasi1 = "📍 Kampung II, Gunung Dempo", kamar1 = "8 Kamar, 4 Orang", img1 = R.drawable.img_glamping,
            nama2 = "Villa Rumah Terbuka", lokasi2 = "📍 Jl. Laskar Wanita Mentri", kamar2 = "2 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🪂 Wahana di Sekitar Kebun Teh",
            nama1 = "Flying Fox", desc1 = "Berada di atas ketinggian 100 meter melintasi kebun teh", img1 = R.drawable.img_flying_fox,
            nama2 = "Sepeda Gantung", img2 = R.drawable.img_sepeda_gantung,
            nama3 = "Kereta Wisata", img3 = R.drawable.img_kereta_api
        )

        isiUlasanList(
            ratingUlasan = "★ 4.9 (126)", skorBesar = "4.9", totalLabel = "126 ULASAN",
            ulasanList = listOf(
                ReviewItem("BS", "Budi Santoso", "2 hari yang lalu", "Udara sejuk dan pemandangan hamparan tehnya bikin betah bersantai bersama keluarga.", listOf(R.drawable.img_gunung_dempo, R.drawable.img_glamping), "👍 24"),
                ReviewItem("SA", "Siti Aminah", "1 minggu yang lalu", "Pengalaman yang sangat berkesan berkunjung ke sini bersama keluarga.", emptyList(), "👍 15")
            )
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 2. BUKIT BESAK (Figma node-id=1261-1261)
    // ==========================================
    private fun tampilkanBukitBesak() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_bukit_besak)

        isiInformasi(
            rating = "★ 4.9 (1.2k Review)",
            judul = "Bukit Besak",
            lokasi = "📍 Lahat, Sumatera Selatan",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ 5rb",
            deskripsi = "Bukit Besak Lahat adalah permata tersembunyi di Sumatera Selatan. Tempat ini menawarkan pesona alam yang memukau. Dengan tinggi yang menjulang dan panorama alam hijau, bukit ini menjadi destinasi favorit bagi para pecinta alam.",
            infoKiri = "⛰️ Jalur Pendakian\nMedan menanjak, cocok untuk pemula",
            infoKanan = "☁️ Spot Lautan Awan\nHamparan kabut dan awan pagi",
            tips = "Dianjurkan berangkat mendaki pada sore hari atau dini hari dan menggunakan alas kaki yang nyaman serta tidak licin agar perjalanan menuju puncak lebih aman."
        )

        isiPenginapan(
            nama1 = "Lematang Riverside Glamping", lokasi1 = "📍 Cempaka Raya", kamar1 = "6 Kamar", img1 = R.drawable.img_glamping,
            nama2 = "Hotel Santika", lokasi2 = "📍 Jl. Lubuk Beringin 138, Bandara Lahat", kamar2 = "20 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🥾 Wahana di Sekitar Bukit Besak",
            nama1 = "Jembatan Love", desc1 = "Jembatan gantung berlatar belakang bukit hijau, dan suasana malam hari yang memenangkan", img1 = R.drawable.img_bukit_besak,
            nama2 = "ATV", img2 = R.drawable.img_hero_section,
            nama3 = "Area Camping", img3 = R.drawable.img_glamping
        )

        isiUlasanList(
            ratingUlasan = "★ 4.8 (124)", skorBesar = "4.8", totalLabel = "124 ULASAN",
            ulasanList = listOf(
                ReviewItem("RK", "Rian Kurniawan", "2 hari yang lalu", "Pengalaman pertama camping di Bukit Besak yang tidak terlupakan. Suasananya sangat tenang, cocok untuk melepas penat dari keramaian kota. Penduduk lokal di sekitar juga sangat ramah dan membantu para pendaki.", listOf(R.drawable.img_bukit_besak, R.drawable.img_glamping), "👍 24"),
                ReviewItem("MS", "Maya Sari", "1 minggu yang lalu", "Tempatnya sangat asri dan bersih. Jalur pendakian sudah tertata dengan cukup baik. Udara di atas sangat segar dan dingin, jadi jangan lupa bawa jaket tebal. Pemandangan ke arah Gunung Dempo dari sini juga sangat cantik.", listOf(R.drawable.img_gunung_dempo, R.drawable.img_hero_section), "👍 24")
            )
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 3. DANAU SHUJI (Figma node-id=1261-1888)
    // ==========================================
    private fun tampilkanDanauShuji() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_danau_shuji)

        isiInformasi(
            rating = "★ 4.7 (1k Review)",
            judul = "Danau Shuji",
            lokasi = "📍 Muara Enim, Sumatera Selatan",
            jam = "🕒 Setiap hari : sekitar pukul 08.00 - 17.00",
            harga = "🎟️ 10rb",
            deskripsi = "Wisata buatan yang cukup populer. Danau ini menawarkan suasana tenang dengan pemandangan air yang luas, dikelilingi oleh pepohonan hijau dan udara sejuk.",
            infoKiri = "⛵ Akses Penyeberangan\nMenuju pulau/saung tengah danau",
            infoKanan = "📸 Spot Foto Ekstrem\nWahana sepeda terbang di atas danau",
            tips = "Disarankan datang pada sore hari menjelang matahari terbenam agar cuaca di tengah sungai Musi tidak terlalu terik dan pemandangan kota Palembang terlihat lebih indah"
        )

        isiPenginapan(
            nama1 = "Resort Bukit Barisan", lokasi1 = "📍 Penyangdingan, Tj. Agung", kamar1 = "7 Kamar, 2-8 Orang", img1 = R.drawable.img_glamping,
            nama2 = "Hotel Griya Sintesa Enim", lokasi2 = "📍 Pusat Kota Muara Enim", kamar2 = "15 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🚣 Wahana di Sekitar Danau Shuji",
            nama1 = "Sepeda Apung", desc1 = "Penyewaan perahu bebek dan wahana air modern untuk menjelajahi danau", img1 = R.drawable.img_danau_shuji,
            nama2 = "Saung", img2 = R.drawable.img_taman_bunga,
            nama3 = "Perahu", img3 = R.drawable.img_kampung_warna
        )

        isiUlasanList(
            ratingUlasan = "★ 4.6 (124)", skorBesar = "4.6", totalLabel = "124 ULASAN",
            ulasanList = listOf(
                ReviewItem("AS", "Andi Saputra", "2 hari yang lalu", "Tempatnya sangat asri dan menenangkan. Saya sangat menikmati waktu bersantai di saung sambil melihat pemandangan danau yang luas. Fasilitas perahu kecilnya juga sangat seru untuk dicoba bersama keluarga. Sangat direkomendasikan untuk liburan akhir pekan!", listOf(R.drawable.img_danau_shuji, R.drawable.img_glamping), "👍 24"),
                ReviewItem("DL", "Dewi Lestari", "1 minggu yang lalu", "Pemandangan sunset di Danau Shuji luar biasa indah. Udaranya segar dan areanya cukup bersih. Hanya saja antrean untuk sewa perahu agak panjang di hari libur. Saran saya datang lebih pagi agar bisa menikmati semua fasilitas tanpa terburu-buru.", listOf(R.drawable.img_danau_shuji, R.drawable.img_taman_bunga), "👍 24")
            )
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 4. GUNUNG DEMPO (Figma node-id=1186-2719)
    // ==========================================
    private fun tampilkanGunungDempo() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_gunung_dempo)

        isiInformasi(
            rating = "★ 4.9 (1.2k Review)",
            judul = "Gunung Dempo",
            lokasi = "📍 Pagar Alam, Sumatera Selatan",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ 5rb",
            deskripsi = "Gunung Dempo adalah gunung berapi aktif dengan ketinggian sekitar 3.173 mdpl yang menjadi ikon wisata alam di Sumatera Selatan. Gunung ini menawarkan pemandangan indah berupa hutan tropis, kebun teh, dan kawah aktif di puncaknya.",
            infoKiri = "✚ Wajib Surat Sehat\nPemeriksaan di pos awal",
            infoKanan = "📅 Bisa Reschedule\nPenjadwalan ulang fleksibel",
            tips = "Disarankan memulai pendakian pagi hari sekitar pukul 07.00 WIB untuk menghindari kabut tebal di jalur Shelter 2, serta membawa perlengkapan hangat karena suhu puncak mencapai 5 derajat selsius."
        )

        isiPenginapan(
            nama1 = "Embun Glamping", lokasi1 = "📍 Jln. Dempo, Kec. Pagar Alam", kamar1 = "4 Tenda", img1 = R.drawable.img_glamping,
            nama2 = "Nature Highland", lokasi2 = "📍 Tugu Rimau Pagar Alam", kamar2 = "1 Tenda 4-6 Orang", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🏔️ Wahana di Sekitar Gunung Dempo",
            nama1 = "Hiking Dempo", desc1 = "Jalur pendakian dari Kampung IV, Pemukiman tertinggi kaki Dempo. Butuh waktu sekitar 7 hingga 10 jam", img1 = R.drawable.img_gunung_dempo,
            nama2 = "Paralayang", img2 = R.drawable.img_flying_fox,
            nama3 = "Outbound", img3 = R.drawable.carousel_kebun_teh
        )

        isiUlasanList(
            ratingUlasan = "★ 4.8 (124)", skorBesar = "4.8", totalLabel = "124 ULASAN",
            ulasanList = listOf(
                ReviewItem("AP", "Andi Pratama", "2 hari yang lalu", "Pemandangannya luar biasa, sangat worth it! Jalur pendakian cukup terawat dan cuacanya sangat mendukung saat saya di puncak.", listOf(R.drawable.img_gunung_dempo, R.drawable.img_glamping), "👍 12"),
                ReviewItem("SA", "Siti Aminah", "1 minggu yang lalu", "Jalannya menantang tapi seru. Sangat disarankan untuk mendaki di pagi hari supaya tidak terlalu terik. Persiapkan fisik dengan baik ya!", emptyList(), "👍 12"),
                ReviewItem("RD", "Rizky Darmawan", "2 minggu yang lalu", "Salah satu gunung favorit di Sumatera Selatan. Puncak Dempo selalu memberikan ketenangan tersendiri.", listOf(R.drawable.img_gunung_dempo), "👍 38")
            )
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 5. PULAU KEMARO
    // ==========================================
    private fun tampilkanPulauKemaro() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_pulau_kemaro)

        isiInformasi(
            rating = "★ 4.5 (850 Review)",
            judul = "Pulau Kemaro",
            lokasi = "📍 1 Ilir, Ilir Timur II, Palembang",
            jam = "🕒 Biasa: 08.00–16.00 | Akhir pekan: 08.00–17.00",
            harga = "🎟️ Tiket masuk tercatat gratis",
            deskripsi = "Pulau Kemaro merupakan destinasi wisata yang berada di tengah Sungai Musi, Kota Palembang. Pulau ini terkenal dengan Pagoda sembilan lantai, Klenteng Hok Tjing Rio, serta legenda cinta Tan Bun An dan Siti Fatimah.",
            infoKiri = "🏯 Wisata Budaya\nPagoda dan klenteng",
            infoKanan = "🚤 Akses Perahu\nPenyeberangan Sungai Musi",
            tips = "Sebaiknya datang pada pagi atau siang hari. Siapkan uang untuk biaya transportasi perahu penyeberangan terpisah."
        )

        isiPenginapan(
            nama1 = "Hotel Aryaduta Palembang", lokasi1 = "📍 Jl. POM IX, Palembang", kamar1 = "20+ Kamar Available", img1 = R.drawable.img_glamping,
            nama2 = "Aston Palembang Hotel", lokasi2 = "📍 Jl. Jend. Basuki Rachmat", kamar2 = "15+ Kamar Available", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🏯 Daya Tarik Pulau Kemaro",
            nama1 = "Pagoda 9 Lantai", desc1 = "Pagoda megah ikonik di tengah sungai Musi", img1 = R.drawable.img_pulau_kemaro,
            nama2 = "Klenteng Hok Tjing", img2 = R.drawable.img_museum_sriwijaya,
            nama3 = "Legenda Cinta", img3 = R.drawable.img_taman_kurma
        )

        isiUlasanList(
            ratingUlasan = "★ 4.5 (98)", skorBesar = "4.5", totalLabel = "98 ULASAN",
            ulasanList = listOf(
                ReviewItem("HK", "Hendra Kurniawan", "3 hari yang lalu", "Pagoda 9 lantainya sangat megah, cocok untuk wisata sejarah dan budaya di Palembang.", listOf(R.drawable.img_pulau_kemaro, R.drawable.img_museum_sriwijaya), "👍 21"),
                ReviewItem("MS", "Maya Sari", "2 minggu lalu", "Sensasi naik perahu ketek menyusuri Sungai Musi menuju pulau sangat menyenangkan.", emptyList(), "👍 12")
            )
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 6. CURUP MAUNG (Figma node-id=1263-3170)
    // ==========================================
    private fun tampilkanCurupMaung() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_curup_maung)

        isiInformasi(
            rating = "★ 4.9 (1.2k Review)",
            judul = "Curup Maung",
            lokasi = "📍 Lahat, Sumatera Selatan",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ 10rb",
            deskripsi = "Curup Maung adalah air terjun setinggi 80 meter di Desa Rinduhati, Lahat, Sumatera Selatan yang dikelilingi hutan hijau nan asri dan menenangkan. Berjarak sekitar 25 km (45–70 menit berkendara) dari pusat kota Lahat dan dilanjutkan berjalan kaki 30 menit",
            infoKiri = "💧 Air Terjun Bertingkat Tinggi\nKetinggian sekitar 80m di tengah hutan rindang",
            infoKanan = "🥾 Akses Jalan Berjalan\nPengunjung perlu jalan kaki untuk sampai.",
            tips = "Dianjurkan datang saat cuaca cerah dan memakai alas kaki anti-selip karena jalur jalan kaki menuju air terjun cukup lembap dan licin."
        )

        isiPenginapan(
            nama1 = "Lematang Riverside Glamping", lokasi1 = "📍 Desa Kuta Raya", kamar1 = "6 Kamar", img1 = R.drawable.img_glamping,
            nama2 = "Hotel Santika", lokasi2 = "📍 Jl. Lubuk Beringin 138, Bandara Lahat", kamar2 = "20 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "💧 Wahana di Sekitar Curup Maung",
            nama1 = "Rafting", desc1 = "Arung jeram di sungai deras sekitar air terjun", img1 = R.drawable.img_curup_maung,
            nama2 = "Canyoning", img2 = R.drawable.img_danau_ranau,
            nama3 = "Jembatan Gantung", img3 = R.drawable.img_bukit_serelo
        )

        isiUlasanList(
            ratingUlasan = "★ 4.7 (124)", skorBesar = "4.7", totalLabel = "124 ULASAN",
            ulasanList = listOf(
                ReviewItem("SS", "Susi Susanti", "2 hari yang lalu", "Curup Maung benar-benar mahakarya alam yang luar biasa. Pemandangan air terjun yang lebar dengan tirai airnya sungguh memanjakan mata, ditambah lagi suasana perkebunan teh yang hijau di sepanjang perjalanan menuju lokasi. Udaranya sangat segar dan dingin, membuat pikiran langsung tenang seketika sampai di sini.", listOf(R.drawable.img_curup_maung, R.drawable.img_danau_ranau), "👍 24"),
                ReviewItem("SA", "Siti Aminah", "1 minggu yang lalu", "Pengalaman yang sangat berkesan berkunjung ke sini bersama keluarga. Jalur tracking-nya cukup menantang namun terbayar lunas saat melihat keindahan air terjun yang dikelilingi tebing hijau.", emptyList(), "👍 24")
            )
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 7. DANAU RANAU (Figma node-id=1263-3516)
    // ==========================================
    private fun tampilkanDanauRanau() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_danau_ranau)

        isiInformasi(
            rating = "★ 4.9 (1.2k Review)",
            judul = "Danau Ranau",
            lokasi = "📍 OKU Selatan, Sumatera Selatan",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ 10rb",
            deskripsi = "Danau Ranau adalah danau terbesar kedua di Sumatera dengan latar belakang pemandangan indah Gunung Seminung dan pulau Marisa di tengahnya.",
            infoKiri = "Scan QR Code\nDi gerbang masuk",
            infoKanan = "Non-refundable\nSetelah tiket ditukar",
            tips = "Dianjurkan menyewa perahu motor atau jetski di pagi hari saat ombak danau tenang untuk menyeberang ke Pulau Marisa dan pemandian air panas kaki Gunung Seminung."
        )

        isiPenginapan(
            nama1 = "Homestay Athallah", lokasi1 = "📍 Desa Surabaya Timur", kamar1 = "2 Rumah", img1 = R.drawable.img_glamping,
            nama2 = "Wisma Pusri", lokasi2 = "📍 Sukamarga", kamar2 = "6 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🛟 Wahana di Sekitar Danau Ranau",
            nama1 = "JetSki", desc1 = "Cara yang menarik menikmati pemandangan Danau Ranau dan mencapai Bidadari Beach", img1 = R.drawable.img_danau_ranau,
            nama2 = "Waterfall", img2 = R.drawable.img_danau_shuji,
            nama3 = "Banana Boat", img3 = R.drawable.img_pempek_kuliner
        )

        isiUlasanList(
            ratingUlasan = "★ 4.9 (124)", skorBesar = "4.9", totalLabel = "124 ULASAN",
            ulasanList = listOf(
                ReviewItem("SA", "Sarah Alamsyah", "2 hari yang lalu", "Gila sih, pengalaman ke Danau Ranau kemarin bener-bener seru banget! Pas lihat matahari terbit di sana dengan latar Gunung Seminung, rasanya tenang banget nggak ada obat. Fasilitasnya juga terjaga dan bersih, wajib banget ke sini pas pagi-pagi buta kalau mau dapet momen terbaiknya!", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping, R.drawable.img_gunung_dempo), "👍 24"),
                ReviewItem("RD", "Rian Dewangga", "1 minggu yang lalu", "Seru banget buat wisata keluarga! Tapi saran aku, kalau bisa datang lebih awal karena antrean di dermaga sering panjang, meski sudah booking online. Jangan lupa bawa topi atau payung ya, karena cuaca di pinggir danau lumayan terik pas siang hari. Worth it banget kok buat liburan bareng anak-anak", emptyList(), "👍 24")
            )
        )

        pasangTombolWhatsApp("6285383582585", "6282373307229")
    }

    // ==========================================
    // 8. BUKIT SERELO
    // ==========================================
    private fun tampilkanBukitSerelo() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_bukit_serelo)

        isiInformasi(
            rating = "★ 4.6 (750 Review)",
            judul = "Bukit Serelo",
            lokasi = "📍 Merapi Selatan, Lahat",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ Rp5.000",
            deskripsi = "Bukit Serelo dikenal dengan sebutan Bukit Telunjuk karena puncaknya menyerupai acungan jari telunjuk. Bukit ini menjadi salah satu ikon unik kabupaten Lahat.",
            infoKiri = "🐘 Sekolah Gajah\nPusat latihan gajah",
            infoKanan = "🏕️ Spot Camping\nPemandangan malam hari",
            tips = "Siapkan kondisi fisik yang fit apabila ingin melakukan pendakian ke lereng Bukit Serelo."
        )

        isiPenginapan(
            nama1 = "Hotel Santika Lahat", lokasi1 = "📍 Jl. Lubuk Beringin 138", kamar1 = "20 Kamar", img1 = R.drawable.img_glamping,
            nama2 = "Lematang Riverside Glamping", lokasi2 = "📍 Cempaka Raya", kamar2 = "6 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "⛰️ Daya Tarik Bukit Serelo",
            nama1 = "Puncak Telunjuk", desc1 = "Puncak unik berbentuk acungan jari telunjuk", img1 = R.drawable.img_bukit_serelo,
            nama2 = "Penangkaran Gajah", img2 = R.drawable.img_bukit_besak,
            nama3 = "Spot Camping", img3 = R.drawable.img_glamping
        )

        isiUlasanList(
            ratingUlasan = "★ 4.6 (75)", skorBesar = "4.6", totalLabel = "75 ULASAN",
            ulasanList = listOf(
                ReviewItem("YP", "Yudi Pratama", "1 minggu yang lalu", "Bentuk puncaknya sangat unik dan ikonik. Pemandangan dari bawah pun sudah sangat menakjubkan.", listOf(R.drawable.img_bukit_serelo, R.drawable.img_glamping), "👍 14"),
                ReviewItem("SP", "Siska Putri", "3 minggu lalu", "Spot foto dengan latar Bukit Telunjuk sangat bagus dan instagramable.", emptyList(), "👍 10")
            )
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 9. TAMAN NASIONAL SEMBILANG (Figma node-id=1270-821)
    // ==========================================
    private fun tampilkanTamanNasionalSembilang() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_danau_shuji)

        isiInformasi(
            rating = "★ 4.9 (1.2k Review)",
            judul = "Taman Nasional Sembilang",
            lokasi = "📍 Banyuasin, Sumatera Selatan",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ 15rb",
            deskripsi = "Taman Nasional Berbak dan Sembilang adalah kawasan konservasi pesisir, rawa, dan hutan mangrove yang membentang di wilayah Jambi dan Sumatera Selatan, dikenal dengan keanekaragaman hayati serta habitat burung pesisir dan migran.",
            infoKiri = "Tiket PNBP\nBayar di lokasi / balai",
            infoKanan = "Zona Konservasi\nPatuhi aturan kawasan",
            tips = "Dianjurkan berangkat pada pagi hari saat air pasang bersahabat untuk menyusuri hutan mangrove dengan perahu dan mengamati kawanan burung migran dengan nyaman."
        )

        isiPenginapan(
            nama1 = "Penginapan Syarina", lokasi1 = "📍 Banyuasin, Sumatera Selatan", kamar1 = "6 Kamar", img1 = R.drawable.img_glamping,
            nama2 = "Pavilion Hotel", lokasi2 = "📍 Sekayu", kamar2 = "10 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🌿 Wahana di Sekitar Taman Nasional Sembilang",
            nama1 = "Perahu Kanal Mangrove", desc1 = "Menyusuri lorong mangrove alami dengan perahu", img1 = R.drawable.img_danau_shuji,
            nama2 = "Boardwalk", img2 = R.drawable.img_taman_bunga,
            nama3 = "Birdwatching", img3 = R.drawable.img_pulau_kemaro
        )

        isiUlasanList(
            ratingUlasan = "★ 4.9 (124)", skorBesar = "4.9", totalLabel = "124 ULASAN",
            ulasanList = listOf(
                ReviewItem("RP", "Raka Pratama", "2 hari yang lalu", "Tenang banget suasananya pas menyusuri hutan mangrove pagi hari, apalagi kalau beruntung lihat burung-burung terbang di atas rawa.", listOf(R.drawable.img_danau_shuji, R.drawable.img_glamping), "👍 24"),
                ReviewItem("BS", "Basuki", "1 minggu yang lalu", "Pengalaman susur perahu ke area pesisirnya berkesan banget, paling pas datang pagi biar udara masih adem dan cahaya fotonya dapet.", emptyList(), "👍 24")
            )
        )

        pasangTombolWhatsApp("6282373307229", "6282371846669")
    }

    // ==========================================
    // HELPER FUNCTIONS FOR POPULATING UI
    // ==========================================

    private fun isiInformasi(
        rating: String,
        judul: String,
        lokasi: String,
        jam: String,
        harga: String,
        deskripsi: String,
        infoKiri: String,
        infoKanan: String,
        tips: String
    ) {
        findViewById<TextView>(R.id.tvRating).text = rating
        findViewById<TextView>(R.id.tvJudulWisata).text = judul
        findViewById<TextView>(R.id.tvLokasiWisata).text = lokasi
        findViewById<TextView>(R.id.tvJamBuka).text = jam
        findViewById<TextView>(R.id.tvHargaTiket).text = harga
        findViewById<TextView>(R.id.tvDeskripsiWisata).text = deskripsi
        findViewById<TextView>(R.id.tvInfoKiri).text = infoKiri
        findViewById<TextView>(R.id.tvInfoKanan).text = infoKanan
        findViewById<TextView>(R.id.tvTipsWisata).text = tips
    }

    private fun isiPenginapan(
        nama1: String, lokasi1: String, kamar1: String, img1: Int,
        nama2: String, lokasi2: String, kamar2: String, img2: Int
    ) {
        findViewById<ImageView>(R.id.imgPenginapan1).setImageResource(img1)
        findViewById<TextView>(R.id.tvNamaPenginapan1).text = nama1
        findViewById<TextView>(R.id.tvLokasiPenginapan1).text = lokasi1
        findViewById<TextView>(R.id.tvInfoKamar1).text = kamar1

        findViewById<ImageView>(R.id.imgPenginapan2).setImageResource(img2)
        findViewById<TextView>(R.id.tvNamaPenginapan2).text = nama2
        findViewById<TextView>(R.id.tvLokasiPenginapan2).text = lokasi2
        findViewById<TextView>(R.id.tvInfoKamar2).text = kamar2
    }

    private fun isiWahana(
        judulSection: String,
        nama1: String, desc1: String, img1: Int,
        nama2: String, img2: Int,
        nama3: String, img3: Int
    ) {
        findViewById<TextView>(R.id.tvJudulWahanaSection).text = judulSection

        findViewById<View>(R.id.cardWahana1).visibility = View.VISIBLE
        findViewById<View>(R.id.cardWahana2).visibility = View.VISIBLE
        findViewById<View>(R.id.cardWahana3).visibility = View.VISIBLE

        findViewById<ImageView>(R.id.imgWahana1).setImageResource(img1)
        findViewById<TextView>(R.id.tvJudulWahana1).text = nama1
        findViewById<TextView>(R.id.tvDescWahana1).text = desc1

        findViewById<ImageView>(R.id.imgWahana2).setImageResource(img2)
        findViewById<TextView>(R.id.tvJudulWahana2).text = nama2

        findViewById<ImageView>(R.id.imgWahana3).setImageResource(img3)
        findViewById<TextView>(R.id.tvJudulWahana3).text = nama3
    }

    private fun isiUlasanList(
        ratingUlasan: String,
        skorBesar: String,
        totalLabel: String,
        ulasanList: List<ReviewItem>
    ) {
        findViewById<TextView>(R.id.tvRatingUlasan).text = ratingUlasan
        findViewById<TextView>(R.id.tvSkorBesar).text = skorBesar
        findViewById<TextView>(R.id.tvTotalUlasanLabel).text = totalLabel

        val card1 = findViewById<View>(R.id.cardUlasanUtama)
        val card2 = findViewById<View>(R.id.cardUlasanKedua)
        val card3 = findViewById<View>(R.id.cardUlasanKetiga)

        fun setupCard(
            cardView: View?,
            tvInisialId: Int, tvNamaId: Int, tvWaktuId: Int, tvIsiId: Int,
            layoutFotoId: Int, imgFotoAId: Int, imgFotoBId: Int, tvLikeId: Int,
            item: ReviewItem?
        ) {
            if (cardView == null) return
            if (item == null) {
                cardView.visibility = View.GONE
                return
            }
            cardView.visibility = View.VISIBLE
            cardView.findViewById<TextView>(tvInisialId)?.text = item.inisial
            cardView.findViewById<TextView>(tvNamaId)?.text = item.nama
            cardView.findViewById<TextView>(tvWaktuId)?.text = item.waktu
            cardView.findViewById<TextView>(tvIsiId)?.text = item.isi
            cardView.findViewById<TextView>(tvLikeId)?.text = item.like

            val layoutFoto = cardView.findViewById<View>(layoutFotoId)
            val imgA = cardView.findViewById<ImageView>(imgFotoAId)
            val imgB = cardView.findViewById<ImageView>(imgFotoBId)

            when {
                item.photos.isEmpty() -> {
                    layoutFoto?.visibility = View.GONE
                }
                item.photos.size == 1 -> {
                    layoutFoto?.visibility = View.VISIBLE
                    imgA?.visibility = View.VISIBLE
                    imgA?.setImageResource(item.photos[0])
                    imgB?.visibility = View.GONE
                }
                else -> {
                    layoutFoto?.visibility = View.VISIBLE
                    imgA?.visibility = View.VISIBLE
                    imgA?.setImageResource(item.photos[0])
                    imgB?.visibility = View.VISIBLE
                    imgB?.setImageResource(item.photos[1])
                }
            }
        }

        setupCard(
            card1,
            R.id.tvInisialUlasan, R.id.tvNamaUlasan, R.id.tvWaktuUlasan, R.id.tvIsiUlasan,
            R.id.layoutFotoUlasan1, R.id.imgFotoUlasan1A, R.id.imgFotoUlasan1B, R.id.tvLikeUlasan1,
            ulasanList.getOrNull(0)
        )
        setupCard(
            card2,
            R.id.tvInisialUlasan2, R.id.tvNamaUlasan2, R.id.tvWaktuUlasan2, R.id.tvIsiUlasan2,
            R.id.layoutFotoUlasan2, R.id.imgFotoUlasan2A, R.id.imgFotoUlasan2B, R.id.tvLikeUlasan2,
            ulasanList.getOrNull(1)
        )
        setupCard(
            card3,
            R.id.tvInisialUlasan3, R.id.tvNamaUlasan3, R.id.tvWaktuUlasan3, R.id.tvIsiUlasan3,
            R.id.layoutFotoUlasan3, R.id.imgFotoUlasan3A, R.id.imgFotoUlasan3B, R.id.tvLikeUlasan3,
            ulasanList.getOrNull(2)
        )

        val bukaDetailUlasan = View.OnClickListener {
            val intent = Intent(this, DetailUlasanActivity::class.java)
            intent.putExtra("WISATA_ID", wisataId)
            intent.putExtra("EXTRA_WISATA_NAMA", findViewById<TextView>(R.id.tvJudulWisata)?.text?.toString() ?: "")
            startActivity(intent)
        }

        findViewById<TextView>(R.id.tvLihatSemuaUlasan)?.setOnClickListener(bukaDetailUlasan)
        card1?.setOnClickListener(bukaDetailUlasan)
        card2?.setOnClickListener(bukaDetailUlasan)
        card3?.setOnClickListener(bukaDetailUlasan)
    }

    private fun pasangTombolWhatsApp(
        phone1: String = "6283891501965",
        phone2: String = "6283891501965"
    ) {
        findViewById<Button>(R.id.btnHubungiGlamping)?.setOnClickListener {
            bukaWhatsApp(phone1, "Halo, saya ingin bertanya ketersediaan kamar di penginapan ini.")
        }

        findViewById<Button>(R.id.btnHubungiVilla)?.setOnClickListener {
            bukaWhatsApp(phone2, "Halo, saya ingin bertanya ketersediaan kamar di penginapan ini.")
        }
    }

    private fun bukaWhatsApp(phone: String, message: String) {
        try {
            val url = "https://api.whatsapp.com/send?phone=$phone&text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Tidak dapat membuka WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}
