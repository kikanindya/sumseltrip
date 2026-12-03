package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatbotActivity : AppCompatActivity() {

    private lateinit var rvChatMessages: RecyclerView
    private lateinit var etChatMessage: EditText
    private lateinit var btnSendMessage: CardView
    private lateinit var adapter: ChatAdapter
    private val messagesList = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chatbot)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. TOP BAR ACTIONS
        findViewById<ImageView>(R.id.btnBackChatbot)?.setOnClickListener {
            finish()
        }

        val resetClickListener = View.OnClickListener {
            messagesList.clear()
            adapter.notifyDataSetChanged()
            kirimPesanBot("Chat telah direset. Ada lagi yang ingin kamu tanyakan seputar wisata & kuliner Sumatera Selatan? 😊")
        }

        findViewById<ImageView>(R.id.btnResetChat)?.setOnClickListener(resetClickListener)
        findViewById<TextView>(R.id.btnResetChatFooter)?.setOnClickListener(resetClickListener)

        findViewById<CardView>(R.id.btnAttach)?.setOnClickListener {
            Toast.makeText(this, "Fitur kirim lokasi / gambar sedang disiapkan 📷", Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageView>(R.id.btnVoiceMic)?.setOnClickListener {
            Toast.makeText(this, "Mendengarkan suara... Bicara sekarang 🎤", Toast.LENGTH_SHORT).show()
        }

        // 2. RECYCLERVIEW SETUP
        rvChatMessages = findViewById(R.id.rvChatMessages)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvChatMessages.layoutManager = layoutManager

        adapter = ChatAdapter(messagesList) { actionLabel ->
            if (actionLabel.contains("Itinerary", ignoreCase = true) || actionLabel.contains("Planner", ignoreCase = true)) {
                val intent = Intent(this, AiPlannerActivity::class.java)
                startActivity(intent)
            } else if (actionLabel.contains("Jadwal LRT", ignoreCase = true)) {
                Toast.makeText(this, "Jadwal LRT Sumsel: Kereta beroperasi pukul 06:00 - 20:30 WIB setiap 15 menit 🚊", Toast.LENGTH_LONG).show()
            } else {
                prosesKirimTeks(actionLabel)
            }
        }
        rvChatMessages.adapter = adapter

        // 3. INPUT BAR
        etChatMessage = findViewById(R.id.etChatMessage)
        btnSendMessage = findViewById(R.id.btnSendMessage)

        btnSendMessage.setOnClickListener {
            kirimPesanPengguna()
        }

        etChatMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                kirimPesanPengguna()
                true
            } else {
                false
            }
        }

        // 4. QUICK PROMPT STARTER CHIPS
        findViewById<Button>(R.id.chipPempek)?.setOnClickListener {
            prosesKirimTeks("Rekomendasi tempat makan pempek yang otentik dan view Sungai Musi dong min!")
        }

        findViewById<Button>(R.id.chipSpotAmpera)?.setOnClickListener {
            prosesKirimTeks("Mana spot foto terbaik di sekitar Jembatan Ampera dan Benteng Kuto Besak?")
        }

        findViewById<Button>(R.id.chipDempo)?.setOnClickListener {
            prosesKirimTeks("Bagaimana panduan wisata Kebun Teh & Gunung Dempo di Pagar Alam?")
        }

        findViewById<Button>(R.id.chipLrt)?.setOnClickListener {
            prosesKirimTeks("Kalo transportasinya paling mudah dan cepat naik apa ke BKB & Ampera?")
        }

        findViewById<Button>(R.id.chipCandi)?.setOnClickListener {
            prosesKirimTeks("Ceritakan sejarah singkat Candi Bumi Ayu di PALI.")
        }

        // 5. INITIAL WELCOME MESSAGE
        val mode = intent.getStringExtra("EXTRA_MODE") ?: "CHAT"
        if (mode == "PLANNER") {
            startActivity(Intent(this, AiPlannerActivity::class.java))
            finish()
        } else {
            kirimPesanBot("Halo Kanti Pengelana! 👋 Saya **Asisten AI SumselTrip**.\n\nTanyakan seputar kuliner pempek, rute LRT, Pulau Kemaro, hingga sejuknya Gunung Dempo. Saya siap membantumu!")
        }
    }

    private fun getWaktuSekarang(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun kirimPesanPengguna() {
        val teks = etChatMessage.text.toString().trim()
        if (teks.isNotEmpty()) {
            prosesKirimTeks(teks)
            etChatMessage.setText("")
        }
    }

    private fun prosesKirimTeks(teks: String) {
        val userMsg = ChatMessage(teks, true, getWaktuSekarang())
        adapter.addMessage(userMsg)
        rvChatMessages.smoothScrollToPosition(adapter.itemCount - 1)

        Handler(Looper.getMainLooper()).postDelayed({
            generateResponBot(teks)
        }, 800)
    }

    private fun kirimPesanBot(
        teks: String,
        recCard: RecommendationCard? = null,
        chips: List<ActionChip>? = null
    ) {
        val botMsg = ChatMessage(teks, false, "${getWaktuSekarang()} • Asisten AI Sumsel", recCard, chips)
        adapter.addMessage(botMsg)
        rvChatMessages.smoothScrollToPosition(adapter.itemCount - 1)
    }

    private fun generateResponBot(query: String) {
        val lower = query.lowercase()
        when {
            lower.contains("pempek") || lower.contains("makan") || lower.contains("kuliner") -> {
                val recCard = RecommendationCard(
                    title = "Pempek Musi Riverside Resto",
                    rating = "4.9 (850+)",
                    location = "Kawasan Pasar 16 Ilir • Tepi Musi",
                    tags = listOf("Kapal Selam Spesial", "Cuko Pedas Gurih", "Indoor & Outdoor"),
                    imageResId = R.drawable.img_pempek_kuliner,
                    badgeText = "Populer & Ikonik"
                )
                kirimPesanBot(
                    "Mokasih tanyonyo Kanti! Ini tempat makan pempek legendaris dengan panorama langsung ke Jembatan Ampera dan Sungai Musi nan menawan:",
                    recCard
                )
            }
            lower.contains("transportasi") || lower.contains("lrt") || lower.contains("bkb") || lower.contains("ampera") -> {
                val actionChips = listOf(
                    ActionChip("Jadwal LRT Real-Time", isPrimary = true),
                    ActionChip("Rancang Itinerary 1 Hari", isPrimary = false)
                )
                kirimPesanBot(
                    "Paling praktis dan anti-macet naik **LRT Sumatera Selatan**! 🚊\n\nTurun tepat di **Stasiun Ampera**, lalu jalan santai 3 menit menuruni jembatan langsung ke Dermaga BKB. Tarif hanya Rp 5.000 (antar stasiun kota).",
                    null,
                    actionChips
                )
            }
            lower.contains("dempo") || lower.contains("pagar alam") || lower.contains("teh") -> {
                kirimPesanBot(
                    "🍃 **Panduan Wisata Kebun Teh Gunung Dempo:**\n\n" +
                            "• **Lokasi**: Pagar Alam (~6 jam dari Palembang).\n" +
                            "• **Aktivitas**: Petik daun teh, spot foto Villa Gunung Dempo, dan wisata Air Terjun Lematang Indah.\n" +
                            "• **Suhu**: Udara sejuk 18°C - 22°C."
                )
            }
            lower.contains("candi") || lower.contains("sejarah") || lower.contains("kemaro") -> {
                kirimPesanBot(
                    "🏰 **Situs Warisan Candi Bumi Ayu & Pulau Kemaro:**\n\n" +
                            "• **Candi Bumi Ayu (PALI)**: Kompleks candi Hindu terbesar di Sumsel abad ke-9 hingga ke-13.\n" +
                            "• **Pulau Kemaro**: Pagoda 9 lantai nan megah & Klenteng Hok Tjiang Rio di tengah Sungai Musi."
                )
            }
            else -> {
                kirimPesanBot(
                    "Terima kasih atas pertanyaannya! 🌟 Sumatera Selatan memiliki beragam destinasi menarik seperti **Jembatan Ampera**, **Kebun Teh Dempo**, **Danau Ranau**, **Pulau Kemaro**, dan kuliner khas **Pempek**. Ada lokasi spesifik yang ingin kamu ketahui informasinya?"
                )
            }
        }
    }
}
