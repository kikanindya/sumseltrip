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

        isiUlasan(
            ratingUlasan = "★ 4.9 (126)", skorBesar = "4.9", totalLabel = "126 ULASAN",
            inisial1 = "BS", nama1 = "Budi Santoso", waktu1 = "2 hari yang lalu", isi1 = "Udara sejuk dan pemandangan hamparan tehnya bikin betah bersantai bersama keluarga.", img1A = R.drawable.img_gunung_dempo, img1B = R.drawable.img_glamping, like1 = "👍 24",
            inisial2 = "SA", nama2 = "Siti Aminah", waktu2 = "1 minggu yang lalu", isi2 = "Pengalaman yang sangat berkesan berkunjung ke sini bersama keluarga.", like2 = "👍 15"
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 2. BUKIT BESAK (Figma node-id=351-1586)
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
            nama2 = "Hotel Santika Lahat", lokasi2 = "📍 Jl. Lubuk Beringin 138", kamar2 = "20 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🥾 Wahana di Sekitar Bukit Besak",
            nama1 = "Trekking Puncak", desc1 = "Perjalanan 1-3 jam dengan medan menanjak indah", img1 = R.drawable.img_bukit_besak,
            nama2 = "Lautan Awan", img2 = R.drawable.img_hero_section,
            nama3 = "Camping Area", img3 = R.drawable.img_glamping
        )

        isiUlasan(
            ratingUlasan = "★ 4.8 (124)", skorBesar = "4.8", totalLabel = "124 ULASAN",
            inisial1 = "DM", nama1 = "Dedi Mulyadi", waktu1 = "2 hari yang lalu", isi1 = "Mendaki disini sangat amat menyenangkan!!!! Udara dingin dan pemandangan lautan awan sangat mempesona.", img1A = R.drawable.img_bukit_besak, img1B = R.drawable.img_glamping, like1 = "👍 24",
            inisial2 = "AS", nama2 = "Andi Saputra", waktu2 = "1 minggu yang lalu", isi2 = "Camping di puncak Bukit Besak menawarkan panorama lautan awan yang memanjakan mata.", like2 = "👍 18"
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 3. DANAU SHUJI (Figma node-id=588-3263)
    // ==========================================
    private fun tampilkanDanauShuji() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_danau_shuji)

        isiInformasi(
            rating = "★ 4.7 (1k Review)",
            judul = "Danau Shuji",
            lokasi = "📍 Muara Enim, Sumatera Selatan",
            jam = "🕒 Setiap hari : 08.00 - 17.00",
            harga = "🎟️ 5rb",
            deskripsi = "Wisata buatan yang cukup populer. Danau ini menawarkan suasana tenang dengan pemandangan air yang luas, dikelilingi oleh pepohonan hijau dan udara sejuk.",
            infoKiri = "⛵ Penyeberangan\nMenggunakan perahu kayu",
            infoKanan = "📸 Saung Apung\nSpot santai dan foto keluarga",
            tips = "Dianjurkan datang pada sore hari menjelang matahari terbenam agar cuaca tidak terlalu terik dan pemandangan danau terlihat lebih eksotis."
        )

        isiPenginapan(
            nama1 = "Resort Bukit Barisan", lokasi1 = "📍 Penyangdingan, Tj. Agung", kamar1 = "7 Kamar, 2-8 Orang", img1 = R.drawable.img_glamping,
            nama2 = "Hotel Griya Sintesa", lokasi2 = "📍 Pusat Kota Muara Enim", kamar2 = "15 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "🚣 Wahana di Sekitar Danau Shuji",
            nama1 = "Sewa Perahu", desc1 = "Jelajahi danau tenang dengan perahu tradisional", img1 = R.drawable.img_danau_shuji,
            nama2 = "Saung Apung", img2 = R.drawable.img_taman_bunga,
            nama3 = "Spot Foto Kayu", img3 = R.drawable.img_kampung_warna
        )

        isiUlasan(
            ratingUlasan = "★ 4.6 (124)", skorBesar = "4.6", totalLabel = "124 ULASAN",
            inisial1 = "AS", nama1 = "Andi Saputra", waktu1 = "2 hari yang lalu", isi1 = "Tempatnya sangat asri dan menenangkan. Saya sangat menikmati waktu bersantai di saung sambil melihat pemandangan danau yang luas.", img1A = R.drawable.img_danau_shuji, img1B = R.drawable.img_glamping, like1 = "👍 24",
            inisial2 = "DL", nama2 = "Dewi Lestari", waktu2 = "1 minggu yang lalu", isi2 = "Pemandangan sunset di Danau Shuji luar biasa indah. Udaranya segar dan areanya cukup bersih.", like2 = "👍 14"
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 4. GUNUNG DEMPO (Figma node-id=366-331)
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

        isiUlasan(
            ratingUlasan = "★ 4.9 (124)", skorBesar = "4.9", totalLabel = "124 ULASAN",
            inisial1 = "DM", nama1 = "Dedi Mulyadi", waktu1 = "2 minggu lalu", isi1 = "Mendaki disini sangat amat menyenangkan!!! Pemandangan kawah Gunung Dempo sangat memesona.", img1A = R.drawable.img_gunung_dempo, img1B = R.drawable.img_glamping, like1 = "👍 32",
            inisial2 = "RP", nama2 = "Rian Pratama", waktu2 = "1 bulan lalu", isi2 = "Perkebunan teh di kaki gunung dan jalur pendakiannya sangat terawat dan menantang.", like2 = "👍 20"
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

        isiUlasan(
            ratingUlasan = "★ 4.5 (98)", skorBesar = "4.5", totalLabel = "98 ULASAN",
            inisial1 = "HK", nama1 = "Hendra Kurniawan", waktu1 = "3 hari yang lalu", isi1 = "Pagoda 9 lantainya sangat megah, cocok untuk wisata sejarah dan budaya di Palembang.", img1A = R.drawable.img_pulau_kemaro, img1B = R.drawable.img_museum_sriwijaya, like1 = "👍 21",
            inisial2 = "MS", nama2 = "Maya Sari", waktu2 = "2 minggu lalu", isi2 = "Sensasi naik perahu ketek menyusuri Sungai Musi menuju pulau sangat menyenangkan.", like2 = "👍 12"
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 6. CURUP MAUNG
    // ==========================================
    private fun tampilkanCurupMaung() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_curup_maung)

        isiInformasi(
            rating = "★ 4.7 (950 Review)",
            judul = "Curup Maung",
            lokasi = "📍 Desa Rinduhati, Gumay Ulu, Lahat",
            jam = "🕒 Setiap hari : 08.00 - 17.00",
            harga = "🎟️ Rp10.000",
            deskripsi = "Curup Maung merupakan destinasi wisata air terjun yang terletak di Kabupaten Lahat, Sumatera Selatan. Air terjun ini memiliki ketinggian sekitar 80 meter dengan aliran air yang jernih dan pemandangan dinding tebing hijau yang asri.",
            infoKiri = "💧 Wisata Alam\nAir terjun 80 meter",
            infoKanan = "🌿 Tebing Hijau\nPemandangan dinding air",
            tips = "Gunakan alas kaki yang nyaman dan tidak licin ketika menuju area air terjun. Berhati-hatilah saat berjalan di sekitar bebatuan basah."
        )

        isiPenginapan(
            nama1 = "Hotel Santika Lahat", lokasi1 = "📍 Jl. Lubuk Beringin 138", kamar1 = "20 Kamar", img1 = R.drawable.img_glamping,
            nama2 = "Grand Zuri Lahat", lokasi2 = "📍 Jl. Lingkar Luar Lahat", kamar2 = "15 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "💧 Daya Tarik Curup Maung",
            nama1 = "Air Terjun 80m", desc1 = "Aliran air terjun melebar di tebing hijau indah", img1 = R.drawable.img_curup_maung,
            nama2 = "Kolam Alami", img2 = R.drawable.img_danau_ranau,
            nama3 = "Spot Foto Tebing", img3 = R.drawable.img_bukit_serelo
        )

        isiUlasan(
            ratingUlasan = "★ 4.7 (88)", skorBesar = "4.7", totalLabel = "88 ULASAN",
            inisial1 = "FN", nama1 = "Fajar Nugraha", waktu1 = "4 hari yang lalu", isi1 = "Air terjun paling cantik di Sumsel, tebing dan tirai airnya sungguh eksotis!", img1A = R.drawable.img_curup_maung, img1B = R.drawable.img_bukit_serelo, like1 = "👍 19",
            inisial2 = "LM", nama2 = "Lina Marlina", waktu2 = "1 minggu lalu", isi2 = "Perjalanan trekking terbayar tuntas saat melihat keindahan Curup Maung.", like2 = "👍 11"
        )

        pasangTombolWhatsApp()
    }

    // ==========================================
    // 7. DANAU RANAU
    // ==========================================
    private fun tampilkanDanauRanau() {
        findViewById<ImageView>(R.id.imgHeader).setImageResource(R.drawable.img_danau_ranau)

        isiInformasi(
            rating = "★ 4.8 (1.1k Review)",
            judul = "Danau Ranau",
            lokasi = "📍 OKU Selatan, Sumatera Selatan",
            jam = "🕒 Setiap hari : 24 jam",
            harga = "🎟️ Rp10.000",
            deskripsi = "Danau Ranau adalah danau terbesar kedua di Sumatera dengan latar belakang pemandangan indah Gunung Seminung dan pulau Marisa di tengahnya.",
            infoKiri = "♨️ Air Panas Alami\nPemandian kaki gunung",
            infoKanan = "🏝️ Pulau Marisa\nPulau di tengah danau",
            tips = "Sangat disarankan mencoba pemandian air panas alami dan mencicipi ikan nila segar khas Danau Ranau."
        )

        isiPenginapan(
            nama1 = "Wisma Pusri Danau Ranau", lokasi1 = "📍 Bandar Agung, OKU Selatan", kamar1 = "10 Kamar", img1 = R.drawable.img_glamping,
            nama2 = "Villa Gunung Seminung", lokasi2 = "📍 Kec. Banding Agung", kamar2 = "8 Kamar", img2 = R.drawable.img_villa
        )

        isiWahana(
            judulSection = "⛵ Wahana di Sekitar Danau Ranau",
            nama1 = "Perahu Keliling", desc1 = "Wisata menyeberang menuju Pulau Marisa & Pemandian Air Panas", img1 = R.drawable.img_danau_ranau,
            nama2 = "Air Panas Alami", img2 = R.drawable.img_danau_shuji,
            nama3 = "Kuliner Nila Bakar", img3 = R.drawable.img_pempek_kuliner
        )

        isiUlasan(
            ratingUlasan = "★ 4.8 (110)", skorBesar = "4.8", totalLabel = "110 ULASAN",
            inisial1 = "AR", nama1 = "Ahmad Rizki", waktu1 = "5 hari yang lalu", isi1 = "Pemandangan Danau Ranau berlatar Gunung Seminung luar biasa memanjakan mata.", img1A = R.drawable.img_danau_ranau, img1B = R.drawable.img_glamping, like1 = "👍 27",
            inisial2 = "BP", nama2 = "Bella Puspita", waktu2 = "2 minggu lalu", isi2 = "Suasana danau sangat segar dan tenang, pas banget untuk liburan keluarga.", like2 = "👍 16"
        )

        pasangTombolWhatsApp()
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

        isiUlasan(
            ratingUlasan = "★ 4.6 (75)", skorBesar = "4.6", totalLabel = "75 ULASAN",
            inisial1 = "YP", nama1 = "Yudi Pratama", waktu1 = "1 minggu yang lalu", isi1 = "Bentuk puncaknya sangat unik dan ikonik. Pemandangan dari bawah pun sudah sangat menakjubkan.", img1A = R.drawable.img_bukit_serelo, img1B = R.drawable.img_glamping, like1 = "👍 14",
            inisial2 = "SP", nama2 = "Siska Putri", waktu2 = "3 minggu lalu", isi2 = "Spot foto dengan latar Bukit Telunjuk sangat bagus dan instagramable.", like2 = "👍 10"
        )

        pasangTombolWhatsApp()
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

    private fun isiUlasan(
        ratingUlasan: String, skorBesar: String, totalLabel: String,
        inisial1: String, nama1: String, waktu1: String, isi1: String, img1A: Int, img1B: Int, like1: String,
        inisial2: String, nama2: String, waktu2: String, isi2: String, like2: String
    ) {
        findViewById<TextView>(R.id.tvRatingUlasan).text = ratingUlasan
        findViewById<TextView>(R.id.tvSkorBesar).text = skorBesar
        findViewById<TextView>(R.id.tvTotalUlasanLabel).text = totalLabel

        findViewById<TextView>(R.id.tvInisialUlasan).text = inisial1
        findViewById<TextView>(R.id.tvNamaUlasan).text = nama1
        findViewById<TextView>(R.id.tvWaktuUlasan).text = waktu1
        findViewById<TextView>(R.id.tvIsiUlasan).text = isi1
        findViewById<ImageView>(R.id.imgFotoUlasan1A).setImageResource(img1A)
        findViewById<ImageView>(R.id.imgFotoUlasan1B).setImageResource(img1B)
        findViewById<TextView>(R.id.tvLikeUlasan1).text = like1

        findViewById<TextView>(R.id.tvInisialUlasan2).text = inisial2
        findViewById<TextView>(R.id.tvNamaUlasan2).text = nama2
        findViewById<TextView>(R.id.tvWaktuUlasan2).text = waktu2
        findViewById<TextView>(R.id.tvIsiUlasan2).text = isi2
        findViewById<TextView>(R.id.tvLikeUlasan2).text = like2

        findViewById<TextView>(R.id.tvLihatSemuaUlasan).setOnClickListener {
            Toast.makeText(this, "Menampilkan semua ulasan...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pasangTombolWhatsApp() {
        findViewById<Button>(R.id.btnHubungiGlamping)?.setOnClickListener {
            bukaWhatsApp("6283891501965", "Halo, saya ingin bertanya ketersediaan kamar di penginapan ini.")
        }

        findViewById<Button>(R.id.btnHubungiVilla)?.setOnClickListener {
            bukaWhatsApp("6283891501965", "Halo, saya ingin bertanya ketersediaan kamar di penginapan ini.")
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
