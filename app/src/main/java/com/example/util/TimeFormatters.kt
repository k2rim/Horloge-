package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class LiveDateSnapshot(
    val weekdayName: String,
    val dayNumber: String,
    val monthAndYear: String,
    val fullDateFormatted: String,
    val weekOfYear: Int,
    val dayOfYear: Int,
    val daysInYear: Int,
    val timeZoneId: String,
    val timeZoneShortName: String,
    val utcOffsetLabel: String,
    val dayProgressFraction: Float,
    val dayProgressPercentLabel: String,
    val remainingUntilMidnightLabel: String
)

object TimeFormatters {
    private val frenchLocale: Locale = Locale.FRENCH

    fun formatTimeParts(
        millis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        is24Hour: Boolean = true
    ): Triple<String, String, String> {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val seconds = String.format(frenchLocale, "%02d", cal.get(Calendar.SECOND))
        return if (is24Hour) {
            val hour = String.format(frenchLocale, "%02d", cal.get(Calendar.HOUR_OF_DAY))
            val minute = String.format(frenchLocale, "%02d", cal.get(Calendar.MINUTE))
            Triple("$hour:$minute", seconds, "")
        } else {
            val rawHour = cal.get(Calendar.HOUR)
            val displayHour = if (rawHour == 0) 12 else rawHour
            val hour = String.format(frenchLocale, "%02d", displayHour)
            val minute = String.format(frenchLocale, "%02d", cal.get(Calendar.MINUTE))
            val amPm = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            Triple("$hour:$minute", seconds, amPm)
        }
    }

    fun formatCompactTime(
        millis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        is24Hour: Boolean = true,
        showSeconds: Boolean = true
    ): String {
        val (hm, sec, amPm) = formatTimeParts(millis, timeZone, is24Hour)
        return buildString {
            append(hm)
            if (showSeconds) {
                append(':')
                append(sec)
            }
            if (amPm.isNotEmpty()) {
                append(' ')
                append(amPm)
            }
        }
    }

    fun buildLiveDateSnapshot(
        millis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): LiveDateSnapshot {
        val cal = Calendar.getInstance(timeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = millis
        }
        val date = Date(millis)

        val weekdayFormat = SimpleDateFormat("EEEE", frenchLocale).apply { this.timeZone = timeZone }
        val monthYearFormat = SimpleDateFormat("MMMM yyyy", frenchLocale).apply { this.timeZone = timeZone }
        val fullFormat = SimpleDateFormat("EEEE d MMMM yyyy", frenchLocale).apply { this.timeZone = timeZone }

        val weekday = weekdayFormat.format(date).replaceFirstChar { it.titlecase(frenchLocale) }
        val monthYear = monthYearFormat.format(date).replaceFirstChar { it.titlecase(frenchLocale) }
        val fullDate = fullFormat.format(date).replaceFirstChar { it.titlecase(frenchLocale) }
        val dayNum = cal.get(Calendar.DAY_OF_MONTH).toString()

        val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val daysInYear = cal.getActualMaximum(Calendar.DAY_OF_YEAR)

        val offsetMillis = timeZone.getOffset(millis)
        val utcOffsetLabel = formatUtcOffset(offsetMillis)
        val shortName = timeZone.getDisplayName(
            timeZone.inDaylightTime(date),
            TimeZone.SHORT,
            frenchLocale
        )

        val millisInDay = 24L * 60L * 60L * 1000L
        val elapsedTodayMillis = (
            cal.get(Calendar.HOUR_OF_DAY) * 3_600_000L +
                cal.get(Calendar.MINUTE) * 60_000L +
                cal.get(Calendar.SECOND) * 1_000L +
                cal.get(Calendar.MILLISECOND)
            )
        val fraction = (elapsedTodayMillis.toFloat() / millisInDay.toFloat()).coerceIn(0f, 1f)
        val percent = fraction * 100f
        val percentLabel = String.format(frenchLocale, "%.1f %%", percent)

        val remainingMillis = (millisInDay - elapsedTodayMillis).coerceAtLeast(0L)
        val remHours = remainingMillis / 3_600_000L
        val remMinutes = (remainingMillis % 3_600_000L) / 60_000L
        val remainingLabel = String.format(frenchLocale, "%dh %02dm", remHours, remMinutes)

        return LiveDateSnapshot(
            weekdayName = weekday,
            dayNumber = dayNum,
            monthAndYear = monthYear,
            fullDateFormatted = fullDate,
            weekOfYear = weekOfYear,
            dayOfYear = dayOfYear,
            daysInYear = daysInYear,
            timeZoneId = timeZone.id,
            timeZoneShortName = shortName,
            utcOffsetLabel = utcOffsetLabel,
            dayProgressFraction = fraction,
            dayProgressPercentLabel = percentLabel,
            remainingUntilMidnightLabel = remainingLabel
        )
    }

