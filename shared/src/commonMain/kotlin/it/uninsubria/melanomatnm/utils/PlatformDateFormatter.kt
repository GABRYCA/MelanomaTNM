package it.uninsubria.melanomatnm.utils

import kotlin.time.Instant

expect class PlatformDateFormatter(pattern: String) {
    fun format(instant: Instant): String
}