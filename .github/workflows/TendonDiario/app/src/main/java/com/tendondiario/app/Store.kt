package com.tendondiario.app

import android.content.Context
import java.time.LocalDate

/** Guarda la racha, el historial de días, la zona elegida y la hora del recordatorio. */
object Store {
    private fun sp(c: Context) = c.getSharedPreferences("rehab", Context.MODE_PRIVATE)

    private fun lastDone(c: Context): LocalDate? =
        sp(c).getString("last", null)?.let { LocalDate.parse(it) }

    private fun rawStreak(c: Context): Int = sp(c).getInt("streak", 0)

    /** Racha vigente: si pasó más de un día sin entrenar, vuelve a 0. */
    fun currentStreak(c: Context): Int {
        val last = lastDone(c) ?: return 0
        val limit = LocalDate.now().minusDays(1)
        return if (!last.isBefore(limit)) rawStreak(c) else 0
    }

    fun bestStreak(c: Context): Int = maxOf(sp(c).getInt("best", 0), currentStreak(c))

    fun doneToday(c: Context): Boolean = lastDone(c) == LocalDate.now()

    /** Todos los días en que se completó una sesión. */
    fun allDays(c: Context): Set<LocalDate> {
        val result = HashSet<LocalDate>()
        val stored = sp(c).getStringSet("days", null)
        if (stored != null) {
            for (s in stored) result.add(LocalDate.parse(s))
        }
        val last = lastDone(c)
        if (last != null) result.add(last)
        return result
    }

    fun totalSessions(c: Context): Int = allDays(c).size

    /** Registra la sesión de hoy. Devuelve false si ya estaba registrada. */
    fun complete(c: Context): Boolean {
        val today = LocalDate.now()
        val last = lastDone(c)
        if (last == today) return false
        val newStreak = if (last == today.minusDays(1)) rawStreak(c) + 1 else 1
        val best = maxOf(sp(c).getInt("best", 0), newStreak)

        val days = HashSet<String>()
        val stored = sp(c).getStringSet("days", null)
        if (stored != null) days.addAll(stored)
        days.add(today.toString())

        sp(c).edit()
            .putString("last", today.toString())
            .putInt("streak", newStreak)
            .putInt("best", best)
            .putStringSet("days", days)
            .apply()
        return true
    }

    fun zone(c: Context): Int = sp(c).getInt("zone", 0)
    fun setZone(c: Context, value: Int) {
        sp(c).edit().putInt("zone", value).apply()
    }

    fun hour(c: Context): Int = sp(c).getInt("hour", 19)
    fun minute(c: Context): Int = sp(c).getInt("minute", 0)
    fun setTime(c: Context, h: Int, m: Int) {
        sp(c).edit().putInt("hour", h).putInt("minute", m).apply()
    }

    fun enabled(c: Context): Boolean = sp(c).getBoolean("enabled", true)
    fun setEnabled(c: Context, value: Boolean) {
        sp(c).edit().putBoolean("enabled", value).apply()
    }
}
