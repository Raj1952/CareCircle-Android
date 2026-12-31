package com.carecircle.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val locale: Locale = Locale.US

    fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", locale).format(Date())

    fun formatShortDateHeader(millis: Long): String =
        SimpleDateFormat("EEE, MMM d", locale).format(Date(millis))

    fun formatTime(millis: Long): String =
        SimpleDateFormat("h:mm a", locale).format(Date(millis))

    fun formatMediumDate(millis: Long): String =
        SimpleDateFormat("MMM d, yyyy", locale).format(Date(millis))

    fun formatShortDateTime(millis: Long): String =
        SimpleDateFormat("M/d/yy, h:mm a", locale).format(Date(millis))
}
