package com.example.individuproj

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

class MainActivity : Activity() {

    private lateinit var etAssignmentName: EditText
    private lateinit var etSubject: EditText
    private lateinit var etDeadline: EditText
    private lateinit var etStudyHours: EditText
    private lateinit var spDifficulty: Spinner
    private lateinit var tvResult: TextView

    private var selectedDeadline: Long? = null
    private var latestResult: String = ""

    private val prefsName = "StudyPlannerPrefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etAssignmentName = findViewById(R.id.etAssignmentName)
        etSubject = findViewById(R.id.etSubject)
        etDeadline = findViewById(R.id.etDeadline)
        etStudyHours = findViewById(R.id.etStudyHours)
        spDifficulty = findViewById(R.id.spDifficulty)
        tvResult = findViewById(R.id.tvResult)

        val difficulties = arrayOf("Select Difficulty", "Easy", "Medium", "Hard")
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            difficulties
        )
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spDifficulty.adapter = adapter

        etDeadline.setOnClickListener {
            showDatePicker()
        }

        findViewById<Button>(R.id.btnCalculate).setOnClickListener {
            calculateResult()
        }

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            shareResult()
        }

        findViewById<TextView>(R.id.navHome).setOnClickListener {
            // Already on Home
        }

        findViewById<TextView>(R.id.navHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        findViewById<TextView>(R.id.navAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                val date = Calendar.getInstance()
                date.set(year, month, day, 0, 0, 0)
                date.set(Calendar.MILLISECOND, 0)

                selectedDeadline = date.timeInMillis

                val format = SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                )
                etDeadline.setText(format.format(date.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        dialog.show()
    }

    private fun getUtcDay(year: Int, month: Int, day: Int): Long {
        val calendar = GregorianCalendar(
            TimeZone.getTimeZone("UTC")
        )
        calendar.clear()
        calendar.set(year, month, day)
        return calendar.timeInMillis / 86400000L
    }

    private fun calculateResult() {

        val name = etAssignmentName.text.toString().trim()
        val subject = etSubject.text.toString().trim()
        val hoursText = etStudyHours.text.toString().trim()
        val difficulty = spDifficulty.selectedItem.toString()

        if (name.isEmpty()) {
            etAssignmentName.error = "Please enter assignment name"
            etAssignmentName.requestFocus()
            return
        }

        if (subject.isEmpty()) {
            etSubject.error = "Please enter subject"
            etSubject.requestFocus()
            return
        }

        if (selectedDeadline == null) {
            etDeadline.error = "Please select a deadline"
            Toast.makeText(this, "Please select a deadline", Toast.LENGTH_SHORT).show()
            return
        }

        if (hoursText.isEmpty()) {
            etStudyHours.error = "Please enter study hours"
            etStudyHours.requestFocus()
            return
        }

        val hours = hoursText.toIntOrNull()

        if (hours == null || hours !in 1..24) {
            etStudyHours.error = "Study hours must be between 1 and 24"
            etStudyHours.requestFocus()
            return
        }

        if (difficulty == "Select Difficulty") {
            Toast.makeText(
                this,
                "Please select difficulty",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val deadlineCalendar = Calendar.getInstance()
        deadlineCalendar.timeInMillis = selectedDeadline!!

        val today = Calendar.getInstance()

        val deadlineDay = getUtcDay(
            deadlineCalendar.get(Calendar.YEAR),
            deadlineCalendar.get(Calendar.MONTH),
            deadlineCalendar.get(Calendar.DAY_OF_MONTH)
        )

        val todayDay = getUtcDay(
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        )

        val remainingDays = (deadlineDay - todayDay).toInt()

        val urgency = when {
            remainingDays < 0 -> "Overdue"
            remainingDays == 0 -> "Due Today"
            remainingDays <= 2 -> "Urgent"
            remainingDays <= 7 -> "Upcoming"
            else -> "Planned"
        }

        val priority = when {
            remainingDays < 0 -> "Overdue"
            remainingDays <= 2 -> "High"
            remainingDays <= 7 && difficulty == "Hard" -> "High"
            remainingDays <= 7 -> "Medium"
            difficulty == "Hard" -> "Medium"
            else -> "Low"
        }

        val dailyHours = when {
            remainingDays < 0 -> 0.0
            remainingDays == 0 -> hours.toDouble()
            else -> hours.toDouble() / remainingDays
        }

        val dailyRecommendation = when {
            remainingDays < 0 -> "Deadline has passed. Please review this assignment."
            else -> String.format(
                Locale.getDefault(),
                "%.1f hours per day",
                dailyHours
            )
        }

        val daysText = when {
            remainingDays < 0 -> "${-remainingDays} day(s) overdue"
            remainingDays == 0 -> "Due today"
            else -> "$remainingDays day(s) remaining"
        }

        latestResult = """
            Assignment: $name
            Subject: $subject
            Deadline: ${etDeadline.text}
            
            Remaining Time: $daysText
            Urgency: $urgency
            Priority: $priority
            Difficulty: $difficulty
            Estimated Study Hours: $hours hours
            Daily Study Recommendation: $dailyRecommendation
        """.trimIndent()

        tvResult.text = latestResult

        saveResultToHistory(latestResult)

        Toast.makeText(
            this,
            "Result calculated and saved!",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun saveResultToHistory(result: String) {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)

        val oldHistory = prefs.getString("result_history", "[]")
        val history = try {
            JSONArray(oldHistory)
        } catch (e: Exception) {
            JSONArray()
        }

        val newHistory = JSONArray()
        newHistory.put(result)

        for (i in 0 until history.length()) {
            if (i < 19) {
                newHistory.put(history.getString(i))
            }
        }

        prefs.edit()
            .putString("saved_result", result)
            .putString("result_history", newHistory.toString())
            .apply()
    }

    private fun shareResult() {
        if (latestResult.isEmpty()) {
            Toast.makeText(
                this,
                "Please calculate a result first",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "Smart Study Planner Result\n\n$latestResult"
        )

        startActivity(Intent.createChooser(intent, "Share Result"))
    }
}