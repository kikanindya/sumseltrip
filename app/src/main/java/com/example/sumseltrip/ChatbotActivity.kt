package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatbotActivity : AppCompatActivity() {

    private lateinit var rvChatMessages: RecyclerView
    private lateinit var etChatMessage: EditText
    private lateinit var btnSendMessage: CardView
    private lateinit var adapter: ChatAdapter
    private val messagesList = mutableListOf<ChatMessage>()

    private val wisataRepository = WisataRepository()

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
            kirimPesanBot("Chat telah direset. Ada lagi yang ingin kamu tanyakan seputar destinasi, tiket, jam buka, atau kuliner Sumatera Selatan? 😊")
        }

        findViewById<ImageView>(R.id.btnResetChat)?.setOnClickListener(resetClickListener)
        findViewById<TextView>(R.id.btnResetChatFooter)?.setOnClickListener(resetClickListener)

        findViewById<CardView>(R.id.btnAttach)?.setOnClickListener {
            Toast.makeText(this, "Fitur kirim lokasi / gambar sedang disiapkan 📷", Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageView>(R.id.btnVoiceMic)?.setOnClickListener {
            Toast.makeText(this, "Mendengarkan suara... Bicara sekarang 🎤", Toast.LENGTH_SHORT).show()
        }

        // 2. RECYCLERVIEW SETUP (CHAT MURNI)
        rvChatMessages = findViewById(R.id.rvChatMessages)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvChatMessages.layoutManager = layoutManager

        adapter = ChatAdapter(messagesList) { actionLabel ->
            if (actionLabel.contains("Jadwal LRT", ignoreCase = true)) {
                Toast.makeText(this, "Jadwal LRT Sumsel: Beroperasi pukul 06:00 - 20:30 WIB setiap 15 menit 🚊", Toast.LENGTH_LONG).show()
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
        kirimPesanBot("Halo! 👋 Saya **Asisten AI SumselTrip**.\n\nTanyakan apa saja seputar destinasi wisata, kuliner, rute transportasi, estimasi budget, atau rekomendasi penginapan di Sumatera Selatan.")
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

        // Panggil Gemini API v1beta HTTP di background thread (Dispatchers.IO)
        panggilGeminiApi(teks)
    }

    private fun kirimPesanBot(
        teks: String,
        recCard: RecommendationCard? = null,
        chips: List<ActionChip>? = null
    ) {
        val botMsg = ChatMessage(teks, false, "${getWaktuSekarang()} • Gemini 3.5 AI", recCard, chips)
        adapter.addMessage(botMsg)
        rvChatMessages.smoothScrollToPosition(adapter.itemCount - 1)
    }

    private fun panggilGeminiApi(query: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Ambil konteks data wisata dari WisataRepository
                val allWisata = wisataRepository.getAllWisata().getOrDefault(wisataRepository.masterDestinasiList)
                val contextSummary = allWisata.joinToString("\n") {
                    "- ${it.nama} (${it.lokasi}): Kategori ${it.kategori}, Harga ${it.harga}, Rating ${it.rating}, Deskripsi: ${it.deskripsi}, Jam Buka: ${it.jamBuka}"
                }

                val apiKey = BuildConfig.GEMINI_API_KEY
                val apiKeyConfigured = apiKey.isNotEmpty() && !apiKey.contains("Dummy")

                val aiAnswer = if (!apiKeyConfigured) {
                    "Maaf, API Key Gemini belum dikonfigurasi di file local.properties."
                } else {
                    val systemPrompt = """
                    Kamu adalah Asisten AI pariwisata resmi untuk aplikasi SumselTrip di Sumatera Selatan.
                    TUGAS UTAMA: Jawab setiap pertanyaan user secara dinamis, kontekstual, dan variatif seputar pariwisata di Sumatera Selatan (destinasi wisata, kuliner khas Sumsel seperti pempek/pindang, sejarah/budaya, jam buka, tiket masuk, rute/transportasi LRT/bus, tips berkunjung, estimasi budget perjalanan, serta rekomendasi penginapan di sekitar wisata Sumatera Selatan).
                    ATURAN ANGGARAN/BUDGET: Jika pengguna menanyakan soal budget (misal "budgetku cuma 500k bisa ga ya") atau penginapan (misal "hotel dekat ampera"), berikan estimasi biaya dan rekomendasi yang realistis dan membantu khusus untuk pariwisata di Sumsel.
                    GUARDRAIL KETAT: Jika pengguna menanyakan hal di luar konteks pariwisata dan perjalanan di Sumatera Selatan (seperti matematika, tugas sekolah, coding, politik, atau pengetahuan umum di luar Sumsel), jawab secara sopan, tegas, dan linear: tolak dengan ramah dan arahkan kembali percakapan ke topik wisata Sumatera Selatan.
                    NADA BICARA: Profesional, ramah, informatif, objektif. Jangan gunakan sapaan "Kanti" atau frasa template kaku yang berulang.
                    Berikut referensi data resmi destinasi SumselTrip:
                    $contextSummary
                    """.trimIndent()

                    // Panggilan HTTP langsung ke endpoint v1beta model "gemini-3.5-flash-lite"
                    val urlString = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=$apiKey"
                    val url = URL(urlString)
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json; charset=utf-8")
                        doOutput = true
                        connectTimeout = 15000
                        readTimeout = 15000
                    }

                    val jsonBody = JSONObject().apply {
                        put("system_instruction", JSONObject().apply {
                            put("parts", JSONObject().apply {
                                put("text", systemPrompt)
                            })
                        })
                        put("contents", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("parts", org.json.JSONArray().apply {
                                    put(JSONObject().apply {
                                        put("text", query)
                                    })
                                })
                            })
                        })
                    }

                    conn.outputStream.use { os ->
                        val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                        os.write(input, 0, input.size)
                    }

                    val responseCode = conn.responseCode
                    val responseStream = if (responseCode in 200..299) {
                        conn.inputStream
                    } else {
                        conn.errorStream
                    }

                    val responseString = responseStream?.bufferedReader()?.use { it.readText() } ?: ""

                    if (responseCode in 200..299) {
                        val jsonResponse = JSONObject(responseString)
                        val candidates = jsonResponse.optJSONArray("candidates")
                        if (candidates != null && candidates.length() > 0) {
                            val firstCandidate = candidates.getJSONObject(0)
                            val content = firstCandidate.optJSONObject("content")
                            val parts = content?.optJSONArray("parts")
                            if (parts != null && parts.length() > 0) {
                                parts.getJSONObject(0).optString("text", "Maaf, tidak dapat menghasilkan respon saat ini.")
                            } else {
                                "Maaf, respons AI kosong."
                            }
                        } else {
                            "Maaf, tidak ada kandidat jawaban dari AI."
                        }
                    } else {
                        Log.e("GeminiAPI", "Error response $responseCode: $responseString")
                        "Maaf, layanan AI sedang mengalami gangguan koneksi. Silakan coba beberapa saat lagi."
                    }
                }

                withContext(Dispatchers.Main) {
                    kirimPesanBot(aiAnswer)
                }
            } catch (e: Exception) {
                Log.e("GeminiAPI", "Exception calling Gemini HTTP API", e)
                withContext(Dispatchers.Main) {
                    kirimPesanBot("Maaf, layanan AI sedang mengalami gangguan koneksi. Silakan coba beberapa saat lagi.")
                }
            }
        }
    }
}