    fun formatUtcOffset(offsetMillis: Int): String {
        val totalMinutes = offsetMillis / 60_000
        if (totalMinutes == 0) return "UTC+00:00"
        val sign = if (totalMinutes > 0) "+" else "−"
        val absMinutes = abs(totalMinutes)
        val hours = absMinutes / 60
        val minutes = absMinutes % 60
        return String.format(frenchLocale, "UTC%s%02d:%02d", sign, hours, minutes)
    }

    fun formatRelativeOffsetFromLocal(
        millis: Long,
        targetTimeZone: TimeZone,
        localTimeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val diffMinutes = (targetTimeZone.getOffset(millis) - localTimeZone.getOffset(millis)) / 60_000
        if (diffMinutes == 0) return "Même heure"
        val sign = if (diffMinutes > 0) "+" else "−"
        val absMinutes = abs(diffMinutes)
        val hours = absMinutes / 60
        val mins = absMinutes % 60
        return if (mins == 0) {
            "$sign${hours} h"
        } else {
            String.format(frenchLocale, "%s%dh%02d", sign, hours, mins)
        }
    }

    fun formatRelativeDayLabel(
        millis: Long,
        targetTimeZone: TimeZone,
        localTimeZone: TimeZone = TimeZone.getDefault()
    ): Pair<String, String> {
        val localCal = Calendar.getInstance(localTimeZone).apply { timeInMillis = millis }
        val targetCal = Calendar.getInstance(targetTimeZone).apply { timeInMillis = millis }

        val localDayKey = localCal.get(Calendar.YEAR) * 400 + localCal.get(Calendar.DAY_OF_YEAR)
        val targetDayKey = targetCal.get(Calendar.YEAR) * 400 + targetCal.get(Calendar.DAY_OF_YEAR)
        val relative = when {
            targetDayKey > localDayKey -> "Demain"
            targetDayKey < localDayKey -> "Hier"
            else -> "Aujourd’hui"
        }
        val shortDateFmt = SimpleDateFormat("EEE d MMM", frenchLocale).apply {
            this.timeZone = targetTimeZone
        }
        val shortDate = shortDateFmt.format(Date(millis)).replaceFirstChar { it.titlecase(frenchLocale) }
        return relative to shortDate
    }

    fun isDaytime(millis: Long, timeZone: TimeZone): Boolean {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return hour in 6..18
    }

    fun formatStopwatch(elapsedMillis: Long): Pair<String, String> {
        val safeMillis = elapsedMillis.coerceAtLeast(0L)
        val hours = safeMillis / 3_600_000L
        val minutes = (safeMillis % 3_600_000L) / 60_000L
        val seconds = (safeMillis % 60_000L) / 1_000L
        val centiseconds = (safeMillis % 1_000L) / 10L
        val main = if (hours > 0) {
            String.format(frenchLocale, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(frenchLocale, "%02d:%02d", minutes, seconds)
        }
        val cs = String.format(frenchLocale, "%02d", centiseconds)
        return main to cs
    }

    fun formatStopwatchCompact(elapsedMillis: Long): String {
        val (main, cs) = formatStopwatch(elapsedMillis)
        return "$main.$cs"
    }

    fun formatTimer(remainingMillis: Long): String {
        val safeMillis = remainingMillis.coerceAtLeast(0L)
        val totalSeconds = (safeMillis + 999L) / 1_000L
        val hours = totalSeconds / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0) {
            String.format(frenchLocale, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(frenchLocale, "%02d:%02d", minutes, seconds)
        }
    }
}
