package it.uninsubria.melanomatnm.utils

import kotlinx.datetime.toNSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import kotlin.time.Instant

actual class PlatformDateFormatter actual constructor(pattern: String) {
    private val formatter = NSDateFormatter().apply {
        dateFormat = pattern
        locale = NSLocale.currentLocale
    }

    actual fun format(instant: Instant): String {
        val nsDate = instant.toNSDate()
        return formatter.stringFromDate(nsDate)
    }
}