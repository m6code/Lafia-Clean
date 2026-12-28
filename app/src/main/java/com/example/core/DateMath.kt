package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * API-24-safe date math anchored to Africa/Lagos (WAT, UTC+1) so Lafia sanitation
 * schedules and countdowns remain accurate regardless of device timezone.
 */
object DateMath {
    val lafiaTimeZone: TimeZone = TimeZone.getTimeZone("Africa/Lagos")

    fun nowCalendar(): Calendar = Calendar.getInstance(lafiaTimeZone)

    fun currentYear(): Int = nowCalendar().get(Calendar.YEAR)

    fun currentMonthZeroBased(): Int = nowCalendar().get(Calendar.MONTH)

    /** Returns "YYYY-MM" key for a 1-based month (1..12). */
    fun monthKey(year: Int, monthOneBased: Int): String =
        String.format(Locale.US, "%04d-%02d", year, monthOneBased)

    /** Computes the epoch millis (at 00:00 WAT) of the last Saturday of [year]/[monthOneBased]. */
    fun lastSaturdayStartMillis(year: Int, monthOneBased: Int): Long {
        val cal = Calendar.getInstance(lafiaTimeZone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, maxDay)
            while (get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY) {
                add(Calendar.DAY_OF_MONTH, -1)
            }
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /** Epoch millis of the end of the 7:00 AM–10:00 AM restriction window on that Saturday. */
    fun restrictionEndMillis(year: Int, monthOneBased: Int): Long {
        val cal = Calendar.getInstance(lafiaTimeZone).apply {
            timeInMillis = lastSaturdayStartMillis(year, monthOneBased)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
        }
        return cal.timeInMillis
    }

    fun startOfTodayMillis(): Long {
        return nowCalendar().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Whole calendar days from today (WAT) until [targetDayStartMillis]. */
    fun daysFromToday(targetDayStartMillis: Long): Int {
        val diff = targetDayStartMillis - startOfTodayMillis()
        return Math.round(diff.toDouble() / 86_400_000.0).toInt()
    }

    fun isToday(dayStartMillis: Long): Boolean = daysFromToday(dayStartMillis) == 0

    fun isCurrentlyRestrictedWindow(year: Int, monthOneBased: Int, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val start = Calendar.getInstance(lafiaTimeZone).apply {
            timeInMillis = lastSaturdayStartMillis(year, monthOneBased)
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 0)
        }.timeInMillis
        val end = restrictionEndMillis(year, monthOneBased)
        return nowMillis in start..end
    }

    /** Returns (year, monthOneBased) for the next upcoming (or today's) last Saturday. */
    fun nextLastSaturday(nowMillis: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val today = nowCalendar().apply { timeInMillis = nowMillis }
        val y = today.get(Calendar.YEAR)
        val m = today.get(Calendar.MONTH) + 1
        val thisMonthEnd = restrictionEndMillis(y, m)
        return if (nowMillis <= thisMonthEnd) {
            y to m
        } else if (m == 12) {
            (y + 1) to 1
        } else {
            y to (m + 1)
        }
    }

    fun formatFullDate(millis: Long): String {
        val fmt = SimpleDateFormat("EEE, MMM d, yyyy", Locale.ENGLISH)
        fmt.timeZone = lafiaTimeZone
        return fmt.format(millis)
    }

    fun formatShortDate(millis: Long): String {
        val fmt = SimpleDateFormat("MMM d", Locale.ENGLISH)
        fmt.timeZone = lafiaTimeZone
        return fmt.format(millis)
    }

    fun formatMonthName(year: Int, monthOneBased: Int): String {
        val cal = Calendar.getInstance(lafiaTimeZone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, 15)
        }
        val fmt = SimpleDateFormat("MMMM", Locale.ENGLISH)
        fmt.timeZone = lafiaTimeZone
        return fmt.format(cal.timeInMillis)
    }

    fun formatMonthYear(year: Int, monthOneBased: Int): String =
        "${formatMonthName(year, monthOneBased)} $year"

    fun formatMonthShort(year: Int, monthOneBased: Int): String {
        val cal = Calendar.getInstance(lafiaTimeZone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, 15)
        }
        val fmt = SimpleDateFormat("MMM", Locale.ENGLISH)
        fmt.timeZone = lafiaTimeZone
        return fmt.format(cal.timeInMillis).uppercase(Locale.ENGLISH)
    }

    fun formatRelativeTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis <= 0L) return "Never"
        val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        val hours = diff / 3_600_000L
        val days = diff / 86_400_000L
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> formatShortDate(timestampMillis)
        }
    }

    fun formatDateTime(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "Not yet checked"
        val fmt = SimpleDateFormat("MMM d · h:mm a 'WAT'", Locale.ENGLISH)
        fmt.timeZone = lafiaTimeZone
        return fmt.format(timestampMillis)
    }

    fun monthKeyFromMillis(millis: Long): String {
        val cal = Calendar.getInstance(lafiaTimeZone).apply { timeInMillis = millis }
        return monthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun monthNameToNumber(name: String): Int? {
        return when (name.lowercase(Locale.ENGLISH).take(3)) {
            "jan" -> 1
            "feb" -> 2
            "mar" -> 3
            "apr" -> 4
            "may" -> 5
            "jun" -> 6
            "jul" -> 7
            "aug" -> 8
            "sep" -> 9
            "oct" -> 10
            "nov" -> 11
            "dec" -> 12
            else -> null
        }
    }

    fun parseMonthKey(monthKey: String): Pair<Int, Int>? {
        val parts = monthKey.split("-")
        if (parts.size != 2) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (m !in 1..12) return null
        return y to m
    }

    fun countdownLabel(daysUntil: Int, isCurrentlyActive: Boolean, isExempt: Boolean): String {
        return when {
            daysUntil < 0 -> "Completed"
            isCurrentlyActive && !isExempt -> "Active right now · ends 10 AM"
            isCurrentlyActive && isExempt -> "Today · No restriction"
            daysUntil == 0 -> "Today"
            daysUntil == 1 -> "Tomorrow"
            else -> "In $daysUntil days"
        }
    }
}
