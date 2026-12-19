package com.tendondiario.app

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    // EJEMPLOS: reemplaza esta lista por la rutina que te indique tu kinesiólogo o fisioterapeuta.
    private val exercises = listOf(
        "Calentamiento suave de movilidad — 5 min",
        "Isométrico (mantener posición) — 5 × 30 s",
        "Elevación de talones lenta y controlada — 3 × 15",
        "Sentadilla en pared — 3 × 30 s",
        "Estiramiento suave final — 2 × 30 s"
    )

    private lateinit var streakNum: TextView
    private lateinit var streakLabel: TextView
    private lateinit var statusText: TextView
    private lateinit var bestText: TextView
    private lateinit var timeText: TextView
    private lateinit var btnComplete: Button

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
        btnComplete = findViewById(R.id.btnComplete)
        val btnTime = findViewById<Button>(R.id.btnTime)
        val btnTest = findViewById<Button>(R.id.btnTest)
        val switchReminder = findViewById<Switch>(R.id.switchReminder)
        val list = findViewById<LinearLayout>(R.id.exerciseList)

        for (item in exercises) {
            val cb = CheckBox(this)
            cb.text = item
            cb.textSize = 16f
            list.addView(cb)
        }

        btnComplete.setOnClickListener {
            if (Store.complete(this)) {
                Toast.makeText(this, "¡Sesión registrada! 💪", Toast.LENGTH_SHORT).show()
            }
            StreakWidget.updateAll(this)
            refresh()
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

    private fun refresh() {
        val streak = Store.currentStreak(this)
        streakNum.text = streak.toString()
        streakLabel.text = if (streak == 1) "día seguido" else "días seguidos"
        bestText.text = "Mejor racha: ${Store.bestStreak(this)}"
        timeText.text = String.format("Hora del recordatorio: %02d:%02d", Store.hour(this), Store.minute(this))

        if (Store.doneToday(this)) {
            statusText.text = "Hoy: listo ✓"
            btnComplete.text = "Sesión de hoy completada ✓"
            btnComplete.isEnabled = false
        } else {
            statusText.text = "Hoy: pendiente"
            btnComplete.text = "Completar sesión de hoy"
            btnComplete.isEnabled = true
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}
