package com.example.sumseltrip

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.switchmaterial.SwitchMaterial
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class AiPlannerActivity : AppCompatActivity() {

    private var isRoundTrip = false // false = Sekali Jalan, true = Pulang Pergi
    private var selectedTransport = "Pesawat" // "Bus", "Mobil", "Pesawat"
    private var isGuideEnabled = true

    private lateinit var btnTabSekaliJalan: LinearLayout
    private lateinit var btnTabPulangPergi: LinearLayout
    private lateinit var tvTabSekaliJalan: TextView
    private lateinit var tvTabPulangPergi: TextView

    private lateinit var cvDividerArrow: CardView
    private lateinit var tvDividerBadge: TextView

    private lateinit var tvKotaAsal: TextView
    private lateinit var tvDestinasiTujuan: TextView
    private lateinit var tvJumlahWisatawan: TextView
    private lateinit var tvTanggalPergi: TextView
    private lateinit var tvTanggalPulang: TextView
    private lateinit var layoutTanggalPulang: LinearLayout
    private lateinit var tvDurasiMenginap: TextView

    private lateinit var btnOptionBus: LinearLayout
    private lateinit var btnOptionMobil: LinearLayout
    private lateinit var btnOptionPesawat: LinearLayout
    private lateinit var vBadgeDipilih: TextView
    private lateinit var tvTransportSelectedLabel: TextView
    private lateinit var tvTipePenginapan: TextView

    private lateinit var switchTourGuide: SwitchMaterial
    private lateinit var etTargetBudget: EditText
    private lateinit var btnHitungAi: CardView

    private lateinit var tvEstimasiNote: TextView
    private lateinit var tvTitleTransportCost: TextView
    private lateinit var tvCostTransport: TextView
    private lateinit var tvCostPenginapan: TextView
    private lateinit var tvCostKuliner: TextView
    private lateinit var cardCostGuide: CardView
    private lateinit var tvCostGuide: TextView
    private lateinit var tvTotalAiCost: TextView
    private lateinit var tvTotalSubtitle: TextView
    private lateinit var tvTotalBadge: TextView

    private lateinit var btnLihatRencana: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ai_planner)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainPlanner)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupListeners()
        updateTripTypeUI()
        recalculateBudget()
    }

    private fun initViews() {
        findViewById<CardView>(R.id.btnBackPlanner)?.setOnClickListener {
            finish()
        }

        btnTabSekaliJalan = findViewById(R.id.btnTabSekaliJalan)
        btnTabPulangPergi = findViewById(R.id.btnTabPulangPergi)
        tvTabSekaliJalan = findViewById(R.id.tvTabSekaliJalan)
        tvTabPulangPergi = findViewById(R.id.tvTabPulangPergi)

        cvDividerArrow = findViewById(R.id.cvDividerArrow)
        tvDividerBadge = findViewById(R.id.tvDividerBadge)

        tvKotaAsal = findViewById(R.id.tvKotaAsal)
        tvDestinasiTujuan = findViewById(R.id.tvDestinasiTujuan)
        tvJumlahWisatawan = findViewById(R.id.tvJumlahWisatawan)
        tvTanggalPergi = findViewById(R.id.tvTanggalPergi)
        tvTanggalPulang = findViewById(R.id.tvTanggalPulang)
        layoutTanggalPulang = findViewById(R.id.layoutTanggalPulang)
        tvDurasiMenginap = findViewById(R.id.tvDurasiMenginap)

        btnOptionBus = findViewById(R.id.btnOptionBus)
        btnOptionMobil = findViewById(R.id.btnOptionMobil)
        btnOptionPesawat = findViewById(R.id.btnOptionPesawat)
        vBadgeDipilih = findViewById(R.id.vBadgeDipilih)
        tvTransportSelectedLabel = findViewById(R.id.tvTransportSelectedLabel)
        tvTipePenginapan = findViewById(R.id.tvTipePenginapan)

        switchTourGuide = findViewById(R.id.switchTourGuide)
        etTargetBudget = findViewById(R.id.etTargetBudget)
        btnHitungAi = findViewById(R.id.btnHitungAi)

        tvEstimasiNote = findViewById(R.id.tvEstimasiNote)
        tvTitleTransportCost = findViewById(R.id.tvTitleTransportCost)
        tvCostTransport = findViewById(R.id.tvCostTransport)
        tvCostPenginapan = findViewById(R.id.tvCostPenginapan)
        tvCostKuliner = findViewById(R.id.tvCostKuliner)
        cardCostGuide = findViewById(R.id.cardCostGuide)
        tvCostGuide = findViewById(R.id.tvCostGuide)
        tvTotalAiCost = findViewById(R.id.tvTotalAiCost)
        tvTotalSubtitle = findViewById(R.id.tvTotalSubtitle)
        tvTotalBadge = findViewById(R.id.tvTotalBadge)

        btnLihatRencana = findViewById(R.id.btnLihatRencana)
    }

    private fun setupListeners() {
        btnTabSekaliJalan.setOnClickListener {
            if (isRoundTrip) {
                isRoundTrip = false
                updateTripTypeUI()
                recalculateBudget()
            }
        }

        btnTabPulangPergi.setOnClickListener {
            if (!isRoundTrip) {
                isRoundTrip = true
                updateTripTypeUI()
                recalculateBudget()
            }
        }

        findViewById<RelativeLayout>(R.id.spKotaAsal)?.setOnClickListener {
            val options = arrayOf("Jakarta (CGK / HLP)", "Bandung (BDO)", "Surabaya (SUB)", "Medan (KNO)", "Palembang (PLM)")
            showSingleChoiceDialog("Pilih Kota Asal", options) { selected ->
                tvKotaAsal.text = selected
            }
        }

        findViewById<RelativeLayout>(R.id.spDestinasiTujuan)?.setOnClickListener {
            val options = arrayOf("Palembang (Ampera & Kuliner)", "Pagar Alam (Gunung Dempo & Teh)", "OKU Selatan (Danau Ranau)", "Lahat (Bukit Serelo)")
            showSingleChoiceDialog("Pilih Destinasi Tujuan", options) { selected ->
                tvDestinasiTujuan.text = selected
            }
        }

        findViewById<RelativeLayout>(R.id.spJumlahWisatawan)?.setOnClickListener {
            val options = arrayOf("1 Dewasa (Solo)", "2 Dewasa (Pasangan)", "2 Dewasa, 1 Anak (Keluarga)", "4 Dewasa (Grup)")
            showSingleChoiceDialog("Pilih Jumlah Wisatawan", options) { selected ->
                tvJumlahWisatawan.text = selected
                recalculateBudget()
            }
        }

        findViewById<RelativeLayout>(R.id.spTanggalPergi)?.setOnClickListener {
            showDatePicker { date ->
                tvTanggalPergi.text = date
            }
        }

        findViewById<RelativeLayout>(R.id.spTanggalPulang)?.setOnClickListener {
            showDatePicker { date ->
                tvTanggalPulang.text = date
            }
        }

        findViewById<RelativeLayout>(R.id.spDurasiMenginap)?.setOnClickListener {
            val options = arrayOf("1 Malam (2 Hari)", "2 Malam (3 Hari)", "3 Malam (4 Hari)", "4 Malam (5 Hari)")
            showSingleChoiceDialog("Pilih Durasi Menginap", options) { selected ->
                tvDurasiMenginap.text = selected
                recalculateBudget()
            }
        }

        findViewById<RelativeLayout>(R.id.spTipePenginapan)?.setOnClickListener {
            val options = arrayOf("Hotel Berbintang (⭐ 4/5)", "Homestay / Villa (⭐ 3/5)", "Resort & Glamping (⭐ 5/5)")
            showSingleChoiceDialog("Pilih Tipe Penginapan", options) { selected ->
                tvTipePenginapan.text = selected
                recalculateBudget()
            }
        }

        btnOptionBus.setOnClickListener {
            selectedTransport = "Bus"
            updateTransportSelectionUI()
            recalculateBudget()
        }

        btnOptionMobil.setOnClickListener {
            selectedTransport = "Mobil"
            updateTransportSelectionUI()
            recalculateBudget()
        }

        btnOptionPesawat.setOnClickListener {
            selectedTransport = "Pesawat"
            updateTransportSelectionUI()
            recalculateBudget()
        }

        switchTourGuide.setOnCheckedChangeListener { _, isChecked ->
            isGuideEnabled = isChecked
            cardCostGuide.visibility = if (isChecked) View.VISIBLE else View.GONE
            recalculateBudget()
        }

        btnHitungAi.setOnClickListener {
            recalculateBudget()
            Toast.makeText(this, "✨ AI berhasil menghitung & merancang rencana perjalananmu!", Toast.LENGTH_SHORT).show()
            openDetailRencanaActivity()
        }

        btnLihatRencana.setOnClickListener {
            recalculateBudget()
            openDetailRencanaActivity()
        }
    }

    private fun openDetailRencanaActivity() {
        val intent = Intent(this, DetailRencanaActivity::class.java).apply {
            putExtra("EXTRA_TOTAL_BUDGET", tvTotalAiCost.text.toString())
            val dateStr = if (isRoundTrip) "${tvTanggalPergi.text} – ${tvTanggalPulang.text}" else tvTanggalPergi.text.toString()
            putExtra("EXTRA_TANGGAL", dateStr)
            putExtra("EXTRA_GUESTS", tvJumlahWisatawan.text.toString())
            putExtra("EXTRA_TRANSPORT", "$selectedTransport${if (isRoundTrip) " PP" else ""}")
        }
        startActivity(intent)
    }

    private fun updateTripTypeUI() {
        if (isRoundTrip) {
            btnTabPulangPergi.setBackgroundResource(R.drawable.bg_pill_yellow_soft)
            btnTabPulangPergi.backgroundTintList = android.content.res.ColorStateList.valueOf(0xFFFFBF0C.toInt())
            tvTabPulangPergi.setTextColor(0xFF002446.toInt())
            tvTabPulangPergi.setTypeface(null, android.graphics.Typeface.BOLD)

            btnTabSekaliJalan.background = null
            tvTabSekaliJalan.setTextColor(0xFF475569.toInt())
            tvTabSekaliJalan.setTypeface(null, android.graphics.Typeface.NORMAL)

            cvDividerArrow.visibility = View.GONE
            tvDividerBadge.visibility = View.VISIBLE
            layoutTanggalPulang.visibility = View.VISIBLE

            tvDurasiMenginap.text = "3 Malam (4 Hari)"
            etTargetBudget.setText("5.000.000")
            tvEstimasiNote.text = "Berdasarkan 4 Hari 3 Malam (PP)"
            tvTotalSubtitle.text = "Sesuai kalkulasi tiket PP & 3 malam"
            tvTotalBadge.text = "Paket PP Hemat"
        } else {
            btnTabSekaliJalan.setBackgroundResource(R.drawable.bg_pill_yellow_soft)
            btnTabSekaliJalan.backgroundTintList = android.content.res.ColorStateList.valueOf(0xFFFFBF0C.toInt())
            tvTabSekaliJalan.setTextColor(0xFF002446.toInt())
            tvTabSekaliJalan.setTypeface(null, android.graphics.Typeface.BOLD)

            btnTabPulangPergi.background = null
            tvTabPulangPergi.setTextColor(0xFF475569.toInt())
            tvTabPulangPergi.setTypeface(null, android.graphics.Typeface.NORMAL)

            cvDividerArrow.visibility = View.VISIBLE
            tvDividerBadge.visibility = View.GONE
            layoutTanggalPulang.visibility = View.GONE

            tvDurasiMenginap.text = "3 Malam"
            etTargetBudget.setText("4.250.000")
            tvEstimasiNote.text = "Berdasarkan 4 Hari 3 Malam"
            tvTotalSubtitle.text = "Sesuai kalkulasi tiket Sekali Jalan & 3 malam"
            tvTotalBadge.text = "Paket Sekali Jalan Hemat"
        }
        updateTransportSelectionUI()
    }

    private fun updateTransportSelectionUI() {
        val selectedBg = R.drawable.bg_pill_selected_transport
        val unselectedBg = R.drawable.bg_pill_unselected_transport

        btnOptionBus.setBackgroundResource(if (selectedTransport == "Bus") selectedBg else unselectedBg)
        btnOptionMobil.setBackgroundResource(if (selectedTransport == "Mobil") selectedBg else unselectedBg)
        btnOptionPesawat.setBackgroundResource(if (selectedTransport == "Pesawat") selectedBg else unselectedBg)

        vBadgeDipilih.visibility = if (selectedTransport == "Pesawat") View.VISIBLE else View.GONE

        val transportSuffix = if (isRoundTrip) " (PP)" else ""
        tvTransportSelectedLabel.text = "Pilihan: $selectedTransport$transportSuffix"
        tvTitleTransportCost.text = "Transportasi$transportSuffix"
    }

    private fun recalculateBudget() {
        val baseTransportCost = when (selectedTransport) {
            "Bus" -> if (isRoundTrip) 800_000 else 400_000
            "Mobil" -> if (isRoundTrip) 1_200_000 else 600_000
            else -> if (isRoundTrip) 2_000_000 else 1_100_000
        }

        val penginapanCost = 900_000
        val kulinerCost = 1_350_000
        val guideCost = if (isGuideEnabled) 450_000 else 0

        val totalCost = baseTransportCost + penginapanCost + kulinerCost + guideCost

        tvCostTransport.text = formatRupiah(baseTransportCost)
        tvCostPenginapan.text = formatRupiah(penginapanCost)
        tvCostKuliner.text = formatRupiah(kulinerCost)
        tvCostGuide.text = formatRupiah(guideCost)
        tvTotalAiCost.text = formatRupiah(totalCost)
    }

    private fun formatRupiah(amount: Int): String {
        val formatter = NumberFormat.getIntegerInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
        return "Rp ${formatter.format(amount)}"
    }

    private fun showSingleChoiceDialog(title: String, options: Array<String>, onSelected: (String) -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(options) { _, which ->
                onSelected(options[which])
            }
            .show()
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val formattedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
            onDateSelected(formattedDate)
        }, year, month, day)
        dpd.show()
    }

    private fun showItineraryBottomSheet() {
        val dialog = BottomSheetDialog(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_itinerary_detail, null)
        dialog.setContentView(dialogView)

        val destination = tvDestinasiTujuan.text.toString()
        val tripType = if (isRoundTrip) "Pulang Pergi (PP)" else "Sekali Jalan"
        val total = tvTotalAiCost.text.toString()

        dialogView.findViewById<TextView>(R.id.tvItineraryTitle)?.text = "Rencana Perjalanan $destination"
        dialogView.findViewById<TextView>(R.id.tvItinerarySubtitle)?.text = "Tipe: $tripType • Total Budget $total"

        dialogView.findViewById<Button>(R.id.btnCloseItinerary)?.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
