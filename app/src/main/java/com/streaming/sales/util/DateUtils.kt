package com.streaming.sales.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val dateFormatDisplay = SimpleDateFormat("dd MMM yyyy", Locale("es", "ES"))

    fun formatDate(millis: Long): String = dateFormat.format(Date(millis))

    fun formatDateDisplay(millis: Long): String = dateFormatDisplay.format(Date(millis))

    fun getTodayMidnight(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getDatePlusDays(days: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return cal.timeInMillis
    }

    fun daysUntil(targetMillis: Long): Long {
        val diff = targetMillis - System.currentTimeMillis()
        return TimeUnit.MILLISECONDS.toDays(diff)
    }

    fun toMillis(day: Int, month: Int, year: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, day, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getMonthName(month: Int): String {
        val names = arrayOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        return if (month in 0..11) names[month] else ""
    }
}
