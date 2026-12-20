package com.tendondiario.app

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var streakNum: TextView
    private lateinit var streakLabel: TextView
    private lateinit var statusText: TextView
    private lateinit var bestText: TextView
    private lateinit var timeText: TextView
    private lateinit var monthText: TextView
    private lateinit var calendarSummary: TextView
    private lateinit var btnComplete: Button
    private lateinit var exerciseList: LinearLayout
    private lateinit var calendarGrid: GridLayout
    private lateinit var badgeList: LinearLayout

    private val boxes = ArrayList<CheckBox>()
    private var currentZone = 0
    private var shownMonth: YearMonth = YearMonth.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Reminder.createChannel(this)
        askNotificationPermission()

        streakNum = findViewById(R.id.streakNum)
        streakLabel = findViewById(R.id.streakLabel)
        statusText = findViewById(R.id.statusText)
        bestText = findViewById(R.id.bestText)
        timeText = findViewById(R.id.timeText)
        monthText = findViewById(R.id.monthText)
        calendarSummary = findViewById(R.id.calendarSummary)
        btnComplete = findViewById(R.id.btnComplete)
        exerciseList = findViewById(R.id.exerciseList)
        calendarGrid = findViewById(R.id.calendarGrid)
        badgeList = findViewById(R.id.badgeList)
        val btnTime = findViewById<Button>(R.id.btnTime)
        val btnTest = findViewById<Button>(R.id.btnTest)
        val btnPrev = findViewById<Button>(R.id.btnPrevMonth)
        val btnNext = findViewById<Button>(R.id.btnNextMonth)
        val switchReminder = findViewById<Switch>(R.id.switchReminder)
        val spinner = findViewById<Spinner>(R.id.zoneSpinner)

        // Selector de zona
        val zoneNames = Routines.all.map { it.zone }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, zoneNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        currentZone = Store.zone(this).coerceIn(0, Routines.all.size - 1)
        buildRoutine()
        spinner.setSelection(currentZone)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (position != currentZone) {
                    currentZone = position
                    Store.setZone(this@MainActivity, position)
                    buildRoutine()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnComplete.setOnClickListener {
            val before = Achievements.unlocked(Store.bestStreak(this), Store.totalSessions(this))
                .map { it.title }.toSet()
            if (Store.complete(this)) {
                Toast.makeText(this, "¡Sesión registrada! 💪", Toast.LENGTH_SHORT).show()
                val after = Achievements.unlocked(Store.bestStreak(this), Store.totalSessions(this))
                for (badge in after) {
                    if (badge.title !in before) {
                        Toast.makeText(
                            this,
                            "${badge.emoji} Nuevo logro: ${badge.title}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            StreakWidget.updateAll(this)
            refresh()
        }

        btnPrev.setOnClickListener {
            shownMonth = shownMonth.minusMonths(1)
            buildCalendar()
        }
        btnNext.setOnClickListener {
            shownMonth = shownMonth.plusMonths(1)
            buildCalendar()
        }

        switchReminder.isChecked = Store.enabled(this)
        switchReminder.setOnCheckedChangeListener { _, checked ->
            Store.setEnabled(this, checked)
            Reminder.schedule(this)
        }

        btnTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, h, m ->
                    Store.setTime(this, h, m)
                    Reminder.schedule(this)
                    refresh()
                },
                Store.hour(this),
                Store.minute(this),
                true
            ).show()
        }

        btnTest.setOnClickListener {
            Reminder.notifyNow(this)
        }

        Reminder.schedule(this)
        refresh()
    }

    override fun onResume() {
        super.onResume()
        StreakWidget.updateAll(this)
        refresh()
    }

    /** Cuando un temporizador termina bien, marca ese ejercicio como hecho. */
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode in boxes.indices) {
            boxes[requestCode].isChecked = true
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun buildRoutine() {
        exerciseList.removeAllViews()
        boxes.clear()
        val routine = Routines.all[currentZone]
        for ((index, ex) in routine.exercises.withIndex()) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL

            val cb = CheckBox(this)
            cb.text = ex.name + "\n" + ex.info
            cb.textSize = 15f
            boxes.add(cb)
            row.addView(
                cb,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )

            if (ex.workSec > 0) {
                val b = Button(this)
                b.text = "⏱"
                b.minWidth = 0
                b.minimumWidth = 0
                b.setTextColor(Color.WHITE)
                b.backgroundTintList = ColorStateList.valueOf(getColor(R.color.green))
                b.setOnClickListener { openTimer(index, ex) }
                row.addView(b, LinearLayout.LayoutParams(dp(56), dp(44)))
            }
            exerciseList.addView(row)
        }
    }

    @Suppress("DEPRECATION")
    private fun openTimer(index: Int, ex: Exercise) {
        val i = Intent(this, TimerActivity::class.java)
        i.putExtra("name", ex.name)
        i.putExtra("info", ex.info)
        i.putExtra("sets", ex.sets)
        i.putExtra("work", ex.workSec)
        i.putExtra("rest", ex.restSec)
        startActivityForResult(i, index)
    }

    private fun calendarCell(text: String): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.gravity = Gravity.CENTER
        tv.textSize = 14f
        tv.setTextColor(getColor(R.color.text))
        val lp = GridLayout.LayoutParams(
            GridLayout.spec(GridLayout.UNDEFINED, 1f),
            GridLayout.spec(GridLayout.UNDEFINED, 1f)
        )
        lp.width = 0
        lp.height = dp(40)
        tv.layoutParams = lp
        return tv
    }

    private fun buildCalendar() {
        calendarGrid.removeAllViews()
        val monthName = shownMonth.month.getDisplayName(TextStyle.FULL, Locale("es"))
            .replaceFirstChar { it.uppercase() }
        monthText.text = "$monthName ${shownMonth.year}"

        val days = Store.allDays(this)
        val today = LocalDate.now()

        for (letter in listOf("L", "M", "M", "J", "V", "S", "D")) {
            val h = calendarCell(letter)
            h.setTextColor(getColor(R.color.muted))
            calendarGrid.addView(h)
        }

        val offset = shownMonth.atDay(1).dayOfWeek.value - 1
        for (i in 0 until offset) {
            calendarGrid.addView(calendarCell(""))
        }

        var doneInMonth = 0
        for (d in 1..shownMonth.lengthOfMonth()) {
            val date = shownMonth.atDay(d)
            val cell = calendarCell(d.toString())
            if (date in days) {
                cell.setBackgroundResource(R.drawable.day_done)
                cell.setTextColor(Color.WHITE)
                doneInMonth++
            } else if (date == today) {
                cell.setBackgroundResource(R.drawable.day_today)
            }
            calendarGrid.addView(cell)
        }
        calendarSummary.text = "Sesiones este mes: $doneInMonth"
    }

    private fun buildBadges() {
        badgeList.removeAllViews()
        val best = Store.bestStreak(this)
        val total = Store.totalSessions(this)
        for (badge in Achievements.all) {
            val unlocked = badge.isUnlocked(best, total)
            val tv = TextView(this)
            val icon = if (unlocked) badge.emoji else "🔒"
            tv.text = icon + "  " + badge.title + "\n" + badge.desc
            tv.textSize = 15f
            tv.setTextColor(getColor(R.color.text))
            tv.alpha = if (unlocked) 1f else 0.45f
            tv.setPadding(dp(4), dp(6), dp(4), dp(6))
            badgeList.addView(tv)
        }
    }

    private fun refresh() {
        val streak = Store.currentStreak(this)
        streakNum.text = streak.toString()
        streakLabel.text = if (streak == 1) "día seguido" else "días seguidos"
        bestText.text = "Mejor racha: ${Store.bestStreak(this)}"
        timeText.text = String.format(
            "Hora del recordatorio: %02d:%02d",
            Store.hour(this),
            Store.minute(this)
        )

        if (Store.doneToday(this)) {
            statusText.text = "Hoy: listo ✓"
            btnComplete.text = "Sesión de hoy completada ✓"
            btnComplete.isEnabled = false
        } else {
            statusText.text = "Hoy: pendiente"
            btnComplete.text = "Completar sesión de hoy"
            btnComplete.isEnabled = true
        }
        buildCalendar()
        buildBadges()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}
