package com.example.individuproj

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray

class HistoryActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val btnBack: Button = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<TextView>(R.id.navHistory).setOnClickListener {
            // Already on History
        }

        findViewById<TextView>(R.id.navAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
            finish()
        }

        val tvHistory: TextView = findViewById(R.id.tvHistory)
        val btnDeleteLatest: Button = findViewById(R.id.btnDeleteLatest)
        val prefs = getSharedPreferences("StudyPlannerPrefs", MODE_PRIVATE)

        fun loadHistoryArray(): JSONArray {
            val savedHistory = prefs.getString("result_history", "[]")
            return try {
                JSONArray(savedHistory)
            } catch (e: Exception) {
                JSONArray()
            }
        }

        fun displayHistory() {
            val history = loadHistoryArray()
            if (history.length() == 0) {
                tvHistory.text = "No saved assignments yet.\n\nCalculate an assignment to create your first record."
            } else {
                val displayText = StringBuilder("YOUR SAVED ASSIGNMENTS\n\n")
                for (i in 0 until history.length()) {
                    displayText.append("RECORD ${i + 1}\n")
                    displayText.append(history.getString(i))
                    displayText.append("\n\n------------------------\n\n")
                }
                tvHistory.text = displayText.toString()
            }
        }

        displayHistory()

        btnDeleteLatest.setOnClickListener {
            val currentHistory = loadHistoryArray()
            if (currentHistory.length() == 0) {
                Toast.makeText(this, "No record to delete", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updatedHistory = JSONArray()
            // Langkau indeks 0 (rekod paling atas/terbaru), salin rekod lain
            for (i in 1 until currentHistory.length()) {
                updatedHistory.put(currentHistory.getString(i))
            }

            prefs.edit()
                .putString("result_history", updatedHistory.toString())
                .apply()

            displayHistory()
            Toast.makeText(this, "Latest record deleted", Toast.LENGTH_SHORT).show()
        }
    }
}