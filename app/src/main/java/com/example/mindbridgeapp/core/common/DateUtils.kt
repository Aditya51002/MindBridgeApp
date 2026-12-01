package com.example.mindbridgeapp.core.common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {

    private fun getFormatter(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    fun getTodayLocalDate(): String {
        return getFormatter().format(Date())
    }

    fun getCurrentGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Good night"
        }
    }

    fun getLocalDateOffset(offsetDays: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays)
        return getFormatter().format(calendar.time)
    }

    fun shiftDate(localDate: String, offsetDays: Int): String {
        return try {
            val date = getFormatter().parse(localDate) ?: return getLocalDateOffset(offsetDays)
            val calendar = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, offsetDays)
            }
            getFormatter().format(calendar.time)
        } catch (_: Exception) {
            getLocalDateOffset(offsetDays)
        }
    }

    fun getDateWindow(anchorDate: String, daysBefore: Int = 2, daysAfter: Int = 4): List<String> {
        return (-daysBefore..daysAfter).map { offset -> shiftDate(anchorDate, offset) }
    }

    fun formatMonthYear(localDate: String): String {
        return try {
            val date = getFormatter().parse(localDate)
            val monthFormat = SimpleDateFormat("MMM yyyy", Locale.US)
            if (date != null) monthFormat.format(date) else ""
        } catch (_: Exception) {
            ""
        }
    }

    fun getShortDayName(localDate: String): String {
        return try {
            val date = getFormatter().parse(localDate)
            val dayFormat = SimpleDateFormat("EEE", Locale.US)
            if (date != null) dayFormat.format(date) else ""
        } catch (_: Exception) {
            ""
        }
    }

    fun getStartAndEndOfWeekDates(): Pair<String, String> {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val startDate = getFormatter().format(calendar.time)

        calendar.add(Calendar.DAY_OF_WEEK, 6)
        val endDate = getFormatter().format(calendar.time)

        return Pair(startDate, endDate)
    }

    fun getDaysOfWeekDates(): List<Pair<String, String>> {
        val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        val result = mutableListOf<Pair<String, String>>()
        for (i in 0..6) {
            val dateStr = getFormatter().format(calendar.time)
            result.add(Pair(dayNames[i], dateStr))
            calendar.add(Calendar.DAY_OF_WEEK, 1)
        }
        return result
    }

    fun formatDateForDisplay(localDate: String): String {
        return try {
            val date = getFormatter().parse(localDate)
            val displayFormat = SimpleDateFormat("EEE, MMM d", Locale.US)
            if (date != null) displayFormat.format(date) else localDate
        } catch (e: Exception) {
            localDate
        }
    }
}
