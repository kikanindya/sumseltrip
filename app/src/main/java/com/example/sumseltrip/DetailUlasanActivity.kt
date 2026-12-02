package com.example.sumseltrip

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class DetailUlasanActivity : AppCompatActivity() {

    private lateinit var wisataId: String
    private lateinit var wisataNama: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_ulasan)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        wisataId = intent.getStringExtra("WISATA_ID") ?: "pulau_kemaro"
        wisataNama = intent.getStringExtra("EXTRA_WISATA_NAMA") ?: getNamaWisataById(wisataId)

        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.tvHeaderSubtitle)?.text = wisataNama.uppercase()

        setupSummaryStats()
        setupDaftarUlasan()
        setupInteractiveStars()
    }

    private fun getNamaWisataById(id: String): String {
        return when (id) {
            "pulau_kemaro" -> "Pulau Kemaro"
            "gunung_dempo" -> "Gunung Dempo"
            "danau_ranau" -> "Danau Ranau"
            "taman_nasional_sembilang" -> "Taman Nasional Sembilang"
            "kebun_teh" -> "Kebun Teh Pagar Alam"
            "bukit_besak" -> "Bukit Besak"
            "danau_shuji" -> "Danau Shuji"
            "curup_maung" -> "Curup Maung"
            "bukit_serelo" -> "Bukit Serelo"
            else -> "Wisata Sumsel"
        }
    }

    private fun setupSummaryStats() {
        val (skor, totalLabel) = when (wisataId) {
            "pulau_kemaro" -> Pair("4.8", "1.2K ULASAN")
            "gunung_dempo" -> Pair("4.9", "1.2K ULASAN")
            "danau_ranau" -> Pair("4.9", "124 ULASAN")
            "taman_nasional_sembilang" -> Pair("4.9", "124 ULASAN")
            else -> Pair("4.8", "500+ ULASAN")
        }

        findViewById<TextView>(R.id.tvSkorBesar)?.text = skor
        findViewById<TextView>(R.id.tvTotalUlasanLabel)?.text = totalLabel
    }

    private fun setupDaftarUlasan() {
        val rvDaftarUlasan = findViewById<RecyclerView>(R.id.rvDaftarUlasan)
        rvDaftarUlasan.layoutManager = LinearLayoutManager(this)

        val ulasanList = getUlasanDataByWisataId(wisataId)
        rvDaftarUlasan.adapter = UlasanAdapter(ulasanList)
    }

    private fun getUlasanDataByWisataId(id: String): List<UlasanModel> {
        return when (id) {
            "pulau_kemaro" -> listOf(
                UlasanModel("LW", "Liem Wahid", "2 hari lalu", 5f, "Pulau Kemaro sangat ikonik dengan Pagoda 9 Lantai. Suasananya kental dengan budaya Tionghoa yang sangat indah untuk berfoto. Saya paling suka melihat pohon cinta yang melegenda itu. Sangat direkomendasikan untuk wisata keluarga saat ke Palembang.", listOf(R.drawable.img_pulau_kemaro, R.drawable.img_museum_sriwijaya), 24),
                UlasanModel("SA", "Siska Ambarwati", "1 minggu lalu", 5f, "Perjalanan ke sini menggunakan getek sangat seru. Pemandangan Sungai Musi sepanjang jalan sangat bagus. Pagodanya sangat megah dan terawat. Saran saya datang di sore hari agar tidak terlalu panas dan bisa melihat sunset.", listOf(R.drawable.img_pulau_kemaro, R.drawable.img_museum_sriwijaya), 18),
                UlasanModel("HW", "Hendra Wijaya", "2 minggu lalu", 5f, "Wisata sejarah dan budaya yang wajib dikunjungi kalau ke Palembang. Kelenteng Hok Tjing Rio terawat sangat baik dan bersih. Jangan lupa tawar harga sewa perahu ketek di dermaga Benteng Kuto Besak sebelum berangkat.", listOf(R.drawable.img_museum_sriwijaya, R.drawable.img_taman_kurma), 18),
                UlasanModel("NP", "Nadia Putri", "2 minggu lalu", 5f, "Spot foto di Pohon Cinta selalu jadi favorit. Suasananya teduh dan romantis, cocok buat jalan santai sore hari. Saran saya bawa payung atau topi kalau datang siang hari. Es kelapa muda di sekitar dermaga pulau segar banget.", emptyList(), 16),
                UlasanModel("DS", "Dewi Sartika", "2 minggu lalu", 5f, "Bawa keluarga besar ke sini pas akhir pekan. Anak-anak senang sekali naik perahu ketek menyusuri Sungai Musi. Area taman di sekitar Pagoda 9 lantai luas untuk duduk santai, dan banyak penjual minuman dingin dan camilan khas Palembang.", listOf(R.drawable.img_pulau_kemaro), 18),
                UlasanModel("FN", "Fajar Nugroho", "2 minggu lalu", 5f, "Arsitektur Pagoda 9 lantai dan Kelenteng Hok Tjing Rio sangat fotogenik! Setiap sudutnya estetik untuk diabadikan. Legenda Siti Fatimah dan Tan Bun An juga menambah nilai sejarah yang menarik saat berkunjung ke makam dan Pohon Cinta.", listOf(R.drawable.img_museum_sriwijaya, R.drawable.img_taman_kurma), 18),
                UlasanModel("BS", "Bambang Sutrisno", "2 minggu lalu", 5f, "Pulau Kemaro memang ikon wisata Palembang yang tak pernah membosankan. Suasana di sekitar Kelenteng Hok Tjing Rio sangat damai, dan pemandangan Jembatan Ampera dari atas perahu ketek saat senja benar-benar memukau.", emptyList(), 10)
            )

            "gunung_dempo" -> listOf(
                UlasanModel("AP", "Andi Pratama", "2 hari yang lalu", 5f, "Pemandangannya luar biasa, sangat worth it! Jalur pendakian cukup terawat dan cuacanya sangat mendukung saat saya di puncak.", listOf(R.drawable.img_gunung_dempo, R.drawable.img_glamping), 24),
                UlasanModel("SA", "Siti Aminah", "1 minggu yang lalu", 4f, "Jalannya menantang tapi seru. Sangat disarankan untuk mendaki di pagi hari supaya tidak terlalu terik. Persiapkan fisik dengan baik ya!", emptyList(), 12),
                UlasanModel("RD", "Rizky Darmawan", "2 minggu yang lalu", 5f, "Salah satu gunung favorit di Sumatera Selatan. Puncak Dempo selalu memberikan ketenangan tersendiri.", listOf(R.drawable.img_gunung_dempo), 38),
                UlasanModel("WK", "Wahyu Kurniawan", "2 minggu yang lalu", 5f, "Pendakian via Kampung 4 / Tugu Rimau benar-benar menguji adrenalin! Jalur akar yang menantang dan terjal bikin kaki pegal, tapi semua terbayar lunas saat sampai puncak. Lautan awan saat sunrise di Gunung Dempo luar biasa magis.", listOf(R.drawable.img_hero_section), 38),
                UlasanModel("SZ", "Salma Azizah", "2 minggu yang lalu", 5f, "Start dari Tugu Rimau pagi hari, pemandangannya langsung disuguhi hamparan kebun teh hijau sebelum masuk hutan lumut. Jalur akar cukup menguras tenaga, tapi bonus kawah belerang dan lautan awan di atas sana bikin pengen balik lagi.", listOf(R.drawable.img_gunung_dempo, R.drawable.carousel_kebun_teh), 38),
                UlasanModel("DL", "Dewi Lestari", "2 minggu yang lalu", 5f, "Pendakian pertama ke Merapi Dempo! Jalur via Kampung 4 lumayan licin karena sempat gerimis malamnya, jadi sepatu trekking yang bagus sangat membantu. Guide lokal sangat ramah dan sigap membantu di tanjakan akar.", emptyList(), 2),
                UlasanModel("HK", "Hendra Kusuma", "1 bulan yang lalu", 5f, "Kawah belerang aktifnya sangat memukau, tapi bau belerang cukup menyengat kalau angin sedang berhembus ke arah bibir kawah. Wajib bawa masker atau buff. Secara keseluruhan, gunung terbaik di Sumatera Selatan!", emptyList(), 2)
            )

            "danau_ranau" -> listOf(
                UlasanModel("SA", "Sarah Alamsyah", "2 hari yang lalu", 5f, "Gila sih, pengalaman ke Danau Ranau kemarin bener-bener seru banget! Pas lihat matahari terbit di sana dengan latar Gunung Seminung, rasanya tenang banget nggak ada obat. Fasilitasnya juga terjaga dan bersih, wajib banget ke sini pas pagi-pagi buta kalau mau dapet momen terbaiknya!", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 24),
                UlasanModel("RD", "Rian Dewangga", "1 minggu yang lalu", 4f, "Seru banget buat wisata keluarga! Tapi saran aku, kalau bisa datang lebih awal karena antrean di dermaga sering panjang, meski sudah booking online. Jangan lupa bawa topi atau payung ya, karena cuaca di pinggir danau lumayan terik pas siang hari. Worth it banget kok buat liburan bareng anak-anak", emptyList(), 24),
                UlasanModel("AR", "Ahmad Rizki", "5 hari yang lalu", 5f, "Pemandangan Danau Ranau berlatar Gunung Seminung luar biasa memanjakan mata.", listOf(R.drawable.img_danau_ranau), 27),
                UlasanModel("BP", "Bella Puspita", "2 minggu lalu", 5f, "Suasana danau sangat segar dan tenang, pas banget untuk liburan keluarga.", emptyList(), 16)
            )

            "taman_nasional_sembilang" -> listOf(
                UlasanModel("RP", "Raka Pratama", "2 hari yang lalu", 5f, "Tenang banget suasananya pas menyusuri hutan mangrove pagi hari, apalagi kalau beruntung lihat burung-burung terbang di atas rawa.", listOf(R.drawable.img_danau_shuji, R.drawable.img_glamping), 24),
                UlasanModel("BS", "Basuki", "1 minggu yang lalu", 4f, "Pengalaman susur perahu ke area pesisirnya berkesan banget, paling pas datang pagi biar udara masih adem dan cahaya fotonya dapet.", emptyList(), 24)
            )

            else -> listOf(
                UlasanModel("BS", "Budi Santoso", "2 hari yang lalu", 5f, "Tempat wisata yang sangat bersih, terawat, dan berkesan untuk dikunjungi bersama keluarga.", listOf(R.drawable.img_glamping), 24),
                UlasanModel("SA", "Siti Aminah", "1 minggu yang lalu", 5f, "Pengalaman yang sangat menyenangkan! Pelayanan masyarakat dan fasilitasnya ramah banget.", emptyList(), 15)
            )
        }
    }

    private fun setupInteractiveStars() {
        val stars = listOf(
            findViewById<TextView>(R.id.star1),
            findViewById<TextView>(R.id.star2),
            findViewById<TextView>(R.id.star3),
            findViewById<TextView>(R.id.star4),
            findViewById<TextView>(R.id.star5)
        )

        var selectedRating = 5

        fun updateStars(rating: Int) {
            selectedRating = rating
            stars.forEachIndexed { index, textView ->
                if (index < rating) {
                    textView?.text = "★"
                    textView?.setTextColor(android.graphics.Color.parseColor("#FACC15"))
                } else {
                    textView?.text = "☆"
                    textView?.setTextColor(android.graphics.Color.parseColor("#94A3B8"))
                }
            }
        }

        stars.forEachIndexed { index, textView ->
            textView?.setOnClickListener {
                updateStars(index + 1)
            }
        }

        findViewById<MaterialButton>(R.id.btnTulisUlasan)?.setOnClickListener {
            Toast.makeText(this, "Terima kasih! Ulasan $selectedRating bintang Anda telah dikirim.", Toast.LENGTH_SHORT).show()
        }
    }
}
