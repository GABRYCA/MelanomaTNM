package it.uninsubria.melanomatnm

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform