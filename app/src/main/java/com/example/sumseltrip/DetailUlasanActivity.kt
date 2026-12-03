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
            else -> "Wisata Sumsel"
        }
    }

    private fun setupSummaryStats() {
        val (skor, totalLabel) = when (wisataId) {
            "pulau_kemaro" -> Pair("4.8", "1.2K ULASAN")
            "gunung_dempo" -> Pair("4.9", "1.2K ULASAN")
            "danau_ranau" -> Pair("4.9", "1.2K ULASAN")
            "taman_nasional_sembilang" -> Pair("4.9", "124 ULASAN")
            "kebun_teh" -> Pair("4.9", "1.2K ULASAN")
            "bukit_besak" -> Pair("4.8", "1K ULASAN")
            "danau_shuji" -> Pair("4.6", "1.2K ULASAN")
            "curup_maung" -> Pair("4.7", "1.2K ULASAN")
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
                UlasanModel("SZ", "Salma Azizah", "2 minggu yang lalu", 5f, "Start dari Tugu Rimau pagi hari, pemandangannya langsung disuguhi hamparan kebun teh hijau sebelum masuk hutan lumut. Jalur akar cukup menguras tenaga, tapi bonus kawah belerang dan lautan awan di atas sana bikin pengen balik lagi", listOf(R.drawable.img_gunung_dempo, R.drawable.carousel_kebun_teh), 38),
                UlasanModel("DL", "Dewi Lestari", "2 minggu yang lalu", 5f, "Pendakian pertama ke Merapi Dempo! Jalur via Kampung 4 lumayan licin karena sempat gerimis malamnya, jadi sepatu trekking yang bagus sangat membantu. Guide lokal sangat ramah dan sigap membantu di tanjakan akar.", emptyList(), 2),
                UlasanModel("SA", "Salma Azizah", "1 bulan lalu", 5f, "Nge-camp di Pelataran sebelum summit attack jam 3 pagi. Suhu dingin puncak bikin kopi hangat terasa nikmat banget. Pas matahari muncul di balik lautan awan, rasanya semua lelah langsung hilang!", listOf(R.drawable.img_glamping), 38),
                UlasanModel("HK", "Hendra Kusuma", "1 bulan yang lalu", 5f, "Kawah belerang aktifnya sangat memukau, tapi bau belerang cukup menyengat kalau angin sedang berhembus ke arah bibir kawah. Wajib bawa masker atau buff. Secara keseluruhan, gunung terbaik di Sumatera Selatan!.", emptyList(), 2)
            )

            "danau_ranau" -> listOf(
                UlasanModel("SA", "Sarah Alamsyah", "2 hari yang lalu", 5f, "Gila sih, pengalaman ke Danau Ranau kemarin bener-bener seru banget! Pas lihat matahari terbit di sana dengan latar Gunung Seminung, rasanya tenang banget nggak ada obat. Fasilitasnya juga terjaga dan bersih, wajib banget ke sini pas pagi-pagi buta kalau mau dapet momen terbaiknya!", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 59),
                UlasanModel("RD", "Rian Dewangga", "1 minggu yang lalu", 5f, "Seru banget buat wisata keluarga! Tapi saran aku, kalau bisa datang lebih awal karena antrean di dermaga sering panjang, meski sudah booking online. Jangan lupa bawa topi atau payung ya, karena cuaca di pinggir danau lumayan terik pas siang hari. Worth it banget kok buat liburan bareng anak-anak", emptyList(), 15),
                UlasanModel("BS", "Bima Sakti", "1 minggu yang lalu", 5f, "Nginap di sini worth it banget, apalagi dapet kamar yang langsung menghadap danau. Bangun tidur langsung disambut pemandangan Gunung Seminung itu rasanya magis. Fasilitas kamarnya bersih dan stafnya juga ramah banget. Recommended!", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 19),
                UlasanModel("BL", "Bunga Lestari", "1 minggu yang lalu", 5f, "Air terjun Subik Tuha dekat danau juga wajib dikunjungi! Airnya jernih dan sejuk banget. Warga lokal ramah-ramah dan kuliner ikan mujair bakarnya juara!", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 19),
                UlasanModel("HK", "Hendra Kurniawan", "2 minggu yang lalu", 5f, "Akses jalan dari Muaradua menuju Danau Ranau sudah jauh lebih mulus. Pemandangan sepanjang jalan bukit hijau memanjakan mata. Spot foto di dermaga ikonik banget waktu sore menjelang senja.", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 21),
                UlasanModel("LL", "Lulu Lili", "3 minggu yang lalu", 5f, "Pengalaman camping di tepi Danau Ranau bareng teman komunitas sangat berkesan. Suasana malam tenang, dingin sejuk, dan pas pagi disambut kabut mistis Gunung Seminung. Fasilitas toilet umum juga cukup bersih.", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 24),
                UlasanModel("BR", "Bagus Ramadhan", "3 minggu yang lalu", 5f, "Paling pas liat pemandangan nya waktu sore dan pagi pagi buta karna bisa liat sunrise dan sunset beuhhh pemandnagannya sangat bagus!!", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 24),
                UlasanModel("SJ", "Suci Jayanti", "1 bulan yang lalu", 5f, "Intinya kalian semua harus kesini, karena secakep itu woy, udah jangan di raguin lagi tentang fasilitas dan keindahannya", listOf(R.drawable.img_danau_ranau, R.drawable.img_glamping), 24)
            )

            "taman_nasional_sembilang" -> listOf(
                UlasanModel("RP", "Raka Pratama", "2 hari yang lalu", 5f, "Tenang banget suasananya pas menyusuri hutan mangrove pagi hari, apalagi kalau beruntung lihat burung-burung terbang di atas rawa.", listOf(R.drawable.img_danau_shuji, R.drawable.img_glamping), 24),
                UlasanModel("BS", "Basuki", "1 minggu yang lalu", 4f, "Pengalaman susur perahu ke area pesisirnya berkesan banget, paling pas datang pagi biar udara masih adem dan cahaya fotonya dapet.", emptyList(), 24)
            )

            "bukit_besak" -> listOf(
                UlasanModel("RK", "Rian Kurniawan", "2 hari yang lalu", 5f, "Pengalaman pertama camping di Bukit Besak yang tidak terlupakan. Suasananya sangat tenang, cocok untuk melepas penat dari keramaian kota. Penduduk lokal di sekitar juga sangat ramah dan membantu para pendaki.", listOf(R.drawable.img_bukit_besak, R.drawable.img_glamping), 24),
                UlasanModel("ML", "Maya Liya", "2 hari yang lalu", 5f, "Tempatnya sangat asri dan bersih. Jalur pendakian sudah tertata dengan cukup baik. Udara di atas sangat segar dan dingin, jadi jangan lupa bawa jaket tebal. Pemandangan ke arah Gunung Dempo dari sini juga sangat cantik.", listOf(R.drawable.img_gunung_dempo, R.drawable.img_hero_section), 38),
                UlasanModel("RP", "Rizky Putra", "2 hari yang lalu", 5f, "Trekking santai sekitar 1,5 jam dari pos bawah, pas pagi bangun langsung disambut lautan kabut di atas awan. Wajib bawa jaket tebal karena angin malam cukup kencang.", listOf(R.drawable.img_bukit_besak), 38),
                UlasanModel("NA", "Nadia Aulia", "3 minggu yang lalu", 5f, "Trekking-nya ramah banget buat pemula! Area camping ground di atas luas dan bersih, banyak spot foto estetik menghadap langsung ke lembah Merapi Selatan. Sunrise-nya juara!", emptyList(), 38),
                UlasanModel("AH", "Arif Hidayat", "1 bulan yang lalu", 5f, "Spot terbaik di Merapi Selatan buat healing! Parkiran motor dan mobil di bawah aman, warga lokalnya juga ramah-ramah. Pemandangan Bukit Jempol dari atas sini kelihatan megah banget.", emptyList(), 4),
                UlasanModel("FW", "Fitri Wulandari", "2 hari yang lalu", 5f, "Pertama kali camping bareng teman-teman di Lahat dan langsung jatuh cinta sama Bukit Besak. Malamnya bisa lihat bintang-bintang jelas banget karena minim polusi cahaya.", listOf(R.drawable.img_bukit_besak, R.drawable.img_hero_section), 15),
                UlasanModel("PA", "Pratama Arhan", "1 bulan yang lalu", 5f, "Pemandangan kabut pagi di atas awan memang luar biasa. Jalur naik dari Desa Tanjung Beringin sudah cukup jelas, ada beberapa warung di pos bawah kalau lupa bawa logistik.", emptyList(), 2)
            )

            "danau_shuji" -> listOf(
                UlasanModel("AS", "Andi Saputra", "2 hari yang lalu", 5f, "Tempatnya sangat asri dan menenangkan. Saya sangat menikmati waktu bersantai di saung sambil melihat pemandangan danau yang luas. Fasilitas perahu kecilnya juga sangat seru untuk dicoba bersama keluarga. Sangat direkomendasikan untuk liburan akhir pekan!", listOf(R.drawable.img_danau_shuji, R.drawable.img_glamping), 24),
                UlasanModel("DL", "Dewi Lestari", "1 minggu yang lalu", 4f, "Pemandangan sunset di Danau Shuji luar biasa indah. Udaranya segar dan areanya cukup bersih. Hanya saja antrean untuk sewa perahu agak panjang di hari libur. Saran saya datang lebih pagi agar bisa menikmati semua fasilitas tanpa terburu-buru.", listOf(R.drawable.img_danau_shuji, R.drawable.img_taman_bunga), 38),
                UlasanModel("IS", "Ira Syafitri", "1 minggu yang lalu", 4f, "Akses jalan dari Prabumulih atau Palembang sangat mudah. Saung-saung di atas danau sangat nyaman untuk makan siang bersama keluarga besar. Makanan lokal di warung sekitarnya juga enak dan terjangkau.", emptyList(), 0),
                UlasanModel("TA", "Trian Alvaro", "1 minggu yang lalu", 4f, "Spot foto jembatan kayu dan perahu bebeknya sangat estetik! Sangat cocok untuk anak muda maupun keluarga. Air danaunya jernih dan suasananya sejuk karena banyak pepohonan rindang di sekeliling danau.", listOf(R.drawable.img_danau_shuji), 1),
                UlasanModel("MA", "Mutia Agustine", "6 bulan yang lalu", 4f, "Nilai historis Danau Shuji yang dulunya peninggalan dapur umum zaman Jepang sangat menarik. Penataannya sekarang modern, bersih, dan fasilitas toilet serta mushola terawat baik.", emptyList(), 0),
                UlasanModel("SA", "Siti Azizah", "5 bulan yang lalu", 4f, "Tiket masuk sangat terjangkau, suasananya damai bikin hilang penat kerja seminggu. Anak-anak senang sekali bermain air dan naik perahu bebek mengelilingi danau.", listOf(R.drawable.img_danau_shuji), 18),
                UlasanModel("ML", "Mulyana", "6 bulan yang lalu", 4f, "Salah satu destinasi wisata terbaik di Muara Enim. Warga pengelolanya ramah dan sigap membantu pengunjung saat naik turun perahu. Pasti bakal balik lagi ke sini!", emptyList(), 0)
            )

            "kebun_teh" -> listOf(
                UlasanModel("BS", "Budi Santoso", "2 hari yang lalu", 5f, "Udara sejuk sekali dan pemandangan hijau yang sangat indah sejauh mata memandang. Sangat cocok untuk healing bersama keluarga. Jalannya juga sudah cukup bagus untuk diakses kendaraan roda empat.", listOf(R.drawable.img_gunung_dempo, R.drawable.img_glamping), 24),
                UlasanModel("SR", "Siti Rahma", "1 minggu yang lalu", 4f, "Tempatnya luas banget. Disarankan datang pagi-pagi supaya dapet kabutnya. Fasilitas toilet cukup bersih tapi tempat sampah agak jarang ditemukan.", emptyList(), 24),
                UlasanModel("AP", "Andi Pratama", "2 minggu yang lalu", 5f, "Pemandangan kebun teh yang luar biasa indah. Udara segar dan sangat menenangkan. Wajib dikunjungi kalau ke Pagar Alam. Fasilitas parkir juga cukup luas dan aman.", emptyList(), 0),
                UlasanModel("MA", "Maya Anggraini", "3 minggu yang lalu", 4f, "Spot foto Tangga 2001 dan Tugu Rimau jangan sampai dilewatkan! Bisa coba teh hitam khas Pagar Alam yang diseduh hangat langsung di warung lokal sekitar kebun. Anak-anak juga sangat senang.", emptyList(), 13),
                UlasanModel("RF", "Rizky Fauzan", "1 bulan yang lalu", 5f, "Gowes dan jalan pagi menyusuri perkebunan teh ini adalah pengalaman terbaik di Sumsel! Suhu paginya sejuk sekitar 16-18 derajat celsius. Pastikan bawa jaket tebal.", listOf(R.drawable.img_gunung_dempo, R.drawable.carousel_kebun_teh), 13),
                UlasanModel("NH", "Nurul Hidayah", "1 bulan yang lalu", 4f, "Sensasi petik teh bersama warga lokal sangat berkesan. Harga tiket masuk sangat terjangkau. Akses jalannya sedikit berliku menanjak tapi pemandangannya membayar semua rasa lelah.", emptyList(), 10),
                UlasanModel("DA", "Dimas Ardiansyah", "2 bulan yang lalu", 5f, "Paling mantap sewa villa atau glamping di tengah kebun teh. Malam harinya tenang bertabur bintang, paginya disambut kabut tipis dan sunrise emas di pucuk Gunung Dempo. Luar biasa!", listOf(R.drawable.img_gunung_dempo), 0)
            )

            "curup_maung" -> listOf(
                UlasanModel("SS", "Susi Susanti", "2 hari yang lalu", 5f, "Curup Maung benar-benar mahakarya alam yang luar biasa. Pemandangan air terjun yang lebar dengan tirai airnya sungguh memanjakan mata, ditambah lagi suasana perkebunan teh yang hijau di sepanjang perjalanan menuju lokasi. Udaranya sangat segar dan dingin, membuat pikiran langsung tenang seketika sampai di sini.", listOf(R.drawable.img_curup_maung, R.drawable.img_danau_ranau), 24),
                UlasanModel("SA", "Siti Aminah", "1 minggu yang lalu", 5f, "Pengalaman yang sangat berkesan berkunjung ke sini bersama keluarga. Jalur tracking-nya cukup menantang namun terbayar lunas saat melihat keindahan air terjun yang dikelilingi tebing hijau.", emptyList(), 9),
                UlasanModel("BA", "Bayu Anggara", "1 minggu yang lalu", 5f, "Tirai air terjun bertingkat dengan lumut hijau alami di dinding tebingnya sangat magis! Suara gemuruh air yang tenang dan kesegaran air sungainya pas sekali untuk berenang. Saran: bawa sandal gunung atau sepatu anti selip karena bebatuan cukup licin.", listOf(R.drawable.img_curup_maung, R.drawable.img_danau_ranau), 11),
                UlasanModel("RD", "Ratna Dewi", "2 minggu yang lalu", 5f, "Salah satu air terjun tercantik di Sumatera Selatan. Spot foto di tebing seberang air terjun sangat instagramable. Warga lokal pemandu jalan juga sangat ramah dan sigap membantu membawakan barang bawaan.", listOf(R.drawable.img_curup_maung, R.drawable.img_danau_ranau), 11),
                UlasanModel("MJ", "Michel John", "2 minggu yang lalu", 5f, "Medan trekking turun sekitar 45 menit dari parkiran lumayan menguras tenaga, tapi begitu sampai di dasar jurang langsung terpesona. Airnya dingin menyegarkan! Jangan lupa bawa air minum cukup untuk perjalanan naik kembali.", emptyList(), 1),
                UlasanModel("SS", "Sari Saputri", "3 minggu yang lalu", 5f, "Salah satu air terjun tercantik di Sumatera Selatan. Spot foto di tebing seberang air terjun sangat instagramable. Warga lokal pemandu jalan juga sangat ramah dan sigap membantu membawakan barang bawaan.", listOf(R.drawable.img_curup_maung, R.drawable.img_danau_ranau), 11),
                UlasanModel("EM", "Eko Mulyadi", "2 minggu yang lalu", 5f, "Sangat direkomendasikan untuk pecinta wisata alam dan petualangan. Tiket masuk sangat terjangkau, keasrian hutannya masih terjaga. Pastikan datang pagi saat sinar matahari mulai menyinari kabut air terjun, pemandangannya luar biasa!", emptyList(), 1)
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
