package it.uninsubria.melanomatnm.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Instant

actual class PlatformDateFormatter actual constructor(pattern: String) {
    private val formatter = SimpleDateFormat(pattern, Locale.getDefault())

    actual fun format(instant: Instant): String {
        val date = Date(instant.toEpochMilliseconds())
        return formatter.format(date)
    }
}