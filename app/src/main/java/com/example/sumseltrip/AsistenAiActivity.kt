package com.example.sumseltrip

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AsistenAiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_asisten_ai)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layoutAsistenAi)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. OPSI 1: TANYA AI CHATBOT
        findViewById<CardView>(R.id.cardOpsiChatbot)?.setOnClickListener {
            val intent = Intent(this, ChatbotActivity::class.java)
            intent.putExtra("EXTRA_MODE", "CHAT")
            startActivity(intent)
            finish()
        }

        // 2. OPSI 2: AI PLANNER PERJALANAN
        findViewById<CardView>(R.id.cardOpsiPlanner)?.setOnClickListener {
            val intent = Intent(this, AiPlannerActivity::class.java)
            startActivity(intent)
            finish()
        }

        // 3. TOMBOL NANTI SAJA
        findViewById<Button>(R.id.btnNantiSajaAi)?.setOnClickListener {
            finish()
        }

        // 4. TUTUP JIKA KLIK DI LUAR CARD
        findViewById<View>(R.id.layoutAsistenAi)?.setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.cardAsistenAi)?.setOnClickListener {
            // Mencegah penutupan saat mengklik di dalam kartu
        }
    }
}
